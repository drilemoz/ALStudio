package alsistemas.alstudio.music

import alsistemas.alstudio.BuildConfig

import alsistemas.alstudio.R

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.content.ComponentName
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.*
import java.io.File

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class MusicActivity: ComponentActivity() {
    private var playbackController by mutableStateOf<MediaController?>(null)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var playerNavigation by mutableIntStateOf(0)
    private var operationNavigation by mutableIntStateOf(0)
    private var pendingAudio by mutableStateOf<SavedTrack?>(null)

    private fun receiveAudio(request: Intent) {
        val uri = request.data ?: return
        if (!request.getBooleanExtra("player", false) || !PlaybackRules.isLocalId(uri.toString())) return
        pendingAudio = SavedTrack(uri.toString(), request.getStringExtra("audioTitle").orEmpty().ifBlank { "Áudio" })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("audioHandled", pendingAudio == null)
        super.onSaveInstanceState(outState)
    }

    override fun onStart() {
        super.onStart()
        val future = MediaController.Builder(this, SessionToken(this, ComponentName(this, PlaybackService::class.java))).buildAsync()
        controllerFuture = future
        future.addListener({
            if (controllerFuture === future) {
                try { playbackController = future.get() }
                catch (e: Exception) { Toast.makeText(this,"Não foi possível conectar ao player",Toast.LENGTH_SHORT).show() }
            }
        }, ContextCompat.getMainExecutor(this))
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveAudio(intent)
        if (intent.getBooleanExtra("player", false)) playerNavigation++
        if (intent.getBooleanExtra("operations", false)) operationNavigation++
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState?.getBoolean("audioHandled") != true) receiveAudio(intent)
        setContent {
            val theme = remember { alsistemas.alstudio.ProjectStore(this).theme() }
            val darkMode = when (theme) {
                "Claro" -> false
                "Escuro", "AMOLED" -> true
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            SideEffect {
                val bars = if (darkMode) SystemBarStyle.dark(Color.Transparent.toArgb()) else SystemBarStyle.light(Color.Transparent.toArgb(), Color(0xFF202124).toArgb())
                enableEdgeToEdge(statusBarStyle=bars, navigationBarStyle=bars)
            }
            val colors = if (darkMode) darkColorScheme(primary=Color(0xFF72A5FF), background=if(theme=="AMOLED") Color.Black else Color(0xFF101318), surface=if(theme=="AMOLED") Color.Black else Color(0xFF202124))
                else lightColorScheme(primary=Color(0xFF2563EB), background=Color(0xFFF5F7FA), surface=Color.White)
            MaterialTheme(colorScheme=colors) { Screen() }
        }
    }
    private fun chooseForEditor(song: Song) {
        playbackController?.pause()
        setResult(RESULT_OK, Intent().setData(song.uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        finish()
    }
    companion object { const val EXTRA_PICK_AUDIO = "alsistemas.alstudio.music.PICK_AUDIO" }
    override fun onStop() {
        // Release only the UI controller; the service owns the actual playback.
        playbackController = null
        controllerFuture?.let { MediaController.releaseFuture(it) }; controllerFuture=null
        super.onStop()
    }
    private fun stopAudio() { playbackController?.let { it.stop(); it.clearMediaItems() } }
    private fun play(song: Song, candidates: List<Song> = listOf(song)) {
        val p=playbackController ?: run { Toast.makeText(this,"Player ainda não conectado",Toast.LENGTH_SHORT).show(); return }
        val byId=candidates.associateBy { it.uri.toString() } + (song.uri.toString() to song)
        val ids=PlaybackRules.queueIds(candidates.map { it.uri.toString() },song.uri.toString())
        if(ids.isEmpty()) return
        try { p.setMediaItems(ids.map { byId.getValue(it).mediaItem() },ids.indexOf(song.uri.toString()),0L); p.prepare(); p.play() }
        catch(e:Exception) { Toast.makeText(this,"Falha ao iniciar reprodução",Toast.LENGTH_SHORT).show() }
    }
    private fun appendAudio(songs: List<Song>) {
        val p=playbackController ?: return
        if (songs.isEmpty()) return
        if (p.mediaItemCount==0) { play(songs.first(),songs); return }
        val byId=songs.associateBy { it.uri.toString() }
        val existing=List(p.mediaItemCount) { p.getMediaItemAt(it).mediaId }
        val additions=PlaybackRules.appendIds(existing,songs.map { it.uri.toString() })
        if(additions.isNotEmpty()) p.addMediaItems(additions.map { byId.getValue(it).mediaItem() })
        Toast.makeText(this,"${additions.size} músicas adicionadas à fila",Toast.LENGTH_SHORT).show()
    }
    @OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
    @Composable private fun Screen() {
        val picking = intent.getBooleanExtra(EXTRA_PICK_AUDIO, false)
        val ctx=this; val library=remember { Library(ctx) }; val prefs=remember { getSharedPreferences("library",MODE_PRIVATE) }; val scope=rememberCoroutineScope()
        var source by remember { mutableStateOf(prefs.getString("source",null)?.let(Uri::parse)) }; var dest by remember { mutableStateOf(prefs.getString("dest",null)?.let(Uri::parse)) }
        var songs by remember { mutableStateOf(emptyList<Song>()) }; var selected by remember { mutableStateOf(emptySet<Uri>()) }; var edits by remember { mutableStateOf(emptyMap<Uri,Song>()) }; var filenames by remember { mutableStateOf(emptyMap<Uri,String>()) }
        var screen by remember { mutableStateOf(if(intent.getBooleanExtra("player",false)) "Player" else if(intent.getBooleanExtra("operations",false)) "Operações" else if(picking) "Biblioteca" else "Início") }; var query by remember { mutableStateOf("") }; var group by remember { mutableStateOf("Todas") }; var localBusy by remember { mutableStateOf(false) }; var status by remember { mutableStateOf("") }; var progress by remember { mutableStateOf(0) }; var confirm by remember { mutableStateOf<String?>(null) }; var editor by remember { mutableStateOf<Song?>(null) }; var history by remember { mutableStateOf("") }; var duplicates by remember { mutableStateOf(emptySet<Uri>()) }; var dupFilter by remember { mutableStateOf(false) }
        var refreshMode by remember { mutableStateOf(LibraryRefreshMode.from(prefs.getString("refreshMode",null))) }
        var indexDirty by remember { mutableStateOf(false) }
        var indexDay by remember { mutableStateOf<String?>(null) }
        var folderPattern by remember { mutableStateOf(prefs.getString("folderPattern", OrganizationRules.DEFAULT_FOLDER) ?: OrganizationRules.DEFAULT_FOLDER) }
        var namePattern by remember { mutableStateOf(prefs.getString("namePattern", OrganizationRules.DEFAULT_NAME) ?: OrganizationRules.DEFAULT_NAME) }
        var patternDialog by remember { mutableStateOf(false) }
        val compiledPattern = remember(folderPattern, namePattern) { runCatching { OrganizationRules.compile(folderPattern, namePattern) }.getOrNull() }
        val playlistStorage=remember { PlaylistStorage(ctx) }
        var playlistLoad by remember { mutableStateOf(runCatching { playlistStorage.read() }) }
        var playlists by remember { mutableStateOf(playlistLoad.getOrElse { emptyList() }) }
        val smartStorage=remember { SmartPlaylistStorage(ctx) }
        var smartLoad by remember { mutableStateOf(runCatching { smartStorage.read() }) }
        var smartRules by remember { mutableStateOf(smartLoad.getOrElse { emptyList() }) }
        var openedSmart by remember { mutableStateOf<String?>(null) }
        var editingSmart by remember { mutableStateOf<SmartPlaylist?>(null) }
        var deletingSmart by remember { mutableStateOf<SmartPlaylist?>(null) }
        fun persistSmart(next: List<SmartPlaylist>) {
            check(smartLoad.isSuccess) { "Falha ao ler regras. Dados preservados." }
            check(!OperationStore.get(ctx).state.value.active) { "Aguarde a operação de arquivos." }
            smartRules=smartStorage.write(next,smartRules)
        }
        var openedPlaylist by remember { mutableStateOf<String?>(null) }
        var addToPlaylist by remember { mutableStateOf<List<SavedTrack>?>(null) }
        var createPlaylist by remember { mutableStateOf(false) }
        var renamePlaylist by remember { mutableStateOf<SavedPlaylist?>(null) }
        var deletePlaylist by remember { mutableStateOf<SavedPlaylist?>(null) }
        fun persistLists(next: List<SavedPlaylist>) {
            check(playlistLoad.isSuccess) { "Não foi possível ler as listas salvas. Dados preservados." }
            check(!OperationStore.get(ctx).state.value.active) { "Aguarde a operação de arquivos para editar playlists." }
            playlistStorage.write(next, expected = playlists); playlists=next
        }
        fun editList(id: String, edit: (SavedPlaylist) -> SavedPlaylist) {
            try { persistLists(playlists.map { if(it.id==id) edit(it) else it }) }
            catch(e:Exception) { Toast.makeText(ctx,e.message ?: "Falha ao salvar lista",Toast.LENGTH_LONG).show() }
        }
        fun favorite(track: SavedTrack) = editList(PlaylistRules.FAVORITES) { it.copy(tracks=PlaylistRules.toggle(it.tracks,track)) }
        val favoriteIds=remember(playlists) { playlists.firstOrNull { it.id==PlaylistRules.FAVORITES }?.tracks.orEmpty().map { it.id }.toSet() }
        var normalizationGroup by remember { mutableStateOf<NameGroup?>(null) }
        var albumCoverReview by remember { mutableStateOf<CoverAlbum?>(null) }
        var albumCoverReport by remember { mutableStateOf<List<CoverAlbum>?>(null) }
        var albumCoverJob by remember { mutableStateOf<Job?>(null) }
        var albumCoverScanning by remember { mutableStateOf(false) }
        var metadataSongs by remember { mutableStateOf<List<Song>?>(null) }
        var backupSongs by remember { mutableStateOf<List<Song>?>(null) }
        var backupSummary by remember { mutableStateOf(0 to 0L) }
        var coverSongs by remember { mutableStateOf<List<Song>?>(null) }
        var onlineRequest by remember { mutableStateOf<List<Song>?>(null) }
        var acousticSettings by remember { mutableStateOf(false) }
        var reopenIdentification by remember { mutableStateOf<List<Song>?>(null) }
        var onlineReviews by remember { mutableStateOf<List<OnlineReview>?>(null) }
        var albumFilter by remember { mutableStateOf<Pair<String,String>?>(null) }
        var artistFilter by remember { mutableStateOf<String?>(null) }
        var showSearch by remember { mutableStateOf(false) }
        var showFilters by remember { mutableStateOf(false) }
        var libraryMenu by remember { mutableStateOf(false) }
        var selectionMode by remember { mutableStateOf(false) }
        var details by remember { mutableStateOf<Song?>(null) }
        var order by remember { mutableStateOf(LibraryOrder.ARTIST) }
        val searchFocus=remember { FocusRequester() }
        val focusManager=LocalFocusManager.current
        fun browse(mode: String) { group=mode; albumFilter=null; artistFilter=null; dupFilter=false; selected=emptySet(); selectionMode=false }
        val coverCache = remember(songs) { CoverCache(applicationContext) }
        LaunchedEffect(playbackController, pendingAudio) {
            val track = pendingAudio ?: return@LaunchedEffect
            val controller = playbackController ?: return@LaunchedEffect
            pendingAudio = null
            if (OperationStore.get(applicationContext).state.value.active) {
                Toast.makeText(this@MusicActivity, "Aguarde o fim da operação de arquivos.", Toast.LENGTH_LONG).show()
                return@LaunchedEffect
            }
            runCatching {
                val index = (0 until controller.mediaItemCount).firstOrNull {
                    controller.getMediaItemAt(it).mediaId == track.id
                } ?: controller.mediaItemCount.also { controller.addMediaItem(track.mediaItem()) }
                controller.seekTo(index, 0L)
                controller.prepare()
                controller.play()
            }.onFailure {
                Toast.makeText(this@MusicActivity, "Não foi possível tocar o áudio.", Toast.LENGTH_LONG).show()
            }
        }
        val playerView by rememberPlayback(playbackController)
        val playerSong = remember(songs,playerView.id) { songs.firstOrNull { it.uri.toString()==playerView.id } }
        LaunchedEffect(playerNavigation) { if(playerNavigation>0 || intent.getBooleanExtra("player",false)) screen="Player" }
        LaunchedEffect(operationNavigation) { if(operationNavigation>0) screen="Operações" }
        val operationStore = remember { OperationStore.get(ctx) }
        val operation by operationStore.state.collectAsState()
        val playlistRevision by PlaylistStorage.revision.collectAsState()
        LaunchedEffect(if (operation.active) -1L else playlistRevision, operation.active) {
            if (!operation.active) {
                val loaded = withContext(Dispatchers.IO) { runCatching { playlistStorage.read() } }
                playlistLoad = loaded
                loaded.onSuccess { playlists = it }
            } else {
                addToPlaylist = null; createPlaylist = false; renamePlaylist = null; deletePlaylist = null
            }
        }
        val onlineStore = remember { OperationStore.get(ctx, online = true) }
        val onlineOperation by onlineStore.state.collectAsState()
        val busy = !QueueRules.canEnqueue(localBusy, operation.locked, onlineOperation.active)
        val onlineBusy = !QueueRules.canEnqueue(localBusy, onlineOperation.locked, operation.active)
        LaunchedEffect(screen, operation.id, operation.phase) {
            if (screen == "Ajustes") backupSummary = withContext(Dispatchers.IO) { TagBackupStorage(ctx).summary() }
        }
        fun transferBackups(uri: Uri, exporting: Boolean) {
            if (localBusy || operationStore.state.value.active || onlineStore.state.value.active) {
                status="Pause as operações ativas antes de transferir backups."; return
            }
            localBusy=true; progress=0; status=if(exporting) "Exportando backups…" else "Validando backups…"
            scope.launch {
                try {
                    val result=withContext(Dispatchers.IO) {
                        val job=currentCoroutineContext()
                        val check={ job.ensureActive() }
                        val storage=TagBackupStorage(ctx)
                        val report: (Int)->Unit = { n -> scope.launch { if(localBusy) progress=n } }
                        if(exporting) {
                            val temp=File.createTempFile("alstudio-backups-", ".zip", ctx.cacheDir)
                            try {
                                val count=temp.outputStream().use { storage.exportArchive(it,check,report) }
                                requireNotNull(contentResolver.openOutputStream(uri,"wt")) { "Não foi possível abrir o destino" }.use { out ->
                                    temp.inputStream().use { BackupArchive.copyArchive(it,out,check) }
                                }
                                "$count backups exportados. Guarde o ZIP em local seguro."
                            } finally { temp.delete() }
                        } else {
                            val imported=requireNotNull(contentResolver.openInputStream(uri)) { "Não foi possível abrir o ZIP" }.use { storage.importArchive(it,check,report) }
                            "${imported.added} backups importados · ${imported.existing} existentes preservados. Nenhuma música alterada."
                        }
                    }
                    backupSummary=withContext(Dispatchers.IO) { TagBackupStorage(ctx).summary() }
                    status=result
                } catch(e:CancellationException) { throw e }
                catch(e:Exception) {
                    status="Falha ao ${if(exporting) "exportar" else "importar"}: ${e.message}" + if(exporting) ". Descarte o ZIP incompleto, se criado." else ""
                    backupSummary=withContext(Dispatchers.IO) { TagBackupStorage(ctx).summary() }
                } finally { localBusy=false }
            }
        }
        val exportBackupPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri -> uri?.let { transferBackups(it,true) } }
        val importBackupPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { transferBackups(it,false) } }
        val libraryBusy = !DuplicateRules.canReadLibrary(localBusy, operation.active)
        var smartProfiles by remember { mutableStateOf<Map<String,AudioProfile?>?>(null) }
        var technicalStatistics by remember { mutableStateOf<TechnicalStatistics?>(null) }
        var statisticsJob by remember { mutableStateOf<Job?>(null) }
        var statisticsProgress by remember { mutableIntStateOf(0) }
        var duplicateReport by remember { mutableStateOf<DuplicateReport?>(null) }
        var duplicateJob by remember { mutableStateOf<Job?>(null) }
        var duplicateTotal by remember { mutableIntStateOf(0) }
        var duplicateKind by remember { mutableStateOf<DuplicateKind?>(null) }
        val journal=remember { HistoryJournal(applicationContext) }
        var historySnapshot by remember { mutableStateOf(HistorySnapshot(emptyList(),0)) }
        var historyLoading by remember { mutableStateOf(false) }
        var historyError by remember { mutableStateOf("") }
        var historyRefresh by remember { mutableIntStateOf(0) }
        var historyFilter by remember { mutableStateOf("Todas") }
        var historyLimit by remember { mutableIntStateOf(50) }
        var showTechnicalHistory by remember { mutableStateOf(false) }
        var undoConfirmation by remember { mutableStateOf<List<HistoryEntry>?>(null) }
        LaunchedEffect(screen, operation.id, operation.phase, onlineOperation.id, onlineOperation.phase, historyRefresh) {
            if(screen=="Histórico") {
                historyLoading=true; historyError=""
                try {
                    historySnapshot=withContext(Dispatchers.IO) { journal.snapshot() }
                    history=withContext(Dispatchers.IO) { library.history() }
                } catch(e:CancellationException) { throw e }
                catch(e:Exception) { historyError="Falha ao ler histórico: ${e.message}" }
                finally { historyLoading=false }
            }
        }

        fun scan(uri: Uri, force: Boolean = false) {
            if (!DuplicateRules.canReadLibrary(localBusy, operationStore.state.value.active)) return
            localBusy=true; progress=0; status=if(force) "Análise completa…" else "Atualizando biblioteca…"
            artistFilter=null; selectionMode=false; albumFilter=null; selected=emptySet(); edits=emptyMap(); filenames=emptyMap(); duplicates=emptySet(); duplicateReport=null; dupFilter=false; group="Todas"; query=""
            scope.launch {
                try {
                    val result=withContext(Dispatchers.IO) {
                        val job=currentCoroutineContext()
                        library.scan(uri, force, check={ job.ensureActive() }) { n -> scope.launch { if(localBusy) progress=n } }
                    }
                    songs=result.first; progress=songs.size
                    indexDirty=!result.second.cacheSaved
                    indexDay=if(result.second.cacheSaved) java.time.LocalDate.now().toString() else null
                    status=if(indexDirty) "Lista não salva. Atualize manualmente para tentar novamente." else "${songs.size} músicas encontradas"
                }
                catch(e:CancellationException) { throw e }
                catch(e:Exception) { status="Falha ao analisar a pasta: ${e.message}"; withContext(Dispatchers.IO) { library.log(status) } }
                finally { localBusy=false }
            }
        }
        // Opening a saved library reads only the app-private index, not SAF directory contents.
        fun openLibrary(uri: Uri, atStartup: Boolean = false) {
            if(localBusy) return
            localBusy=true; progress=0; status="Abrindo biblioteca salva…"
            var runScan=false
            scope.launch {
                try {
                    val saved=withContext(Dispatchers.IO) { LibraryIndex(ctx).saved(uri) }
                    songs=saved?.songs.orEmpty(); selected=emptySet(); selectionMode=false; edits=emptyMap(); filenames=emptyMap()
                    artistFilter=null; albumFilter=null; duplicates=emptySet(); duplicateReport=null; dupFilter=false; group="Todas"; query=""
                    indexDirty=saved?.dirty == true; indexDay=saved?.day; progress=songs.size
                    val active=operationStore.state.value.active
                    runScan=shouldScanLibrary(if(atStartup) refreshMode else LibraryRefreshMode.MANUAL,saved!=null,indexDay,java.time.LocalDate.now().toString(),active)
                    status=when {
                        saved==null && active -> "Sem índice salvo. Aguarde a operação para analisar a biblioteca."
                        indexDirty -> "Biblioteca salva precisa de atualização manual."
                        saved!=null -> "${songs.size} músicas encontradas"
                        else -> "Preparando primeira análise…"
                    }
                } catch(e:CancellationException) { throw e }
                catch(e:Exception) { songs=emptyList(); indexDirty=false; indexDay=null; status=e.message ?: "Falha ao abrir biblioteca salva" }
                finally { localBusy=false }
                if(runScan) scan(uri)
            }
        }
        val sourcePicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if(uri!=null) {
                if (!DuplicateRules.canReadLibrary(localBusy, operationStore.state.value.active)) status="Aguarde a operação ativa antes de trocar a biblioteca."
                else try {
                    contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                    // Retain grants from the old source: a paused batch still refers to its original URIs.
                    source=uri; songs=emptyList(); indexDirty=false; indexDay=null; prefs.edit().putString("source",uri.toString()).apply(); openLibrary(uri)
                } catch(e:Exception) { status="Permissão recusada: ${e.message}. Escolha uma subpasta de músicas permitida pelo Android." }
            }
        }
        val destPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if(uri!=null) { try { contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION); dest=uri; prefs.edit().putString("dest",uri.toString()).apply(); status="Destino selecionado" } catch(e:Exception) { status="Falha: ${e.message}" } } }
        val notificationPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) { source?.let { openLibrary(it, atStartup=true) } }
        // Refresh from the index maintained by the worker, including pauses and cancellations.
        var wasActive by remember { mutableStateOf(operation.active) }
        LaunchedEffect(operation.active) {
            if (wasActive && !operation.active) {
                while(localBusy) delay(50)
                source?.let { openLibrary(it) }
            }
            wasActive=operation.active
        }
        val libraryStatistics=remember(screen,songs) {
            if(screen=="Estatísticas") LibraryStatisticsRules.summarize(songs.map { StatisticsTrack(it.uri.toString(),it.original,it.artist,it.album,it.year,it.duration,it.size,it.artistMissing) },java.time.LocalDate.now().year+1) else null
        }
        val quality=remember(songs,source,compiledPattern) { libraryQuality(songs,source,compiledPattern) }
        val nameGroups=remember(songs) { normalizationGroups(songs) }
        val coverExcluded=remember(songs) { coverTracks(songs).count { AlbumCoverRules.key(it)==null } }
        LaunchedEffect(songs,source,indexDirty,operation.active) {
            normalizationGroup=null; albumCoverReview=null; albumCoverReport=null; albumCoverJob?.cancel()
            duplicateJob?.cancel(); duplicateReport=null; duplicates=emptySet(); dupFilter=false
            statisticsJob?.cancel(); technicalStatistics=null; smartProfiles=null
        }
        val current=remember(songs,edits) { songs.map { edits[it.uri] ?: it } }; val chosen=remember(current,selected) { current.filter { it.uri in selected } }; val plans=remember(chosen,compiledPattern,filenames) { compiledPattern?.let { pattern -> chosen.map { library.plan(it,pattern,filenames[it.uri]) } }.orEmpty() }
        val copyConflicts = remember(plans) { OrganizationRules.conflicts(plans.map { it.folders + it.filename }) }
        fun renamePath(p: Plan): List<String> {
            val parent = runCatching { android.provider.DocumentsContract.getDocumentId(p.song.uri).let { id -> id.substringBeforeLast('/', id.substringBefore(':') + ":") } }.getOrDefault(p.song.uri.toString())
            return listOf(p.song.uri.authority.orEmpty(), parent, p.filename)
        }
        val renameConflicts = remember(plans) { OrganizationRules.conflicts(plans.map(::renamePath)) }
        val visible=remember(current,dupFilter,duplicates,group,query,albumFilter,artistFilter,favoriteIds,order,quality) { current.filter { s -> (!dupFilter || s.uri in duplicates) && (group=="Todas" || group=="Álbuns" || group=="Artistas" || (group=="Favoritos" && s.uri.toString() in favoriteIds) || (QualityIssue.isFilter(group) && quality.matches(s.uri.toString(),group)) || (group=="Sem tags" && (s.titleMissing || s.artistMissing || s.artist.isBlank() || s.album.isBlank() || s.year.isBlank() || s.genre.isBlank() || s.track.isBlank()))) && (artistFilter == null || artistFilter == s.artist) && (albumFilter == null || albumFilter == (s.artist to s.album)) && (query.isBlank() || listOf(s.original,s.title,s.artist,s.album,s.year).any { it.contains(query,true) }) }.sortedWith(libraryComparator<Song>(order, { it.title }, { it.artist }, { it.album }, { it.original }, { it.modified })) }
        fun playSaved(tracks: List<SavedTrack>, id: String) {
            val p=playbackController ?: return
            if(libraryBusy || operation.active) return
            try {
                val allowed=persistedTrackPermission(ctx)
                val fresh=songs.associateBy { it.uri.toString() }
                val playable=tracks.filter { allowed(it.id) }.map { fresh[it.id]?.savedTrack() ?: it }
                val index=playable.indexOfFirst { it.id==id }
                if(index<0) { Toast.makeText(ctx,"Acesso à música indisponível. Selecione a pasta original novamente.",Toast.LENGTH_LONG).show(); return }
                p.setMediaItems(playable.map { it.mediaItem() },index,0L); p.prepare();p.play();screen="Player"
                if(playable.size!=tracks.size) Toast.makeText(ctx,"${tracks.size-playable.size} músicas sem permissão foram ignoradas.",Toast.LENGTH_LONG).show()
            } catch(e:Exception) { Toast.makeText(ctx,"Não foi possível abrir a lista",Toast.LENGTH_LONG).show() }
        }
        val albums = remember(visible) { visible.groupBy { it.artist to it.album }.entries.toList() }
        val artists = remember(visible) { visible.groupBy { it.artist }.entries.toList() }
        val grouped = (group=="Álbuns" && albumFilter==null) || (group=="Artistas" && artistFilter==null)
        val selecting = selectionMode || selected.isNotEmpty()
        fun toggleSong(song: Song) { selectionMode=true; selected=if(song.uri in selected) selected-song.uri else selected+song.uri }
        fun clearSelection() { selected=emptySet(); selectionMode=false }
        BackHandler(screen=="Biblioteca" && (selecting || showSearch || albumFilter!=null || artistFilter!=null)) {
            when { selecting -> clearSelection(); showSearch -> { showSearch=false; query=""; focusManager.clearFocus() }; albumFilter!=null -> albumFilter=null; else -> artistFilter=null }
        }
        fun openQualityFilter(label: String, selectAll: Boolean = false) {
            browse(label); query=""; showSearch=false; screen="Biblioteca"
            if(selectAll) { val ids=quality.ids(label); selected=songs.filter { it.uri.toString() in ids }.map { it.uri }.toSet(); selectionMode=selected.isNotEmpty() }
        }
        BackHandler(screen=="Controle remoto") { screen="Início" }
        BackHandler(screen=="Estatísticas") { screen="Início" }
        BackHandler(screen=="Listas inteligentes") { if(openedSmart!=null) openedSmart=null else { openedPlaylist=null;screen="Playlists" } }
        var smartNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(screen) {
            while(screen=="Listas inteligentes") { smartNow=System.currentTimeMillis(); delay(60_000L) }
        }
        val smartMatches=remember(screen,songs,smartRules,favoriteIds,smartProfiles,smartNow) {
            if(screen!="Listas inteligentes") emptyMap() else {
                val rows=songs.map { SmartTrack(it.savedTrack(),it.original,it.year,it.genre,it.artistMissing,it.firstSeen) }
                smartRules.associate { it.id to SmartPlaylistRules.select(it,rows,favoriteIds,smartProfiles.orEmpty(),smartNow) }
            }
        }
        fun scanStatistics() {
            if(libraryBusy || indexDirty || songs.isEmpty() || source==null || statisticsJob!=null) return
            localBusy=true; progress=0; statisticsProgress=0; status="Analisando dados técnicos…"
            technicalStatistics=null; smartProfiles=null
            val snapshot=songs; val root=source
            statisticsJob=scope.launch {
                try {
                    val report=withContext(Dispatchers.IO) {
                        val profiles=LinkedHashMap<String,AudioProfile?>(snapshot.size)
                        snapshot.forEachIndexed { i, song ->
                            ensureActive()
                            val profile=try { readDuplicateAudio(ctx,song) } catch(e:CancellationException) { throw e } catch(e:Exception) { null }
                            profiles[song.uri.toString()]=profile
                            if((i+1)%20==0 || i+1==snapshot.size) withContext(Dispatchers.Main) { statisticsProgress=i+1; progress=i+1 }
                        }
                        ensureActive()
                        LibraryStatisticsRules.technical(profiles.values.toList()) to profiles.toMap()
                    }
                    if(songs==snapshot && source==root && !indexDirty && !operationStore.state.value.active) {
                        technicalStatistics=report.first; smartProfiles=report.second; status=""
                    } else status="Biblioteca alterada. Analise novamente."
                } catch(e:CancellationException) { status="Análise técnica cancelada"; throw e }
                catch(e:Exception) { status="Falha na análise técnica: ${e.message}" }
                finally { localBusy=false; statisticsJob=null }
            }
        }
        BackHandler(screen=="Qualidade") { screen="Início" }
        BackHandler(screen=="Padronizar tags" || screen=="Central de capas") { screen="Qualidade" }
        BackHandler(screen=="Biblioteca" && QualityIssue.isFilter(group) && !selecting && !showSearch) { screen="Qualidade" }
        fun scanDuplicates() {
            if(libraryBusy) status="Aguarde a operação ou análise atual."
            else if(indexDirty) status="Atualize a biblioteca antes de verificar duplicatas."
            else if(songs.isEmpty()) status="Selecione uma biblioteca com músicas primeiro."
            else {
                localBusy=true; status="Comparando arquivos…"; progress=0; duplicateTotal=songs.size
                duplicateReport=null; duplicates=emptySet(); dupFilter=false; duplicateKind=null; screen="Duplicatas"
                val snapshot=songs; val root=source
                duplicateJob=scope.launch {
                    try {
                        val report=withContext(Dispatchers.IO) { findDuplicates(ctx,library,snapshot) { n,total,phase ->
                            withContext(Dispatchers.Main) { progress=n; duplicateTotal=total; status=phase }
                        } }
                        if(songs==snapshot && source==root && !indexDirty && !operationStore.state.value.active) {
                            duplicateReport=report; duplicates=report.groups.flatMap { it.ids }.map(Uri::parse).toSet(); status=""
                        } else status="Biblioteca alterada. Analise novamente."
                    } catch(e:CancellationException) { status="Análise de duplicatas cancelada"; throw e }
                    catch(e:Exception) { status="Falha ao verificar duplicatas: ${e.message}" }
                    finally { localBusy=false; duplicateJob=null }
                }
            }
        }
        fun startOperations(online: Boolean = false) {
            if (localBusy) { status="Aguarde a análise da biblioteca antes de retomar."; return }
            try {
                OperationService.start(ctx, online)
                if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            } catch(e:Exception) { status="Falha ao iniciar: ${e.message}" }
        }
        fun openOnlineResults() {
            if (localBusy || onlineOperation.active || onlineOperation.id.isBlank() || onlineOperation.phase == OperationPhase.BLOCKED) return
            val batchId=onlineOperation.id
            localBusy=true; status="Carregando sugestões…"; progress=0
            scope.launch {
                try {
                    val rows=withContext(Dispatchers.IO) { onlineStore.load().plans.take(onlineOperation.cursor.next).mapIndexed { index,p -> OnlineReview(p.song,OnlineMusic.read(ctx,batchId,index)) } }
                    onlineReviews=rows; status=""
                } catch(e:CancellationException) { throw e } catch(e:Exception) { status="Falha ao abrir sugestões: ${e.message}" }
                finally { localBusy=false }
            }
        }
        fun runOperation(mode:String) {
            if (busy || plans.isEmpty() || (if (mode == "Renomear") renameConflicts else copyConflicts).isNotEmpty()) return
            val target = dest
            if (mode != "Renomear" && target == null) { status = "Selecione a pasta de destino"; return }
            try {
                operationStore.enqueue(mode, target, plans)
                selected = emptySet(); selectionMode=false; status = ""; screen = "Operações"
                startOperations()
            } catch (e: Exception) { status = "Falha ao salvar fila: ${e.message}" }
        }
        val scheme = MaterialTheme.colorScheme
        val listState = key(screen) { rememberLazyListState() }
        LaunchedEffect(screen, showSearch) { if(screen=="Biblioteca" && showSearch) listState.scrollToItem(0) }
        val refreshGesture=rememberPullToRefreshState()
        Scaffold(containerColor=scheme.background,bottomBar={
            Surface(color=scheme.surface,shadowElevation=4.dp) {
                Column {
                if(screen=="Biblioteca" && selecting) {
                    Row(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=2.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                        Text("${selected.size} selecionadas",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium,color=scheme.primary)
                        IconButton(onClick={selected=selected+visible.map { it.uri };selectionMode=true},enabled=visible.isNotEmpty()&&!localBusy) { Icon(painterResource(R.drawable.ic_select_all),contentDescription="Selecionar todas as músicas visíveis") }
                        IconButton(onClick={clearSelection()}) { Icon(painterResource(R.drawable.ic_close),contentDescription="Limpar seleção") }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                        TextButton(onClick={screen="Organizar"},enabled=chosen.isNotEmpty()) { Text("Organizar",style=MaterialTheme.typography.labelMedium) }
                        TextButton(onClick={metadataSongs=songs.filter { it.uri in selected }},enabled=chosen.isNotEmpty()&&!busy) { Text("Tags",style=MaterialTheme.typography.labelMedium) }
                        TextButton(onClick={coverSongs=songs.filter { it.uri in selected }},enabled=chosen.isNotEmpty()&&!busy) { Text("Capas",style=MaterialTheme.typography.labelMedium) }
                        var batchMenu by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick={batchMenu=true},enabled=chosen.isNotEmpty()) { Text("Mais",style=MaterialTheme.typography.labelMedium) }
                            DropdownMenu(expanded=batchMenu,onDismissRequest={batchMenu=false}) {
                                DropdownMenuItem(text={Text("Adicionar à fila")},enabled=!libraryBusy&&playbackController!=null,onClick={batchMenu=false;appendAudio(chosen)})
                                DropdownMenuItem(text={Text("Adicionar à playlist")},enabled=playlistLoad.isSuccess,onClick={batchMenu=false;addToPlaylist=chosen.map { it.savedTrack() }})
                                DropdownMenuItem(text={Text("Identificar online")},enabled=!onlineBusy,onClick={batchMenu=false;onlineRequest=songs.filter { it.uri in selected }})
                                DropdownMenuItem(text={Text("Backup e restauração de tags")},enabled=!busy,onClick={batchMenu=false;backupSongs=songs.filter { it.uri in selected }})
                            }
                        }
                    }
                    HorizontalDivider(color=scheme.outlineVariant)
                }
                if(screen!="Player") MiniPlayer(playerView,playbackController,playerSong,coverCache,operation.active) { screen="Player" }
                NavigationBar(containerColor=scheme.surface,tonalElevation=0.dp) {
                    listOf("Início" to R.drawable.ic_home,"Biblioteca" to R.drawable.ic_library,"Organizar" to R.drawable.ic_folder,"Histórico" to R.drawable.ic_history,"Ajustes" to R.drawable.ic_settings).forEach { (name,icon) ->
                        NavigationBarItem(selected=screen==name,onClick={screen=name; if(name=="Histórico") historyRefresh++},
                            icon={Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(23.dp))},
                            label={Text(name,maxLines=1,style=MaterialTheme.typography.labelSmall)},
                            colors=NavigationBarItemDefaults.colors(selectedIconColor=scheme.onPrimaryContainer,selectedTextColor=scheme.primary,indicatorColor=scheme.primaryContainer,unselectedIconColor=scheme.onSurfaceVariant,unselectedTextColor=scheme.onSurfaceVariant))
                    }
                }
                }
            }
        }) { insets ->
            Box(Modifier.fillMaxSize().padding(insets).pullToRefresh(isRefreshing=screen=="Biblioteca" && localBusy,state=refreshGesture,enabled=screen=="Biblioteca" && source!=null && !libraryBusy,onRefresh={source?.let { scan(it) }})) {
            LazyColumn(state=listState,modifier=Modifier.fillMaxSize().padding(horizontal=if(screen=="Biblioteca") 12.dp else 16.dp),verticalArrangement=Arrangement.spacedBy(when(screen){"Biblioteca"->2.dp;"Início"->8.dp;else->8.dp}),contentPadding=PaddingValues(top=if(screen=="Início") 6.dp else 10.dp,bottom=if(screen=="Início") 12.dp else 20.dp)) {
                stickyHeader {
                    Row(Modifier.fillMaxWidth().background(scheme.background).padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick={finish()}) { Icon(Icons.Default.ArrowBack,contentDescription="Voltar ao ALStudio") }
                        Surface(color=scheme.primary,contentColor=scheme.onPrimary,shape=RoundedCornerShape(12.dp),modifier=Modifier.size(38.dp)) {
                            Box(contentAlignment=Alignment.Center) { Icon(painterResource(R.drawable.ic_music_note),contentDescription=null,modifier=Modifier.size(22.dp)) }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(screen,style=MaterialTheme.typography.titleLarge)
                            Text(if(picking && screen=="Biblioteca") "Escolha uma música para o editor" else if(screen=="Biblioteca") "${current.size} músicas" else "ALStudio · Música",color=scheme.onSurfaceVariant,style=MaterialTheme.typography.labelMedium)
                        }
                        if(screen=="Player") {
                            IconButton(onClick={openedPlaylist=null;screen="Playlists"}) {
                                Icon(painterResource(R.drawable.ic_playlist),contentDescription="Minhas playlists")
                            }
                            if(playerView.count>0) IconButton(onClick={playbackController?.let { p -> addToPlaylist=List(p.mediaItemCount) { p.getMediaItemAt(it).savedTrack() } }},enabled=playlistLoad.isSuccess && playbackController!=null) {
                                Icon(painterResource(R.drawable.ic_save_queue),contentDescription="Salvar fila como playlist")
                            }
                            if(playerView.id.isNotBlank()) {
                                val isFavorite=playerView.id in favoriteIds
                                IconToggleButton(checked=isFavorite,onCheckedChange={favorite(SavedTrack(playerView.id,playerView.title,playerView.artist,playerView.album))},enabled=playlistLoad.isSuccess) {
                                    Icon(painterResource(if(isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_outline),contentDescription=if(isFavorite) "Remover dos favoritos" else "Favoritar música",tint=if(isFavorite && playlistLoad.isSuccess) scheme.primary else LocalContentColor.current)
                                }
                            }
                        }
                        if(screen=="Início") {
                            IconButton(onClick={sourcePicker.launch(source)},enabled=!libraryBusy,modifier=Modifier.size(48.dp)) {
                                Icon(painterResource(R.drawable.ic_folder),contentDescription=if(source==null) "Selecionar biblioteca" else "Trocar biblioteca",modifier=Modifier.size(24.dp))
                            }
                            IconButton(onClick={source?.let { scan(it) }},enabled=source!=null&&!libraryBusy,modifier=Modifier.size(48.dp)) {
                                Icon(painterResource(R.drawable.ic_refresh),contentDescription="Atualizar biblioteca",modifier=Modifier.size(24.dp))
                            }
                        }
                        if(screen=="Biblioteca") {
                            IconButton(onClick={showSearch=!showSearch;if(!showSearch){query="";focusManager.clearFocus()}},modifier=Modifier.size(48.dp)) { Icon(painterResource(if(showSearch) R.drawable.ic_close else R.drawable.ic_search),contentDescription=if(showSearch) "Fechar pesquisa" else "Pesquisar") }
                            IconButton(onClick={showFilters=true},modifier=Modifier.size(48.dp)) { Icon(painterResource(R.drawable.ic_filter),contentDescription="Filtros e ordenação",tint=if(dupFilter||QualityIssue.isFilter(group)||group in listOf("Favoritos","Sem tags")) scheme.primary else scheme.onSurfaceVariant) }
                            Box {
                                IconButton(onClick={libraryMenu=true},modifier=Modifier.size(48.dp)) { Icon(painterResource(R.drawable.ic_more),contentDescription="Mais opções da biblioteca") }
                                DropdownMenu(expanded=libraryMenu,onDismissRequest={libraryMenu=false}) {
                                    DropdownMenuItem(text={Text("Estatísticas da biblioteca")},onClick={libraryMenu=false;screen="Estatísticas"})
                                    DropdownMenuItem(text={Text("Qualidade da biblioteca")},onClick={libraryMenu=false;screen="Qualidade"})
                                    DropdownMenuItem(text={Text("Minhas playlists")},onClick={libraryMenu=false;openedPlaylist=null;screen="Playlists"})
                                    DropdownMenuItem(text={Text("Selecionar músicas")},onClick={libraryMenu=false;selectionMode=true})
                                    DropdownMenuItem(text={Text("Selecionar todas as visíveis")},enabled=visible.isNotEmpty()&&!localBusy,onClick={libraryMenu=false;selectionMode=true;selected=selected+visible.map { it.uri }})
                                    DropdownMenuItem(text={Text("Verificar duplicatas")},enabled=!libraryBusy,onClick={libraryMenu=false;scanDuplicates()})
                                    DropdownMenuItem(text={Text("Trocar biblioteca")},enabled=!libraryBusy,onClick={libraryMenu=false;sourcePicker.launch(source)})
                                    DropdownMenuItem(text={Text("Atualizar biblioteca")},enabled=source!=null&&!libraryBusy,onClick={libraryMenu=false;source?.let { scan(it) }})
                                    DropdownMenuItem(text={Text("Analisar novamente (completa)")},enabled=source!=null&&!libraryBusy,onClick={libraryMenu=false;source?.let { scan(it, force=true) }})
                                    DropdownMenuItem(text={Text("Fila de identificação online")},onClick={libraryMenu=false;screen="Operações"})
                                    if(onlineOperation.cursor.next>0 && !onlineOperation.active && onlineOperation.phase!=OperationPhase.BLOCKED) DropdownMenuItem(text={Text("Revisar última identificação")},enabled=!localBusy,onClick={libraryMenu=false;openOnlineResults()})
                                }
                            }
                        }
                    }
                }
                if(localBusy || (status.isNotBlank() && status!="${songs.size} músicas encontradas")) item {
                    Surface(color=scheme.surfaceContainer,shape=MaterialTheme.shapes.small) {
                        Column(Modifier.fillMaxWidth().padding(8.dp)) { if(localBusy) LinearProgressIndicator(Modifier.fillMaxWidth()); Text(status,style=MaterialTheme.typography.bodySmall); if(localBusy) Text("$progress arquivos processados",style=MaterialTheme.typography.labelSmall) }
                    }
                }
                if (screen != "Operações" && screen != "Histórico" && operation.phase.showBanner(operation.resumable, screen=="Player")) item {
                    Surface(onClick={screen="Operações"},shape=MaterialTheme.shapes.small,color=scheme.primaryContainer,contentColor=scheme.onPrimaryContainer) {
                        Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Icon(painterResource(R.drawable.ic_refresh),contentDescription=null,modifier=Modifier.size(18.dp))
                            Text("Arquivos · ${operationLabel(operation)} · ${operation.cursor.next}/${operation.cursor.total}",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium)
                            Icon(painterResource(R.drawable.ic_chevron),contentDescription="Abrir operações",modifier=Modifier.size(18.dp))
                        }
                    }
                }
                if (screen !in listOf("Operações", "Histórico", "Player") && onlineOperation.phase.showBanner(onlineOperation.resumable, false)) item {
                    Surface(onClick={screen="Operações"},shape=MaterialTheme.shapes.small,color=scheme.secondaryContainer,contentColor=scheme.onSecondaryContainer) {
                        Row(Modifier.fillMaxWidth().padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            Icon(painterResource(R.drawable.ic_search),contentDescription=null,modifier=Modifier.size(20.dp))
                            Text("Identificação · ${operationLabel(onlineOperation)} · ${onlineOperation.cursor.next}/${onlineOperation.cursor.total}",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                when(screen) {
                    "Controle remoto" -> { item { RemoteMusicPanel() } }
                    "Player" -> {
                        if (!picking) item { Action("Controle remoto","Controlar a música em outro celular",R.drawable.ic_music_note) { screen="Controle remoto" } }
                        item { PlaybackPanel(playbackController,playerView,playerSong,coverCache,operation.active) { screen="Biblioteca" } }
                    }
                    "Listas inteligentes" -> {
                        if(smartLoad.isFailure) item { Text("Não foi possível ler as regras salvas. Dados preservados.",color=scheme.error); TextButton(onClick={screen="Playlists"}) { Text("Voltar") } }
                        else smartPlaylistContent(smartRules,openedSmart,smartMatches,libraryBusy||playbackController==null,indexDirty||operation.active,source!=null,playlistLoad.isSuccess,smartProfiles!=null,
                            statisticsJob!=null,!libraryBusy&&!indexDirty&&source!=null&&songs.isNotEmpty(),statisticsProgress,songs.size,
                            onScan={scanStatistics()},onCancel={statisticsJob?.cancel()},onBack={openedPlaylist=null;screen="Playlists"},onOpen={openedSmart=it},
                            onCreate={editingSmart=SmartPlaylist(java.util.UUID.randomUUID().toString(),"",SmartKind.ARTIST)},onEdit={editingSmart=it},onDelete={deletingSmart=it},
                            onPlay={tracks,id -> playSaved(tracks,id)},editable=!operation.active)
                    }
                    "Playlists" -> {
                        if(openedPlaylist==null) item { Action("Listas inteligentes","${smartRules.size} regras dinâmicas da biblioteca",R.drawable.ic_playlist) { openedSmart=null;screen="Listas inteligentes" } }
                        if(playlistLoad.isFailure) item { Text("Não foi possível ler as listas salvas. Dados preservados.",color=scheme.error) }
                        else playlistContent(playlists,openedPlaylist,libraryBusy||playbackController==null||operation.active,
                            open={openedPlaylist=it},create={createPlaylist=true},rename={renamePlaylist=it},delete={deletePlaylist=it},play={ tracks,id -> playSaved(tracks,id) },
                            remove={list,track -> editList(list.id) { it.copy(tracks=it.tracks.filterNot { t -> t.id==track.id }) } }, editable=!operation.active)
                    }
                    "Operações" -> {
                        if(operation.phase != OperationPhase.IDLE) {
                            item { Text("Operações de arquivos",style=MaterialTheme.typography.titleMedium) }
                            item { OperationPanel(operation, canResume=QueueRules.canResume(localBusy, onlineOperation.active), onResume={startOperations()}, onPause={runCatching { OperationService.pause(ctx) }.onFailure { status="Falha: ${it.message}" }}, onCancel={runCatching { OperationService.cancel(ctx) }.onFailure { status="Falha: ${it.message}" }}) }
                        }
                        if(onlineOperation.phase != OperationPhase.IDLE) {
                            item { Text("Identificação online",style=MaterialTheme.typography.titleMedium) }
                            item { OperationPanel(onlineOperation, canResume=QueueRules.canResume(localBusy, operation.active), onResume={startOperations(true)}, onPause={runCatching { OperationService.pause(ctx,true) }.onFailure { status="Falha: ${it.message}" }}, onCancel={runCatching { OperationService.cancel(ctx,true) }.onFailure { status="Falha: ${it.message}" }}) }
                            if(onlineOperation.cursor.next>0 && !onlineOperation.active && onlineOperation.phase!=OperationPhase.BLOCKED) item { Button(onClick={openOnlineResults()},enabled=!localBusy,modifier=Modifier.fillMaxWidth()) { Text("Revisar resultados (${onlineOperation.cursor.next})") } }
                        }
                        if(operation.phase == OperationPhase.IDLE && onlineOperation.phase == OperationPhase.IDLE) item { Text("Nenhuma operação ainda. Selecione músicas na biblioteca para começar.",style=MaterialTheme.typography.bodyMedium) }
                        if(operation.locked && onlineOperation.cursor.next>0) item { Text("Para gravar sugestões, finalize ou cancele a fila de arquivos anterior.",style=MaterialTheme.typography.bodySmall) }
                        item { OutlinedButton(onClick={screen="Histórico";historyRefresh++}, modifier=Modifier.fillMaxWidth()) { Text("Consultar histórico") } }
                    }
                    "Início" -> {
                        item {
                            HomeOverview(
                                hasSource=source!=null,
                                count=current.size,
                                artists=current.map { Rules.artist(it.artist) }.distinct().size,
                                albums=current.map { Rules.artist(it.artist) to Rules.album(it.album,it.year) }.distinct().size,
                                onBrowse={ mode -> browse(mode); query=""; showSearch=false; screen="Biblioteca" }
                            )
                        }
                        if (operation.resumable) item { Text("Fila pausada. Retome ou cancele para iniciar novas gravações.",style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant) }
                        if (operation.active) item { Text("Pause ou finalize a operação para trocar ou atualizar a biblioteca.",style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant) }
                        item { Text("Ouvir",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=4.dp)) }
                        item {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                HomeShortcut("Player","Fila de reprodução",R.drawable.ic_play,Modifier.weight(1f).fillMaxHeight()) { screen="Player" }
                                HomeShortcut("Playlists","${favoriteIds.size} favoritas · ${playlists.count { it.id!=PlaylistRules.FAVORITES }} listas",R.drawable.ic_favorite,Modifier.weight(1f).fillMaxHeight()) { openedPlaylist=null;screen="Playlists" }
                            }
                        }
                        if (!picking) item { HomeAction("Controle remoto","Conectar dois celulares pelo Wi-Fi",R.drawable.ic_music_note) { screen="Controle remoto" } }
                        item { HomeAction("Playlists inteligentes","Regras dinâmicas para ouvir sua coleção",R.drawable.ic_playlist) { openedSmart=null;screen="Listas inteligentes" } }
                        item { Text("Organize sua coleção",style=MaterialTheme.typography.titleMedium,modifier=Modifier.padding(top=4.dp)) }
                        item { HomeAction("Organização inteligente","Pastas por artista e álbum",R.drawable.ic_folder) { screen="Organizar" } }
                        item { HomeAction("Qualidade da biblioteca",if(quality.total==0) "Consulte as informações da coleção" else "${quality.percent}% de completude · ${quality.priorityCount} prioritárias",R.drawable.ic_info) { screen="Qualidade" } }
                        item { HomeAction("Central de duplicatas","Comparação de arquivos e qualidade técnica",R.drawable.ic_copies) { screen="Duplicatas" } }
                        item { HomeAction("Estatísticas da biblioteca","Formatos, artistas, décadas e armazenamento",R.drawable.ic_info) { screen="Estatísticas" } }
                    }
                    "Estatísticas" -> {
                        libraryStatistics?.let { stats -> statisticsContent(stats,technicalStatistics,indexDirty||operation.active,statisticsJob!=null,!libraryBusy&&!indexDirty&&source!=null,statisticsProgress,onScan={scanStatistics()},onCancel={statisticsJob?.cancel()},onBack={screen="Início"}) }
                    }
                    "Qualidade" -> {
                        qualityContent(quality,indexDirty,localBusy,compiledPattern!=null,
                            duplicateCount=duplicateReport?.let { duplicates.size },canScanDuplicates=!libraryBusy&&!indexDirty&&songs.isNotEmpty(),
                            onFilter={openQualityFilter(it)},onReview={openQualityFilter(QualityIssue.REVIEW,true)},onDuplicates={scanDuplicates()},
                            canEdit=!busy,canIdentify=!onlineBusy,
                            onTags={openQualityFilter(QualityIssue.TAG_REVIEW,true)},
                            onCovers={openQualityFilter(QualityIssue.COVER.label,true)},
                            onIdentify={onlineRequest=songs.filter { quality.matches(it.uri.toString(),QualityIssue.REVIEW) }},
                            normalizationCount=nameGroups.size,onNormalize={screen="Padronizar tags"},onAlbumCovers={screen="Central de capas"})
                    }
                    "Central de capas" -> {
                        albumCoverContent(albumCoverReport,coverExcluded,!busy&&!indexDirty&&songs.isNotEmpty(),albumCoverScanning,
                            onScan={
                                if(!busy&&!indexDirty&&!albumCoverScanning) {
                                    val snapshot=songs; val root=source
                                    albumCoverReport=null; albumCoverScanning=true; localBusy=true; progress=0; status="Analisando capas…"
                                    albumCoverJob=scope.launch {
                                        try {
                                            val result=auditAlbumCovers(ctx,snapshot) { progress=it }
                                            if(songs==snapshot && source==root && !indexDirty) albumCoverReport=result
                                            status=""
                                        } catch(e:CancellationException) { status="Análise de capas cancelada"; throw e }
                                        catch(e:Exception) { status="Falha ao analisar capas: ${e.message}" }
                                        finally { albumCoverScanning=false; localBusy=false; albumCoverJob=null }
                                    }
                                }
                            },onCancel={albumCoverJob?.cancel()},onBack={screen="Qualidade"},onOpen={albumCoverReview=it})
                    }
                    "Padronizar tags" -> {
                        normalizationContent(nameGroups,!busy&&!indexDirty,onBack={screen="Qualidade"},onOpen={normalizationGroup=it})
                    }
                    "Duplicatas" -> {
                        val report=duplicateReport
                        val matches=report?.groups.orEmpty().filter { duplicateKind==null || it.kind==duplicateKind }
                        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                            Text("Central de duplicatas",style=MaterialTheme.typography.titleLarge)
                            Text("${report?.groups?.size ?: 0} grupos · ${duplicates.size} arquivos",style=MaterialTheme.typography.titleMedium)
                            Text("Compare formato, bitrate informado, duração, tamanho e tags. Sugestões não comprovam igualdade sonora. Nada será excluído.",style=MaterialTheme.typography.bodySmall)
                            if(indexDirty) Text("Atualize a biblioteca antes de analisar.",color=scheme.error)
                            if(duplicateJob!=null) {
                                Text("$progress de $duplicateTotal nesta etapa",style=MaterialTheme.typography.labelMedium)
                                OutlinedButton(onClick={duplicateJob?.cancel()},modifier=Modifier.fillMaxWidth()) { Text("Cancelar análise") }
                            } else Button(onClick={scanDuplicates()},enabled=!libraryBusy&&!indexDirty&&songs.isNotEmpty(),modifier=Modifier.fillMaxWidth()) { Text(if(report==null) "Analisar biblioteca" else "Analisar novamente") }
                            if(report!=null) {
                                if(report.readFailures>0 || report.mp3Unavailable>0 || report.technicalFailures>0) Text("${report.readFailures} falhas de leitura integral · ${report.mp3Unavailable} MP3 sem comparação de dados · ${report.technicalFailures} arquivos sem dados técnicos.",color=scheme.error,style=MaterialTheme.typography.bodySmall)
                                Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                    FilterChip(selected=duplicateKind==null,onClick={duplicateKind=null},label={Text("Todos (${report.groups.size})")})
                                    DuplicateKind.entries.forEach { kind -> FilterChip(selected=duplicateKind==kind,onClick={duplicateKind=kind},label={Text("${when(kind){DuplicateKind.EXACT->"Idênticos";DuplicateKind.MP3->"MP3 iguais";DuplicateKind.POSSIBLE->"Possíveis"}} (${report.groups.count{it.kind==kind}})")}) }
                                }
                                OutlinedButton(onClick={browse("Todas"); dupFilter=true; query=""; screen="Biblioteca"},enabled=duplicates.isNotEmpty()&&!libraryBusy,modifier=Modifier.fillMaxWidth()) { Text("Ver todos os candidatos na biblioteca") }
                                if(matches.isEmpty()) Text("Nenhuma correspondência neste filtro.")
                            } else if(duplicateJob==null) Text("A análise é manual e não altera arquivos.")
                        } }
                        val byId=songs.associateBy { it.uri.toString() }
                        matches.forEachIndexed { index, match ->
                            val rows=match.ids.mapNotNull { report?.quality?.get(it) }
                            val suggestion=if(rows.size==match.ids.size) DuplicateQualityRules.preference(match.kind,rows) else null
                            val ordered=match.ids.sortedBy { if(it==suggestion?.id) 0 else 1 }
                            item(key="duplicate-header-$index") { Column {
                                Text("${index+1}. ${match.kind.label} · ${match.ids.size} arquivos",color=scheme.primary,style=MaterialTheme.typography.titleSmall)
                                Text(suggestion?.reason ?: "Sem preferência técnica conclusiva. Compare manualmente.",style=MaterialTheme.typography.bodySmall)
                            } }
                            items(ordered, key={ "duplicate-$index-$it" }) { id ->
                                byId[id]?.let { song -> DuplicateCandidateCard(song,report?.quality?.get(id),id==suggestion?.id,id in favoriteIds,!libraryBusy&&playbackController!=null) { play(song) } }
                            }
                        }
                    }
                    "Biblioteca" -> {
                        if(showSearch) item {
                            OutlinedTextField(query,{query=it},placeholder={Text("Buscar música, artista ou álbum")},leadingIcon={Icon(painterResource(R.drawable.ic_search),contentDescription=null)},trailingIcon={if(query.isNotEmpty()) IconButton(onClick={query=""}) { Icon(painterResource(R.drawable.ic_close),contentDescription="Limpar pesquisa") }},modifier=Modifier.fillMaxWidth().focusRequester(searchFocus),singleLine=true)
                            LaunchedEffect(Unit) { searchFocus.requestFocus() }
                        }
                        item {
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                                listOf("Músicas" to "Todas","Artistas" to "Artistas","Álbuns" to "Álbuns").forEach { (label,mode) ->
                                    val active=if(mode=="Todas") group!="Artistas"&&group!="Álbuns" else group==mode
                                    Column(Modifier.weight(1f)) {
                                        TextButton(onClick={browse(mode)},modifier=Modifier.fillMaxWidth()) { Text(label,color=if(active) scheme.primary else scheme.onSurfaceVariant,maxLines=1) }
                                        Box(Modifier.fillMaxWidth().height(2.dp).background(if(active) scheme.primary else scheme.outlineVariant))
                                    }
                                }
                            }
                            if(albumFilter!=null || artistFilter!=null) TextButton(onClick={albumFilter=null;artistFilter=null}) { Text("‹ "+(albumFilter?.second ?: artistFilter).orEmpty().ifBlank { "Voltar" }) }
                            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                                val filterName=when { dupFilter -> "Duplicatas";QualityIssue.isFilter(group)||group in listOf("Favoritos","Sem tags") -> group;else -> order.label }
                                Text("${visible.size} · $filterName",Modifier.weight(1f),style=MaterialTheme.typography.labelMedium,color=scheme.onSurfaceVariant,maxLines=1,overflow=TextOverflow.Ellipsis)
                                TextButton(onClick={play(visible.first(),visible);screen="Player"},enabled=visible.isNotEmpty()&&!libraryBusy&&playbackController!=null) { Icon(painterResource(R.drawable.ic_play),contentDescription=null,modifier=Modifier.size(18.dp));Spacer(Modifier.width(4.dp));Text("Reproduzir") }
                            }
                            if(selecting && operation.locked && !operation.active) Text("Fila pendente: retome ou cancele em Operações para gravar arquivos.",style=MaterialTheme.typography.labelSmall,color=scheme.onSurfaceVariant)
                            if(dupFilter && duplicateReport!=null) TextButton(onClick={screen="Duplicatas"}){Text("Ver grupos de duplicatas")}
                            if(QualityIssue.isFilter(group)) TextButton(onClick={clearSelection();screen="Qualidade"}) { Text("Voltar à qualidade") }
                            if(group=="Sem capa") Text("${current.count { it.hasCover == null }} capas não verificadas",style=MaterialTheme.typography.labelSmall)
                            if(source==null) OutlinedButton(onClick={sourcePicker.launch(null)},enabled=!libraryBusy,modifier=Modifier.fillMaxWidth()) { Text("Selecionar pasta de músicas") }
                            if(visible.isEmpty()) Text(if(source==null) "Selecione uma pasta de músicas." else if(localBusy) "Carregando músicas…" else "Nenhuma música neste filtro.",style=MaterialTheme.typography.bodyMedium,modifier=Modifier.padding(12.dp))
                        }
                        if(grouped) {
                            val groups=if(group=="Artistas") artists.map { Triple(it.key.ifBlank { "Artista não informado" },"${it.value.size} músicas",it.value) } else albums.map { Triple(it.key.second.ifBlank { "Álbum não informado" },it.key.first.ifBlank { "Artista não informado" },it.value) }
                            items(groups,key={it.third.first().uri.toString()}) { entry ->
                                val tracks=entry.third
                                val representative=tracks.firstOrNull { it.hasCover==true } ?: tracks.first()
                                Surface(onClick={if(group=="Artistas") artistFilter=representative.artist else albumFilter=representative.artist to representative.album},color=scheme.surface,shape=MaterialTheme.shapes.small) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                                        SongCover(representative,coverCache,Modifier.size(48.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(entry.first,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
                                            Text(if(group=="Artistas") entry.second else "${entry.second} · ${tracks.size} músicas",style=MaterialTheme.typography.bodySmall,maxLines=1,overflow=TextOverflow.Ellipsis)
                                        }
                                        Icon(painterResource(R.drawable.ic_chevron),contentDescription="Abrir grupo")
                                    }
                                }
                            }
                        } else {
                            items(visible,key={it.uri.toString()}) { song ->
                                val checked=song.uri in selected
                                var actions by remember { mutableStateOf(false) }
                                Surface(color=if(checked) scheme.primaryContainer else scheme.background,shape=MaterialTheme.shapes.small) {
                                    Row(Modifier.fillMaxWidth().combinedClickable(onClick={if(selecting) toggleSong(song) else if(!libraryBusy && picking) chooseForEditor(song) else if(!libraryBusy&&playbackController!=null) play(song,visible)},onLongClick={toggleSong(song)},onLongClickLabel="Selecionar música").padding(start=4.dp,end=0.dp,top=3.dp,bottom=3.dp),verticalAlignment=Alignment.CenterVertically) {
                                        Box(Modifier.size(44.dp),contentAlignment=Alignment.Center) {
                                            SongCover(song,coverCache,Modifier.fillMaxSize())
                                            if(checked) Surface(color=scheme.primary.copy(alpha=.88f),contentColor=scheme.onPrimary,shape=MaterialTheme.shapes.small,modifier=Modifier.fillMaxSize()) { Box(contentAlignment=Alignment.Center) { Icon(painterResource(R.drawable.ic_check),contentDescription="Selecionada") } }
                                        }
                                        Column(Modifier.weight(1f).padding(start=9.dp)) {
                                            Text(song.title,maxLines=1,overflow=TextOverflow.Ellipsis,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.bodyMedium)
                                            Text("${Rules.artist(song.artist)} · ${Rules.album(song.album,song.year)}",maxLines=1,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant)
                                            if(QualityIssue.isFilter(group)) {
                                                val labels=quality.labels(song.uri.toString())
                                                if(labels.isNotEmpty()) Text(labels.joinToString(" · "),maxLines=2,overflow=TextOverflow.Ellipsis,style=MaterialTheme.typography.labelSmall,color=scheme.primary)
                                            }
                                        }
                                        if(selecting) Checkbox(checked,{toggleSong(song)},enabled=!localBusy)
                                        else {
                                            IconButton(onClick={play(song,visible)},enabled=!libraryBusy&&playbackController!=null){Icon(painterResource(R.drawable.ic_play),contentDescription="Reproduzir ${song.title}",tint=if(!libraryBusy&&playbackController!=null) scheme.primary else scheme.onSurfaceVariant)}
                                            Box {
                                                IconButton(onClick={actions=true}){Icon(painterResource(R.drawable.ic_more),contentDescription="Opções de ${song.title}")}
                                                DropdownMenu(expanded=actions,onDismissRequest={actions=false}) {
                                                    if(picking) DropdownMenuItem(text={Text("Usar no editor")},enabled=!libraryBusy,onClick={actions=false;chooseForEditor(song)})
                                                    DropdownMenuItem(text={Text("Selecionar")},onClick={actions=false;toggleSong(song)})
                                                    DropdownMenuItem(text={Text("Detalhes do arquivo")},onClick={actions=false;details=song})
                                                    DropdownMenuItem(text={Text("Adicionar à fila")},enabled=!libraryBusy&&playbackController!=null,onClick={actions=false;appendAudio(listOf(song))})
                                                    DropdownMenuItem(text={Text(if(song.uri.toString() in favoriteIds) "Remover dos favoritos" else "Favoritar")},enabled=playlistLoad.isSuccess,onClick={actions=false;favorite(song.savedTrack())})
                                                    DropdownMenuItem(text={Text("Adicionar à playlist")},enabled=playlistLoad.isSuccess,onClick={actions=false;addToPlaylist=listOf(song.savedTrack())})
                                                    DropdownMenuItem(text={Text("Editar tags")},enabled=!busy,onClick={actions=false;metadataSongs=songs.filter { it.uri==song.uri }})
                                                    DropdownMenuItem(text={Text("Gerenciar capa")},enabled=!busy,onClick={actions=false;coverSongs=songs.filter { it.uri==song.uri }})
                                                    DropdownMenuItem(text={Text("Identificar online")},enabled=!onlineBusy,onClick={actions=false;onlineRequest=songs.filter { it.uri==song.uri }})
                                                    DropdownMenuItem(text={Text("Backup e restauração de tags")},enabled=!busy,onClick={actions=false;backupSongs=songs.filter { it.uri==song.uri }})
                                                }
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color=scheme.outlineVariant,modifier=Modifier.padding(start=56.dp))
                            }
                        }
                    }
                    "Organizar" -> {
                        item {
                            Action("Pasta de origem",source?.lastPathSegment ?: "Selecionar") { if(!libraryBusy) sourcePicker.launch(source) else status="Aguarde a operação ou análise atual." }
                            Spacer(Modifier.height(8.dp))
                            Action("Pasta de destino",dest?.lastPathSegment ?: "Selecionar") { if(!busy) destPicker.launch(dest) }
                            Spacer(Modifier.height(8.dp))
                            Card {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text("Padrão de organização", style=MaterialTheme.typography.titleMedium)
                                    Text(if(folderPattern.isBlank()) "Sem subpastas" else folderPattern, style=MaterialTheme.typography.bodySmall)
                                    Text(namePattern, color=MaterialTheme.colorScheme.secondary, style=MaterialTheme.typography.bodySmall)
                                    OutlinedButton(onClick={patternDialog=true},enabled=!busy,modifier=Modifier.fillMaxWidth()){Text("Personalizar pastas e nomes")}
                                    if (compiledPattern == null) Text("Padrão inválido. Personalize para corrigir.",color=MaterialTheme.colorScheme.error)
                                }
                            }
                            Text("${plans.size} músicas selecionadas")
                            OutlinedButton(onClick={selected=current.map { it.uri }.toSet()},enabled=!busy&&current.isNotEmpty(),modifier=Modifier.fillMaxWidth()){Text("Selecionar biblioteca inteira")}
                            if(copyConflicts.isNotEmpty() || renameConflicts.isNotEmpty()) Text("Conflitos na seleção: ${copyConflicts.size} destino(s) de cópia/movimentação e ${renameConflicts.size} de renomeação. Edite as propostas ou mude o padrão.", color=MaterialTheme.colorScheme.error, style=MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                listOf("Copiar","Mover","Renomear").forEach { m ->
                                    Button(onClick={confirm=m},enabled=!busy&&plans.isNotEmpty()&&(if(m=="Renomear") renameConflicts.isEmpty() else dest!=null&&copyConflicts.isEmpty()),modifier=Modifier.weight(1f),contentPadding=PaddingValues(horizontal=4.dp,vertical=10.dp)){Text(m,style=MaterialTheme.typography.labelMedium)}
                                }
                            }
                            Text("Prévia das alterações",style=MaterialTheme.typography.titleMedium)
                        }
                        items(plans,key={it.song.uri.toString()}) { p ->
                            Card { Column(Modifier.padding(12.dp)) {
                                Text(p.song.original,style=MaterialTheme.typography.bodySmall)
                                Text(p.relativePath,color=MaterialTheme.colorScheme.secondary)
                                Text("Só renomear: ${p.filename}",style=MaterialTheme.typography.labelSmall)
                                if(OrganizationRules.conflictKey(p.folders + p.filename) in copyConflicts) Text("Destino repetido na seleção",color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.labelSmall)
                                if(OrganizationRules.conflictKey(renamePath(p)) in renameConflicts) Text("Nome repetido na pasta de origem",color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.labelSmall)
                                TextButton(onClick={editor=p.song},enabled=!busy){Text("Editar proposta")}
                            } }
                        }
                    }
                    "Histórico" -> {
                        if(operation.phase!=OperationPhase.IDLE) item {
                            Action("Operações e identificação", "Arquivos: ${operationLabel(operation)} · Online: ${operationLabel(onlineOperation)}", R.drawable.ic_refresh) { screen="Operações" }
                        }
                        val rows=historySnapshot.entries
                        val reversible=rows.filter { it.canUndo }
                        val lastBatch=reversible.firstOrNull()?.batch
                        val lastEntries=reversible.filter { it.batch==lastBatch }.sortedByDescending { it.index }
                        val filtered=when(historyFilter) {
                            "Reversíveis" -> reversible
                            "Revisar" -> rows.filter { it.result != OperationResult.OK || it.undoState in listOf(UndoState.RUNNING,UndoState.REVIEW) }
                            "Desfeitas" -> rows.filter { it.undoState==UndoState.DONE }
                            else -> rows
                        }
                        item {
                            Card(colors=CardDefaults.cardColors(containerColor=scheme.primaryContainer,contentColor=scheme.onPrimaryContainer)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text("Histórico de operações",style=MaterialTheme.typography.titleMedium)
                                    Text("${rows.size} registros · ${reversible.size} reversíveis · ${rows.count { it.undoState==UndoState.DONE }} desfeitas",style=MaterialTheme.typography.bodySmall)
                                    if(lastEntries.isNotEmpty()) Button(onClick={undoConfirmation=lastEntries},enabled=!busy && !historyLoading,modifier=Modifier.fillMaxWidth()) { Text("Desfazer último lote reversível (${lastEntries.size})") }
                                    if(busy) Text("Finalize ou cancele a fila atual para desfazer.",style=MaterialTheme.typography.bodySmall)
                                    Text("Registros detalhados disponíveis a partir da alpha.14.",style=MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick={historyRefresh++},enabled=!historyLoading){Text("Atualizar")}
                                OutlinedButton(onClick={
                                    scope.launch {
                                        try {
                                            val f=withContext(Dispatchers.IO) {
                                                File(File(cacheDir,"reports").apply{mkdirs()},"ALStudio-Music-diagnostico.txt").apply {
                                                    val snapshot=journal.snapshot()
                                                    bufferedWriter().use { w ->
                                                        w.appendLine("ALStudio ${BuildConfig.VERSION_NAME} · Música\nAndroid ${android.os.Build.VERSION.SDK_INT}\nABI ${android.os.Build.SUPPORTED_ABIS.joinToString()}\n\nHISTÓRICO E REVERSÕES")
                                                        snapshot.entries.forEach { e -> w.appendLine("${e.time} | ${e.mode} | ${e.name} | ${e.resultLabel()} | ${e.message} | ${e.undoLabel()} | ${e.undoMessage}") }
                                                        w.appendLine("Registros ilegíveis: ${snapshot.unreadable}\n\nLOG TÉCNICO\n${library.history()}")
                                                    }
                                                }
                                            }
                                            val u=FileProvider.getUriForFile(ctx,"$packageName.diagnostics",f)
                                            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_STREAM,u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),"Exportar diagnóstico"))
                                        } catch(e:CancellationException) { throw e } catch(e:Exception) { status="Falha ao exportar: ${e.message}" }
                                    }
                                }) { Text("Exportar TXT") }
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                listOf("Todas","Reversíveis","Revisar","Desfeitas").forEach { filter -> FilterChip(selected=historyFilter==filter,onClick={historyFilter=filter;historyLimit=50},label={Text(filter)}) }
                            }
                            if(historyLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                            if(historyError.isNotBlank()) Text(historyError,color=scheme.error)
                            if(historySnapshot.unreadable>0) Text("${historySnapshot.unreadable} registros ilegíveis; consulte o diagnóstico.",color=scheme.error)
                            if(filtered.isEmpty() && !historyLoading) Text("Nenhum registro neste filtro.",style=MaterialTheme.typography.bodyMedium)
                        }
                        items(filtered.take(historyLimit),key={it.id}) { e -> HistoryCard(e,!busy && !historyLoading) { undoConfirmation=listOf(e) } }
                        if(filtered.size>historyLimit) item { OutlinedButton(onClick={historyLimit+=50},modifier=Modifier.fillMaxWidth()) { Text("Mostrar mais (${filtered.size-historyLimit})") } }
                        item {
                            OutlinedButton(onClick={showTechnicalHistory=!showTechnicalHistory},modifier=Modifier.fillMaxWidth()) { Text(if(showTechnicalHistory) "Ocultar log técnico" else "Ver log técnico") }
                            if(showTechnicalHistory) Text(history.lineSequence().toList().takeLast(100).joinToString("\n").ifBlank { "Nenhuma operação registrada." },style=MaterialTheme.typography.bodySmall)
                        }
                    }
                    "Ajustes" -> {
                        item { Text("A aparência e as atualizações seguem as configurações do ALStudio.",style=MaterialTheme.typography.bodySmall) }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                    Text("Atualização da biblioteca",style=MaterialTheme.typography.titleMedium)
                                    LibraryRefreshMode.entries.forEach { mode ->
                                        Row(verticalAlignment=Alignment.CenterVertically) {
                                            RadioButton(selected=refreshMode==mode,onClick={refreshMode=mode;prefs.edit().putString("refreshMode",mode.name).apply()})
                                            Column(Modifier.weight(1f)) {
                                                Text(mode.label)
                                                Text(when(mode) { LibraryRefreshMode.MANUAL -> "Abrir a lista salva sem varredura"; LibraryRefreshMode.STARTUP -> "Verificar alterações ao abrir"; LibraryRefreshMode.DAILY -> "Verificar na primeira abertura do dia" },style=MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    Text(indexDay?.let { "Última análise: $it · ${songs.size} músicas" } ?: "Nenhum índice completo salvo",style=MaterialTheme.typography.labelSmall)
                                    if(indexDirty) Text("Índice precisa de revisão",color=scheme.error,style=MaterialTheme.typography.labelSmall)
                                    OutlinedButton(onClick={source?.let { scan(it) }},enabled=source!=null&&!libraryBusy,modifier=Modifier.fillMaxWidth()) { Text("Atualizar biblioteca agora") }
                                }
                            }
                        }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
                                    Text("Backup de metadados",style=MaterialTheme.typography.titleMedium)
                                    Text("${backupSummary.first} registros · ${"%.1f".format(backupSummary.second / 1048576.0)} MiB",style=MaterialTheme.typography.bodySmall)
                                    Text("Exporte as tags e capas originais. A importação preserva backups existentes e não altera músicas. Mantenha os caminhos originais para restaurar.",style=MaterialTheme.typography.bodySmall)
                                    val available=!localBusy&&!operation.active&&!onlineOperation.active
                                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick={exportBackupPicker.launch("ALStudio-Music-backups-${java.time.LocalDate.now()}.zip")},enabled=available&&backupSummary.first>0,modifier=Modifier.weight(1f)) { Text("Exportar ZIP") }
                                        OutlinedButton(onClick={importBackupPicker.launch(arrayOf("application/zip","application/octet-stream","application/x-zip-compressed"))},enabled=available,modifier=Modifier.weight(1f)) { Text("Importar ZIP") }
                                    }
                                    TextButton(onClick={screen="Biblioteca"}) { Text("Criar ou restaurar tags na biblioteca") }
                                }
                            }
                        }
                        item { Action("Identificação acústica", "Configurar AcoustID (opcional)") { acousticSettings=true } }
                        item { Action("Diagnóstico e histórico","Exportar registros de operações") { screen="Histórico";historyRefresh++ }; OutlinedButton(onClick={stopAudio()},modifier=Modifier.fillMaxWidth()){Text("Parar reprodução")} }
                    }
                }
            }
            if(screen=="Biblioteca" && source!=null) PullToRefreshDefaults.Indicator(state=refreshGesture,isRefreshing=localBusy,modifier=Modifier.align(Alignment.TopCenter))
            }
        }
        backupSongs?.let { list ->
            TagBackupDialog(list, onClose={backupSongs=null}, onStart={ mode, eligible ->
                if (!busy) {
                    try {
                        operationStore.enqueue(mode, null, eligible.map { Plan(it,"","",it.original) })
                        backupSongs=null; selected=emptySet(); selectionMode=false; status=""; screen="Operações"; startOperations()
                    } catch (e: Exception) { backupSongs=null; status="Falha ao preparar backup: ${e.message}" }
                } else { backupSongs=null; status="Finalize a fila atual." }
            })
        }
        undoConfirmation?.let { entries -> UndoConfirm(entries,onDismiss={undoConfirmation=null},onConfirm={
            if(!busy) {
                try {
                    operationStore.enqueue("Desfazer",null,entries.map { it.plan() })
                    undoConfirmation=null; selected=emptySet(); selectionMode=false; status=""; screen="Operações"; startOperations()
                } catch(e:Exception) { undoConfirmation=null; status="Falha ao preparar reversão: ${e.message}" }
            } else { undoConfirmation=null; status="Finalize a fila atual antes de desfazer." }
        }) }
        if (patternDialog) OrganizationPatternDialog(folderPattern, namePattern, chosen.firstOrNull() ?: current.firstOrNull(), onDismiss={patternDialog=false}, onSave={folder,name ->
            folderPattern=folder; namePattern=name
            prefs.edit().putString("folderPattern",folder).putString("namePattern",name).apply()
            patternDialog=false
        })
        if(acousticSettings) AcousticSettingsDialog(ctx,onClose={
            acousticSettings=false; onlineRequest=reopenIdentification; reopenIdentification=null
        })
        onlineRequest?.let { list ->
            IdentificationDialog(ctx,list.size,onlineBusy,onClose={onlineRequest=null},onConfigure={reopenIdentification=list;onlineRequest=null;acousticSettings=true},onStart={ mode ->
                try { require(QueueRules.canEnqueue(localBusy, onlineStore.state.value.locked, operationStore.state.value.active)) { "Pause a fila ativa ou finalize a pesquisa anterior." }; onlineStore.enqueue("Identificar",null,list.map { Plan(it,"","",it.original,identificationMode=mode) }); onlineRequest=null; status=""; screen="Operações"; startOperations(true) }
                catch(e:Exception){onlineRequest=null;status="Falha ao iniciar identificação: ${e.message}"}
            })
        }
        onlineReviews?.let { rows ->
            OnlineReviewDialog(ctx,onlineOperation.id,rows,onDismiss={onlineReviews=null},canSave=!busy,onSave={ approved ->
                if(!busy) { try { operationStore.enqueue("Metadados",null,approved); onlineReviews=null; selected=emptySet(); selectionMode=false; status=""; screen="Operações"; startOperations() }
                catch(e:Exception){ status="Falha ao salvar fila: ${e.message}"; onlineReviews=null } }
            })
        }
        coverSongs?.let { list ->
            CoverDialog(list, coverCache, ctx, onDismiss={coverSongs=null}, onSave={ coverPlans ->
                if (!busy) {
                        try {
                        operationStore.enqueue("Metadados", null, coverPlans)
                        coverSongs=null; selected=emptySet(); selectionMode=false; status=""; screen="Operações"
                        startOperations()
                    } catch(e:Exception) { coverSongs=null; status="Falha ao salvar fila: ${e.message}" }
                }
            })
        }
        albumCoverReview?.let { album ->
            AlbumCoverReview(album,songs,coverCache,!busy&&!indexDirty&&albumCoverReport?.contains(album)==true,
                onClose={albumCoverReview=null},onApply={ reviewed,variant,members ->
                    if(!busy&&!indexDirty&&albumCoverReport?.contains(reviewed)==true) {
                        val snapshot=songs; val root=source
                        val indexed=snapshot.associateBy { it.uri.toString() }
                        val donor=indexed[variant.members.first().track.id]
                        val targets=members.mapNotNull { indexed[it.track.id] }
                        if(donor==null||targets.size!=members.size||targets.isEmpty()||targets.any { !it.supportsTagEditing() }) {
                            albumCoverReview=null; status="Biblioteca alterada; analise novamente."
                        } else {
                            albumCoverReview=null; localBusy=true; status="Preparando capa escolhida…"; progress=0
                            scope.launch {
                                var asset=""; var queued=false
                                try {
                                    asset=withContext(Dispatchers.IO) {
                                        val data=requireNotNull(readAlbumCover(ctx,donor)) { "Capa não encontrada" }
                                        // Recheck every target before staging: an external edit may not yet be indexed.
                                        targets.zip(members).forEach { (song,member) ->
                                            currentCoroutineContext().ensureActive()
                                            val actual=readAlbumCover(ctx,song)
                                            require(when(member.reading.state) {
                                                CoverState.MISSING -> actual==null
                                                CoverState.IMAGE -> actual!=null&&AlbumCoverRules.hash(actual)==member.reading.hash
                                                CoverState.UNVERIFIED -> false
                                            }) { "A capa de ${song.original} mudou; analise novamente." }
                                        }
                                        require(AlbumCoverRules.hash(data)==variant.hash) { "A capa de origem mudou; analise novamente." }
                                        val imported=CoverAssets.importBytes(ctx,data); imported.second.recycle(); imported.first
                                    }
                                    require(songs==snapshot&&source==root&&!indexDirty&&QueueRules.canEnqueue(false,operationStore.state.value.locked,onlineStore.state.value.active)) { "Biblioteca ou fila alterada; analise novamente." }
                                    val patch=TagPatch(coverAction=CoverAction.REPLACE,coverAsset=asset); patch.validate()
                                    operationStore.enqueue("Metadados",null,targets.map { Plan(it,"","",it.original,patch) })
                                    queued=true; albumCoverReport=null; clearSelection(); status=""; screen="Operações"
                                } catch(e:CancellationException) { throw e }
                                catch(e:Exception) { albumCoverReport=null; status="Falha ao preparar capas: ${e.message}" }
                                finally { if(!queued&&asset.isNotEmpty()) CoverAssets.remove(ctx,asset); localBusy=false }
                                if(queued) startOperations()
                            }
                        }
                    }
                })
        }
        normalizationGroup?.let { group ->
            NormalizationDialog(group,songs,enabled=!busy&&!indexDirty&&group in nameGroups,onClose={normalizationGroup=null},onSave={ tagPlans ->
                require(!indexDirty && group in nameGroups && QueueRules.canEnqueue(localBusy,operationStore.state.value.locked,onlineStore.state.value.active)) { "Biblioteca ou fila alterada; revise novamente." }
                val fresh=songs.associateBy { it.uri }
                require(tagPlans.isNotEmpty() && tagPlans.all { fresh[it.song.uri]==it.song }) { "Biblioteca alterada; revise novamente." }
                operationStore.enqueue("Metadados",null,tagPlans)
                normalizationGroup=null; clearSelection(); status=""; screen="Operações"; startOperations()
            })
        }
        metadataSongs?.let { list ->
            MetadataDialog(list, onDismiss={metadataSongs=null}, onSave={ tagPlans ->
                if (!busy) {
                        try {
                        operationStore.enqueue("Metadados", null, tagPlans)
                        metadataSongs=null; selected=emptySet(); selectionMode=false; status=""; screen="Operações"
                        startOperations()
                    } catch (e:Exception) { metadataSongs=null; status="Falha ao salvar fila: ${e.message}" }
                }
            })
        }
        confirm?.let { m -> AlertDialog(onDismissRequest={confirm=null},title={Text("$m ${plans.size} músicas?")},text={Text(when(m){"Mover"->"A cópia será verificada por SHA-256 antes de remover o original. Conflitos serão ignorados.";"Renomear"->"Apenas o nome do arquivo será alterado. O áudio e as tags internas serão preservados.";else->"Os arquivos originais serão preservados. Destinos existentes não serão sobrescritos."})},confirmButton={Button(onClick={confirm=null;runOperation(m)}){Text("Confirmar")}},dismissButton={TextButton(onClick={confirm=null}){Text("Cancelar")}}) }
        editingSmart?.let { draft -> SmartRuleDialog(draft,{editingSmart=null}) { rule ->
            val next=if(smartRules.any { it.id==rule.id }) smartRules.map { if(it.id==rule.id) rule else it } else smartRules+rule
            persistSmart(next); editingSmart=null; openedSmart=rule.id
        } }
        deletingSmart?.let { rule -> AlertDialog(onDismissRequest={deletingSmart=null},title={Text("Excluir lista inteligente?")},text={Text("Somente a regra será removida. Nenhuma música ou playlist manual será excluída.")},confirmButton={TextButton(onClick={
            try { persistSmart(smartRules.filterNot { it.id==rule.id }); openedSmart=null; deletingSmart=null }
            catch(e:Exception) { status=e.message ?: "Falha ao excluir regra"; deletingSmart=null }
        }) { Text("Excluir") }},dismissButton={TextButton(onClick={deletingSmart=null}) { Text("Cancelar") }}) }
        if(createPlaylist) PlaylistNameDialog("Nova playlist",onDismiss={createPlaylist=false}) { raw ->
            require(playlists.count { it.id!=PlaylistRules.FAVORITES }<PlaylistRules.MAX_LISTS) { "Limite de ${PlaylistRules.MAX_LISTS} playlists." }
            val name=PlaylistRules.availableName(raw,playlists)
            val p=SavedPlaylist(java.util.UUID.randomUUID().toString(),name,PlaylistRules.merge(emptyList(),addToPlaylist.orEmpty()))
            persistLists(playlists+p);createPlaylist=false;addToPlaylist=null;openedPlaylist=p.id;screen="Playlists"
        }
        if(!createPlaylist) addToPlaylist?.let { incoming -> PlaylistPicker(playlists,incoming.size,{addToPlaylist=null},add={ p ->
            try {
                val merged=PlaylistRules.merge(p.tracks,incoming)
                persistLists(playlists.map { if(it.id==p.id) it.copy(tracks=merged) else it });addToPlaylist=null
                Toast.makeText(ctx,"${merged.size-p.tracks.size} músicas adicionadas",Toast.LENGTH_SHORT).show()
            } catch(e:Exception) { Toast.makeText(ctx,e.message ?: "Falha ao salvar",Toast.LENGTH_LONG).show() }
        },create={createPlaylist=true}) }
        renamePlaylist?.let { p -> PlaylistNameDialog("Renomear playlist",p.name,{renamePlaylist=null}) { raw ->
            val name=PlaylistRules.availableName(raw,playlists,p.id);persistLists(playlists.map { if(it.id==p.id) it.copy(name=name) else it });renamePlaylist=null
        } }
        deletePlaylist?.let { p -> AlertDialog(onDismissRequest={deletePlaylist=null},title={Text("Excluir playlist?")},text={Text("A lista ${p.name} será removida. Nenhum arquivo de áudio será excluído.")},confirmButton={Button(onClick={try { persistLists(playlists.filterNot { it.id==p.id });openedPlaylist=null;deletePlaylist=null } catch(e:Exception) { Toast.makeText(ctx,e.message ?: "Falha ao excluir",Toast.LENGTH_LONG).show() }}){Text("Excluir lista")}},dismissButton={TextButton(onClick={deletePlaylist=null}){Text("Cancelar")}}) }
        if(showFilters) AlertDialog(onDismissRequest={showFilters=false},title={Text("Filtros e ordenação")},text={Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())) {
            Text("Mostrar",style=MaterialTheme.typography.titleSmall)
            (listOf("Todas","Favoritos","Sem tags","Duplicatas",QualityIssue.REVIEW,QualityIssue.TAG_REVIEW,QualityIssue.PRIORITY) + QualityIssue.entries.map { it.label }).forEach { label ->
                val checked=if(label=="Duplicatas") dupFilter else !dupFilter&&(group==label || label=="Todas"&&group in listOf("Álbuns","Artistas"))
                Row(verticalAlignment=Alignment.CenterVertically) { RadioButton(checked,{browse(if(label=="Duplicatas") "Todas" else label);dupFilter=label=="Duplicatas"});Text(label) }
            }
            if(dupFilter && duplicateReport==null) Text("Faça uma análise de duplicatas pelo menu da biblioteca.",style=MaterialTheme.typography.bodySmall)
            HorizontalDivider();Text("Ordenar por",style=MaterialTheme.typography.titleSmall,modifier=Modifier.padding(top=8.dp))
            LibraryOrder.entries.forEach { option -> Row(verticalAlignment=Alignment.CenterVertically) { RadioButton(order==option,{order=option});Text(option.label) } }
        }},confirmButton={TextButton(onClick={showFilters=false}) { Text("Concluir") }})
        details?.let { song -> AlertDialog(onDismissRequest={details=null},title={Text("Detalhes da música")},text={Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(song.title,style=MaterialTheme.typography.titleMedium)
            listOf("Arquivo" to song.original,"Artista" to song.artist,"Álbum" to song.album,"Ano" to song.year,"Gênero" to song.genre,"Faixa" to song.track,"Formato" to song.mime,"Tamanho" to "${song.size/1024} KB","Duração" to "${song.duration/1000} s").forEach { (label,value) -> Text("$label: ${value.ifBlank { "Não informado" }}",style=MaterialTheme.typography.bodySmall) }
        }},confirmButton={TextButton(onClick={details=null}) { Text("Fechar") }}) }
        editor?.let { s -> var title by remember(s.uri){mutableStateOf(s.title)}; var artist by remember(s.uri){mutableStateOf(s.artist)}; var album by remember(s.uri){mutableStateOf(s.album)}; var year by remember(s.uri){mutableStateOf(s.year)}; var track by remember(s.uri){mutableStateOf(s.track)}; var name by remember(s.uri){mutableStateOf(filenames[s.uri].orEmpty())}; AlertDialog(onDismissRequest={editor=null},title={Text("Editar proposta")},text={Column(verticalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())) { Text("Dados usados apenas na organização. Para gravar tags internas, use Editar tags na Biblioteca.",style=MaterialTheme.typography.bodySmall); OutlinedTextField(title,{title=it},label={Text("Título")},singleLine=true); OutlinedTextField(artist,{artist=it},label={Text("Artista")},singleLine=true); OutlinedTextField(album,{album=it},label={Text("Álbum")},singleLine=true); Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(year,{year=it},label={Text("Ano")},modifier=Modifier.weight(1f),singleLine=true);OutlinedTextField(track,{track=it},label={Text("Faixa")},modifier=Modifier.weight(1f),singleLine=true)}; OutlinedTextField(name,{name=it},label={Text("Nome personalizado (opcional)")},singleLine=true) }},confirmButton={Button(onClick={edits=edits+(s.uri to s.copy(title=title,artist=artist,album=album,year=year.trim().takeIf { it.matches(Regex("[0-9]{4}")) && it != "0000" }.orEmpty(),track=track));filenames=if(name.isBlank())filenames-s.uri else filenames+(s.uri to name);selected=selected+s.uri;editor=null}){Text("Salvar proposta")}},dismissButton={TextButton(onClick={editor=null}){Text("Cancelar")}}) }
    }
    @Composable private fun HomeOverview(hasSource:Boolean,count:Int,artists:Int,albums:Int,onBrowse:(String)->Unit) {
        val heroStart=Color(0xFF6818B5)
        val heroEnd=Color(0xFF461086)
        Surface(shape=MaterialTheme.shapes.large,contentColor=Color.White,modifier=Modifier.fillMaxWidth()) {
            Column(Modifier.background(Brush.linearGradient(listOf(heroStart,heroEnd))).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Minha biblioteca",style=MaterialTheme.typography.titleLarge)
                        Text(if(hasSource) "Sua coleção musical" else "Toque na pasta acima para começar",style=MaterialTheme.typography.bodySmall,color=Color(0xFFF2E7FF))
                    }
                    Icon(painterResource(R.drawable.ic_album),contentDescription=null,modifier=Modifier.size(30.dp),tint=Color(0xFFF2E7FF))
                }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    HomeMetric("Músicas",count,R.drawable.ic_music_note,Modifier.weight(1f).fillMaxHeight()) { onBrowse("Todas") }
                    HomeMetric("Artistas",artists,R.drawable.ic_artist,Modifier.weight(1f).fillMaxHeight()) { onBrowse("Artistas") }
                    HomeMetric("Álbuns",albums,R.drawable.ic_album,Modifier.weight(1f).fillMaxHeight()) { onBrowse("Álbuns") }
                }
            }
        }
    }
    @Composable private fun HomeMetric(label:String,value:Int,icon:Int,modifier:Modifier,onClick:()->Unit) {
        Surface(onClick=onClick,modifier=modifier,shape=MaterialTheme.shapes.small,color=Color.White.copy(alpha=.13f),contentColor=Color.White) {
            Column(Modifier.fillMaxWidth().heightIn(min=88.dp).padding(horizontal=8.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(19.dp))
                Text(value.toString(),style=MaterialTheme.typography.titleLarge)
                Text(label,style=MaterialTheme.typography.labelMedium)
            }
        }
    }
    @Composable private fun HomeShortcut(title:String,subtitle:String,icon:Int,modifier:Modifier,onClick:()->Unit) {
        val scheme=MaterialTheme.colorScheme
        OutlinedCard(onClick=onClick,modifier=modifier,colors=CardDefaults.outlinedCardColors(containerColor=scheme.surface),border=BorderStroke(1.dp,scheme.outlineVariant)) {
            Column(Modifier.fillMaxWidth().heightIn(min=108.dp).padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp, Alignment.CenterVertically)) {
                Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(22.dp),tint=scheme.primary)
                Text(title,style=MaterialTheme.typography.titleMedium)
                Text(subtitle,style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant)
            }
        }
    }

    @Composable private fun HomeAction(title:String,subtitle:String,icon:Int,onClick:()->Unit) {
        Action(title, subtitle, icon, home = true, onClick = onClick)
    }
    @Composable private fun Action(title:String,subtitle:String,icon:Int=R.drawable.ic_folder,home:Boolean=false,onClick:()->Unit) {
        val scheme=MaterialTheme.colorScheme
        val (bg,fg)=when(icon){R.drawable.ic_info->scheme.tertiaryContainer to scheme.onTertiaryContainer;R.drawable.ic_copies->scheme.secondaryContainer to scheme.onSecondaryContainer;else->scheme.primaryContainer to scheme.onPrimaryContainer}
        OutlinedCard(onClick=onClick,modifier=Modifier.fillMaxWidth(),colors=CardDefaults.outlinedCardColors(containerColor=scheme.surface),border=BorderStroke(1.dp,scheme.outlineVariant)) {
            val rowModifier = if (home) Modifier.fillMaxWidth().heightIn(min=72.dp)
                .padding(horizontal=12.dp, vertical=14.dp) else Modifier.padding(9.dp)
            Row(rowModifier,verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Surface(color=bg,contentColor=fg,shape=RoundedCornerShape(13.dp),modifier=Modifier.size(if (home) 40.dp else 36.dp)) { Box(contentAlignment=Alignment.Center){Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(23.dp))} }
                Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(if (home) 4.dp else 0.dp)) {
                    Text(title,style=MaterialTheme.typography.titleMedium)
                    Text(subtitle,style=MaterialTheme.typography.bodySmall,color=scheme.onSurfaceVariant,
                        maxLines=if (home) Int.MAX_VALUE else 2,overflow=TextOverflow.Ellipsis)
                }
                Icon(painterResource(R.drawable.ic_chevron),contentDescription=null,tint=scheme.onSurfaceVariant,modifier=Modifier.size(20.dp))
            }
        }
    }
}
