package net.onefivefour.echolist.core.designsystem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@Composable
fun ElCountBadge(
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    label: String? = null,
    horizontalPadding: Dp = EchoListTheme.dimensions.xs
) {
    val dimensions = EchoListTheme.dimensions
    Box(
        modifier = modifier.sizeIn(minWidth = dimensions.xl, minHeight = dimensions.xl)
            .background(accentColor.copy(alpha = 0.13f), CircleShape)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toString(),
            modifier = Modifier.semantics { if (label != null) contentDescription = label },
            style = EchoListTheme.typography.labelSmall,
            color = accentColor
        )
    }
}
