package com.mofukey

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.Text
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

private sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class BulletList(val items: List<String>) : MarkdownBlock
    data class OrderedList(val items: List<String>) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class Code(val text: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

@Composable
internal fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val blocks = remember(text) { parseMarkdownBlocks(text) }
    val colors = MochiTheme.colorScheme
    val body = MochiTheme.textStyles.body
    val inline = MarkdownInlineColors(
        link = colors.primary,
        code = colors.onSurface,
        codeBackground = colors.onSurface.copy(alpha = 0.08f),
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MochiTheme.textStyles.titleLarge.prominent()
                        2 -> MochiTheme.textStyles.titleLarge.prominent()
                        3 -> MochiTheme.textStyles.navTitle.prominent()
                        else -> MochiTheme.textStyles.subhead.prominent()
                    }
                    BasicText(
                        text = inlineMarkdown(block.text, inline),
                        style = style.copy(color = colors.onSurface),
                    )
                }

                is MarkdownBlock.Paragraph -> BasicText(
                    text = inlineMarkdown(block.text, inline),
                    style = body.copy(color = colors.onSurface),
                )

                is MarkdownBlock.BulletList -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    block.items.forEach { item ->
                        MarkdownListRow(prefix = "•", text = inlineMarkdown(item, inline), style = body)
                    }
                }

                is MarkdownBlock.OrderedList -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    block.items.forEachIndexed { index, item ->
                        MarkdownListRow(prefix = "${index + 1}.", text = inlineMarkdown(item, inline), style = body)
                    }
                }

                is MarkdownBlock.Quote -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(MochiCapsule)
                            .background(colors.outlineVariant),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicText(
                        text = inlineMarkdown(block.text, inline),
                        style = body.copy(color = colors.onSurfaceVariant),
                        modifier = Modifier.weight(1f),
                    )
                }

                is MarkdownBlock.Code -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MochiRoundedRectangle(12.dp))
                        .background(colors.onSurface.copy(alpha = 0.06f))
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    Text(
                        text = block.text,
                        style = MochiTheme.textStyles.footnote.copy(fontFamily = FontFamily.Monospace),
                        color = colors.onSurface,
                    )
                }

                MarkdownBlock.Divider -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.outlineVariant),
                )
            }
        }
    }
}

private data class MarkdownInlineColors(
    val link: Color,
    val code: Color,
    val codeBackground: Color,
)

@Composable
private fun MarkdownListRow(prefix: String, text: AnnotatedString, style: TextStyle) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = prefix,
            style = style,
            color = MochiTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        BasicText(
            text = text,
            style = style.copy(color = MochiTheme.colorScheme.onSurface),
            modifier = Modifier.weight(1f),
        )
    }
}

private fun inlineMarkdown(text: String, colors: MarkdownInlineColors): AnnotatedString =
    buildAnnotatedString {
        appendInline(text, colors)
    }

private fun AnnotatedString.Builder.appendInline(text: String, colors: MarkdownInlineColors) {
    var index = 0
    while (index < text.length) {
        when {
            text.startsWith("**", index) -> {
                val end = text.indexOf("**", index + 2)
                if (end > index + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        appendInline(text.substring(index + 2, end), colors)
                    }
                    index = end + 2
                } else {
                    append(text[index])
                    index++
                }
            }

            text.startsWith("~~", index) -> {
                val end = text.indexOf("~~", index + 2)
                if (end > index + 2) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        appendInline(text.substring(index + 2, end), colors)
                    }
                    index = end + 2
                } else {
                    append(text[index])
                    index++
                }
            }

            text[index] == '`' -> {
                val end = text.indexOf('`', index + 1)
                if (end > index + 1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = colors.code,
                            background = colors.codeBackground,
                        ),
                    ) {
                        append(text.substring(index + 1, end))
                    }
                    index = end + 1
                } else {
                    append(text[index])
                    index++
                }
            }

            text[index] == '[' -> {
                val closeLabel = text.indexOf(']', index + 1)
                val openUrl = if (closeLabel >= 0) closeLabel + 1 else -1
                if (closeLabel > index + 1 && openUrl < text.length && text[openUrl] == '(') {
                    val closeUrl = text.indexOf(')', openUrl + 1)
                    if (closeUrl > openUrl + 1) {
                        val label = text.substring(index + 1, closeLabel)
                        withStyle(
                            SpanStyle(
                                color = colors.link,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ) {
                            appendInline(label, colors)
                        }
                        index = closeUrl + 1
                    } else {
                        append(text[index])
                        index++
                    }
                } else {
                    append(text[index])
                    index++
                }
            }

            text[index] == '*' || text[index] == '_' -> {
                val marker = text[index]
                val end = text.indexOf(marker, index + 1)
                if (end > index + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        appendInline(text.substring(index + 1, end), colors)
                    }
                    index = end + 1
                } else {
                    append(marker)
                    index++
                }
            }

            else -> {
                append(text[index])
                index++
            }
        }
    }
}

