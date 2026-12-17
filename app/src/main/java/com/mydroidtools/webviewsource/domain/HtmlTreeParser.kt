// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

import org.jsoup.Jsoup
import org.jsoup.nodes.Comment as JsoupComment
import org.jsoup.nodes.DataNode as JsoupDataNode
import org.jsoup.nodes.Element as JsoupElement
import org.jsoup.nodes.Node as JsoupNode
import org.jsoup.nodes.TextNode as JsoupTextNode

/**
 * Parses raw HTML strings via Jsoup into an immutable [HtmlDocumentModel].
 */
object HtmlTreeParser {

    fun parse(rawHtml: String): HtmlDocumentModel {
        val document = Jsoup.parse(rawHtml)
        document.outputSettings().indentAmount(4).prettyPrint(true)

        var nextId = 1
        val collapsibleIds = LinkedHashSet<Int>()
        val collapseAllIds = LinkedHashSet<Int>()

        fun convertNode(node: JsoupNode): HtmlNode? {
            return when (node) {
                is JsoupElement -> {
                    val id = nextId++
                    val convertedChildren = node.childNodes().mapNotNull(::convertNode)
                    val tagName = node.tagName()
                    val isVoid = tagName.lowercase() in HtmlTags.VOID_ELEMENTS
                    val element = HtmlNode.Element(
                        id = id,
                        tagName = tagName,
                        attributes = node.attributes().map { attr ->
                            HtmlAttribute(key = attr.key, value = attr.value)
                        },
                        children = convertedChildren,
                        isVoid = isVoid,
                    )
                    if (element.hasChildren) {
                        collapsibleIds.add(id)
                        if (tagName.lowercase() !in HtmlTags.TOP_LEVEL_EXPANDED_ELEMENTS) {
                            collapseAllIds.add(id)
                        }
                    }
                    element
                }

                is JsoupTextNode -> {
                    val trimmed = node.wholeText.trim()
                    if (trimmed.isEmpty()) {
                        null
                    } else {
                        val lines = trimmed.lineSequence()
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                            .toList()
                        if (lines.isEmpty()) null else HtmlNode.Text(id = nextId++, lines = lines)
                    }
                }

                is JsoupDataNode -> {
                    val trimmed = node.wholeData.trim()
                    if (trimmed.isEmpty()) {
                        null
                    } else {
                        val lines = trimmed.lineSequence()
                            .filter { it.isNotBlank() }
                            .toList()
                        if (lines.isEmpty()) null else HtmlNode.Data(id = nextId++, lines = lines)
                    }
                }

                is JsoupComment -> {
                    HtmlNode.Comment(id = nextId++, text = node.data)
                }

                else -> null
            }
        }

        val topLevelChildren = document.childNodes().mapNotNull(::convertNode)
        return HtmlDocumentModel(
            children = topLevelChildren,
            collapsibleIds = collapsibleIds,
            collapseAllIds = collapseAllIds,
        )
    }
}
