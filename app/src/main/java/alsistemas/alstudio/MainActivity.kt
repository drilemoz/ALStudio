package alsistemas.alstudio
import alsistemas.alstudio.EditorDiagnosticPolicy.MediaStage
import alsistemas.alstudio.EditorDiagnosticPolicy.Result as MediaResult
import alsistemas.alstudio.EditorDiagnosticPolicy.Target
import android.net.Uri
import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        DiagnosticRecorder.initialize(applicationContext)
        setContent { ALStudioApp() }
    }
}
@Composable fun ALStudioApp() {
    val context = LocalContext.current
    val projectSession: EditorProjectViewModel = viewModel()
    val store = projectSession.store
    val backupStore = remember(context) { ProjectBackupStore(context.applicationContext) }
    val draftRecoveryStore = remember(context) { ProjectDraftRecoveryStore(context.applicationContext) }
    val whatsNewSeen = remember(context) { WhatsNewSeenStore(context.applicationContext) }
    val githubUpdates = remember(context) { GitHubUpdateManager(context.applicationContext) }
    val mediaController = remember(context) { MediaImportController(context.applicationContext) }
    val importScope = rememberCoroutineScope()
    AppForegroundMaintenance(context, githubUpdates, importScope)
    val mediaTasks = remember(mediaController) { MediaImportTasks(mediaController) }
    var activeMediaTask by remember { mutableStateOf<MediaTaskKind?>(null) }; var capturingInitialFrame by remember { mutableStateOf(false) }
    val mediaTaskCoordinator = remember(importScope) {
        MediaTaskCoordinator(importScope,
            onActiveChange = { activeMediaTask = it },
            onError = { error ->
                DiagnosticRecorder.exception("media_import", error)
                android.widget.Toast.makeText(context, "Não foi possível importar esta mídia",
                    android.widget.Toast.LENGTH_LONG).show()
            })
    }
    DisposableEffect(mediaTaskCoordinator) {
        onDispose { mediaTaskCoordinator.cancel() }
    }
    var diagnosticsEnabled by remember { mutableStateOf(DiagnosticRecorder.isEnabled()) }
    var theme by remember { mutableStateOf(store.theme()) }
    val workspace = rememberSaveable(saver = EditorWorkspaceState.Saver) {
        EditorWorkspaceState().apply {
            if (whatsNewSeen.shouldOpen()) {
                screen = "whats_new"
                previous = "home"
            }
        }
    }
    var screen by workspace::screen
    val activeProjectId = projectSession.activeProjectId
    val projects = projectSession.projects
    val project = projectSession.project
    val narrationDraft = remember(project?.id) { GeminiNarrationDraft() }
    val standaloneVoiceDraft = remember { StandaloneVoiceDraft() }
    val homeState = rememberSaveableStateHolder()
    var voiceHubTab by rememberSaveable { mutableIntStateOf(0) }
    var offlineVoiceEntry by rememberSaveable { mutableStateOf("menu") }
    val projectNarrationScript = remember(project?.id) { StandaloneVoiceDraft() }
    var resumeVideoPreview by remember { mutableStateOf(false) }
    var protectingMedia by remember { mutableStateOf(false) }
    ProjectBackupLifecycle(backupStore, if (projectSession.isEditingDraft) "" else activeProjectId, screen)
    var interruptedDraft by remember { mutableStateOf(draftRecoveryStore.load(projects)) }
    var invalidRecovery by remember { mutableStateOf(interruptedDraft == null && draftRecoveryStore.hasStoredDraft()) }
    LaunchedEffect(interruptedDraft, invalidRecovery) {
        if ((interruptedDraft != null || invalidRecovery) && screen != "home") screen = "home"
    }
    ProjectDraftRecoveryLifecycle(draftRecoveryStore, project,
        projectSession.draftBaseline, projectSession.hasPendingChanges)
    var selectedClip by workspace::selectedClip
    var selectedAudioTrackId by workspace::selectedAudioTrackId
    var selectedVoiceCueId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedSubtitleId by workspace::selectedSubtitleId
    var positionMs by workspace::positionMs
    var pendingPicker by rememberSaveable { mutableStateOf("") }
    var incomingMainImage by remember { mutableStateOf<Uri?>(null) }
    var pendingVideoInsertion by remember { mutableStateOf<PendingVideoInsertion?>(null) }
    var importedAudioSourceVideo by rememberSaveable { mutableStateOf<Uri?>(null) }
    var mediaOrigin by rememberSaveable { mutableStateOf("editor") }
    var selectedOverlayId by workspace::selectedOverlayId
    var mediaAction by rememberSaveable { mutableStateOf("add") }
    var previous by workspace::previous
    LaunchedEffect(project) {
        workspace.reconcile(project, mediaOrigin, mediaAction)
    }
    var pendingOverlap by remember { mutableStateOf<OverlapConfirmation?>(null) }
    var pendingSequential by remember { mutableStateOf<SequentialConfirmation?>(null) }
    var pendingProjectDelete by remember { mutableStateOf<VideoProject?>(null) }
    var pendingProjectRename by remember { mutableStateOf<VideoProject?>(null) }; var projectRenameInput by rememberSaveable { mutableStateOf("") }
    var pendingDeleteAll by remember { mutableStateOf(false) }
    var pendingExitEditor by remember { mutableStateOf(false) }
    var useEndingVideo by rememberSaveable { mutableStateOf(false) }; var useEndingLaugh by rememberSaveable { mutableStateOf(false) }
    var pendingNewProjectName by rememberSaveable { mutableStateOf(false) }; var endingSetupOrigin by rememberSaveable { mutableStateOf<String?>(null) }
    var newProjectName by rememberSaveable { mutableStateOf("Meu vídeo") }
    var newCompilation by rememberSaveable { mutableStateOf(false) }
    val compilationPrefs = remember(context) { context.getSharedPreferences("compilation_bookends", 0) }
    var introUri by rememberSaveable { mutableStateOf(compilationPrefs.getString("intro", "").orEmpty()) }
    var outroUri by rememberSaveable { mutableStateOf(compilationPrefs.getString("outro", "").orEmpty()) }
    var includeIntro by rememberSaveable { mutableStateOf(compilationPrefs.getBoolean("include_intro", true)) }
    var includeOutro by rememberSaveable { mutableStateOf(compilationPrefs.getBoolean("include_outro", true)) }
    var showBookends by rememberSaveable { mutableStateOf(false) }
    var pickingIntro by rememberSaveable { mutableStateOf(true) }
    var catalogAlertDismissed by rememberSaveable { mutableStateOf(false) }
    val palette = alStudioColorScheme(theme)
    fun write(p: VideoProject): Boolean = try {
        projectSession.stage(ClipAudioBindings.pruneDeleted(p))
        DiagnosticRecorder.action(screen, "project_draft_changed")
        true
    } catch (failure: Exception) {
        DiagnosticRecorder.exception("project_draft_failure", failure)
        android.widget.Toast.makeText(context,
            "Não foi possível aplicar a alteração; o projeto foi preservado.",
            android.widget.Toast.LENGTH_LONG).show()
        false
    }
    ProjectMediaProtectionLifecycle(project, screen, activeMediaTask != null,
        onBusyChanged = { protectingMedia = it }, onProtected = { write(it) })
    fun leaveEditor(decision: String, draftName: String? = null): Boolean {
        val completed = runCatching {
            val savedProject = when (decision) {
                "save" -> projectSession.commit()
                "copy" -> projectSession.commitCopy(draftName)
                "discard" -> null
                else -> return false
            }
            if (savedProject != null && backupStore.preferences.enabled)
                importScope.launch(Dispatchers.IO) {
                    runCatching { backupStore.snapshot(savedProject.id) }
                        .onFailure { DiagnosticRecorder.exception("backup_snapshot", it) }
                }
            draftRecoveryStore.clear()
            projectSession.finishWithoutSaving()
            workspace.reconcile(null)
            pendingExitEditor = false
            screen = "home"
            DiagnosticRecorder.action("editor", "project_${decision}")
        }
        completed.onFailure { failure ->
            DiagnosticRecorder.exception("project_commit_failure", failure)
            android.widget.Toast.makeText(context,
                "Não foi possível concluir. A edição permanece aberta; tente novamente.",
                android.widget.Toast.LENGTH_LONG).show()
        }
        return completed.isSuccess
    }
    fun openProject(id: String, mode: Boolean = false) {
        val opened = projectSession.open(id)
        if (opened != null) {
            selectedClip = TrimTimelineEdit.resumeClipId(opened); workspace.narrationMode = mode
            screen = if (mode) "narration_mode" else "editor"
        } else {
            workspace.reconcile(null)
            screen = "home"
        }
    }
    fun navTo(s: String) {
        if (s == "pip" && project != null && project!!.overlays.none { it.id == selectedOverlayId })
            selectedOverlayId = project!!.overlays.firstOrNull()?.id.orEmpty()
        DiagnosticRecorder.action(screen, "open_${DiagnosticPrivacy.safeIdentifier(s)}")
        previous = screen; screen = s
    }
    ProjectMediaAlert(if (screen == "editor" || screen == "narration_mode") project else null,
        onRepair = { navTo("media_repair") })
    fun saveOverlays(current: VideoProject, requested: List<Overlay>, preferredId: String?,
                     decision: String = "ask"): Boolean {
        val canvasAspect = current.outputDestination.aspectRatio ?: current.clips.firstOrNull()?.let { mediaAspect(context, it.uri, it.isImage) } ?: 16f / 9f
        return when (val result = OverlayOperations.apply(current, requested, preferredId,
                canvasAspect, { mediaAspect(context, it.uri, it.isImage) }, decision)) {
            is OverlayUpdate.Confirm -> {
                pendingOverlap = OverlapConfirmation(current, requested, preferredId.orEmpty(), result.conflicts)
                false
            }
            is OverlayUpdate.Rejected -> {
                DiagnosticRecorder.editorMedia(Target.PIP_MEDIA, MediaStage.IMPORT_COMMIT, MediaResult.REJECTED)
                android.widget.Toast.makeText(context, result.reason, android.widget.Toast.LENGTH_LONG).show()
                false
            }
            is OverlayUpdate.Applied -> {
                write(result.project)
                true
            }
        }
    }
    fun insertOverlay(uri: Uri, isImage: Boolean, mediaMs: Long, allowTimeOverlap: Boolean = false) {
        val current = project ?: return
        val canvasAspect = current.outputDestination.aspectRatio ?: current.clips.firstOrNull()
            ?.let { mediaAspect(context, it.uri, it.isImage) } ?: 16f / 9f
        when (val insertion = OverlayOperations.insert(current, uri.toString(), isImage,
                mediaMs, selectedOverlayId, mediaAction == "replace", positionMs, allowTimeOverlap,
                canvasAspect, mediaAspect(context, uri.toString(), isImage),
                defaults = PipDefaultsStore(context).load())) {
            OverlayInsertion.LimitReached -> {
                DiagnosticRecorder.editorMedia(Target.pip(isImage), MediaStage.IMPORT_BLOCKED, MediaResult.LIMIT)
                android.widget.Toast.makeText(context, "Limite de quatro PiPs atingido",
                    android.widget.Toast.LENGTH_SHORT).show()
            }
            OverlayInsertion.ConfirmSequential -> {
                pendingSequential = SequentialConfirmation(uri, isImage, mediaMs)
            }
            is OverlayInsertion.Proposed -> {
                if (saveOverlays(current, insertion.requested, insertion.selectedId)) {
                    selectedOverlayId = insertion.selectedId
                    DiagnosticRecorder.editorMedia(Target.pip(isImage), MediaStage.IMPORT_COMMIT, MediaResult.READY)
                }
            }
        }
        screen = "pip"
    }
    var selectedBoundary by workspace::selectedBoundary
    var transitionPanelOpen by remember(project?.id) { mutableStateOf(false) }
    fun startMediaTask(kind: MediaTaskKind, origin: MediaTaskOrigin, operation: suspend () -> Unit) {
        if (!mediaTaskCoordinator.start(kind, origin, operation)) {
            if (kind == MediaTaskKind.OVERLAY)
                DiagnosticRecorder.editorMedia(Target.PIP_MEDIA, MediaStage.IMPORT_BLOCKED, MediaResult.BUSY)
            android.widget.Toast.makeText(context, "Aguarde a importação atual terminar",
                android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(activeProjectId, screen, mediaAction, mediaTaskCoordinator) {
        mediaTaskCoordinator.cancelIfDestinationChanged(activeProjectId, screen, mediaAction)
    }
    fun importVideoClips(uris: List<Uri>, persistDocumentAccess: Boolean) {
        if (uris.isEmpty()) return
        val request = VideoImportRequest(project?.id.orEmpty(), pendingPicker == "new")
        val importTarget = if (request.createNew) VideoProject(compilation = newCompilation) else project ?: VideoProject()
        val selectedBeforePicker = selectedClip
        val intro = introUri.takeIf { request.createNew && importTarget.compilation && includeIntro && it.isNotBlank() }
        val ending = if (request.createNew && (useEndingVideo || useEndingLaugh))
            EndingDefaultsStore(context).load() else EndingDefaults()
        val selectedLaugh = request.createNew && useEndingLaugh
        val outro = ending.video.takeIf { request.createNew && useEndingVideo && it.isNotBlank() }
            ?: outroUri.takeIf { request.createNew && importTarget.compilation && includeOutro && it.isNotBlank() }
        val origin = MediaTaskOrigin(project?.id.orEmpty(), screen, mediaAction)
        startMediaTask(MediaTaskKind.VIDEO, origin) {
            val imported = mediaTasks.videos(uris, persistDocumentAccess, importTarget.id)
            if (!request.stillTargets(project?.id.orEmpty()) ||
                !origin.matches(project?.id.orEmpty(), screen, mediaAction)) {
                android.widget.Toast.makeText(context, "O destino mudou durante a importação. Selecione novamente.",
                    android.widget.Toast.LENGTH_LONG).show()
                return@startMediaTask
            }
            if (imported.clips.isEmpty()) {
                android.widget.Toast.makeText(context, "Não foi possível abrir os vídeos selecionados",
                    android.widget.Toast.LENGTH_LONG).show()
                return@startMediaTask
            }
            if (!request.createNew && mediaAction == "append" && project != null) {
                pendingVideoInsertion = PendingVideoInsertion(project!!.id, selectedBeforePicker,
                    imported.clips, imported.rejected)
                screen = "editor"
                return@startMediaTask
            }
            suspend fun loadBookend(value: String?): ClipImportBatch? {
                if (value == null) return null
                return try {
                    mediaTasks.videos(listOf(Uri.parse(value)), true, importTarget.id)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    DiagnosticRecorder.exception("compilation_bookend_import", failure)
                    ClipImportBatch(emptyList(), 1)
                }
            }
            val head = loadBookend(intro)
            val tail = loadBookend(outro)
            if (head?.rejected == 1 || tail?.rejected == 1) android.widget.Toast.makeText(context,
                "Abertura ou encerramento indisponível; revise os clipes.", android.widget.Toast.LENGTH_LONG).show()
            val ordered = head?.clips.orEmpty() + imported.clips + tail?.clips.orEmpty()
            val assembled = projectSession.append(importTarget, ordered, createNew = false)
            val base = if (selectedLaugh) {
                val available = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    ending.laugh?.let { ProjectMediaAvailability.canOpen(context, it.uri) } == true
                }
                val mixed = if (available) ending.applyLaugh(assembled, tail?.clips?.size ?: 0, selectedLaugh) else null
                if (mixed == null) android.widget.Toast.makeText(context,
                    "Risada indisponível ou vídeo curto demais. Confira o áudio no editor.", android.widget.Toast.LENGTH_LONG).show()
                mixed ?: assembled
            } else assembled
            val updated = if (request.createNew) AutomaticPipMedia.forNewProject(context, base.copy(title = ProjectNaming.title(newProjectName))) else base
            if (!origin.matches(project?.id.orEmpty(), screen, mediaAction)) return@startMediaTask
            val initialCapture = if (request.createNew) AutoLastFrame.captureBeforeEditor(context, updated, imported.clips) { capturingInitialFrame = it } else null
            if (!origin.matches(project?.id.orEmpty(), screen, mediaAction)) return@startMediaTask
            if (request.createNew) projectSession.beginNew(ClipAudioBindings.pruneDeleted(updated))
            else if (!write(updated)) return@startMediaTask
            if (request.createNew) initialCapture?.let { AutoLastFrame.notifyResult(context, it) }
            else AutoLastFrame.enqueue(context, updated, imported.clips)
            if (request.createNew) workspace.narrationMode = mediaOrigin == "narration_projects"; if (selectedClip.isBlank()) selectedClip = ordered.first().id
            screen = if (request.createNew && workspace.narrationMode) "narration_mode" else "editor"
            if (imported.rejected > 0) android.widget.Toast.makeText(context,
                "Alguns vídeos não puderam ser importados", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    fun openGallery(origin: String, action: String) {
        mediaOrigin = origin
        mediaAction = action
        screen = "media"
    }
    SharedVideoEditorFlow(project, projects, screen, mediaAction, activeMediaTask != null || protectingMedia || pendingVideoInsertion != null,
        projectSession.hasPendingChanges, interruptedDraft != null || invalidRecovery,
        onResolveDraft = { pendingExitEditor = true },
        onNew = { title -> screen = "home"; newCompilation = false; newProjectName = title; useEndingVideo = false; useEndingLaugh = false; pendingNewProjectName = true },
        onExisting = { id -> if (project?.id != id || !projectSession.isEditingDraft) openProject(id); workspace.narrationMode = false; pendingPicker = "append"; openGallery("editor", "append") },
        onMissing = { android.widget.Toast.makeText(context, "Projeto não encontrado. Compartilhe novamente.", android.widget.Toast.LENGTH_LONG).show() },
        onImport = { importVideoClips(it, persistDocumentAccess = false) })
    val mainImageDocumentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && mediaAction == "image_insert") {
            mediaController.persistReadAccess(uri)
            incomingMainImage = uri
            screen = "editor"
        }
    }
    val bookendPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            mediaController.persistReadAccess(uri)
            val persisted = context.contentResolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
            if (persisted) {
                val key = if (pickingIntro) "intro" else "outro"
                compilationPrefs.edit().putString(key, uri.toString())
                    .putBoolean(if (pickingIntro) "include_intro" else "include_outro", true).apply()
                if (pickingIntro) { introUri = uri.toString(); includeIntro = true }
                else { outroUri = uri.toString(); includeOutro = true }
            } else android.widget.Toast.makeText(context, "O arquivo não permite acesso permanente. Escolha outro.", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        importVideoClips(uris, persistDocumentAccess = true)
    }
    val externalVideoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            mediaController.persistReadAccess(uri)
            importedAudioSourceVideo = uri
            screen = "audio"
        }
    }
    var overlayLibraryOpen by rememberSaveable { mutableStateOf(false) }
    fun loadOverlay(uri: Uri?) {
        if (uri != null) {
            val origin = MediaTaskOrigin(project?.id.orEmpty(), screen, mediaAction)
            val initialProject = project
            val insertionCursor = positionMs
            val selectedId = selectedOverlayId
            startMediaTask(MediaTaskKind.OVERLAY, origin) {
                val remaining = ((initialProject?.durationMs ?: 0L) - insertionCursor).coerceAtLeast(0L)
                val targetId = initialProject?.id ?: return@startMediaTask
                val loaded = mediaTasks.overlay(uri, remaining, targetId)
                if (!origin.matches(project?.id.orEmpty(), screen, mediaAction) ||
                    project !== initialProject || selectedOverlayId != selectedId || positionMs != insertionCursor) {
                    android.widget.Toast.makeText(context, "O editor mudou. Selecione o PiP novamente.",
                        android.widget.Toast.LENGTH_LONG).show()
                    return@startMediaTask
                }
                if (loaded == null) {
                    android.widget.Toast.makeText(context, "Não foi possível obter a duração desta mídia",
                        android.widget.Toast.LENGTH_LONG).show()
                    return@startMediaTask
                }
                insertOverlay(loaded.uri, loaded.isImage, loaded.durationMs)
            }
        }
    }
    val overlayPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> loadOverlay(uri) }
    val overlayReferences = remember(context, store, draftRecoveryStore, backupStore) {
        OverlayLibraryReferences(context.applicationContext, store, draftRecoveryStore, backupStore)
    }
    if (overlayLibraryOpen) PrivateOverlayLibraryDialog(
        references = overlayReferences,
        activeProjects = listOfNotNull(project, projectSession.draftBaseline, interruptedDraft?.project,
            pendingOverlap?.let { it.project.copy(overlays = it.requested) }),
        mutationsAllowed = activeMediaTask == null && !protectingMedia && pendingSequential == null && pendingOverlap == null,
        onDismiss = { overlayLibraryOpen = false }, onUse = { uri ->
            overlayLibraryOpen = false; loadOverlay(uri)
        })
    fun back() {
        if (screen == "media" && SharedVideoEditorTransfer.prepared) SharedVideoEditorTransfer.cancel()
        if (screen == "ending_defaults") endingSetupOrigin?.let { origin ->
            val ending = EndingDefaultsStore(context).load()
            useEndingVideo = useEndingVideo && ending.video.isNotBlank(); useEndingLaugh = useEndingLaugh && ending.laugh != null
            screen = origin; endingSetupOrigin = null; return
        }
        if (screen == "whats_new" && !whatsNewSeen.markViewed()) {
            android.widget.Toast.makeText(context, "Não foi possível registrar a leitura das novidades",
                android.widget.Toast.LENGTH_SHORT).show()
        }
        DiagnosticRecorder.action(screen, "back")
        val destination = EditorNavigation.back(screen, previous, mediaOrigin, workspace.narrationMode)
        if ((screen == "editor" || screen == "narration_mode") && destination == "home") {
            if (projectSession.hasPendingChanges) {
                pendingExitEditor = true
                return
            }
            projectSession.finishWithoutSaving()
            draftRecoveryStore.clear()
            workspace.reconcile(null)
        }
        screen = destination
    }
    BackHandler(screen != "home") { back() }
    LaunchedEffect(screen, diagnosticsEnabled) { DiagnosticRecorder.screen(screen) }
    MaterialTheme(colorScheme = palette, shapes = ALStudioShapes.theme) {
    val audioPicker = rememberDeviceAudioPicker(includeMusicLibrary = true) { uri ->
        if (uri != null) {
            val initialProject = project
            val origin = MediaTaskOrigin(project?.id.orEmpty(), screen, mediaAction)
            val insertionCursor = positionMs
            startMediaTask(MediaTaskKind.AUDIO, origin) {
                val track = initialProject?.let {
                    mediaTasks.audio(uri, it.durationMs, insertionCursor, it.id)
                }
                if (!origin.matches(project?.id.orEmpty(), screen, mediaAction) || project !== initialProject) {
                    android.widget.Toast.makeText(context, "O projeto mudou. Selecione o áudio novamente.",
                        android.widget.Toast.LENGTH_LONG).show()
                    return@startMediaTask
                }
                if (track != null && initialProject != null) {
                    write(initialProject.copy(audioTracks = initialProject.audioTracks + track))
                } else {
                    android.widget.Toast.makeText(context, "Não foi possível inserir o áudio neste projeto",
                        android.widget.Toast.LENGTH_LONG).show()
                }
                screen = "audio"
            }
        }
    }
    val mainImagePick = MainImageInsertionUi(project, screen, mediaAction, selectedClip,
        mediaTaskCoordinator, incomingMainImage, { incomingMainImage = null },
        { openGallery("editor", "image_insert") }) { changed, clip, index ->
        write(changed).also { saved -> if (saved) { positionMs = changed.clips.take(index).sumOf { it.durationMs }; selectedClip = clip.id } } }
    MainVideoInsertionUi(project, screen, pendingVideoInsertion,
        onInserted = { changed, first, index ->
            write(changed).also { saved ->
                if (saved) {
                    pendingVideoInsertion?.let { AutoLastFrame.enqueue(context, changed, it.clips) }
                    selectedClip = first.id
                    positionMs = changed.clips.take(index).sumOf { it.durationMs }
                    pendingVideoInsertion = null
                }
            }
        },
        onCancel = { pendingVideoInsertion = null })
        val tapMonitor = editorTapMonitor(screen, diagnosticsEnabled)
        Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding().then(tapMonitor), color = MaterialTheme.colorScheme.background) {
            when (screen) {
                "home" -> homeState.SaveableStateProvider("home") { MainHome(projects, onCreate = { newCompilation = false; newProjectName = "Meu vídeo"; useEndingVideo = false; useEndingLaugh = false; pendingNewProjectName = true },
                    onNarrationMode = { navTo("narration_projects") }, onCompilation = { newCompilation = true; newProjectName = "Minha compilação"; useEndingVideo = false; useEndingLaugh = false; pendingNewProjectName = true },
                    onOpen = { openProject(it.id) },
                    onRename = { pendingProjectRename = it; projectRenameInput = it.title },
                    onDelete = { pendingProjectDelete = it },
                    onDeleteAll = { pendingDeleteAll = true }, onDuplicate = { duplicateSavedProject(context, projectSession, it) },
                    onSettings = { previous = "home"; screen = "settings" },
                    onTab = { if (it == "settings") previous = "home"; screen = it },
                    onVoiceHub = { navTo("voice_hub") },
                    onQuickSplit = { navTo("quick_split") },
                    onQuickAudio = { navTo("quick_audio") },
                    onEditAudio = { navTo("edit_audio") },
                    onMusicLibrary = { context.startActivity(android.content.Intent(context, alsistemas.alstudio.music.MusicActivity::class.java)) }) }
                "narration_projects" -> NarrationProjectPicker(projects, ::back, { newCompilation = false; newProjectName = "Meu vídeo narrado"; useEndingVideo = false; useEndingLaugh = false; pendingNewProjectName = true }, { openProject(it.id, true) })
                "quick_split" -> QuickVideoToolsScreen(QuickToolMode.SPLIT_VIDEO, ::back)
                "quick_audio" -> QuickVideoToolsScreen(QuickToolMode.EXTRACT_AUDIO, ::back)
                "edit_audio" -> AudioClipEditorScreen(::back)
                "projects" -> ProjectsScreen(projects, { back() }, { openProject(it.id) },
                    { pendingProjectRename = it; projectRenameInput = it.title },
                    { pendingProjectDelete = it }, onTab = { screen = it }, onDuplicate = { duplicateSavedProject(context, projectSession, it) })
                "statistics" -> StatisticsScreen(onTab = { if (it == "settings") previous = "home"; screen = it }, openGemini = { previous = "statistics"; screen = "gemini_settings" })
                "settings" -> SettingsScreen(::back, { previous = "settings"; screen = it }, { screen = it })
                "api_center" -> VoiceServicesScreen(::back,
                    { previous = "api_center"; screen = "gemini_settings" },
                    { previous = "api_center"; screen = "polly_settings" }, { previous = "api_center"; screen = "elevenlabs_settings" })
                "updates" -> GitHubUpdatesScreen(githubUpdates, ::back)
                "whats_new" -> WhatsNewScreen(::back)
                "diagnostics" -> DiagnosticScreen(::back, onEnabledChanged = { diagnosticsEnabled = it })
                "general" -> GeneralScreen(store, ::back)
                "pip_defaults" -> PipDefaultsScreen(::back)
                "ending_defaults" -> EndingDefaultsScreen(::back)
                "backup_settings" -> ProjectBackupSettingsScreen(backupStore, projects,
                    onRestore = { restored -> runCatching { projectSession.persistRestored(restored); true }
                        .getOrElse { DiagnosticRecorder.exception("project_restore_failure", it); false } }, back = ::back)
                "speech_model" -> SpeechModelSettingsScreen(::back)
                "gemini_settings" -> GeminiSettingsScreen(::back)
                "polly_settings" -> PollySettingsScreen(::back)
                "elevenlabs_settings" -> ElevenLabsSettingsScreen(::back)
                "voice_hub" -> UnifiedVoiceCenterScreen(tab = voiceHubTab, onTab = { voiceHubTab = it },
                    onBack = ::back, onGenerate = { navTo("text_to_voice") },
                    onCatalog = { navTo("voice_center") },
                    onOffline = { entry -> offlineVoiceEntry = entry; navTo("voice_studio") },
                    onGeminiSettings = { navTo("gemini_settings") })
                "voice_center" -> GeminiVoiceCenterScreen(onBack = ::back)
                "voice_studio" -> OfflineVoiceStudioScreen(onBack = ::back,
                    initialPage = if (previous == "voice_hub") offlineVoiceEntry else "menu")
                "text_to_voice" -> StandaloneTextToVoiceScreen(onBack = ::back,
                    onOpenGeminiSettings = { previous = "text_to_voice"; screen = "gemini_settings" },
                    draft = standaloneVoiceDraft, projectClipWindows = project?.clips?.map { it.durationMs }.orEmpty(),
                    onAddToEditor = StandaloneVoiceTimelineImport.callback(context, project,
                        positionMs, { project }, ::write) { screen = "audio" })
                "appearance" -> AppearanceScreen(theme, { theme = it; store.setTheme(it) }, ::back)
                "app_identity" -> AppIdentityScreen(::back)
                "about" -> AboutScreen(::back,
                    onUpdates = { previous = "about"; screen = "updates" })
                "media_repair" -> project?.let { p -> ProjectMediaRepairScreen(p, ::back) { changed ->
                    if (projectSession.project != p) false else write(changed)
                } }
                "editor" -> project?.let { p -> Column {
                    if (protectingMedia) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("Criando cópias de segurança das mídias…",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp))
                    }
                    Box(Modifier.weight(1f)) { EditorScreen(p, selectedClip, positionMs,
                    onSelected = { selectedClip = it }, onPosition = { positionMs = it }, onBack = ::back,
                    onEdit = {
                        if (it == "transition") transitionPanelOpen = true
                        else {
                            if (it == "voices") selectedVoiceCueId = null
                            navTo(it)
                        }
                    }, onUpdate = ::write,
                    onAddVideo = { pendingPicker = "append"; openGallery("editor", "append") }, onAddImage = mainImagePick,
                    onPiP = {
                        selectedOverlayId = project?.overlays?.firstOrNull()?.id.orEmpty()
                        screen = "pip"
                    },
                    onSelectAudio = { id ->
                        val bound = project?.audioTracks?.firstOrNull { it.id == id }?.clipId
                        val track = project?.audioTracks?.firstOrNull { it.id == id }
                        if (track?.kind == VoiceIaPolicy.KIND) {
                            selectedVoiceCueId = track.subtitleId
                            navTo("voices")
                        } else if (bound != null) { selectedClip = bound; navTo("clip_audio") }
                    },
                    onSelectSubtitle = { id -> selectedSubtitleId = id; navTo("subtitles") },
                    onSelectOverlay = { selectedOverlayId = it },
                    onTransition = { index -> selectedBoundary = index; transitionPanelOpen = true },
                    onSaveHome = { if (write(p)) leaveEditor("save") },
                    onClipAudio = { id -> selectedClip=id; navTo("clip_audio") },
                    onRepairMedia = { navTo("media_repair") },
                    autoPlayOnReturn = resumeVideoPreview,
                    onReturnPlaybackConsumed = { resumeVideoPreview = false },
                    suspendPreviewForPanel = transitionPanelOpen)
                        if (transitionPanelOpen) TransitionScreen(p, { transitionPanelOpen = false },
                            ::write, selectedBoundary)
                    }
                } }
                "watermark" -> project?.let { current -> TextWatermarkScreen(current, ::back, positionMs, { LayersTabs("watermark") { screen = "pip" } }) { changed ->
                    if (write(changed)) screen = "editor"
                } }
                "trim" -> project?.let { TrimScreen(it, selectedClip, positionMs, ::back, { write(it) },
                    { selectedClip = it }, onDone = { saved -> if (write(saved)) screen = "editor" }) }
                "clip_audio" -> project?.let { current ->
                    ClipAudioScreen(current, selectedClip, ::back,
                        onApply = { track ->
                            val changed = ClipAudioBindings.attach(current, selectedClip, track)
                            if (changed != null && write(changed)) { screen="editor"; true } else false
                        },
                        onRemove = {
                            if (write(current.copy(audioTracks=current.audioTracks.filterNot {
                                it.clipId == selectedClip }))) { screen="editor"; true } else false
                        })
                }
                "audio" -> project?.let { AudioScreen(it, ::back, { write(it) },
                    { audioPicker() }, selectedAudioTrackId,
                    onSelectionConsumed = { selectedAudioTrackId = null },
                    onChooseExternalVideo = { openGallery("audio", "audio_extract") },
                    externalVideoUri = importedAudioSourceVideo,
                    onExternalVideoConsumed = { importedAudioSourceVideo = null },
                    timelinePositionMs = positionMs,
                    onOpenGeminiSettings = { previous = "audio"; screen = "gemini_settings" },
                    narrationDraft = narrationDraft,
                    onSaveGeminiToAudio = { changed ->
                        write(changed) },
                    onSaveAndReturn = { changed ->
                        if (write(changed)) { screen = if (workspace.narrationMode) "narration_mode" else "editor"; true } else false
                    }) }
                "voices" -> project?.let { current ->
                    if(VoiceIaSubtitleGate.hasCues(current)) VoiceIaScreen(current,
                        back=::back,onSave={write(it)},openGeminiSettings={previous="voices";screen="gemini_settings"},initialCueId=selectedVoiceCueId)
                    else VoiceIaFreeEntry(current,positionMs,::back,{selectedSubtitleId=null;navTo("subtitles")},{write(it)},{previous="voices";screen="gemini_settings"})
                }
                "pip" -> project?.let { current -> PipScreen(current, selectedOverlayId,
                    onSelect = { selectedOverlayId = it }, back = ::back, tabs = { LayersTabs("pip") { screen = "watermark" } },
                    onChange = { changed ->
                        saveOverlays(current, current.overlays.map {
                            if (it.id == changed.id) changed else it
                        }, changed.id)
                    },
                    onRemove = { id ->
                        val (updated, nextSelected) = OverlayOperations.remove(current, id)
                        write(updated)
                        selectedOverlayId = nextSelected
                    },
                    chooseLibrary = { replace ->
                        mediaAction = if (replace) "replace" else "add"
                        overlayLibraryOpen = true
                    },
                    choose = { replace ->
                        if (!replace && current.overlays.size >= OverlayPlacement.MAX_PIPS) {
                            android.widget.Toast.makeText(context, "Limite de quatro PiPs atingido",
                                android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            openGallery("pip", if (replace) "replace" else "add")
                        }
                    }) }
                "media" -> if (SharedVideoEditorTransfer.prepared || activeMediaTask == MediaTaskKind.VIDEO) Box(Modifier.fillMaxSize()) else DeviceMediaBrowser(::back, onSelect = { chosen ->
                    when (mediaAction) {
                        "new", "append" -> importVideoClips(chosen.map { it.uri }, persistDocumentAccess = false)
                        "image_insert" -> {
                            chosen.firstOrNull()?.let { incomingMainImage = it.uri }
                            screen = "editor"
                        }
                        "audio_extract" -> {
                            chosen.firstOrNull()?.let { importedAudioSourceVideo = it.uri }
                            screen = "audio"
                        }
                        else -> chosen.firstOrNull()?.let { item ->
                            val videoMs = if (item.isImage) 5000L else
                                item.durationMs.takeIf { it > 0 } ?: mediaDuration(context, item.uri)
                            if (videoMs <= 0L)
                                DiagnosticRecorder.editorMedia(Target.PIP_VIDEO, MediaStage.IMPORT_READ, MediaResult.NO_DURATION)
                            else DiagnosticRecorder.editorMedia(Target.pip(item.isImage),
                                MediaStage.IMPORT_READY, MediaResult.READY)
                            insertOverlay(item.uri, item.isImage, videoMs)
                        }
                    }
                }, openDocuments = {
                    when (mediaAction) {
                        "image_insert" -> mainImageDocumentPicker.launch(arrayOf("image/*"))
                        "new", "append" -> videoPicker.launch(arrayOf("video/*"))
                        "audio_extract" -> externalVideoPicker.launch(arrayOf("video/*"))
                        else -> overlayPicker.launch(arrayOf("image/*", "video/*"))
                    }
                }, scope = when (mediaAction) {
                    "image_insert" -> GalleryScope.IMAGES_ONLY
                    "new", "append", "audio_extract" -> GalleryScope.VIDEOS
                    else -> GalleryScope.IMAGES_AND_VIDEOS
                }, allowMultiple = mediaAction == "new" || mediaAction == "append",
                    compilation = mediaAction == "new" && newCompilation)
                "transition" -> project?.let { TransitionScreen(it, ::back, { write(it) }, selectedBoundary) }
                "autosubtitle" -> project?.let { current -> AutoSubtitleScreen(current, ::back,
                    onManageModel = { previous = "autosubtitle"; screen = "speech_model" },
                    onManageGemini = { previous = "autosubtitle"; screen = "gemini_settings" },
                    onApply = { reviewed ->
                    if (reviewed.id == current.id && write(reviewed)) {
                        selectedSubtitleId = reviewed.subtitles.firstOrNull()?.id
                        screen = "subtitles"
                    }
                }) }
                "subtitles" -> project?.let { SubtitleScreen(it, ::back, { write(it) }, selectedSubtitleId, initialPositionMs = positionMs,
                    onSaveEditor = { if (write(it)) screen = if (workspace.narrationMode) "narration_mode" else "editor" },
                    onAutoSubtitles = { screen = "autosubtitle" },
                    onOpenNarration = { id, cursor ->
                        selectedSubtitleId = id; positionMs = cursor; navTo("narration") }) }
                "narration_mode", "narration", "narration_voices", "narration_script", "narration_preview" -> project?.let { current ->
                    NarrationRoute(screen, current, workspace, narrationDraft, projectNarrationScript,
                        ::back, ::navTo, ::write, { project }, protectingMedia) }
                "publication" -> project?.let { current -> ProjectPublicationScreen(current,
                    onSave = { draft -> projectSession.project?.takeIf { it.id == current.id }
                        ?.let { write(it.copy(publicationDraft = draft)) } ?: false }, back = ::back) }
                "export" -> project?.let { current -> ExportScreen(current, store.quality(), ::back,
                    onPublicationDraftSave = { draft -> projectSession.project?.takeIf { it.id == current.id }
                        ?.let { write(it.copy(publicationDraft = draft)) } ?: false },
                    onComplete = { leaveEditor("save") }, initialPositionMs = positionMs,
                    onOutputChange = { destination, frameMode ->
                        projectSession.project?.takeIf { it.id == current.id }?.let {
                            write(it.copy(outputDestinationId = destination, outputFrameModeId = frameMode))
                        } ?: false
                    }) }
            }
        }
        if (pendingExitEditor) ConfirmEditorExit(projectSession.hasSavedOriginal,
            projectTitle = project?.title ?: "Meu vídeo", onDecision = { leaveEditor(it) },
            onNamedDraft = { leaveEditor("copy", it) }) {
            pendingExitEditor = false; SharedVideoEditorTransfer.cancel()
        }
        if (screen == "home" && interruptedDraft != null) {
            val recovery = interruptedDraft!!
            ConfirmRecoverDraft(onRecover = {
                if (projectSession.restoreDraft(recovery)) {
                    selectedClip = TrimTimelineEdit.resumeClipId(recovery.project)
                    screen = "editor"
                } else android.widget.Toast.makeText(context,
                    "Projeto salvo mudou; rascunho não foi aplicado.", android.widget.Toast.LENGTH_LONG).show()
                interruptedDraft = null
            }, onDiscard = {
                draftRecoveryStore.clear()
                interruptedDraft = null
            })
        }
        if (screen == "home" && invalidRecovery) InvalidEditorDraft {
            draftRecoveryStore.clear()
            invalidRecovery = false
        }
        if (projectSession.storageWarning != null && !catalogAlertDismissed)
            CatalogStorageWarning(projectSession.storageWarning.orEmpty()) { catalogAlertDismissed = true }
        if (activeMediaTask != null) ActiveMediaImportDialog(capturingFrame = capturingInitialFrame) { mediaTaskCoordinator.cancel() }
        GitHubUpdatePrompt(githubUpdates) {
            previous = screen
            screen = "updates"
        }
        if (pendingNewProjectName && endingSetupOrigin == null) CreateProjectNameDialog(newProjectName,
            onNameChange = { newProjectName = it },
            endingVideo = useEndingVideo, endingLaugh = useEndingLaugh,
            onVideo = { useEndingVideo = it }, onLaugh = { useEndingLaugh = it },
            onConfigureEnding = { endingSetupOrigin = screen; screen = "ending_defaults" },
            onConfirm = {
                newProjectName = ProjectNaming.title(newProjectName)
                pendingNewProjectName = false
                if (newCompilation) { showBookends = true }
                else { pendingPicker = "new"; selectedClip = ""; openGallery(if (screen == "narration_projects") "narration_projects" else "home", "new") }
            }, onCancel = { pendingNewProjectName = false; SharedVideoEditorTransfer.cancel() },
            confirmLabel = if (SharedVideoEditorTransfer.prepared && SharedVideoEditorTransfer.pending?.projectId == null) "Criar projeto" else "Escolher vídeos")
        if (showBookends) CompilationBookendsDialog(
            introUri, outroUri, includeIntro, includeOutro, standardEnding = useEndingVideo,
            onIntro = { includeIntro = it; compilationPrefs.edit().putBoolean("include_intro", it).apply() },
            onOutro = { includeOutro = it; compilationPrefs.edit().putBoolean("include_outro", it).apply() },
            choose = { isIntro -> pickingIntro = isIntro; bookendPicker.launch(arrayOf("video/*")) },
            clear = { isIntro ->
                if (isIntro) introUri = "" else outroUri = ""
                compilationPrefs.edit().remove(if (isIntro) "intro" else "outro").apply()
            }, onContinue = {
                showBookends = false; pendingPicker = "new"; selectedClip = ""; openGallery("home", "new")
            }, onCancel = { showBookends = false })
        pendingProjectRename?.let { target ->
            RenameProjectDialog(target.title, projectRenameInput,
                onNameChange = { projectRenameInput = it },
                onConfirm = {
                    try {
                        projectSession.rename(target.id, projectRenameInput)
                        pendingProjectRename = null
                    } catch (failure: Exception) {
                        DiagnosticRecorder.exception("project_rename_failure", failure)
                        android.widget.Toast.makeText(context,
                            "Não foi possível renomear o projeto. Os dados foram preservados.",
                            android.widget.Toast.LENGTH_LONG).show()
                    }
                }, onCancel = { pendingProjectRename = null })
        }
        if (pendingDeleteAll) DeleteAllProjectsDialog(projects.size, onConfirm = {
            try {
                projectSession.deleteAll()
                workspace.reconcile(null)
                screen = "home"
            } catch (failure: Exception) {
                DiagnosticRecorder.exception("project_delete_all_failure", failure)
                android.widget.Toast.makeText(context,
                    "Não foi possível excluir os projetos; os dados foram preservados.",
                    android.widget.Toast.LENGTH_LONG).show()
            }
            pendingDeleteAll = false
        }, onCancel = { pendingDeleteAll = false })
        pendingProjectDelete?.let { target ->
            ConfirmDeleteProjectDialog(target.title, onDelete = {
                val wasActive = project?.id == target.id
                try {
                    projectSession.delete(target.id)
                    if (wasActive) workspace.reconcile(null)
                } catch (failure: Exception) {
                    DiagnosticRecorder.exception("project_delete_failure", failure)
                    android.widget.Toast.makeText(context, "Não foi possível excluir o projeto.",
                        android.widget.Toast.LENGTH_LONG).show()
                }
                pendingProjectDelete = null
            }, onCancel = { pendingProjectDelete = null })
        }
        pendingSequential?.let { pending ->
            ConfirmSequentialOverlay(onConfirm = {
                pendingSequential = null
                insertOverlay(pending.uri, pending.isImage, pending.mediaMs, allowTimeOverlap = true)
            }, onCancel = { pendingSequential = null })
        }
        pendingOverlap?.let { pending ->
            ConfirmOverlayConflict(onKeep = {
                pendingOverlap = null
                if (saveOverlays(pending.project, pending.requested, pending.preferredId, "keep"))
                    selectedOverlayId = pending.preferredId
            }, onRearrange = {
                pendingOverlap = null
                if (saveOverlays(pending.project, pending.requested, pending.preferredId, "rearrange"))
                    selectedOverlayId = pending.preferredId
            }, onCancel = { pendingOverlap = null })
        }
    }
}
