package net.onefivefour.echolist.feature.tasksettings.ui.recurrence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_decrease_value
import net.onefivefour.echolist.feature.tasksettings.resources.settings_increase_value
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NumberStepper(
    label: String,
    summary: String,
    value: Int?,
    onValueChanged: (Int?) -> Unit,
    errorMessage: String?,
    maximum: Int = Int.MAX_VALUE
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val borderColor = if (errorMessage == null) colors.outlineVariant else colors.error
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, borderColor)
    ) {
        Column(Modifier.padding(dimensions.m)) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = dimensions.iconMedium),
                horizontalArrangement = Arrangement.spacedBy(dimensions.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = EchoListTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    if (summary.isNotEmpty()) {
                        Text(summary, style = EchoListTheme.typography.titleSmall, color = colors.onSurface)
                    }
                }
                StepButton(
                    icon = Icons.Default.Remove,
                    contentDescription = stringResource(Res.string.settings_decrease_value, label),
                    isEnabled = value != null && value > 1,
                    onClick = { if (value != null && value > 1) onValueChanged((value - 1).coerceAtMost(maximum)) }
                )
                BasicTextField(
                    value = value?.toString().orEmpty(),
                    onValueChange = { input ->
                        when {
                            input.isEmpty() -> onValueChanged(null)
                            isEditableNumberInput(input) -> input.toIntOrNull()?.let(onValueChanged)
                        }
                    },
                    modifier = Modifier.width(dimensions.iconMedium).semantics {
                        contentDescription = label
                        if (errorMessage != null) error(errorMessage)
                    },
                    textStyle = EchoListTheme.typography.labelLarge.copy(
                        color = if (errorMessage == null) colors.onSurface else colors.error,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(colors.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                StepButton(
                    icon = Icons.Default.Add,
                    contentDescription = stringResource(Res.string.settings_increase_value, label),
                    isEnabled = value == null || value < maximum,
                    onClick = {
                        if (value == null || value < maximum) onValueChanged((value ?: 0).coerceAtLeast(0) + 1)
                    }
                )
            }
            if (errorMessage != null) {
                Text(errorMessage, style = EchoListTheme.typography.bodySmall, color = colors.error)
            }
        }
    }
}

@Composable
private fun StepButton(
    icon: ImageVector,
    contentDescription: String,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.size(dimensions.iconSmall),
        enabled = isEnabled,
        shape = EchoListTheme.shapes.small,
        border = BorderStroke(dimensions.borderWidth, if (isEnabled) colors.outlineVariant else colors.surfaceVariant),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
        contentPadding = PaddingValues()
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(dimensions.l))
    }
}
