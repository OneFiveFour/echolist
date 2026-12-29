package net.onefivefour.echolist.core.designsystem.ui.components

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
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme

@OptIn(ExperimentalMaterial3AdaptiveComponentOverrideApi::class)
@Composable
fun ElNavigationScaffold(
    modifier: Modifier = Modifier,
    navigation: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val isDesktop = EchoListTheme.isDesktop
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
