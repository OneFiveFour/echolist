package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElSwitch(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    thumbContent: (@Composable () -> Unit)? = null
) {
    Switch(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = isEnabled,
        thumbContent = thumbContent,
        colors = SwitchDefaults.colors(
            checkedThumbColor = EchoListTheme.materialColors.surface,
            checkedTrackColor = EchoListTheme.echoListColorScheme.taskColor,
            uncheckedThumbColor = EchoListTheme.materialColors.surface,
            uncheckedTrackColor = EchoListTheme.materialColors.surfaceVariant,
            uncheckedBorderColor = EchoListTheme.materialColors.outlineVariant
        )
    )
}
