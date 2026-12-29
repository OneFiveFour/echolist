@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import net.onefivefour.echolist.feature.note.ui.composables.EditNoteScreen
import java.io.File
import javax.swing.SwingUtilities

internal class EditNoteScreenTest : FunSpec({
    test("renders both edit layouts and exposes formatting, preview, save and back") {
        SwingUtilities.invokeAndWait {
            for ((width, height) in listOf(402 to 950, 1440 to 1158)) {
                for (isDarkTheme in listOf(false, true)) {
                    var action: MarkdownToolbarAction? = null
                    var previewCount = 0
                    var saveCount = 0
                    var deleteCount = 0
                    var backCount = 0
                    ImageComposeScene(width, height) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            EditNoteScreen(
                                uiState = EditNoteUiState(
                                    titleState = TextFieldState("Thoughts on making space"),
                                    contentState = TextFieldState(sampleMarkdown, TextRange.Zero),
                                    mode = EditNoteMode.Edit("note"),
                                    isPreview = false
                                ),
                                onPreviewToggle = { previewCount++ },
                                onToolbarAction = { action = it },
                                onSaveClick = { saveCount++ },
                                onDeleteClick = { deleteCount++ },
                                onBack = { backCount++ }
                            )
                        }
                    }.use { scene ->
                        scene.render().use { image ->
                            val mode = if (isDarkTheme) "dark" else "light"
                            File("build/note-edit-$width-$height-$mode.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val nodes = scene.noteNodes()
                        val isDesktop = width >= 840
                        nodes.any { it.hasText("EDITING") } shouldBe true
                        nodes.any { it.hasText("${sampleMarkdown.length} characters") } shouldBe isDesktop
                        nodes.count { it.hasDescription("Checklist") } shouldBe 1
                        val body = nodes.first { it.hasDescription("Write your note in Markdown…") }
                        body.config[SemanticsProperties.EditableText].text shouldBe sampleMarkdown
                        val saveButton = nodes.control { it.hasText("Save") }
                        (saveButton.boundsInRoot.top < body.boundsInRoot.top) shouldBe isDesktop
                        saveButton.config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.control { it.hasText("Preview") }.config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.control { it.hasText("Delete") }.config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.control { it.hasDescription("Checklist") }.config[SemanticsActions.OnClick].action!!.invoke()
                        nodes.first { it.config.getOrNull(SemanticsProperties.TestTag) == "browser-back" }
                            .config[SemanticsActions.OnClick].action!!.invoke()
                        action shouldBe MarkdownToolbarAction.Checklist
                        previewCount shouldBe 1
                        saveCount shouldBe 1
                        deleteCount shouldBe 1
                        backCount shouldBe 1
                    }
                }
            }
        }
    }
})

private val sampleMarkdown = """
    I keep returning to the idea that **space is not the absence of work**. It is the condition that lets meaningful work become visible.

    ## Start with less noise

    The best mornings lately have begun without a screen. Coffee, a window open, and ten quiet minutes to notice what is already on my mind.

    ## A small practice

    - Leave the phone outside the room for the first thirty minutes.
    - Write down the one thing that would make the day feel complete.
    - Keep one unplanned hour in the afternoon.

    - [x] Move notifications out of the morning
    - [ ] Find a better place for the reading chair
    - [ ] Plan one screen-free Sunday

    ## Keep nearby

    Revisit the notes from [Deep Work](https://example.com) and compare them with the idea of open attention.
""".trimIndent()

private fun ImageComposeScene.noteNodes(): List<SemanticsNode> {
    fun descendants(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::descendants)
    return semanticsOwners.flatMap { descendants(it.unmergedRootSemanticsNode) }
}

private fun List<SemanticsNode>.control(matches: (SemanticsNode) -> Boolean): SemanticsNode =
    first { it.config.getOrNull(SemanticsActions.OnClick) != null && (matches(it) || it.children.any(matches)) }

private fun SemanticsNode.hasText(text: String): Boolean =
    config.getOrNull(SemanticsProperties.Text)?.any { it.text == text } == true

private fun SemanticsNode.hasDescription(label: String): Boolean =
    config.getOrNull(SemanticsProperties.ContentDescription) == listOf(label)
