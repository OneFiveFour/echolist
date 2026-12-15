package net.onefivefour.echolist.feature.browser.ui

import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveComponentOverrideApi
import androidx.compose.material3.adaptive.navigationsuite.LocalNavigationSuiteScaffoldOverride
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldOverride
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldOverrideScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewPhoneLightDark
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.phone.PhoneBrowserNavigation

@OptIn(ExperimentalMaterial3AdaptiveComponentOverrideApi::class)
@Composable
internal fun BrowserNavigationScaffold(
    isDesktop: Boolean,
    modifier: Modifier = Modifier,
    navigation: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val scaffoldOverride = object : NavigationSuiteScaffoldOverride {
        @Composable
        override fun NavigationSuiteScaffoldOverrideScope.NavigationSuiteScaffold() {
            Surface(
                modifier = modifier,
                color = containerColor,
                contentColor = contentColor
            ) {
                NavigationSuiteScaffoldLayout(
                    navigationSuite = navigation,
                    navigationSuiteType = layoutType,
                    state = state,
                    content = content
                )
            }
        }
    }

    CompositionLocalProvider(LocalNavigationSuiteScaffoldOverride provides scaffoldOverride) {
        NavigationSuiteScaffold(
            navigationSuiteItems = {},
            modifier = modifier.fillMaxSize(),
            layoutType = when {
                isDesktop -> NavigationSuiteType.NavigationRail
                else -> NavigationSuiteType.NavigationBar
            },
            containerColor = Color.Transparent,
            contentColor = EchoListTheme.materialColors.onBackground,
            content = content
        )
    }
}

@PreviewPhoneLightDark
@Composable
private fun BrowserNavigationScaffoldPreview() {
    EchoListTheme {
        BrowserNavigationScaffold(
            isDesktop = false,
            navigation = {
                PhoneBrowserNavigation(
                    createItemCallbacks = CreateItemCallbacks(),
                    selectedDestination = Destination.Browse,
                    onDestinationClick = {}
                )
            },
            content = {
                FileOverview(
                    fileEntries = browserPreviewState.fileEntries,
                    isLoading = false,
                    errorMessage = null,
                    onFolderClick = {},
                    onNoteClick = {},
                    onTaskClick = {}
                )
            }
        )
    }
}