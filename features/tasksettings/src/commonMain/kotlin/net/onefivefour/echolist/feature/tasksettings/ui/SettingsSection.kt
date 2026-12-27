package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
internal fun SettingsSection(
    number: String,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val taskColor = EchoListTheme.echoListColorScheme.taskColor

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = dimensions.buttonMinHeight + dimensions.xl)
                    .padding(horizontal = dimensions.l, vertical = dimensions.m),
                horizontalArrangement = Arrangement.spacedBy(dimensions.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(dimensions.xxl)
                        .background(taskColor.copy(alpha = 0.13f), EchoListTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Text(number, style = EchoListTheme.typography.labelSmall, color = taskColor)
                }
                SettingsLabelValue(
                    label = label.uppercase(),
                    value = value,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                action?.invoke()
            }
            HorizontalDivider(thickness = dimensions.borderWidth, color = colors.outlineVariant)
            content()
        }
    }
}

@Composable
internal fun SettingsLabelValue(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = EchoListTheme.materialColors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxs)) {
        Text(label, style = EchoListTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        Text(value, style = EchoListTheme.typography.titleSmall, color = colors.onSurface)
    }
}
