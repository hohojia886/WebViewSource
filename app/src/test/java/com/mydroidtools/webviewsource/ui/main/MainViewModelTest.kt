// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main

import com.mydroidtools.webviewsource.data.FetchedPage
import com.mydroidtools.webviewsource.data.SourceFetchException
import com.mydroidtools.webviewsource.data.SourceRepository
import com.mydroidtools.webviewsource.data.normalizeUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadUrl normalizes missing scheme, parses html, and updates metadata`() = runTest(testDispatcher) {
        val fakeRepo = FakeSourceRepository { url, _ ->
            Result.success(
                FetchedPage(
                    requestedUrl = url,
                    finalUrl = url,
                    statusCode = 200,
                    statusMessage = "OK",
                    contentType = "text/html",
                    rawHtml = "<html><body><div><p>Hello</p></div><script>x=1;</script></body></html>",
                    byteSize = 72,
                    elapsedMs = 45,
                )
            )
        }
        val viewModel = MainViewModel(fakeRepo, testDispatcher)

        viewModel.onUrlChanged("example.com")
        viewModel.loadUrl()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("https://example.com", state.urlInput)
        assertFalse(state.isLoading)
        assertTrue(state.hasDocument)
        assertNull(state.errorState)
        assertEquals(200, state.pageMetadata?.statusCode)
        assertTrue(state.codeLines.any { it.plainText.contains("Hello") })
    }

    @Test
    fun `ssl error allows one-click retryWithIgnoreSsl`() = runTest(testDispatcher) {
        val fakeRepo = FakeSourceRepository { url, ignoreSsl ->
            if (!ignoreSsl) {
                Result.failure(SourceFetchException("Handshake failed", isSslError = true))
            } else {
                Result.success(
                    FetchedPage(
                        requestedUrl = url,
                        finalUrl = url,
                        statusCode = 200,
                        statusMessage = "OK",
                        contentType = "text/html",
                        rawHtml = "<html><body><p>Recovered</p></body></html>",
                        byteSize = 44,
                        elapsedMs = 30,
                    )
                )
            }
        }
        val viewModel = MainViewModel(fakeRepo, testDispatcher)

        viewModel.loadUrl("self-signed.test")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.errorState?.isSslError == true)
        assertFalse(viewModel.uiState.value.ignoreSsl)

        viewModel.retryWithIgnoreSsl()
        advanceUntilIdle()

        val recoveredState = viewModel.uiState.value
        assertTrue(recoveredState.ignoreSsl)
        assertNull(recoveredState.errorState)
        assertTrue(recoveredState.hasDocument)
        assertTrue(recoveredState.codeLines.any { it.plainText.contains("Recovered") })
    }

    @Test
    fun `toggles filter script, css, fold state, and exportVisibleStructure matches screen`() = runTest(testDispatcher) {
        val fakeRepo = FakeSourceRepository { url, _ ->
            Result.success(
                FetchedPage(
                    requestedUrl = url,
                    finalUrl = url,
                    statusCode = 200,
                    statusMessage = "OK",
                    contentType = "text/html",
                    rawHtml = """
                        <html>
                        <head><style>p{color:red}</style></head>
                        <body>
                            <section><p>Body text</p></section>
                            <script>console.log(1)</script>
                        </body>
                        </html>
                    """.trimIndent(),
                    byteSize = 140,
                    elapsedMs = 15,
                )
            )
        }
        val viewModel = MainViewModel(fakeRepo, testDispatcher)

        viewModel.toggleCollapseAll()
        viewModel.loadUrl("https://example.org")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.collapseAll)
        val collapsedExport = viewModel.exportVisibleStructure()
        assertNotNull(collapsedExport)
        assertTrue(collapsedExport!!.text.contains("<section>...</section>"))
        assertFalse(collapsedExport.text.contains("Body text"))

        viewModel.toggleShowScript()
        viewModel.toggleShowStyle()
        advanceUntilIdle()

        val filteredExport = viewModel.exportVisibleStructure()!!
        assertFalse(filteredExport.text.contains("<script"))
        assertFalse(filteredExport.text.contains("<style"))

        viewModel.toggleCollapseAll()
        advanceUntilIdle()

        val expandedExport = viewModel.exportVisibleStructure()!!
        assertTrue(expandedExport.text.contains("<p></p>"))
        assertFalse(expandedExport.text.contains("Body text"))
    }

    @Test
    fun `shared text extracts url and triggers fetch`() = runTest(testDispatcher) {
        val fakeRepo = FakeSourceRepository { url, _ ->
            Result.success(
                FetchedPage(
                    requestedUrl = url,
                    finalUrl = url,
                    statusCode = 200,
                    statusMessage = "OK",
                    contentType = "text/html",
                    rawHtml = "<html><body><h1>Shared</h1></body></html>",
                    byteSize = 38,
                    elapsedMs = 12,
                )
            )
        }
        val viewModel = MainViewModel(fakeRepo, testDispatcher)

        viewModel.onSharedTextReceived("Check out this page: https://developer.android.com/compose")
        advanceUntilIdle()

        assertEquals("https://developer.android.com/compose", viewModel.uiState.value.urlInput)
        assertTrue(viewModel.uiState.value.hasDocument)
    }

    private class FakeSourceRepository(
        private val handler: suspend (String, Boolean) -> Result<FetchedPage>,
    ) : SourceRepository {
        override suspend fun fetchHtml(url: String, ignoreSsl: Boolean): Result<FetchedPage> {
            return handler(normalizeUrl(url), ignoreSsl)
        }
    }
}
