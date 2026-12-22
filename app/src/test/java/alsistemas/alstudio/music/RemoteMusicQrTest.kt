package alsistemas.alstudio.music

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.*
import org.junit.Test
import java.nio.ByteBuffer

class RemoteMusicQrTest {
    @Test fun validPairingSurvivesQrRoundTrip() {
        val original = RemoteMusicProtocol.pairing("192.168.4.10", 23456)
        val matrix = RemoteMusicQr.encode(original.code())
        val luma = ByteArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width, i / matrix.width]) 0 else 0xff.toByte()
        }
        val decoded = requireNotNull(RemoteMusicQr.decode(luma, matrix.width, matrix.height))
        val pairing = requireNotNull(RemoteMusicQr.pairingOrNull(decoded))
        assertEquals(original.address, pairing.address)
        assertEquals(original.port, pairing.port)
        assertArrayEquals(original.secret, pairing.secret)
    }

    @Test fun unrelatedQrCannotConnect() {
        val unrelated = "https://example.org/"
        val matrix = QRCodeWriter().encode(unrelated, BarcodeFormat.QR_CODE, 256, 256)
        val luma = ByteArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width, i / matrix.width]) 0 else 0xff.toByte()
        }
        assertEquals(unrelated, RemoteMusicQr.decode(luma, matrix.width, matrix.height))
        assertNull(RemoteMusicQr.pairingOrNull(unrelated))
        assertNull(RemoteMusicQr.pairingOrNull("ALM1:8.8.8.8:23456:fake"))
        assertNull(RemoteMusicQr.decode(ByteArray(4), Int.MAX_VALUE, Int.MAX_VALUE))
    }

    @Test fun cameraLumaHandlesPaddingPixelStrideAndShortFinalRow() {
        val buffer = ByteBuffer.wrap(byteArrayOf(99, 1, 0, 2, 8, 8, 3, 0, 4))
        buffer.position(1)
        assertArrayEquals(byteArrayOf(1,2,3,4), RemoteMusicQr.copyLuma(buffer,2,2,5,2))
        assertEquals(1,buffer.position())
        assertNull(RemoteMusicQr.copyLuma(buffer,3,2,5,2))
        assertArrayEquals(byteArrayOf(1,2,3,4),
            RemoteMusicQr.copyLuma(ByteBuffer.wrap(byteArrayOf(1,2,9,3,4)),2,2,3,1))
    }
}
