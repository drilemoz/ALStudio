package alsistemas.alstudio

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

/** Downloads only pinned assets from the upstream community project. No voice data leaves the app. */
internal object PocketCompanionDownloads {
    enum class Asset(val tag: String, val filename: String, val sha256: String, val maxBytes: Long) {
        APK("v0.5.7", "PocketTTS-Android-Engine-0.5.7.apk", "23adc4f066c41a7f441359f7c78b2d5665cf6208c604e08c79143e831b1f8ae1", 32L * 1024 * 1024),
        PT("v0.5.5", "PocketTTS-portuguese-FP32.zip", "4d1891c5acb5d9ecb6d1a8c3e5f2d57ee730b9408715d66ab1a3d640dedc30e9", 240L * 1024 * 1024);
        val url get() = "https://github.com/The-unknown-Shadowman/PocketTTS-Android-Engine/releases/download/$tag/$filename"
    }
    private val mutex = Mutex()
    private fun directory(context: Context) = File(context.cacheDir, "pocket_companion")
    private fun file(context: Context, asset: Asset) = File(directory(context), asset.filename)
    fun bytes(context: Context, asset: Asset) = file(context, asset).let { if (it.isFile) it.length() else 0L }
    fun supported() = Build.SUPPORTED_ABIS.contains("arm64-v8a") && Build.VERSION.SDK_INT >= 26
    fun installed(context: Context) = runCatching { PocketPortugueseBridge.verifyPackage(context); true }.getOrDefault(false)
    private fun allowed(url: URL) = url.protocol == "https" && url.userInfo == null &&
        (url.port == -1 || url.port == 443) && url.host in setOf("github.com", "release-assets.githubusercontent.com", "objects.githubusercontent.com")
    private fun connection(start: URL): HttpsURLConnection {
        var url = start
        repeat(6) {
            require(allowed(url)) { "Destino de download não autorizado." }
            val conn = (url.openConnection() as HttpsURLConnection).apply {
                instanceFollowRedirects = false; connectTimeout = 15000; readTimeout = 20000
                setRequestProperty("Accept-Encoding", "identity")
            }
            var handedOff = false
            try {
                val code = conn.responseCode
                if (code == 200) { handedOff = true; return conn }
                require(code in setOf(301, 302, 303, 307, 308)) { "Download HTTP $code." }
                url = URL(url, conn.getHeaderField("Location") ?: error("Redirecionamento inválido."))
            } finally { if (!handedOff) conn.disconnect() }
        }
        error("Muitos redirecionamentos.")
    }
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it.toInt() and 255) }
    private suspend fun verify(file: File, asset: Asset) {
        require(file.isFile && file.length() in 1..asset.maxBytes) { "Arquivo ausente ou inválido. Baixe novamente." }
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                coroutineContext.ensureActive()
                val n = input.read(buffer); if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        require(hex(digest.digest()) == asset.sha256) { "SHA-256 incorreto. Apague e baixe novamente." }
    }
    suspend fun download(context: Context, asset: Asset, progress: suspend (String) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(supported()) { "Motor auxiliar requer Android ARM64." }
            val dir = directory(context)
            check(dir.isDirectory || dir.mkdirs())
            require(dir.usableSpace >= asset.maxBytes + 16L * 1024 * 1024) { "Espaço insuficiente para download." }
            val destination = file(context, asset)
            val partial = File(dir, asset.filename + ".part")
            try {
                val conn = connection(URL(asset.url))
                try {
                    val expected = conn.contentLengthLong
                    require(expected == -1L || expected in 1..asset.maxBytes)
                    var count = 0L
                    var reported = -1L
                    conn.inputStream.use { input -> partial.outputStream().use { output ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buffer); if (n < 0) break
                            count += n
                            require(count <= asset.maxBytes) { "Arquivo acima do limite." }
                            output.write(buffer, 0, n)
                            val mib = count / (1024 * 1024)
                            if (mib != reported) { reported = mib; progress(if (expected > 0) "Baixando ${count * 100 / expected}% · $mib MiB" else "Baixando $mib MiB") }
                        }
                        output.fd.sync()
                    } }
                    require(expected < 0 || expected == count) { "Download incompleto." }
                } finally { conn.disconnect() }
                progress("Verificando SHA-256…")
                verify(partial, asset)
                coroutineContext.ensureActive()
                // Android/Linux rename atomically replaces the old regular file on the same filesystem.
                check(partial.renameTo(destination)) { "Não foi possível salvar o download." }
            } finally { partial.delete() }
        }
    }
    suspend fun remove(context: Context, asset: Asset) = withContext(Dispatchers.IO) {
        mutex.withLock { val f = file(context, asset); check(!f.exists() || f.delete()) }
    }
    suspend fun exportPortuguese(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val f = file(context, Asset.PT)
            verify(f, Asset.PT)
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: error("Não foi possível salvar ZIP.")
            try { out.use { output -> f.inputStream().use { input ->
                val buffer = ByteArray(65536)
                while (true) { coroutineContext.ensureActive(); val n = input.read(buffer); if (n < 0) break; output.write(buffer, 0, n) }
            } } } catch (e: Exception) {
                // SAF destination was created by the user; best-effort remove incomplete copy.
                runCatching { android.provider.DocumentsContract.deleteDocument(context.contentResolver, uri) }; throw e
            }
        }
    }
    @Suppress("DEPRECATION")
    suspend fun installIntent(context: Context): Intent = withContext(Dispatchers.IO) {
        mutex.withLock {
            val f = file(context, Asset.APK)
            verify(f, Asset.APK)
            val info = context.packageManager.getPackageArchiveInfo(f.absolutePath, PackageManager.GET_SIGNATURES)
                ?: error("APK inválido.")
            require(info.packageName == PocketPortugueseBridge.PACKAGE && info.signatures?.any {
                hex(MessageDigest.getInstance("SHA-256").digest(it.toByteArray())) == PocketPortugueseBridge.CERT
            } == true) { "Identidade ou assinatura do APK inválida." }
            if (!context.packageManager.canRequestPackageInstalls()) {
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            } else {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.diagnostics", f)
                Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }
}
