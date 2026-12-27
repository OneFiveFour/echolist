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
import androidx.window.core.layout.WindowSizeClass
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
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val sidePadding = if (isDesktop) dimensions.xxxl + dimensions.xxl else dimensions.l + dimensions.xs
    val composerSidePadding = if (isDesktop) sidePadding - dimensions.m else dimensions.m
    val taskCount = uiState.uiMainTasks.count { it.descriptionState.text.isNotBlank() }
    val completeCount = uiState.uiMainTasks.count { it.isDone && it.descriptionState.text.isNotBlank() }

    ElNavigationScaffold(
        isDesktop = isDesktop,
        modifier = modifier,
        navigation = {
            if (isDesktop) {
                ElSectionNavigation(
                    isDesktop = true,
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
                isDesktop = isDesktop,
                onNext = controller.onTitleKeyboardAction,
                onFocusLost = onFieldFocusLost,
                modifier = Modifier.padding(
                    start = sidePadding,
                    end = sidePadding,
                    top = if (isDesktop) dimensions.xxxl + dimensions.s else dimensions.xxxl,
                    bottom = if (isDesktop) dimensions.xl else dimensions.m
                )
            )
            ElHorizontalDivider()

            Box(Modifier.weight(1f)) {
                Column(
                    Modifier.fillMaxSize().padding(
                        start = sidePadding,
                        end = sidePadding,
                        top = if (isDesktop) dimensions.xxxl + dimensions.l else dimensions.xxl
                    )
                ) {
                    if (isDesktop && !uiState.isLoading) {
                        TaskListSectionHeading(
                            taskCount = taskCount,
                            isAutoDelete = uiState.isAutoDelete,
                            modifier = Modifier.padding(bottom = dimensions.m)
                        )
                    }
                    uiState.error?.let { errorMessage ->
                        Text(
                            text = errorMessage,
                            modifier = Modifier.padding(bottom = dimensions.s),
                            style = EchoListTheme.typography.bodySmall,
                            color = colors.error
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
                            contentPadding = PaddingValues(bottom = dimensions.buttonMinHeight + dimensions.xl),
                            isDesktop = isDesktop
                        )
                    }
                }

                ElBackButton(
                    onBack = onBack,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(
                        end = if (isDesktop) composerSidePadding else sidePadding,
                        bottom = dimensions.m
                    )
                )
                Box(
                    modifier = Modifier.size(dimensions.borderWidth)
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
                    bottom = if (isDesktop) dimensions.xl else dimensions.m
                )
            )
        }
    }
}