private fun parseMarkdownBlocks(source: String): List<MarkdownBlock> {
    val lines = source.replace("\r\n", "\n").split('\n')
    val blocks = mutableListOf<MarkdownBlock>()
    var index = 0

    while (index < lines.size) {
        val line = lines[index]
        val trimmed = line.trim()
        when {
            trimmed.isEmpty() -> index++

            trimmed.startsWith("```") -> {
                val code = mutableListOf<String>()
                index++
                while (index < lines.size && !lines[index].trim().startsWith("```")) {
                    code += lines[index]
                    index++
                }
                if (index < lines.size) index++
                blocks += MarkdownBlock.Code(code.joinToString("\n"))
            }

            Regex("^#{1,6}\\s+.*").matches(trimmed) -> {
                val level = trimmed.takeWhile { it == '#' }.length
                blocks += MarkdownBlock.Heading(level, trimmed.drop(level).trim())
                index++
            }

            Regex("^[-*_]\\s*[-*_]\\s*[-*_]+$").matches(trimmed) -> {
                blocks += MarkdownBlock.Divider
                index++
            }

            trimmed.startsWith(">") -> {
                val quote = mutableListOf<String>()
                while (index < lines.size && lines[index].trimStart().startsWith(">")) {
                    quote += lines[index].trimStart().removePrefix(">").trimStart()
                    index++
                }
                blocks += MarkdownBlock.Quote(quote.joinToString("\n"))
            }

            Regex("^[-*+]\\s+.*").matches(trimmed) -> {
                val items = mutableListOf<String>()
                while (index < lines.size) {
                    val match = Regex("^[-*+]\\s+(.*)").matchEntire(lines[index].trim())
                    if (match != null) {
                        items += match.groupValues[1]
                        index++
                    } else {
                        break
                    }
                }
                blocks += MarkdownBlock.BulletList(items)
            }

            Regex("^\\d+\\.\\s+.*").matches(trimmed) -> {
                val items = mutableListOf<String>()
                while (index < lines.size) {
                    val match = Regex("^\\d+\\.\\s+(.*)").matchEntire(lines[index].trim())
                    if (match != null) {
                        items += match.groupValues[1]
                        index++
                    } else {
                        break
                    }
                }
                blocks += MarkdownBlock.OrderedList(items)
            }

            else -> {
                val paragraph = mutableListOf<String>()
                while (index < lines.size) {
                    val current = lines[index]
                    val currentTrimmed = current.trim()
                    if (currentTrimmed.isEmpty()) break
                    if (paragraph.isNotEmpty() && isMarkdownBlockStart(currentTrimmed)) break
                    paragraph += currentTrimmed
                    index++
                }
                if (paragraph.isNotEmpty()) blocks += MarkdownBlock.Paragraph(paragraph.joinToString("\n"))
            }
        }
    }
    return blocks
}

private fun isMarkdownBlockStart(line: String): Boolean =
    line.startsWith("```") ||
        Regex("^#{1,6}\\s+.*").matches(line) ||
        line.startsWith(">") ||
        Regex("^[-*+]\\s+.*").matches(line) ||
        Regex("^\\d+\\.\\s+.*").matches(line) ||
        Regex("^[-*_]\\s*[-*_]\\s*[-*_]+$").matches(line)
