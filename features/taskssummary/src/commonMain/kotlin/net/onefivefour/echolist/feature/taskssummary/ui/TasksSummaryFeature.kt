package net.onefivefour.echolist.feature.taskssummary.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TasksSummaryFeature(onBack: () -> Unit) {
    val viewModel = koinViewModel<TasksSummaryViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TasksSummaryOverview(
        uiState = uiState,
        onBack = onBack,
        onRetryLoad = viewModel::retryLoad,
        onCompleteTask = viewModel::completeTask
    )
}
