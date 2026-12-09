package alsistemas.alstudio

import android.content.Context
import android.widget.Toast

/** Usa o cadastro atual, não o snapshot da miniatura. */
internal fun duplicateSavedProject(context: Context, session: EditorProjectViewModel, target: VideoProject) {
    try {
        session.duplicateSaved(target.id)
        Toast.makeText(context, "Projeto duplicado", Toast.LENGTH_SHORT).show()
    } catch (failure: Exception) {
        DiagnosticRecorder.exception("project_duplicate_failure", failure)
        Toast.makeText(context, "Não foi possível duplicar o projeto.", Toast.LENGTH_LONG).show()
    }
}
