package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElCard(
    modifier: Modifier = Modifier,
    shadowElevation: Dp = 0.dp,
    borderColor: Color = EchoListTheme.materialColors.outlineVariant,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = EchoListTheme.shapes.extraLarge,
        color = EchoListTheme.materialColors.surface,
        border = BorderStroke(EchoListTheme.dimensions.borderWidth, borderColor),
        shadowElevation = shadowElevation,
        content = content
    )
}
