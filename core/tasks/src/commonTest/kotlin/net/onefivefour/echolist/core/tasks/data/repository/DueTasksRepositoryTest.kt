package net.onefivefour.echolist.core.tasks.data.repository

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.data.source.network.FakeTaskListRemoteDataSource
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.data.FakeDirectoryChangeNotifier
import tasks.v1.GetTaskListResponse
import tasks.v1.ListUpcomingMainTasksResponse
import tasks.v1.MainTask
import tasks.v1.TaskList
import tasks.v1.UpdateTaskListResponse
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

    test("queries dated tasks globally and reads their source list for current open tasks and folder context") {
        val source = FakeTaskListRemoteDataSource().apply {
            listUpcomingMainTasksResult = Result.success(
                ListUpcomingMainTasksResponse(
                    tasks = listOf(
                        UpcomingMainTask(task_id = overdue.id, tasklist_id = taskList.id, due_date = overdue.due_date),
                        UpcomingMainTask(task_id = recurring.id, tasklist_id = taskList.id, due_date = recurring.due_date)
                    )
                )
            )
            getTaskListResult = Result.success(GetTaskListResponse(task_list = taskList))
        }
        val repository = DueTasksRepositoryImpl(
            TaskListRepositoryImpl(source, Dispatchers.Unconfined, FakeDirectoryChangeNotifier())
        )

        repository.listDueTasks().getOrThrow() shouldBe listOf(
            DueTaskGroup(taskList.id, taskList.title, taskList.parent_dir, listOf(overdueRow, recurringRow))
        )
        source.lastUpcomingRequest?.from_date shouldBe "0000-01-01"
        source.lastGetRequest?.id shouldBe taskList.id
    }

    test("ignores an already advanced occurrence and preserves other tasks when completing the current one") {
        val nextDate = LocalDate(2026, 12, 27)
        val source = FakeTaskListRemoteDataSource().apply {
            getTaskListResult = Result.success(GetTaskListResponse(task_list = taskList))
            updateTaskListResult = Result.success(
                UpdateTaskListResponse(
                    task_list = taskList.copy(tasks = listOf(overdue, recurring.copy(due_date = nextDate.toString())))
                )
            )
        }
        val notifier = FakeDirectoryChangeNotifier()
        val repository = DueTasksRepositoryImpl(TaskListRepositoryImpl(source, Dispatchers.Unconfined, notifier))

        repository.completeTask(taskList.id, recurring.id, LocalDate(2026, 12, 13)).getOrThrow()
        source.lastUpdateRequest shouldBe null

        repository.completeTask(taskList.id, recurring.id, recurringRow.dueDate).getOrThrow().tasks shouldBe
            listOf(overdueRow, recurringRow.copy(dueDate = nextDate))
        val update = requireNotNull(source.lastUpdateRequest)
        update.is_auto_delete shouldBe true
        update.tasks shouldBe taskList.tasks.map { if (it.id == recurring.id) it.copy(is_done = true) else it }
        notifier.emissions shouldBe listOf("Personal/Home")
    }

    test("honors auto-delete for a completed one-time task") {
        val remainingTasks = taskList.tasks.filterNot { it.id == overdue.id }
        val source = FakeTaskListRemoteDataSource().apply {
            getTaskListResult = Result.success(GetTaskListResponse(task_list = taskList))
            updateTaskListResult = Result.success(UpdateTaskListResponse(task_list = taskList.copy(tasks = remainingTasks)))
        }
        val repository = DueTasksRepositoryImpl(
            TaskListRepositoryImpl(source, Dispatchers.Unconfined, FakeDirectoryChangeNotifier())
        )

        repository.completeTask(taskList.id, overdue.id, overdueRow.dueDate).getOrThrow().tasks shouldBe
            listOf(recurringRow)
        source.lastUpdateRequest?.tasks shouldBe remainingTasks
    }
})
