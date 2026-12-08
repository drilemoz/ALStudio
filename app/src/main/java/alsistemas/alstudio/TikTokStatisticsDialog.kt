package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun TikTokStatisticsDialog(profile: StatsProfile, onDismiss: () -> Unit, onProfile: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val expected = TikTokDisplayRules.username(profile.url)
    var token by remember(profile.url) { mutableStateOf("") }
    var tested by remember(profile.url) { mutableStateOf<TikTokUser?>(null) }
    var report by remember(profile.url) { mutableStateOf<TikTokReport?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var tutorial by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var page by remember { mutableStateOf(0) }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.onFailure { message = "Não foi possível abrir o navegador." } }
    fun action(block: suspend () -> Unit) {
        busy = true; message = null
        job = scope.launch {
            try { block() } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = e.message ?: "Consulta indisponível." }
            finally { busy = false }
        }
    }
    val valid = runCatching { TikTokDisplayRules.token(token) }.isSuccess
    StatsCompactDialog("TikTok Display API", onDismiss, busy, help = {
        Text("Apenas leitura. Use um access_token de usuário obtido por OAuth em seu backend. Não cole Client Secret, refresh_token ou senha. O token e os relatórios são descartados ao fechar a janela. Não há login automático nesta versão.")
    }) {
        Text(expected?.let { "@$it" } ?: "Cadastre o endereço público /@usuário para conferir a identidade.", fontWeight = FontWeight.SemiBold)
        if (expected == null) StatsActionRow("Editar perfil", enabled = !busy, onClick = onProfile)
        StatsPasteField(token, { if (it.length <= 4096) { token = it; tested = null; report = null; message = null; page = 0 } }, "Access token de usuário", secret = true, enabled = !busy)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { open("https://developers.tiktok.com/apps/") }, modifier = Modifier.weight(1f), enabled = !busy) { Text("Criar app") }
            OutlinedButton(onClick = { open("https://developers.tiktok.com/docs/en/display-api-get-started") }, modifier = Modifier.weight(1f), enabled = !busy) { Text("Display API") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { val name = expected ?: return@OutlinedButton; val secret = token; tested = null; report = null; action { tested = withContext(Dispatchers.IO) { TikTokDisplayClient.user(secret, name) } } }, enabled = !busy && valid && expected != null, modifier = Modifier.weight(1f)) { Text("Testar") }
            Button(onClick = { val name = expected ?: return@Button; val id = tested?.id ?: return@Button; val secret = token; report = null; page = 0; action { report = withContext(Dispatchers.IO) { TikTokDisplayClient.collect(secret, name, id) } } }, enabled = !busy && tested != null && valid, modifier = Modifier.weight(1f)) { Text("Consultar vídeos") }
        }
        if (busy) { LinearProgressIndicator(Modifier.fillMaxWidth()); TextButton(onClick = { job?.cancel() }) { Text("Cancelar consulta") } }
        (report?.user ?: tested)?.let { u ->
            Text("Conta conferida: ${u.name} (@${u.username})", fontWeight = FontWeight.SemiBold)
            Text("Seguidores: ${statsNumber(u.followers)} • Seguindo: ${statsNumber(u.following)}")
            Text("Curtidas recebidas: ${statsNumber(u.likes)} • Vídeos públicos: ${statsNumber(u.videos)}")
        }
        report?.let { r ->
            HorizontalDivider()
            Text("${r.videos.size} vídeos consultados • ${statsDate(r.recordedAt)}", fontWeight = FontWeight.SemiBold)
            if (r.partial) Text("Lista parcial; não representa todo o canal.", color = MaterialTheme.colorScheme.error)
            val counts = r.videos.mapNotNull { it.views }
            val sum = counts.fold(java.math.BigInteger.ZERO) { acc, n -> acc + java.math.BigInteger.valueOf(n) }
            Text("Visualizações dos vídeos consultados: ${if (counts.isEmpty()) "—" else sum.toString()} (${counts.size}/${r.videos.size} com dados)")
            r.videos.drop(page * 10).take(10).forEach { v ->
                Text(v.title.ifBlank { "Vídeo ${v.id}" }, fontWeight = FontWeight.Medium)
                Text("${statsNumber(v.views)} views • ${statsNumber(v.likes)} curtidas • ${statsNumber(v.comments)} comentários • ${statsNumber(v.shares)} compartilhamentos", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { page-- }, enabled = page > 0) { Text("Anterior") }
                TextButton(onClick = { page++ }, enabled = (page + 1) * 10 < r.videos.size) { Text("Próxima") }
            }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        HorizontalDivider()
        StatsHelpFooter { tutorial = !tutorial }
        if (tutorial) {
            Text("1. Cadastre um app no TikTok for Developers e solicite Login Kit e Display API.\n2. Solicite user.info.basic, user.info.profile, user.info.stats e video.list.\n3. Configure OAuth e a URL de retorno no seu servidor; autorize a conta e troque o código pelo token no servidor.\n4. Cole somente o access_token de usuário, teste e consulte. O token pode expirar. Não armazene o Client Secret nem o refresh token no APK.", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { open("https://developers.tiktok.com/docs/en/login-kit-overview") }) { Text("Guia OAuth oficial") }
        }
    }
}
