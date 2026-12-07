package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun NarrationScenePlannerDialog(project: VideoProject, draft: StandaloneVoiceDraft,
    onClose: () -> Unit, onOpenScript: () -> Unit) {
    var density by remember { mutableIntStateOf(50) }
    var useChapters by remember { mutableStateOf(draft.chapters.value.isNotEmpty()) }
    val text = if (useChapters) remember(draft.chapters.value) {
        draft.chapters.value.joinToString("\n\n") { it.text }
    } else draft.text.value
    val windows = remember(project.clips) { project.clips.map { it.durationMs } }
    val style = draft.style.value
    val tone = remember(text, draft.tone.value) {
        VoiceStudioPlan.tones.firstOrNull { draft.tone.value?.first == text && it.preset == draft.tone.value?.second }
            ?: VoiceStudioPlan.suggest(text)
    }
    val clipboard = LocalClipboardManager.current
    val invalid = when {
        text.isBlank() -> "Escreva ou restaure um roteiro antes de planejar."
        text.length > NarrationScenePlanner.MAX_TEXT -> "O texto excede 120.000 caracteres. Planeje partes menores."
        windows.isEmpty() || windows.size > VoiceStudioPlan.MAX_SCENES || windows.any { it !in 1..(Long.MAX_VALUE / 1000) } -> "Planeje projetos de 1 a 160 clipes por vez."
        else -> null
    }
    val plan by produceState<NarrationScenePlanner.Plan?>(null, text, windows, density, style, tone) {
        value = null
        if (invalid == null) value = withContext(Dispatchers.Default) {
            NarrationScenePlanner.plan(text, windows, density, style, tone)
        }
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Planejar narração") }, text = {
        LazyColumn(Modifier.heightIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text("Estimativa local por clipe. Não altera o roteiro, os áudios nem a linha do tempo.")
                if (draft.chapters.value.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(selected = !useChapters, onClick = { useChapters = false }, label = { Text("Roteiro atual") })
                        FilterChip(selected = useChapters, onClick = { useChapters = true }, label = { Text("Capítulos") })
                    }
                }
                Text("Ocupação desejada pela voz", style = MaterialTheme.typography.titleSmall)
                NarrationScenePlanner.densities.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { pct -> FilterChip(selected = density == pct, onClick = { density = pct },
                            label = { Text("$pct%") }) }
                    }
                }
                Text("Meta para deixar espaço ao ambiente; não corta nem redistribui o texto. Ritmo estimado: ${if (style == VoiceStudioPlan.AUTO) tone.label else style}.",
                    style = MaterialTheme.typography.bodySmall)
                if (invalid != null) Text(invalid, color = MaterialTheme.colorScheme.error)
                else if (plan == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            plan?.let { result ->
                item {
                    Text("${result.words} palavras · vídeo ${formatMs(result.totalMs)}", style = MaterialTheme.typography.titleSmall)
                    Text("Fala estimada: ${formatMs(result.estimatedMs)} · meta: ${formatMs(result.budgetMs)}")
                    if (result.overBudget) Text("Roteiro acima da meta de fala. Reduza o texto ou aumente a ocupação.", color = MaterialTheme.colorScheme.error)
                    if (result.overSceneCount > 0) Text("${result.overSceneCount} clipe(s) não comportam a fala estimada. Revise a divisão.", color = MaterialTheme.colorScheme.error)
                    Text("Sugestões não consideram áudio já ocupado, transições ou o conteúdo visual. A duração real só é conhecida após gerar o WAV.", style = MaterialTheme.typography.bodySmall)
                }
                items(result.scenes, key = { it.index }) { scene ->
                    HorizontalDivider()
                    Text("Clipe ${scene.index + 1} · ${formatMs(scene.startMs)} – ${formatMs(scene.startMs + scene.windowMs)}", style = MaterialTheme.typography.titleSmall)
                    if (scene.text.isBlank()) Text("Som ambiente / sem fala sugerida.", style = MaterialTheme.typography.bodySmall)
                    else {
                        Text("Fala ${formatMs(scene.estimateMs)} / meta ${formatMs(scene.budgetMs)}" +
                            if (scene.exceedsScene) " · sem encaixe" else " · início sugerido ${formatMs(scene.suggestedStartMs)}",
                            style = MaterialTheme.typography.bodySmall)
                        if (scene.exceedsBudget) Text(if (scene.exceedsScene) "Excede a cena" else "Excede a meta de fala", color = MaterialTheme.colorScheme.error)
                        Text(scene.text.take(280) + if (scene.text.length > 280) "…" else "", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { clipboard.setText(AnnotatedString(scene.text)) }) { Text("Copiar trecho completo") }
                    }
                }
            }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Fechar") } },
        dismissButton = { TextButton(onClick = onOpenScript) { Text("Abrir roteiro") } })
}
