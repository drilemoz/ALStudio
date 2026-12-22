package alsistemas.alstudio.music

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.PersistableBundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.core.content.ContextCompat
import alsistemas.alstudio.R
import kotlinx.coroutines.*
import org.json.JSONObject

/** Stays composed in the music screen; closing the popup hides it, not the playback or pairing. */
@Composable
internal fun RemoteMusicPanel(visible: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val host by RemoteMusicHost.state.collectAsState()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var connected by remember { mutableStateOf<RemoteMusicProtocol.Pairing?>(null) }
    var snapshot by remember { mutableStateOf<JSONObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var hostMessage by remember { mutableStateOf("") }
    var receiving by remember { mutableStateOf(true) }
    var scanning by remember { mutableStateOf(false) }
    var manual by remember { mutableStateOf(false) }
    var showCode by remember { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (visible && !receiving && granted) { scanning = true; message = "" }
        else if (!granted && visible) { manual = true; message = "Câmera não autorizada. Você pode usar o código manual." }
    }
    fun send(pairing: RemoteMusicProtocol.Pairing, command: String) {
        if (busy) return
        busy = true; message = ""
        scope.launch {
            try {
                val reply = withContext(Dispatchers.IO) { JSONObject(RemoteMusicProtocol.request(pairing, command)) }
                snapshot = reply; connected = pairing
                if (!reply.optBoolean("accepted")) message = "Comando indisponível no outro celular."
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                connected = null; snapshot = null
                message = if (command == "status") "Não foi possível conectar. Confira o código e o Wi-Fi." else "Conexão perdida; comando sem confirmação. Conecte novamente."
            } finally { busy = false }
        }
    }
    fun stopScanner() { scanning = false }
    fun dismiss() { stopScanner(); showCode = false; onDismiss() }
    fun startScanner() {
        message = ""
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            manual = true; message = "Este celular não tem câmera disponível. Use o código manual."
        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            scanning = true
        } else permission.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(visible) {
        if (!visible) { scanning = false; showCode = false }
    }
    LaunchedEffect(visible, connected) {
        val target = connected ?: return@LaunchedEffect
        if (!visible) return@LaunchedEffect
        while (true) { delay(2500); if (!busy) send(target, "status") }
    }
    LaunchedEffect(host.code) { showCode = false }
    if (!visible) return

    val scroll = rememberScrollState()
    val maxHeight = (LocalConfiguration.current.screenHeightDp * .55f).coerceIn(170f, 430f).dp
    AlertDialog(
        onDismissRequest = ::dismiss,
        title = { Text("Controle remoto") },
        properties = DialogProperties(usePlatformDefaultWidth = true, securePolicy = SecureFlagPolicy.SecureOn),
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight).verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = receiving, onClick = { receiving = true; stopScanner() },
                        label = { Text("Neste celular") }, modifier = Modifier.weight(1f))
                    FilterChip(selected = !receiving, onClick = { receiving = false; showCode = false },
                        label = { Text("Outro celular") }, modifier = Modifier.weight(1f))
                }
                if (receiving) {
                    Text("Permita que outro celular na mesma rede Wi-Fi controle a música.", style = MaterialTheme.typography.bodySmall)
                    if (host.code.isNotEmpty()) {
                        Text("Acesso ativo · até 1 hora", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge)
                        RemotePairingQr(host.code)
                        Text("No outro celular, abra Músicas → Controle remoto → Outro celular → Ler QR Code.",
                            style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { showCode = !showCode }) {
                            Text(if (showCode) "Ocultar código manual" else "Usar código manual")
                        }
                        if (showCode) {
                            // Credential is neither persisted nor logged.
                            SelectionContainer { Text(host.code, style = MaterialTheme.typography.bodySmall) }
                            OutlinedButton(onClick = {
                                val clip = ClipData.newPlainText("Controle musical", host.code)
                                clip.description.extras = PersistableBundle().apply {
                                    putBoolean("android.content.extra.IS_SENSITIVE", true)
                                }
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                hostMessage = if (clipboard == null) "Área de transferência indisponível."
                                else { clipboard.setPrimaryClip(clip); "Código copiado. Compartilhe somente com o aparelho autorizado." }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Copiar código") }
                        }
                        OutlinedButton(onClick = { PlaybackService.disableRemote(); hostMessage = "Acesso revogado." },
                            modifier = Modifier.fillMaxWidth()) { Text("Desativar controle") }
                    } else Button(onClick = {
                        hostMessage = if (PlaybackService.enableRemote()) "" else "Abra o player e tente novamente."
                    }, enabled = !host.starting, modifier = Modifier.fillMaxWidth()) {
                        Text(if (host.starting) "Ativando…" else "Gerar QR Code")
                    }
                    if (host.message.isNotBlank()) Text(host.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    if (hostMessage.isNotBlank()) Text(hostMessage, style = MaterialTheme.typography.bodySmall)
                } else if (connected == null) {
                    Text("Leia o QR Code do celular que está reproduzindo a música.", style = MaterialTheme.typography.bodySmall)
                    if (scanning) {
                        RemoteMusicQrScanner(Modifier.fillMaxWidth().height(190.dp).background(Color.Black),
                            onPairing = { pairing -> stopScanner(); manual = false; send(pairing, "status") },
                            onInvalid = { message = "QR inválido. Use o QR de controle do ALStudio." },
                            onError = { stopScanner(); manual = true; message = "Não foi possível abrir a câmera. Use o código manual." })
                        TextButton(onClick = ::stopScanner) { Text("Fechar câmera") }
                    } else Button(onClick = ::startScanner, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.QrCodeScanner, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (busy) "Conectando…" else "Ler QR Code")
                    }
                    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (!scanning) {
                        TextButton(onClick = { manual = !manual }, enabled = !busy) {
                            Text(if (manual) "Ocultar código manual" else "Digitar ou colar código")
                        }
                        if (manual) {
                            OutlinedTextField(value = input, onValueChange = { input = it.take(100) },
                                label = { Text("Código de conexão") }, singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                            OutlinedButton(onClick = {
                                val target = RemoteMusicQr.pairingOrNull(input)
                                if (target == null) message = "Código inválido." else send(target, "status")
                            }, enabled = !busy && input.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Link, null); Spacer(Modifier.width(6.dp)); Text("Conectar")
                            }
                        }
                    }
                } else {
                    val reply = snapshot
                    val blocked = reply?.optBoolean("blocked") ?: true
                    val tracks = (reply?.optInt("count") ?: 0) > 0
                    val playing = reply?.optBoolean("playing") == true
                    Text("Conectado", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    Text(reply?.optString("title").orEmpty().ifBlank { "Nenhuma música na fila" }, style = MaterialTheme.typography.titleMedium)
                    Text(reply?.optString("artist").orEmpty(), style = MaterialTheme.typography.bodyMedium)
                    if (blocked) Text("Player ocupado com arquivos.", style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        IconButton(onClick = { connected?.let { send(it, "previous") } }, enabled = !busy && !blocked && reply?.optBoolean("previous") == true) { Icon(painterResource(R.drawable.ic_previous), "Música anterior") }
                        Button(onClick = { connected?.let { send(it, if (playing) "pause" else "play") } }, enabled = !busy && !blocked && tracks) { Icon(painterResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play), if (playing) "Pausar" else "Reproduzir") }
                        IconButton(onClick = { connected?.let { send(it, "next") } }, enabled = !busy && !blocked && reply?.optBoolean("next") == true) { Icon(painterResource(R.drawable.ic_next), "Próxima música") }
                    }
                    TextButton(onClick = { connected = null; snapshot = null; input = ""; message = "" }, enabled = !busy) { Text("Desconectar") }
                }
                if (!receiving && message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = ::dismiss) { Text("Fechar") } }
    )
}

@Composable
private fun RemotePairingQr(code: String) {
    val qr: ImageBitmap? = remember(code) {
        runCatching {
            val matrix = RemoteMusicQr.encode(code)
            val pixels = IntArray(matrix.width * matrix.height) { index ->
                if (matrix[index % matrix.width, index / matrix.width]) android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            }
            Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888).asImageBitmap()
        }.getOrNull()
    }
    if (qr == null) Text("Não foi possível gerar o QR. Use o código manual.", color = MaterialTheme.colorScheme.error)
    else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Image(qr, "QR Code privado de controle musical", Modifier.size(196.dp).background(Color.White))
    }
}
