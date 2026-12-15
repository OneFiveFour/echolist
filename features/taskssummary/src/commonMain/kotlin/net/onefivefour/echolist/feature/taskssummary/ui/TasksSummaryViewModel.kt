package net.onefivefour.echolist.feature.taskssummary.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import net.onefivefour.echolist.core.tasks.domain.repository.DueTasksRepository

internal class TasksSummaryViewModel(
    private val dueTasksRepository: DueTasksRepository
) : ViewModel() {
    val uiState: StateFlow<TasksSummaryUiState>
        field = MutableStateFlow(TasksSummaryUiState())

    init {
        load()
    }

    fun retryLoad() {
        if (uiState.value.hasLoadError) {
            load()
        }
    }

    private fun load() {
        uiState.update { it.copy(isLoading = true, hasLoadError = false) }
        viewModelScope.launch {
            val result = dueTasksRepository.listDueTasks()
            uiState.update {
                it.copy(
                    isLoading = false,
                    groups = result.getOrDefault(emptyList()).orderedByDueDate(),
                    hasLoadError = result.isFailure
                )
            }
        }
    }

    fun completeTask(taskListId: String, task: DatedTask) {
        val current = uiState.value
        if (taskListId in current.completingTaskIdsByList) {
            return
        }
        if (current.groups.none { it.taskListId == taskListId && task in it.tasks }) {
            return
        }

        uiState.update {
            it.copy(
                completingTaskIdsByList = it.completingTaskIdsByList + (taskListId to task.id),
                failedTaskIdsByList = it.failedTaskIdsByList - taskListId
            )
        }
        viewModelScope.launch {
            val result = dueTasksRepository.completeTask(taskListId, task.id, task.dueDate)
            uiState.update { state ->
                val updatedGroup = result.getOrNull()
                state.copy(
                    groups = when (updatedGroup) {
                        null -> state.groups
                        else -> state.groups.map {
                            when {
                                it.taskListId == taskListId -> updatedGroup
                                else -> it
                            }
                        }
                            .orderedByDueDate()
                    },
                    completingTaskIdsByList = state.completingTaskIdsByList - taskListId,
                    failedTaskIdsByList = when {
                        result.isFailure -> state.failedTaskIdsByList + (taskListId to task.id)
                        else -> state.failedTaskIdsByList
                    }
                )
            }
        }
    }
}

private fun List<DueTaskGroup>.orderedByDueDate(): List<DueTaskGroup> =
    filter { it.tasks.isNotEmpty() }.sortedBy { it.tasks.first().dueDate }
