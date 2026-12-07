package alsistemas.alstudio

import java.util.UUID

internal object SubtitleManualSplit {
    data class Result(val first: SubtitleCue, val second: SubtitleCue, val estimated: Boolean)
    fun split(cue: SubtitleCue, boundary: Int): Result? {
        val words = SubtitleWordEffects.wordRanges(cue.text)
        val duration = cue.endMs - cue.startMs
        if (boundary !in 1 until words.size || duration < 2) return null
        val measured = SubtitleWordEffects.hasIndividualTimes(cue) &&
            cue.wordTimings.take(boundary).all { it.endMs <= cue.wordTimings[boundary].startMs }
        val cut = if (measured) cue.wordTimings[boundary].startMs else
            cue.startMs + (duration * (boundary.toDouble() / words.size)).toLong().coerceIn(1, duration - 1)
        if (cut <= cue.startMs || cut >= cue.endMs) return null
        val first = cue.copy(text = cue.text.substring(0, words[boundary - 1].last + 1).trim(), endMs = cut,
            wordTimings = if (measured) cue.wordTimings.take(boundary) else emptyList(),
            wordColors = cue.wordColors.filter { it.index in 0 until boundary })
        val second = cue.copy(id = UUID.randomUUID().toString(), text = cue.text.substring(words[boundary].first).trim(), startMs = cut,
            wordTimings = if (measured) cue.wordTimings.drop(boundary) else emptyList(),
            wordColors = cue.wordColors.filter { it.index in boundary until words.size }.map { it.copy(index = it.index - boundary) })
        return Result(first, second, !measured)
    }
}
