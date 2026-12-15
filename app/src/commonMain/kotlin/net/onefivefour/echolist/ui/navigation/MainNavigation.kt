package net.onefivefour.echolist.ui.navigation

import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavKey
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature

/** Keep the folder stack beneath the selected summary. */
internal fun MutableList<NavKey>.navigateToMainDestination(destination: MainNavigationFeature.Destination) {
    val browserIndex = indexOfLast { it is BrowserRoute }
    if (browserIndex < 0) {
        return
    }

    val browserRoute = this[browserIndex] as BrowserRoute
    val summaryRoute = when (destination) {
        MainNavigationFeature.Destination.Browse -> null
        MainNavigationFeature.Destination.Due -> TasksSummaryRoute(browserRoute.parentDir)
        MainNavigationFeature.Destination.Reminders -> RemindersSummaryRoute
    }

    val routesAboveBrowser = subList(browserIndex + 1, size)
    if (routesAboveBrowser.size == 1 && routesAboveBrowser.single() == summaryRoute) {
        return
    }

    Snapshot.withMutableSnapshot {
        routesAboveBrowser.clear()
        if (summaryRoute != null) {
            add(summaryRoute)
        }
    }
}
