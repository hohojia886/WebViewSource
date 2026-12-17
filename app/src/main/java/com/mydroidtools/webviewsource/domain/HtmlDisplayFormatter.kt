// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

/**
 * Semantic syntax token category used to colorize rendered HTML code lines in the UI.
 */
enum class CodeTokenType {
    Bracket,
    TagName,
    AttrName,
    Equals,
    AttrValue,
    Text,
    Data,
    Comment,
    FoldEllipsis,
}

data class CodeToken(
    val text: String,
    val type: CodeTokenType,
)

/**
 * A single virtualized line item for rendering inside a LazyColumn code viewer.
 */
data class CodeLine(
    val key: String,
    val lineNumber: Int,
    val indentLevel: Int,
    val tokens: List<CodeToken>,
    val collapsibleNodeId: Int? = null,
    val isCollapsed: Boolean = false,
) {
    val plainText: String
        get() = buildString {
            repeat(indentLevel) { append("    ") }
            tokens.forEach { append(it.text) }
        }
}

/**
 * Flattens an [HtmlDocumentModel] into syntax-tokenized [CodeLine] items for display.
 */
object HtmlDisplayFormatter {

    fun format(
        document: HtmlDocumentModel,
        showScript: Boolean,
        showStyle: Boolean,
        collapsedIds: Set<Int>,
    ): List<CodeLine> {
        val result = ArrayList<CodeLine>()
        var lineNumber = 1

        fun appendLine(
            key: String,
            indentLevel: Int,
            tokens: List<CodeToken>,
            collapsibleNodeId: Int? = null,
            isCollapsed: Boolean = false,
        ) {
            result.add(
                CodeLine(
                    key = key,
                    lineNumber = lineNumber++,
                    indentLevel = indentLevel,
                    tokens = tokens,
                    collapsibleNodeId = collapsibleNodeId,
                    isCollapsed = isCollapsed,
                )
            )
        }

        fun visitNode(node: HtmlNode, indentLevel: Int) {
            when (node) {
                is HtmlNode.Element -> {
                    val lowerTag = node.tagName.lowercase()
                    if (!showScript && lowerTag == "script") return
                    if (!showStyle && lowerTag == "style") return

                    val openingTokens = buildOpeningTagTokens(node)

                    when {
                        node.isVoid && !node.hasChildren -> {
                            appendLine(
                                key = "el-single-${node.id}",
                                indentLevel = indentLevel,
                                tokens = openingTokens,
                            )
                        }

                        !node.hasChildren -> {
                            appendLine(
                                key = "el-single-${node.id}",
                                indentLevel = indentLevel,
                                tokens = openingTokens + buildClosingTagTokens(node.tagName),
                            )
                        }

                        node.id in collapsedIds -> {
                            appendLine(
                                key = "el-open-${node.id}",
                                indentLevel = indentLevel,
                                tokens = openingTokens +
                                    CodeToken("...", CodeTokenType.FoldEllipsis) +
                                    buildClosingTagTokens(node.tagName),
                                collapsibleNodeId = node.id,
                                isCollapsed = true,
                            )
                        }

                        else -> {
                            appendLine(
                                key = "el-open-${node.id}",
                                indentLevel = indentLevel,
                                tokens = openingTokens,
                                collapsibleNodeId = node.id,
                                isCollapsed = false,
                            )
                            node.children.forEach { child ->
                                visitNode(child, indentLevel + 1)
                            }
                            appendLine(
                                key = "el-close-${node.id}",
                                indentLevel = indentLevel,
                                tokens = buildClosingTagTokens(node.tagName),
                            )
                        }
                    }
                }

                is HtmlNode.Text -> {
                    node.lines.forEachIndexed { index, line ->
                        appendLine(
                            key = "txt-${node.id}-$index",
                            indentLevel = indentLevel,
                            tokens = listOf(CodeToken(line, CodeTokenType.Text)),
                        )
                    }
                }

                is HtmlNode.Data -> {
                    node.lines.forEachIndexed { index, line ->
                        appendLine(
                            key = "data-${node.id}-$index",
                            indentLevel = indentLevel,
                            tokens = listOf(CodeToken(line, CodeTokenType.Data)),
                        )
                    }
                }

                is HtmlNode.Comment -> {
                    val rawLines = node.text.split('\n')
                    if (rawLines.size <= 1) {
                        appendLine(
                            key = "cmt-${node.id}-0",
                            indentLevel = indentLevel,
                            tokens = listOf(CodeToken("<!--${node.text}-->", CodeTokenType.Comment)),
                        )
                    } else {
                        rawLines.forEachIndexed { index, rawLine ->
                            val lineText = when (index) {
                                0 -> "<!--$rawLine"
                                rawLines.lastIndex -> "$rawLine-->"
                                else -> rawLine
                            }
                            appendLine(
                                key = "cmt-${node.id}-$index",
                                indentLevel = indentLevel,
                                tokens = listOf(CodeToken(lineText, CodeTokenType.Comment)),
                            )
                        }
                    }
                }
            }
        }

        document.children.forEach { child ->
            visitNode(child, indentLevel = 0)
        }
        return result
    }

    private fun buildOpeningTagTokens(element: HtmlNode.Element): List<CodeToken> {
        val tokens = ArrayList<CodeToken>(2 + element.attributes.size * 4 + 1)
        tokens.add(CodeToken("<", CodeTokenType.Bracket))
        tokens.add(CodeToken(element.tagName, CodeTokenType.TagName))
        element.attributes.forEach { attr ->
            tokens.add(CodeToken(" ", CodeTokenType.Text))
            tokens.add(CodeToken(attr.key, CodeTokenType.AttrName))
            tokens.add(CodeToken("=", CodeTokenType.Equals))
            tokens.add(CodeToken("\"${attr.value}\"", CodeTokenType.AttrValue))
        }
        tokens.add(CodeToken(">", CodeTokenType.Bracket))
        return tokens
    }

    private fun buildClosingTagTokens(tagName: String): List<CodeToken> {
        return listOf(
            CodeToken("</", CodeTokenType.Bracket),
            CodeToken(tagName, CodeTokenType.TagName),
            CodeToken(">", CodeTokenType.Bracket),
        )
    }
}
