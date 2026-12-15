package net.onefivefour.echolist.feature.taskssummary.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.components.relativeDueDateText
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueDateUrgency
import net.onefivefour.echolist.feature.taskssummary.resources.Res
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_complete
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_completion_error
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_due_status
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_recurring
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TasksSummaryItemRow(
    task: DatedTask,
    today: LocalDate,
    urgency: DueDateUrgency,
    canComplete: Boolean,
    isCompleting: Boolean,
    hasCompletionError: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dimensions = EchoListTheme.dimensions
    val accent = urgency.accentColor()
    val colors = EchoListTheme.materialColors
    val dueStatus = stringResource(
        Res.string.tasks_summary_due_status,
        stringResource(urgency.statusLabel()),
        relativeDueDateText(task.dueDate, today)
    )
    val completionLabel = stringResource(Res.string.tasks_summary_complete, task.title)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(dimensions.xs).height(dimensions.iconMedium).background(accent))
        Row(
            modifier = Modifier.weight(1f).padding(horizontal = dimensions.l, vertical = dimensions.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.m)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.xs)
            ) {
                Text(task.title, style = EchoListTheme.typography.bodyLarge, color = colors.onSurface)
                Text(
                    text = dueStatus,
                    style = EchoListTheme.typography.labelMedium,
                    color = when (urgency) {
                        DueDateUrgency.Overdue -> colors.error
                        else -> colors.onSurfaceVariant
                    }
                )
                if (task.isRecurring) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensions.xs)
                    ) {
                        Icon(Icons.Default.Refresh, null, Modifier.size(dimensions.l), colors.onSurfaceVariant)
                        Text(
                            stringResource(Res.string.tasks_summary_recurring),
                            style = EchoListTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                if (hasCompletionError) {
                    Text(
                        stringResource(Res.string.tasks_summary_completion_error),
                        style = EchoListTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }

            val taskColor = EchoListTheme.echoListColorScheme.taskColor
            Surface(
                onClick = onComplete,
                enabled = canComplete,
                modifier = Modifier.size(dimensions.buttonMinHeight).semantics {
                    contentDescription = completionLabel
                    role = Role.Button
                },
                shape = EchoListTheme.shapes.large,
                color = colors.surface,
                border = BorderStroke(
                    dimensions.xxs,
                    when {
                        canComplete -> taskColor
                        else -> colors.outlineVariant
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensions.xl),
                            color = taskColor,
                            strokeWidth = dimensions.xxs
                        )
                    }
                }
            }
        }
    }
}
