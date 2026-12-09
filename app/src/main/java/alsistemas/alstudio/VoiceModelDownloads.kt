package alsistemas.alstudio

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Process-wide coordinator: leaving a Compose page does not cancel a model download.
 * All public commands are called on Main. No Activity or project is retained. */
internal object VoiceModelDownloads {
    enum class Model(val label: String) { ENGINE("Motor auxiliar"), PT("Português"), EN("Inglês Sherpa") }
    data class State(val model: Model? = null, val active: Boolean = false, val status: String = "")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutable = MutableStateFlow(State())
    val state = mutable.asStateFlow()
    private var job: Job? = null

    fun start(context: Context, model: Model) {
        if (mutable.value.active) return
        val app = context.applicationContext
        mutable.value = State(model, true, "Preparando download…")
        val task = scope.launch(start = CoroutineStart.LAZY) {
            var result = "Download cancelado."
            try {
                val progress: suspend (String) -> Unit = { message ->
                    withContext(Dispatchers.Main.immediate) { mutable.value = State(model, true, message) }
                }
                when (model) {
                    Model.ENGINE -> PocketCompanionDownloads.download(app, PocketCompanionDownloads.Asset.APK, progress)
                    Model.PT -> PocketCompanionDownloads.download(app, PocketCompanionDownloads.Asset.PT, progress)
                    Model.EN -> PocketVoiceLocal.downloadOfficial(app, progress)
                }
                result = when (model) {
                    Model.ENGINE -> "APK verificado. Instale o motor na central."
                    Model.PT -> "ZIP verificado. Salve e importe no motor auxiliar."
                    Model.EN -> "Modelo inglês instalado. Faça o teste offline."
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { result = e.message ?: "Falha no download." }
            finally {
                job = null
                mutable.value = State(model, false, result)
            }
        }
        job = task
        task.start()
    }

    fun cancel() {
        val current = job ?: return
        mutable.value = mutable.value.copy(status = "Cancelando e limpando arquivos…")
        current.cancel()
    }
}
