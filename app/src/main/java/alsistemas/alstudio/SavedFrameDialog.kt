package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
internal fun SavedFrameDialog(uri: Uri, onClose: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(onDismissRequest = onClose, shape = ALStudioShapes.dialog,
        title = { Text("Quadro salvo") },
        text = { Text("PNG salvo em " + MediaOutputFolders.imageLabel + ".") },
        confirmButton = {
            TextButton(onClick = {
                try {
                    val readable = if (uri.scheme == "file") {
                        val path = requireNotNull(uri.path)
                        FileProvider.getUriForFile(context, context.packageName + ".diagnostics", File(path))
                    } else uri
                    val intent = Intent(Intent.ACTION_VIEW)
                        .setDataAndType(readable, "image/png")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    context.startActivity(intent)
                    onClose()
                } catch (_: Exception) {
                    Toast.makeText(context, "Imagem salva, mas não foi possível abrir um visualizador.",
                        Toast.LENGTH_LONG).show()
                }
            }) { Text("Abrir imagem") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Fechar") } })
}
