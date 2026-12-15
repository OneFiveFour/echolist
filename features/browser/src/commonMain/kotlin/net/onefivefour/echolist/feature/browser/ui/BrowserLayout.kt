package net.onefivefour.echolist.feature.browser.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

private data class BrowserLayoutSpacing(
    val horizontal: Dp,
    val top: Dp,
    val contentGap: Dp
)

@Composable
internal fun BrowserLayout(
    isDesktop: Boolean,
    createItemCallbacks: CreateItemCallbacks,
    toolbar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val dimensions = EchoListTheme.dimensions

    val spacing = when {
        isDesktop -> BrowserLayoutSpacing(
            horizontal = dimensions.xxxl,
            top = dimensions.xxxl,
            contentGap = dimensions.xxl
        )

        else -> BrowserLayoutSpacing(
            horizontal = dimensions.xl - dimensions.xs,
            top = dimensions.l,
            contentGap = dimensions.xl
        )
    }

    val contentPadding = PaddingValues(
        bottom = when {
            isDesktop -> dimensions.buttonMinHeight + dimensions.l * 2
            else -> dimensions.l
        }
    )

    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.horizontal)
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = spacing.top,
                        bottom = dimensions.m
                    ),
                contentAlignment = Alignment.BottomStart
            ) {
                toolbar()
            }
            Spacer(Modifier.height(spacing.contentGap))
            Box(Modifier.weight(1f)) {
                content(contentPadding)
            }
        }

        if (isDesktop) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = dimensions.l)
            ) {
                CreateItemButton(createItemCallbacks)
            }
        }
    }
}