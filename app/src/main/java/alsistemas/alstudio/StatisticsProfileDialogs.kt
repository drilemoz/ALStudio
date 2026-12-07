package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable internal fun StatsBrandDialog(brand: StatsBrand?, busy: Boolean, error: String?, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable(brand?.id) { mutableStateOf(brand?.name.orEmpty()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (brand == null) "Nova marca" else "Renomear marca") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Agrupe os canais da mesma marca. Cada marca mantém seu próprio histórico.")
            OutlinedTextField(name, { if (it.length <= 80) name = it }, label = { Text("Nome da marca") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = { onSave(name) }, enabled = !busy && name.isNotBlank()) { Text(if (busy) "Salvando…" else "Salvar") } }, dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } })
}

@Composable internal fun StatsProfileDialog(brand: StatsBrand, platform: StatsPlatform, hasHistory: Boolean, busy: Boolean, error: String?, onDismiss: () -> Unit, onSave: (StatsProfile) -> Unit) {
    val old = brand.profiles[platform]
    var name by rememberSaveable(brand.id, platform.name) { mutableStateOf(old?.name ?: brand.name) }
    var url by rememberSaveable(brand.id, platform.name) { mutableStateOf(old?.url.orEmpty()) }
    val normalizedUrl = if (platform == StatsPlatform.YOUTUBE) YouTubeApiRules.profileUrl(url) else url
    val valid = StatsProfileRules.validUrl(platform, normalizedUrl)
    val locked = old != null && (hasHistory || old.youtubeChannelId != null)
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Perfil • ${platform.label}") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (platform == StatsPlatform.YOUTUBE) Text("Informe @canal, ID UC ou endereço público do seu canal. A chave API fica em Conexões de APIs.") else Text("Abra seu perfil público na plataforma, copie o endereço e cole abaixo. Remova parâmetros de rastreamento após ? e fragmentos após #. No Facebook, preserve ?id= quando for o identificador numérico do perfil. Use o link do canal, não de um vídeo ou do painel privado.")
            OutlinedTextField(name, { if (it.length <= 100) name = it }, label = { Text("Nome do canal / perfil") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { if (it.length <= 500) url = it }, label = { Text(if (platform == StatsPlatform.YOUTUBE) "@canal, ID ou link" else "Link público HTTPS") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), enabled = !busy && !locked, isError = url.isNotBlank() && !valid, modifier = Modifier.fillMaxWidth())
            if (hasHistory || locked) Text(if (old == null) "Ao salvar, você confirma que os registros anteriores pertencem a este perfil." else "O link está protegido porque há histórico. Para outra conta, crie outra marca.")
            old?.youtubeChannelId?.let { Text("ID YouTube vinculado: $it", style = MaterialTheme.typography.bodySmall) }
            Text("O link identifica o perfil e permite pesquisa complementar Gemini. Para a API oficial do YouTube, abra Estatísticas → Conexões de APIs. Não cole credenciais neste campo.", style = MaterialTheme.typography.bodySmall)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = { onSave(StatsProfile(platform, name, normalizedUrl)) }, enabled = !busy && name.isNotBlank() && valid) { Text(if (busy) "Salvando…" else "Salvar perfil") } }, dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancelar") } })
}
