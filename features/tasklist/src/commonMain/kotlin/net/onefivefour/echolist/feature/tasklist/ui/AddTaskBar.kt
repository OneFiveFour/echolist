package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasklist.resources.Res
import net.onefivefour.echolist.feature.tasklist.resources.editor_add_task
import net.onefivefour.echolist.feature.tasklist.resources.editor_add_task_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AddTaskBar(
    canAddTasks: Boolean,
    onAddTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = rememberTextFieldState()
    val canSubmit = canAddTasks && draft.text.isNotBlank()
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val taskColor = EchoListTheme.echoListColorScheme.taskColor
    val placeholder = stringResource(Res.string.editor_add_task_placeholder)

    fun submit() {
        val description = draft.text.toString().trim()
        if (!canAddTasks || description.isEmpty()) return
        onAddTask(description)
        draft.clearText()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = EchoListTheme.shapes.extraLarge,
        color = colors.surface,
        border = BorderStroke(dimensions.borderWidth, taskColor.copy(alpha = 0.6f)),
        shadowElevation = dimensions.m
    ) {
        Row(
            modifier = Modifier.padding(
                start = dimensions.m,
                end = dimensions.s,
                top = dimensions.xs,
                bottom = dimensions.xs
            ),
            horizontalArrangement = Arrangement.spacedBy(dimensions.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(dimensions.iconSmall)
                    .background(taskColor.copy(alpha = 0.13f), EchoListTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = taskColor)
            }
            BasicTextField(
                state = draft,
                modifier = Modifier.weight(1f)
                    .heightIn(min = dimensions.iconSmall)
                    .semantics { contentDescription = placeholder },
                enabled = canAddTasks,
                textStyle = EchoListTheme.typography.bodySmall.copy(color = colors.onSurface),
                cursorBrush = SolidColor(taskColor),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = { submit() },
                decorator = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (draft.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = EchoListTheme.typography.bodySmall,
                                color = colors.outline
                            )
                        }
                        innerTextField()
                    }
                }
            )
            Button(
                onClick = ::submit,
                enabled = canSubmit,
                shape = EchoListTheme.shapes.large,
                contentPadding = PaddingValues(horizontal = dimensions.l, vertical = dimensions.s),
                colors = ButtonDefaults.buttonColors(
                    containerColor = taskColor,
                    contentColor = if (EchoListTheme.isDarkTheme) colors.onPrimary else colors.surface,
                    disabledContainerColor = taskColor.copy(alpha = 0.4f),
                    disabledContentColor = colors.onSurface
                )
            ) {
                Text(
                    text = stringResource(Res.string.editor_add_task),
                    style = EchoListTheme.typography.labelMedium
                )
            }
        }
    }
}
