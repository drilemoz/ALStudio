package alsistemas.alstudio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable private fun AppIdentityContent() {
    val context = LocalContext.current
    var certificates by remember(context) { mutableStateOf<List<Pair<String, String>>?>(null) }
    LaunchedEffect(context) {
        certificates = withContext(Dispatchers.IO) {
            AppCertificateIdentity.currentSigners(context).map {
                AppFingerprint.hex(it, "SHA-1") to AppFingerprint.hex(it, "SHA-256")
            }
        }
    }
    StatsCopyValue("Pacote Android", context.packageName)
    HorizontalDivider()
    val values = certificates
    when {
        values == null -> Text("Verificando assinatura…")
        values.isEmpty() -> Text("Certificados indisponíveis nesta instalação.", color = MaterialTheme.colorScheme.error)
        else -> values.forEachIndexed { index, (sha1, sha256) ->
            if (values.size > 1) Text("Certificado atual ${index + 1}", style = MaterialTheme.typography.titleSmall)
            StatsCopyValue("SHA-1", sha1)
            HorizontalDivider()
            StatsCopyValue("SHA-256", sha256)
            HorizontalDivider()
        }
    }
    Text("Versão ${BuildConfig.VERSION_NAME} • Código ${BuildConfig.VERSION_CODE}", style = MaterialTheme.typography.bodySmall)
    Text("Os certificados correspondem ao APK instalado. Copie cada campo separadamente para configurar as restrições da API ou o cliente OAuth Android.", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://console.cloud.google.com/auth/clients"))) }
    }, modifier = Modifier.fillMaxWidth()) { Text("Abrir Google Cloud") }
}

@Composable internal fun AppIdentityScreen(back: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 12.dp)) {
        Heading("Identificação do aplicativo", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppIdentityContent()
        }
    }
}

@Composable internal fun AppIdentityDialog(onDismiss: () -> Unit) {
    StatsCompactDialog("Identificação do aplicativo", onDismiss) { AppIdentityContent() }
}
