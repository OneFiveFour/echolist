package net.onefivefour.echolist.feature.tasksettings.ui.composables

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
    val dayHeight = if (hasWideCard) EchoListTheme.dimensions.buttonMinHeight else EchoListTheme.dimensions.iconMedium
    val weekdays = stringArrayResource(Res.array.settings_weekdays)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.medium,
        color = EchoListTheme.materialColors.surface,
        border = BorderStroke(EchoListTheme.dimensions.borderWidth, EchoListTheme.materialColors.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(EchoListTheme.dimensions.m),
            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s)
        ) {
            Text(
                text = stringResource(Res.string.settings_repeat_on),
                style = EchoListTheme.typography.labelSmall,
                color = EchoListTheme.materialColors.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)) {
                DayOfWeek.entries.forEach { day ->
                    val isSelected = day in selectedDays
                    val label = weekdays[day.ordinal]
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = EchoListTheme.shapes.small,
                        color = when {
                            isSelected -> EchoListTheme.echoListColorScheme.taskColor
                            else -> EchoListTheme.materialColors.surface
                        },
                        border = when {
                            isSelected -> null
                            else -> BorderStroke(EchoListTheme.dimensions.borderWidth, EchoListTheme.materialColors.outlineVariant)
                        }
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
                                color = when {
                                    isSelected -> EchoListTheme.materialColors.onPrimary
                                    else -> EchoListTheme.materialColors.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
