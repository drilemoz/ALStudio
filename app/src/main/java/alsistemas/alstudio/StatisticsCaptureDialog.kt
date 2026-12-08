package alsistemas.alstudio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable internal fun StatisticsCaptureDialog(brand: StatsBrand, profile: StatsProfile, onDismiss: () -> Unit,
    onSave: suspend (StatsSnapshot) -> Unit) {
    val context = LocalContext.current
    val client = remember(context) { StatisticsCaptureClient(context) }
    val scope = rememberCoroutineScope()
    var image by remember { mutableStateOf<Uri?>(null) }
    var result by remember { mutableStateOf<StatsCaptureResult?>(null) }
    var consent by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var status by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("") }
    var views by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var model by remember { mutableStateOf(StatsSearchPolicy.DEFAULT_MODEL) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) { image = uri; result = null; consent = false; confirmed = false; audience = ""; views = ""; date = ""; status = "" }
    }
    DisposableEffect(client) { onDispose { job?.cancel(); client.cancel() } }
    val timestamp = StatisticsCaptureRules.date(date, System.currentTimeMillis())
    val valid = StatisticsCaptureRules.validField(audience) && StatisticsCaptureRules.validField(views) && (audience.isNotEmpty() || views.isNotEmpty())
    StatsCompactDialog("Captura • ${profile.platform.label}", onDismiss, busy || saving, help = {
        Text("Abra as estatísticas do canal, tire um print e selecione PNG, JPEG ou WebP de até 6 MB. Recorte informações privadas e credenciais antes de enviar. A imagem será enviada ao Gemini somente ao tocar em Ler captura. Confira o perfil, os números e a data real do print. Dados por período e abreviados não devem ser salvos como totais exatos.")
    }, footer = {
        if (busy) TextButton(onClick = { job?.cancel(); client.cancel(); status = "Cancelado." }) { Text("Cancelar leitura") }
        else if (result != null) Button(onClick = {
            val at = timestamp ?: return@Button
            saving = true; status = ""
            scope.launch {
                try { onSave(StatsSnapshot(profile.platform, at, StatisticsCaptureRules.exact(audience), StatisticsCaptureRules.exact(views), brand.id, "capture")) }
                catch (e: CancellationException) { throw e }
                catch (_: Exception) { status = "Não foi possível salvar o registro." }
                finally { saving = false }
            }
        }, enabled = !saving && confirmed && valid && timestamp != null) { Text("Salvar totais") }
    }) {
        Text("${brand.name} • ${profile.name}", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !busy && !saving, modifier = Modifier.fillMaxWidth()) { Text(if (image == null) "Selecionar captura" else "Trocar captura") }
        if (image != null) Text("Imagem selecionada • uma por consulta", style = MaterialTheme.typography.bodySmall)
        Text("Modelo Gemini", style = MaterialTheme.typography.labelMedium)
        var menu by remember { mutableStateOf(false) }
        Box {
            OutlinedButton(onClick = { menu = true }, enabled = !busy && !saving) { Text(model) }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                StatsSearchPolicy.models.forEach { m -> DropdownMenuItem(text = { Text(m) }, onClick = { model = m; menu = false; result = null; confirmed = false }) }
            }
        }
        Row { Checkbox(consent, { consent = it }, enabled = !busy && !saving); Text("Autorizo enviar esta imagem ao Gemini. Pode consumir cota/tokens.", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodySmall) }
        Button(onClick = {
            val selected = image ?: return@Button
            result = null; confirmed = false; audience = ""; views = ""; date = ""; busy = true; status = "Lendo captura…"
            job = scope.launch {
                try {
                    val r = client.read(profile, selected, model) { wait -> status = "Aguardando cota local: ${wait / 1000 + 1}s" }
                    result = r; audience = r.audience?.toString().orEmpty(); views = r.views?.toString().orEmpty(); status = ""
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { status = e.message?.take(180) ?: "Falha na leitura." }
                finally { busy = false }
            }
        }, enabled = image != null && consent && !busy && !saving, modifier = Modifier.fillMaxWidth()) { Text("Ler captura") }
        if (busy || saving) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
        result?.let { r ->
            HorizontalDivider()
            Text("Conta lida: ${r.account}", style = MaterialTheme.typography.titleSmall)
            Text("Leitura: ${statsDate(r.at)} • Tokens: ${r.tokens ?: "—"}", style = MaterialTheme.typography.labelSmall)
            Text(r.report, style = MaterialTheme.typography.bodyMedium)
            Text("Revise os totais exatos. Outras métricas são apenas exibidas nesta versão.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(audience, { audience = it.take(19); confirmed = false }, label = { Text(profile.platform.audienceLabel) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, enabled = !saving, modifier = Modifier.fillMaxWidth(), isError = !StatisticsCaptureRules.validField(audience))
            OutlinedTextField(views, { views = it.take(19); confirmed = false }, label = { Text("Visualizações totais cumulativas") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, enabled = !saving, modifier = Modifier.fillMaxWidth(), isError = !StatisticsCaptureRules.validField(views))
            OutlinedTextField(date, { date = it.take(16); confirmed = false }, label = { Text("Data/hora do print (dd/MM/aaaa HH:mm)") }, singleLine = true, enabled = !saving, modifier = Modifier.fillMaxWidth(), isError = date.isNotEmpty() && timestamp == null)
            TextButton(onClick = { date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date()); confirmed = false }, enabled = !saving) { Text("Usar horário atual (print de agora)") }
            Row { Checkbox(confirmed, { confirmed = it }, enabled = !saving); Text("Conferi a conta, a data e os totais exatos na imagem.", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodySmall) }
        }
    }
}
