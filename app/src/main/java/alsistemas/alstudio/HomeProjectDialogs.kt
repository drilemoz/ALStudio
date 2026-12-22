package alsistemas.alstudio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** Diálogos da Home independentes da tela e do repositório de projetos. */
@Composable
internal fun CreateProjectNameDialog(name: String, onNameChange: (String)->Unit,
    onConfirm: ()->Unit, onCancel: ()->Unit,
    endingVideo: Boolean = false, endingLaugh: Boolean = false,
    onVideo: (Boolean) -> Unit = {}, onLaugh: (Boolean) -> Unit = {},
    onConfigureEnding: () -> Unit = {}, confirmLabel: String = "Escolher vídeos") {
    val context = LocalContext.current
    val ending = remember(context) { EndingDefaultsStore(context).load() }
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onCancel,
        shape = ALStudioShapes.dialog,
        icon = {
            Surface(color = colors.primaryContainer, shape = ALStudioShapes.card) {
                Icon(Icons.Default.AddCircle, null,
                    tint = colors.primary,
                    modifier = Modifier.padding(10.dp))
            }
        },
        title = {
            Text("Novo projeto", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { onNameChange(it.take(80)) },
                    label = { Text("Nome do projeto") },
                    placeholder = { Text("Meu vídeo") },
                    singleLine = true,
                    isError = !ProjectNaming.validTitle(name),
                    supportingText = if (!ProjectNaming.validTitle(name)) {
                        { Text("Digite um nome válido com até 80 caracteres.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Encerramento automático", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp))
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EndingChoice("Vídeo final", Icons.Default.Movie, endingVideo, ending.video.isNotBlank(),
                        Modifier.weight(1f).fillMaxHeight(), onVideo)
                    EndingChoice("Risadas", Icons.Default.Mood, endingLaugh, ending.laugh != null,
                        Modifier.weight(1f).fillMaxHeight(), onLaugh,
                        duration = if (ending.laugh == null) null else String.format(java.util.Locale("pt", "BR"), "%.2f s", ending.length / 1000.0))
                }
                TextButton(onClick = onConfigureEnding) {
                    Icon(Icons.Default.Settings, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp)); Text("Configurar encerramento")
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm,
                enabled = ProjectNaming.validTitle(name),
                shape = ALStudioShapes.button) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onCancel, shape = ALStudioShapes.button) { Text("Cancelar") } })
}


/** Renomeia somente o título. Nome, clipes e mídias são gravados pelo repositório. */
@Composable
internal fun RenameProjectDialog(currentTitle: String, name: String,
    onNameChange: (String) -> Unit, onConfirm: () -> Unit, onCancel: () -> Unit) {
    val normalized = ProjectNaming.title(name)
    AlertDialog(onDismissRequest = onCancel, shape = ALStudioShapes.dialog,
        title = { Text("Renomear projeto") },
        text = {
            OutlinedTextField(value = name, onValueChange = { onNameChange(it.take(80)) },
                modifier = Modifier.fillMaxWidth().testTag("rename_project_input"),
                label = { Text("Novo nome") }, singleLine = true,
                isError = !ProjectNaming.validTitle(name),
                supportingText = { Text("Até 80 caracteres. O conteúdo do projeto não será alterado.") })
        },
        confirmButton = {
            TextButton(onClick = onConfirm,
                enabled = ProjectNaming.validTitle(name) && normalized != currentTitle) {
                Text("Salvar nome")
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancelar") } })
}

@Composable
internal fun DeleteAllProjectsDialog(count: Int, onConfirm: ()->Unit, onCancel: ()->Unit) {
    AlertDialog(onDismissRequest=onCancel,
        icon={Icon(Icons.Default.DeleteSweep,null)},
        title={Text("Excluir todos os projetos?")},
        text={Text("Os $count projetos salvos serão excluídos, inclusive os que não aparecem nas edições recentes. Os vídeos originais e MP4s exportados serão mantidos. Não é possível desfazer.")},
        confirmButton={TextButton(onClick=onConfirm,enabled=count>0) {
            Text("Excluir $count projetos",color=MaterialTheme.colorScheme.error)
        }},
        dismissButton={TextButton(onClick=onCancel) {Text("Cancelar")}})
}

@Composable
private fun EndingChoice(label: String, icon: ImageVector, checked: Boolean, enabled: Boolean,
    modifier: Modifier, change: (Boolean) -> Unit, duration: String? = null) {
    val state = if (!enabled) "Não configurado" else if (checked) "Selecionado" else "Desativado"
    CompactIconTile(label, icon, modifier, detail = listOfNotNull(state, duration).joinToString(" · "),
        selected = checked && enabled, enabled = enabled) { change(!checked) }
}
