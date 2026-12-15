package net.onefivefour.echolist.core.tasks.data.repository

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.data.source.network.FakeTaskListRemoteDataSource
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.data.FakeDirectoryChangeNotifier
import tasks.v1.CompleteTaskRequest
import tasks.v1.CompleteTaskResponse
import tasks.v1.CompleteTaskResponse.Outcome
import tasks.v1.GetTaskListResponse
import tasks.v1.ListUpcomingMainTasksResponse
import tasks.v1.MainTask
import tasks.v1.TaskList
import tasks.v1.UpcomingMainTask

class DueTasksRepositoryTest : FunSpec({
    val overdue = MainTask(id = "overdue", description = "Review budget", due_date = "2026-12-10")
    val recurring = MainTask(
        id = "recurring", description = "Water plants", due_date = "2026-12-20", recurrence = "FREQ=WEEKLY"
    )
    val taskList = TaskList(
        id = "home", parent_dir = "Personal/Home", title = "Household", is_auto_delete = true,
        tasks = listOf(
            recurring,
            MainTask(id = "undated"),
            MainTask(id = "done", is_done = true, due_date = "2026-12-12"),
            overdue
        )
    )
    val overdueRow = DatedTask(overdue.id, overdue.description, LocalDate(2026, 12, 10), isRecurring = false)
    val recurringRow = DatedTask(recurring.id, recurring.description, LocalDate(2026, 12, 20), isRecurring = true)

    test("groups tasks and source metadata from one global query without fetching individual lists") {
        val rootTask = UpcomingMainTask(
            task_id = "invoice",
            title = "Send invoice",
            due_date = "2026-12-11",
            task_list_id = "root",
            is_recurring = false,
            task_list_title = "Finance",
            parent_dir = ""
        )
        val recurringTask = UpcomingMainTask(
            task_id = recurring.id,
            title = recurring.description,
            due_date = recurring.due_date,
            task_list_id = taskList.id,
            is_recurring = true,
            task_list_title = taskList.title,
            parent_dir = taskList.parent_dir
        )
        val overdueTask = recurringTask.copy(
            task_id = overdue.id,
            title = overdue.description,
            due_date = overdue.due_date,
            is_recurring = false
        )
        val source = FakeTaskListRemoteDataSource().apply {
            listUpcomingMainTasksResult = Result.success(
                ListUpcomingMainTasksResponse(tasks = listOf(recurringTask, rootTask, overdueTask))
            )
        }
        val repository = DueTasksRepositoryImpl(
            TaskListRepositoryImpl(source, Dispatchers.Unconfined, FakeDirectoryChangeNotifier())
        )

        repository.listDueTasks().getOrThrow() shouldBe listOf(
            DueTaskGroup(taskList.id, taskList.title, taskList.parent_dir, listOf(overdueRow, recurringRow)),
            DueTaskGroup(
                "root", "Finance", "",
                listOf(DatedTask("invoice", "Send invoice", LocalDate(2026, 12, 11), isRecurring = false))
            )
        )
        source.lastUpcomingRequest?.from_date shouldBe "0000-01-01"
        source.lastGetRequest shouldBe null
    }

    test("ignores an already advanced occurrence and preserves other tasks when completing the current one") {
        val nextDate = LocalDate(2026, 12, 27)
        val advancedTask = recurring.copy(due_date = nextDate.toString())
        val source = FakeTaskListRemoteDataSource().apply {
            getTaskListResult = Result.success(GetTaskListResponse(task_list = taskList))
            completeTaskResult = Result.success(CompleteTaskResponse(outcome = Outcome.NO_CHANGE, task = recurring))
        }
        val notifier = FakeDirectoryChangeNotifier()
        val repository = DueTasksRepositoryImpl(TaskListRepositoryImpl(source, Dispatchers.Unconfined, notifier))

        repository.completeTask(taskList.id, recurring.id, LocalDate(2026, 12, 13)).getOrThrow().tasks shouldBe
            listOf(overdueRow, recurringRow)
        source.lastCompleteRequest?.expected_due_date shouldBe "2026-12-13"
        notifier.emissions shouldBe emptyList()

        source.completeTaskResult = Result.success(
            CompleteTaskResponse(outcome = Outcome.COMPLETED, task = advancedTask, parent_dir = taskList.parent_dir)
        )
        source.getTaskListResult = Result.success(
            GetTaskListResponse(task_list = taskList.copy(tasks = listOf(overdue, advancedTask)))
        )
        repository.completeTask(taskList.id, recurring.id, recurringRow.dueDate).getOrThrow().tasks shouldBe
            listOf(overdueRow, recurringRow.copy(dueDate = nextDate))
        source.lastCompleteRequest shouldBe CompleteTaskRequest(taskList.id, recurring.id, "2026-12-20")
        source.lastUpdateRequest shouldBe null
        notifier.emissions shouldBe listOf("Personal/Home")
    }

    test("honors auto-delete for a completed one-time task") {
        val remainingTasks = taskList.tasks.filterNot { it.id == overdue.id }
        val source = FakeTaskListRemoteDataSource().apply {
            getTaskListResult = Result.success(GetTaskListResponse(task_list = taskList.copy(tasks = remainingTasks)))
            completeTaskResult = Result.success(CompleteTaskResponse(outcome = Outcome.DELETED))
        }
        val repository = DueTasksRepositoryImpl(
            TaskListRepositoryImpl(source, Dispatchers.Unconfined, FakeDirectoryChangeNotifier())
        )

        repository.completeTask(taskList.id, overdue.id, overdueRow.dueDate).getOrThrow().tasks shouldBe
            listOf(recurringRow)
        source.lastCompleteRequest?.task_id shouldBe overdue.id
        source.lastGetRequest?.id shouldBe taskList.id
        source.lastUpdateRequest shouldBe null
    }
})
