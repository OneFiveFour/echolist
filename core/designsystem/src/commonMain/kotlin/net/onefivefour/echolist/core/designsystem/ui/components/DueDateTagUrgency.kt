package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

/**
 * Urgency level used by the shared due-date pill to pick its colors.
 *
 * This mirrors the task-domain urgency concept but lives in the design system so the
 * urgency -> theme-color mapping can be shared without the design system depending on
 * `core:tasks`. Callers that already have a domain urgency value map it onto this enum.
 */
enum class DueDateTagUrgency { Normal, Warning, Overdue }

@Composable
fun accentColorForUrgency(urgency: DueDateTagUrgency): Color = when (urgency) {
    DueDateTagUrgency.Normal -> EchoListTheme.echoListColorScheme.statusNormal
    DueDateTagUrgency.Warning -> EchoListTheme.echoListColorScheme.warning
    DueDateTagUrgency.Overdue -> EchoListTheme.materialColors.error
}
