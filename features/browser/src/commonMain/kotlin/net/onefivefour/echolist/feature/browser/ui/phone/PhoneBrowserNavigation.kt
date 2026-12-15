package net.onefivefour.echolist.feature.browser.ui.phone

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewComponentLightDark
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.CreateItemCallbacks

@Composable
internal fun PhoneBrowserNavigation(
    createItemCallbacks: CreateItemCallbacks?,
    selectedDestination: Destination,
    onDestinationClick: (Destination) -> Unit
) {
    Box(
        Modifier
            .padding(horizontal = EchoListTheme.dimensions.m)
    ) {
        BottomNavigation(
            createItemCallbacks = createItemCallbacks,
            selectedDestination = selectedDestination,
            onDestinationClick = onDestinationClick
        )
    }
}

@PreviewComponentLightDark
@Composable
private fun PhoneBrowserNavigationPreview() {
    EchoListTheme(modifier = Modifier) {
        PhoneBrowserNavigation(
            createItemCallbacks = CreateItemCallbacks(),
            selectedDestination = Destination.Browse,
            onDestinationClick = {}
        )
    }
}