package net.onefivefour.echolist.feature.note.ui

internal sealed interface MarkdownBlock {
    data class Paragraph(val content: List<MarkdownInline>) : MarkdownBlock
    data class Heading(val level: Int, val content: List<MarkdownInline>) : MarkdownBlock
    data class BulletList(val items: List<List<MarkdownInline>>) : MarkdownBlock
    data class Checklist(val items: List<ChecklistItem>) : MarkdownBlock
    data class Quote(val text: List<MarkdownInline>, val attribution: List<MarkdownInline>?) : MarkdownBlock
    data object Divider : MarkdownBlock
}

internal data class ChecklistItem(
    val isChecked: Boolean,
    val content: List<MarkdownInline>
)

internal sealed interface MarkdownInline {
    data class Text(val value: String) : MarkdownInline
    data class Bold(val content: List<MarkdownInline>) : MarkdownInline
    data class Italic(val content: List<MarkdownInline>) : MarkdownInline
    data class Link(val label: String, val url: String) : MarkdownInline
}

internal object MarkdownSubsetParser {

    fun parse(document: String): List<MarkdownBlock> {
        if (document.isBlank()) return emptyList()

        val blocks = mutableListOf<MarkdownBlock>()
        val paragraphLines = mutableListOf<String>()
        val lines = document.lines()
        var index = 0

        fun flushParagraph() {
            if (paragraphLines.isEmpty()) return
            blocks += MarkdownBlock.Paragraph(parseInline(paragraphLines.joinToString("\n")))
            paragraphLines.clear()
        }

        while (index < lines.size) {
            val line = lines[index]

            if (line.isBlank()) {
                flushParagraph()
                index++
                continue
            }

            if (dividerRegex.matches(line)) {
                flushParagraph()
                blocks += MarkdownBlock.Divider
                index++
                continue
            }

            if (quoteRegex.matches(line)) {
                flushParagraph()
                val quotedLines = mutableListOf<String>()
                while (index < lines.size) {
                    val match = quoteRegex.matchEntire(lines[index]) ?: break
                    quotedLines += match.groupValues[1]
                    index++
                }
                val authorLine = quotedLines.lastOrNull()?.trim()?.takeIf { it.startsWith("— ") }
                if (authorLine != null) quotedLines.removeAt(quotedLines.lastIndex)
                blocks += MarkdownBlock.Quote(
                    text = parseInline(quotedLines.joinToString("\n").trim()),
                    attribution = authorLine?.let(::parseInline)
                )
                continue
            }

            headingRegex.matchEntire(line)?.let { match ->
                flushParagraph()
                blocks += MarkdownBlock.Heading(
                    level = match.groupValues[1].length,
                    content = parseInline(match.groupValues[2])
                )
                index++
                continue
            }

            checklistRegex.matchEntire(line)?.let {
                flushParagraph()
                val items = mutableListOf<ChecklistItem>()
                while (index < lines.size) {
                    val checklistMatch = checklistRegex.matchEntire(lines[index]) ?: break
                    items += ChecklistItem(
                        isChecked = checklistMatch.groupValues[1].equals("x", ignoreCase = true),
                        content = parseInline(checklistMatch.groupValues[2])
                    )
                    index++
                }
                blocks += MarkdownBlock.Checklist(items)
                continue
            }

            bulletRegex.matchEntire(line)?.let {
                flushParagraph()
                val items = mutableListOf<List<MarkdownInline>>()
                while (index < lines.size) {
                    if (checklistRegex.matches(lines[index]) || dividerRegex.matches(lines[index])) break
                    val bulletMatch = bulletRegex.matchEntire(lines[index]) ?: break
                    items += parseInline(bulletMatch.groupValues[1])
                    index++
                }
                blocks += MarkdownBlock.BulletList(items)
                continue
            }

            paragraphLines += line
            index++
        }

        flushParagraph()
        return blocks
    }

