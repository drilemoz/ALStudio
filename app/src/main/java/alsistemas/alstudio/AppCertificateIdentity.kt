package alsistemas.alstudio

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Current APK signers only, not historical certificates from key rotation. */
internal object AppCertificateIdentity {
    @Suppress("DEPRECATION")
    fun currentSigners(context: Context): List<ByteArray> = runCatching {
        val pm = context.packageManager
        val info = pm.getPackageInfo(context.packageName,
            if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES)
        val signatures = if (Build.VERSION.SDK_INT >= 28) info.signingInfo?.apkContentsSigners else info.signatures
        signatures.orEmpty().map { it.toByteArray() }
    }.getOrDefault(emptyList())

    fun singleSha1(context: Context): String? = currentSigners(context).singleOrNull()?.let {
        AppFingerprint.hex(it, "SHA-1", separator = "")
    }
}
