@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.tasklist.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import java.io.File
import javax.swing.SwingUtilities
import kotlin.time.Clock

class EditTaskListScreenTest : FunSpec({
    test("renders both layouts and supports adding tasks from the composer") {
        SwingUtilities.invokeAndWait {
            for ((width, height) in listOf(393 to 820, 1440 to 1024)) {
                for (isDarkTheme in listOf(false, true)) {
                    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
                    val uiState = EditTaskListUiState(
                        titleState = TextFieldState("Weekly reset"),
                        mode = EditTaskListMode.Edit("weekly"),
                        isPersisted = true,
                        uiMainTasks = mutableStateListOf(
                            UiMainTask(
                                id = "calendar",
                                description = "Review next week’s calendar",
                                dueDate = today.plus(4, DateTimeUnit.DAY).toString(),
                                recurrence = "FREQ=WEEKLY",
                                subTasks = listOf(
                                    UiSubTask("personal", "Check personal calendar", isDone = true),
                                    UiSubTask("focus", "Block two focus sessions")
                                )
                            ),
                            UiMainTask(
                                id = "inbox",
                                description = "Clear the paper inbox",
                                dueDate = today.plus(4, DateTimeUnit.DAY).toString(),
                                recurrence = "FREQ=WEEKLY"
                            ),
                            UiMainTask(
                                id = "dinners",
                                description = "Plan three easy dinners",
                                dueDate = today.plus(1, DateTimeUnit.DAY).toString(),
                                subTasks = listOf(
                                    UiSubTask("pantry", "Check pantry"),
                                    UiSubTask("groceries", "Write grocery list")
                                )
                            ),
                            UiMainTask(id = "desk", description = "Reset the desk", isDone = true)
                        )
                    )
                    val addedDescriptions = mutableListOf<String>()
                    var backClicks = 0
                    var checkedTask: Pair<Int, Boolean>? = null
                    var settingsTaskId: String? = null
                    ImageComposeScene(width, height) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            EditTaskListScreen(
                                uiState = uiState,
                                parentDir = "",
                                navToBrowse = {},
                                navToDue = {},
                                navToReminders = {},
                                onBack = { backClicks++ },
                                onAddMainTask = { description ->
                                    addedDescriptions.add(description)
                                    "new-task"
                                },
                                onRemoveMainTask = {},
                                onAddSubTask = {},
                                onRemoveSubTask = { _, _ -> },
                                onMainTaskCheckedChange = { index, isChecked -> checkedTask = index to isChecked },
                                onSubTaskCheckedChange = { _, _, _ -> },
                                onFieldFocusLost = {},
                                onNavigateToSettings = { _, initial -> settingsTaskId = initial.mainTaskId }
                            )
                        }
                    }.use { scene ->
                        scene.render().use { image ->
                            val mode = if (isDarkTheme) "dark" else "light"
                            File("build/tasklist-$width-$height-$mode.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val nodes = scene.editorNodes()
                        val isDesktop = width >= 840
                        val browse = nodes.firstOrNull {
                            it.config.getOrNull(SemanticsProperties.TestTag) == "nav-Browse"
                        }
                        (browse != null) shouldBe isDesktop
                        if (isDesktop) browse!!.config[SemanticsProperties.Selected] shouldBe true
                        val text = nodes.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                            .map { it.text }
                        ("1 of 4 complete" in text) shouldBe isDesktop
                        ("25%" in text) shouldBe isDesktop
                        ("Auto Delete" in text) shouldBe false

                        nodes.first { it.config.getOrNull(SemanticsProperties.TestTag) == "browser-back" }
                            .config[SemanticsActions.OnClick].action!!.invoke()
                        backClicks shouldBe 1
                        nodes.described("Complete task: Review next week’s calendar")
                            .config[SemanticsActions.OnClick].action!!.invoke()
                        checkedTask shouldBe (0 to true)
                        val settings = nodes.first {
                            it.children.any { child ->
                                child.config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Task settings")
                            } && it.config.getOrNull(SemanticsActions.OnClick) != null
                        }
                        settings.config[SemanticsActions.OnClick].action!!.invoke()
                        settingsTaskId shouldBe "calendar"

                        nodes.described("Add a task…").config[SemanticsActions.SetText].action!!
                            .invoke(AnnotatedString("  New task  "))
                        scene.render().close()
                        val addButton = scene.editorNodes().first {
                            it.children.any { child ->
                                child.config.getOrNull(SemanticsProperties.Text)?.any { it.text == "Add task" } == true
                            } && it.config.getOrNull(SemanticsActions.OnClick) != null
                        }
                        addButton.config[SemanticsActions.OnClick].action!!.invoke()
                        addedDescriptions shouldBe listOf("New task")
                        scene.render().close()
                        scene.editorNodes().described("Add a task…")
                            .config[SemanticsProperties.EditableText].text shouldBe ""
                    }
                }
            }
        }
    }
})

private fun ImageComposeScene.editorNodes(): List<SemanticsNode> {
    fun descendants(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::descendants)
    return semanticsOwners.flatMap { descendants(it.unmergedRootSemanticsNode) }
}

private fun List<SemanticsNode>.described(label: String) = first {
    it.config.getOrNull(SemanticsProperties.ContentDescription) == listOf(label)
}
