package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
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

    ElCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = dimensions.buttonMinHeight + dimensions.xl)
                    .padding(horizontal = dimensions.l, vertical = dimensions.m),
                horizontalArrangement = Arrangement.spacedBy(dimensions.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ElIconContainer(
                    accentColor = taskColor,
                    modifier = Modifier.size(dimensions.xxl)
                ) {
                    Text(number, style = EchoListTheme.typography.labelSmall)
                }
                SettingsLabelValue(
                    label = label.uppercase(),
                    value = value,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                action?.invoke()
            }
            ElHorizontalDivider()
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
