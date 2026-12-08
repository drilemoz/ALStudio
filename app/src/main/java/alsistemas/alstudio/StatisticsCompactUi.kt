package alsistemas.alstudio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** Compact scrollable content, persistent title/footer, no credential persistence. */
@Composable internal fun StatsCompactDialog(title: String, onDismiss: () -> Unit, busy: Boolean = false,
    help: (@Composable () -> Unit)? = null, footer: @Composable RowScope.() -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    var showHelp by remember { mutableStateOf(false) }
    val maxHeight = (LocalConfiguration.current.screenHeightDp * .86f).dp
    Dialog(onDismissRequest = { if (!busy) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = !busy, dismissOnClickOutside = !busy)) {
        Surface(Modifier.fillMaxWidth(.94f).heightIn(max = maxHeight), shape = MaterialTheme.shapes.extraLarge, tonalElevation = 3.dp) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    if (help != null) IconButton(onClick = { showHelp = !showHelp }) { Icon(Icons.Default.HelpOutline, "Informações") }
                    IconButton(onClick = onDismiss, enabled = !busy) { Icon(Icons.Default.Close, "Fechar") }
                }
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showHelp && help != null) Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { help() }
                    }
                    content()
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically, content = footer)
            }
        }
    }
}

@Composable internal fun StatsPasteField(value: String, onValueChange: (String) -> Unit, label: String,
    enabled: Boolean = true, secret: Boolean = false, isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(value, onValueChange, label = { Text(label) }, singleLine = true,
        enabled = enabled, isError = isError, keyboardOptions = keyboardOptions,
        visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(), trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (secret) IconButton(onClick = { visible = !visible }, enabled = enabled) {
                    Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility, if (visible) "Ocultar" else "Mostrar")
                }
                IconButton(onClick = {
                    val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    runCatching { clip?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString() }.getOrNull()?.let { onValueChange(it.trim()) }
                }, enabled = enabled) { Icon(Icons.Default.ContentPaste, "Colar $label") }
            }
        })
}

@Composable internal fun StatsCopyValue(label: String, value: String) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(label, style = MaterialTheme.typography.labelSmall); Text(value, style = MaterialTheme.typography.bodySmall) }
        IconButton(onClick = { (context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText(label, value)) }) { Icon(Icons.Default.ContentCopy, "Copiar $label") }
    }
}

@Composable internal fun StatsHelpFooter(label: String = "Como conseguir a API?", onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.HelpOutline, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(label) }
}

@Composable internal fun StatsActionRow(label: String, subtitle: String? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(label, style = MaterialTheme.typography.bodyLarge); subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) } }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable internal fun StatisticsConnectionsDialog(onDismiss: () -> Unit, openYouTube: () -> Unit, openAnalytics: () -> Unit,
    openFacebook: () -> Unit, openTikTok: () -> Unit, openGemini: () -> Unit, openGuide: () -> Unit, youtubeBound: Boolean) {
    var showIdentity by remember { mutableStateOf(false) }
    StatsCompactDialog("Conexões de APIs", onDismiss) {
        StatsActionRow("Identificação do aplicativo", "Pacote, SHA-1 e SHA-256") { showIdentity = true }
        HorizontalDivider()
        StatsActionRow("YouTube Data API", "Chave API • inscritos, views e vídeos", onClick = openYouTube)
        HorizontalDivider()
        StatsActionRow("YouTube Analytics", if (youtubeBound) "OAuth • tempo assistido e retenção" else "Confirme o canal pela API primeiro", enabled = youtubeBound, onClick = openAnalytics)
        HorizontalDivider()
        StatsActionRow("Facebook", "Meta Graph API", onClick = openFacebook)
        HorizontalDivider()
        StatsActionRow("TikTok", "Display API • OAuth de usuário", onClick = openTikTok)
        HorizontalDivider()
        StatsActionRow("Gemini", "Pesquisa e análise", onClick = openGemini)
        HorizontalDivider()
        Text("Instagram • integração planejada", style = MaterialTheme.typography.bodySmall)
        Text("Kwai e Clapper • coleta complementar", style = MaterialTheme.typography.bodySmall)
        StatsHelpFooter("Como conseguir as APIs?", openGuide)
    }
    if (showIdentity) AppIdentityDialog { showIdentity = false }
}
