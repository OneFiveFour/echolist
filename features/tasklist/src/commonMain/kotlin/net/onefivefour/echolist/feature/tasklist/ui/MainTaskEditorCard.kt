package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.components.DueDateTagForDate
import net.onefivefour.echolist.core.designsystem.ui.components.DueDateTagUrgency
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.tasks.domain.DueDateUrgencyCalculator
import net.onefivefour.echolist.core.tasks.domain.model.DueDateUrgency
import net.onefivefour.echolist.feature.tasklist.resources.Res
import net.onefivefour.echolist.feature.tasklist.resources.editor_add_first_subtask
import net.onefivefour.echolist.feature.tasklist.resources.editor_complete_task
import net.onefivefour.echolist.feature.tasklist.resources.editor_task_settings
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainTaskCard(
    mainTask: UiMainTask,
    today: LocalDate,
    isDesktop: Boolean,
    onMainTaskCheckedChange: (Boolean) -> Unit,
    onMainTaskKeyboardAction: (String) -> Unit,
    onSubTaskCheckedChange: (Int, Boolean) -> Unit,
    onFieldFocusLost: () -> Unit,
    onMainTaskDescriptionFocusChanged: (Boolean) -> Unit,
    onNavigateToSettings: () -> Unit,
    shouldFocusMainTask: Boolean,
    onMainTaskFocusHandled: () -> Unit,
    showAddFirstSubTask: Boolean,
    onAddFirstSubTask: () -> Unit,
    focusedSubTaskId: String?,
    onSubTaskFocusHandled: () -> Unit,
    onSubTaskKeyboardAction: (String) -> Unit
) {
    val mainTaskFocusRequester = remember(mainTask.id) { FocusRequester() }
    val rawDueDate = mainTask.dueDateState.text.toString()
    val dueDate = remember(rawDueDate) { runCatching { LocalDate.parse(rawDueDate.trim()) }.getOrNull() }
    val urgency = dueDate?.let { DueDateUrgencyCalculator.computeUrgency(it, today) }
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    LaunchedEffect(shouldFocusMainTask) {
        if (shouldFocusMainTask) {
            mainTaskFocusRequester.requestFocus()
            onMainTaskFocusHandled()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, colors.outlineVariant)
    ) {
        Box {
            if (!mainTask.isDone) {
                val accent = when (urgency) {
                    DueDateUrgency.Warning -> EchoListTheme.echoListColorScheme.warning
                    DueDateUrgency.Overdue -> colors.error
                    else -> null
                }
                if (accent != null) {
                    Box(Modifier.matchParentSize()) {
                        Box(
                            Modifier.align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(dimensions.xs)
                                .background(accent)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(
                    horizontal = if (isDesktop) dimensions.m else dimensions.s,
                    vertical = dimensions.m
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isDesktop) dimensions.s else dimensions.xs)
                ) {
                    TaskCompletionCheckbox(
                        isChecked = mainTask.isDone,
                        onCheckedChange = onMainTaskCheckedChange,
                        label = stringResource(
                            Res.string.editor_complete_task,
                            mainTask.descriptionState.text.toString()
                        ),
                        isSubTask = false
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensions.xs)
                    ) {
                        TaskDescriptionField(
                            state = mainTask.descriptionState,
                            isDone = mainTask.isDone,
                            textStyle = EchoListTheme.typography.titleSmall,
                            onKeyboardAction = { onMainTaskKeyboardAction(mainTask.id) },
                            onFocusChanged = onMainTaskDescriptionFocusChanged,
                            onFocusLost = onFieldFocusLost,
                            focusRequester = mainTaskFocusRequester
                        )
                        if (dueDate != null && urgency != null) {
                            DueDateTagForDate(
                                dueDate = dueDate,
                                today = today,
                                urgency = urgency.toTagUrgency(),
                                isRecurring = mainTask.recurrenceState.text.isNotEmpty(),
                                onClick = onNavigateToSettings
                            )
                        }
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(Res.string.editor_task_settings),
                            modifier = Modifier.size(dimensions.l),
                            tint = colors.onSurfaceVariant
                        )
                    }
                }

                if (mainTask.subTasks.isNotEmpty()) {
                    Column(
                        Modifier.padding(
                            start = if (isDesktop) dimensions.xl else dimensions.l,
                            top = dimensions.m
                        )
                    ) {
                        mainTask.subTasks.forEachIndexed { index, subTask ->
                            key(subTask.id) {
                                SubTaskRow(
                                    subTask = subTask,
                                    shouldRequestFocus = focusedSubTaskId == subTask.id,
                                    onFocusHandled = onSubTaskFocusHandled,
                                    onKeyboardAction = onSubTaskKeyboardAction,
                                    onFocusLost = onFieldFocusLost,
                                    onCheckedChange = { onSubTaskCheckedChange(index, it) }
                                )
                            }
                        }
                    }
                } else if (showAddFirstSubTask) {
                    TextButton(onClick = onAddFirstSubTask) {
                        Text(
                            text = stringResource(Res.string.editor_add_first_subtask),
                            style = EchoListTheme.typography.labelMedium,
                            color = colors.primary
                        )
                    }
                }
            }
        }
    }
}

private fun DueDateUrgency.toTagUrgency(): DueDateTagUrgency = when (this) {
    DueDateUrgency.Normal -> DueDateTagUrgency.Normal
    DueDateUrgency.Warning -> DueDateTagUrgency.Warning
    DueDateUrgency.Overdue -> DueDateTagUrgency.Overdue
}
