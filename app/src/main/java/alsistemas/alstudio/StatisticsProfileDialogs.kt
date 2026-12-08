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

@Composable internal fun StatsProfileDialog(brand: StatsBrand, platform: StatsPlatform, hasHistory: Boolean, busy: Boolean, error: String?, onDismiss: () -> Unit, onSave: (StatsProfile) -> Unit, addingAccount: Boolean = false) {
    val old = if (addingAccount) null else brand.profiles[platform]
    var name by rememberSaveable(brand.id, platform.name, addingAccount) { mutableStateOf(old?.name ?: if (addingAccount) "" else brand.name) }
    var url by rememberSaveable(brand.id, platform.name, addingAccount) { mutableStateOf(old?.url.orEmpty()) }
    val normalizedUrl = when {
        platform == StatsPlatform.YOUTUBE -> YouTubeApiRules.profileUrl(url)
        platform == StatsPlatform.TIKTOK -> TikTokDisplayRules.profileUrl(StatsProfileRules.cleanSharedUrl(platform, url))
        platform == StatsPlatform.FACEBOOK && url.trim().matches(Regex("[0-9]{1,30}")) -> "https://www.facebook.com/profile.php?id=${url.trim()}"
        else -> StatsProfileRules.cleanSharedUrl(platform, url)
    }
    val valid = StatsProfileRules.validUrl(platform, normalizedUrl) && (platform != StatsPlatform.YOUTUBE || YouTubeApiRules.channel(normalizedUrl) != null || normalizedUrl == old?.url) && (platform != StatsPlatform.TIKTOK || TikTokDisplayRules.username(normalizedUrl) != null || normalizedUrl == old?.url)
    val locked = old != null && (hasHistory || old.youtubeChannelId != null)
    StatsCompactDialog(if (addingAccount) "Nova conta • ${platform.label}" else "Perfil • ${platform.label}", onDismiss, busy, help = {
        Text(if (platform == StatsPlatform.YOUTUBE) "Informe @canal, ID UC ou endereço público do seu canal." else if (platform == StatsPlatform.FACEBOOK) "Informe o ID numérico da Página ou o link público. O ID gera um endereço canônico para identificar o perfil, sem precisar copiar um link." else "Copie o endereço público do perfil, sem parâmetros de rastreamento ou fragmentos.")
        Text("Não cole chaves nem tokens. As credenciais ficam em Conexões de APIs.", style = MaterialTheme.typography.bodySmall)
        old?.youtubeChannelId?.let { StatsCopyValue("ID YouTube vinculado", it) }
    }, footer = {
        TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Cancelar") }
        Button(onClick = { onSave(StatsProfile(platform, name, normalizedUrl)) }, enabled = !busy && name.isNotBlank() && valid, modifier = Modifier.weight(1f)) { Text(if (busy) "Salvando…" else "Salvar perfil") }
    }) {
        StatsPasteField(name, { if (it.length <= 100) name = it }, "Nome do canal / perfil", enabled = !busy)
        StatsPasteField(url, { if (it.length <= 500) url = it }, when (platform) { StatsPlatform.YOUTUBE -> "@canal, ID ou link"; StatsPlatform.FACEBOOK -> "ID da Página ou link"; StatsPlatform.TIKTOK -> "@usuário ou link público"; else -> "Link público HTTPS" }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), enabled = !busy && !locked, isError = url.isNotBlank() && !valid)
        if (hasHistory || locked) Text(if (old == null) "Ao salvar, você confirma que os registros anteriores pertencem a este perfil." else "O link está protegido porque há histórico. Para outra conta, use Adicionar conta.", style = MaterialTheme.typography.bodySmall)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
