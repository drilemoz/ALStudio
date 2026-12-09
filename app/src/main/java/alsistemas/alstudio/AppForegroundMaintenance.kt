package alsistemas.alstudio

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Foreground maintenance separated from editor navigation. */
@Composable
internal fun AppForegroundMaintenance(context: Context, githubUpdates: GitHubUpdateManager, importScope: CoroutineScope) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, githubUpdates, importScope) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                importScope.launch { githubUpdates.checkOnForeground() }
                importScope.launch(Dispatchers.IO) { runCatching { YouTubeMetricsStore(context).pruneExpired() }; runCatching { YouTubeVideosStore(context).pruneExpired() } }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
