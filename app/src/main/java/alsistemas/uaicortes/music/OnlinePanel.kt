package alsistemas.uaicortes.music

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

data class OnlineReview(val song: Song, val candidates: List<OnlineCandidate>)
private fun Song.oldTags() = onlineTags()
private fun durationText(ms: Long) = if(ms<=0) "Duração desconhecida" else "${ms/60000}:${(ms/1000%60).toString().padStart(2,'0')}"
private fun OnlineReview.id() = song.uri.toString()
private fun OnlineReview.priority() = if(song.supportsTagEditing()) OnlineReviewRules.priority(candidates,song.oldTags(),song.duration) else null

/** One draft for the latest batch; choices are references to saved candidates, not new metadata. */
@Composable fun OnlineReviewDialog(context: Context, batchId: String, rows: List<OnlineReview>, onDismiss: () -> Unit, canSave: Boolean = true, onSave: (List<Plan>) -> Unit) {
    val prefs = remember(context) { context.getSharedPreferences("online-review", Context.MODE_PRIVATE) }
    val saved = remember(batchId) { if(prefs.getString("batch", "") == batchId) runCatching { JSONObject(prefs.getString("choices", "{}").orEmpty()) }.getOrElse { JSONObject() } else JSONObject() }
    val choices = remember(batchId,rows) { mutableStateMapOf<String, OnlineCandidate>().apply {
        rows.forEach { r -> if(r.song.supportsTagEditing()) r.candidates.firstOrNull { it.key == saved.optString(r.id()) }?.let { put(r.id(),it) } }
    } }
    var missingOnly by remember(batchId) { mutableStateOf(if(prefs.getString("batch", "") == batchId) prefs.getBoolean("missingOnly",true) else true) }
    var covers by remember(batchId) { mutableStateOf(if(prefs.getString("batch", "") == batchId) prefs.getBoolean("covers",false) else false) }
    var error by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<List<Plan>?>(null) }
    var detail by rememberSaveable(batchId) { mutableStateOf<String?>(null) }
    var preferences by rememberSaveable(batchId) { mutableStateOf(false) }
    var filter by rememberSaveable(batchId) { mutableStateOf(OnlineReviewRules.Group.ALL.name) }
    var showAll by rememberSaveable(detail) { mutableStateOf(false) }
    val groups = remember(rows) { rows.groupBy { OnlineReviewRules.group(it.candidates,it.song.oldTags(),it.song.duration,it.song.supportsTagEditing()) } }
    val priorities = remember(rows) { rows.mapNotNull { r -> r.priority()?.let { r.id() to it } }.toMap() }
    val selectedRow = remember(rows,detail) { rows.firstOrNull { it.id()==detail } }
    val activeFilter = OnlineReviewRules.Group.entries.firstOrNull { it.name == filter } ?: OnlineReviewRules.Group.ALL
    val visible = when (activeFilter) {
        OnlineReviewRules.Group.ALL -> rows
        OnlineReviewRules.Group.CHOSEN -> rows.filter { choices.containsKey(it.id()) }
        else -> groups[activeFilter].orEmpty()
    }
    val listState = rememberLazyListState()
    fun persist() {
        val json = JSONObject(); choices.forEach { (id,c) -> json.put(id,c.key) }
        prefs.edit().putString("batch",batchId).putString("choices",json.toString()).putBoolean("missingOnly",missingOnly).putBoolean("covers",covers).apply()
    }
    fun back() { error=""; when { preview!=null -> preview=null; detail!=null -> detail=null; else -> { persist(); onDismiss() } } }
    fun makePreview() {
        try {
            val plans=rows.mapNotNull { r -> val s=r.song; val c=choices[r.id()] ?: return@mapNotNull null
                if(!s.supportsTagEditing()) return@mapNotNull null
                val patch=OnlineRules.suggested(c,s.oldTags(),missingOnly); patch.validate()
                val release=c.releaseId.takeIf { covers && s.hasCover==false && OnlineRules.validId(it) && (!missingOnly || s.album.isBlank() || OnlineRules.normalize(s.album)==OnlineRules.normalize(c.album)) }.orEmpty()
                if(patch.values().isEmpty() && release.isEmpty()) null else Plan(s,"","",s.original,patch,onlineRelease=release)
            }
            require(plans.isNotEmpty()) { "Nenhuma alteração aplicável. Confira os campos e as capas." }; preview=plans; error=""
        } catch(e:Exception) { error=e.message ?: "Dados inválidos" }
    }
    Dialog(onDismissRequest={back()}, properties=DialogProperties(usePlatformDefaultWidth=false,dismissOnClickOutside=false)) {
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    TextButton(onClick={back()}) { Text(if(preview!=null || detail!=null) "Voltar" else "Fechar") }
                    Column(Modifier.weight(1f)) {
                        Text(if(preview!=null) "Confirmar alterações" else "Identificação online",style=MaterialTheme.typography.titleLarge)
                        Text("${rows.size} músicas · ${choices.size} escolhidas",style=MaterialTheme.typography.labelMedium)
                    }
                }
                if(preview==null && selectedRow==null) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick={ priorities.forEach { (id,c) -> if(!choices.containsKey(id)) choices[id]=c }; persist() },enabled=priorities.isNotEmpty(),modifier=Modifier.weight(1f)) { Text("Selecionar prioritárias") }
                        TextButton(onClick={choices.clear();persist()},enabled=choices.isNotEmpty()) { Text("Limpar") }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        listOf(OnlineReviewRules.Group.ALL to "Todas ${rows.size}", OnlineReviewRules.Group.PRIORITY to "Prioritárias ${priorities.size}", OnlineReviewRules.Group.REVIEW to "Revisar ${groups[OnlineReviewRules.Group.REVIEW]?.size ?: 0}", OnlineReviewRules.Group.AMBIGUOUS to "Ambíguas ${groups[OnlineReviewRules.Group.AMBIGUOUS]?.size ?: 0}", OnlineReviewRules.Group.LOW to "Baixa evidência ${groups[OnlineReviewRules.Group.LOW]?.size ?: 0}", OnlineReviewRules.Group.EMPTY to "Sem resultado ${groups[OnlineReviewRules.Group.EMPTY]?.size ?: 0}", OnlineReviewRules.Group.CHOSEN to "Escolhidas ${choices.size}").forEach { (g,label) ->
                            FilterChip(selected=filter==g.name,onClick={filter=g.name},label={Text(label)})
                        }
                    }
                    TextButton(onClick={preferences=!preferences}) { Text(if(preferences) "Ocultar preferências" else "Preferências de correção") }
                    if(preferences) {
                        Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(missingOnly,{missingOnly=it;persist()}); Text("Preencher apenas campos vazios") }
                        Row(verticalAlignment=Alignment.CenterVertically) { Checkbox(covers,{covers=it;persist()}); Text("Buscar capas ausentes") }
                    }
                    if(visible.isEmpty()) Text("Nenhuma música neste filtro.",style=MaterialTheme.typography.bodyMedium)
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(),state=listState,verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        items(visible,key={it.id()}) { r ->
                            val chosen=choices[r.id()]; val priority=priorities[r.id()]
                            val group=remember(r) { OnlineReviewRules.group(r.candidates,r.song.oldTags(),r.song.duration,r.song.supportsTagEditing()) }
                            OutlinedCard(onClick={detail=r.id(); error=""}) {
                                Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                                    Text(r.song.title.ifBlank { r.song.original },style=MaterialTheme.typography.titleMedium)
                                    Text(listOf(r.song.artist,r.song.album).filter { it.isNotBlank() }.joinToString(" · "),style=MaterialTheme.typography.bodySmall)
                                    Text(when { chosen!=null -> "Escolhida: ${chosen.album.ifBlank { chosen.title }}"; r.candidates.isEmpty() -> "Sem resultado"; !r.song.supportsTagEditing() -> "Somente consulta · gravação incompatível"; priority!=null -> "Sugestão prioritária · ${priority.album}"; group==OnlineReviewRules.Group.AMBIGUOUS -> "${r.candidates.size} opções · edições ambíguas"; group==OnlineReviewRules.Group.LOW -> "${r.candidates.size} opções · baixa evidência"; else -> "${r.candidates.size} opções · revisar" },style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                } else if(preview==null && selectedRow!=null) {
                    val r=selectedRow; val s=r.song; val old=s.oldTags(); val chosen=choices[r.id()]
                    val ranked=remember(r) { OnlineReviewRules.ranked(r.candidates,old,s.duration) }
                    val best=priorities[r.id()]
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        item { OutlinedCard { Column(Modifier.padding(12.dp).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text("Informações na pesquisa",style=MaterialTheme.typography.labelMedium)
                            Text(s.original,style=MaterialTheme.typography.titleMedium)
                            listOf("Título" to old.title,"Artista" to old.artist,"Álbum" to old.album,"Ano" to old.year,"Faixa" to old.track,"Gênero" to old.genre).forEach { (k,v) -> Text("$k: ${v.ifBlank { "Ausente" }}",style=MaterialTheme.typography.bodySmall) }
                            Text(durationText(s.duration),style=MaterialTheme.typography.bodySmall)
                        } } }
                        item { Row(verticalAlignment=Alignment.CenterVertically) { Text("${ranked.size} correspondências",Modifier.weight(1f),style=MaterialTheme.typography.titleMedium); if(chosen!=null) TextButton(onClick={choices.remove(r.id());persist()}) { Text("Ignorar") } } }
                        if(ranked.isEmpty()) item { Text("Nenhuma sugestão salva. Tente pesquisar novamente por nome ou áudio na biblioteca.") }
                        items(if(showAll) ranked else (ranked.take(3)+listOfNotNull(chosen)).distinctBy { it.key },key={it.key}) { c ->
                            val active=chosen==c
                            val assessment=remember(c,old,s.duration) { OnlineReviewRules.assess(c,old,s.duration) }
                            Card(colors=CardDefaults.cardColors(containerColor=if(active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.Top) {
                                    RadioButton(selected=active,onClick={choices[r.id()]=c;persist()},enabled=s.supportsTagEditing())
                                    Column(Modifier.weight(1f).padding(top=8.dp,bottom=6.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                        if(c==best) Text("Sugestão prioritária",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelMedium)
                                        Text(c.album.ifBlank { "Edição não informada" },style=MaterialTheme.typography.titleMedium)
                                        if(OnlineRules.normalize(c.title)!=OnlineRules.normalize(old.title)||OnlineRules.normalize(c.artist)!=OnlineRules.normalize(old.artist)) Text("${c.title} · ${c.artist}",style=MaterialTheme.typography.bodySmall)
                                        Text(listOf(c.year,OnlineReviewRules.editionLabel(c.releaseType),c.track.takeIf { it.isNotBlank() }?.let { "Faixa $it" }.orEmpty(),durationText(c.duration)).filter { it.isNotBlank() }.joinToString(" · "),style=MaterialTheme.typography.bodySmall)
                                        Text("${if(c.source==AcousticRules.AUDIO) "AcoustID" else "MusicBrainz"}: ${c.score}/100 · pontuação do serviço",style=MaterialTheme.typography.labelSmall)
                                        Text("${assessment.points}/100 pontos locais · ${assessment.label}",style=MaterialTheme.typography.labelMedium,color=if(assessment.critical) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                                        assessment.evidence.filter { it.conflict || it.points > 0 }.forEach { e ->
                                            Text(e.label,style=MaterialTheme.typography.bodySmall,color=if(e.conflict) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if(assessment.evidence.any { it.points==0 && !it.conflict }) Text("Há campos sem comparação.",style=MaterialTheme.typography.bodySmall)
                                        if(active) {
                                            val patch=OnlineRules.suggested(c,old,missingOnly); val before=old.values().toMap()
                                            patch.values().forEach { (k,v) -> Text("$k: ${before[k].orEmpty().ifBlank { "Ausente" }} → $v",style=MaterialTheme.typography.bodySmall) }
                                            if(patch.values().isEmpty()) Text("Nenhuma mudança de tag com as preferências atuais.",style=MaterialTheme.typography.bodySmall)
                                        }
                                        if(OnlineRules.validId(c.releaseId)) OnlineCoverPreview(context,c.releaseId)
                                    }
                                }
                            }
                        }
                        if(ranked.size>3) item { TextButton(onClick={showAll=!showAll}) { Text(if(showAll) "Mostrar menos" else "Mostrar todas as ${ranked.size} opções") } }
                        item { Text("Pontos locais medem concordância com as tags existentes, não probabilidade de acerto. Campos ausentes não pontuam. Confira a edição antes de gravar.",style=MaterialTheme.typography.bodySmall) }
                    }
                } else {
                    val plans=requireNotNull(preview)
                    Text("${plans.size} músicas serão alteradas. Confira as diferenças antes de gravar.")
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        items(plans,key={it.song.uri.toString()}) { p -> OutlinedCard { Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                            Text(p.song.original,style=MaterialTheme.typography.titleMedium)
                            val old=p.song.oldTags().values().toMap()
                            p.tags?.values()?.forEach { (k,v)->Text("$k: ${old[k].orEmpty().ifBlank { "Ausente" }} → $v",style=MaterialTheme.typography.bodySmall) }
                            if(p.onlineRelease.isNotBlank()) Text("Buscar capa frontal da edição selecionada",style=MaterialTheme.typography.bodySmall)
                        } } }
                    }
                    if(!canSave) Text("Finalize ou cancele a fila de arquivos antes de gravar.",color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
                }
                if(error.isNotBlank()) Text(error,color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.bodySmall)
                if(preview==null && selectedRow!=null) OutlinedButton(onClick={detail=null;error=""},modifier=Modifier.fillMaxWidth()) { Text("Voltar à lista") }
                Button(enabled=if(preview==null) choices.isNotEmpty() else canSave,onClick={if(preview==null) makePreview() else onSave(requireNotNull(preview))},modifier=Modifier.fillMaxWidth()) { Text(if(preview==null) "Conferir e aplicar (${choices.size})" else "Gravar alterações") }
                Text("Nenhuma tag é alterada sem confirmação.",style=MaterialTheme.typography.labelSmall,modifier=Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable private fun OnlineCoverPreview(context: Context, release: String) {
    var image by remember(release) { mutableStateOf<Bitmap?>(null) }
    var status by remember(release) { mutableStateOf("") }
    var busy by remember(release) { mutableStateOf(false) }
    val scope=rememberCoroutineScope()
    if(image!=null) CoverTile(image,Modifier.size(70.dp))
    else TextButton(enabled=!busy,onClick={busy=true;status="";scope.launch {
        try { image=withContext(Dispatchers.IO) { OnlineMusic.cover(context,release)?.let(::coverThumbnail) }; if(image==null) status="Sem capa disponível" }
        catch(e:CancellationException) {throw e} catch(e:Exception) {status=e.message ?: "Falha ao buscar capa"} finally {busy=false}
    }}) {Text(if(busy) "Buscando…" else "Ver capa")}
    if(status.isNotBlank()) Text(status,style=MaterialTheme.typography.labelSmall)
}
