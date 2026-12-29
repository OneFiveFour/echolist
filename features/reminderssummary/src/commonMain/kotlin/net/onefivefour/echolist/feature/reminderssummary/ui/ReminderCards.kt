package net.onefivefour.echolist.feature.reminderssummary.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Icon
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
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
import net.onefivefour.echolist.core.designsystem.ui.components.ElCountBadge
import net.onefivefour.echolist.core.designsystem.ui.components.ElSwitch
import net.onefivefour.echolist.core.designsystem.ui.components.accentColorForUrgency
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
internal fun ReminderCounts(enabledCount: Int, mutedCount: Int) {

    ElCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xl + EchoListTheme.dimensions.xxs)
                .padding(horizontal = EchoListTheme.dimensions.l, vertical = EchoListTheme.dimensions.m),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReminderIcon(DesignRes.drawable.ic_remind, Modifier.size(EchoListTheme.dimensions.iconMedium))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xxs)
            ) {
                Text(
                    text = pluralStringResource(
                        Res.plurals.reminders_summary_enabled_count,
                        enabledCount,
                        enabledCount
                    ),
                    style = EchoListTheme.typography.titleSmall,
                    color = EchoListTheme.materialColors.onSurface
                )
                if (EchoListTheme.isDesktop) {
                    Text(
                        text = stringResource(Res.string.reminders_summary_hint),
                        style = EchoListTheme.typography.bodySmall,
                        color = EchoListTheme.materialColors.onSurfaceVariant
                    )
                }
            }
            ElPill(background = EchoListTheme.materialColors.surfaceVariant) {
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
    enabledTaskIds: Set<String>,
    currentlyChangingTaskIds: Set<String>,
    onToggle: (String, Boolean) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m)) {
        ReminderGroupHeading(task = tasks.first(), taskCount = tasks.size)
        ElCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                tasks.forEachIndexed { index, task ->
                    if (index > 0) {
                        ElHorizontalDivider()
                    }
                    ReminderTaskRow(
                        task = task,
                        today = today,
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
private fun ReminderGroupHeading(task: UpcomingMainTask, taskCount: Int) {
    val folderPath = task.parentDir.orEmpty().split('/').filter { it.isNotBlank() }.joinToString(" / ")

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = EchoListTheme.dimensions.s),
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReminderIcon(
            icon = DesignRes.drawable.ic_tasks,
            modifier = Modifier.size(if (EchoListTheme.isDesktop) EchoListTheme.dimensions.iconMedium else EchoListTheme.dimensions.iconSmall)
        )
        Column(modifier = Modifier.weight(1f)) {
            if (folderPath.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(DesignRes.drawable.ic_folder),
                        contentDescription = null,
                        modifier = Modifier.size(EchoListTheme.dimensions.m),
                        tint = EchoListTheme.materialColors.onSurfaceVariant
                    )
                    Text(
                        text = folderPath,
                        style = EchoListTheme.typography.labelSmall.copy(
                            fontWeight = EchoListTheme.typography.bodySmall.fontWeight
                        ),
                        color = EchoListTheme.materialColors.onSurfaceVariant
                    )
                }
            }
            Text(
                text = task.taskListTitle?.takeIf { it.isNotBlank() }
                    ?: stringResource(Res.string.reminders_summary_untitled_list),
                modifier = Modifier.semantics { heading() },
                style = EchoListTheme.typography.titleSmall,
                color = EchoListTheme.materialColors.onBackground
            )
        }
        val countDescription = pluralStringResource(Res.plurals.reminders_summary_group_count, taskCount, taskCount)
        ElCountBadge(
            count = taskCount,
            accentColor = EchoListTheme.echoListColorScheme.taskColor,
            label = countDescription,
            horizontalPadding = EchoListTheme.dimensions.s
        )
    }
}

@Composable
private fun ReminderTaskRow(
    task: UpcomingMainTask,
    today: LocalDate,
    isReminderEnabled: Boolean,
    canChangeReminder: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val daysUntilDue = today.daysUntil(task.dueDate)
    val urgency = when {
        daysUntilDue < 0 -> DueDateTagUrgency.Overdue
        daysUntilDue <= 1 -> DueDateTagUrgency.Warning
        else -> DueDateTagUrgency.Normal
    }
    val accentColor = accentColorForUrgency(urgency)

    val rowMinHeight = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl - EchoListTheme.dimensions.xxs
        else -> EchoListTheme.dimensions.xxxl * 2 - EchoListTheme.dimensions.m / 2
    }

    Box {
        Box(
            modifier = Modifier.align(Alignment.CenterStart)
                .width(EchoListTheme.dimensions.xs)
                .height(EchoListTheme.dimensions.xxxl - EchoListTheme.dimensions.xs)
                .background(accentColor, RoundedCornerShape(topEnd = EchoListTheme.dimensions.xs, bottomEnd = EchoListTheme.dimensions.xs))
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = rowMinHeight)
                .padding(
                    start = EchoListTheme.dimensions.l,
                    end = when {
                        EchoListTheme.isDesktop -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
                        else -> EchoListTheme.dimensions.l
                    },
                    top = EchoListTheme.dimensions.m,
                    bottom = EchoListTheme.dimensions.m
                ),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)
            ) {
                Text(
                    text = task.title,
                    style = EchoListTheme.typography.bodyMedium,
                    color = EchoListTheme.materialColors.onSurface
                )
                DueDateTagForDate(
                    dueDate = task.dueDate,
                    today = today,
                    urgency = urgency,
                    isRecurring = task.isRecurring
                )
            }
            if (EchoListTheme.isDesktop) {
                val switchLabel = when {
                    isReminderEnabled -> Res.string.reminders_summary_on
                    else -> Res.string.reminders_summary_off
                }
                Text(
                    text = stringResource(switchLabel),
                    style = EchoListTheme.typography.labelSmall,
                    color = when {
                        isReminderEnabled -> EchoListTheme.echoListColorScheme.taskColor
                        else -> EchoListTheme.materialColors.onSurfaceVariant
                    }
                )
            }
            ElSwitch(
                isChecked = isReminderEnabled,
                onCheckedChange = onToggle,
                isEnabled = canChangeReminder,
                modifier = Modifier.semantics { contentDescription = task.title },
                thumbContent = {
                    if (!isReminderEnabled) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(EchoListTheme.dimensions.l),
                            tint = EchoListTheme.materialColors.onSurfaceVariant
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ReminderIcon(icon: DrawableResource, modifier: Modifier = Modifier) {
    ElIconContainer(
        accentColor = EchoListTheme.echoListColorScheme.taskColor,
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(EchoListTheme.dimensions.xl)
        )
    }
}
