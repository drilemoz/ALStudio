package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import androidx.core.content.FileProvider
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Private reusable media, independent from projects and MediaStore. */
internal object PrivateOverlayLibrary {
    private val mutex = Mutex()
    private fun directory(context: Context) = File(context.filesDir, "overlay_library_v1").apply { mkdirs() }
    fun entries(context: Context): List<File> = directory(context).listFiles().orEmpty()
        .filter { it.isFile && it.length() > 0 && it.name.matches(Regex("[a-f0-9]{64}\\.[a-z0-9]{1,8}")) }.sortedByDescending { it.lastModified() }
    fun uri(context: Context, file: File): Uri = FileProvider.getUriForFile(context, "${context.packageName}.diagnostics", file)
    private fun names(context: Context) = context.getSharedPreferences("overlay_library_names", Context.MODE_PRIVATE)
    fun displayName(context: Context, file: File): String =
        names(context).getString(file.name, null) ?: file.name.take(12)

    private fun organization(context: Context) = context.getSharedPreferences("overlay_library_organization", Context.MODE_PRIVATE)
    fun metadata(context: Context, id: String): OverlayLibraryMetadata = organization(context).let {
        OverlayLibraryMetadata(it.getBoolean("favorite:$id", false), it.getString("category:$id", "").orEmpty(),
            it.getLong("recent:$id", 0L))
    }

    suspend fun setFavorite(context: Context, id: String, value: Boolean) = withContext(Dispatchers.IO) {
        mutex.withLock {
            requireEntry(context, id)
            check(organization(context).edit().putBoolean("favorite:$id", value).commit()) { "Não foi possível salvar favorito" }
        }
    }

    suspend fun setCategory(context: Context, id: String, value: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            requireEntry(context, id)
            val clean = OverlayLibraryOrganization.cleanCategory(value)
            check(organization(context).edit().putString("category:$id", clean).commit()) { "Não foi possível salvar categoria" }
        }
    }

    // Selection is recorded before the dialog closes; not tied to its cancelled coroutine scope.
    fun recordSelection(context: Context, id: String) {
        organization(context).edit().putLong("recent:$id", System.currentTimeMillis()).apply()
    }

    private fun requireEntry(context: Context, id: String): File =
        entries(context).firstOrNull { it.name == id } ?: error("Mídia não encontrada na biblioteca")

    suspend fun rename(context: Context, id: String, name: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = requireEntry(context, id)
            val clean = name.trim()
            require(clean.isNotBlank() && clean.length <= 120 && clean.none { it.isISOControl() }) {
                "Informe um nome válido (até 120 caracteres)"
            }
            check(names(context).edit().putString(file.name, clean).commit()) { "Não foi possível salvar o nome" }
        }
    }

    suspend fun delete(context: Context, id: String, references: OverlayLibraryReferences,
        active: List<VideoProject>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val file = requireEntry(context, id)
            // Recheck persisted and active references immediately before deletion, not from the UI cache.
            check(PipDefaultsStore(context).load().logoId != id) { "Imagem definida como PiP padrão. Remova o vínculo nas Configurações antes de excluir." }
            val usage = references.scan(active)
            check(usage[id].isNullOrEmpty()) { "Mídia usada por projeto ou recuperação. Exclusão bloqueada." }
            check(file.delete()) { "Não foi possível excluir a mídia" }
            names(context).edit().remove(id).apply()
            organization(context).edit().remove("favorite:$id").remove("category:$id").remove("recent:$id").apply()
        }
    }

    suspend fun save(context: Context, source: Uri, trim: Boolean, white: Boolean): File = withContext(Dispatchers.IO) {
        mutex.withLock {
            val dir = directory(context)
            val mime = context.contentResolver.getType(source).orEmpty()
            require(mime.startsWith("image/") || mime.startsWith("video/")) { "Formato não reconhecido" }
            val ext = if (mime.startsWith("image/") && (trim || white)) "png" else
                android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.takeIf { it.matches(Regex("[a-z0-9]{1,8}")) } ?: error("Formato não reconhecido")
            // Serialized by the mutex: no other import can own these partial files.
            dir.listFiles()?.filter { it.isFile && it.name.startsWith("import-") && it.name.endsWith(".partial") }?.forEach { it.delete() }
            check(dir.usableSpace >= 32L * 1024 * 1024) { "Espaço insuficiente" }
            val temp = File.createTempFile("import-", ".partial", dir)
            try {
                if (mime.startsWith("image/") && (trim || white)) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    (context.contentResolver.openInputStream(source) ?: error("Não foi possível abrir a mídia")).use { BitmapFactory.decodeStream(it, null, bounds) }
                    require(bounds.outWidth > 0 && bounds.outHeight > 0 && bounds.outWidth.toLong() * bounds.outHeight <= 16_000_000L) { "Imagem grande demais para recorte" }
                    val bitmap = (context.contentResolver.openInputStream(source) ?: error("Não foi possível abrir a mídia")).use { BitmapFactory.decodeStream(it) } ?: error("Imagem inválida")
                    try {
                        var left = bitmap.width; var right = -1; var top = bitmap.height; var bottom = -1
                        if (trim) {
                            val row = IntArray(bitmap.width)
                            for (y in 0 until bitmap.height) {
                                currentCoroutineContext().ensureActive()
                                bitmap.getPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
                                for (x in row.indices) if (Color.alpha(row[x]) > 5) {
                                    left = minOf(left,x); right = maxOf(right,x); top = minOf(top,y); bottom = maxOf(bottom,y)
                                }
                            }
                        }
                        require(!trim || right >= left) { "Imagem totalmente transparente" }
                        val cropped = if (trim) Bitmap.createBitmap(bitmap,left,top,right-left+1,bottom-top+1) else bitmap
                        try {
                            val output = if (white) Bitmap.createBitmap(cropped.width,cropped.height,Bitmap.Config.ARGB_8888).also {
                                Canvas(it).apply { drawColor(Color.WHITE); drawBitmap(cropped,0f,0f,null) }
                            } else cropped
                            try { temp.outputStream().use { check(output.compress(Bitmap.CompressFormat.PNG,100,it)) } }
                            finally { if (output !== cropped) output.recycle() }
                        } finally { if (cropped !== bitmap) cropped.recycle() }
                    } finally { bitmap.recycle() }
                } else {
                    (context.contentResolver.openInputStream(source) ?: error("Não foi possível abrir a mídia")).use { input -> temp.outputStream().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) { currentCoroutineContext().ensureActive(); val n = input.read(buffer); if (n < 0) break
                            check(dir.usableSpace > n + 32L*1024*1024) { "Espaço insuficiente" }; output.write(buffer,0,n) }
                    } }
                }
                check(temp.length() > 0)
                check(dir.usableSpace >= 32L * 1024 * 1024) { "Espaço insuficiente" }
                val digest = MessageDigest.getInstance("SHA-256")
                temp.inputStream().use { input -> val buffer = ByteArray(128*1024); while (true) { currentCoroutineContext().ensureActive(); val n=input.read(buffer); if(n<0) break; digest.update(buffer,0,n) } }
                val hash = digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
                val existing = entries(context).firstOrNull { it.nameWithoutExtension == hash }
                existing ?: File(dir,"$hash.$ext").also { check(temp.renameTo(it)) { "Não foi possível guardar a mídia" } }
            } finally { temp.delete() }
        }
    }
}
