package net.onefivefour.echolist.feature.reminderssummary.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import net.onefivefour.echolist.core.designsystem.resources.Res as DesignRes
import net.onefivefour.echolist.core.designsystem.resources.ic_folder
import net.onefivefour.echolist.core.designsystem.resources.ic_remind
import net.onefivefour.echolist.core.designsystem.resources.ic_tasks
import net.onefivefour.echolist.core.designsystem.ui.components.DueDateTagForDate
import net.onefivefour.echolist.core.designsystem.ui.components.DueDateTagUrgency
import net.onefivefour.echolist.core.designsystem.ui.components.ElPill
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.tasks.domain.model.UpcomingMainTask
import net.onefivefour.echolist.feature.reminderssummary.resources.Res
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_enabled_count
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_group_count
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_hint
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_muted_count
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_off
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_on
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_untitled_list
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReminderCounts(enabledCount: Int, mutedCount: Int, isDesktop: Boolean) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    ReminderCard {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = dimensions.buttonMinHeight + dimensions.xl + dimensions.xxs)
                .padding(horizontal = dimensions.l, vertical = dimensions.m),
            horizontalArrangement = Arrangement.spacedBy(dimensions.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReminderIcon(DesignRes.drawable.ic_remind, Modifier.size(dimensions.iconMedium))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.xxs)
            ) {
                Text(
                    text = pluralStringResource(
                        Res.plurals.reminders_summary_enabled_count,
                        enabledCount,
                        enabledCount
                    ),
                    style = EchoListTheme.typography.titleSmall,
                    color = colors.onSurface
                )
                if (isDesktop) {
                    Text(
                        text = stringResource(Res.string.reminders_summary_hint),
                        style = EchoListTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            ElPill(background = colors.surfaceVariant) {
                Text(
                    text = stringResource(Res.string.reminders_summary_muted_count, mutedCount),
                    style = EchoListTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
internal fun ReminderGroup(
    tasks: List<UpcomingMainTask>,
    today: LocalDate,
    isDesktop: Boolean,
    enabledTaskIds: Set<String>,
    currentlyChangingTaskIds: Set<String>,
    onToggle: (String, Boolean) -> Unit
) {
    val dimensions = EchoListTheme.dimensions

    Column(verticalArrangement = Arrangement.spacedBy(dimensions.m)) {
        ReminderGroupHeading(task = tasks.first(), taskCount = tasks.size, isDesktop = isDesktop)
        ReminderCard {
            Column {
                tasks.forEachIndexed { index, task ->
                    if (index > 0) {
                        HorizontalDivider(
                            thickness = dimensions.borderWidth,
                            color = EchoListTheme.materialColors.outlineVariant
                        )
                    }
                    ReminderTaskRow(
                        task = task,
                        today = today,
                        isDesktop = isDesktop,
                        isReminderEnabled = task.taskId in enabledTaskIds,
                        canChangeReminder = task.taskId !in currentlyChangingTaskIds,
                        onToggle = { onToggle(task.taskId, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderGroupHeading(task: UpcomingMainTask, taskCount: Int, isDesktop: Boolean) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    val folderPath = task.parentDir.orEmpty().split('/').filter { it.isNotBlank() }.joinToString(" / ")

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dimensions.s),
        horizontalArrangement = Arrangement.spacedBy(dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReminderIcon(
            icon = DesignRes.drawable.ic_tasks,
            modifier = Modifier.size(if (isDesktop) dimensions.iconMedium else dimensions.iconSmall)
        )
        Column(modifier = Modifier.weight(1f)) {
            if (folderPath.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensions.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(DesignRes.drawable.ic_folder),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.m),
                        tint = colors.onSurfaceVariant
                    )
                    Text(
                        text = folderPath,
                        style = EchoListTheme.typography.labelSmall.copy(
                            fontWeight = EchoListTheme.typography.bodySmall.fontWeight
                        ),
                        color = colors.onSurfaceVariant
                    )
                }
            }
            Text(
                text = task.taskListTitle?.takeIf { it.isNotBlank() }
                    ?: stringResource(Res.string.reminders_summary_untitled_list),
                modifier = Modifier.semantics { heading() },
                style = EchoListTheme.typography.titleSmall,
                color = colors.onBackground
            )
        }
        val countDescription = pluralStringResource(Res.plurals.reminders_summary_group_count, taskCount, taskCount)
        Box(
            modifier = Modifier.heightIn(min = dimensions.xl)
                .background(taskColor.copy(alpha = 0.13f), CircleShape)
                .padding(horizontal = dimensions.s),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = taskCount.toString(),
                modifier = Modifier.semantics { contentDescription = countDescription },
                style = EchoListTheme.typography.labelSmall,
                color = taskColor
            )
        }
    }
}

@Composable
private fun ReminderTaskRow(
    task: UpcomingMainTask,
    today: LocalDate,
    isDesktop: Boolean,
    isReminderEnabled: Boolean,
    canChangeReminder: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val palette = EchoListTheme.echoListColorScheme
    val daysUntilDue = today.daysUntil(task.dueDate)
    val urgency = when {
        daysUntilDue < 0 -> DueDateTagUrgency.Overdue
        daysUntilDue <= 1 -> DueDateTagUrgency.Warning
        else -> DueDateTagUrgency.Normal
    }
    val accentColor = when (urgency) {
        DueDateTagUrgency.Overdue -> colors.error
        DueDateTagUrgency.Warning -> palette.warning
        DueDateTagUrgency.Normal -> palette.statusNormal
    }

    val rowMinHeight = when {
        isDesktop -> dimensions.xxxl + dimensions.xxl - dimensions.xxs
        else -> dimensions.xxxl * 2 - dimensions.m / 2
    }

    Box {
        Box(
            modifier = Modifier.align(Alignment.CenterStart)
                .width(dimensions.xs)
                .height(dimensions.xxxl - dimensions.xs)
                .background(accentColor, RoundedCornerShape(topEnd = dimensions.xs, bottomEnd = dimensions.xs))
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = rowMinHeight)
                .padding(
                    start = dimensions.l,
                    end = if (isDesktop) dimensions.l + dimensions.xs else dimensions.l,
                    top = dimensions.m,
                    bottom = dimensions.m
                ),
            horizontalArrangement = Arrangement.spacedBy(dimensions.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.xs)
            ) {
                Text(
                    text = task.title,
                    style = EchoListTheme.typography.bodyMedium,
                    color = colors.onSurface
                )
                DueDateTagForDate(
                    dueDate = task.dueDate,
                    today = today,
                    urgency = urgency,
                    isRecurring = task.isRecurring
                )
            }
            if (isDesktop) {
                val switchLabel = when {
                    isReminderEnabled -> Res.string.reminders_summary_on
                    else -> Res.string.reminders_summary_off
                }
                Text(
                    text = stringResource(switchLabel),
                    style = EchoListTheme.typography.labelSmall,
                    color = if (isReminderEnabled) palette.taskColor else colors.onSurfaceVariant
                )
            }
            Switch(
                checked = isReminderEnabled,
                onCheckedChange = onToggle,
                enabled = canChangeReminder,
                modifier = Modifier.semantics { contentDescription = task.title },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.surface,
                    checkedTrackColor = palette.taskColor,
                    uncheckedThumbColor = colors.surface,
                    uncheckedTrackColor = colors.surfaceVariant,
                    uncheckedBorderColor = colors.outlineVariant
                ),
                thumbContent = {
                    if (!isReminderEnabled) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(dimensions.l),
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ReminderIcon(icon: DrawableResource, modifier: Modifier = Modifier) {
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    Box(
        modifier = modifier.background(taskColor.copy(alpha = 0.13f), EchoListTheme.shapes.medium),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(EchoListTheme.dimensions.xl),
            tint = taskColor
        )
    }
}

@Composable
private fun ReminderCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = EchoListTheme.materialColors.surface,
        border = BorderStroke(
            EchoListTheme.dimensions.borderWidth,
            EchoListTheme.materialColors.outlineVariant
        ),
        content = content
    )
}
