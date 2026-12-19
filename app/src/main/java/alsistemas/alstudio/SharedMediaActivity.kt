package alsistemas.alstudio

import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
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

/** Entrada isolada do menu Compartilhar do Android. Não modifica projetos existentes. */
class SharedMediaActivity : ComponentActivity() {
    private data class MediaInfo(val uri: Uri, val name: String, val video: Boolean, val audio: Boolean)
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
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME).orEmpty()
            }
            val video = formats.any { it.startsWith("video/") }
            val audio = formats.any { it.startsWith("audio/") }
            require(video || audio) { "Arquivo sem faixa de áudio ou vídeo compatível." }
            val name = runCatching { mediaName(this, uri) }.getOrDefault(if (video) "Vídeo" else "Áudio")
            return MediaInfo(uri, name, video, audio)
        } finally { extractor.release() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = runCatching { incomingUris() }
        setContent {
            val preference = remember { ProjectStore(this).theme() }
            val dark = preference == "Escuro" || preference == "AMOLED" || (preference != "Claro" && isSystemInDarkTheme())
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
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
                    Text("Escolha um arquivo para processar. Os demais continuam disponíveis nesta sessão.")
                    uris.forEachIndexed { index, uri ->
                        var name by remember(uri) { mutableStateOf("Arquivo ${index + 1}") }
                        LaunchedEffect(uri) { name = withContext(Dispatchers.IO) { runCatching { mediaName(this@SharedMediaActivity, uri) }.getOrDefault(name) } }
                        OutlinedButton(onClick = { selected = uri }, modifier = Modifier.fillMaxWidth()) { Text(name) }
                    }
                }
                checking -> { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Verificando mídia…") }
                error.isNotBlank() -> Text(error, color = MaterialTheme.colorScheme.error)
                item != null -> {
                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                    Text(if (item.video) "Vídeo recebido" else "Áudio recebido")
                    Text("Escolha o que deseja fazer. O arquivo original não será alterado.")
                    if (item.video) Button(onClick = { tool = Tool.SPLIT_VIDEO }, modifier = Modifier.fillMaxWidth()) { Text("Dividir vídeo") }
                    if (item.video && item.audio) Button(onClick = { tool = Tool.EXTRACT_AUDIO }, modifier = Modifier.fillMaxWidth()) { Text("Extrair áudio (M4A)") }
                    if (item.audio && !item.video) Button(onClick = {
                        runCatching { openMusicPlayer(this@SharedMediaActivity, item.uri, item.name) }
                            .onFailure { error = "Não foi possível iniciar o player." }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Ouvir no ALStudio") }
                    if (item.audio) OutlinedButton(onClick = { tool = Tool.EDIT_AUDIO }, modifier = Modifier.fillMaxWidth()) { Text("Ouvir e recortar áudio") }
                }
            }
        }
    }
}
