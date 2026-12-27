package net.onefivefour.echolist.feature.reminderssummary.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

@Composable
fun RemindersSummaryFeature(
    navToBrowse: () -> Unit,
    navToDue: () -> Unit,
    onBack: () -> Unit
) {
    val viewModel = koinViewModel<RemindersSummaryViewModel>()
    val remindersUiState by viewModel.uiState.collectAsStateWithLifecycle()
    val today by produceState(Clock.System.todayIn(TimeZone.currentSystemDefault())) {
        while (true) {
            value = Clock.System.todayIn(TimeZone.currentSystemDefault())
            delay(1.minutes)
        }
    }

    RemindersSummaryScreen(
        remindersUiState = remindersUiState,
        today = today,
        navToBrowse = navToBrowse,
        navToDue = navToDue,
        onBack = onBack,
        onToggle = viewModel::setEnabled,
        onRetry = viewModel::load
    )
}
