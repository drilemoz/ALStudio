package alsistemas.alstudio.music

import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Inline preview. Camera exists only while the QR section is visible and follows the activity lifecycle. */
@Suppress("DEPRECATION")
@Composable
internal fun RemoteMusicQrScanner(modifier: Modifier, onPairing: (RemoteMusicProtocol.Pairing) -> Unit,
    onInvalid: () -> Unit, onError: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val pairingCallback by rememberUpdatedState(onPairing)
    val invalidCallback by rememberUpdatedState(onInvalid)
    val errorCallback by rememberUpdatedState(onError)
    val view = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FIT_CENTER
        }
    }
    AndroidView(factory = { view }, modifier = modifier)
    DisposableEffect(view, lifecycle) {
        val main = ContextCompat.getMainExecutor(context)
        val decoder = Executors.newSingleThreadExecutor()
        val disposed = AtomicBoolean(false)
        val detected = AtomicBoolean(false)
        val reportedInvalid = AtomicBoolean(false)
        var provider: ProcessCameraProvider? = null
        var boundPreview: Preview? = null
        var boundAnalysis: ImageAnalysis? = null
        val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (future == null) main.execute { if (!disposed.get()) errorCallback() }
        else future.addListener({
            if (!disposed.get()) {
                try {
                    val cameraProvider = future.get()
                    provider = cameraProvider
                    val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA))
                        CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                    val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                    val analysis = ImageAnalysis.Builder()
                        .setTargetResolution(Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    boundPreview = preview
                    boundAnalysis = analysis
                    analysis.setAnalyzer(decoder) { image ->
                        try {
                            if (!disposed.get() && !detected.get()) {
                                val plane = image.planes.firstOrNull()
                                val luma = plane?.let {
                                    RemoteMusicQr.copyLuma(it.buffer, image.width, image.height, it.rowStride, it.pixelStride)
                                }
                                val code = luma?.let { RemoteMusicQr.decode(it, image.width, image.height) }
                                if (code != null) {
                                    val pairing = RemoteMusicQr.pairingOrNull(code)
                                    if (pairing != null && detected.compareAndSet(false, true)) {
                                        main.execute { if (!disposed.get()) pairingCallback(pairing) }
                                    } else if (pairing == null && reportedInvalid.compareAndSet(false, true)) {
                                        main.execute { if (!disposed.get()) invalidCallback() }
                                    }
                                }
                            }
                        } catch (_: Exception) {
                            // The next frame can be decoded; no camera frame or credential is logged.
                        } finally { image.close() }
                    }
                    cameraProvider.bindToLifecycle(lifecycle, selector, preview, analysis)
                } catch (_: Exception) {
                    if (!disposed.get()) errorCallback()
                }
            }
        }, main)
        onDispose {
            disposed.set(true)
            boundAnalysis?.clearAnalyzer()
            val active = listOfNotNull<androidx.camera.core.UseCase>(boundPreview, boundAnalysis).toTypedArray()
            if (active.isNotEmpty()) runCatching { provider?.unbind(*active) }
            decoder.shutdown()
        }
    }
}
