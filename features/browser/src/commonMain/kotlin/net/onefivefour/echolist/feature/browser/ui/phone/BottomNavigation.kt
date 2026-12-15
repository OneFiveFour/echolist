package net.onefivefour.echolist.feature.browser.ui.phone

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature.Destination
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.onefivefour.echolist.core.designsystem.ui.preview.PreviewComponentLightDark
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.feature.browser.ui.BrowserNavButton
import net.onefivefour.echolist.feature.browser.ui.CreateItemButton
import net.onefivefour.echolist.feature.browser.ui.CreateItemCallbacks
import org.jetbrains.compose.resources.stringResource
import net.onefivefour.echolist.feature.browser.resources.Res
import net.onefivefour.echolist.feature.browser.resources.browser_browse
import net.onefivefour.echolist.feature.browser.resources.browser_due
import net.onefivefour.echolist.feature.browser.resources.browser_remind
import net.onefivefour.echolist.feature.browser.resources.nav_browse
import net.onefivefour.echolist.feature.browser.resources.nav_due
import net.onefivefour.echolist.feature.browser.resources.nav_remind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

@Composable
internal fun BottomNavigation(
    createItemCallbacks: CreateItemCallbacks?,
    selectedDestination: Destination,
    onDestinationClick: (Destination) -> Unit
) {
    Surface(
        modifier = Modifier.padding(bottom = EchoListTheme.dimensions.m),
        shape = EchoListTheme.shapes.extraLarge,
        color = EchoListTheme.materialColors.surface,
        shadowElevation = EchoListTheme.dimensions.l,
        border = BorderStroke(
            width = EchoListTheme.dimensions.borderWidth,
            color = EchoListTheme.materialColors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = EchoListTheme.dimensions.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EchoListTheme.dimensions.xs)
        ) {
            BrowserNavButton(
                label = stringResource(resource = Res.string.nav_browse),
                icon = Res.drawable.browser_browse,
                isSelected = selectedDestination == Destination.Browse,
                isDesktop = false,
                onClick = { onDestinationClick(Destination.Browse) },
                modifier = Modifier.weight(1f)
            )
            BrowserNavButton(
                label = stringResource(resource = Res.string.nav_due),
                icon = Res.drawable.browser_due,
                isSelected = selectedDestination == Destination.Due,
                isDesktop = false,
                onClick = { onDestinationClick(Destination.Due) },
                modifier = Modifier.weight(1f)
            )
            BrowserNavButton(
                label = stringResource(resource = Res.string.nav_remind),
                icon = Res.drawable.browser_remind,
                isSelected = selectedDestination == Destination.Reminders,
                isDesktop = false,
                onClick = { onDestinationClick(Destination.Reminders) },
                modifier = Modifier.weight(1f)
            )
            if (createItemCallbacks != null) {
                CreateItemButton(createItemCallbacks)
            }
        }
    }
}

@PreviewComponentLightDark
@Composable
private fun BottomNavigationPreview() {
    EchoListTheme(modifier = Modifier) {
        BottomNavigation(
            createItemCallbacks = CreateItemCallbacks(),
            selectedDestination = Destination.Browse,
            onDestinationClick = {}
        )
    }
}