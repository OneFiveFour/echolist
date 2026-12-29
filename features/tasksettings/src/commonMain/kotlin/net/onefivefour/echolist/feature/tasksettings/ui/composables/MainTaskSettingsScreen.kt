package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.window.core.layout.WindowSizeClass
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.components.ElNavigationScaffold
import net.onefivefour.echolist.core.designsystem.ui.components.ElPill
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_applies_on_return
import net.onefivefour.echolist.feature.tasksettings.resources.settings_no_due_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_scope
import net.onefivefour.echolist.feature.tasksettings.resources.settings_task_fallback
import net.onefivefour.echolist.feature.tasksettings.resources.settings_title
import net.onefivefour.echolist.feature.tasksettings.ui.MainTaskSettingsUiState
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceInterval
import net.onefivefour.echolist.feature.tasksettings.ui.RecurrenceState
import net.onefivefour.echolist.feature.tasksettings.ui.composables.SettingsDueDate
import net.onefivefour.echolist.feature.tasksettings.ui.SettingsRecurrence
import net.onefivefour.echolist.feature.tasksettings.ui.composables.SettingsReminder
import org.jetbrains.compose.resources.stringResource

private val dueDateFormat = LocalDate.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED)
    chars(", ")
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    chars(" ")
    day(Padding.NONE)
}

@Composable
internal fun MainTaskSettingsScreen(
    uiState: MainTaskSettingsUiState,
    taskListTitle: String,
    mainTaskTitle: String,
    onBack: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onDateCleared: () -> Unit,
    onRecurrenceIntervalSelected: (RecurrenceInterval) -> Unit,
    onRecurrenceDetailChanged: (RecurrenceState) -> Unit,
    onWeekdayToggled: (DayOfWeek) -> Unit,
    onNotificationToggleChanged: (Boolean) -> Unit
) {
    val hasSideBySideCards = EchoListTheme
        .adaptiveInfo
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND)

    val sidePadding = when {
        hasSideBySideCards -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
        EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
        else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
    }

    val selectedDate = uiState.selectedDueDate
    val dueDateLabel = selectedDate?.format(dueDateFormat) ?: stringResource(Res.string.settings_no_due_date)
    val recurrenceLabel = recurrenceIntervalLabel(uiState.recurrenceState.interval)
    val taskTitle = mainTaskTitle.ifBlank { stringResource(Res.string.settings_task_fallback) }
    val isReminderOn = uiState.isNotificationEnabled && uiState.isNotificationToggleEnabled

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
                    SettingsCards(
                        hasSideBySideCards = hasSideBySideCards,
                        dueDateCard = { modifier ->
                            SettingsDueDate(
                                selectedDate = selectedDate,
                                dueDateLabel = dueDateLabel,
                                onDateSelected = onDateSelected,
                                onDateCleared = onDateCleared,
                                modifier = modifier
                            )
                        },
                        recurrenceCards = { modifier ->
                            Column(
                                modifier = modifier,
                                verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
                            ) {
                                SettingsRecurrence(
                                    uiState = uiState,
                                    recurrenceLabel = recurrenceLabel,
                                    hasWideCard = hasSideBySideCards,
                                    onIntervalSelected = onRecurrenceIntervalSelected,
                                    onRecurrenceDetailChanged = onRecurrenceDetailChanged,
                                    onWeekdayToggled = onWeekdayToggled
                                )
                                SettingsReminder(
                                    isReminderOn = isReminderOn,
                                    canToggleReminder = uiState.isNotificationToggleEnabled,
                                    onReminderChanged = onNotificationToggleChanged
                                )
                            }
                        }
                    )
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
private fun SettingsCards(
    hasSideBySideCards: Boolean,
    dueDateCard: @Composable (Modifier) -> Unit,
    recurrenceCards: @Composable (Modifier) -> Unit
) {
    val movableDueDateCard = remember {
        movableContentOf { content: @Composable (Modifier) -> Unit, modifier: Modifier -> content(modifier) }
    }
    val movableRecurrenceCards = remember {
        movableContentOf { content: @Composable (Modifier) -> Unit, modifier: Modifier -> content(modifier) }
    }

    if (hasSideBySideCards) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)
        ) {
            movableDueDateCard(dueDateCard, Modifier.weight(0.45f))
            movableRecurrenceCards(recurrenceCards, Modifier.weight(0.55f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l)) {
            movableDueDateCard(dueDateCard, Modifier.fillMaxWidth())
            movableRecurrenceCards(recurrenceCards, Modifier.fillMaxWidth())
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
