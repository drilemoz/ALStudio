package alsistemas.alstudio

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.os.Process
import androidx.documentfile.provider.DocumentFile
import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsPocketModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.util.UUID
import kotlin.coroutines.coroutineContext

/** One native inference or model install at a time; never contacts a server. */
internal object PocketVoiceLocal {
    private val mutex = Mutex()
    private val required = PocketModelArchive.required
    private val decoders = PocketModelArchive.decoders
    private const val MAX_MODEL = 512L * 1024 * 1024
    const val MODEL_PAGE = "https://k2-fsa.github.io/sherpa/onnx/tts/pocket.html"
    private fun root(context: Context) = File(context.filesDir, "pocket_tts_v1")
    private fun model(context: Context) = File(root(context), "model")
    fun supported() = Process.is64Bit()
    private fun complete(dir: File) = required.all { File(dir, it).let { f -> f.isFile && f.length() > 0 } } &&
        decoders.any { File(dir, it).let { f -> f.isFile && f.length() > 0 } }
    fun installed(context: Context) = complete(model(context))
    fun modelLabel(context: Context): String = if (!installed(context)) "Modelo local não instalado"
        else if (File(model(context), "official-en.txt").isFile) "Modelo oficial inglês (INT8) instalado"
        else "Modelo importado · idioma não verificado"

