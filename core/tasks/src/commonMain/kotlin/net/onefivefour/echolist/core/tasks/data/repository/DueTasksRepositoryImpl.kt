package net.onefivefour.echolist.core.tasks.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.tasks.domain.completeTaskOccurrence
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.core.tasks.domain.model.TaskList
import net.onefivefour.echolist.core.tasks.domain.repository.DueTasksRepository
import net.onefivefour.echolist.core.tasks.domain.repository.TaskListRepository

internal class DueTasksRepositoryImpl(
    private val taskListRepository: TaskListRepository
) : DueTasksRepository {
    // The backend writes the whole list. Serialize overview read/modify/write operations.
    private val completionMutex = Mutex()

    override suspend fun listDueTasks(): Result<List<DueTaskGroup>> = try {
        // The global query takes an inclusive cutoff in YYYY-MM-DD. Include past dates too.
        val entries = taskListRepository.listUpcomingMainTasks(LocalDate(0, 1, 1)).getOrThrow()
        val groups = entries.map { it.taskListId }.distinct().map { taskListId ->
            taskListRepository.getTaskList(taskListId).getOrThrow().toDueTaskGroup()
        }
        Result.success(groups.filter { it.tasks.isNotEmpty() })
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun completeTask(taskListId: String, taskId: String, dueDate: LocalDate): Result<DueTaskGroup> =
        completionMutex.withLock {
            taskListRepository.completeTaskOccurrence(taskListId, taskId, dueDate.toString())
                .mapCatching { it.toDueTaskGroup() }
        }
}

private fun TaskList.toDueTaskGroup(): DueTaskGroup = DueTaskGroup(
    taskListId = id,
    taskListName = name,
    parentDir = parentDir,
    tasks = tasks.filter { !it.isDone && it.dueDate.isNotEmpty() }.map { task ->
        DatedTask(
            id = task.id,
            title = task.description,
            dueDate = LocalDate.parse(task.dueDate),
            isRecurring = task.recurrence.isNotBlank()
        )
    }.sortedBy { it.dueDate }
)
