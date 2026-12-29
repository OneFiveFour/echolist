@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.tasksettings.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import net.onefivefour.echolist.feature.tasksettings.ui.composables.MainTaskSettingsScreen
import java.io.File
import javax.swing.SwingUtilities

class MainTaskSettingsScreenTest : FunSpec({
    test("renders the scheduling panels and exposes date, recurrence and reminder controls") {
        SwingUtilities.invokeAndWait {
            for ((width, height) in listOf(320 to 1292, 360 to 1292, 402 to 1292, 1280 to 1080)) {
                for (isDarkTheme in listOf(false, true)) {
                    var dueDate by mutableStateOf<LocalDate?>(LocalDate(2026, 12, 31))
                    val dateSelections = mutableListOf<LocalDate>()
                    var selectedInterval: RecurrenceInterval? = null
                    var toggledDay: DayOfWeek? = null
                    var recurrence: RecurrenceState? = null
                    var clearClicks = 0
                    var backClicks = 0
                    var isReminderEnabled = false
                    ImageComposeScene(width, height) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            MainTaskSettingsScreen(
                                uiState = MainTaskSettingsUiState(
                                    selectedDueDate = dueDate,
                                    recurrenceState = RecurrenceState.Weekly(),
                                    isNotificationEnabled = false
                                ),
                                taskListTitle = "Weekly reset",
                                mainTaskTitle = "Review next week’s calendar",
                                onBack = { backClicks++ },
                                onDateSelected = {
                                    dateSelections.add(it)
                                    dueDate = it
                                },
                                onDateCleared = {
                                    clearClicks++
                                    dueDate = null
                                },
                                onRecurrenceIntervalSelected = { selectedInterval = it },
                                onRecurrenceDetailChanged = { recurrence = it },
                                onWeekdayToggled = { toggledDay = it },
                                onNotificationToggleChanged = { isReminderEnabled = it }
                            )
                        }
                    }.use { scene ->
                        scene.render(0L).close()
                        var frameTime = 16_666_667L
                        scene.render(frameTime).use { image ->
                            val mode = if (isDarkTheme) "dark" else "light"
                            File("build/task-settings-$width-$height-$mode.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val nodes = scene.settingsNodes()
                        dateSelections.isEmpty() shouldBe true
                        val isWide = width >= 1200
                        nodes.any { it.hasText("Weekly reset") } shouldBe isWide
                        nodes.any { it.hasText("Applies on return") } shouldBe isWide
                        val dueHeading = nodes.first { it.hasText("DUE DATE") }
                        val repeatHeading = nodes.first { it.hasText("RECURRENCE") }
                        (dueHeading.boundsInRoot.top == repeatHeading.boundsInRoot.top) shouldBe isWide

                        val thursday = nodes.first { it.hasDescription("Thursday") &&
                            it.config.getOrNull(SemanticsProperties.ToggleableState) != null }
                        thursday.config[SemanticsProperties.ToggleableState] shouldBe ToggleableState.On
                        nodes.clickControl { it.hasDescription("Saturday") }
                        toggledDay shouldBe DayOfWeek.SATURDAY
                        nodes.clickControl { it.hasDescription("Increase Repeat every") }
                        recurrence shouldBe RecurrenceState.Weekly(everyNWeeks = 2)
                        nodes.clickControl { it.hasText("Monthly") }
                        selectedInterval shouldBe RecurrenceInterval.Monthly
                        nodes.clickControl { it.hasDescription("Reminder") }
                        isReminderEnabled shouldBe true
                        nodes.clickControl { it.hasText("Clear") }
                        clearClicks shouldBe 1
                        repeat(3) {
                            frameTime += 16_666_667
                            scene.render(frameTime).close()
                        }
                        val clearedNodes = scene.settingsNodes()
                        clearedNodes.any {
                            it.hasTextContaining("December 31") && it.config.getOrNull(SemanticsProperties.Selected) == true
                        } shouldBe false
                        clearedNodes.clickControl { it.hasTextContaining("December 30") }
                        dateSelections.last() shouldBe LocalDate(2026, 12, 30)
                        clearedNodes.clickControl { it.hasDescription("Change to next month") }
                        repeat(40) {
                            frameTime += 16_666_667
                            scene.render(frameTime).close()
                        }
                        scene.settingsNodes().clickControl { it.hasTextContaining("January 30") }
                        dateSelections.last() shouldBe LocalDate(2027, 1, 30)

                        dueDate = LocalDate(2027, 2, 2)
                        repeat(3) {
                            frameTime += 16_666_667
                            scene.render(frameTime).close()
                        }
                        scene.settingsNodes().any {
                            it.hasTextContaining("February 2") && it.config.getOrNull(SemanticsProperties.Selected) == true
                        } shouldBe true
                        dateSelections.size shouldBe 2
                        nodes.first { it.config.getOrNull(SemanticsProperties.TestTag) == "browser-back" }
                            .config[SemanticsActions.OnClick].action!!.invoke()
                        backClicks shouldBe 1
                    }
                }
            }
        }
    }
})

private fun ImageComposeScene.settingsNodes(): List<SemanticsNode> {
    fun descendants(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::descendants)
    return semanticsOwners.flatMap { descendants(it.unmergedRootSemanticsNode) }
}

private fun List<SemanticsNode>.clickControl(matches: (SemanticsNode) -> Boolean) {
    first { it.config.getOrNull(SemanticsActions.OnClick) != null && (matches(it) || it.children.any(matches)) }
        .config[SemanticsActions.OnClick].action!!.invoke()
}

private fun SemanticsNode.hasText(text: String): Boolean =
    config.getOrNull(SemanticsProperties.Text)?.any { it.text == text } == true

private fun SemanticsNode.hasTextContaining(text: String): Boolean =
    config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(text) } == true

private fun SemanticsNode.hasDescription(label: String): Boolean =
    config.getOrNull(SemanticsProperties.ContentDescription) == listOf(label)
