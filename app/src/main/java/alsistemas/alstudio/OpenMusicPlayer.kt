package alsistemas.alstudio

import android.content.Context
import android.content.Intent
import android.net.Uri
import alsistemas.alstudio.music.MusicActivity

/** Only validated incoming audio or a successfully written result enters here. */
internal fun openMusicPlayer(context: Context, uri: Uri, name: String) {
    require(uri.scheme == "content" && !uri.authority.isNullOrBlank())
    context.startActivity(Intent(context, MusicActivity::class.java).apply {
        setData(uri)
        putExtra("player", true)
        putExtra("audioTitle", name.take(240))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    })
}
