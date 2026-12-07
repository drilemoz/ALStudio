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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun PrivateOverlayLibraryDialog(onDismiss: () -> Unit, onUse: (Uri) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("overlay_library_names", 0) }
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf(PrivateOverlayLibrary.entries(context)) }
    var search by remember { mutableStateOf("") }
    var trim by remember { mutableStateOf(true) }
    var white by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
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
                    entries = PrivateOverlayLibrary.entries(context)
                    message = "Mídia guardada. Arquivos idênticos são reutilizados."
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = e.message ?: "Não foi possível guardar a mídia" }
                finally { busy = false }
            }
        }
    }
    AlertDialog(onDismissRequest = { if (!busy) onDismiss() }, title = { Text("Biblioteca de marcas e PiPs") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Mídias privadas, disponíveis mesmo se o original for apagado.")
            Row { Checkbox(trim,{trim=it},enabled=!busy); Text("Remover margens transparentes",Modifier.padding(top=12.dp)) }
            Row { Checkbox(white,{white=it},enabled=!busy); Text("Fundo branco (imagens)",Modifier.padding(top=12.dp)) }
            OutlinedButton(onClick={picker.launch(arrayOf("image/*","video/*"))},enabled=!busy) { Text("Importar para biblioteca") }
            if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if(message.isNotBlank()) Text(message)
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Buscar mídia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            val filtered = entries.filter { (prefs.getString(it.name,null) ?: it.name).contains(search, ignoreCase = true) }
            Text("${filtered.size} de ${entries.size} mídias", style = MaterialTheme.typography.labelSmall)
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=240.dp)) {
                items(filtered,key={it.name}) { file ->
                    TextButton(onClick={onUse(PrivateOverlayLibrary.uri(context,file))},enabled=!busy) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrivateOverlayThumbnail(file)
                            Column(Modifier.weight(1f)) {
                                Text(prefs.getString(file.name,null) ?: file.name.take(12))
                                Text("${file.extension.uppercase()} · ${android.text.format.Formatter.formatFileSize(context, file.length())}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }, confirmButton={TextButton(onClick=onDismiss,enabled=!busy){Text("Fechar")}})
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
