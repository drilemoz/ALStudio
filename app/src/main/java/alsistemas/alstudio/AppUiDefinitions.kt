package alsistemas.alstudio

import android.net.Uri
import androidx.compose.ui.graphics.Color

internal val Blue = Color(0xFF0866FF); internal val Purple = Color(0xFF6954B5)
internal val Green = Color(0xFF16866E)
internal val Ink = Color(0xFF151515); internal val LightBg = Color(0xFFF7F8FA)
internal data class OverlapConfirmation(val project: VideoProject, val requested: List<Overlay>,
    val preferredId: String, val conflicts: Set<Pair<String, String>>)
internal data class SequentialConfirmation(val uri: Uri, val isImage: Boolean, val mediaMs: Long)
