package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Single standalone entry; existing engines retain consent, lifecycle and export handling. */
@Composable
internal fun UnifiedVoiceCenterScreen(tab: Int, onTab: (Int) -> Unit, onBack: () -> Unit,
    onGenerate: () -> Unit, onCatalog: () -> Unit, onOffline: (String) -> Unit,
    onGeminiSettings: () -> Unit) {
    val active = tab.coerceIn(0, 2)
    var settings by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Heading("Central de voz", onBack) {
            Box {
                IconButton(onClick = { settings = true }) { Icon(Icons.Default.Settings, "Configurações de voz") }
                DropdownMenu(expanded = settings, onDismissRequest = { settings = false }) {
                    DropdownMenuItem(text = { Text("Motores offline e modelos") },
                        onClick = { settings = false; onOffline("settings") })
                    DropdownMenuItem(text = { Text("Google Gemini · API") },
                        onClick = { settings = false; onGeminiSettings() })
                }
            }
        }
        TabRow(selectedTabIndex = active) {
            listOf("Gerar áudio", "Minhas vozes", "Catálogo").forEachIndexed { index, label ->
                Tab(selected = active == index, onClick = { onTab(index) }, text = { Text(label) })
            }
        }
        key(active) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (active) {
                    0 -> {
                        Text("Escolha o motor para gerar áudio.", style = MaterialTheme.typography.bodyMedium)
                        ItemCard(Icons.Default.RecordVoiceOver, "Google Gemini", "Texto para voz · usa internet e API", onClick = onGenerate)
                        ItemCard(Icons.Default.GraphicEq, "Pocket TTS / Sherpa", "Laboratório offline · teste vozes cadastradas") { onOffline("lab") }
                        Text("A síntese só começa após sua confirmação na ferramenta escolhida.", style = MaterialTheme.typography.bodySmall)
                    }
                    1 -> {
                        ItemCard(Icons.Default.FolderOpen, "Minhas vozes", "Clonar, renomear, testar e gerenciar referências") { onOffline("library") }
                    }
                    else -> {
                        ItemCard(Icons.Default.RecordVoiceOver, "Vozes Google", "Catálogo Gemini, favoritos e prévias", onClick = onCatalog)
                    }
                }
            }
        }
        VoiceDownloadStatus()
    }
}
