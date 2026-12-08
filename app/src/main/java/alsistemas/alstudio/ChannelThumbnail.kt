package alsistemas.alstudio

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/** Public image bytes only, no credentials, no disk files. One cache for all channel surfaces. */
internal object ChannelThumbnailCache {
    private const val MAX_BYTES = 12 * 1024 * 1024
    private const val TTL_MS = 6 * 60 * 60 * 1000L
    private data class Entry(val bitmap: Bitmap, val loadedAt: Long)
    private val cache = object : LruCache<String, Entry>(MAX_BYTES) {
        override fun sizeOf(key: String, value: Entry) = value.bitmap.allocationByteCount
    }
    private val failures = LruCache<String, Long>(256)
    private val locks = Array(16) { Mutex() }
    private val network = Semaphore(3)

    suspend fun load(primary: String?, fallback: String?, retry: Boolean = false): Bitmap? = loadValidated(
        listOfNotNull(primary, fallback).mapNotNull(YouTubeVideoRules::thumbnail).distinct(), 640, retry)

    suspend fun avatar(raw: String?): Bitmap? = loadValidated(listOfNotNull(YouTubeApiRules.avatar(raw.orEmpty())), 128)

    private suspend fun loadValidated(candidates: List<String>, dimension: Int, retry: Boolean = false): Bitmap? = withContext(Dispatchers.IO) {
        for (url in candidates) {
            currentCoroutineContext().ensureActive()
            val key = ChannelCacheRules.imageKey(url, dimension)
            val bitmap = locks[(key.hashCode() and Int.MAX_VALUE) % locks.size].withLock {
                val existing = cache.get(key)
                if (existing != null && SystemClock.elapsedRealtime() - existing.loadedAt < TTL_MS) {
                    existing.bitmap
                } else {
                    if (existing != null) cache.remove(key)
                    if (retry) failures.remove(key)
                    val failedAt = failures.get(key)
                    if (failedAt != null && ChannelCacheRules.fresh(SystemClock.elapsedRealtime(), failedAt, ChannelCacheRules.FAILURE_TTL_MS)) return@withLock null
                    failures.remove(key)
                    network.withPermit {
                        currentCoroutineContext().ensureActive()
                        val decoded = loadBoundedYouTubeImage(url, maxDimension = dimension)
                        currentCoroutineContext().ensureActive()
                        if (decoded != null) {
                            failures.remove(key)
                            cache.put(key, Entry(decoded, SystemClock.elapsedRealtime()))
                        } else failures.put(key, SystemClock.elapsedRealtime())
                        decoded
                    }
                }
            }
            if (bitmap != null) return@withContext bitmap
        }
        null
    }
}

/** Lazy rows request images when composed; non-lazy Analytics waits for visible bounds. */
@Composable internal fun ChannelThumbnail(video: YouTubeVideo?, modifier: Modifier = Modifier,
    enabled: Boolean = true, contentScale: ContentScale = ContentScale.Crop, visibleOnly: Boolean = false) {
    val primary = video?.thumbnail
    val fallback = video?.thumbnailFallback
    val available = primary != null || fallback != null
    var visible by remember { mutableStateOf(!visibleOnly) }
    var attempt by remember(primary, fallback) { mutableIntStateOf(0) }
    var bitmap by remember(primary, fallback, enabled) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(primary, fallback, enabled) { mutableStateOf(false) }
    var loading by remember(primary, fallback, enabled) { mutableStateOf(false) }
    LaunchedEffect(primary, fallback, enabled, visible, attempt) {
        if (enabled && available && visible && bitmap == null && !failed) {
            loading = true
            try {
                bitmap = ChannelThumbnailCache.load(primary, fallback, retry = attempt > 0)
                failed = bitmap == null
            } finally { loading = false }
        }
    }
    val visibilityModifier = if (visibleOnly) Modifier.onGloballyPositioned {
        val bounds = it.boundsInWindow()
        visible = bounds.width > 0f && bounds.height > 0f
    } else Modifier
    Box(modifier.then(visibilityModifier).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
        val image = bitmap
        when {
            enabled && image != null -> Image(remember(image) { image.asImageBitmap() }, "Miniatura do vídeo", Modifier.fillMaxSize(), contentScale = contentScale)
            enabled && loading -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            enabled && failed -> IconButton(onClick = { failed = false; attempt++ }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Refresh, "Tentar carregar miniatura novamente")
            }
            else -> Icon(Icons.Default.PlayCircleOutline, if (enabled) "Miniatura indisponível" else "Miniatura desativada")
        }
    }
}
