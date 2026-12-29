package net.onefivefour.echolist.feature.tasklist.ui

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.components.ElIconContainer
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
    val placeholder = stringResource(Res.string.editor_add_task_placeholder)

    fun submit() {
        val description = draft.text.toString().trim()
        if (!canAddTasks || description.isEmpty()) return
        onAddTask(description)
        draft.clearText()
    }

    ElCard(
        modifier = modifier.fillMaxWidth(),
        shadowElevation = EchoListTheme.dimensions.m,
        borderColor = EchoListTheme.echoListColorScheme.taskColor.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(
                start = EchoListTheme.dimensions.m,
                end = EchoListTheme.dimensions.s,
                top = EchoListTheme.dimensions.xs,
                bottom = EchoListTheme.dimensions.xs
            ),
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ElIconContainer(
                accentColor = EchoListTheme.echoListColorScheme.taskColor,
                modifier = Modifier.size(EchoListTheme.dimensions.iconSmall)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
            BasicTextField(
                state = draft,
                modifier = Modifier.weight(1f)
                    .heightIn(min = EchoListTheme.dimensions.iconSmall)
                    .semantics { contentDescription = placeholder },
                enabled = canAddTasks,
                textStyle = EchoListTheme.typography.bodySmall.copy(color = EchoListTheme.materialColors.onSurface),
                cursorBrush = SolidColor(EchoListTheme.echoListColorScheme.taskColor),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = { submit() },
                decorator = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (draft.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = EchoListTheme.typography.bodySmall,
                                color = EchoListTheme.materialColors.outline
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
                contentPadding = PaddingValues(horizontal = EchoListTheme.dimensions.l, vertical = EchoListTheme.dimensions.s),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EchoListTheme.echoListColorScheme.taskColor,
                    contentColor = when {
                        EchoListTheme.isDarkTheme -> EchoListTheme.materialColors.onPrimary
                        else -> EchoListTheme.materialColors.surface
                    },
                    disabledContainerColor = EchoListTheme.echoListColorScheme.taskColor.copy(alpha = 0.4f),
                    disabledContentColor = EchoListTheme.materialColors.onSurface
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
