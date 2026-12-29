package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_daily
import net.onefivefour.echolist.feature.tasksettings.resources.settings_monthly
import net.onefivefour.echolist.feature.tasksettings.resources.settings_none
import net.onefivefour.echolist.feature.tasksettings.resources.settings_weekly
import net.onefivefour.echolist.feature.tasksettings.resources.settings_yearly
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceInterval
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun recurrenceIntervalLabel(interval: RecurrenceInterval): String = stringResource(
    when (interval) {
        RecurrenceInterval.Off -> Res.string.settings_none
        RecurrenceInterval.Daily -> Res.string.settings_daily
        RecurrenceInterval.Weekly -> Res.string.settings_weekly
        RecurrenceInterval.Monthly -> Res.string.settings_monthly
        RecurrenceInterval.Yearly -> Res.string.settings_yearly
    }
)

@Composable
internal fun RecurrenceIntervalPicker(
    selectedInterval: RecurrenceInterval,
    onIntervalSelected: (RecurrenceInterval) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(EchoListTheme.materialColors.surfaceVariant, EchoListTheme.shapes.medium)
            .padding(EchoListTheme.dimensions.xs)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecurrenceInterval.entries.forEach { interval ->
            val isSelected = interval == selectedInterval
            Box(
                modifier = Modifier.weight(1f)
                    .heightIn(min = EchoListTheme.dimensions.iconSmall)
                    .clip(EchoListTheme.shapes.small)
                    .then(if (isSelected) Modifier.background(EchoListTheme.echoListColorScheme.taskColor) else Modifier)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { if (!isSelected) onIntervalSelected(interval) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = recurrenceIntervalLabel(interval),
                    style = EchoListTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = when {
                        isSelected -> EchoListTheme.materialColors.onPrimary
                        else -> EchoListTheme.materialColors.onSurfaceVariant
                    }
                )
            }
        }
    }
}
