package net.onefivefour.echolist.feature.tasksettings.ui.recurrence

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.DayOfWeek
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_repeat_on
import net.onefivefour.echolist.feature.tasksettings.resources.settings_weekdays
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WeekdayPicker(
    selectedDays: Set<DayOfWeek>,
    hasWideCard: Boolean,
    onDayToggled: (DayOfWeek) -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    val dayHeight = if (hasWideCard) dimensions.buttonMinHeight else dimensions.iconMedium
    val weekdays = stringArrayResource(Res.array.settings_weekdays)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.medium,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(dimensions.m),
            verticalArrangement = Arrangement.spacedBy(dimensions.s)
        ) {
            Text(
                text = stringResource(Res.string.settings_repeat_on),
                style = EchoListTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensions.xs)) {
                DayOfWeek.entries.forEach { day ->
                    val isSelected = day in selectedDays
                    val label = weekdays[day.ordinal]
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = EchoListTheme.shapes.small,
                        color = if (isSelected) taskColor else colors.surface,
                        border = if (isSelected) null else BorderStroke(dimensions.borderWidth, colors.outlineVariant)
                    ) {
                        Box(
                            modifier = Modifier.heightIn(min = dayHeight)
                                .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onDayToggled(day) })
                                .semantics { contentDescription = label },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label.take(1),
                                style = EchoListTheme.typography.labelSmall,
                                color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
