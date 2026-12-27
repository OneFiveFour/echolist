package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import net.onefivefour.echolist.core.designsystem.resources.Res as SharedRes
import net.onefivefour.echolist.core.designsystem.resources.ic_tasks
import net.onefivefour.echolist.core.designsystem.ui.components.ElSidebar
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_due
import net.onefivefour.echolist.feature.tasksettings.resources.settings_off
import net.onefivefour.echolist.feature.tasksettings.resources.settings_on
import net.onefivefour.echolist.feature.tasksettings.resources.settings_reminder
import net.onefivefour.echolist.feature.tasksettings.resources.settings_repeats
import net.onefivefour.echolist.feature.tasksettings.resources.settings_schedule
import net.onefivefour.echolist.feature.tasksettings.resources.settings_scheduling
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SchedulingContext(mainTaskTitle: String) {
    val dimensions = EchoListTheme.dimensions
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ScheduleIcon(Icons.Outlined.CalendarToday)
        SettingsLabelValue(stringResource(Res.string.settings_scheduling), mainTaskTitle)
    }
}

@Composable
internal fun SettingsSidebar(
    taskListTitle: String,
    mainTaskTitle: String,
    dueDateLabel: String,
    recurrenceLabel: String,
    isReminderOn: Boolean
) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    ElSidebar {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = dimensions.xxl),
            verticalArrangement = Arrangement.spacedBy(dimensions.xxl)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = taskColor.copy(alpha = 0.08f),
                shape = EchoListTheme.shapes.medium,
                border = BorderStroke(dimensions.borderWidth, taskColor)
            ) {
                Row(
                    modifier = Modifier.padding(dimensions.m),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.s),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(dimensions.iconSmall)
                            .background(taskColor.copy(alpha = 0.13f), EchoListTheme.shapes.small),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(SharedRes.drawable.ic_tasks),
                            contentDescription = null,
                            modifier = Modifier.size(dimensions.l),
                            tint = taskColor
                        )
                    }
                    Column {
                        if (taskListTitle.isNotBlank()) {
                            Text(
                                text = taskListTitle,
                                style = EchoListTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = mainTaskTitle,
                            style = EchoListTheme.typography.labelMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Column {
                Text(
                    text = stringResource(Res.string.settings_schedule),
                    modifier = Modifier.padding(bottom = dimensions.m),
                    style = EchoListTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                ScheduleStatus(Icons.Outlined.CalendarToday, stringResource(Res.string.settings_due), dueDateLabel)
                ScheduleStatus(Icons.Outlined.Repeat, stringResource(Res.string.settings_repeats), recurrenceLabel)
                ScheduleStatus(
                    icon = Icons.Outlined.Notifications,
                    label = stringResource(Res.string.settings_reminder),
                    value = stringResource(if (isReminderOn) Res.string.settings_on else Res.string.settings_off)
                )
            }
        }
    }
}

@Composable
private fun ScheduleStatus(icon: ImageVector, label: String, value: String) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = dimensions.m),
        horizontalArrangement = Arrangement.spacedBy(dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(dimensions.l),
            tint = EchoListTheme.echoListColorScheme.taskColor
        )
        Column {
            Text(label, style = EchoListTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            Text(value, style = EchoListTheme.typography.labelMedium, color = colors.onSurface)
        }
    }
    HorizontalDivider(thickness = dimensions.borderWidth, color = colors.outlineVariant)
}

@Composable
internal fun ScheduleIcon(icon: ImageVector) {
    val dimensions = EchoListTheme.dimensions
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    Box(
        modifier = Modifier.size(dimensions.iconMedium + dimensions.xs)
            .background(taskColor.copy(alpha = 0.13f), EchoListTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(dimensions.xl), tint = taskColor)
    }
}
