package alsistemas.uaicortes.music

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Separate rule storage: manual playlists and playback references are never rewritten here. */
internal class SmartPlaylistStorage(context: Context) {
    private val prefs=context.getSharedPreferences("smart_playlists_v1",Context.MODE_PRIVATE)
    fun read(): List<SmartPlaylist> {
        val raw=prefs.getString("rules",null) ?: return emptyList()
        val json=JSONArray(raw)
        require(json.length() <= SmartPlaylistRules.MAX_LISTS)
        return SmartPlaylistRules.validateAll((0 until json.length()).map { i ->
            val row=json.getJSONObject(i)
            SmartPlaylist(row.getString("id"),row.getString("name"),SmartKind.valueOf(row.getString("kind")),row.getString("value"))
        })
    }
    fun write(rules: List<SmartPlaylist>, expected: List<SmartPlaylist>): List<SmartPlaylist> = synchronized(lock) {
        check(read()==expected) { "Listas atualizadas; reabra a tela." }
        val valid=SmartPlaylistRules.validateAll(rules)
        val json=JSONArray()
        valid.forEach { json.put(JSONObject().put("id",it.id).put("name",it.name).put("kind",it.kind.name).put("value",it.value)) }
        check(prefs.edit().putString("rules",json.toString()).commit()) { "Não foi possível salvar as regras." }
        valid
    }
    companion object { private val lock=Any() }
}
