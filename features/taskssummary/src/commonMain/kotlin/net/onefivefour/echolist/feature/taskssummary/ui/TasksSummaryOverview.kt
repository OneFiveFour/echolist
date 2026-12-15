package net.onefivefour.echolist.feature.taskssummary.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.tasks.domain.DueDateUrgencyCalculator
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueDateUrgency
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.feature.taskssummary.resources.Res
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_due_soon
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_empty
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_load_error
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_overdue
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_retry
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_root
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_scope
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_status_overdue
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_status_soon
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_status_upcoming
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_title
import net.onefivefour.echolist.feature.taskssummary.resources.tasks_summary_upcoming
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun TasksSummaryOverview(
    uiState: TasksSummaryUiState,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onCompleteTask: (String, DatedTask) -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val horizontalPadding = if (isDesktop) dimensions.xxxl else dimensions.xl - dimensions.xs
    val sectionGap = if (isDesktop) dimensions.xxl else dimensions.xl
    val today by produceState(localToday()) {
        while (true) {
            value = localToday()
            delay(1.minutes)
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = if (isDesktop) dimensions.xxxl else dimensions.l,
                    bottom = dimensions.m
                ),
                verticalArrangement = Arrangement.spacedBy(dimensions.xs)
            ) {
                Text(
                    text = stringResource(Res.string.tasks_summary_scope),
                    style = EchoListTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = stringResource(Res.string.tasks_summary_title),
                    modifier = Modifier.semantics { heading() },
                    color = colors.onBackground,
                    style = when {
                        isDesktop -> EchoListTheme.typography.displaySmall
                        else -> EchoListTheme.typography.headlineSmall
                    }
                )
            }
            HorizontalDivider(color = colors.outlineVariant)

            when {
                uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }

                uiState.hasLoadError || uiState.groups.isEmpty() -> Column(
                    Modifier.padding(horizontal = horizontalPadding, vertical = sectionGap),
                    verticalArrangement = Arrangement.spacedBy(dimensions.s)
                ) {
                    if (uiState.hasLoadError) {
                        Text(
                            stringResource(Res.string.tasks_summary_load_error),
                            style = EchoListTheme.typography.bodyMedium,
                            color = colors.error
                        )
                        TextButton(onClick = onRetryLoad) { Text(stringResource(Res.string.tasks_summary_retry)) }
                    } else {
                        Text(
                            stringResource(Res.string.tasks_summary_empty),
                            style = EchoListTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                else -> TasksSummaryList(
                    uiState = uiState,
                    today = today,
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        bottom = dimensions.buttonMinHeight + dimensions.l * 2
                    ),
                    sectionGap = sectionGap,
                    onCompleteTask = onCompleteTask
                )
            }
        }

        Box(Modifier.align(Alignment.BottomEnd).padding(end = horizontalPadding, bottom = dimensions.l)) {
            ElBackButton(onBack)
        }
    }
}

@Composable
private fun TasksSummaryList(
    uiState: TasksSummaryUiState,
    today: LocalDate,
    contentPadding: PaddingValues,
    sectionGap: Dp,
    onCompleteTask: (String, DatedTask) -> Unit
) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    val cardShape = EchoListTheme.shapes.extraLarge
    val border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = contentPadding) {
        item(key = "summary") {
            Box(Modifier.padding(top = sectionGap)) {
                UrgencySummary(uiState.groups, today)
            }
        }

        uiState.groups.forEach { group ->
            stickyHeader(key = "list-${group.taskListId}") {
                TaskListHeading(group, Modifier.fillMaxWidth().background(colors.background).padding(top = sectionGap))
            }

            items(group.tasks.size, key = { index -> "task-${group.taskListId}/${group.tasks[index].id}" }) { index ->
                val task = group.tasks[index]
                val shape = cardShape.copy(
                    topStart = if (index == 0) cardShape.topStart else ZeroCornerSize,
                    topEnd = if (index == 0) cardShape.topEnd else ZeroCornerSize,
                    bottomStart = if (index == group.tasks.lastIndex) cardShape.bottomStart else ZeroCornerSize,
                    bottomEnd = if (index == group.tasks.lastIndex) cardShape.bottomEnd else ZeroCornerSize
                )
                val completingTaskId = uiState.completingTaskIdsByList[group.taskListId]
                Surface(shape = shape, color = colors.surface, border = border) {
                    TasksSummaryItemRow(
                        task = task,
                        today = today,
                        urgency = DueDateUrgencyCalculator.computeUrgency(task.dueDate, today),
                        canComplete = completingTaskId == null,
                        isCompleting = completingTaskId == task.id,
                        hasCompletionError = uiState.failedTaskIdsByList[group.taskListId] == task.id,
                        onComplete = { onCompleteTask(group.taskListId, task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskListHeading(group: DueTaskGroup, modifier: Modifier) {
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    val dimensions = EchoListTheme.dimensions
    Row(
        modifier = modifier.padding(start = dimensions.s, end = dimensions.s, bottom = dimensions.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.m)
    ) {
        Box(
            modifier = Modifier.size(dimensions.iconMedium)
                .background(taskColor.copy(alpha = 0.12f), EchoListTheme.shapes.medium),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Checklist, null, Modifier.size(dimensions.xl), taskColor)
        }
        Column(Modifier.weight(1f).semantics { heading() }) {
            Text(
                text = group.parentDir.trim('/').split('/').filter { it.isNotBlank() }.joinToString(" / ")
                    .ifEmpty { stringResource(Res.string.tasks_summary_root) },
                style = EchoListTheme.typography.labelMedium,
                color = EchoListTheme.materialColors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = group.taskListName,
                style = EchoListTheme.typography.titleSmall,
                color = EchoListTheme.materialColors.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = group.tasks.size.toString(),
            modifier = Modifier.background(taskColor.copy(alpha = 0.12f), CircleShape)
                .padding(horizontal = dimensions.s, vertical = dimensions.xs),
            style = EchoListTheme.typography.labelMedium,
            color = taskColor
        )
    }
}

@Composable
private fun UrgencySummary(groups: List<DueTaskGroup>, today: LocalDate) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    val counts = groups.asSequence().flatMap { it.tasks.asSequence() }
        .groupingBy { DueDateUrgencyCalculator.computeUrgency(it.dueDate, today) }.eachCount()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        FlowRow(
            modifier = Modifier.padding(dimensions.l),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(dimensions.s)
        ) {
            listOf(
                DueDateUrgency.Overdue to Res.string.tasks_summary_overdue,
                DueDateUrgency.Warning to Res.string.tasks_summary_due_soon,
                DueDateUrgency.Normal to Res.string.tasks_summary_upcoming
            ).forEach { (urgency, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensions.xs)
                ) {
                    Box(Modifier.size(dimensions.s).background(urgency.accentColor(), CircleShape))
                    Text(
                        text = stringResource(label, counts[urgency] ?: 0),
                        color = colors.onSurfaceVariant,
                        style = EchoListTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
internal fun DueDateUrgency.accentColor(): Color = when (this) {
    DueDateUrgency.Overdue -> EchoListTheme.materialColors.error
    DueDateUrgency.Warning -> EchoListTheme.echoListColorScheme.warning
    DueDateUrgency.Normal -> EchoListTheme.echoListColorScheme.statusNormal
}

internal fun DueDateUrgency.statusLabel(): StringResource = when (this) {
    DueDateUrgency.Overdue -> Res.string.tasks_summary_status_overdue
    DueDateUrgency.Warning -> Res.string.tasks_summary_status_soon
    DueDateUrgency.Normal -> Res.string.tasks_summary_status_upcoming
}

private fun localToday(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
