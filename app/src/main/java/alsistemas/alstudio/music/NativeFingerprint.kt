package alsistemas.alstudio.music

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import java.nio.ByteOrder

internal object NativeFingerprint {
    val available: Boolean by lazy { try { System.loadLibrary("alstudio_fingerprint"); true } catch (_: LinkageError) { false } }
    external fun start(rate: Int, channels: Int): Long
    external fun feed(handle: Long, samples: ShortArray, count: Int): Boolean
    external fun finish(handle: Long): String?
    external fun close(handle: Long)
}
internal data class AcousticFingerprint(val value: String, val duration: Int)

/** Decode locally to PCM; the audio file is opened read-only and never transmitted. */
internal object AcousticDecoder {
    fun create(context: Context, song: Song, check: () -> Unit, progress: (Int) -> Unit): AcousticFingerprint {
        require(NativeFingerprint.available) { "Chromaprint indisponível nesta arquitetura" }
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var handle = 0L
        try {
            extractor.setDataSource(context, song.uri, null)
            val track = (0 until extractor.trackCount).firstOrNull { extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true }
                ?: error("Arquivo sem faixa de áudio")
            val input = extractor.getTrackFormat(track)
            val durationMs = if (input.containsKey(MediaFormat.KEY_DURATION)) input.getLong(MediaFormat.KEY_DURATION)/1000L else song.duration
            val duration = AcousticRules.seconds(durationMs.takeIf { it > 0 } ?: song.duration)
            extractor.selectTrack(track)
            input.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            val decoder = MediaCodec.createDecoderByType(requireNotNull(input.getString(MediaFormat.KEY_MIME)))
            codec = decoder
            decoder.configure(input, null, null, 0)
            decoder.start()
            var inputEnd = false; var outputEnd = false
            var rate = 0; var channels = 0; var frames = 0L
            var lastProgress = SystemClock.elapsedRealtime(); val started = lastProgress
            val info = MediaCodec.BufferInfo()
            val samples = ShortArray(8192)
            var peak = 0
            var lastReportedSecond = -1
            fun outputFormat(format: MediaFormat) {
                val r = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                val c = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val pcm = if(format.containsKey(MediaFormat.KEY_PCM_ENCODING)) format.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT
                require(r in 8000..192000 && c in 1..2 && pcm == AudioFormat.ENCODING_PCM_16BIT) { "Formato PCM não suportado (somente mono/estéreo de 16 bits)" }
                if(handle == 0L) { rate=r; channels=c; handle=NativeFingerprint.start(r,c); require(handle != 0L) { "Não foi possível iniciar Chromaprint" } }
                else require(rate==r && channels==c) { "Formato de áudio mudou durante a leitura" }
            }
            while(!outputEnd && (rate==0 || frames < rate.toLong()*AcousticRules.MAX_SECONDS)) {
                check()
                val now=SystemClock.elapsedRealtime()
                require(now-lastProgress < 15000 && now-started < 180000) { "Tempo limite de decodificação atingido" }
                if(!inputEnd) {
                    val index=decoder.dequeueInputBuffer(5000)
                    if(index>=0) {
                        val buffer=requireNotNull(decoder.getInputBuffer(index)); buffer.clear()
                        val size=extractor.readSampleData(buffer,0)
                        if(size<0) { decoder.queueInputBuffer(index,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM); inputEnd=true }
                        else { decoder.queueInputBuffer(index,0,size,extractor.sampleTime.coerceAtLeast(0),0); extractor.advance() }
                    }
                }
                val out=decoder.dequeueOutputBuffer(info,5000)
                if(out==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) outputFormat(decoder.outputFormat)
                else if(out>=0) try {
                    if(info.size>0 && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0) {
                        if(handle==0L) outputFormat(decoder.outputFormat)
                        val buffer=requireNotNull(decoder.getOutputBuffer(out)).duplicate().order(ByteOrder.nativeOrder())
                        buffer.limit(info.offset+info.size);buffer.position(info.offset)
                        val pcm=buffer.asShortBuffer()
                        var remaining=minOf(pcm.remaining()/channels.toLong(),rate.toLong()*AcousticRules.MAX_SECONDS-frames)*channels
                        while(remaining>0) {
                            check()
                            val n=minOf(remaining,samples.size.toLong()).toInt()/channels*channels
                            pcm.get(samples,0,n)
                            for(i in 0 until n) peak=maxOf(peak,kotlin.math.abs(samples[i].toInt()))
                            require(NativeFingerprint.feed(handle,samples,n)) { "Falha ao calcular impressão digital" }
                            frames+=n/channels; remaining-=n
                        }
                        lastProgress=SystemClock.elapsedRealtime()
                        val seconds=(frames/rate).toInt()
                        if(seconds!=lastReportedSecond) { lastReportedSecond=seconds; progress(seconds) }
                    }
                    outputEnd=(info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0
                } finally { decoder.releaseOutputBuffer(out,false) }
            }
            require(handle!=0L && frames>=rate.toLong()*AcousticRules.MIN_SECONDS && peak>32) { "Áudio curto ou silencioso demais para reconhecimento" }
            val value=NativeFingerprint.finish(handle).orEmpty()
            require(AcousticRules.validFingerprint(value)) { "Impressão digital insuficiente" }
            return AcousticFingerprint(value,duration)
        } finally {
            if(handle!=0L) NativeFingerprint.close(handle)
            codec?.let { runCatching { it.stop() }; runCatching { it.release() } }
            extractor.release()
        }
    }
}
