package net.onefivefour.echolist.feature.tasksettings.ui.composables

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasksettings.resources.Res
import net.onefivefour.echolist.feature.tasksettings.resources.settings_clear_date
import net.onefivefour.echolist.feature.tasksettings.resources.settings_due_date
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsDueDate(
    selectedDate: LocalDate?,
    dueDateLabel: String,
    onDateSelected: (LocalDate) -> Unit,
    onDateCleared: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSection(
        number = "01",
        label = stringResource(Res.string.settings_due_date),
        value = dueDateLabel,
        modifier = modifier,
        action = {
            if (selectedDate != null) {
                Button(
                    onClick = onDateCleared,
                    shape = EchoListTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EchoListTheme.materialColors.surfaceVariant,
                        contentColor = EchoListTheme.materialColors.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(
                        horizontal = EchoListTheme.dimensions.m,
                        vertical = EchoListTheme.dimensions.xs
                    )
                ) {
                    Text(
                        stringResource(Res.string.settings_clear_date),
                        style = EchoListTheme.typography.labelSmall
                    )
                }
            }
        }
    ) {
        SettingsDatePicker(
            selectedDate = selectedDate,
            onDateSelected = onDateSelected
        )
    }
}
