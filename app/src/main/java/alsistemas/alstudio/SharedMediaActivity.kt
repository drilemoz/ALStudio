package alsistemas.alstudio

import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import android.net.Uri
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/** Entrada do menu Compartilhar; edição usa a sessão normal do editor, sem gravar o catálogo. */
class SharedMediaActivity : ComponentActivity() {
    private data class MediaInfo(val uri: Uri, val name: String, val video: Boolean, val audio: Boolean,
        val durationMs: Long, val resolution: String?)
    private enum class Tool { EDIT_AUDIO, SPLIT_VIDEO, EXTRACT_AUDIO }

    @Suppress("DEPRECATION")
    private fun incomingUris(): List<Uri> {
        val request = intent
        if (request.action == Intent.ACTION_VIEW) {
            val uri = request.data ?: return emptyList()
            val type = request.resolveType(contentResolver).orEmpty()
            if (!type.startsWith("audio/") || uri.scheme != "content" || uri.authority.isNullOrBlank()) return emptyList()
            if (checkUriPermission(uri, Process.myPid(), Process.myUid(), Intent.FLAG_GRANT_READ_URI_PERMISSION)
                != PackageManager.PERMISSION_GRANTED) return emptyList()
            return listOf(uri)
        }
        if (request.action != Intent.ACTION_SEND && request.action != Intent.ACTION_SEND_MULTIPLE) return emptyList()
        val mime = request.type.orEmpty()
        if (!mime.startsWith("audio/") && !mime.startsWith("video/")) return emptyList()
        val streams = when (request.action) {
            Intent.ACTION_SEND -> listOfNotNull(request.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
            else -> request.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM).orEmpty()
        }
        val uris = if (streams.isNotEmpty()) streams else request.clipData?.let { clip ->
            (0 until clip.itemCount.coerceAtMost(33)).mapNotNull { clip.getItemAt(it).uri }
        }.orEmpty()
        require(uris.size <= 32 && (request.action != Intent.ACTION_SEND || uris.size <= 1)) {
            "Compartilhe até 32 arquivos e escolha um por vez."
        }
        return uris.distinct().filter { uri ->
            uri.scheme == "content" && !uri.authority.isNullOrBlank() &&
                checkUriPermission(uri, Process.myPid(), Process.myUid(), Intent.FLAG_GRANT_READ_URI_PERMISSION) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun inspect(uri: Uri): MediaInfo {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(this, uri, null)
            val formats = (0 until extractor.trackCount).map {
                extractor.getTrackFormat(it)
            }
            val videoFormat = formats.firstOrNull { it.getString(MediaFormat.KEY_MIME).orEmpty().startsWith("video/") }
            val video = videoFormat != null
            val audio = formats.any { it.getString(MediaFormat.KEY_MIME).orEmpty().startsWith("audio/") }
            require(video || audio) { "Arquivo sem faixa de áudio ou vídeo compatível." }
            val name = runCatching { mediaName(this, uri) }.getOrDefault(if (video) "Vídeo" else "Áudio")
            val duration = verifiedMediaDuration(this, uri)
            val resolution = videoFormat?.let { format ->
                runCatching {
                    val w = format.getInteger(MediaFormat.KEY_WIDTH)
                    val h = format.getInteger(MediaFormat.KEY_HEIGHT)
                    if (w > 0 && h > 0) "$w × $h" else null
                }.getOrNull()
            }
            return MediaInfo(uri, name, video, audio, duration, resolution)
        } finally { extractor.release() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = runCatching { incomingUris() }
        setContent {
            val preference = remember { ProjectStore(this).theme() }
            MaterialTheme(colorScheme = alStudioColorScheme(preference), shapes = ALStudioShapes.theme) {
                Surface(Modifier.fillMaxSize()) { Screen(input) }
            }
        }
    }

    @Composable
    private fun Screen(input: Result<List<Uri>>) {
        val uris = input.getOrDefault(emptyList())
        var selected by remember { mutableStateOf<Uri?>(uris.singleOrNull()) }
        var media by remember { mutableStateOf<MediaInfo?>(null) }
        var tool by remember { mutableStateOf<Tool?>(null) }
        var checking by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf(input.exceptionOrNull()?.message.orEmpty()) }
        var batch by remember { mutableStateOf<List<MediaInfo>?>(null) }
        var projectItems by remember { mutableStateOf<List<MediaInfo>?>(null) }
        var capturing by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val savedProjects = remember { ProjectStore(this).load().sortedByDescending { it.updated } }
        LaunchedEffect(uris) {
            if (uris.size > 1) batch = withContext(Dispatchers.IO) {
                uris.mapNotNull { uri -> runCatching { inspect(uri) }.getOrNull() }
            }
        }
        fun openEditor(items: List<MediaInfo>, targetId: String?) {
            val videos = items.filter { it.video && it.durationMs > 0 }
            if (videos.isEmpty()) return
            val title = if (videos.size == 1)
                ProjectNaming.title(videos.first().name.substringBeforeLast('.', videos.first().name)).ifBlank { "Meu vídeo" }
                else "Meu vídeo"
            if (SharedVideoEditorTransfer.launch(this, videos.map { it.uri }, targetId, title)) finish()
            else Toast.makeText(this, "Não foi possível enviar ao editor. Conclua a importação anterior e tente novamente.", Toast.LENGTH_LONG).show()
        }
        fun captureLast(item: MediaInfo) {
            if (capturing || item.durationMs <= 0) return
            capturing = true
            scope.launch {
                try {
                    AutoLastFrame.captureShared(this@SharedMediaActivity, item.uri, item.name, item.durationMs)
                    Toast.makeText(this@SharedMediaActivity, "Último quadro capturado e salvo", Toast.LENGTH_SHORT).show()
                } catch (cancelled: CancellationException) { throw cancelled }
                catch (_: Exception) {
                    Toast.makeText(this@SharedMediaActivity, "Não foi possível capturar o último quadro.", Toast.LENGTH_LONG).show()
                } finally { capturing = false }
            }
        }
        LaunchedEffect(selected) {
            media = null; error = ""
            val uri = selected ?: return@LaunchedEffect
            checking = true
            try {
                val info = withContext(Dispatchers.IO) { inspect(uri) }
                if (intent.action == Intent.ACTION_VIEW) {
                    require(info.audio && !info.video)
                    openMusicPlayer(this@SharedMediaActivity, info.uri, info.name)
                    finish()
                } else media = info
            }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Não foi possível abrir este áudio ou vídeo. Confira o formato e a permissão de acesso." }
            finally { checking = false }
        }
        val item = media
        if (tool != null && item != null) {
            val back = { tool = null }
            BackHandler { back() }
            Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                when (tool) {
                    Tool.EDIT_AUDIO -> AudioClipEditorScreen(back, item.uri, item.video)
                    Tool.SPLIT_VIDEO -> QuickVideoToolsScreen(QuickToolMode.SPLIT_VIDEO, back, item.uri)
                    Tool.EXTRACT_AUDIO -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, back, item.uri)
                    null -> Unit
                }
            }
            return
        }
        fun goBack() {
            if (capturing) return
            if (selected != null && uris.size > 1) selected = null else finish()
        }
        BackHandler { goBack() }
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { goBack() }) { Text("Voltar") }
            Text("Abrir no ALStudio", style = MaterialTheme.typography.headlineSmall)
            when {
                uris.isEmpty() -> Text(input.exceptionOrNull()?.message ?: "Nenhum áudio ou vídeo com permissão de leitura foi recebido.")
                selected == null -> {
                    val videos = batch.orEmpty().filter { it.video && it.durationMs > 0 }
                    if (batch == null) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Verificando arquivos…") }
                    else if (videos.isNotEmpty()) {
                        Text("${videos.size} de ${uris.size} arquivos são vídeos disponíveis para edição.")
                        EditorActions(videos.size, onNew = { openEditor(videos, null) },
                            onExisting = { projectItems = videos }, hasProjects = savedProjects.isNotEmpty())
                    }
                    Text("Ou escolha um arquivo para usar as ferramentas.")
                    uris.forEachIndexed { index, uri ->
                        var name by remember(uri) { mutableStateOf("Arquivo ${index + 1}") }
                        LaunchedEffect(uri) { name = withContext(Dispatchers.IO) { runCatching { mediaName(this@SharedMediaActivity, uri) }.getOrDefault(name) } }
                        OutlinedButton(onClick = { selected = uri }, modifier = Modifier.fillMaxWidth()) { Text(name) }
                    }
                }
                checking -> { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Verificando mídia…") }
                error.isNotBlank() -> Text(error, color = MaterialTheme.colorScheme.error)
                item != null -> {
                    SharedMediaSummary(item)
                    Text("O arquivo original não será alterado.", style = MaterialTheme.typography.bodySmall)
                    if (item.video) {
                        EditorActions(1, onNew = { openEditor(listOf(item), null) },
                            onExisting = { projectItems = listOf(item) }, hasProjects = savedProjects.isNotEmpty(),
                            enabled = !capturing && item.durationMs > 0)
                    }
                    Text("Ferramentas", style = MaterialTheme.typography.titleMedium)
                    if (capturing) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Capturando o último quadro…") }
                    val actions = buildList {
                        if (item.video) {
                            add(ShareTool("Último quadro", Icons.Default.PhotoCamera, item.durationMs > 0) { captureLast(item) })
                            add(ShareTool("Dividir vídeo", Icons.Default.ContentCut) { tool = Tool.SPLIT_VIDEO })
                        }
                        if (item.video && item.audio) add(ShareTool("Extrair áudio (M4A)", Icons.Default.GraphicEq) { tool = Tool.EXTRACT_AUDIO })
                        if (item.audio && !item.video) add(ShareTool("Ouvir", Icons.Default.PlayArrow) {
                            runCatching { openMusicPlayer(this@SharedMediaActivity, item.uri, item.name) }
                                .onFailure { error = "Não foi possível iniciar o player." }
                        })
                        if (item.audio) add(ShareTool("Ouvir e recortar", Icons.Default.ContentCut) { tool = Tool.EDIT_AUDIO })
                    }
                    actions.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { action ->
                                CompactIconTile(action.label, action.icon, Modifier.weight(1f),
                                    enabled = action.enabled && !capturing, onClick = action.run)
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        projectItems?.let { items ->
            AlertDialog(onDismissRequest = { projectItems = null }, title = { Text("Adicionar a projeto") },
                text = {
                    Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        savedProjects.forEach { target ->
                            OutlinedButton(onClick = { projectItems = null; openEditor(items, target.id) },
                                modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.weight(1f)) {
                                    Text(target.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(formatMs(target.durationMs), style = MaterialTheme.typography.bodySmall)
                                }
                                Icon(Icons.Default.ChevronRight, null)
                            }
                        }
                    }
                }, confirmButton = { TextButton(onClick = { projectItems = null }) { Text("Cancelar") } })
        }

    }

    private data class ShareTool(val label: String, val icon: ImageVector,
        val enabled: Boolean = true, val run: () -> Unit)

    @Composable
    private fun EditorActions(count: Int, onNew: () -> Unit, onExisting: () -> Unit,
        hasProjects: Boolean, enabled: Boolean = true) {
        Button(onClick = onNew, modifier = Modifier.fillMaxWidth(), enabled = enabled) {
            Icon(Icons.Default.AddCircle, null); Spacer(Modifier.width(8.dp))
            Text(if (count == 1) "Novo projeto" else "Novo projeto · $count vídeos")
        }
        OutlinedButton(onClick = onExisting, modifier = Modifier.fillMaxWidth(),
            enabled = hasProjects && enabled) {
            Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp))
            Text("Adicionar a projeto")
        }
    }

    @Composable
    private fun SharedMediaSummary(item: MediaInfo) {
        var preview by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
        LaunchedEffect(item.uri) {
            if (item.video && Build.VERSION.SDK_INT >= 27) preview = withContext(Dispatchers.IO) {
                val reader = MediaMetadataRetriever()
                try {
                    reader.setDataSource(this@SharedMediaActivity, item.uri)
                    reader.getScaledFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 192, 192)
                } catch (_: Exception) { null }
                finally { runCatching { reader.release() } }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surfaceVariant) {
                Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
                    val bitmap = preview
                    if (bitmap != null) Image(bitmap.asImageBitmap(), "Prévia", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    else Icon(if (item.video) Icons.Default.Movie else Icons.Default.MusicNote, null, Modifier.size(32.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(if (item.video) "Vídeo" else "Áudio",
                    item.durationMs.takeIf { it > 0 }?.let(::formatMs), item.resolution).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }

}
