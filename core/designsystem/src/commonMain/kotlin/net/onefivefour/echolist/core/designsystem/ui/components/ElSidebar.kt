package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElSidebar(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val dimensions = EchoListTheme.dimensions
    val colors = EchoListTheme.materialColors

    Row {
        Surface(modifier = modifier.width(264.dp).fillMaxHeight(), color = colors.surface) {
            Column(
                modifier = Modifier.padding(horizontal = dimensions.xl, vertical = dimensions.xxl),
                content = content
            )
        }
        Box(
            Modifier.width(dimensions.borderWidth).fillMaxHeight()
                .background(colors.outlineVariant)
        )
    }
}
