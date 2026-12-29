package net.onefivefour.echolist.feature.tasksettings.ui.composables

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

    ElCard(modifier = modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xl)
                    .padding(horizontal = EchoListTheme.dimensions.l, vertical = EchoListTheme.dimensions.m),
                horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ElIconContainer(
                    accentColor = EchoListTheme.echoListColorScheme.taskColor,
                    modifier = Modifier.size(EchoListTheme.dimensions.xxl)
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxs)) {
        Text(label, style = EchoListTheme.typography.labelSmall, color = EchoListTheme.materialColors.onSurfaceVariant)
        Text(value, style = EchoListTheme.typography.titleSmall, color = EchoListTheme.materialColors.onSurface)
    }
}
