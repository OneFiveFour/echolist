package net.onefivefour.echolist.feature.taskssummary.ui

import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup

internal data class TasksSummaryUiState(
    val isLoading: Boolean = true,
    val groups: List<DueTaskGroup> = emptyList(),
    val completingTaskIdsByList: Map<String, String> = emptyMap(),
    val hasLoadError: Boolean = false,
    val failedTaskIdsByList: Map<String, String> = emptyMap()
)
