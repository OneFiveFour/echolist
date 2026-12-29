package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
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
    Row(
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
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
    ElSidebar {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = EchoListTheme.dimensions.xxl),
            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxl)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = EchoListTheme.echoListColorScheme.taskColor.copy(alpha = 0.08f),
                shape = EchoListTheme.shapes.medium,
                border = BorderStroke(EchoListTheme.dimensions.borderWidth, EchoListTheme.echoListColorScheme.taskColor)
            ) {
                Row(
                    modifier = Modifier.padding(EchoListTheme.dimensions.m),
                    horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.s),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ElIconContainer(
                        accentColor = EchoListTheme.echoListColorScheme.taskColor,
                        modifier = Modifier.size(EchoListTheme.dimensions.iconSmall),
                        shape = EchoListTheme.shapes.small
                    ) {
                        Icon(
                            painter = painterResource(SharedRes.drawable.ic_tasks),
                            contentDescription = null,
                            modifier = Modifier.size(EchoListTheme.dimensions.l)
                        )
                    }
                    Column {
                        if (taskListTitle.isNotBlank()) {
                            Text(
                                text = taskListTitle,
                                style = EchoListTheme.typography.labelSmall,
                                color = EchoListTheme.materialColors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = mainTaskTitle,
                            style = EchoListTheme.typography.labelMedium,
                            color = EchoListTheme.materialColors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Column {
                Text(
                    text = stringResource(Res.string.settings_schedule),
                    modifier = Modifier.padding(bottom = EchoListTheme.dimensions.m),
                    style = EchoListTheme.typography.labelSmall,
                    color = EchoListTheme.materialColors.onSurfaceVariant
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = EchoListTheme.dimensions.m),
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(EchoListTheme.dimensions.l),
            tint = EchoListTheme.echoListColorScheme.taskColor
        )
        Column {
            Text(label, style = EchoListTheme.typography.labelSmall, color = EchoListTheme.materialColors.onSurfaceVariant)
            Text(value, style = EchoListTheme.typography.labelMedium, color = EchoListTheme.materialColors.onSurface)
        }
    }
    ElHorizontalDivider()
}

@Composable
internal fun ScheduleIcon(icon: ImageVector) {
    ElIconContainer(
        accentColor = EchoListTheme.echoListColorScheme.taskColor,
        modifier = Modifier.size(EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.xs)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(EchoListTheme.dimensions.xl))
    }
}
