package alsistemas.alstudio

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HOLD_DELAY_MS = 400L
private const val REPEAT_EVERY_MS = 100L

/** Botão de passo: um toque anda uma vez; segurar repete até soltar.
 * Um toque cancelado pela rolagem da tela não anda nada. */
@Composable
internal fun RepeatStepButton(label: String, description: String, enabled: Boolean,
    modifier: Modifier = Modifier, onStep: () -> Unit) {
    val step by rememberUpdatedState(onStep)
    Surface(shape = ALStudioShapes.card, color = MaterialTheme.colorScheme.surface,
        contentColor = if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f),
        modifier = modifier.height(52.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
                if (!enabled) disabled()
                onClick { if (enabled) step(); enabled }
            }
            .pointerInput(enabled) {
                if (enabled) detectTapGestures(onPress = {
                    var repeated = false
                    coroutineScope {
                        val repeat = launch {
                            delay(HOLD_DELAY_MS)
                            while (true) {
                                repeated = true
                                step()
                                delay(REPEAT_EVERY_MS)
                            }
                        }
                        val released = tryAwaitRelease()
                        repeat.cancel()
                        if (released && !repeated) step()
                    }
                })
            }) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 13.sp, lineHeight = 16.sp, textAlign = TextAlign.Center)
        }
    }
}
