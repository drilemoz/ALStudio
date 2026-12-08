package alsistemas.alstudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Consentimento explícito, somente leitura. Token e relatório nunca persistidos. */
@Composable internal fun YouTubeAnalyticsDialog(channelId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val scope = rememberCoroutineScope()
    val client = remember(context) { Identity.getAuthorizationClient(context) }
    var period by remember { mutableIntStateOf(28) }
    var busy by remember { mutableStateOf(false) }
    var showSetup by remember { mutableStateOf(false) }
    var showIdentity by remember { mutableStateOf(false) }
    var active by remember { mutableStateOf(true) }
    var report by remember { mutableStateOf<YouTubeAnalyticsClient.Report?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) { onDispose { active = false } }
    fun fail(text: String) { if (active) { busy = false; message = text } }
    fun collect(result: AuthorizationResult) {
        if (!active) return
        val token = result.accessToken
        if (token.isNullOrBlank() || !result.grantedScopes.orEmpty().containsAll(YouTubeAnalyticsClient.scopes)) {
            fail("Permissões necessárias não concedidas."); return
        }
        val selected = period
        scope.launch {
            try { report = withContext(Dispatchers.IO) { YouTubeAnalyticsClient.collect(channelId, token, selected) } }
            catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { message = e.message ?: "Consulta indisponível." }
            catch (_: Exception) { message = "Consulta indisponível." }
            finally { busy = false }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) fail("Autorização não concluída. Se o Google mostrou 403 access_denied, adicione sua conta em Público → Usuários de teste.")
        else try { collect(client.getAuthorizationResultFromIntent(result.data)) }
        catch (_: Exception) { fail("Não foi possível concluir a autorização Google. Confira usuários de teste, conta e permissões.") }
    }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    StatsCompactDialog("YouTube Analytics", onDismiss, busy, help = {
        Text("Relatórios privados por dia: visualizações, minutos assistidos, duração e percentual médio, inscritos ganhos e perdidos. Requer OAuth da conta proprietária, não a chave pública. Somente leitura; nenhum token persistido ou dado enviado ao Gemini.")
        StatsCopyValue("ID do canal", channelId)
    }) {
                Text("Estatísticas privadas • por período", style = MaterialTheme.typography.titleSmall)
                Text(if (report != null) "Consulta autorizada nesta sessão" else "Autorize a conta proprietária do canal", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(7, 28, 90).forEach { n -> FilterChip(selected = period == n, onClick = { period = n; report = null; message = null }, label = { Text("$n dias") }, enabled = !busy) }
                }
                Button(onClick = {
                    busy = true; message = null; report = null
                    try {
                        val request = AuthorizationRequest.builder().setRequestedScopes(YouTubeAnalyticsClient.scopes.map { Scope(it) }).build()
                        val host = activity ?: error("Activity indisponível")
                        Identity.getAuthorizationClient(host).authorize(request).addOnSuccessListener { result ->
                            if (active) {
                                if (result.hasResolution()) {
                                    val pending = result.pendingIntent
                                    if (pending == null) fail("Autorização indisponível.")
                                    else try { launcher.launch(IntentSenderRequest.Builder(pending.intentSender).build()) }
                                    catch (_: Exception) { fail("Não foi possível abrir a autorização.") }
                                } else collect(result)
                            }
                        }.addOnFailureListener { fail("Autorização indisponível. Confira usuários de teste, Google Play Services, pacote e SHA-1 do cliente OAuth Android.") }
                    } catch (_: Exception) { fail("Autorização indisponível neste aparelho.") }
                }, enabled = !busy && activity != null, modifier = Modifier.fillMaxWidth()) { Text("Autorizar e consultar") }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                message?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = { open("https://console.cloud.google.com/auth/audience") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Ver usuários de teste") }
                }
                report?.let { r ->
                    Text("Período solicitado: ${r.start} a ${r.end} (Pacífico).")
                    Text("Dias retornados: ${r.rows.size}. Último dia disponível: ${r.rows.firstOrNull()?.date ?: "—"}.")
                    if (r.rows.isEmpty()) Text("Nenhum dado disponível; não equivale a zero.")
                    Text("O relatório pode ter atraso ou dias ausentes.", style = MaterialTheme.typography.bodySmall)
                }
            report?.rows.orEmpty().forEach { day ->
                HorizontalDivider()
                Text(day.date.toString(), style = MaterialTheme.typography.titleSmall)
                Text("Views: ${statsNumber(day.views)} • Minutos assistidos: ${statsNumber(day.minutes)}")
                Text("Duração média: ${statsNumber(day.averageSeconds)} s • Percentual médio: ${day.percentage?.let { String.format(java.util.Locale("pt", "BR"), "%.1f%%", it) } ?: "—"}")
                Text("Inscritos ganhos: ${statsNumber(day.gained)} • Perdidos: ${statsNumber(day.lost)}")
            }
            HorizontalDivider()
            StatsHelpFooter("Configurar autorização / resolver erros") { showSetup = !showSetup }
            if (showSetup) {
                Text("1. No mesmo projeto, ative YouTube Analytics API e YouTube Data API.\n2. Configure o Google Auth Platform, público Externo.\n3. Em Público, adicione o Gmail proprietário como usuário de teste.\n4. Crie um cliente OAuth Android com o pacote e SHA-1 da instalação.\n5. Em Acesso a dados, confira os escopos youtube.readonly e yt-analytics.readonly.\n6. Volte e autorize a conta proprietária.", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { open("https://console.cloud.google.com/apis/library/youtubeanalytics.googleapis.com") }, enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Ativar API") }
                    OutlinedButton(onClick = { open("https://console.cloud.google.com/auth/clients") }, enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Cliente OAuth") }
                }
                StatsActionRow("Usuários de teste", "Público • resolver 403 access_denied", enabled = !busy) { open("https://console.cloud.google.com/auth/audience") }
                StatsActionRow("Acesso a dados", "Permissões somente leitura", enabled = !busy) { open("https://console.cloud.google.com/auth/scopes") }
                StatsActionRow("Identificação do aplicativo", "Copiar pacote, SHA-1 e SHA-256", enabled = !busy) { showIdentity = true }
                StatsActionRow("Gerenciar ou revogar acesso Google", enabled = !busy) { open("https://myaccount.google.com/connections") }
            }
    }
    if (showIdentity) AppIdentityDialog { showIdentity = false }
}
