package alsistemas.uaicortes.music

import alsistemas.uaicortes.R

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
internal fun DuplicateCandidateCard(song: Song, entry: DuplicateQualityEntry?, preferred: Boolean, favorite: Boolean, canPlay: Boolean, onPlay: () -> Unit) {
    val audio = entry?.audio
    val size = if(song.size > 0) String.format(Locale.forLanguageTag("pt-BR"), "%.2f MB", song.size / 1_000_000.0) else "Tamanho desconhecido"
    val duration = if(song.duration > 0) String.format(Locale.ROOT, "%d:%02d.%03d", song.duration/60000, song.duration/1000%60, song.duration%1000) else "Duração desconhecida"
    val codec = audio?.let { DuplicateQualityRules.codecLabel(it.codec) } ?: "Codec não verificado"
    val bitrate = audio?.bitrate?.let { "${it/1000} kbps (informado)" } ?: "Bitrate indisponível"
    val rate = audio?.sampleRate?.let { "$it Hz" } ?: "Frequência indisponível"
    val channels = audio?.channels?.let { "$it canais" } ?: "Canais indisponíveis"
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                if(preferred) Text("Candidato preferencial para revisão",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.SemiBold,style=MaterialTheme.typography.labelMedium)
                if(favorite) Text("Nos favoritos",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelSmall)
                Text(song.original,fontWeight=FontWeight.SemiBold)
                Text("${song.artist} · ${song.album.ifBlank { "Sem álbum" }}",style=MaterialTheme.typography.bodySmall)
                Text("${song.original.substringAfterLast('.', "?").uppercase(Locale.ROOT)} · $codec · $bitrate",style=MaterialTheme.typography.bodySmall)
                Text("$rate · $channels",style=MaterialTheme.typography.labelMedium)
                Text("$duration · $size",style=MaterialTheme.typography.labelMedium)
                Text("Tags: ${entry?.tags?.let { "$it/6" } ?: "não avaliadas"} · Capa: ${when(entry?.cover){true->"presente";false->"ausente";null->"desconhecida"}}",style=MaterialTheme.typography.bodySmall)
                Text(song.uri.lastPathSegment.orEmpty(),style=MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick=onPlay,enabled=canPlay) { Icon(painterResource(R.drawable.ic_play),contentDescription="Reproduzir ${song.title}") }
        }
    }
}
