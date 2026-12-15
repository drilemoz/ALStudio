package alsistemas.alstudio

import alsistemas.alstudio.music.RemoteMusicProtocol
import java.io.*
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.nio.ByteBuffer

/** One explicitly authorized file per session; independent of music permissions. */
internal object LocalFileProtocol {
    const val LIMIT = 512L * 1024 * 1024
    private const val CHUNK = 65536
    private val random = SecureRandom()
    private fun bytes(n: Int) = ByteArray(n).also(random::nextBytes)
    data class Pairing(val address: String, val port: Int, val key: ByteArray) {
        fun code() = "ALF1:$address:$port:${Base64.getUrlEncoder().withoutPadding().encodeToString(key)}"
    }
    data class Info(val name: String, val size: Long)
    fun pairing(address: String, port: Int): Pairing {
        require(RemoteMusicProtocol.privateAddress(address) && port in 1..65535)
        return Pairing(address, port, bytes(32))
    }
    fun parse(code: String): Pairing {
        require(code.length <= 100)
        val p = code.trim().split(':')
        require(p.size == 4 && p[0] == "ALF1" && RemoteMusicProtocol.privateAddress(p[1])) { "Código de arquivo inválido" }
        val port = p[2].toIntOrNull() ?: 0
        val key = Base64.getUrlDecoder().decode(p[3])
        require(port in 1..65535 && key.size == 32)
        return Pairing(p[1], port, key)
    }
    fun safeName(name: String): String = name.map { if (it.isISOControl() || it in "/\\:" || Character.getType(it) == Character.FORMAT.toInt()) '_' else it }.joinToString("").trim().take(160).let { if (it.isBlank() || it == "." || it == "..") "arquivo" else it }
    private fun validate(info: Info) { require(info.size in 0..LIMIT && info.name == safeName(info.name)) { "Arquivo inválido ou maior que 512 MiB" } }
    private class Frames(socket: Socket, key: ByteArray, receiver: Boolean) {
        private val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
        private val output = DataOutputStream(BufferedOutputStream(socket.getOutputStream()))
        private val session: ByteArray
        private var sent = 0L
        private var read = 0L
        private val outDirection = if (receiver) 1 else 0
        init {
            socket.soTimeout = 15000
            val server = if (receiver) bytes(32).also { output.write(it); output.flush() } else ByteArray(32).also(input::readFully)
            val client = if (receiver) ByteArray(32).also(input::readFully) else bytes(32).also { output.write(it); output.flush() }
            session = MessageDigest.getInstance("SHA-256").digest(key + server + client + "ALF1".toByteArray())
        }
        private fun crypt(mode: Int, direction: Int, counter: Long, data: ByteArray): ByteArray = Cipher.getInstance("AES/GCM/NoPadding").run {
            val iv = ByteBuffer.allocate(12).putInt(direction).putLong(counter).array()
            init(mode, SecretKeySpec(session, "AES"), GCMParameterSpec(128, iv))
            updateAAD("ALF1".toByteArray()); doFinal(data)
        }
        fun send(data: ByteArray) {
            require(data.size in 1..CHUNK)
            val encrypted = crypt(Cipher.ENCRYPT_MODE, outDirection, sent++, data)
            output.writeInt(encrypted.size); output.write(encrypted); output.flush()
        }
        fun receive(): ByteArray {
            val n = input.readInt(); require(n in 17..CHUNK + 16)
            return crypt(Cipher.DECRYPT_MODE, 1 - outDirection, read++, ByteArray(n).also(input::readFully))
        }
    }
    fun send(socket: Socket, pairing: Pairing, info: Info, source: InputStream, progress: (Long) -> Unit) {
        validate(info)
        val frames = Frames(socket, pairing.key, false)
        val meta = ByteArrayOutputStream().also { DataOutputStream(it).use { out -> out.writeUTF(info.name); out.writeLong(info.size) } }.toByteArray()
        frames.send(meta)
        require(frames.receive().contentEquals(byteArrayOf(1))) { "Recebimento recusado" }
        val digest = MessageDigest.getInstance("SHA-256")
        var done = 0L
        val buffer = ByteArray(CHUNK)
        while (done < info.size) {
            val count = source.read(buffer, 0, minOf(CHUNK.toLong(), info.size - done).toInt())
            require(count > 0) { "Arquivo de origem incompleto" }
            digest.update(buffer, 0, count); frames.send(buffer.copyOf(count)); done += count; progress(done)
        }
        require(source.read() == -1) { "Tamanho do arquivo mudou" }
        frames.send(digest.digest())
        require(frames.receive().contentEquals(byteArrayOf(2))) { "Recebimento não confirmado" }
    }
    fun receive(socket: Socket, pairing: Pairing, destination: File, approve: (Info) -> Boolean, progress: (Long, Long) -> Unit): Info {
        val frames = Frames(socket, pairing.key, true)
        val info = DataInputStream(ByteArrayInputStream(frames.receive())).use { input ->
            Info(input.readUTF(), input.readLong()).also { require(input.available() == 0) }
        }
        validate(info)
        require(approve(info)) { "Recebimento recusado" }
        frames.send(byteArrayOf(1))
        val digest = MessageDigest.getInstance("SHA-256")
        var done = 0L
        try {
            FileOutputStream(destination).use { out ->
                while (done < info.size) {
                    val data = frames.receive(); require(data.size.toLong() <= info.size - done)
                    out.write(data); digest.update(data); done += data.size; progress(done, info.size)
                }
                require(MessageDigest.isEqual(digest.digest(), frames.receive())) { "Integridade inválida" }
                out.fd.sync()
            }
            frames.send(byteArrayOf(2))
            return info
        } catch (e: Exception) { destination.delete(); throw e }
    }
}
