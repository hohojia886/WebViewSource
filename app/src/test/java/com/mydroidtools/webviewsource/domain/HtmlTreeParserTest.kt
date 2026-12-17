// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlTreeParserTest {

    @Test
    fun `parse extracts elements, void tags, data, text, and comments`() {
        val html = """
            <html>
            <head>
                <meta charset="utf-8">
                <style>body { margin: 0; }</style>
            </head>
            <body>
                <!-- main banner -->
                <div class="hero">
                    <h1>Welcome</h1>
                    <br>
                </div>
                <script src="app.js"></script>
                <script>console.log("ok");</script>
            </body>
            </html>
        """.trimIndent()

        val doc = HtmlTreeParser.parse(html)
        val htmlElement = doc.children.filterIsInstance<HtmlNode.Element>().single {
            it.tagName.equals("html", ignoreCase = true)
        }
        val head = htmlElement.children.filterIsInstance<HtmlNode.Element>().single {
            it.tagName == "head"
        }
        val body = htmlElement.children.filterIsInstance<HtmlNode.Element>().single {
            it.tagName == "body"
        }

        val meta = head.children.filterIsInstance<HtmlNode.Element>().single { it.tagName == "meta" }
        assertTrue(meta.isVoid)
        assertFalse(meta.hasChildren)

        val style = head.children.filterIsInstance<HtmlNode.Element>().single { it.tagName == "style" }
        assertTrue(style.children.single() is HtmlNode.Data)

        assertTrue(body.children.any { it is HtmlNode.Comment && it.text.contains("main banner") })

        val div = body.children.filterIsInstance<HtmlNode.Element>().single { it.tagName == "div" }
        assertEquals("hero", div.attributes.single { it.key == "class" }.value)

        val externalScript = body.children.filterIsInstance<HtmlNode.Element>().first { it.tagName == "script" }
        assertFalse(externalScript.hasChildren)

        val inlineScript = body.children.filterIsInstance<HtmlNode.Element>().last { it.tagName == "script" }
        assertTrue(inlineScript.hasChildren)
        assertTrue(inlineScript.children.single() is HtmlNode.Data)
    }

    @Test
    fun `collapseAllIds excludes html, head, body, and childless elements`() {
        val html = """
            <html>
            <head><title>Demo</title></head>
            <body>
                <section><p>Text</p></section>
                <hr>
            </body>
            </html>
        """.trimIndent()

        val doc = HtmlTreeParser.parse(html)
        val allElements = collectElements(doc.children)
        val elementByTag = allElements.associateBy { it.tagName.lowercase() }

        assertFalse(elementByTag.getValue("html").id in doc.collapseAllIds)
        assertFalse(elementByTag.getValue("head").id in doc.collapseAllIds)
        assertFalse(elementByTag.getValue("body").id in doc.collapseAllIds)
        assertFalse(elementByTag.getValue("hr").id in doc.collapseAllIds)

        assertTrue(elementByTag.getValue("title").id in doc.collapseAllIds)
        assertTrue(elementByTag.getValue("section").id in doc.collapseAllIds)
        assertTrue(elementByTag.getValue("p").id in doc.collapseAllIds)
    }

    private fun collectElements(nodes: List<HtmlNode>): List<HtmlNode.Element> {
        val list = mutableListOf<HtmlNode.Element>()
        nodes.forEach { node ->
            if (node is HtmlNode.Element) {
                list.add(node)
                list.addAll(collectElements(node.children))
            }
        }
        return list
    }
}
