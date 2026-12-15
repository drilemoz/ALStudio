package alsistemas.alstudio

import java.io.ByteArrayInputStream
import java.io.File
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

fun main() {
    check(LocalFileProtocol.safeName("../a:b.txt") == ".._a_b.txt")
    val payload = ByteArray(180000) { (it * 13).toByte() }
    val target = File.createTempFile("alfile-test", ".part")
    val pool = Executors.newSingleThreadExecutor()
    try {
        ServerSocket(0).use { server ->
            val p = LocalFileProtocol.pairing("192.168.1.12", server.localPort)
            check(LocalFileProtocol.parse(p.code()).key.contentEquals(p.key))
            val task = pool.submit<LocalFileProtocol.Info> {
                server.accept().use { LocalFileProtocol.receive(it, p, target, { true }) { _, _ -> } }
            }
            Socket("127.0.0.1", server.localPort).use { LocalFileProtocol.send(it, p, LocalFileProtocol.Info("teste.bin", payload.size.toLong()), ByteArrayInputStream(payload)) {} }
            check(task.get(5, TimeUnit.SECONDS).name == "teste.bin")
            check(target.readBytes().contentEquals(payload))
        }
        target.delete()
        ServerSocket(0).use { server ->
            val p = LocalFileProtocol.pairing("192.168.1.12", server.localPort)
            val wrong = LocalFileProtocol.pairing(p.address, p.port)
            val task = pool.submit<Boolean> { server.accept().use { runCatching { LocalFileProtocol.receive(it, p, target, { true }) { _, _ -> } }.isFailure } }
            Socket("127.0.0.1", server.localPort).use { check(runCatching { LocalFileProtocol.send(it, wrong, LocalFileProtocol.Info("teste.bin", 0), ByteArrayInputStream(byteArrayOf())) {} }.isFailure) }
            check(task.get(5, TimeUnit.SECONDS)); check(!target.exists())
        }
        ServerSocket(0).use { server ->
            val p = LocalFileProtocol.pairing("192.168.1.12", server.localPort)
            val task = pool.submit<Boolean> { server.accept().use { runCatching { LocalFileProtocol.receive(it, p, target, { true }) { _, _ -> } }.isFailure } }
            Socket("127.0.0.1", server.localPort).use { check(runCatching { LocalFileProtocol.send(it, p, LocalFileProtocol.Info("short.bin", 2), ByteArrayInputStream(byteArrayOf(1))) {} }.isFailure) }
            check(task.get(5, TimeUnit.SECONDS)); check(!target.exists())
        }
        println("OK: transferência de múltiplos blocos, código incorreto rejeitado, truncamento limpo e nome saneado")
    } finally { target.delete(); pool.shutdownNow() }
}
