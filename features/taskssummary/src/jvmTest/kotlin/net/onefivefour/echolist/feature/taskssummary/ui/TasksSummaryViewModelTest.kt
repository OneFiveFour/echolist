package net.onefivefour.echolist.feature.taskssummary.ui

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.core.tasks.domain.repository.DueTasksRepository

@OptIn(ExperimentalCoroutinesApi::class)
class TasksSummaryViewModelTest : FunSpec({
    val dispatcher = StandardTestDispatcher()
    beforeSpec { Dispatchers.setMain(dispatcher) }
    afterSpec { Dispatchers.resetMain() }
    val task = DatedTask("task", "Water plants", LocalDate(2026, 12, 14), isRecurring = true)
    val home = DueTaskGroup("home", "Plants", "Personal / Home", listOf(task))
    val other = DueTaskGroup("work", "Launch", "Projects", listOf(task.copy(id = "other", dueDate = LocalDate(2026, 12, 18))))

    test("sorts source lists by their earliest date and replaces a completed recurrence using the server result") {
        runTest(dispatcher) {
            val repository = FakeDueTasksRepository(Result.success(listOf(other, home)))
            val nextOccurrence = task.copy(dueDate = LocalDate(2026, 12, 21))
            val updated = home.copy(tasks = listOf(nextOccurrence))
            repository.completionResult = Result.success(updated)
            val viewModel = TasksSummaryViewModel(repository)
            advanceUntilIdle()
            viewModel.uiState.value.groups shouldBe listOf(home, other)

            viewModel.completeTask(home.taskListId, task)
            viewModel.completeTask(home.taskListId, task)
            advanceUntilIdle()

            repository.completedDates shouldBe listOf(task.dueDate)
            viewModel.uiState.value.groups shouldBe listOf(other, updated)
        }
    }

    test("keeps a failed task available for retry and removes its group after the last task is completed") {
        runTest(dispatcher) {
            val repository = FakeDueTasksRepository(Result.success(listOf(home)))
            val viewModel = TasksSummaryViewModel(repository)
            advanceUntilIdle()

            viewModel.completeTask(home.taskListId, task)
            advanceUntilIdle()
            viewModel.uiState.value.failedTaskIdsByList shouldBe mapOf(home.taskListId to task.id)
            viewModel.uiState.value.groups shouldBe listOf(home)

            repository.completionResult = Result.success(home.copy(tasks = emptyList()))
            viewModel.completeTask(home.taskListId, task)
            advanceUntilIdle()
            viewModel.uiState.value.failedTaskIdsByList shouldBe emptyMap()
            viewModel.uiState.value.groups shouldBe emptyList()
        }
    }

    test("retries a failed load") {
        runTest(dispatcher) {
            val repository = FakeDueTasksRepository(Result.failure(IllegalStateException("offline")))
            val viewModel = TasksSummaryViewModel(repository)
            advanceUntilIdle()
            viewModel.uiState.value.hasLoadError shouldBe true

            repository.listResult = Result.success(listOf(home))
            viewModel.retryLoad()
            advanceUntilIdle()
            viewModel.uiState.value.hasLoadError shouldBe false
            viewModel.uiState.value.groups shouldBe listOf(home)
        }
    }
})

private class FakeDueTasksRepository(var listResult: Result<List<DueTaskGroup>>) : DueTasksRepository {
    var completionResult: Result<DueTaskGroup> = Result.failure(IllegalStateException("offline"))
    val completedDates = mutableListOf<LocalDate>()

    override suspend fun listDueTasks(): Result<List<DueTaskGroup>> = listResult

    override suspend fun completeTask(taskListId: String, taskId: String, dueDate: LocalDate): Result<DueTaskGroup> {
        completedDates.add(dueDate)
        return completionResult
    }
}