    suspend fun removeModel(context: Context) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val base = root(context)
            check(model(context).deleteRecursively() && File(base, "previous").deleteRecursively()) { "Não foi possível remover o modelo local." }
        }
    }

    suspend fun downloadOfficial(context: Context, progress: suspend (String) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(supported()) { "Requer Android de 64 bits." }
            val base = root(context)
            check(base.isDirectory || base.mkdirs())
            require(base.usableSpace >= 230L * 1024 * 1024) { "Libere pelo menos 230 MiB de armazenamento." }
            val stage = File(base, "stage-${UUID.randomUUID()}")
            check(stage.mkdir())
            try {
                PocketModelDownload.fetch(stage, progress)
                require(complete(stage)) { "Modelo incompleto." }
                File(stage, "official-en.txt").writeText(PocketModelDownload.REVISION)
                coroutineContext.ensureActive()
                commitModel(base, stage)
            } finally { stage.deleteRecursively() }
        }
    }

    private fun commitModel(base: File, stage: File) {
        val current = File(base, "model")
        val backup = File(base, "previous")
        if (backup.exists() && !current.exists()) check(backup.renameTo(current))
        if (backup.exists()) check(backup.deleteRecursively())
        if (current.exists()) check(current.renameTo(backup)) { "Não foi possível preservar modelo anterior." }
        if (!stage.renameTo(current)) {
            if (backup.exists()) backup.renameTo(current)
            error("Não foi possível instalar o modelo.")
        }
        backup.deleteRecursively()
    }

    private fun validateTokenizers(stage: File) {
        for (name in listOf("vocab.json", "token_scores.json")) {
            val file = File(stage, name)
            require(file.length() in 1..PocketModelArchive.MAX_JSON) { "Tokenizador acima do limite: $name." }
            val parser = org.json.JSONTokener(file.readText())
            val value = parser.nextValue()
            require((value is org.json.JSONObject && value.length() > 0 ||
                value is org.json.JSONArray && value.length() > 0) && parser.nextClean() == '\u0000') {
                "Tokenizador inválido: $name."
            }
        }
    }

    suspend fun installZip(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(supported()) { "Pocket TTS requer Android de 64 bits." }
            val base = root(context)
            check(base.isDirectory || base.mkdirs())
            val stage = File(base, "stage-${UUID.randomUUID()}")
            check(stage.mkdir())
            try {
                val jobContext = coroutineContext
                val input = context.contentResolver.openInputStream(uri) ?: error("Não foi possível abrir o ZIP.")
                input.use { PocketModelArchive.extract(it, stage) { jobContext.ensureActive() } }
                require(complete(stage)) { "Modelo incompleto." }
                validateTokenizers(stage)
                coroutineContext.ensureActive()
                commitModel(base, stage)
            } finally { stage.deleteRecursively() }
        }
    }

    suspend fun install(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(supported()) { "Pocket TTS experimental requer Android de 64 bits." }
            val source = DocumentFile.fromTreeUri(context, uri) ?: error("Pasta inválida.")
            val entries = source.listFiles().filter { it.isFile }.associateBy { it.name }
            val decoder = decoders.firstOrNull { entries.containsKey(it) }
                ?: error("Não encontrei decoder.int8.onnx ou decoder.onnx.")
            val names = required + decoder
            require(names.all { entries.containsKey(it) }) { "Selecione a pasta extraída que contém os sete arquivos Sherpa Pocket TTS." }
            val base = root(context)
            check(base.isDirectory || base.mkdirs()) { "Não foi possível criar a pasta de modelos." }
            val stage = File(base, "stage-${UUID.randomUUID()}")
            check(stage.mkdir())
            try {
                var total = 0L
                for (name in names) {
                    val doc = entries.getValue(name)
                    val input = context.contentResolver.openInputStream(doc.uri) ?: throw IOException("Não foi possível ler $name.")
                    input.use { stream -> File(stage, name).outputStream().use { out ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = stream.read(buffer)
                            if (n < 0) break
                            total += n
                            require(!name.endsWith(".json") || out.channel.position() + n <= PocketModelArchive.MAX_JSON) { "Tokenizador acima do limite: $name." }
                            require(total <= MAX_MODEL) { "Modelo acima de 512 MiB." }
                            out.write(buffer, 0, n)
                        }
                        out.fd.sync()
                    } }
                }
                require(complete(stage)) { "Modelo incompleto." }
                validateTokenizers(stage)
                coroutineContext.ensureActive()
                commitModel(base, stage)
            } finally { stage.deleteRecursively() }
        }
    }

    // Decode common WAV PCM16 locally, downmix stereo. Avoid native parser on arbitrary references.
    internal data class Reference(val samples: FloatArray, val rate: Int)
    internal fun readReference(file: File): Reference = RandomAccessFile(file, "r").use { f ->
        fun tag(): String = ByteArray(4).also { f.readFully(it) }.toString(Charsets.US_ASCII)
        fun u16() = java.lang.Short.reverseBytes(f.readShort()).toInt() and 0xffff
        fun u32() = java.lang.Integer.reverseBytes(f.readInt()).toLong() and 0xffffffffL
        require(f.length() in 44..VoiceClonePolicy.MAX_REFERENCE && tag() == "RIFF") { "WAV inválido." }
        u32(); require(tag() == "WAVE") { "WAV inválido." }
        var channels = 0; var rate = 0; var bits = 0; var format = 0; var start = -1L; var size = 0L
        while (f.filePointer + 8 <= f.length()) {
            val type = tag(); val length = u32(); val pos = f.filePointer
            require(length <= f.length() - pos) { "WAV truncado." }
            if (type == "fmt " && length >= 16) {
                format = u16(); channels = u16(); rate = u32().toInt(); u32(); u16(); bits = u16()
            } else if (type == "data" && start == -1L) { start = pos; size = length }
            f.seek(pos + length + (length % 2))
        }
        require(format == 1 && bits == 16 && channels in 1..2 && rate in 8000..48000 && start >= 0) {
            "Use WAV PCM de 16 bits, mono ou estéreo (8–48 kHz)."
        }
        require(size % (channels * 2) == 0L) { "WAV PCM incompleto." }
        val count = (size / (channels * 2)).toInt()
        require(count in (rate * 3)..(rate * 30)) { "Use referência de 3 a 30 segundos." }
        f.seek(start)
        val samples = FloatArray(count)
        // Bounded, frame-aligned reads avoid millions of individual RandomAccessFile calls.
        val frameBytes = channels * 2
        val buffer = ByteArray(16 * 1024)
        var frame = 0
        var hasSignal = false
        while (frame < count) {
            val frames = minOf(count - frame, buffer.size / frameBytes)
            f.readFully(buffer, 0, frames * frameBytes)
            var offset = 0
            repeat(frames) {
                var sum = 0
                repeat(channels) {
                    val value = ((buffer[offset].toInt() and 255) or
                        (buffer[offset + 1].toInt() shl 8)).toShort().toInt()
                    sum += value
                    offset += 2
                }
                val sample = sum / (32768f * channels)
                samples[frame++] = sample
                if (kotlin.math.abs(sample) > 0.001f) hasSignal = true
            }
        }
        require(hasSignal) { "Referência sem sinal de áudio." }
        Reference(samples, rate)
    }

    /** Android's low-memory signal includes native allocations; heap free alone is misleading. */
    internal fun requireMemory(context: Context) {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return
        val info = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(info)
        check(!info.lowMemory) { "Memória disponível baixa. Feche outros aplicativos e tente novamente." }
    }

    suspend fun synthesize(context: Context, profile: VoiceCloneProfile, text: String): File {
        var completed: File? = null
        try {
            return withContext(Dispatchers.IO) {
        mutex.withLock {
            require(supported()) { "Pocket TTS experimental requer Android de 64 bits." }
            require(profile.engine == VoiceClonePolicy.POCKET && text.isNotBlank() && text.length <= 400) { "Use até 400 caracteres por fala local." }
            val dir = model(context)
            require(complete(dir)) { "Importe um modelo Pocket TTS compatível primeiro." }
            requireMemory(context)
            val ref = readReference(VoiceCloneLibrary(context).reference(profile))
            val folder = File(context.filesDir, "voice_clone_outputs_v1")
            check(folder.isDirectory || folder.mkdirs())
            val output = File(folder, "pocket_${UUID.randomUUID()}.wav")
            fun path(name: String) = File(dir, name).absolutePath
            val pocket = OfflineTtsPocketModelConfig(lmFlow = path(required[0]), lmMain = path(required[1]),
                encoder = path(required[2]), decoder = path(decoders.first { File(dir, it).isFile }),
                textConditioner = path(required[3]), vocabJson = path(required[4]), tokenScoresJson = path(required[5]),
                voiceEmbeddingCacheCapacity = 1)
            val config = OfflineTtsConfig(model = OfflineTtsModelConfig(pocket = pocket, numThreads = 2, provider = "cpu"))
            val jobContext = coroutineContext
            try {
                val tts = OfflineTts(config = config)
                try {
                    val generated = tts.generateWithConfigAndCallback(text, GenerationConfig(referenceAudio = ref.samples,
                        referenceSampleRate = ref.rate, numSteps = 5)) { if (jobContext[kotlinx.coroutines.Job]?.isActive == false) 0 else 1 }
                    jobContext.ensureActive()
                    require(generated.samples.isNotEmpty() && generated.sampleRate in 8000..48000 &&
                        generated.samples.size.toLong() * 2 + 44 <= VoiceClonePolicy.MAX_OUTPUT) { "Áudio local inválido ou acima do limite." }
                    var hasSignal = false
                    for (sample in generated.samples) {
                        require(sample.isFinite()) { "O modelo retornou amostras inválidas." }
                        if (kotlin.math.abs(sample) > 0.001f) hasSignal = true
                    }
                    require(hasSignal) { "O modelo retornou áudio silencioso. Verifique a compatibilidade." }
                    check(generated.save(output.absolutePath) && output.length() > 44) { "Não foi possível salvar o WAV." }
                    PocketOutputWav.inspect(output, VoiceClonePolicy.MAX_OUTPUT) { jobContext.ensureActive() }
                    completed = output
                    output
                } finally { tts.free() }
            } catch (e: Throwable) {
                output.delete()
                if (e is LinkageError) throw IOException("Motor nativo Pocket TTS indisponível neste APK.", e)
                throw e
            }
        }
            }
        } catch (e: Throwable) {
            // Prompt cancellation when returning from IO must not orphan a completed WAV.
            completed?.delete()
            throw e
        }
    }
}
