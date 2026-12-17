// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

/**
 * Result of exporting only the currently visible HTML tag skeleton.
 */
data class ExportedStructure(
    val text: String,
    val lineCount: Int,
)

/**
 * Exports the visible HTML tag structure while omitting all text, inline script/style bodies,
 * and HTML comments, respecting current Script/CSS visibility and element fold state.
 */
object HtmlStructureExporter {

    private const val INDENT_UNIT = "    "

    fun exportVisibleStructure(
        document: HtmlDocumentModel,
        showScript: Boolean,
        showStyle: Boolean,
        collapsedIds: Set<Int>,
    ): ExportedStructure {
        val lines = ArrayList<String>()

        fun isVisibleElement(node: HtmlNode): Boolean {
            if (node !is HtmlNode.Element) return false
            val lowerTag = node.tagName.lowercase()
            if (!showScript && lowerTag == "script") return false
            if (!showStyle && lowerTag == "style") return false
            return true
        }

        fun visitElement(element: HtmlNode.Element, indentLevel: Int) {
            if (!isVisibleElement(element)) return

            val indent = INDENT_UNIT.repeat(indentLevel)
            val openTag = buildOpeningTag(element)

            if (element.id in collapsedIds && element.hasChildren) {
                lines.add("$indent$openTag...</${element.tagName}>")
                return
            }

            val visibleChildElements = element.children
                .filterIsInstance<HtmlNode.Element>()
                .filter(::isVisibleElement)

            if (element.isVoid && visibleChildElements.isEmpty()) {
                lines.add("$indent$openTag")
                return
            }

            if (visibleChildElements.isEmpty()) {
                lines.add("$indent$openTag</${element.tagName}>")
                return
            }

            lines.add("$indent$openTag")
            visibleChildElements.forEach { child ->
                visitElement(child, indentLevel + 1)
            }
            lines.add("$indent</${element.tagName}>")
        }

        document.children
            .filterIsInstance<HtmlNode.Element>()
            .forEach { element ->
                visitElement(element, indentLevel = 0)
            }

        return ExportedStructure(
            text = lines.joinToString(separator = "\n"),
            lineCount = lines.size,
        )
    }

    private fun buildOpeningTag(element: HtmlNode.Element): String = buildString {
        append('<')
        append(element.tagName)
        element.attributes.forEach { attr ->
            append(' ')
            append(attr.key)
            append("=\"")
            append(attr.value)
            append('"')
        }
        append('>')
    }
}
