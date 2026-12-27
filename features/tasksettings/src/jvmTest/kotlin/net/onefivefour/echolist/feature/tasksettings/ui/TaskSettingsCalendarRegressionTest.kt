package net.onefivefour.echolist.feature.tasksettings.ui

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import net.onefivefour.echolist.core.tasks.domain.TaskSettingsResultSink
import net.onefivefour.echolist.core.tasks.domain.model.TaskSettingsChanges
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceState
import net.onefivefour.echolist.testutil.NoOpNotificationPermissionChecker
import net.onefivefour.echolist.testutil.NoOpNotificationPermissionRequester

@OptIn(ExperimentalCoroutinesApi::class)
class TaskSettingsCalendarRegressionTest : FunSpec({
    val dispatcher = StandardTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }

    test("selecting a date updates the current calendar and its emitted result restores a new screen") {
        runTest(dispatcher) {
            var result: TaskSettingsChanges? = null
            val sink = TaskSettingsResultSink { result = it }
            val settings = MainTaskSettingsViewModel(
                "draft",
                "",
                "",
                true,
                NoOpNotificationPermissionChecker(),
                NoOpNotificationPermissionRequester(),
                sink
            )
            val selected = dueDateToUtcMillis("2026-08-01")!!
            settings.onDateSelected(selected)
            settings.onRecurrenceDetailChanged(RecurrenceState.Weekly(everyNWeeks = 2))
            testScheduler.advanceUntilIdle()
            (settings.uiState.value as MainTaskSettingsUiState.Ready).initialDateMillis shouldBe selected
            val saved = requireNotNull(result)
            saved.dueDate shouldBe "2026-08-01"
            saved.recurrence shouldBe "FREQ=WEEKLY;INTERVAL=2"
            val reopened =
                MainTaskSettingsViewModel(
                    saved.mainTaskId,
                    saved.dueDate,
                    saved.recurrence,
                    saved.isNotificationEnabled,
                    NoOpNotificationPermissionChecker(),
                    NoOpNotificationPermissionRequester(),
                    sink
                )
            val state = reopened.uiState.value as MainTaskSettingsUiState.Ready
            state.initialDateMillis shouldBe selected
            state.selectedDueDate shouldBe saved.dueDate
            state.recurrenceState shouldBe RecurrenceState.Weekly(everyNWeeks = 2)
        }
    }

    test("weekly selections advance the due date and clearing the last day restores the due weekday fallback") {
        runTest(dispatcher) {
            var result: TaskSettingsChanges? = null
            val settings = MainTaskSettingsViewModel(
                "draft",
                "2026-12-31",
                "FREQ=WEEKLY;INTERVAL=2",
                false,
                NoOpNotificationPermissionChecker(),
                NoOpNotificationPermissionRequester(),
                TaskSettingsResultSink { result = it }
            )

            settings.onWeekdayToggled(DayOfWeek.SATURDAY)
            testScheduler.advanceUntilIdle()
            requireNotNull(result).recurrence shouldBe "FREQ=WEEKLY;INTERVAL=2;BYDAY=TH,SA"
            requireNotNull(result).dueDate shouldBe "2026-12-31"

            settings.onWeekdayToggled(DayOfWeek.THURSDAY)
            testScheduler.advanceUntilIdle()
            requireNotNull(result).recurrence shouldBe "FREQ=WEEKLY;INTERVAL=2;BYDAY=SA"
            requireNotNull(result).dueDate shouldBe "2027-01-02"

            settings.onDateSelected(requireNotNull(dueDateToUtcMillis("2027-01-04")))
            testScheduler.advanceUntilIdle()
            requireNotNull(result).dueDate shouldBe "2027-01-09"

            settings.onWeekdayToggled(DayOfWeek.SATURDAY)
            testScheduler.advanceUntilIdle()
            requireNotNull(result).recurrence shouldBe "FREQ=WEEKLY;INTERVAL=2"
            requireNotNull(result).dueDate shouldBe "2027-01-09"
        }
    }

    test("clearing the date also clears the recurrence and disables the reminder control") {
        runTest(dispatcher) {
            var result: TaskSettingsChanges? = null
            val settings = MainTaskSettingsViewModel(
                "draft",
                "2026-12-31",
                "FREQ=WEEKLY;INTERVAL=2;BYDAY=TH,SA",
                true,
                NoOpNotificationPermissionChecker(),
                NoOpNotificationPermissionRequester(),
                TaskSettingsResultSink { result = it }
            )

            settings.onDateCleared()
            testScheduler.advanceUntilIdle()
            val state = settings.uiState.value as MainTaskSettingsUiState.Ready
            state.initialDateMillis shouldBe null
            state.recurrenceState shouldBe RecurrenceState.Off
            state.isNotificationToggleEnabled shouldBe false
            requireNotNull(result).dueDate shouldBe ""
            requireNotNull(result).recurrence shouldBe ""
        }
    }
})
