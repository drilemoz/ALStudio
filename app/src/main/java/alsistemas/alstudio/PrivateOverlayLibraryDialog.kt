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
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.text.style.TextOverflow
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
    var metadata by remember { mutableStateOf(emptyMap<String, OverlayLibraryMetadata>()) }
    var sizes by remember { mutableStateOf(emptyMap<String, Long>()) }
    var filter by remember { mutableStateOf(OverlayLibraryFilter.ALL) }
    var order by remember { mutableStateOf(OverlayLibraryOrder.IMPORTED) }
    var category by remember { mutableStateOf<String?>(null) }
    var categoryTarget by remember { mutableStateOf<File?>(null) }
    var newCategory by remember { mutableStateOf("") }
    var usage by remember { mutableStateOf<Map<String, List<OverlayLibraryUsage>>?>(null) }
    var total by remember { mutableStateOf(0L) }
    val latestActive by rememberUpdatedState(activeProjects)
    val latestAllowed by rememberUpdatedState(mutationsAllowed)
    var renameTarget by remember { mutableStateOf<File?>(null) }
    var deleteTarget by remember { mutableStateOf<File?>(null) }
    var detailsTarget by remember { mutableStateOf<File?>(null) }
    var newName by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var importOptions by remember { mutableStateOf(false) }
    var trim by remember { mutableStateOf(true) }
    var white by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    suspend fun refreshMetadata() {
        val files = entries
        metadata = withContext(Dispatchers.IO) { files.associate { it.name to PrivateOverlayLibrary.metadata(context, it.name) } }
    }
    suspend fun refresh() {
        val active = latestActive
        val files = withContext(Dispatchers.IO) { PrivateOverlayLibrary.entries(context) }
        val info = withContext(Dispatchers.IO) {
            files.associate { it.name to PrivateOverlayLibrary.displayName(context, it) } to files.sumOf { it.length() }
        }
        entries = files; names = info.first; total = info.second
        sizes = withContext(Dispatchers.IO) { files.associate { it.name to it.length() } }
        refreshMetadata()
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
                    importOptions = false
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
            TextButton(onClick = { importOptions = !importOptions }, enabled = !busy) {
                Text(if (importOptions) "Ocultar opções de importação" else "Importar mídia +")
            }
            if (importOptions) {
                Row { Checkbox(trim,{trim=it},enabled=!busy); Text("Remover margens transparentes",Modifier.padding(top=12.dp)) }
                Row { Checkbox(white,{white=it},enabled=!busy); Text("Fundo branco (imagens)",Modifier.padding(top=12.dp)) }
                OutlinedButton(onClick={picker.launch(arrayOf("image/*","video/*"))},enabled=!busy) { Text("Importar para biblioteca") }
            }
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(message.isNotBlank()) Text(message)
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Buscar mídia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val categories = remember(metadata) { OverlayLibraryOrganization.categories(metadata.values) }
            val categoryOptions = listOf(null, "") + categories
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                LibraryOptionMenu(filter, OverlayLibraryFilter.entries.toList(), { it.label }, { filter = it }, Modifier.weight(1f))
                LibraryOptionMenu(category, categoryOptions, { it?.ifBlank { "Sem categoria" } ?: "Categorias" }, { category = it }, Modifier.weight(1f))
                LibraryOptionMenu(if (filter == OverlayLibraryFilter.RECENT) OverlayLibraryOrder.RECENT else order, OverlayLibraryOrder.entries.toList(), { it.label }, { order = it }, Modifier.weight(1f), filter != OverlayLibraryFilter.RECENT)
            }
            val filtered = remember(entries, names, sizes, metadata, search, filter, category, order) {
                OverlayLibraryOrganization.select(entries, { it.name }, { names[it.name] ?: it.name },
                    { sizes[it.name] ?: 0L }, metadata, search, filter, category, order)
            }
            if (filtered.isEmpty() && !busy) Text("Nenhuma mídia encontrada.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${filtered.size} de ${entries.size} mídias", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                if (search.isNotEmpty() || filter != OverlayLibraryFilter.ALL || category != null || order != OverlayLibraryOrder.IMPORTED) {
                    TextButton(onClick = { search = ""; filter = OverlayLibraryFilter.ALL; category = null; order = OverlayLibraryOrder.IMPORTED }) { Text("Limpar filtros") }
                }
            }
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=240.dp)) {
                items(filtered,key={it.name}) { file ->
                    val used = usage?.get(file.name).orEmpty()
                    var menuOpen by remember { mutableStateOf(false) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick={
                            val uri = PrivateOverlayLibrary.uri(context,file)
                            PrivateOverlayLibrary.recordSelection(context, file.name)
                            onUse(uri)
                        },enabled=!busy && mutationsAllowed, modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrivateOverlayThumbnail(file)
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (metadata[file.name]?.favorite == true) Icon(Icons.Default.Star, "Favorita", Modifier.size(16.dp))
                                        Text(names[file.name] ?: file.name.take(12), maxLines = 2)
                                    }
                                    metadata[file.name]?.category?.takeIf { it.isNotBlank() }?.let {
                                        Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text("${file.extension.uppercase()} · ${android.text.format.Formatter.formatFileSize(context, file.length())}", style = MaterialTheme.typography.labelSmall)
                                    Text(when { usage == null -> "Uso não verificado"; used.isEmpty() -> "Sem referências locais"; else -> "Em uso · ${used.distinctBy { it.projectId }.size} projeto(s)" }, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }, enabled = !busy) { Icon(Icons.Default.MoreVert, contentDescription = "Gerenciar mídia") }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                val favorite = metadata[file.name]?.favorite == true
                                DropdownMenuItem(text = { Text(if (favorite) "Remover dos favoritos" else "Adicionar aos favoritos") }, onClick = {
                                    menuOpen = false
                                    operation { PrivateOverlayLibrary.setFavorite(context, file.name, !favorite); refreshMetadata() }
                                })
                                DropdownMenuItem(text = { Text("Alterar categoria") }, onClick = {
                                    menuOpen = false; newCategory = metadata[file.name]?.category.orEmpty(); categoryTarget = file
                                })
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
    categoryTarget?.let { file ->
        AlertDialog(onDismissRequest = { categoryTarget = null }, title = { Text("Categoria da mídia") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newCategory, { newCategory = it }, label = { Text("Categoria (vazio remove)") }, singleLine = true)
                    val options = listOf("") + OverlayLibraryOrganization.categories(metadata.values)
                    LibraryOptionMenu(newCategory, options, { it.ifBlank { "Sem categoria" } }, { newCategory = it }, Modifier.fillMaxWidth())
                }
            }, confirmButton = { TextButton(enabled = !busy && newCategory.trim().length <= 60, onClick = {
                val value = newCategory; categoryTarget = null
                operation { PrivateOverlayLibrary.setCategory(context, file.name, value); refreshMetadata() }
            }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = { categoryTarget = null }) { Text("Cancelar") } })
    }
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
private fun <T> LibraryOptionMenu(value: T, options: List<T>, label: (T) -> String,
    onSelect: (T) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        TextButton(onClick = { expanded = true }, enabled = enabled, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(label(value), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(label(option)) }, onClick = { expanded = false; onSelect(option) })
            }
        }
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
