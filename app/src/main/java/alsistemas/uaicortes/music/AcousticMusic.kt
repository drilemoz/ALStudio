package alsistemas.uaicortes.music

import alsistemas.uaicortes.BuildConfig

import android.content.Context
import android.os.SystemClock
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

internal data class AcousticKeys(val app: String, val user: String) {
    val configured get() = AcousticRules.validKey(app) && (user.isBlank() || AcousticRules.validKey(user))
}
internal object AcousticMusic {
    private val gate = Any()
    private var lastRequest = 0L
    private var blockedUntil = 0L
    fun keys(context: Context): AcousticKeys {
        val p=context.getSharedPreferences("acoustid",Context.MODE_PRIVATE)
        return AcousticKeys(p.getString("app", "").orEmpty(), p.getString("user", "").orEmpty())
    }
    fun saveKeys(context: Context, app: String, user: String) {
        require((app.isBlank() || AcousticRules.validKey(app)) && (user.isBlank() || AcousticRules.validKey(user))) { "Confira o formato das chaves" }
        context.getSharedPreferences("acoustid",Context.MODE_PRIVATE).edit().putString("app",app).putString("user",user).apply()
    }
    fun search(context: Context, song: Song, check: () -> Unit, report: (String) -> Unit): List<OnlineCandidate> {
        val keys=keys(context)
        if(!keys.configured) throw OnlineThrottle("Configure as chaves do AcoustID em Ajustes e retome a pesquisa.")
        report("Calculando impressão digital")
        val fingerprint=try { AcousticDecoder.create(context,song,check) { report("Analisando áudio: ${it}s") } }
        catch(e:Exception) { check(); throw IllegalArgumentException("Não foi possível analisar o áudio local: ${e.message ?: "formato incompatível"}",e) }
        report("Consultando AcoustID")
        val matches=lookup(keys,fingerprint,check)
        if(matches.isEmpty()) return emptyList()
        report("Consultando edições no MusicBrainz")
        val candidates = matches.flatMap { (id, score) ->
            check()
            OnlineMusic.searchRecording(context,id,check,song).map { it.copy(score=score, source=AcousticRules.AUDIO) }
        }
        return OnlineReviewRules.ranked(candidates,song.onlineTags(),song.duration).take(24)
    }
    private fun lookup(keys: AcousticKeys, fp: AcousticFingerprint, check: () -> Unit): List<Pair<String,Int>> = synchronized(gate) {
        check()
        if(SystemClock.elapsedRealtime()<blockedUntil) throw OnlineThrottle("Aguarde o limite do AcoustID antes de retomar.")
        val wait=400-(SystemClock.elapsedRealtime()-lastRequest)
        if(wait>0) Thread.sleep(wait)
        check()
        val body="format=json&meta=recordingids&duration=${fp.duration}&fingerprint=${URLEncoder.encode(fp.value,"UTF-8")}".toByteArray(Charsets.UTF_8)
        val conn=URL("https://api.acoustid.org/v2/lookup").openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects=false; conn.connectTimeout=12000; conn.readTimeout=15000
            conn.requestMethod="POST"; conn.doOutput=true
            conn.setRequestProperty("Content-Type","application/x-www-form-urlencoded")
            conn.setRequestProperty("Accept","application/json")
            conn.setRequestProperty("User-Agent","UaiCortes/${BuildConfig.VERSION_NAME} (https://github.com/drilemoz/UAI-Cortes)")
            conn.setRequestProperty("Acoustid-App-Key",keys.app)
            if(keys.user.isNotBlank()) conn.setRequestProperty("Acoustid-User-Key",keys.user)
            conn.setFixedLengthStreamingMode(body.size)
            lastRequest=SystemClock.elapsedRealtime()
            conn.outputStream.use { it.write(body) }
            val code=conn.responseCode
            if(code==429 || code==503) {
                blockedUntil=SystemClock.elapsedRealtime()+(conn.getHeaderField("Retry-After")?.toLongOrNull()?.coerceIn(2,3600) ?: 60L)*1000
                throw OnlineThrottle("AcoustID temporariamente limitado (HTTP $code). Retome mais tarde.")
            }
            if(code==401 || code==403) throw OnlineThrottle("AcoustID recusou as chaves. Confira Ajustes.")
            val stream=if(code in 200..299) conn.inputStream else conn.errorStream ?: throw IOException("AcoustID indisponível (HTTP $code)")
            val bytes=stream.use { input ->
                val out=ByteArrayOutputStream(); val buffer=ByteArray(8192)
                while(true) { check(); val n=input.read(buffer); if(n<0)break; if(out.size()+n>1024*1024) throw IOException("Resposta AcoustID muito grande");out.write(buffer,0,n) }
                out.toByteArray()
            }
            val root=try { JSONObject(String(bytes,Charsets.UTF_8)) } catch(_:Exception) { throw IOException("Resposta inválida do AcoustID") }
            if(root.optString("status")!="ok" || code !in 200..299) {
                val error=root.optJSONObject("error")?.optInt("code",0) ?: 0
                if(error==21) throw OnlineThrottle("AcoustID exige chave do usuário. Configure em Ajustes.")
                throw OnlineThrottle("Consulta AcoustID recusada (código $error; HTTP $code). Confira chaves e conexão.")
            }
            val results=root.optJSONArray("results") ?: throw IOException("Resposta AcoustID sem resultados válidos")
            val found=mutableMapOf<String,Int>()
            for(i in 0 until results.length()) {
                val result=results.optJSONObject(i) ?: continue
                val score=AcousticRules.score(result.optDouble("score",0.0))
                // Low-confidence matches are excluded, never applied automatically.
                if(score<50) continue
                val recordings=result.optJSONArray("recordings") ?: continue
                for(k in 0 until recordings.length()) {
                    val id=recordings.optJSONObject(k)?.optString("id").orEmpty()
                    if(OnlineRules.validId(id)) found[id]=maxOf(score,found[id] ?: 0)
                }
            }
            found.entries.sortedByDescending { it.value }.take(3).map { it.key to it.value }
        } catch(e:OnlineThrottle) { throw e }
          catch(e:IOException) { check(); throw IOException("Falha de conexão com AcoustID; retome mais tarde.") }
        finally { conn.disconnect() }
    }
}
