package alsistemas.alstudio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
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
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=240.dp)) {
                items(entries,key={it.name}) { file ->
                    TextButton(onClick={onUse(PrivateOverlayLibrary.uri(context,file))},enabled=!busy) {
                        Text(prefs.getString(file.name,null) ?: file.name.take(12))
                    }
                }
            }
        }
    }, confirmButton={TextButton(onClick=onDismiss,enabled=!busy){Text("Fechar")}})
}
