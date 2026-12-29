package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.components.ElHorizontalDivider
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.resources.Res
import net.onefivefour.echolist.feature.note.resources.editor_editing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NoteEditorHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(
            horizontal = when {
                EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxxl + EchoListTheme.dimensions.xxl
                else -> EchoListTheme.dimensions.l + EchoListTheme.dimensions.xs
            },
            vertical = when {
                EchoListTheme.isDesktop -> EchoListTheme.dimensions.xxl
                else -> EchoListTheme.dimensions.xl + EchoListTheme.dimensions.xs
            }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            modifier = Modifier.size(EchoListTheme.dimensions.l),
            tint = EchoListTheme.echoListColorScheme.noteColor
        )
        Text(
            text = stringResource(Res.string.editor_editing),
            modifier = Modifier.padding(start = EchoListTheme.dimensions.xs),
            style = EchoListTheme.typography.labelMedium,
            color = EchoListTheme.echoListColorScheme.noteColor
        )
    }
    ElHorizontalDivider()
}