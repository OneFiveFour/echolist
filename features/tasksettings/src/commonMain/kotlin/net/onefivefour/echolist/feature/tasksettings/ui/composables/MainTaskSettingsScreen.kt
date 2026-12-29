package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.window.core.layout.WindowSizeClass
import kotlinx.datetime.DayOfWeek
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElNavigationScaffold
import net.onefivefour.echolist.core.designsystem.ui.components.ElPill
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.components.ElLoadingIndicator
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_applies_on_return
import net.onefivefour.echolist.feature.tasksettings.resources.settings_scope
import net.onefivefour.echolist.feature.tasksettings.resources.settings_task_fallback
import net.onefivefour.echolist.feature.tasksettings.resources.settings_title
import net.onefivefour.echolist.feature.tasksettings.ui.MainTaskSettingsUiState
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceInterval
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceState
import net.onefivefour.echolist.feature.tasksettings.ui.composables.SettingsDueDate
import net.onefivefour.echolist.feature.tasksettings.ui.SettingsRecurrence
import net.onefivefour.echolist.feature.tasksettings.ui.composables.SettingsReminder
import net.onefivefour.echolist.feature.tasksettings.ui.composables.settingsDueDateLabel
import net.onefivefour.echolist.feature.tasksettings.ui.toLocalDateOrNull
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainTaskSettingsScreen(
    uiState: MainTaskSettingsUiState,
    taskListTitle: String,
    mainTaskTitle: String,
    onBack: () -> Unit,
    onDateSelected: (Long) -> Unit,
    onDateCleared: () -> Unit,
    onRecurrenceIntervalSelected: (RecurrenceInterval) -> Unit,
    onRecurrenceDetailChanged: (RecurrenceState) -> Unit,
    onWeekdayToggled: (DayOfWeek) -> Unit,
    onNotificationToggleChanged: (Boolean) -> Unit
) {
    val hasSideBySideCards = EchoListTheme.adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND)
    val sidePadding = when {
        hasSideBySideCards -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }
    val readyState = uiState as? MainTaskSettingsUiState.Ready
    val selectedDate = readyState?.selectedDueDate?.toLocalDateOrNull()
    val dueDateLabel = settingsDueDateLabel(selectedDate)
    val recurrenceLabel =
        recurrenceIntervalLabel(readyState?.recurrenceState?.interval ?: RecurrenceInterval.Off)
    val taskTitle = mainTaskTitle.ifBlank { stringResource(Res.string.settings_task_fallback) }
    val isReminderOn = readyState?.let { it.isNotificationEnabled && it.isNotificationToggleEnabled } == true

    ElNavigationScaffold(
        navigation = {
            if (EchoListTheme.isDesktop) {
                SettingsSidebar(
                    taskListTitle = taskListTitle,
                    mainTaskTitle = taskTitle,
                    dueDateLabel = dueDateLabel,
                    recurrenceLabel = recurrenceLabel,
                    isReminderOn = isReminderOn
                )
            }
        }
    ) {
        Box(Modifier.fillMaxSize().imePadding()) {
            Column(Modifier.fillMaxSize()) {
                SettingsHeading(
                    modifier = Modifier.fillMaxWidth().padding(
                        start = sidePadding,
                        end = sidePadding,
                        top = when {
                            EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.m
                            else -> EchoListTheme.dimensions.xxxl
                        },
                        bottom = when {
                            EchoListTheme.isDesktop -> EchoListTheme.dimensions.xl
                            else -> EchoListTheme.dimensions.m
                        }
                    )
                )
                ElHorizontalDivider()
                if (readyState == null) {
                    ElLoadingIndicator(modifier = Modifier.padding(sidePadding))
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                start = sidePadding,
                                end = sidePadding,
                                top = when {
                                    EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
                                    else -> EchoListTheme.dimensions.xl - EchoListTheme.dimensions.xs
                                },
                                bottom = EchoListTheme.dimensions.buttonMinHeight + EchoListTheme.dimensions.xxxl
                            ),
                        verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
                    ) {
                        SchedulingContext(taskTitle)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = if (hasSideBySideCards) 2 else 1,
                            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l),
                            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
                        ) {
                            SettingsDueDate(
                                selectedDate = selectedDate,
                                dueDateLabel = dueDateLabel,
                                onDateSelected = onDateSelected,
                                onDateCleared = onDateCleared,
                                modifier = Modifier.weight(0.45f)
                            )
                            Column(
                                modifier = Modifier.weight(0.55f),
                                verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
                            ) {
                                SettingsRecurrence(
                                    uiState = readyState,
                                    recurrenceLabel = recurrenceLabel,
                                    hasWideCard = hasSideBySideCards,
                                    onIntervalSelected = onRecurrenceIntervalSelected,
                                    onRecurrenceDetailChanged = onRecurrenceDetailChanged,
                                    onWeekdayToggled = onWeekdayToggled
                                )
                                SettingsReminder(
                                    isReminderOn = isReminderOn,
                                    canToggleReminder = readyState.isNotificationToggleEnabled,
                                    onReminderChanged = onNotificationToggleChanged
                                )
                            }
                        }
                    }
                }
            }

            ElBackButton(
                onBack = onBack,
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(end = EchoListTheme.dimensions.xl, bottom = EchoListTheme.dimensions.xl)
            )
        }
    }
}

@Composable
private fun SettingsHeading(modifier: Modifier = Modifier) {
    val titleStyle = when {
        EchoListTheme.isDesktop -> EchoListTheme.typography.displaySmall
        else -> EchoListTheme.typography.headlineSmall
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)) {
            Text(
                text = stringResource(Res.string.settings_scope),
                style = EchoListTheme.typography.labelSmall,
                color = EchoListTheme.echoListColorScheme.taskColor
            )
            Text(
                text = stringResource(Res.string.settings_title),
                modifier = Modifier.semantics { heading() },
                style = titleStyle,
                color = EchoListTheme.materialColors.onBackground
            )
        }
        if (EchoListTheme.isDesktop) {
            ElPill(background = EchoListTheme.echoListColorScheme.taskColor.copy(alpha = 0.13f), contentColor = EchoListTheme.echoListColorScheme.taskColor) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(EchoListTheme.dimensions.m))
                Text(
                    text = stringResource(Res.string.settings_applies_on_return),
                    modifier = Modifier.padding(start = EchoListTheme.dimensions.xs),
                    style = EchoListTheme.typography.labelSmall
                )
            }
        }
    }
}
