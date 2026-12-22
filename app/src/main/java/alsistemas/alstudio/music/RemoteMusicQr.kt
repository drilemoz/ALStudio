package alsistemas.alstudio.music

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.BitMatrix
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.nio.ByteBuffer

/** QR only transports the existing ALM1 capability. No URL launch or new network protocol. */
internal object RemoteMusicQr {
    private const val MAX_PIXELS = 4_194_304L

    fun encode(code: String): BitMatrix {
        RemoteMusicProtocol.parse(code)
        return QRCodeWriter().encode(code, BarcodeFormat.QR_CODE, 512, 512,
            mapOf(EncodeHintType.MARGIN to 4, EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M))
    }

    /** Camera rows can be padded and the last row may not contain trailing padding. */
    fun copyLuma(buffer: ByteBuffer, width: Int, height: Int, rowStride: Int, pixelStride: Int): ByteArray? {
        if (width <= 0 || height <= 0 || width.toLong() * height > MAX_PIXELS ||
            rowStride <= 0 || pixelStride <= 0) return null
        val source = buffer.duplicate()
        val base = source.position()
        val rowWidth = (width - 1L) * pixelStride + 1L
        val last = base.toLong() + (height - 1L) * rowStride + rowWidth
        if (rowWidth > rowStride || last > source.limit()) return null
        val result = ByteArray(width * height)
        for (y in 0 until height) {
            val start = base + y * rowStride
            if (pixelStride == 1) {
                source.position(start)
                source.get(result, y * width, width)
            } else {
                for (x in 0 until width) result[y * width + x] = source.get(start + x * pixelStride)
            }
        }
        return result
    }

    fun decode(luma: ByteArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || width.toLong() * height > MAX_PIXELS ||
            luma.size.toLong() != width.toLong() * height) return null
        return try {
            val image = PlanarYUVLuminanceSource(luma, width, height, 0, 0, width, height, false)
            QRCodeReader().decode(BinaryBitmap(HybridBinarizer(image))).text
        } catch (_: ReaderException) { null }
        catch (_: IllegalArgumentException) { null }
    }

    /** Only a valid, private-network ALStudio pairing can initiate a status request. */
    fun pairingOrNull(code: String): RemoteMusicProtocol.Pairing? =
        runCatching { RemoteMusicProtocol.parse(code) }.getOrNull()
}
