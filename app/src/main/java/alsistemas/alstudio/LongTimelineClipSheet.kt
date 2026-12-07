package alsistemas.alstudio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LongTimelineClipSheet(clips: List<Clip>, position: Long,
    onDismiss: () -> Unit, onChoose: (String, Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    val starts = remember(clips) { LongTimelineNavigation.starts(clips.map { it.durationMs }) }
    val current = starts.indexOfLast { it <= position }
    val visible = remember(clips, query) { clips.withIndex().filter {
        query.isBlank() || it.value.title.contains(query.trim(), ignoreCase = true) ||
            (it.index + 1).toString() == query.trim()
    } }
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            Text("Navegar pelos clipes", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true,
                label = { Text("Buscar nome ou número") }, modifier = Modifier.fillMaxWidth())
            Text("${visible.size} de ${clips.size} clipes", style = MaterialTheme.typography.labelMedium)
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                itemsIndexed(visible, key = { _, item -> item.value.id }) { _, item ->
                    val index = item.index
                    val clip = item.value
                    ListItem(headlineContent = { Text("${index + 1}. ${clip.title}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = { Text("${formatPipMs(starts[index])} · ${formatPipMs(clip.durationMs)}${if (index == current) " · Atual" else ""}") },
                        modifier = Modifier.clickable { onChoose(clip.id, starts[index]) })
                }
            }
        }
    }
}
