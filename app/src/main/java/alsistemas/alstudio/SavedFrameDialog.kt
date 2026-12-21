package alsistemas.alstudio

import android.net.Uri
import androidx.compose.runtime.Composable

/** Uses the published PNG URI, not an editor screenshot or a temporary preview. */
@Composable
internal fun SavedFrameDialog(uri: Uri, onClose: () -> Unit) {
    ImageViewerDialog(uri, savedFrame = true, onClose = onClose)
}
