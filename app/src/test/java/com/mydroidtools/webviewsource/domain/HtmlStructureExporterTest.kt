// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlStructureExporterTest {

    private val sampleHtml = """
        <html>
        <head>
            <meta charset="utf-8">
            <title>My Page</title>
            <style>body { background: #fff; }</style>
        </head>
        <body>
            <!-- Section Comment -->
            <header class="top">
                <h1>Main Title</h1>
                <br>
            </header>
            <main id="content">
                <article>
                    <p>Paragraph text that must NOT be copied.</p>
                </article>
            </main>
            <script src="app.js"></script>
            <script>alert("secret js");</script>
        </body>
        </html>
    """.trimIndent()

    @Test
    fun `exportVisibleStructure omits all text, inline script-style bodies, and comments`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val exported = HtmlStructureExporter.exportVisibleStructure(
            document = doc,
            showScript = true,
            showStyle = true,
            collapsedIds = emptySet(),
        )

        val expected = """
            <html>
                <head>
                    <meta charset="utf-8">
                    <title></title>
                    <style></style>
                </head>
                <body>
                    <header class="top">
                        <h1></h1>
                        <br>
                    </header>
                    <main id="content">
                        <article>
                            <p></p>
                        </article>
                    </main>
                    <script src="app.js"></script>
                    <script></script>
                </body>
            </html>
        """.trimIndent()

        assertEquals(expected, exported.text)
        assertEquals(expected.lines().size, exported.lineCount)
        assertFalse(exported.text.contains("My Page"))
        assertFalse(exported.text.contains("background"))
        assertFalse(exported.text.contains("Section Comment"))
        assertFalse(exported.text.contains("Paragraph text"))
        assertFalse(exported.text.contains("secret js"))
    }

    @Test
    fun `exportVisibleStructure excludes script and style tags when unchecked`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val exported = HtmlStructureExporter.exportVisibleStructure(
            document = doc,
            showScript = false,
            showStyle = false,
            collapsedIds = emptySet(),
        )

        assertFalse(exported.text.contains("<script"))
        assertFalse(exported.text.contains("<style"))
        assertTrue(exported.text.contains("<meta charset=\"utf-8\">"))
        assertTrue(exported.text.contains("<h1></h1>"))
    }

    @Test
    fun `exportVisibleStructure respects collapsed elements without expanding hidden children`() {
        val doc = HtmlTreeParser.parse(sampleHtml)
        val mainId = findElementByTag(doc.children, "main")!!.id

        val exported = HtmlStructureExporter.exportVisibleStructure(
            document = doc,
            showScript = true,
            showStyle = false,
            collapsedIds = setOf(mainId),
        )

        assertTrue(exported.text.contains("        <main id=\"content\">...</main>"))
        assertFalse(exported.text.contains("<article>"))
        assertFalse(exported.text.contains("<p>"))
        assertFalse(exported.text.contains("<style"))
        assertTrue(exported.text.contains("<script src=\"app.js\"></script>"))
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
