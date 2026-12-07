package alsistemas.alstudio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.util.Size
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun PrivateOverlayLibraryDialog(references: OverlayLibraryReferences,
    activeProjects: List<VideoProject>, mutationsAllowed: Boolean,
    onDismiss: () -> Unit, onUse: (Uri) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("overlay_library_names", 0) }
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf(emptyList<File>()) }
    var names by remember { mutableStateOf(emptyMap<String, String>()) }
    var usage by remember { mutableStateOf<Map<String, List<OverlayLibraryUsage>>?>(null) }
    var total by remember { mutableStateOf(0L) }
    val latestActive by rememberUpdatedState(activeProjects)
    val latestAllowed by rememberUpdatedState(mutationsAllowed)
    var renameTarget by remember { mutableStateOf<File?>(null) }
    var deleteTarget by remember { mutableStateOf<File?>(null) }
    var detailsTarget by remember { mutableStateOf<File?>(null) }
    var newName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var trim by remember { mutableStateOf(true) }
    var white by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    suspend fun refresh() {
        val active = latestActive
        val files = withContext(Dispatchers.IO) { PrivateOverlayLibrary.entries(context) }
        val info = withContext(Dispatchers.IO) {
            files.associate { it.name to PrivateOverlayLibrary.displayName(context, it) } to files.sumOf { it.length() }
        }
        entries = files; names = info.first; total = info.second
        usage = null
        try { usage = withContext(Dispatchers.IO) { references.scan(active) } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = "Não foi possível verificar projetos e backups. Exclusão bloqueada." }
    }
    fun operation(action: suspend () -> Unit) {
        if (busy) return
        busy = true; message = ""
        scope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = e.message ?: "Não foi possível concluir a operação" }
            finally { busy = false }
        }
    }
    LaunchedEffect(Unit) {
        try { refresh() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = "Não foi possível carregar a biblioteca" }
        finally { busy = false }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && !busy) {
            busy = true
            scope.launch {
                try {
                    val name = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),null,null,null)?.use { if(it.moveToFirst()) it.getString(0) else null } }.getOrNull() }
                    val file = PrivateOverlayLibrary.save(context,uri,trim,white)
                    if (!prefs.contains(file.name)) {
                        val suffix = when {
                            white && trim && file.extension == "png" -> " · recorte + branco"
                            white && file.extension == "png" -> " · branco"
                            trim && file.extension == "png" -> " · recortado"
                            else -> ""
                        }
                        prefs.edit().putString(file.name,(name ?: "Mídia ${file.name.take(8)}") + suffix).apply()
                    }
                    message = "Mídia guardada. Arquivos idênticos são reutilizados."
                    refresh()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = e.message ?: "Não foi possível guardar a mídia" }
                finally { busy = false }
            }
        }
    }
    AlertDialog(onDismissRequest = { if (!busy) onDismiss() }, title = { Text("Biblioteca de marcas e PiPs") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${entries.size} mídias · ${android.text.format.Formatter.formatFileSize(context,total)} em armazenamento privado", style = MaterialTheme.typography.bodySmall)
            Row { Checkbox(trim,{trim=it},enabled=!busy); Text("Remover margens transparentes",Modifier.padding(top=12.dp)) }
            Row { Checkbox(white,{white=it},enabled=!busy); Text("Fundo branco (imagens)",Modifier.padding(top=12.dp)) }
            OutlinedButton(onClick={picker.launch(arrayOf("image/*","video/*"))},enabled=!busy) { Text("Importar para biblioteca") }
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(message.isNotBlank()) Text(message)
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Buscar mídia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val filtered = entries.filter { (names[it.name] ?: it.name).contains(search, ignoreCase = true) }
            Text("${filtered.size} de ${entries.size} mídias", style = MaterialTheme.typography.labelSmall)
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=240.dp)) {
                items(filtered,key={it.name}) { file ->
                    val used = usage?.get(file.name).orEmpty()
                    var menuOpen by remember { mutableStateOf(false) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick={onUse(PrivateOverlayLibrary.uri(context,file))},enabled=!busy && mutationsAllowed, modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrivateOverlayThumbnail(file)
                                Column(Modifier.weight(1f)) {
                                    Text(names[file.name] ?: file.name.take(12), maxLines = 2)
                                    Text("${file.extension.uppercase()} · ${android.text.format.Formatter.formatFileSize(context, file.length())}", style = MaterialTheme.typography.labelSmall)
                                    Text(when { usage == null -> "Uso não verificado"; used.isEmpty() -> "Sem referências locais"; else -> "Em uso · ${used.distinctBy { it.projectId }.size} projeto(s)" }, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }, enabled = !busy) { Icon(Icons.Default.MoreVert, contentDescription = "Gerenciar mídia") }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("Renomear") }, onClick = {
                                    menuOpen = false; newName = names[file.name] ?: file.name.take(12); renameTarget = file
                                })
                                DropdownMenuItem(text = { Text("Ver projetos e backups") }, onClick = { menuOpen = false; detailsTarget = file })
                                DropdownMenuItem(text = { Text(if (used.isEmpty()) "Excluir" else "Excluir (em uso)") },
                                    enabled = usage != null && used.isEmpty() && mutationsAllowed,
                                    onClick = { menuOpen = false; deleteTarget = file })
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }, confirmButton={TextButton(onClick=onDismiss,enabled=!busy){Text("Fechar")}})
    renameTarget?.let { file ->
        AlertDialog(onDismissRequest = { renameTarget = null }, title = { Text("Renomear mídia") },
            text = { OutlinedTextField(newName, { newName = it }, label = { Text("Nome de exibição") }, singleLine = true) },
            confirmButton = { TextButton(enabled = !busy && newName.isNotBlank() && newName.trim().length <= 120, onClick = {
                val name = newName; renameTarget = null
                operation { PrivateOverlayLibrary.rename(context, file.name, name); message = "Nome atualizado."; refresh() }
            }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancelar") } })
    }
    detailsTarget?.let { file ->
        AlertDialog(onDismissRequest = { detailsTarget = null }, title = { Text("Projetos que utilizam a mídia") },
            text = {
                val used = usage?.get(file.name).orEmpty()
                if (usage == null) Text("Referências não verificadas. Exclusão bloqueada.")
                else if (used.isEmpty()) Text("Nenhum projeto, rascunho ou backup local utiliza esta mídia.")
                else LazyColumn(Modifier.heightIn(max = 260.dp)) {
                    items(used.groupBy { it.projectId }.values.toList()) { group ->
                        Column(Modifier.padding(vertical = 6.dp)) {
                            Text(group.first().title)
                            Text(group.map { it.source }.distinct().joinToString(" · "), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { detailsTarget = null }) { Text("Fechar") } })
    }
    deleteTarget?.let { file ->
        AlertDialog(onDismissRequest = { deleteTarget = null }, title = { Text("Excluir mídia privada?") },
            text = { Text("Excluir definitivamente '${names[file.name] ?: file.name.take(12)}' da biblioteca? O original não será alterado. As referências serão verificadas novamente.") },
            confirmButton = { TextButton(enabled = !busy && mutationsAllowed, onClick = {
                deleteTarget = null
                operation {
                    check(latestAllowed) { "Aguarde a operação do editor terminar." }
                    try { PrivateOverlayLibrary.delete(context, file.name, references, latestActive) }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) { refresh(); throw e }
                    message = "Mídia excluída da biblioteca."
                    refresh()
                }
            }) { Text("Excluir", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancelar") } })
    }
}

@Composable
private fun PrivateOverlayThumbnail(file: File) {
    val bitmap by produceState<Bitmap?>(null, file.name) {
        value = withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, bounds)
                if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 160) sample *= 2
                    BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
                } else if (Build.VERSION.SDK_INT >= 29) {
                    ThumbnailUtils.createVideoThumbnail(file, Size(96, 96), null)
                } else null
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { null }
        }
    }
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
            ?: Text(file.extension.uppercase(), style = MaterialTheme.typography.labelSmall)
    }
}
