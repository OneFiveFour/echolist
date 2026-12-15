package net.onefivefour.echolist.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import net.onefivefour.echolist.feature.browser.ui.MainNavigationFeature

class MainNavigationTest : FunSpec({
    test("each main destination can switch directly to both other destinations") {
        val folder = BrowserRoute("Projects/Launch")
        val folders = listOf(BrowserRoute(), BrowserRoute("Projects"), folder)
        val due = TasksSummaryRoute(folder.parentDir)
        val summaryRoutes = mapOf(
            MainNavigationFeature.Destination.Browse to emptyList(),
            MainNavigationFeature.Destination.Due to listOf(due),
            MainNavigationFeature.Destination.Reminders to listOf(RemindersSummaryRoute)
        )

        for ((start, startRoutes) in summaryRoutes) {
            for ((destination, targetRoutes) in summaryRoutes) {
                val backStack = mutableStateListOf<NavKey>().apply { addAll(folders + startRoutes) }
                backStack.navigateToMainDestination(destination)
                backStack.toList() shouldBe folders + targetRoutes

                when {
                    destination != MainNavigationFeature.Destination.Browse -> {
                        backStack.removeLastOrNull()
                        backStack.last() shouldBe folder
                    }
                    start != MainNavigationFeature.Destination.Browse -> {
                        backStack.removeLastOrNull()
                        backStack.last() shouldBe folders[1]
                    }
                }
            }
        }
    }

    test("Browse returns to the last folder from a restored stack with multiple summaries") {
        val folder = BrowserRoute("Projects")
        val backStack = mutableStateListOf<NavKey>(
            BrowserRoute(),
            folder,
            TasksSummaryRoute(folder.parentDir),
            RemindersSummaryRoute
        )

        backStack.navigateToMainDestination(MainNavigationFeature.Destination.Browse)

        backStack.toList() shouldBe listOf(BrowserRoute(), folder)
    }
})
