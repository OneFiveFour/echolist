@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.taskssummary.ui

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.File
import javax.swing.SwingUtilities
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import net.onefivefour.echolist.core.tasks.domain.model.DatedTask
import net.onefivefour.echolist.core.tasks.domain.model.DueTaskGroup
import kotlin.time.Clock

class TasksSummaryLayoutTest : FunSpec({
    test("renders source and urgency on phone and desktop and keeps completion and back reachable") {
        SwingUtilities.invokeAndWait {
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            val group = DueTaskGroup(
                taskListId = "launch",
                taskListName = "Launch checklist",
                parentDir = "Projects/Product launch",
                tasks = listOf(
                    DatedTask("copy", "Approve homepage copy", today, isRecurring = false),
                    DatedTask(
                        "qa", "Run final mobile QA",
                        LocalDate.fromEpochDays(today.toEpochDays() + 1), isRecurring = false
                    ),
                    DatedTask(
                        "review", "Review the calendar",
                        LocalDate.fromEpochDays(today.toEpochDays() + 8), isRecurring = true
                    )
                )
            )
            for (width in listOf(393, 1440)) {
                for (isDarkTheme in listOf(false, true)) {
                    var completedTask: String? = null
                    var backClicks = 0
                    ImageComposeScene(width, 800) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            TasksSummaryOverview(
                                uiState = TasksSummaryUiState(isLoading = false, groups = listOf(group)),
                                onBack = { backClicks++ },
                                onRetryLoad = {},
                                onCompleteTask = { listId, task -> completedTask = "$listId/${task.id}" }
                            )
                        }
                    }.use { scene ->
                        scene.render().use { image ->
                            File("build/due-dates-$width-${if (isDarkTheme) "dark" else "light"}.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val nodes = scene.semanticsOwners.flatMap { it.unmergedRootSemanticsNode.descendants() }
                        val text = nodes.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                            .map { it.text }
                        text.contains("Projects / Product launch") shouldBe true
                        text.contains("Launch checklist") shouldBe true
                        text.contains("Recurring") shouldBe true
                        text.any { it.startsWith("Overdue ·") } shouldBe true
                        text.any { it.startsWith("Due soon ·") } shouldBe true
                        text.any { it.startsWith("Upcoming ·") } shouldBe true
                        val complete = nodes.first {
                            it.config.getOrNull(SemanticsProperties.ContentDescription)
                                ?.contains("Complete Approve homepage copy") == true
                        }
                        val back = nodes.first { it.config.getOrNull(SemanticsProperties.TestTag) == "browser-back" }
                        (complete.boundsInRoot.center.x > width / 2f) shouldBe true
                        (back.boundsInRoot.center.y > 700f) shouldBe true
                        complete.config[SemanticsActions.OnClick].action!!.invoke()
                        back.config[SemanticsActions.OnClick].action!!.invoke()
                        completedTask shouldBe "launch/copy"
                        backClicks shouldBe 1
                    }
                }
            }
        }
    }
})

private fun SemanticsNode.descendants(): List<SemanticsNode> = listOf(this) + children.flatMap { it.descendants() }
