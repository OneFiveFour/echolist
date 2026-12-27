@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.reminderssummary.ui

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import net.onefivefour.echolist.core.tasks.domain.model.UpcomingMainTask
import java.io.File
import javax.swing.SwingUtilities

class RemindersSummaryScreenTest : FunSpec({
    test("renders both layouts with grouped tasks, working switches and adaptive navigation") {
        SwingUtilities.invokeAndWait {
            for ((width, height) in listOf(393 to 820, 1440 to 1024)) {
                for (isDarkTheme in listOf(false, true)) {
                    var toggle: Pair<String, Boolean>? = null
                    var dueClicks = 0
                    var browseClicks = 0
                    var backClicks = 0
                    ImageComposeScene(width, height) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            RemindersSummaryScreen(
                                remindersUiState = RemindersSummaryUiState(
                                    isLoading = false,
                                    tasks = tasks,
                                    enabledTaskIds = setOf("qa", "release", "review", "pickup")
                                ),
                                today = LocalDate(2026, 12, 23),
                                navToBrowse = { browseClicks++ },
                                navToDue = { dueClicks++ },
                                onBack = { backClicks++ },
                                onToggle = { id, isEnabled -> toggle = id to isEnabled },
                                onRetry = {}
                            )
                        }
                    }.use { scene ->
                        scene.render().use { image ->
                            val mode = if (isDarkTheme) "dark" else "light"
                            File("build/reminders-$width-$height-$mode.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val nodes = scene.semanticsOwners.flatMap { it.unmergedRootSemanticsNode.descendants() }
                        val text = nodes.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                            .map { it.text }
                        text.count { it == "Launch checklist" } shouldBe 1
                        text.count { it == "Weekly reset" } shouldBe 1
                        text.count { it == "4 reminders on" } shouldBe 1
                        text.count { it == "2 muted" } shouldBe 1
                        val isDesktop = width >= 840
                        ("Toggle any task without opening its list." in text) shouldBe isDesktop
                        val reminderTab = if (isDesktop) "nav-Reminders" else "nav-Remind"
                        nodes.tagged(reminderTab).config[SemanticsProperties.Selected] shouldBe true
                        nodes.tagged("nav-Due").config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.tagged("nav-Browse").config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.tagged("browser-back").config[SemanticsActions.OnClick].action!!.invoke()
                        dueClicks shouldBe 1
                        browseClicks shouldBe 1
                        backClicks shouldBe 1
                        val taskSwitch = nodes.first {
                            it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Run final mobile QA")
                        }
                        taskSwitch.config[SemanticsActions.OnClick].action!!.invoke()
                        toggle shouldBe ("qa" to false)
                    }
                }
            }
        }
    }
})

private val tasks = listOf(
    UpcomingMainTask("qa", "Run final mobile QA", LocalDate(2026, 12, 23), "launch",
        taskListTitle = "Launch checklist", parentDir = "Projects/Product launch"),
    UpcomingMainTask("release", "Publish release notes", LocalDate(2026, 12, 24), "launch",
        taskListTitle = "Launch checklist", parentDir = "Projects/Product launch"),
    UpcomingMainTask("review", "Review next week’s calendar", LocalDate(2026, 12, 27), "weekly",
        isRecurring = true, taskListTitle = "Weekly reset", parentDir = "Personal"),
    UpcomingMainTask("paper", "Clear the paper inbox", LocalDate(2026, 12, 27), "weekly",
        isRecurring = true, taskListTitle = "Weekly reset", parentDir = "Personal"),
    UpcomingMainTask("pickup", "Pick up framed prints", LocalDate(2026, 12, 22), "errands",
        taskListTitle = "Home errands", parentDir = "Personal/Home"),
    UpcomingMainTask("plants", "Water balcony plants", LocalDate(2026, 12, 26), "errands",
        isRecurring = true, taskListTitle = "Home errands", parentDir = "Personal/Home")
)

private fun SemanticsNode.descendants(): List<SemanticsNode> = listOf(this) + children.flatMap { it.descendants() }

private fun List<SemanticsNode>.tagged(tag: String) = first {
    it.config.getOrNull(SemanticsProperties.TestTag) == tag
}
