package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.AtomicFile
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

object CoverAssets {
    private fun folder(context: Context) = File(context.filesDir, "cover-assets").apply { mkdirs() }
    private fun file(context: Context, name: String): File {
        require(name.matches(Regex("[a-f0-9-]{36}\\.img"))) { "Referência inválida" }
        return File(folder(context), name)
    }
    fun read(context: Context, name: String): ByteArray {
        val f = file(context, name)
        require(f.length() in 12L..CoverFormat.MAX_BYTES.toLong()) { "Capa ausente ou inválida" }
        return f.readBytes().also { CoverFormat.mime(it) }
    }
    fun importImage(context: Context, uri: Uri): Pair<String, Bitmap> {
        val data = requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
            val output = ByteArrayOutputStream(); val buf = ByteArray(32 * 1024)
            while (true) {
                val n = input.read(buf); if (n < 0) break
                require(output.size() + n <= CoverFormat.MAX_BYTES) { "A imagem deve ter até 4 MB" }
                output.write(buf, 0, n)
            }
            output.toByteArray()
        }
        return importBytes(context, data)
    }
    fun importBytes(context: Context, data: ByteArray): Pair<String, Bitmap> {
        CoverFormat.mime(data)
        val bitmap = requireNotNull(coverThumbnail(data)) { "Não foi possível ler a imagem" }
        val name = "${UUID.randomUUID()}.img"
        val atomic = AtomicFile(file(context, name)); val stream = atomic.startWrite()
        try { stream.write(data); atomic.finishWrite(stream) } catch (e: Exception) { atomic.failWrite(stream); throw e }
        return name to bitmap
    }
    fun remove(context: Context, name: String) { runCatching { file(context, name).delete() } }
    fun prune(context: Context, keep: Set<String>) {
        // Called only after persisting a new immutable batch. Do not invalidate a paused batch.
        runCatching { folder(context).listFiles()?.filter { it.name.matches(Regex("[a-f0-9-]{36}\\.img")) && it.name !in keep }?.forEach { it.delete() } }
    }
}

internal fun coverThumbnail(bytes: ByteArray): Bitmap? {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
    if (o.outWidth !in 1..12000 || o.outHeight !in 1..12000) return null
    var sample = 1
    while (maxOf(o.outWidth, o.outHeight) / sample > 256) sample *= 2
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
}

/** Memory-only bounded cache, recreated on each library scan. */
class CoverCache(private val context: Context) {
    private val cache = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }
    private val permits = Semaphore(2)
    suspend fun get(song: Song): Bitmap? = withContext(Dispatchers.IO) {
        if (song.hasCover == false) return@withContext null
        val key = song.uri.toString() + ":${song.modified}:${song.size}"
        cache.get(key)?.let { return@withContext it }
        permits.withPermit {
            cache.get(key) ?: runCatching {
                val mm = MediaMetadataRetriever()
                try { mm.setDataSource(context, song.uri); mm.embeddedPicture?.let(::coverThumbnail) }
                finally { mm.release() }
            }.getOrNull()?.also { cache.put(key, it) }
        }
    }
}

@Composable fun SongCover(song: Song, cache: CoverCache, modifier: Modifier = Modifier.size(48.dp)) {
    val bitmap by produceState<Bitmap?>(null, song.uri, song.modified, song.size, cache) {
        value = null; value = cache.get(song)
    }
    CoverTile(bitmap, modifier)
}

@Composable internal fun CoverTile(bitmap: Bitmap?, modifier: Modifier) {
    Surface(modifier.clip(RoundedCornerShape(9.dp)), color = MaterialTheme.colorScheme.primaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = "Capa", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(painterResource(R.drawable.ic_album), contentDescription = "Sem miniatura", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(26.dp))
        }
    }
}

@Composable fun CoverDialog(songs: List<Song>, cache: CoverCache, context: Context, onDismiss: () -> Unit, onSave: (List<Plan>) -> Unit) {
    val eligible = remember(songs) { songs.filter { it.supportsTagEditing() } }
    var imported by remember { mutableStateOf<Pair<String, Bitmap>?>(null) }
    var remove by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            loading = true; error = ""
            scope.launch {
                try { imported = withContext(Dispatchers.IO) { CoverAssets.importImage(context, uri) }; remove = false }
                catch (e: Exception) { error = e.message ?: "Imagem indisponível" }
                finally { loading = false }
            }
        }
    }
    AlertDialog(onDismissRequest = { if (!loading) onDismiss() }, title = { Text("Gerenciar capas") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${eligible.size} MP3/M4A/FLAC elegíveis de ${songs.size} selecionadas")
            if (eligible.size != songs.size) Text("Outros formatos ou provedores serão ignorados.", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (eligible.size == 1) SongCover(eligible.first(), cache, Modifier.size(76.dp))
                if (imported != null && !remove) CoverTile(imported?.second, Modifier.size(76.dp))
                else if (remove) Text("Remover imagens", color = MaterialTheme.colorScheme.error)
            }
            if (confirm) Text(if (remove) "Remover todas as capas incorporadas nas músicas elegíveis?" else "Substituir todas as capas existentes pela capa frontal selecionada? O áudio e as outras tags serão preservados.")
            else {
                OutlinedButton(onClick = { picker.launch("image/*") }, enabled = eligible.isNotEmpty() && !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Carregando…" else "Escolher JPEG ou PNG") }
                TextButton(onClick = { remove = true; error = "" }, enabled = eligible.isNotEmpty() && !loading) { Text("Remover capas") }
                Text("JPEG ou PNG até 4 MB. Uma capa por seleção; alterações em segundo plano.", style = MaterialTheme.typography.bodySmall)
            }
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        }
    }, confirmButton = {
        Button(enabled = eligible.isNotEmpty() && !loading && (remove || imported != null), onClick = {
            if (!confirm) confirm = true else {
                val patch = if (remove) TagPatch(coverAction = CoverAction.REMOVE) else TagPatch(coverAction = CoverAction.REPLACE, coverAsset = requireNotNull(imported).first)
                onSave(eligible.map { Plan(it, "", "", it.original, patch) })
            }
        }) { Text(if (confirm) "Aplicar" else "Visualizar") }
    }, dismissButton = { TextButton(enabled = !loading, onClick = { if (confirm) confirm = false else onDismiss() }) { Text(if (confirm) "Voltar" else "Cancelar") } })
}
