package net.onefivefour.echolist.feature.reminderssummary.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.window.core.layout.WindowSizeClass
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElNavigationScaffold
import net.onefivefour.echolist.core.designsystem.ui.components.ElSection
import net.onefivefour.echolist.core.designsystem.ui.components.ElSectionNavigation
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.reminderssummary.resources.Res
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_empty
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_load_error
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_permission_denied
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_save_error
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_scope
import net.onefivefour.echolist.feature.reminderssummary.resources.reminders_summary_title
import net.onefivefour.echolist.feature.reminderssummary.resources.retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RemindersSummaryScreen(
    remindersUiState: RemindersSummaryUiState,
    today: LocalDate,
    navToBrowse: () -> Unit,
    navToDue: () -> Unit,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onRetry: () -> Unit
) {
    val isDesktop = EchoListTheme.adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val dimensions = EchoListTheme.dimensions
    val horizontalPadding = when {
        isDesktop -> dimensions.xxxl + dimensions.xxl
        else -> dimensions.l + dimensions.xs
    }
    val groups = remember(remindersUiState.tasks) {
        remindersUiState.tasks.groupBy { it.taskListId }.values.toList()
    }

    ElNavigationScaffold(
        isDesktop = isDesktop,
        navigation = {
            ElSectionNavigation(
                isDesktop = isDesktop,
                selectedSection = ElSection.Reminders,
                navToBrowse = navToBrowse,
                navToDue = navToDue,
                navToReminders = {},
                enabledReminderCount = remindersUiState.enabledTaskIds.size
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                RemindersHeading(
                    isDesktop = isDesktop,
                    modifier = Modifier.fillMaxWidth().padding(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = dimensions.xxxl + (if (isDesktop) dimensions.m else dimensions.xxs),
                        bottom = if (isDesktop) dimensions.xl - dimensions.xs else dimensions.s
                    )
                )
                HorizontalDivider(
                    thickness = dimensions.borderWidth,
                    color = EchoListTheme.materialColors.outlineVariant
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = if (isDesktop) dimensions.xxl else horizontalPadding,
                        bottom = if (isDesktop) dimensions.xxl else dimensions.buttonMinHeight + dimensions.xl
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (isDesktop) dimensions.xxl else dimensions.xl)
                ) {
                    remindersUiState.error?.let { error ->
                        item { ReminderErrorMessage(error, onRetry) }
                    }
                    when {
                        remindersUiState.isLoading -> item {
                            CircularProgressIndicator(color = EchoListTheme.materialColors.primary)
                        }

                        groups.isNotEmpty() -> {
                            item {
                                ReminderCounts(
                                    enabledCount = remindersUiState.enabledTaskIds.size,
                                    mutedCount = remindersUiState.tasks.size - remindersUiState.enabledTaskIds.size,
                                    isDesktop = isDesktop
                                )
                            }
                            items(groups, key = { tasks -> "list:${tasks.first().taskListId}" }) { tasks ->
                                ReminderGroup(
                                    tasks = tasks,
                                    today = today,
                                    isDesktop = isDesktop,
                                    enabledTaskIds = remindersUiState.enabledTaskIds,
                                    currentlyChangingTaskIds = remindersUiState.currentlyChangingTaskIds,
                                    onToggle = onToggle
                                )
                            }
                        }

                        remindersUiState.error == null -> item {
                            Text(
                                text = stringResource(Res.string.reminders_summary_empty),
                                style = EchoListTheme.typography.bodyMedium,
                                color = EchoListTheme.materialColors.onBackground
                            )
                        }
                    }
                }
            }

            ElBackButton(
                onBack = onBack,
                modifier = Modifier.align(Alignment.BottomEnd).padding(
                    end = if (isDesktop) dimensions.xl else horizontalPadding,
                    bottom = if (isDesktop) dimensions.xl else dimensions.m
                )
            )
        }
    }
}

@Composable
private fun RemindersHeading(isDesktop: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)) {
        Text(
            text = stringResource(Res.string.reminders_summary_scope),
            style = when {
                isDesktop -> EchoListTheme.typography.labelMedium
                else -> EchoListTheme.typography.labelSmall
            },
            color = EchoListTheme.materialColors.onSurfaceVariant
        )
        Text(
            text = stringResource(Res.string.reminders_summary_title),
            modifier = Modifier.semantics { heading() },
            style = when {
                isDesktop -> EchoListTheme.typography.displaySmall
                else -> EchoListTheme.typography.headlineSmall
            },
            color = EchoListTheme.materialColors.onBackground
        )
    }
}

@Composable
private fun ReminderErrorMessage(error: NotificationError, onRetry: () -> Unit) {
    Column {
        Text(
            text = stringResource(
                when (error) {
                    NotificationError.Load -> Res.string.reminders_summary_load_error
                    NotificationError.Save -> Res.string.reminders_summary_save_error
                    NotificationError.Permission -> Res.string.reminders_summary_permission_denied
                }
            ),
            style = EchoListTheme.typography.bodyMedium,
            color = EchoListTheme.materialColors.error
        )
        if (error == NotificationError.Load) {
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
        }
    }
}