    private fun parseInline(
        text: String,
        canParseBold: Boolean = true,
        canParseItalic: Boolean = true
    ): List<MarkdownInline> {
        if (text.isEmpty()) return emptyList()

        val parts = mutableListOf<MarkdownInline>()
        val plainText = StringBuilder()
        val exhaustedMarkers = mutableSetOf<String>()
        var index = 0

        fun flushText() {
            if (plainText.isNotEmpty()) {
                parts += MarkdownInline.Text(plainText.toString())
                plainText.clear()
            }
        }

        while (index < text.length) {
            if (text[index] == '\\' && text.getOrNull(index + 1) in escapedInlineCharacters) {
                plainText.append(text[index + 1])
                index += 2
                continue
            }

            val marker = emphasisMarker(text, index)
            val canParseEmphasis = if (marker?.length == 2) canParseBold else canParseItalic
            if (marker != null && marker !in exhaustedMarkers && canParseEmphasis) {
                val start = index + marker.length
                if (text.getOrNull(start)?.isWhitespace() == false) {
                    val end = findEmphasisEnd(text, start, marker)
                    if (end < 0) {
                        exhaustedMarkers += marker
                    } else {
                        flushText()
                        val inner = text.substring(start, end)
                        parts += if (marker.length == 2) {
                            MarkdownInline.Bold(parseInline(inner, canParseBold = false, canParseItalic = canParseItalic))
                        } else {
                            MarkdownInline.Italic(parseInline(inner, canParseBold = canParseBold, canParseItalic = false))
                        }
                        index = end + marker.length
                        continue
                    }
                }
            }

            if (text[index] == '[') {
                val labelEnd = text.indexOf(']', index + 1)
                val hasUrlStart = labelEnd != -1 && labelEnd + 1 < text.length && text[labelEnd + 1] == '('
                val urlEnd = if (hasUrlStart) text.indexOf(')', labelEnd + 2) else -1
                if (labelEnd > index && urlEnd > labelEnd + 2) {
                    flushText()
                    parts += MarkdownInline.Link(
                        label = text.substring(index + 1, labelEnd),
                        url = text.substring(labelEnd + 2, urlEnd)
                    )
                    index = urlEnd + 1
                    continue
                }
            }

            if (marker != null) {
                plainText.append(marker)
                index += marker.length
            } else {
                plainText.append(text[index])
                index++
            }
        }

        flushText()
        return parts
    }

    private fun emphasisMarker(text: String, index: Int): String? {
        val character = text[index]
        if (character != '*' && character != '_') return null

        val previous = text.getOrNull(index - 1)
        if (character == '_' && previous?.isLetterOrDigit() == true) return null

        return if (text.getOrNull(index + 1) == character) "$character$character" else character.toString()
    }

    private fun findEmphasisEnd(text: String, from: Int, marker: String): Int {
        var index = text.indexOf(marker, from + 1)
        while (index > from) {
            val previous = text[index - 1]
            val following = text.getOrNull(index + marker.length)
            val isAdjacentToMarker = previous == marker.first() || following == marker.first()
            val isInsideWord = marker.first() == '_' && following?.isLetterOrDigit() == true
            if (previous != '\\' && !previous.isWhitespace() && !isAdjacentToMarker && !isInsideWord) return index
            index = text.indexOf(marker, index + marker.length)
        }
        return -1
    }

    private val escapedInlineCharacters = setOf('*', '_', '[', ']', '\\')
    private val headingRegex = Regex("^(#{1,3})[ \\t]+(.+)$")
    private val checklistRegex = Regex("^[-+*] \\[([ xX])\\][ \\t]+(.*)$")
    private val bulletRegex = Regex("^[-+*][ \\t]+(.+)$")
    private val quoteRegex = Regex("^ {0,3}>[ \\t]?(.*)$")
    private val dividerRegex = Regex("^ {0,3}(?:(?:-[ \\t]*){3,}|(?:\\*[ \\t]*){3,}|(?:_[ \\t]*){3,})$")
}
