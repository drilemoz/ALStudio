package alsistemas.alstudio

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal object ClipLevelBalance {
    suspend fun analyze(context: Context, clips: List<Clip>): Map<Int, Float> {
        val measured = mutableMapOf<Int, Double>()
        for ((index, clip) in clips.withIndex()) {
            currentCoroutineContext().ensureActive()
            if (clip.isImage || clip.volume != 1f || clip.preDubVolume != null ||
                clip.voiceTone.safe().enabled || clip.durationMs < 250L) continue
            try {
                // Sample beginning, middle and end for longer sources; never decode unbounded media.
                val length = minOf(5_000L, clip.durationMs)
                val last = clip.endMs - length
                val starts = listOf(clip.startMs, clip.startMs + (last - clip.startMs) / 2, last).distinct()
                val levels = mutableListOf<Float>()
                for (start in starts) {
                    val window = ReferenceAudioActivity.Window(start, start + length)
                    val slice = ReferenceAudioProbe.Slice(Uri.parse(clip.uri), start, start + length, 0L)
                    levels += ReferenceAudioProbe.analyze(context, listOf(slice), window, start).levels
                }
                ClipLevelPolicy.activeRms(levels)?.let { measured[index] = it }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Unsupported or missing audio: preserve original gain. Source validation remains separate.
            }
        }
        return ClipLevelPolicy.projectGains(measured)
    }
}
