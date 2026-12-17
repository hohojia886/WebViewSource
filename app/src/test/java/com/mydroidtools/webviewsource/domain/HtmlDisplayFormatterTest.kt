// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlDisplayFormatterTest {

    private val sampleHtml = """
        <html>
        <head>
            <meta charset="utf-8">
            <style>.a { color: red; }</style>
        </head>
        <body>
            <!-- greeting -->
            <div id="box">
                <p>Hello World</p>
            </div>
            <script>console.log("hi");</script>
        </body>
        </html>
    """.trimIndent()

    @Test
    fun `format preserves text, comments, script, and style when all filters enabled`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val lines = HtmlDisplayFormatter.format(
            document = doc,
            showScript = true,
            showStyle = true,
            collapsedIds = emptySet(),
        )
        val rendered = lines.joinToString("\n") { it.plainText }

        assertTrue(rendered.contains("<meta charset=\"utf-8\">"))
        assertTrue(rendered.contains("<style>"))
        assertTrue(rendered.contains(".a { color: red; }"))
        assertTrue(rendered.contains("<!-- greeting -->"))
        assertTrue(rendered.contains("Hello World"))
        assertTrue(rendered.contains("<script>"))
        assertTrue(rendered.contains("console.log(\"hi\");"))
    }

    @Test
    fun `format hides script and style when toggles disabled`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val lines = HtmlDisplayFormatter.format(
            document = doc,
            showScript = false,
            showStyle = false,
            collapsedIds = emptySet(),
        )
        val rendered = lines.joinToString("\n") { it.plainText }

        assertFalse(rendered.contains("<script"))
        assertFalse(rendered.contains("console.log"))
        assertFalse(rendered.contains("<style"))
        assertFalse(rendered.contains("color: red"))
        assertTrue(rendered.contains("Hello World"))
    }

    @Test
    fun `format folds collapsed elements into single ellipsis line`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val divId = findElementByTag(doc.children, "div")!!.id
        val lines = HtmlDisplayFormatter.format(
            document = doc,
            showScript = true,
            showStyle = true,
            collapsedIds = setOf(divId),
        )
        val rendered = lines.joinToString("\n") { it.plainText }

        assertTrue(rendered.contains("<div id=\"box\">...</div>"))
        assertFalse(rendered.contains("Hello World"))
    }

    @Test
    fun `collapseAll leaves html head and body expanded while folding inner containers`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val lines = HtmlDisplayFormatter.format(
            document = doc,
            showScript = true,
            showStyle = true,
            collapsedIds = doc.collapseAllIds,
        )
        val rendered = lines.joinToString("\n") { it.plainText }

        assertTrue(rendered.contains("<html>"))
        assertTrue(rendered.contains("<head>"))
        assertTrue(rendered.contains("<body>"))
        assertTrue(rendered.contains("<div id=\"box\">...</div>"))
        assertTrue(rendered.contains("<style>...</style>"))
        assertTrue(rendered.contains("<script>...</script>"))
    }

    private fun findElementByTag(nodes: List<HtmlNode>, tag: String): HtmlNode.Element? {
        nodes.forEach { node ->
            if (node is HtmlNode.Element) {
                if (node.tagName.equals(tag, ignoreCase = true)) return node
                findElementByTag(node.children, tag)?.let { return it }
            }
        }
        return null
    }
}
