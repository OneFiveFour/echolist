package net.onefivefour.echolist.feature.tasksettings.ui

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_applies_on_return
import net.onefivefour.echolist.feature.tasksettings.resources.settings_scope
import net.onefivefour.echolist.feature.tasksettings.resources.settings_task_fallback
import net.onefivefour.echolist.feature.tasksettings.resources.settings_title
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceInterval
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.RecurrenceState
import net.onefivefour.echolist.feature.tasksettings.ui.recurrence.recurrenceIntervalLabel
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
    val windowSize = EchoListTheme.adaptiveInfo.windowSizeClass
    val isDesktop = windowSize.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val hasSideBySideCards = windowSize.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND)
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val sidePadding = when {
        hasSideBySideCards -> dimensions.xxxl + dimensions.xxl
        isDesktop -> dimensions.xxl
        else -> dimensions.l + dimensions.xs
    }
    val readyState = uiState as? MainTaskSettingsUiState.Ready
    val selectedDate = readyState?.selectedDueDate?.toLocalDateOrNull()
    val dueDateLabel = settingsDueDateLabel(selectedDate)
    val recurrenceLabel = recurrenceIntervalLabel(readyState?.recurrenceState?.interval ?: RecurrenceInterval.Off)
    val taskTitle = mainTaskTitle.ifBlank { stringResource(Res.string.settings_task_fallback) }
    val isReminderOn = readyState?.let { it.isNotificationEnabled && it.isNotificationToggleEnabled } == true

    ElNavigationScaffold(
        isDesktop = isDesktop,
        navigation = {
            if (isDesktop) {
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
                    isDesktop = isDesktop,
                    modifier = Modifier.fillMaxWidth().padding(
                        start = sidePadding,
                        end = sidePadding,
                        top = if (isDesktop) dimensions.xxxl + dimensions.m else dimensions.xxxl,
                        bottom = if (isDesktop) dimensions.xl else dimensions.m
                    )
                )
                HorizontalDivider(thickness = dimensions.borderWidth, color = colors.outlineVariant)
                if (readyState == null) {
                    CircularProgressIndicator(modifier = Modifier.padding(sidePadding), color = colors.primary)
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                start = sidePadding,
                                end = sidePadding,
                                top = if (isDesktop) dimensions.xxl else dimensions.xl - dimensions.xs,
                                bottom = dimensions.buttonMinHeight + dimensions.xxxl
                            ),
                        verticalArrangement = Arrangement.spacedBy(dimensions.l)
                    ) {
                        SchedulingContext(taskTitle)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            maxItemsInEachRow = if (hasSideBySideCards) 2 else 1,
                            horizontalArrangement = Arrangement.spacedBy(dimensions.l),
                            verticalArrangement = Arrangement.spacedBy(dimensions.l)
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
                                verticalArrangement = Arrangement.spacedBy(dimensions.l)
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
                    .padding(end = dimensions.xl, bottom = dimensions.xl)
            )
        }
    }
}

@Composable
private fun SettingsHeading(isDesktop: Boolean, modifier: Modifier = Modifier) {
    val colors = EchoListTheme.materialColors
    val dimensions = EchoListTheme.dimensions
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    val titleStyle = if (isDesktop) EchoListTheme.typography.displaySmall else EchoListTheme.typography.headlineSmall
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(dimensions.m),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensions.xs)) {
            Text(
                text = stringResource(Res.string.settings_scope),
                style = EchoListTheme.typography.labelSmall,
                color = taskColor
            )
            Text(
                text = stringResource(Res.string.settings_title),
                modifier = Modifier.semantics { heading() },
                style = titleStyle,
                color = colors.onBackground
            )
        }
        if (isDesktop) {
            ElPill(background = taskColor.copy(alpha = 0.13f), contentColor = taskColor) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(dimensions.m))
                Text(
                    text = stringResource(Res.string.settings_applies_on_return),
                    modifier = Modifier.padding(start = dimensions.xs),
                    style = EchoListTheme.typography.labelSmall
                )
            }
        }
    }
}
