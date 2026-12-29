package net.onefivefour.echolist.feature.browser.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import net.onefivefour.echolist.core.designsystem.ui.components.ElBackButton
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import androidx.compose.foundation.layout.Arrangement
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
    createItemCallbacks: CreateItemCallbacks,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    toolbar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {

    val spacing = when {
        EchoListTheme.isDesktop -> BrowserLayoutSpacing(
            horizontal = EchoListTheme.dimensions.xxxl,
            top = EchoListTheme.dimensions.xxxl,
            contentGap = EchoListTheme.dimensions.xxl
        )

        else -> BrowserLayoutSpacing(
            horizontal = EchoListTheme.dimensions.xl - EchoListTheme.dimensions.xs,
            top = EchoListTheme.dimensions.l,
            contentGap = EchoListTheme.dimensions.xl
        )
    }

    val hasFloatingActions = EchoListTheme.isDesktop || canNavigateBack
    val actionCount = if (EchoListTheme.isDesktop && canNavigateBack) 2 else 1

    val contentPadding = PaddingValues(
        bottom = when {
            hasFloatingActions -> {
                EchoListTheme.dimensions.buttonMinHeight * actionCount +
                    EchoListTheme.dimensions.m * (actionCount - 1) +
                    EchoListTheme.dimensions.l * 2
            }

            else -> EchoListTheme.dimensions.l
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
                        bottom = EchoListTheme.dimensions.m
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

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = EchoListTheme.dimensions.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.m)
        ) {
            if (canNavigateBack) {
                ElBackButton(onBack)
            }
            if (EchoListTheme.isDesktop) {
                CreateItemButton(createItemCallbacks)
            }
        }
    }
}