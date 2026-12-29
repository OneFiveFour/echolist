package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_body_placeholder
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditNoteTextField(
    textFieldState: TextFieldState,
    requestFocus: Boolean,
    focusRequester: FocusRequester,
    isReadOnly: Boolean,
    modifier: Modifier = Modifier
) {
    if (requestFocus) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors
    val placeholder = stringResource(Res.string.editor_body_placeholder)
    BasicTextField(
        state = textFieldState,
        modifier = modifier
            .heightIn(min = dimensions.xxxl * 4)
            .focusRequester(focusRequester)
            .semantics { contentDescription = placeholder },
        readOnly = isReadOnly,
        textStyle = EchoListTheme.typography.bodyLarge.copy(color = colors.onSurface),
        cursorBrush = SolidColor(EchoListTheme.echoListColorScheme.noteColor),
        decorator = { innerTextField ->
            Box(Modifier.fillMaxWidth()) {
                if (textFieldState.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = EchoListTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant
                    )
                }
                innerTextField()
            }
        }
    )
}
