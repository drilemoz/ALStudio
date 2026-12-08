package alsistemas.alstudio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*

/** Google Play Services retains consent; the app never persists access tokens.
 * A silent caller must not launch the resolution returned by Google. */
internal object YouTubeAuthorizationCenter {
    val comments = listOf(ChannelCommentActionRules.SCOPE)
    val analytics = YouTubeAnalyticsClient.scopes
    val upload = ChannelUploadAuthorizationRules.scopes
    val all = (analytics + comments + upload).distinct()

    fun request(activity: Activity?, scopes: List<String>, onResult: (AuthorizationResult) -> Unit, onError: () -> Unit) {
        try {
            val host = activity ?: error("Activity indisponível")
            val request = AuthorizationRequest.builder().setRequestedScopes(scopes.map { Scope(it) }).build()
            Identity.getAuthorizationClient(host).authorize(request)
                .addOnSuccessListener { onResult(it) }
                .addOnFailureListener { onError() }
        } catch (_: Exception) { onError() }
    }
}

@Composable internal fun YouTubePermissionsDialog(channel: String, onDismiss: () -> Unit, required: List<String> = emptyList(), onAuthorized: () -> Unit = {}) {
    val context = LocalContext.current
    val activity = VisibleFrameCapture.findActivity(context)
    val auth = remember(context) { Identity.getAuthorizationClient(context) }
    val owner = remember(context) { YouTubeCommentActionsClient(YouTubeApiClient(context)) }
    val credentials = remember(context) { YouTubeCredentialStore(context) }
    val scope = rememberCoroutineScope()
    var active by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var granted by remember { mutableStateOf(emptySet<String>()) }
    var message by remember { mutableStateOf<String?>(null) }
    var hasKey by remember { mutableStateOf(false) }
    var requested by remember { mutableStateOf(YouTubeAuthorizationCenter.all) }
    var interactive by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { active = false } }
    fun fail(text: String) { if (active) { busy = false; message = text } }
    fun accept(result: AuthorizationResult) {
        if (!active) return
        val access = result.accessToken
        val permissions = result.grantedScopes.orEmpty().toSet()
        if (access.isNullOrBlank() || !permissions.containsAll(requested)) { fail("Nem todas as permissões solicitadas foram concedidas."); return }
        scope.launch {
            try {
                withContext(Dispatchers.IO) { owner.verifyOwner(channel, access) }
                ensureActive()
                if (active) {
                    granted = granted + permissions; busy = false; message = "Canal proprietário confirmado. Nenhuma publicação ou alteração realizada."
                    if (interactive && permissions.containsAll(required)) onAuthorized()
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { granted = emptySet(); fail("Não foi possível confirmar o canal proprietário. Confira a conta selecionada e a conexão.") }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) fail("Autorização cancelada.")
        else try { accept(auth.getAuthorizationResultFromIntent(result.data)) } catch (_: Exception) { fail("Não foi possível concluir a autorização Google.") }
    }
    fun authorize(scopes: List<String>, allowConsent: Boolean) {
        if (!active || busy) return
        busy = true; message = null; granted = granted - scopes.toSet(); requested = scopes; interactive = allowConsent
        YouTubeAuthorizationCenter.request(activity, scopes, onResult = { result ->
            if (active) {
                if (!result.hasResolution()) accept(result)
                else if (!allowConsent) fail("Permissões completas ainda não verificadas. Você pode autorizar todas ou somente a função desejada.")
                else {
                    val pending = result.pendingIntent
                    if (pending == null) fail("Autorização indisponível.")
                    else try { launcher.launch(IntentSenderRequest.Builder(pending.intentSender).build()) } catch (_: Exception) { fail("Não foi possível abrir o consentimento Google.") }
                }
            }
        }, onError = { fail("Confira conexão, Google Play Services e configuração OAuth Android.") })
    }
    LaunchedEffect(channel) {
        hasKey = withContext(Dispatchers.IO) { credentials.hasKey() }
        authorize(YouTubeAuthorizationCenter.all, false)
    }
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }
    StatsCompactDialog("Permissões do YouTube", onDismiss, busy, help = {
        Text("A chave Data API é configurada em Conexões de APIs. OAuth é concedido pelo Google e recuperado sem abrir consentimento quando possível. Cada publicação e moderação ainda exige confirmação. Os tokens não são gravados pelo ALStudio.")
        TextButton(onClick = { open("https://console.cloud.google.com/auth/clients") }) { Text("Cliente OAuth Android") }
        TextButton(onClick = { open("https://console.cloud.google.com/auth/scopes") }) { Text("Acesso a dados") }
        TextButton(onClick = { open("https://console.cloud.google.com/auth/audience") }) { Text("Usuários de teste") }
    }) {
        Text("YouTube Data API • " + if (hasKey) "Chave cadastrada" else "Chave pendente", style = MaterialTheme.typography.bodySmall)
        listOf("Analytics" to YouTubeAuthorizationCenter.analytics, "Responder e moderar" to YouTubeAuthorizationCenter.comments, "Enviar vídeos" to YouTubeAuthorizationCenter.upload).forEach { (label, scopes) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.titleSmall)
                    Text(if (granted.containsAll(scopes)) "Verificado nesta sessão" else "Não verificado", style = MaterialTheme.typography.labelSmall)
                }
                TextButton(onClick = { authorize(scopes, true) }, enabled = !busy && activity != null) { Text("Autorizar") }
            }
        }
        Button(onClick = { authorize(YouTubeAuthorizationCenter.all, true) }, enabled = !busy && activity != null, modifier = Modifier.fillMaxWidth()) { Text("Autorizar todas as funções") }
        TextButton(onClick = { authorize(YouTubeAuthorizationCenter.all, false) }, enabled = !busy && activity != null) { Text("Testar integração") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        HorizontalDivider()
        TextButton(onClick = { open("https://myaccount.google.com/connections") }, enabled = !busy) { Text("Gerenciar ou revogar acesso Google") }
    }
}
