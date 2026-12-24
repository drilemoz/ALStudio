package alsistemas.alstudio
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerId
import kotlin.math.abs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.os.Build
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Extraído da MainActivity na v0.1.53 para reutilização de componentes.

internal fun mediaName(context: android.content.Context, uri: Uri): String {
    val cursor = context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
    return cursor?.use { if (it.moveToFirst()) it.getString(0) else "Mídia" } ?: "Mídia"
}

@Composable
internal fun Heading(title: String, back: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null,
    backEnabled: Boolean = true, accessoryWidth: androidx.compose.ui.unit.Dp = 48.dp,
    accessory: @Composable (() -> Unit)? = null) {
    Box(modifier.fillMaxWidth().heightIn(min = 62.dp), contentAlignment = Alignment.Center) {
        IconButton(onClick = back, enabled = backEnabled, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.Default.ArrowBack, "Voltar")
        }
        // Margem igual nos dois lados mantém o título no centro mesmo com duas ações.
        Column(Modifier.fillMaxWidth().padding(horizontal = accessoryWidth), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            subtitle?.let { Text(it, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
        Row(Modifier.align(Alignment.CenterEnd).widthIn(min = 48.dp), horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically) { accessory?.invoke() }
    }
}

@Composable internal fun BlueButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, modifier.height(56.dp), enabled = enabled, shape = ALStudioShapes.card,
        colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text(label, fontWeight = FontWeight.SemiBold) }
}

