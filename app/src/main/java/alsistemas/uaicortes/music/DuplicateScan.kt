package alsistemas.uaicortes.music

import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.CancellationException

data class DuplicateReport(val groups: List<DuplicateGroup>, val readFailures: Int, val mp3Unavailable: Int, val quality: Map<String, DuplicateQualityEntry>, val technicalFailures: Int)
suspend fun findDuplicates(context: Context, library: Library, songs: List<Song>, progress: suspend (Int, Int, String) -> Unit): DuplicateReport {
    val job = currentCoroutineContext()
    val check = { job.ensureActive() }
    val repeatedSizes = songs.groupingBy { it.size }.eachCount()
    val unknownSize = songs.any { it.size <= 0 }
    var failures = 0; var unsupported = 0
    val entries = songs.mapIndexed { i, s ->
        check()
        val exact = if (unknownSize || (repeatedSizes[s.size] ?: 0) > 1) try { library.sha(s.uri, check) } catch (e: CancellationException) { throw e } catch (e: Exception) { failures++; library.log("Duplicatas: ${s.original} — leitura integral falhou: ${e.message}"); null } else null
        val mp3 = if (s.original.endsWith(".mp3", true) || s.mime.equals("audio/mpeg", true)) try {
            requireNotNull(context.contentResolver.openInputStream(s.uri)).use { DuplicateRules.mp3Hash(it, check) }
        } catch (e: CancellationException) { throw e } catch (e: Exception) { unsupported++; library.log("Duplicatas: ${s.original} — comparação sem ID3 indisponível: ${e.message}"); null } else null
        progress(i + 1, songs.size, "Comparando arquivos…")
        DuplicateEntry(s.uri.toString(), if (s.titleMissing) "" else s.title, if (s.artistMissing) "" else s.artist, s.duration, exact, mp3)
    }
    val groups = DuplicateRules.groups(entries)
    library.log("Duplicatas: ${groups.size} grupos; $failures falhas de leitura integral; $unsupported MP3 não comparados sem ID3")
    val candidates = groups.flatMap { it.ids }.toHashSet()
    val technical = songs.distinctBy { it.uri }.filter { it.uri.toString() in candidates }
    var technicalFailures = 0
    val quality = technical.mapIndexed { i, song ->
        check()
        val profile = try { readDuplicateAudio(context, song) }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { library.log("Duplicatas: ${song.original} — dados técnicos indisponíveis: ${e.message}"); null }
        if (profile == null) technicalFailures++
        val id = song.uri.toString()
        val tags = DuplicateQualityRules.tagCount(if(song.titleMissing) "" else song.title,
            if(song.artistMissing) "" else song.artist, song.album, song.year, song.genre, song.track)
        progress(i + 1, technical.size, "Comparando dados técnicos…")
        id to DuplicateQualityEntry(id, song.album, song.year, song.duration, song.size, tags, song.hasCover, profile)
    }.toMap()
    check()
    return DuplicateReport(groups, failures, unsupported, quality, technicalFailures)
}
