package alsistemas.alstudio

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Same local validation for the picker and the completed MediaStore export. */
internal data class ChannelUploadSource(val uri: Uri, val name: String, val size: Long, val mime: String)
internal fun readChannelUploadSource(resolver: ContentResolver, uri: Uri): ChannelUploadSource {
    require(uri.scheme == "content")
    val mime = resolver.getType(uri).orEmpty()
    val size = resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
    require(ChannelVideoUploadRules.validMime(mime) && ChannelVideoUploadRules.validSize(size))
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Vídeo selecionado"
    return ChannelUploadSource(uri, name.take(200), size, mime)
}

/** Only a manual handoff; no credentials, network requests or upload here. */
@Composable internal fun ExportChannelPublicationDialog(uri: Uri, projectTitle: String, exportName: String,
    draft: VideoPublicationDraft, onAttempted: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { StatisticsStore(context) }
    val scope = rememberCoroutineScope()
    var brands by remember { mutableStateOf<List<StatsBrand>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var checking by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var destination by remember { mutableStateOf<ExportChannelDestination?>(null) }
    var facebookDestination by remember { mutableStateOf<FacebookExportDestination?>(null) }
    var source by remember { mutableStateOf<ChannelUploadSource?>(null) }
    LaunchedEffect(store) {
        try { brands = withContext(Dispatchers.IO) { store.loadBrands() } }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = "Não foi possível carregar as contas de Canais." }
        finally { loading = false }
    }
    val accounts = remember(brands) { ExportChannelHandoffRules.destinations(brands) }
    val facebookAccounts = remember(brands) { ExportChannelHandoffRules.facebookDestinations(brands) }
    val selectedFacebook = facebookDestination
    val selected = destination
    val file = source
    if (selectedFacebook != null && file != null) {
        key(selectedFacebook.accountId, selectedFacebook.profile.url) {
            FacebookReelPublicationDialog(selectedFacebook.accountId, selectedFacebook.profile, initialSource = file,
                initialTitle = ExportChannelHandoffRules.title(projectTitle, exportName), initialDescription = draft.description,
                initialHashtags = draft.hashtags, onAttempted = onAttempted, onDismiss = onDismiss)
        }
    } else if (selected != null && file != null) {
        key(selected.accountId, selected.channelId) {
            YouTubeUploadAuthorizationDialog(selected.channelId, selected.profileName, true,
                initialSource = file,
                initialTitle = ExportChannelHandoffRules.title(projectTitle, exportName),
                initialDescription = draft.description, initialHashtags = draft.hashtags, queueAccount = selected.accountId,
                onAttempted = onAttempted, onDismiss = onDismiss)
        }
    } else StatsCompactDialog("Publicar em Canais", onDismiss, loading || checking) {
        Text("Escolha a conta de destino para este vídeo exportado. Nenhum envio é iniciado aqui.")
        Text(exportName, style = MaterialTheme.typography.titleSmall)
        if (loading || checking) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!loading && accounts.isEmpty() && facebookAccounts.isEmpty() && error == null) {
            Text("Nenhuma conta compatível cadastrada. Conclua ou volte ao editor e configure uma conta em Canais → engrenagem. Você pode enviar este arquivo pela galeria depois.")
        }
        accounts.forEach { account ->
            StatsActionRow(account.profileName, "${account.brandName} • YouTube • ${account.channelId}", enabled = !checking && !loading) {
                checking = true; error = null
                scope.launch {
                    try {
                        val validated = withContext(Dispatchers.IO) {
                            check(account in ExportChannelHandoffRules.destinations(store.loadBrands()))
                            readChannelUploadSource(context.contentResolver, uri)
                        }
                        source = validated; destination = account
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { error = "Conta alterada ou vídeo indisponível. Confira o arquivo na galeria e o vínculo em Canais." }
                    finally { checking = false }
                }
            }
        }
        facebookAccounts.forEach { account ->
            StatsActionRow(account.profile.name, "${account.brandName} • Facebook • Reel experimental", enabled = !checking && !loading) {
                checking = true; error = null
                scope.launch {
                    try {
                        val validated = withContext(Dispatchers.IO) {
                            check(account in ExportChannelHandoffRules.facebookDestinations(store.loadBrands()))
                            readChannelUploadSource(context.contentResolver, uri)
                        }
                        source = validated; facebookDestination = account
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) { error = "Conta alterada ou vídeo indisponível." }
                    finally { checking = false }
                }
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("A publicação exige autorização da plataforma, revisão e confirmação. Reels Facebook dependem da aprovação e permissões Meta.", style = MaterialTheme.typography.bodySmall)
    }
}
