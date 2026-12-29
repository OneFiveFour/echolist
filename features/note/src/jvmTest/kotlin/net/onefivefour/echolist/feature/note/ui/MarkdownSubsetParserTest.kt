package net.onefivefour.echolist.feature.note.ui

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import net.onefivefour.echolist.feature.note.ui.composables.estimateReadingMinutes

internal class MarkdownSubsetParserTest : FunSpec({

    test("parses headings, bullets, checklists, and paragraphs") {
        val blocks = MarkdownSubsetParser.parse(
            """
            # Heading

            Intro with **bold** and [Docs](https://example.com)
            - first
            - second
            - [ ] third
            """.trimIndent()
        )

        blocks[0].shouldBeInstanceOf<MarkdownBlock.Heading>().level shouldBe 1
        blocks[1].shouldBeInstanceOf<MarkdownBlock.Paragraph>()
        blocks[2].shouldBeInstanceOf<MarkdownBlock.BulletList>()
        blocks[3].shouldBeInstanceOf<MarkdownBlock.Checklist>()
    }

    test("unsupported markdown falls back to paragraph text") {
        val blocks = MarkdownSubsetParser.parse("`inline code`")

        blocks.size shouldBe 1
        val paragraph = blocks.single().shouldBeInstanceOf<MarkdownBlock.Paragraph>()
        paragraph.content.single().shouldBeInstanceOf<MarkdownInline.Text>().value shouldBe "`inline code`"
    }

    test("parses the quote, attribution, separator, and emphasized text of a reading preview") {
        val document = listOf(
            "> A **bold** quote",
            "> — An author",
            "",
            "---",
            "",
            "*Final thought* with _more emphasis_ and today_at_noon."
        ).joinToString("\r\n")
        val blocks = MarkdownSubsetParser.parse(document)

        val quote = blocks[0].shouldBeInstanceOf<MarkdownBlock.Quote>()
        quote.text[1].shouldBeInstanceOf<MarkdownInline.Bold>()
        quote.attribution shouldBe listOf(MarkdownInline.Text("— An author"))
        blocks[1] shouldBe MarkdownBlock.Divider
        val paragraph = blocks[2].shouldBeInstanceOf<MarkdownBlock.Paragraph>()
        paragraph.content.count { it is MarkdownInline.Italic } shouldBe 2
        paragraph.content.last() shouldBe MarkdownInline.Text(" and today_at_noon.")
    }

    test("keeps bullets and checklists distinct from dividers") {
        val blocks = MarkdownSubsetParser.parse("* A bullet\n- [x] Done\n- [ ] Open\n- - -")

        blocks[0].shouldBeInstanceOf<MarkdownBlock.BulletList>()
        val checklist = blocks[1].shouldBeInstanceOf<MarkdownBlock.Checklist>()
        checklist.items.map { it.isChecked } shouldBe listOf(true, false)
        blocks[2] shouldBe MarkdownBlock.Divider
    }

    test("estimates reading time from the rendered words") {
        val repetitiveLink = "[two words](https://example.com/a_long_url)"
        val short = MarkdownSubsetParser.parse(List(100) { repetitiveLink }.joinToString(" "))
        estimateReadingMinutes(short) shouldBe 1
        val long = MarkdownSubsetParser.parse(List(101) { repetitiveLink }.joinToString(" "))
        estimateReadingMinutes(long) shouldBe 2
    }

    test("blank lines split paragraphs") {
        val blocks = MarkdownSubsetParser.parse("first\n\nsecond")

        blocks.size shouldBe 2
        blocks[0].shouldBeInstanceOf<MarkdownBlock.Paragraph>()
        blocks[1].shouldBeInstanceOf<MarkdownBlock.Paragraph>()
    }
})
