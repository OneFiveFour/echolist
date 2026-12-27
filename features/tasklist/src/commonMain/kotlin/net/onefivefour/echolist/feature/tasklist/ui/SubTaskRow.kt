package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasklist.resources.Res
import net.onefivefour.echolist.feature.tasklist.resources.editor_complete_subtask
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SubTaskRow(
    subTask: UiSubTask,
    shouldRequestFocus: Boolean,
    onFocusHandled: () -> Unit,
    onKeyboardAction: (String) -> Unit,
    onFocusLost: () -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    val focusRequester = remember(subTask.id) { FocusRequester() }
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    LaunchedEffect(shouldRequestFocus) {
        if (shouldRequestFocus) {
            focusRequester.requestFocus()
            onFocusHandled()
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensions.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.width(dimensions.l).height(dimensions.xxl)) {
            val centerY = size.height / 2f
            val radius = dimensions.s.toPx()
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(0f, centerY - radius)
                quadraticTo(0f, centerY, radius, centerY)
                lineTo(size.width, centerY)
            }
            drawPath(path, colors.outlineVariant, style = Stroke(width = dimensions.borderWidth.toPx()))
        }
        TaskCompletionCheckbox(
            isChecked = subTask.isDone,
            onCheckedChange = onCheckedChange,
            label = stringResource(Res.string.editor_complete_subtask, subTask.descriptionState.text.toString()),
            isSubTask = true
        )
        TaskDescriptionField(
            state = subTask.descriptionState,
            modifier = Modifier.weight(1f),
            isDone = subTask.isDone,
            textStyle = EchoListTheme.typography.bodySmall,
            textColor = colors.onSurfaceVariant,
            onKeyboardAction = { onKeyboardAction(subTask.id) },
            onFocusLost = onFocusLost,
            focusRequester = focusRequester
        )
    }
}
