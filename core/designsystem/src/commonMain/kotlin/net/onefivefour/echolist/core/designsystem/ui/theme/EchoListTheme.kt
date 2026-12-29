package net.onefivefour.echolist.core.designsystem.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.window.core.layout.WindowSizeClass
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import org.koin.compose.koinInject
import org.koin.mp.KoinPlatform

internal val LocalAdaptiveInfo = compositionLocalOf<WindowAdaptiveInfo> {
    error("WindowAdaptiveInfo not provided by EchoListTheme")
}

private val LocalIsDesktop = compositionLocalOf<Boolean> {
    error("Desktop layout state not provided by EchoListTheme")
}

internal val LocalDarkTheme = androidx.compose.runtime.compositionLocalOf { false }

object EchoListTheme {
    val isDarkTheme: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalDarkTheme.current
    val adaptiveInfo: WindowAdaptiveInfo
        @Composable
        @ReadOnlyComposable
        get() = LocalAdaptiveInfo.current
    /** Whether the current window is at least Expanded width (840 dp). */
    val isDesktop: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsDesktop.current
    val echoListColorScheme: EchoListColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalEchoListColors.current
    val materialColors: ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalMaterialColors.current
    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography
    val dimensions: Dimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalDimensions.current
    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = LocalShapes.current
}

@Composable
fun EchoListTheme(
    modifier: Modifier = Modifier.fillMaxSize(),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    themeManager: ThemeManager? = null,
    typography: Typography = material3Typography(),
    content: @Composable () -> Unit
) {
    val isKoinStarted = runCatching { KoinPlatform.getKoin() }.isSuccess
    val resolvedThemeManager = themeManager ?: if (isKoinStarted) {
        koinInject<ThemeManager>()
    } else {
        // use default theme for previews where we cannot use Koin
        ThemeManager(
            availableThemes = listOf(EchoListDefaultTheme),
            initialTheme = EchoListDefaultTheme
        )
    }
    val colorTheme by resolvedThemeManager.selectedTheme.collectAsState()
    val materialColorScheme = when {
        isDarkTheme -> colorTheme.materialColorSchemeDark
        else -> colorTheme.materialColorSchemeLight
    }
    val echoListColorScheme = when {
        isDarkTheme -> colorTheme.echoListColorSchemeDark
        else -> colorTheme.echoListColorSchemeLight
    }

    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val isDesktop = adaptiveInfo.windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)

    CompositionLocalProvider(
        LocalAdaptiveInfo provides adaptiveInfo,
        LocalIsDesktop provides isDesktop,
        LocalDarkTheme provides isDarkTheme,
        LocalMaterialColors provides materialColorScheme,
        LocalEchoListColors provides echoListColorScheme
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = typography,
            shapes = EchoListTheme.shapes
        ) {
            Box(
                modifier = modifier
                    .background(echoListColorScheme.background)
                    .systemBarsPadding()
            ) {
                content()
            }
        }
    }
}
