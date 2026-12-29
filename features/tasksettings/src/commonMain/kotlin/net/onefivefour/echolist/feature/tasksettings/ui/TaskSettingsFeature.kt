package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.onefivefour.echolist.core.tasks.domain.TaskSettingsResultSink
import net.onefivefour.echolist.core.tasks.domain.model.TaskSettingsChanges
import net.onefivefour.echolist.feature.tasksettings.ui.composables.MainTaskSettingsScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskSettingsFeature(
    initial: TaskSettingsChanges,
    taskListTitle: String,
    mainTaskTitle: String,
    onBack: () -> Unit,
    onResult: TaskSettingsResultSink
) {
    val viewModel = koinViewModel<MainTaskSettingsViewModel>(
        key = "mainTaskSettings-${initial.mainTaskId}"
    ) {
        parametersOf(
            initial.mainTaskId,
            initial.dueDate,
            initial.recurrence,
            initial.isNotificationEnabled,
            onResult
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(viewModel) {
        onDispose { viewModel.onScreenLeaving() }
    }

    MainTaskSettingsScreen(
        uiState = uiState,
        taskListTitle = taskListTitle,
        mainTaskTitle = mainTaskTitle,
        onBack = onBack,
        onDateSelected = viewModel::onDateSelected,
        onDateCleared = viewModel::onDateCleared,
        onRecurrenceIntervalSelected = viewModel::onRecurrenceIntervalSelected,
        onRecurrenceDetailChanged = viewModel::onRecurrenceDetailChanged,
        onWeekdayToggled = viewModel::onWeekdayToggled,
        onNotificationToggleChanged = viewModel::onNotificationToggleChanged
    )
}