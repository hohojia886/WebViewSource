// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

/**
 * Represents a single HTML attribute key-value pair on an [HtmlNode.Element].
 */
data class HtmlAttribute(
    val key: String,
    val value: String,
)

/**
 * Immutable DOM node representation decoupled from Jsoup and Android framework types.
 */
sealed interface HtmlNode {
    val id: Int

    data class Element(
        override val id: Int,
        val tagName: String,
        val attributes: List<HtmlAttribute>,
        val children: List<HtmlNode>,
        val isVoid: Boolean,
    ) : HtmlNode {
        val hasChildren: Boolean
            get() = children.isNotEmpty()
    }

    data class Text(
        override val id: Int,
        val lines: List<String>,
    ) : HtmlNode

    data class Data(
        override val id: Int,
        val lines: List<String>,
    ) : HtmlNode

    data class Comment(
        override val id: Int,
        val text: String,
    ) : HtmlNode
}

/**
 * Parsed immutable HTML tree along with precomputed collapsible node ID sets.
 */
data class HtmlDocumentModel(
    val children: List<HtmlNode>,
    val collapsibleIds: Set<Int>,
    val collapseAllIds: Set<Int>,
)

object HtmlTags {
    val VOID_ELEMENTS: Set<String> = setOf(
        "area",
        "base",
        "br",
        "col",
        "embed",
        "hr",
        "img",
        "input",
        "link",
        "meta",
        "param",
        "source",
        "track",
        "wbr",
    )

    val TOP_LEVEL_EXPANDED_ELEMENTS: Set<String> = setOf(
        "html",
        "head",
        "body",
    )
}