@Composable internal fun ItemCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String,
                                enabled: Boolean = true, onClick: () -> Unit) {
    Surface(onClick = onClick, enabled = enabled, shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold); Text(subtitle,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Fonte visual compartilhada: Home e prévia de validação na tela Sobre. */
@Composable internal fun AppVersionLabel() {
    Text("Versão ${AppReleaseNotes.VERSION_NAME} (${AppReleaseNotes.VERSION_CODE})",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private data class HomeTool(val id: String, val label: String, val icon: ImageVector, val action: () -> Unit)

@Composable private fun HomeActionTile(tool: HomeTool, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Surface(onClick = tool.action, enabled = enabled, modifier = modifier.heightIn(min = 64.dp),
        shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(tool.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
            Spacer(Modifier.height(4.dp))
            Text(tool.label, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Uma linha de atalhos; Ver todas permanece acessível mesmo com a grade oculta. */
@Composable internal fun HomePrimaryActions(onCreate: () -> Unit,
    preview: Boolean = false, onVoiceHub: () -> Unit = {}, onEditAudio: () -> Unit = {}, onQuickAudio: () -> Unit = {},
    onQuickSplit: () -> Unit = {}, onNarrationMode: () -> Unit = {},
    onCompilation: () -> Unit = {}, onMusicLibrary: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("home_shortcuts", 0) }
    var order by remember(prefs) { mutableStateOf(HomeShortcutPolicy.order(prefs.getString("order", "").orEmpty().split(','))) }
    var hidden by remember(prefs) { mutableStateOf(HomeShortcutPolicy.hidden(prefs.getStringSet("hidden", emptySet()).orEmpty())) }
    var panel by rememberSaveable { mutableStateOf("") }
    var viewerUri by remember { mutableStateOf<Uri?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewerUri = uri
    }
    fun save(nextOrder: List<String>, nextHidden: Set<String>) {
        order = HomeShortcutPolicy.order(nextOrder)
        hidden = HomeShortcutPolicy.hidden(nextHidden)
        prefs.edit().putString("order", order.joinToString(",")).putStringSet("hidden", hidden.toSet()).apply()
    }
    val tools = listOf(
        HomeTool("audio", "Editar áudio", Icons.Default.ContentCut, onEditAudio),
        HomeTool("voices", "Vozes", Icons.Default.GraphicEq, onVoiceHub),
        HomeTool("video", "Dividir vídeo", Icons.Default.Movie, onQuickSplit),
        HomeTool("music", "Músicas", Icons.Default.LibraryMusic, onMusicLibrary))
    val byId = tools.associateBy { it.id }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Button(onClick = { panel = "create" }, enabled = !preview, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = ALStudioShapes.card, colors = ButtonDefaults.buttonColors(containerColor = Blue, contentColor = Color.White)) {
            Icon(Icons.Default.AddCircleOutline, null, Modifier.size(21.dp))
            Spacer(Modifier.width(8.dp)); Text("Novo projeto", fontWeight = FontWeight.SemiBold)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Ferramentas", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = { panel = "all" }, enabled = !preview) { Text("Ver todas") }
        }
        HomeShortcutPolicy.visible(order, hidden).takeIf { it.isNotEmpty() }?.let { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                line.forEach { id -> HomeActionTile(byId.getValue(id), Modifier.weight(1f), enabled = !preview) }
                repeat(4 - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    val catalogGroups = listOf(
        "Vídeo" to listOf(
            byId.getValue("video"),
            HomeTool("extract", "Extrair áudio", Icons.Default.AudioFile, onQuickAudio)),
        "Áudio e voz" to listOf(byId.getValue("audio"), byId.getValue("voices"), byId.getValue("music")),
        "Arquivos" to listOf(
            HomeTool("image_viewer", "Visualizar imagem", Icons.Default.Image) { imagePicker.launch(arrayOf("image/*")) },
            HomeTool("files", "Compartilhar arquivos", Icons.Default.Share) {
                context.startActivity(android.content.Intent(context, LocalFileShareActivity::class.java))
            }))
    val catalogDescriptions = mapOf(
        "video" to "Separar o vídeo em clipes",
        "extract" to "Salvar o áudio de um vídeo",
        "audio" to "Cortar, ajustar e exportar",
        "voices" to "Gerar áudio, clonar vozes e catálogo Gemini",
        "music" to "Músicas, playlists e organização",
        "image_viewer" to "Abrir uma imagem sem editar",
        "files" to "Enviar e receber arquivos por Wi-Fi")
    if (panel == "create") {
        HomeCreateProjectDialog(onDismiss = { panel = "" }, onVideo = { panel = ""; onCreate() },
            onCompilation = { panel = ""; onCompilation() }, onNarration = { panel = ""; onNarrationMode() })
    }
    // Estados restaurados das centrais antigas também abrem o catálogo unificado.
    if (panel == "all" || panel == "audio" || panel == "video") {
        val dismiss = { panel = "" }
        key(panel) { AlertDialog(onDismissRequest = dismiss, title = { Text("Todas as ferramentas") },
            text = {
                Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState())) {
                    catalogGroups.forEach { (category, entries) ->
                        Text(category, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp, bottom = 4.dp))
                        entries.forEach { tool ->
                            Row(Modifier.fillMaxWidth().clickable { tool.action() }.heightIn(min = 48.dp).padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Icon(tool.icon, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tool.label)
                                    catalogDescriptions[tool.id]?.let { description ->
                                        Text(description, style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Icon(Icons.Default.ChevronRight, null)
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    TextButton(onClick = { panel = "customize" }) {
                        Icon(Icons.Default.Tune, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Personalizar atalhos")
                    }
                }
            }, confirmButton = { TextButton(onClick = dismiss) { Text("Fechar") } }) }
    }
    viewerUri?.let { ImageViewerDialog(it, onClose = { viewerUri = null }) }
    if (panel == "customize") AlertDialog(onDismissRequest = { panel = "all" }, title = { Text("Personalizar atalhos") },
        text = {
            Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState())) {
                Text("Até quatro atalhos em uma linha. As ferramentas ocultas continuam em Ver todas. Alterações salvas automaticamente.", style = MaterialTheme.typography.bodySmall)
                order.forEachIndexed { index, id ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = id !in hidden, onCheckedChange = { checked ->
                            save(order, if (checked) hidden - id else hidden + id)
                        })
                        Text(byId.getValue(id).label, Modifier.weight(1f), maxLines = 2)
                        IconButton(onClick = { save(HomeShortcutPolicy.move(order, id, -1), hidden) }, enabled = index > 0) {
                            Icon(Icons.Default.KeyboardArrowUp, "Subir ${byId.getValue(id).label}")
                        }
                        IconButton(onClick = { save(HomeShortcutPolicy.move(order, id, 1), hidden) }, enabled = index < order.lastIndex) {
                            Icon(Icons.Default.KeyboardArrowDown, "Descer ${byId.getValue(id).label}")
                        }
                    }
                }
            }
        }, dismissButton = { TextButton(onClick = { save(HomeShortcutPolicy.defaults, emptySet()) }) { Text("Restaurar padrão") } },
        confirmButton = { TextButton(onClick = { panel = "all" }) { Text("Concluir") } })
}

@Composable internal fun MainHome(projects: List<VideoProject>, onCreate: () -> Unit,
    onOpen: (VideoProject)->Unit, onRename: (VideoProject)->Unit,
    onDelete: (VideoProject)->Unit, onDeleteAll: ()->Unit,
    onSettings: ()->Unit, onTab:(String)->Unit,
    onVoiceHub: () -> Unit = {}, onQuickSplit: () -> Unit = {},
    onQuickAudio: () -> Unit = {},
    onEditAudio: () -> Unit = {}, onMusicLibrary: () -> Unit = {},
    onCompilation: () -> Unit = {}, onNarrationMode: () -> Unit = {},
    onDuplicate: ((VideoProject) -> Unit)? = null) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Movie, null, tint = Blue, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("ALStudio", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                AppVersionLabel()
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) {
            item(key = "home_actions") {
            Column {
            Spacer(Modifier.height(8.dp))
            HomePrimaryActions(onCreate,
                onVoiceHub = onVoiceHub,
                onEditAudio = onEditAudio, onQuickAudio = onQuickAudio, onQuickSplit = onQuickSplit,
                onNarrationMode = onNarrationMode,
                onCompilation = onCompilation, onMusicLibrary = onMusicLibrary)
            VoiceDownloadStatus()
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Edições recentes", fontSize=19.sp, fontWeight=FontWeight.SemiBold)
                    Text("${projects.size} ${if (projects.size == 1) "projeto" else "projetos"}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (projects.isNotEmpty()) {
                    TextButton(onClick={ onTab("projects") }) { Text("Ver todos") }
                    var recentMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { recentMenu = true }) { Icon(Icons.Default.MoreVert, "Opções dos projetos") }
                        DropdownMenu(expanded = recentMenu, onDismissRequest = { recentMenu = false }) {
                            DropdownMenuItem(text = { Text("Excluir todos os projetos") }, onClick = { recentMenu = false; onDeleteAll() })
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            if (projects.isEmpty()) {
                Surface(shape = ALStudioShapes.card,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp))
                        Text("Nenhuma edição ainda. Comece em Novo projeto.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            }
            }
            items(projects, key = { "project_${it.id}" }) { p ->
                ProjectItem(p,onOpen,onRename,onDelete,onDuplicate)
            }
        }
        MainNav("home") { page -> if (page == "settings") onSettings() else onTab(page) }
    }
}

@Composable internal fun MainNav(active: String, onTab:(String)->Unit) {
    Row(Modifier.fillMaxWidth().navigationBarsPadding().height(72.dp)
        .background(MaterialTheme.colorScheme.surface), horizontalArrangement=Arrangement.SpaceEvenly) {
        listOf(Triple("home",Icons.Default.Home,"Início"),Triple("projects",Icons.Default.Folder,"Projetos"),
            Triple("statistics",Icons.Default.Insights,"Canais"),
            Triple("settings",Icons.Default.Settings,"Ajustes")).forEach { (page,icon,label) ->
            Column(Modifier.weight(1f).fillMaxHeight().clickable {onTab(page)},horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.Center) {
                Icon(icon,label,tint=if(active==page) Blue else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(label,fontSize=11.sp,maxLines=1,overflow=TextOverflow.Ellipsis,color=if(active==page) Blue else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable internal fun ProjectItem(p:VideoProject,onOpen:(VideoProject)->Unit,
    onRename:(VideoProject)->Unit,onDelete:(VideoProject)->Unit, onDuplicate: ((VideoProject) -> Unit)? = null){
    Row(Modifier.fillMaxWidth().clickable {onOpen(p)}.padding(vertical=6.dp), verticalAlignment=Alignment.CenterVertically) {
        val context = LocalContext.current
        val first = p.clips.firstOrNull()
        val thumbnail by produceState<ImageBitmap?>(null, first?.uri, first?.startMs, p.id) {
            value = withContext(Dispatchers.IO) {
                first?.let { clip -> runCatching {
                    if (clip.isImage) {
                        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(Uri.parse(clip.uri))?.use {
                            android.graphics.BitmapFactory.decodeStream(it, null, bounds)
                        }
                        var sample = 1
                        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 384) sample *= 2
                        context.contentResolver.openInputStream(Uri.parse(clip.uri))?.use {
                            android.graphics.BitmapFactory.decodeStream(it, null,
                                android.graphics.BitmapFactory.Options().apply { inSampleSize = sample })
                        }?.asImageBitmap()
                    } else {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(context, Uri.parse(clip.uri))
                        val frameTime = clip.startMs.coerceAtLeast(0L) * 1000L
                        val frame = if (Build.VERSION.SDK_INT >= 27)
                            retriever.getScaledFrameAtTime(frameTime,
                                MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 192, 128)
                        else retriever.getFrameAtTime(frameTime,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { original ->
                                val scaled = android.graphics.Bitmap.createScaledBitmap(original, 192, 128, true)
                                if (scaled != original) original.recycle()
                                scaled
                            }
                        frame?.asImageBitmap()
                    } finally { retriever.release() }
                    }
                }.getOrNull() }
            }
        }
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment=Alignment.Center) {
            if (thumbnail != null) Image(thumbnail!!, "Miniatura do projeto ${p.title}",
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(Icons.Default.Videocam,null,tint=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.title,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis)
            Text("Rascunho salvo · ${formatMs(p.durationMs)}",style=MaterialTheme.typography.bodySmall,
                color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
        var menu by remember(p.id) { mutableStateOf(false) }
        Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "Opções de ${p.title}") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Editar") }, onClick = { menu = false; onOpen(p) })
                DropdownMenuItem(text = { Text("Renomear") }, onClick = { menu = false; onRename(p) })
                if (onDuplicate != null) DropdownMenuItem(text = { Text("Duplicar") }, onClick = { menu = false; onDuplicate(p) })
                DropdownMenuItem(text = { Text("Excluir") }, onClick = { menu = false; onDelete(p) })
            }
        }
    }
    HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=0.45f))
}

@Composable internal fun ProjectsScreen(projects: List<VideoProject>,back:()->Unit,open:(VideoProject)->Unit,
    rename:(VideoProject)->Unit, delete:(VideoProject)->Unit, onTab:(String)->Unit, onDuplicate: ((VideoProject) -> Unit)? = null) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.weight(1f).padding(horizontal=18.dp)) {
            Heading("Projetos",back)
            if (projects.isEmpty()) Text("Nenhum projeto salvo.",modifier=Modifier.padding(24.dp))
            LazyColumn { items(projects,key={it.id}) { ProjectItem(it,open,rename,delete,onDuplicate) } }
        }
        MainNav("projects",onTab)
    }
}

@Composable private fun SettingsGroupHeading(label: String) {
    Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp))
}

@Composable internal fun SettingsScreen(back:()->Unit, onClick:(String)->Unit, onTab:(String)->Unit) {
    val context = LocalContext.current
    val pipDefaults = remember { PipDefaultsStore(context).load() }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())
            .padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Heading("Configurações",back)
        SettingsGroupHeading("Geral e aparência")
        ItemCard(Icons.Default.Tune,"Geral","Qualidade e armazenamento") {onClick("general")}
        ItemCard(Icons.Default.Palette,"Tela","Sistema, claro, escuro e AMOLED") {onClick("appearance")}
        SettingsGroupHeading("Modelos automáticos")
        var autoFrame by remember { mutableStateOf(AutoLastFrame.enabled(context)) }
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end=12.dp)) {
                Text("Salvar último quadro", style=MaterialTheme.typography.titleSmall)
                Text("Ao inserir um vídeo, salvar um PNG limpo em ${MediaOutputFolders.imageLabel}.",
                    style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked=autoFrame, onCheckedChange={ enabled ->
                AutoLastFrame.setEnabled(context,enabled)
                autoFrame=enabled
            }, modifier=Modifier.semantics { contentDescription="Salvar último quadro automaticamente" })
        }
        ItemCard(Icons.Default.Layers, "PiP padrão",
            (if (pipDefaults.automatic) "Automático · " else "") + "${pipDefaults.sizePercent}% · ${pipDefaults.positionLabel} · margem ${pipDefaults.marginPercent}%") { onClick("pip_defaults") }
        ItemCard(Icons.Default.Movie, "Encerramento padrão",
            "Vídeo final, duração e volume das risadas") { onClick("ending_defaults") }
        SettingsGroupHeading("Inteligência artificial")
        ItemCard(Icons.Default.RecordVoiceOver,"Reconhecimento de voz",
            "Instalar modelo offline de legendas em português") { onClick("speech_model") }
        ItemCard(Icons.Default.GraphicEq,"Vozes IA offline",
            "Modelos, biblioteca e laboratório de voz") { onClick("voice_studio") }
        ItemCard(Icons.Default.SettingsEthernet,"IA e voz",
            "Google Gemini, Amazon Polly e ElevenLabs") { onClick("api_center") }
        ItemCard(Icons.Default.AutoAwesome,"Google Gemini — API de IA",
            "Chave, vozes e narrações") { onClick("gemini_settings") }
        SettingsGroupHeading("Armazenamento e segurança")
        ItemCard(Icons.Default.Backup,"Salvamento e segurança",
            "Cópias automáticas, restauração e backup externo") { onClick("backup_settings") }
        SettingsGroupHeading("Sobre e diagnóstico")
        ItemCard(Icons.Default.BugReport,"Diagnóstico","Capturar erros e toques, exportar relatório") {onClick("diagnostics")}
        ItemCard(Icons.Default.Info,"Identificação do aplicativo","Pacote, SHA-1 e SHA-256") {onClick("app_identity")}
        ItemCard(Icons.Default.Info,"Sobre","Versão e informações do aplicativo") {onClick("about")}
        }
        MainNav("settings",onTab)
    }
}

@Composable internal fun GeneralScreen(store:ProjectStore,back:()->Unit) {
    var quality by remember { mutableIntStateOf(store.quality()) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal=20.dp)) {
        Heading("Geral",back)
        Text("Qualidade padrão",fontWeight=FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            listOf(720,1080).forEach { q ->
                OutlinedButton(onClick={quality=q;store.setQuality(q)},border=BorderStroke(2.dp,if(quality==q) Blue else MaterialTheme.colorScheme.outlineVariant), shape = ALStudioShapes.button) {
                    Text("${q}p",color=if(quality==q) Blue else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Text("Esta resolução é usada como seleção inicial na tela Exportar. " +
            "Você pode alterá-la para cada vídeo. O perfil Alta solicita 8 Mb/s em 720p " +
            "ou 18 Mb/s em 1080p; o valor obtido depende do codificador e da origem.",
            style=MaterialTheme.typography.bodySmall,
            color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp));Text("Os vídeos são salvos em Filmes/ALStudio Vídeos.", color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp)); Text("Novas mídias importadas são copiadas para o armazenamento privado do aplicativo. " +
            "Cópias de versões antigas podem continuar nas pastas públicas Filmes, Música e Imagens/ALStudio/Projetos. " +
            "Os vídeos exportados permanecem em Filmes/ALStudio Vídeos.",
            style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp)); Text("Essas cópias não substituem backup externo. Excluir o aplicativo pode remover dados privados; evite apagar as cópias em uso.",
            style=MaterialTheme.typography.bodySmall, color=MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp)); Text("A edição ocorre no aparelho, sem enviar arquivos para a internet.",
            color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable internal fun AppearanceScreen(current:String,set:(String)->Unit,back:()->Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal=20.dp)) {
        Heading("Tela",back)
        listOf("Sistema","Claro","Escuro","AMOLED").forEach { option ->
            Row(Modifier.fillMaxWidth().clickable {set(option)}.height(60.dp),verticalAlignment=Alignment.CenterVertically) {
                RadioButton(selected=current==option,onClick={set(option)})
                Spacer(Modifier.width(12.dp));Text(option)
            };HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable internal fun AboutScreen(back: () -> Unit, onUpdates: () -> Unit) {
    val context = LocalContext.current
    val repository = BuildConfig.GITHUB_RELEASE_REPOSITORY.takeIf {
        it.matches(Regex("[A-Za-z0-9_.-]{1,100}/[A-Za-z0-9_.-]{1,100}"))
    }
    val pix = "drilemoz@gmail.com"
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Heading("Sobre", back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(18.dp))
            Icon(Icons.Default.MovieCreation, null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(65.dp))
            Spacer(Modifier.height(12.dp))
            Text("ALStudio", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            AppVersionLabel()
            Spacer(Modifier.height(12.dp))
            Text("Editor de vídeos local para Android.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            OutlinedButton(onClick = onUpdates, shape = ALStudioShapes.button) {
                Icon(Icons.Default.SystemUpdate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Verificar atualizações")
            }
            Spacer(Modifier.height(22.dp))
            // Um único destaque em Sobre; histórico permanece exclusivamente em Novidades.
            ReleaseHighlights(AppReleaseNotes.forAbout())
            Spacer(Modifier.height(22.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(18.dp))
            Text("Desenvolvimento e apoio", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Surface(shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                Column(Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Desenvolvido por", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Adriedson Lemos", fontWeight = FontWeight.SemiBold)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Doação voluntária por Pix", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(pix, fontWeight = FontWeight.Medium)
                    OutlinedButton(onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Chave Pix", pix))
                        android.widget.Toast.makeText(context, "Chave Pix copiada", android.widget.Toast.LENGTH_SHORT).show()
                    }, shape = ALStudioShapes.button) {
                        Icon(Icons.Default.ContentCopy, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Copiar chave Pix")
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Código-fonte e versões", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (repository == null) {
                        Text("Link do GitHub indisponível nesta compilação.",
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("github.com/$repository", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/$repository"))
                            runCatching { context.startActivity(intent) }.onFailure {
                                android.widget.Toast.makeText(context, "Não foi possível abrir o GitHub.",
                                    android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }, shape = ALStudioShapes.button) {
                            Icon(Icons.Default.OpenInNew, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Abrir projeto no GitHub")
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

internal fun editorTapMonitor(screen: String, diagnosticsEnabled: Boolean): Modifier =
    if (diagnosticsEnabled) Modifier.pointerInput(screen) {
            val touches = mutableMapOf<PointerId, androidx.compose.ui.geometry.Offset>()
            val tolerance = viewConfiguration.touchSlop * 1.5f
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    event.changes.forEach { change ->
                        when {
                            !change.previousPressed && change.pressed -> touches[change.id] = change.position
                            change.previousPressed && !change.pressed -> {
                                val start = touches.remove(change.id)
                                if (start != null && abs(start.x - change.position.x) <= tolerance &&
                                    abs(start.y - change.position.y) <= tolerance) {
                                    DiagnosticRecorder.tap(screen, change.position.x, change.position.y,
                                        size.width, size.height)
                                }
                            }
                        }
                    }
                }
            }
        } else Modifier
