package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_no_reminder
import net.onefivefour.echolist.feature.tasksettings.resources.settings_on
import net.onefivefour.echolist.feature.tasksettings.resources.settings_remind_on_due_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_reminder
import net.onefivefour.echolist.feature.tasksettings.resources.settings_reminder_disabled_description
import net.onefivefour.echolist.feature.tasksettings.resources.settings_reminder_enabled_description
import net.onefivefour.echolist.feature.tasksettings.resources.settings_reminder_needs_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_stay_quiet
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsReminder(
    isReminderOn: Boolean,
    canToggleReminder: Boolean,
    onReminderChanged: (Boolean) -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val reminderLabel = stringResource(Res.string.settings_reminder)
    val value = if (isReminderOn) Res.string.settings_remind_on_due_date else Res.string.settings_no_reminder
    SettingsSection(
        number = "03",
        label = reminderLabel,
        value = stringResource(value),
        action = {
            Switch(
                checked = isReminderOn,
                enabled = canToggleReminder,
                onCheckedChange = onReminderChanged,
                modifier = Modifier.semantics { contentDescription = reminderLabel },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.surface,
                    checkedTrackColor = EchoListTheme.echoListColorScheme.taskColor,
                    uncheckedThumbColor = colors.surface,
                    uncheckedTrackColor = colors.surfaceVariant,
                    uncheckedBorderColor = colors.outlineVariant
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dimensions.l),
            horizontalArrangement = Arrangement.spacedBy(dimensions.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScheduleIcon(Icons.Outlined.Schedule)
            SettingsReminderNote(isReminderOn, canToggleReminder)
        }
    }
}

@Composable
private fun SettingsReminderNote(isReminderOn: Boolean, canToggleReminder: Boolean) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val detail = when {
        !canToggleReminder -> Res.string.settings_reminder_needs_date
        isReminderOn -> Res.string.settings_reminder_enabled_description
        else -> Res.string.settings_reminder_disabled_description
    }
    Column(verticalArrangement = Arrangement.spacedBy(dimensions.xxs)) {
        Text(
            text = stringResource(if (isReminderOn) Res.string.settings_on else Res.string.settings_stay_quiet),
            style = EchoListTheme.typography.labelMedium,
            color = colors.onSurface
        )
        Text(
            text = stringResource(detail),
            style = EchoListTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}
