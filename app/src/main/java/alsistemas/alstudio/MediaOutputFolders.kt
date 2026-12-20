package alsistemas.alstudio

import android.os.Build
import android.os.Environment

/** Apenas arquivos finais publicados. Cópias privadas e backups mantêm seus caminhos. */
internal object MediaOutputFolders {
    const val IMAGE_DIR = "ALStudio Imagens"
    const val VIDEO_DIR = "ALStudio Vídeos"
    const val AUDIO_DIR = "ALStudio Áudios"

    val imagePath get() = Environment.DIRECTORY_PICTURES + "/" + IMAGE_DIR
    val videoPath get() = Environment.DIRECTORY_MOVIES + "/" + VIDEO_DIR
    val audioPath get() = Environment.DIRECTORY_MUSIC + "/" + AUDIO_DIR
    val imageLabel get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        "Imagens/" + IMAGE_DIR else "Armazenamento do aplicativo/Imagens/" + IMAGE_DIR
}
