package alsistemas.alstudio.music

import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Ephemeral capability, authenticated encrypted request/response, one command per connection. */
internal object RemoteMusicProtocol {
    private val random = SecureRandom()
    private const val MAX_FRAME = 8192
    val commands = setOf("status", "play", "pause", "previous", "next")
    data class Pairing(val address: String, val port: Int, val secret: ByteArray) {
        fun code() = "ALM1:$address:$port:${Base64.getUrlEncoder().withoutPadding().encodeToString(secret)}"
    }
    fun privateAddress(address: String): Boolean {
        val parts = address.split('.').map { it.toIntOrNull() ?: return false }
        if (parts.size != 4 || parts.any { it !in 0..255 }) return false
        return parts[0] == 10 || parts[0] == 192 && parts[1] == 168 || parts[0] == 172 && parts[1] in 16..31
    }
    fun pairing(address: String, port: Int): Pairing {
        require(privateAddress(address) && port in 1..65535)
        return Pairing(address, port, randomBytes(32))
    }
    fun parse(code: String): Pairing {
        require(code.length <= 100) { "Código inválido" }
        val parts = code.trim().split(':')
        require(parts.size == 4 && parts[0] == "ALM1" && privateAddress(parts[1])) { "Código inválido" }
        val port = parts[2].toIntOrNull() ?: 0
        val secret = Base64.getUrlDecoder().decode(parts[3])
        require(port in 1..65535 && secret.size == 32) { "Código inválido" }
        return Pairing(parts[1], port, secret)
    }
    private fun randomBytes(size: Int) = ByteArray(size).also(random::nextBytes)
    private fun crypt(mode: Int, key: ByteArray, nonce: ByteArray, direction: String, input: ByteArray): ByteArray {
        val derived = MessageDigest.getInstance("SHA-256").digest(key + direction.toByteArray(Charsets.UTF_8))
        return Cipher.getInstance("AES/GCM/NoPadding").run {
            init(mode, SecretKeySpec(derived, "AES"), GCMParameterSpec(128, nonce))
            updateAAD("ALM1:$direction".toByteArray(Charsets.UTF_8))
            doFinal(input)
        }
    }
    private fun sessionNonce(server: ByteArray, client: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(server + client).copyOf(12)
    private fun readFrame(input: DataInputStream): ByteArray {
        val length = input.readInt()
        require(length in 16..MAX_FRAME)
        return ByteArray(length).also(input::readFully)
    }
    private fun writeFrame(output: DataOutputStream, bytes: ByteArray) {
        require(bytes.size in 16..MAX_FRAME)
        output.writeInt(bytes.size); output.write(bytes); output.flush()
    }
    suspend fun serve(socket: Socket, pairing: Pairing, execute: suspend (String) -> String) {
        socket.soTimeout = 2000
        val input = DataInputStream(socket.getInputStream())
        val output = DataOutputStream(socket.getOutputStream())
        val challenge = randomBytes(12)
        output.write(challenge); output.flush()
        val nonce = sessionNonce(challenge, ByteArray(12).also(input::readFully))
        val command = crypt(Cipher.DECRYPT_MODE, pairing.secret, nonce, "request", readFrame(input)).toString(Charsets.UTF_8)
        require(command in commands)
        val result = execute(command).toByteArray(Charsets.UTF_8)
        writeFrame(output, crypt(Cipher.ENCRYPT_MODE, pairing.secret, nonce, "response", result))
    }
    fun request(pairing: Pairing, command: String): String {
        require(command in commands && privateAddress(pairing.address))
        Socket().use { socket ->
            socket.connect(InetSocketAddress(InetAddress.getByName(pairing.address), pairing.port), 2000)
            socket.soTimeout = 2500
            val input = DataInputStream(socket.getInputStream())
            val output = DataOutputStream(socket.getOutputStream())
            val challenge = ByteArray(12).also(input::readFully)
            val clientNonce = randomBytes(12)
            output.write(clientNonce); output.flush()
            val nonce = sessionNonce(challenge, clientNonce)
            writeFrame(output, crypt(Cipher.ENCRYPT_MODE, pairing.secret, nonce, "request", command.toByteArray(Charsets.UTF_8)))
            return crypt(Cipher.DECRYPT_MODE, pairing.secret, nonce, "response", readFrame(input)).toString(Charsets.UTF_8)
        }
    }
}
