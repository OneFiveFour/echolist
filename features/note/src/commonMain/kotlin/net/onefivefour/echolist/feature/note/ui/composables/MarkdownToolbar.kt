package net.onefivefour.echolist.feature.note.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import net.onefivefour.echolist.core.designsystem.ui.components.ElCard
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.note.ui.MarkdownToolbarAction
import org.jetbrains.compose.resources.painterResource

private val formattingActions = listOf(
    MarkdownToolbarAction.Bold,
    MarkdownToolbarAction.Heading1,
    MarkdownToolbarAction.Heading2,
    MarkdownToolbarAction.Heading3,
    MarkdownToolbarAction.BulletList,
    MarkdownToolbarAction.Checklist,
    MarkdownToolbarAction.Link
)

@Composable
internal fun MarkdownToolbar(
    canFormat: Boolean,
    onToolbarAction: (MarkdownToolbarAction) -> Unit,
    modifier: Modifier = Modifier
) {

    ElCard(modifier = modifier, shadowElevation = EchoListTheme.dimensions.m) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(EchoListTheme.dimensions.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            formattingActions.forEach { action ->
                if (action == MarkdownToolbarAction.Heading1 || action == MarkdownToolbarAction.BulletList) {
                    VerticalDivider(
                        modifier = Modifier.padding(horizontal = EchoListTheme.dimensions.xxs).height(EchoListTheme.dimensions.xl),
                        thickness = EchoListTheme.dimensions.borderWidth,
                        color = EchoListTheme.materialColors.outlineVariant
                    )
                }
                Box(
                    modifier = Modifier.size(
                        width = EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.xxs,
                        height = EchoListTheme.dimensions.iconMedium + EchoListTheme.dimensions.xs
                    )
                        .clip(EchoListTheme.shapes.small)
                        .clickable(enabled = canFormat, role = Role.Button, onClick = { onToolbarAction(action) }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(action.iconRes),
                        contentDescription = action.label,
                        modifier = Modifier.size(EchoListTheme.dimensions.l + EchoListTheme.dimensions.xxs),
                        tint = when {
                            canFormat -> EchoListTheme.materialColors.onSurfaceVariant
                            else -> EchoListTheme.materialColors.onSurfaceVariant.copy(alpha = 0.45f)
                        }
                    )
                }
            }
        }
    }
}
