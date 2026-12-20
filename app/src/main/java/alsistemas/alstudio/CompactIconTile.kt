package alsistemas.alstudio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Ação compacta ou seleção com estado semântico; todo o cartão é área de toque. */
@Composable
internal fun CompactIconTile(label: String, icon: ImageVector,
    modifier: Modifier = Modifier, detail: String? = null, selected: Boolean? = null,
    exclusive: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = when {
        selected == null -> Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        exclusive -> Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
        else -> Modifier.toggleable(value = selected, enabled = enabled, role = Role.Checkbox, onValueChange = { onClick() })
    }
    val foreground = if (!enabled) colors.onSurface.copy(alpha = .45f)
        else if (selected == true) colors.primary else colors.onSurfaceVariant
    Surface(modifier = modifier.heightIn(min = 64.dp), shape = ALStudioShapes.card,
        color = if (selected == true && enabled) colors.primaryContainer else colors.surfaceVariant.copy(alpha = .55f)) {
        Column(interaction.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 3.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
            Icon(icon, null, tint = if (enabled) colors.primary else foreground, modifier = Modifier.size(23.dp))
            Text(label, color = foreground, fontSize = 11.sp, textAlign = TextAlign.Center)
            detail?.let { Text(it, color = foreground, fontSize = 11.sp, textAlign = TextAlign.Center) }
        }
    }
}
