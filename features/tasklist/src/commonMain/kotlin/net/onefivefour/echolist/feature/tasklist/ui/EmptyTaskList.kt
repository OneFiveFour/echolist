package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.tasklist.resources.Res
import net.onefivefour.echolist.feature.tasklist.resources.editor_empty
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmptyTaskList() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(Res.string.editor_empty),
            style = EchoListTheme.typography.bodyMedium,
            color = EchoListTheme.materialColors.onSurfaceVariant
        )
    }
}
