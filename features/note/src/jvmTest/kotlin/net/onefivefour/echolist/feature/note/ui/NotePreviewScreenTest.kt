@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package net.onefivefour.echolist.feature.note.ui

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.use
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import net.onefivefour.echolist.core.designsystem.ui.theme.EchoListTheme
import net.onefivefour.echolist.core.designsystem.ui.theme.ThemeManager
import net.onefivefour.echolist.core.designsystem.ui.theme.colorscheme.EchoListDefaultTheme
import net.onefivefour.echolist.feature.note.ui.composables.NotePreviewScreen
import java.io.File
import javax.swing.SwingUtilities
import kotlin.time.Clock

internal class NotePreviewScreenTest : FunSpec({
    test("long notes scroll their header and render Markdown with fixed actions") {
        SwingUtilities.invokeAndWait {
            for ((width, height) in listOf(393 to 820, 1440 to 1024, 393 to 1950, 1440 to 1800)) {
                for (isDarkTheme in listOf(false, true)) {
                    var editCount = 0
                    var saveCount = 0
                    var deleteCount = 0
                    var backCount = 0
                    val uiState = EditNoteUiState(
                        titleState = TextFieldState("Thoughts on making space"),
                        contentState = TextFieldState(sampleNote),
                        mode = EditNoteMode.Edit("note"),
                        isPreview = true,
                        updatedAt = Clock.System.now().toEpochMilliseconds()
                    )
                    ImageComposeScene(width, height) {
                        EchoListTheme(
                            isDarkTheme = isDarkTheme,
                            themeManager = ThemeManager(listOf(EchoListDefaultTheme))
                        ) {
                            NotePreviewScreen(
                                uiState = uiState,
                                scrollState = rememberLazyListState(),
                                onBeginEdit = { editCount++ },
                                onSaveClick = { saveCount++ },
                                onDeleteClick = { deleteCount++ },
                                onBack = { backCount++ }
                            )
                        }
                    }.use { scene ->
                        scene.render().use { image ->
                            val mode = if (isDarkTheme) "dark" else "light"
                            File("build/note-preview-$width-$height-$mode.png")
                                .writeBytes(requireNotNull(image.encodeToData()).bytes)
                        }
                        val initialNodes = scene.previewNodes()
                        initialNodes.any { it.hasText("NOTE") } shouldBe true
                        initialNodes.any { it.hasText("Thoughts on making space") } shouldBe true
                        initialNodes.any { it.hasText("I keep returning to the idea", isExact = false) } shouldBe true
                        initialNodes.any { it.config.getOrNull(SemanticsProperties.EditableText) != null } shouldBe false
                        val saveButton = initialNodes.button("Save")
                        val initialActionBounds = saveButton.boundsInRoot
                        if (height <= 1024) {
                            val scroll = initialNodes.first { it.config.getOrNull(SemanticsActions.ScrollToIndex) != null }
                            scroll.config[SemanticsActions.ScrollToIndex].action!!.invoke(12)
                            scene.render().close()
                            val scrolledNodes = scene.previewNodes()
                            scrolledNodes.none { it.hasText("NOTE") && it.boundsInRoot.height > 0 } shouldBe true
                            scrolledNodes.button("Save").boundsInRoot shouldBe initialActionBounds
                        }

                        val endNodes = scene.previewNodes()
                        val checkedItem = endNodes.first {
                            it.config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On
                        }
                        checkedItem.config.getOrNull(SemanticsActions.OnClick) shouldBe null
                        endNodes.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                            .flatMap { it.getLinkAnnotations(0, it.length) }
                            .any { (it.item as? LinkAnnotation.Url)?.url == "https://example.com" } shouldBe true
                        endNodes.flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
                            .any { text -> text.spanStyles.any { it.item.fontStyle == FontStyle.Italic } } shouldBe true

                        endNodes.button("Edit").config[SemanticsActions.OnClick].action!!.invoke()
                        endNodes.button("Save").config[SemanticsActions.OnClick].action!!.invoke()
                        endNodes.button("Delete").config[SemanticsActions.OnClick].action!!.invoke()
                        endNodes.first { it.config.getOrNull(SemanticsProperties.TestTag) == "browser-back" }
                            .config[SemanticsActions.OnClick].action!!.invoke()
                        editCount shouldBe 1
                        saveCount shouldBe 1
                        deleteCount shouldBe 1
                        backCount shouldBe 1
                    }
                }
            }
        }
    }
})

private val sampleNote = """
    I keep returning to the idea that **space is not the absence of work**. It is the condition that lets meaningful work become visible.

    ## Start with less noise

    The best mornings lately have begun without a screen. Coffee, a window open, and ten quiet minutes to notice what is already on my mind. Nothing elaborate—just enough distance to choose rather than react.

    > “The ability to simplify means to eliminate the unnecessary so that the necessary may speak.”
    > — Hans Hofmann

    ## A small practice

    For the next two weeks, keep the routine deliberately light:

    - Leave the phone outside the room for the first thirty minutes.
    - Write down the one thing that would make the day feel complete.
    - Keep one unplanned hour in the afternoon.

    - [x] Move notifications out of the morning
    - [ ] Find a better place for the reading chair
    - [ ] Plan one screen-free Sunday

    ## Keep nearby

    Revisit the notes from [Deep Work](https://example.com) and compare them with the idea of “open attention.” There is probably a useful tension between focus and spaciousness.

    ---

    *The goal is not an empty calendar. It is a calendar with enough breathing room to hear the signal.*
""".trimIndent()

private fun ImageComposeScene.previewNodes(): List<SemanticsNode> {
    fun descendants(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::descendants)
    return semanticsOwners.flatMap { descendants(it.unmergedRootSemanticsNode) }
}

private fun List<SemanticsNode>.button(label: String): SemanticsNode = first {
    it.config.getOrNull(SemanticsActions.OnClick) != null && (it.hasText(label) || it.children.any { child ->
        child.hasText(label)
    })
}

private fun SemanticsNode.hasText(label: String, isExact: Boolean = true): Boolean =
    config.getOrNull(SemanticsProperties.Text)?.any {
        if (isExact) it.text == label else label in it.text
    } == true
