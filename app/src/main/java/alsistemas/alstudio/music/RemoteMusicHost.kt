package alsistemas.alstudio.music

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.SystemClock
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.SocketTimeoutException

internal data class RemoteHostState(val code: String = "", val starting: Boolean = false, val message: String = "")

/** Owned by the existing media service, never enabled automatically. Main-thread start/stop. */
internal class RemoteMusicHost(private val context: Context, private val scope: CoroutineScope, private val execute: (String) -> String) {
    companion object {
        private val mutableState = MutableStateFlow(RemoteHostState())
        val state = mutableState.asStateFlow()
    }
    private var job: Job? = null
    private var generation = 0L
    fun start() {
        if (job?.isActive == true) return
        val current = ++generation
        mutableState.value = RemoteHostState(starting = true)
        job = scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val cm = context.getSystemService(ConnectivityManager::class.java) ?: error("Wi-Fi indisponível")
                    val address = cm.allNetworks.asSequence().filter { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }
                        .flatMap { cm.getLinkProperties(it)?.linkAddresses.orEmpty().asSequence() }
                        .map { it.address }.filterIsInstance<Inet4Address>()
                        .firstOrNull { RemoteMusicProtocol.privateAddress(it.hostAddress.orEmpty()) }
                        ?: error("Conecte este celular a uma rede Wi-Fi privada.")
                    ServerSocket().use { server ->
                        server.bind(InetSocketAddress(address, 0), 4)
                        server.soTimeout = 1000
                        val pairing = RemoteMusicProtocol.pairing(address.hostAddress.orEmpty(), server.localPort)
                        val until = SystemClock.elapsedRealtime() + 60 * 60 * 1000L
                        withContext(Dispatchers.Main.immediate) {
                            if (generation == current) mutableState.value = RemoteHostState(code = pairing.code())
                        }
                        while (isActive && SystemClock.elapsedRealtime() < until) {
                            val client = try { server.accept() } catch (_: SocketTimeoutException) { continue }
                            client.use { socket ->
                                try {
                                    RemoteMusicProtocol.serve(socket, pairing) { command ->
                                        withContext(Dispatchers.Main.immediate) {
                                            check(generation == current && SystemClock.elapsedRealtime() < until)
                                            execute(command)
                                        }
                                    }
                                } catch (e: CancellationException) { throw e } catch (_: Exception) { /* unauthenticated or disconnected client */ }
                            }
                        }
                    }
                }
                if (generation == current) mutableState.value = RemoteHostState(message = "Sessão encerrada. Gere outro código.")
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { if (generation == current) mutableState.value = RemoteHostState(message = "Não foi possível ativar. Confira a rede Wi-Fi privada.") }
        }
    }
    fun stop() {
        ++generation
        job?.cancel(); job = null
        mutableState.value = RemoteHostState()
    }
}
