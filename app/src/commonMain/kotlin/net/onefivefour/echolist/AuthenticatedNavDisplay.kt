package net.onefivefour.echolist

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import net.onefivefour.echolist.core.tasks.domain.model.TaskSettingsChanges
import net.onefivefour.echolist.feature.browser.ui.BrowserFeature
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature
import net.onefivefour.echolist.feature.note.ui.NoteFeature
import net.onefivefour.echolist.feature.reminderssummary.ui.RemindersSummaryFeature
import net.onefivefour.echolist.feature.tasklist.ui.TaskListFeature
import net.onefivefour.echolist.feature.tasksettings.ui.TaskSettingsFeature
import net.onefivefour.echolist.feature.taskssummary.ui.TasksSummaryFeature
import net.onefivefour.echolist.ui.navigation.BrowserRoute
import net.onefivefour.echolist.ui.navigation.EditNoteRoute
import net.onefivefour.echolist.ui.navigation.EditTaskListRoute
import net.onefivefour.echolist.ui.navigation.MainTaskSettingsRoute
import net.onefivefour.echolist.ui.navigation.RemindersSummaryRoute
import net.onefivefour.echolist.ui.navigation.TasksSummaryRoute
import net.onefivefour.echolist.ui.navigation.navigateToBrowserFolder
import net.onefivefour.echolist.ui.navigation.navigateToMainDestination
import net.onefivefour.echolist.ui.navigation.rememberMainTaskSettingsResults

@Composable
internal fun AuthenticatedNavDisplay(backStack: NavBackStack<NavKey>) {
    val mainTaskSettingsResults = rememberMainTaskSettingsResults(backStack)
    val onDestinationClick: (MainNavigationFeature.Destination) -> Unit = { backStack.navigateToMainDestination(it) }

    NavDisplay(
        modifier = Modifier.fillMaxSize(),
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<TasksSummaryRoute> {
                MainNavigationFeature(
                    selectedDestination = MainNavigationFeature.Destination.Due,
                    onDestinationClick = onDestinationClick
                ) {
                    TasksSummaryFeature()
                }
            }

            entry<BrowserRoute> { browserRoute ->
                BrowserFeature(
                    selectedFolder = browserRoute.parentDir,
                    navToFolder = { path -> backStack.navigateToBrowserFolder(path) },
                    navToNote = { noteId -> backStack.add(EditNoteRoute(browserRoute.parentDir, noteId)) },
                    navToTaskList = { taskListId ->
                        backStack.add(
                            EditTaskListRoute(
                                browserRoute.parentDir,
                                taskListId
                            )
                        )
                    },
                    onDestinationClick = onDestinationClick,
                    onFolderDeleted = { backStack.removeLastOrNull() }
                )
            }

            entry<RemindersSummaryRoute> {
                MainNavigationFeature(
                    selectedDestination = MainNavigationFeature.Destination.Reminders,
                    onDestinationClick = onDestinationClick
                ) {
                    RemindersSummaryFeature()
                }
            }

            entry<EditNoteRoute> { route ->
                NoteFeature(
                    parentDir = route.parentDir,
                    noteId = route.noteId,
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<EditTaskListRoute> { route ->
                TaskListFeature(
                    parentDir = route.parentDir,
                    taskListId = route.taskListId,
                    settingsResults = mainTaskSettingsResults.receiveFor(route.taskListScreenId),
                    navToMainTaskSettings = { taskListId, initial ->
                        backStack.add(
                            MainTaskSettingsRoute(
                                mainTaskId = initial.mainTaskId,
                                currentDueDate = initial.dueDate,
                                currentRecurrence = initial.recurrence,
                                isCurrentNotificationEnabled = initial.isNotificationEnabled,
                                taskListScreenId = route.taskListScreenId,
                                taskListId = taskListId
                            )
                        )
                    },
                    onBack = { backStack.removeLastOrNull() }
                )
            }

            entry<MainTaskSettingsRoute> { route ->
                TaskSettingsFeature(
                    initial = TaskSettingsChanges(
                        route.mainTaskId,
                        route.currentDueDate,
                        route.currentRecurrence,
                        route.isCurrentNotificationEnabled
                    ),
                    onResult = mainTaskSettingsResults.senderTo(route.taskListScreenId)
                )
            }
        }
    )
}