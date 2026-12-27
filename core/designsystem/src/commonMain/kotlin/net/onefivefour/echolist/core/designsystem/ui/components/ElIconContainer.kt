package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElIconContainer(
    accentColor: Color,
    modifier: Modifier = Modifier,
    shape: Shape = EchoListTheme.shapes.medium,
    backgroundAlpha: Float = 0.13f,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.background(accentColor.copy(alpha = backgroundAlpha), shape),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides accentColor, content = content)
    }
}
