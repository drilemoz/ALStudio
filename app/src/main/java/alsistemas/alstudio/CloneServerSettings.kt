package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation

/** Server address is shared; the authorization token never leaves the editor session. */
@Composable
internal fun CloneServerSettings(origin: String, onOrigin: (String) -> Unit,
    token: String? = null, onToken: (String) -> Unit = {}, enabled: Boolean = true) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("voice_clone_bridge_v1", 0) }
    var status by remember { mutableStateOf("") }
    Text("Configuração do servidor", style = MaterialTheme.typography.titleMedium)
    Text("Opcional. Apenas motores externos enviam texto e referência ao servidor HTTPS configurado. Não é necessário para o Pocket TTS.", style = MaterialTheme.typography.bodySmall)
    OutlinedTextField(origin, { onOrigin(it.take(200)); status = "" }, label = { Text("Servidor HTTPS") },
        modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = enabled)
    if (token != null) {
        OutlinedTextField(token, { onToken(it.take(256)) }, label = { Text("Token (somente nesta sessão)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = enabled,
            visualTransformation = PasswordVisualTransformation())
    } else Text("Informe o token na sessão de geração do editor. Ele não é armazenado.", style = MaterialTheme.typography.bodySmall)
    Button(onClick = {
        runCatching {
            val normalized = if (origin.isBlank()) "" else VoiceClonePolicy.checkEndpoint(origin)
            prefs.edit().putString("url", normalized).apply()
            onOrigin(normalized)
            status = if (normalized.isBlank()) "Endereço removido." else "Endereço salvo. Nenhuma conexão foi realizada."
        }.onFailure { status = it.message ?: "Endereço inválido." }
    }, enabled = enabled) { Text("Salvar endereço") }
    if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
    Text("Coqui XTTS-v2 possui restrições comerciais na licença do modelo. Confira as condições antes de monetizar. A voz clonada é uma aproximação.", style = MaterialTheme.typography.bodySmall)
}
