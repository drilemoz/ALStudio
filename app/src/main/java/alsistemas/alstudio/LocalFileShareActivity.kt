package alsistemas.alstudio

import android.content.ClipData
import android.content.ClipboardManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import java.io.Closeable
import java.io.File
import java.net.*
import alsistemas.alstudio.music.RemoteMusicProtocol

class LocalFileShareActivity : ComponentActivity() {
    private class Connection : Closeable {
        private var closed = false
        private val resources = mutableListOf<Closeable>()
        @Synchronized fun <T : Closeable> add(value: T): T {
            if (closed) { value.close(); throw CancellationException() }
            resources.add(value); return value
        }
        @Synchronized override fun close() { closed = true; resources.forEach { runCatching { it.close() } }; resources.clear() }
    }
    private var connection: Connection? = null
    private var received: File? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            val preference = remember { ProjectStore(this).theme() }
            val dark = preference == "Escuro" || preference == "AMOLED" || (preference != "Claro" && isSystemInDarkTheme())
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) { Surface(Modifier.fillMaxSize()) { Screen() } }
        }
    }
    override fun onDestroy() { connection?.close(); received?.delete(); super.onDestroy() }
    private fun wifiAddress(): Inet4Address {
        val cm = getSystemService(ConnectivityManager::class.java) ?: error("Wi-Fi indisponível")
        return cm.allNetworks.asSequence().filter { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }
            .flatMap { cm.getLinkProperties(it)?.linkAddresses.orEmpty().asSequence() }.map { it.address }.filterIsInstance<Inet4Address>()
            .firstOrNull { RemoteMusicProtocol.privateAddress(it.hostAddress.orEmpty()) } ?: error("Conecte à mesma rede Wi-Fi privada.")
    }
    private fun info(uri: Uri): LocalFileProtocol.Info {
        return contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use {
            require(it.moveToFirst() && !it.isNull(1)) { "O provedor não informa o tamanho do arquivo." }
            LocalFileProtocol.Info(LocalFileProtocol.safeName(it.getString(0) ?: "arquivo"), it.getLong(1)).also { info ->
                require(info.size in 0..LocalFileProtocol.LIMIT) { "Limite de 512 MiB por arquivo." }
            }
        } ?: error("Não foi possível consultar o arquivo.")
    }
    @Composable private fun Screen() {
        val scope = rememberCoroutineScope()
        var job by remember { mutableStateOf<Job?>(null) }
        var busy by remember { mutableStateOf(false) }
        var status by remember { mutableStateOf("Escolha enviar ou receber um arquivo.") }
        var code by remember { mutableStateOf("") }
        var input by remember { mutableStateOf("") }
        var selected by remember { mutableStateOf<Uri?>(null) }
        var selectedInfo by remember { mutableStateOf<LocalFileProtocol.Info?>(null) }
        var receivedInfo by remember { mutableStateOf<LocalFileProtocol.Info?>(null) }
        var progress by remember { mutableStateOf(0f) }
        fun launch(action: suspend CoroutineScope.(Connection) -> Unit) {
            if (busy) return
            val c = Connection(); connection = c; busy = true; progress = 0f
            job = scope.launch {
                try { action(c) } catch (e: CancellationException) { throw e }
                catch (e: Exception) { status = "Falha: ${e.message ?: "conexão interrompida"}" }
                finally { c.close(); if (connection === c) connection = null; busy = false; code = "" }
            }
        }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) launch { _ ->
                selected = null; selectedInfo = null
                val details = withContext(Dispatchers.IO) { info(uri) }
                selected = uri; selectedInfo = details; status = "Arquivo selecionado. Cole o código do receptor."
            }
        }
        val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val source = received
            if (uri != null && source != null) launch { _ ->
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri, "w")?.use { output -> source.inputStream().use { it.copyTo(output) } } ?: error("Destino indisponível")
                }
                source.delete(); received = null; receivedInfo = null; status = "Arquivo salvo."
            }
        }
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { finish() }) { Text("Voltar") }
            Text("Compartilhar arquivos", style = MaterialTheme.typography.headlineSmall)
            Text("Dois celulares na mesma rede Wi-Fi. Um arquivo por vez, até 512 MiB. Mantenha esta tela aberta nos dois aparelhos.")
            HorizontalDivider()
            Text("Enviar", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Selecionar arquivo") }
            selectedInfo?.let { Text("${it.name} · ${it.size} bytes") }
            OutlinedTextField(input, { input = it.take(120) }, enabled = !busy, label = { Text("Código privado do receptor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(enabled = !busy && selected != null && input.isNotBlank(), onClick = {
                val uri = selected ?: return@Button; val details = selectedInfo ?: return@Button; val pairingCode = input
                launch { c ->
                    status = "Enviando…"
                    withContext(Dispatchers.IO) {
                        val pairing = LocalFileProtocol.parse(pairingCode)
                        val socket = c.add(Socket()); socket.bind(InetSocketAddress(wifiAddress(), 0)); socket.connect(InetSocketAddress(pairing.address, pairing.port), 5000)
                        contentResolver.openInputStream(uri)?.use { source -> LocalFileProtocol.send(socket, pairing, details, source) { n -> progress = n.toFloat() / maxOf(1L, details.size) } } ?: error("Arquivo indisponível")
                    }
                    progress = 1f; input = ""; status = "Recebimento confirmado. Salve o arquivo no outro celular."
                }
            }) { Text("Enviar arquivo") }
            HorizontalDivider()
            Text("Receber", style = MaterialTheme.typography.titleMedium)
            Text("Ao gerar o código, você autoriza um envio de quem possuir esse código. Compartilhe-o apenas com o outro aparelho.")
            Button(enabled = !busy && receivedInfo == null, onClick = {
                launch { c ->
                    status = "Preparando recebimento…"
                    val temp = File.createTempFile("alshare-", ".part", cacheDir)
                    try {
                        val details = withContext(Dispatchers.IO) {
                            val address = wifiAddress(); val server = c.add(ServerSocket()); server.bind(InetSocketAddress(address, 0)); server.soTimeout = 120000
                            val pairing = LocalFileProtocol.pairing(address.hostAddress.orEmpty(), server.localPort)
                            withContext(Dispatchers.Main) { code = pairing.code(); status = "Aguardando envio por até 2 minutos…" }
                            val socket = c.add(server.accept()); server.close()
                            LocalFileProtocol.receive(socket, pairing, temp, approve = { it.size <= cacheDir.usableSpace }) { n, total -> progress = n.toFloat() / maxOf(1L, total) }
                        }
                        received = temp; receivedInfo = details; progress = 1f; status = "Recebido e verificado. Escolha onde salvar."
                    } finally { if (received !== temp) temp.delete() }
                }
            }) { Text("Gerar código para receber") }
            if (code.isNotBlank()) {
                SelectionContainer { Text(code) }
                OutlinedButton(onClick = { getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("Código de arquivo", code)) }) { Text("Copiar código") }
            }
            receivedInfo?.let { details ->
                Text("Recebido: ${details.name}")
                Button(enabled = !busy, onClick = { saver.launch(details.name) }) { Text("Salvar arquivo") }
                TextButton(enabled = !busy, onClick = { received?.delete(); received = null; receivedInfo = null; status = "Arquivo descartado." }) { Text("Descartar") }
            }
            if (busy) {
                LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                Text("${(progress * 100).toInt()}%")
                OutlinedButton(onClick = { connection?.close(); job?.cancel(); status = "Operação cancelada." }) { Text("Cancelar") }
            }
            Text(status)
        }
    }
}
