package alsistemas.alstudio.music

import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking

fun main() {
    val address = NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }
        .first { RemoteMusicProtocol.privateAddress(it.hostAddress) }
    check(!RemoteMusicProtocol.privateAddress("8.8.8.8"))
    check(!RemoteMusicProtocol.privateAddress("127.0.0.1"))
    check(runCatching { RemoteMusicProtocol.parse("ALM1:example.com:1234:fake") }.isFailure)
    ServerSocket().use { server ->
        server.bind(InetSocketAddress(address, 0)); server.soTimeout = 5000
        val pair = RemoteMusicProtocol.pairing(address.hostAddress, server.localPort)
        val parsed = RemoteMusicProtocol.parse(pair.code())
        check(pair.secret.contentEquals(parsed.secret))
        val executed = AtomicInteger()
        val failed = AtomicInteger()
        val receiver = thread {
            repeat(6) {
                server.accept().use { client ->
                    val result = runCatching { runBlocking { RemoteMusicProtocol.serve(client, pair) { cmd -> executed.incrementAndGet(); "ack:$cmd" } } }
                    if (result.isFailure) failed.incrementAndGet()
                }
            }
        }
        for (cmd in listOf("status", "next", "previous", "play", "pause")) check(RemoteMusicProtocol.request(parsed, cmd) == "ack:$cmd")
        val wrong = RemoteMusicProtocol.pairing(address.hostAddress, server.localPort)
        check(runCatching { RemoteMusicProtocol.request(wrong, "next") }.isFailure)
        receiver.join(6000)
        check(!receiver.isAlive && executed.get() == 5 && failed.get() == 1)
        check(runCatching { RemoteMusicProtocol.request(parsed, "delete") }.isFailure)
    }
    println("OK: 5 comandos cifrados, código inválido, chave incorreta e comando não permitido")
}
