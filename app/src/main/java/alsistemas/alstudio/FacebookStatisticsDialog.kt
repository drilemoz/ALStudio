package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

@Composable internal fun FacebookStatisticsDialog(brandId: String, profile: StatsProfile, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context, brandId) { FacebookCredentialStore(context, brandId) }
    val scope = rememberCoroutineScope()
    var token by remember { mutableStateOf("") }
    val expectedPageId = Uri.parse(profile.url).getQueryParameter("id")?.takeIf { runCatching { FacebookGraphRules.pageId(it) }.isSuccess }
    var pageId by remember { mutableStateOf(expectedPageId.orEmpty()) }
    var savedId by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var days by remember { mutableStateOf(28) }
    var report by remember { mutableStateOf<FacebookReport?>(null) }
    var tested by remember { mutableStateOf<FacebookPage?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var removeConfirm by remember { mutableStateOf(false) }
    fun savedToken(blob: String?): String? = blob?.split('\n', limit = 3)?.takeIf { it.size == 3 && it[0] == profile.url && it[1] == pageId.trim() }?.get(2)
    LaunchedEffect(store, profile.url) {
        try {
            val fields = withContext(Dispatchers.IO) { store.read()?.split('\n', limit = 3) }
            if (fields?.size == 3 && fields[0] == profile.url && (expectedPageId == null || fields[1] == expectedPageId)) { savedId = fields[1]; pageId = expectedPageId ?: savedId }
            else if (fields != null) message = "O perfil mudou. Remova ou substitua a credencial anterior."
            loaded = true
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = "Credencial protegida indisponível. Remova e configure novamente."; loaded = true }
    }
    fun open(url: String) { try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { message = "Não foi possível abrir o navegador." } }
    fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true; message = null
        scope.launch { try { block() } catch (e: CancellationException) { throw e }
            catch (e: IllegalStateException) { message = e.message ?: "Falha na operação." }
            catch (_: Exception) { message = "Não foi possível concluir a operação." }
            finally { busy = false } }
    }
    val valid = (expectedPageId == null || expectedPageId == pageId.trim()) && runCatching { FacebookGraphRules.pageId(pageId) }.isSuccess &&
        (runCatching { FacebookGraphRules.token(token) }.isSuccess || (token.isBlank() && savedId == pageId.trim() && savedId.isNotBlank()))
    suspend fun credential(): String = if (token.isNotBlank()) FacebookGraphRules.token(token) else
        withContext(Dispatchers.IO) { savedToken(store.read()) ?: error("Configure um token para esta Página.") }
    var tutorial by remember { mutableStateOf(false) }
    StatsCompactDialog("Facebook • Meta Graph API", onDismiss, busy, help = {
        Text("Use o token da Página administrada, não um App Secret. Permissões: pages_show_list, pages_read_engagement e read_insights. A Meta pode exigir revisão e verificação.", style = MaterialTheme.typography.bodySmall)
        Text("Relatório temporário, separado dos totais manuais. O token pode expirar; revogue no Facebook/Meta se necessário. Nenhum dado é enviado ao Gemini.", style = MaterialTheme.typography.bodySmall)
    }) {
            Text(profile.name, style = MaterialTheme.typography.titleMedium)
            Text(if (savedId.isNotBlank()) "Token armazenado neste aparelho" else "Nenhum token cadastrado", style = MaterialTheme.typography.bodySmall)
            StatsPasteField(pageId, { if (it.length <= 30) { pageId = it; tested = null; report = null } }, "ID numérico da Página", enabled = loaded && !busy && expectedPageId == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            StatsPasteField(token, { if (it.length <= 4096) { token = it; tested = null; report = null } }, if (savedId.isNotBlank()) "Novo token (opcional)" else "Token de acesso da Página", enabled = loaded && !busy, secret = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { open("https://developers.facebook.com/apps/") }, modifier = Modifier.weight(1f), enabled = !busy, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Criar app") }
                OutlinedButton(onClick = { open("https://developers.facebook.com/tools/explorer/") }, modifier = Modifier.weight(1f), enabled = !busy, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Obter token") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { action { report = null; tested = null; val secret = credential(); val id = pageId; tested = withContext(Dispatchers.IO) { FacebookGraphClient.page(secret, id) } } }, enabled = loaded && !busy && valid, modifier = Modifier.weight(1f)) { Text("Testar") }
                Button(onClick = { val p = tested ?: return@Button; action { val value = profile.url + "\n" + p.id + "\n" + FacebookGraphRules.token(token); withContext(Dispatchers.IO) { store.save(value) }; savedId = p.id; token = ""; message = "Token salvo neste aparelho." } }, enabled = loaded && !busy && valid && tested != null && token.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Salvar") }
            }
            tested?.let { p -> Text("Confira a Página antes de salvar: ${p.name} • ID ${p.id}", style = MaterialTheme.typography.bodySmall) }
            TextButton(onClick = { removeConfirm = true }, enabled = loaded && !busy) { Text("Remover credencial local") }
            HorizontalDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(7, 28).forEach { n -> FilterChip(selected = days == n, onClick = { days = n; report = null }, enabled = !busy, label = { Text("$n dias") }) } }
            Button(onClick = { action { report = null; val secret = credential(); val id = pageId; val period = days; report = withContext(Dispatchers.IO) { FacebookGraphClient.collect(secret, id, period) } } }, enabled = loaded && !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Consultar estatísticas") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            report?.let { r ->
                Text(r.page.name, style = MaterialTheme.typography.titleMedium)
                Text("Seguidores: ${statsNumber(r.page.followers)}")
                Text("Visualizações de conteúdo (${r.days} dias): ${statsNumber(r.views?.value)}")
                r.views?.let { Text("Fim do período: ${it.endTime}", style = MaterialTheme.typography.bodySmall) }
                Text("Pessoas únicas que viram conteúdo (${r.days} dias): ${statsNumber(r.viewers?.value)}")
                r.viewers?.let { Text("Fim do período: ${it.endTime}", style = MaterialTheme.typography.bodySmall) }
                Text("Meta Graph API ${FacebookGraphRules.VERSION} • ${statsDate(r.recordedAt)}", style = MaterialTheme.typography.bodySmall)
                r.warning?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            message?.let { Text(it) }
            HorizontalDivider()
            StatsHelpFooter { tutorial = !tutorial }
            if (tutorial) {
                Text("1. Crie um app Meta e adicione sua conta como administradora/testadora.\n2. No Graph API Explorer, gere token de usuário com pages_show_list, pages_read_engagement e read_insights.\n3. Consulte /me/accounts?fields=id,name,access_token.\n4. Copie ID e token da Página correta. Teste, confira e salve.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { open("https://developers.facebook.com/docs/insights/overview") }) { Text("Documentação oficial") }
            }
    }
    if (removeConfirm) AlertDialog(onDismissRequest = { removeConfirm = false }, title = { Text("Remover token da marca?") }, text = { Text("Remove apenas a credencial deste aparelho; não revoga a autorização na Meta.") }, confirmButton = { TextButton(onClick = { removeConfirm = false; action { withContext(Dispatchers.IO) { store.remove() }; token = ""; savedId = ""; pageId = expectedPageId.orEmpty(); tested = null; report = null } }) { Text("Remover") } }, dismissButton = { TextButton(onClick = { removeConfirm = false }) { Text("Cancelar") } })
}
