package alsistemas.alstudio

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

private fun Context.activityForBackground(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.takeIf { it !== this }?.activityForBackground()
    else -> null
}

/** Minimiza a tarefa Android sem fechar a rota nem cancelar a operação. */
@Composable
internal fun BackgroundMediaButton(modifier: Modifier = Modifier.fillMaxWidth()) {
    val context = LocalContext.current
    val activity = context.activityForBackground()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        activity?.moveTaskToBack(true)
    }
    FilledTonalButton(modifier = modifier, enabled = activity != null, onClick = {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else activity?.moveTaskToBack(true)
    }) { Text("Continuar em segundo plano") }
}
