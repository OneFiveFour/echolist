package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElHorizontalDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = EchoListTheme.dimensions.borderWidth,
        color = EchoListTheme.materialColors.outlineVariant
    )
}
