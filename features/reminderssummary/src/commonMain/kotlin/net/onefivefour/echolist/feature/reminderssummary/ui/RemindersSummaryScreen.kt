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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElNavigationScaffold
import net.onefivefour.echolist.core.designsystem.ui.components.ElSection
import net.onefivefour.echolist.core.designsystem.ui.components.ElSectionNavigation
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElLoadingIndicator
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
    val horizontalPadding = when {
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }
    val groups = remember(remindersUiState.tasks) {
        remindersUiState.tasks.groupBy { it.taskListId }.values.toList()
    }

    ElNavigationScaffold(
        navigation = {
            ElSectionNavigation(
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
                    modifier = Modifier.fillMaxWidth().padding(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = EchoListTheme.dimensions.xxxl + (if (EchoListTheme.isDesktop) EchoListTheme.dimensions.m else EchoListTheme.dimensions.xxs),
                        bottom = when {
                            EchoListTheme.isDesktop -> EchoListTheme.dimensions.xl - EchoListTheme.dimensions.xs
                            else -> EchoListTheme.dimensions.s
                        }
                    )
                )
                ElHorizontalDivider()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xxl else horizontalPadding,
                        bottom = when {
                            EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
                            else -> EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xl
                        }
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xxl else EchoListTheme.dimensions.xl)
                ) {
                    remindersUiState.error?.let { error ->
                        item { ReminderErrorMessage(error, onRetry) }
                    }
                    when {
                        remindersUiState.isLoading -> item {
                            ElLoadingIndicator()
                        }

                        groups.isNotEmpty() -> {
                            item {
                                ReminderCounts(
                                    enabledCount = remindersUiState.enabledTaskIds.size,
                                    mutedCount = remindersUiState.tasks.size - remindersUiState.enabledTaskIds.size
                                )
                            }
                            items(groups, key = { tasks -> "list:${tasks.first().taskListId}" }) { tasks ->
                                ReminderGroup(
                                    tasks = tasks,
                                    today = today,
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
                    end = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xl else horizontalPadding,
                    bottom = if (EchoListTheme.isDesktop) EchoListTheme.dimensions.xl else EchoListTheme.dimensions.m
                )
            )
        }
    }
}

@Composable
private fun RemindersHeading(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)) {
        Text(
            text = stringResource(Res.string.reminders_summary_scope),
            style = when {
                EchoListTheme.isDesktop -> EchoListTheme.typography.labelMedium
                else -> EchoListTheme.typography.labelSmall
            },
            color = EchoListTheme.materialColors.onSurfaceVariant
        )
        Text(
            text = stringResource(Res.string.reminders_summary_title),
            modifier = Modifier.semantics { heading() },
            style = when {
                EchoListTheme.isDesktop -> EchoListTheme.typography.displaySmall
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
