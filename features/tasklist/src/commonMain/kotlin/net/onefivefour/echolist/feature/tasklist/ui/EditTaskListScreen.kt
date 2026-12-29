package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElNavigationScaffold
import net.onefivefour.echolist.core.designsystem.ui.components.ElSection
import net.onefivefour.echolist.core.designsystem.ui.components.ElSectionNavigation
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElLoadingIndicator
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.tasks.domain.model.TaskSettingsChanges

@Composable
internal fun EditTaskListScreen(
    uiState: EditTaskListUiState,
    parentDir: String,
    navToBrowse: () -> Unit,
    navToDue: () -> Unit,
    navToReminders: () -> Unit,
    onBack: () -> Unit,
    onAddMainTask: (String) -> String,
    onRemoveMainTask: (Int) -> Unit,
    onAddSubTask: (Int) -> Unit,
    onRemoveSubTask: (Int, Int) -> Unit,
    onMainTaskCheckedChange: (Int, Boolean) -> Unit,
    onSubTaskCheckedChange: (Int, Int, Boolean) -> Unit,
    onFieldFocusLost: () -> Unit,
    onNavigateToSettings: (String, TaskSettingsChanges) -> Unit,
    modifier: Modifier = Modifier
) {
    val controller = rememberEditTaskListScreenController(
        mainTasks = uiState.uiMainTasks,
        onAddMainTask = { onAddMainTask("") },
        onRemoveMainTask = onRemoveMainTask,
        onAddSubTask = onAddSubTask,
        onRemoveSubTask = onRemoveSubTask
    )
    val sidePadding = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }
    val composerSidePadding = when {
        EchoListTheme.isDesktop -> sidePadding - EchoListTheme.dimensions.m
        else -> EchoListTheme.dimensions.m
    }
    val taskCount = uiState.uiMainTasks.count { it.descriptionState.text.isNotBlank() }
    val completeCount = uiState.uiMainTasks.count { it.isDone && it.descriptionState.text.isNotBlank() }

    ElNavigationScaffold(
        modifier = modifier,
        navigation = {
            if (EchoListTheme.isDesktop) {
                ElSectionNavigation(
                    selectedSection = ElSection.Browse,
                    navToBrowse = navToBrowse,
                    navToDue = navToDue,
                    navToReminders = navToReminders,
                    desktopBottom = {
                        if (!uiState.isLoading) TaskListProgress(completeCount, taskCount)
                    }
                )
            }
        }
    ) {
        Column(Modifier.fillMaxSize().imePadding()) {
            TaskListHeading(
                uiState = uiState,
                parentDir = parentDir,
                onNext = controller.onTitleKeyboardAction,
                onFocusLost = onFieldFocusLost,
                modifier = Modifier.padding(
                    start = sidePadding,
                    end = sidePadding,
                    top = when {
                        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.s
                        else -> EchoListTheme.dimensions.xxxl
                    },
                    bottom = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xl else EchoListTheme.dimensions.m
                )
            )
            ElHorizontalDivider()

            Box(Modifier.weight(1f)) {
                Column(
                    Modifier.fillMaxSize().padding(
                        start = sidePadding,
                        end = sidePadding,
                        top = when {
                            EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.l
                            else -> EchoListTheme.dimensions.xxl
                        }
                    )
                ) {
                    if (EchoListTheme.isDesktop && !uiState.isLoading) {
                        TaskListSectionHeading(
                            taskCount = taskCount,
                            isAutoDelete = uiState.isAutoDelete,
                            modifier = Modifier.padding(bottom = EchoListTheme.dimensions.m)
                        )
                    }
                    uiState.error?.let { errorMessage ->
                        Text(
                            text = errorMessage,
                            modifier = Modifier.padding(bottom = EchoListTheme.dimensions.s),
                            style = EchoListTheme.typography.bodySmall,
                            color = EchoListTheme.materialColors.error
                        )
                    }
                    when {
                        uiState.isLoading -> ElLoadingIndicator(modifier = Modifier.fillMaxSize())
                        uiState.uiMainTasks.isEmpty() -> EmptyTaskList()
                        else -> TaskList(
                            focusedMainTaskId = controller.focusedMainTaskId,
                            focusTarget = controller.resolvedFocusTarget,
                            mainTasks = uiState.uiMainTasks,
                            onAddSubTask = controller.onAddFirstSubTaskAndFocus,
                            onFieldFocusLost = onFieldFocusLost,
                            onFocusHandled = controller.onFocusHandled,
                            onMainTaskCheckedChange = onMainTaskCheckedChange,
                            onMainTaskDescriptionFocusChanged = controller.onMainTaskDescriptionFocusChanged,
                            onNavigateToSettings = onNavigateToSettings,
                            onMainTaskKeyboardAction = controller.onMainTaskKeyboardAction,
                            onSubTaskCheckedChange = onSubTaskCheckedChange,
                            onSubTaskKeyboardAction = controller.onSubTaskKeyboardAction,
                            contentPadding = PaddingValues(bottom = EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xl)
                        )
                    }
                }

                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(
                        end = if (EchoListTheme.isDesktop) composerSidePadding else sidePadding,
                        bottom = EchoListTheme.dimensions.m
                    )
                )
                Box(
                    modifier = Modifier.size(EchoListTheme.dimensions.borderWidth)
                        .focusRequester(controller.blurFocusRequester)
                        .focusable()
                )
            }

            AddTaskBar(
                canAddTasks = !uiState.isLoading,
                onAddTask = { description -> onAddMainTask(description) },
                modifier = Modifier.padding(
                    start = composerSidePadding,
                    end = composerSidePadding,
                    bottom = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xl else EchoListTheme.dimensions.m
                )
            )
        }
    }
}
