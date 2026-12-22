package alsistemas.alstudio

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

/** Only the validated sharing activity can create an editor handoff. No exported intent extras
 * can instruct MainActivity to modify a project. URI grants are forwarded using ClipData. */
internal object SharedVideoEditorTransfer {
    data class Request(val uris: List<Uri>, val projectId: String?, val title: String)
    var pending by mutableStateOf<Request?>(null)
        private set
    var prepared by mutableStateOf(false)
        private set

    fun launch(activity: Activity, uris: List<Uri>, projectId: String?, title: String): Boolean {
        if (pending != null || uris.isEmpty() || uris.size > 32 ||
            uris.any { it.scheme != "content" || it.authority.isNullOrBlank() }) return false
        val request = Request(uris.distinct(), projectId, title)
        val grant = ClipData.newRawUri("ALStudio", request.uris.first())
        request.uris.drop(1).forEach { grant.addItem(ClipData.Item(it)) }
        pending = request
        prepared = false
        return try {
            activity.startActivity(Intent(activity, MainActivity::class.java).apply {
                clipData = grant
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            true
        } catch (_: Exception) {
            cancel()
            false
        }
    }

    fun markPrepared() { prepared = true }
    fun cancel() { pending = null; prepared = false }
}

/** Reuses the normal import coordinator after the destination has been reconciled by Compose.
 * The current draft remains intact until the editor's existing exit decision is completed. */
@Composable
internal fun SharedVideoEditorFlow(project: VideoProject?, projects: List<VideoProject>, screen: String,
    action: String, busy: Boolean, draftDirty: Boolean, recoveryPending: Boolean,
    onResolveDraft: () -> Unit, onNew: (String) -> Unit, onExisting: (String) -> Unit,
    onMissing: () -> Unit, onImport: (List<Uri>) -> Unit) {
    val request = SharedVideoEditorTransfer.pending
    val prepared = SharedVideoEditorTransfer.prepared
    LaunchedEffect(request, prepared, project?.id, screen, action, busy, draftDirty, recoveryPending) {
        if (request == null) return@LaunchedEffect
        val target = request.projectId
        val decision = SharedVideoEditorPolicy.decide(prepared, target, project?.id,
            target != null && projects.any { it.id == target }, screen, action, busy,
            draftDirty, recoveryPending)
        when (decision) {
            SharedVideoEditorPolicy.Decision.WAIT -> Unit
            SharedVideoEditorPolicy.Decision.RESOLVE_DRAFT -> onResolveDraft()
            SharedVideoEditorPolicy.Decision.MISSING -> {
                SharedVideoEditorTransfer.cancel()
                onMissing()
            }
            SharedVideoEditorPolicy.Decision.NEW -> {
                SharedVideoEditorTransfer.markPrepared()
                onNew(request.title)
            }
            SharedVideoEditorPolicy.Decision.EXISTING -> {
                SharedVideoEditorTransfer.markPrepared()
                onExisting(requireNotNull(target))
            }
            SharedVideoEditorPolicy.Decision.IMPORT -> {
                SharedVideoEditorTransfer.cancel()
                onImport(request.uris)
            }
        }
    }
}

@Composable
internal fun alStudioColorScheme(theme: String): ColorScheme {
    val dark = when (theme) {
        "Claro" -> false
        "Escuro", "AMOLED" -> true
        else -> isSystemInDarkTheme()
    }
    return if (dark) darkColorScheme(primary = Color(0xFF72A5FF),
        background = if (theme == "AMOLED") Color.Black else Ink,
        surface = if (theme == "AMOLED") Color.Black else Color(0xFF202124))
    else lightColorScheme(primary = Blue, background = LightBg, surface = Color.White)
}
