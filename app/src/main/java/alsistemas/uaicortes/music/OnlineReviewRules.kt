package alsistemas.uaicortes.music

import kotlin.math.abs

/** Local evidence points, not a probability or verification of audio identity. */
object OnlineReviewRules {
    enum class Group { ALL, PRIORITY, REVIEW, LOW, AMBIGUOUS, EMPTY, CHOSEN }
    data class Evidence(val label: String, val points: Int, val conflict: Boolean = false)
    data class Assessment(val points: Int, val evidence: List<Evidence>, val critical: Boolean) {
        val weak get() = critical || points < 50
        val label get() = when { critical -> "Divergência importante"; points >= 85 -> "Evidência forte"; points >= 50 -> "Evidência parcial"; else -> "Pouca evidência" }
    }
    private fun matches(a: String, b: String): Boolean {
        val x = OnlineRules.normalize(a); val y = OnlineRules.normalize(b)
        return x.isNotBlank() && x == y
    }
    private fun close(c: OnlineCandidate, duration: Long) = c.duration > 0 && duration > 0 && abs(c.duration-duration) <= 3000
    private fun track(value: String) = value.substringBefore('/').toIntOrNull()?.takeIf { it > 0 }
    fun assess(c: OnlineCandidate, old: TagPatch, duration: Long): Assessment {
        val items = mutableListOf<Evidence>()
        fun field(label: String, a: String, b: String, weight: Int, agree: Boolean = matches(a,b)) {
            items += when {
                a.isBlank() || b.isBlank() -> Evidence("$label: sem comparação",0)
                agree -> Evidence("$label: coincide",weight)
                else -> Evidence("$label: diverge",0,true)
            }
        }
        field("Título",old.title,c.title,30)
        field("Artista",old.artist,c.artist,25)
        field("Álbum",old.album,c.album,20)
        val delta = if(duration > 0 && c.duration > 0) abs(duration-c.duration) else null
        items += when {
            delta == null -> Evidence("Duração: sem comparação",0)
            delta <= 3000 -> Evidence("Duração: diferença de até 3 s",15)
            delta <= 10000 -> Evidence("Duração: diferença de até 10 s",5)
            else -> Evidence("Duração: diferença superior a 10 s",0,true)
        }
        field("Ano",old.year,c.year,5,old.year == c.year)
        field("Faixa",old.track,c.track,5,track(old.track) != null && track(old.track) == track(c.track))
        val critical = items[0].conflict || items[1].conflict || items[3].conflict
        return Assessment(items.sumOf { it.points },items,critical)
    }
    private fun plausible(c: OnlineCandidate, old: TagPatch, duration: Long) =
        OnlineRules.validId(c.releaseId) && matches(c.title,old.title) && matches(c.artist,old.artist) &&
            matches(c.album,old.album) && close(c,duration) &&
            (old.year.isBlank() || c.year.isBlank() || old.year == c.year) &&
            (old.track.isBlank() || c.track.isBlank() || (track(old.track) != null && track(old.track) == track(c.track)))
    private fun competing(candidates: List<OnlineCandidate>, old: TagPatch, duration: Long) =
        candidates.filter { plausible(it,old,duration) }.distinctBy { it.key }
    fun priority(candidates: List<OnlineCandidate>, old: TagPatch, duration: Long): OnlineCandidate? =
        competing(candidates,old,duration).singleOrNull()?.takeIf { it.score >= 90 }
    fun ranked(candidates: List<OnlineCandidate>, old: TagPatch, duration: Long): List<OnlineCandidate> {
        val best = priority(candidates,old,duration)
        return candidates.map { it to assess(it,old,duration) }.sortedWith(
            compareByDescending<Pair<OnlineCandidate,Assessment>> { it.first == best }
                .thenBy { it.second.critical }.thenByDescending { it.second.points }
                .thenBy { it.second.evidence.count { e -> e.conflict } }
                .thenByDescending { it.first.score }
                .thenBy { if(it.first.duration > 0 && duration > 0) abs(it.first.duration-duration) else Long.MAX_VALUE }
                .thenBy { it.first.key }
        ).map { it.first }.distinctBy { it.key }
    }
    fun group(candidates: List<OnlineCandidate>, old: TagPatch, duration: Long, editable: Boolean): Group = when {
        candidates.isEmpty() -> Group.EMPTY
        editable && priority(candidates,old,duration)!=null -> Group.PRIORITY
        competing(candidates,old,duration).size > 1 -> Group.AMBIGUOUS
        candidates.all { assess(it,old,duration).weak } -> Group.LOW
        else -> Group.REVIEW
    }
    fun editionLabel(type: String): String = when(type) {
        "Live" -> "Ao vivo"; "Compilation" -> "Coletânea"; "Remix" -> "Remix"; "Album" -> "Álbum"; "Single" -> "Single"; "EP" -> "EP"; else -> ""
    }
}
