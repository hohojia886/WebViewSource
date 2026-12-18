// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mydroidtools.webviewsource.data.OkHttpSourceRepository
import com.mydroidtools.webviewsource.data.SourceFetchException
import com.mydroidtools.webviewsource.data.SourceRepository
import com.mydroidtools.webviewsource.data.normalizeUrl
import com.mydroidtools.webviewsource.domain.CodeLine
import com.mydroidtools.webviewsource.domain.ExportedStructure
import com.mydroidtools.webviewsource.domain.HtmlDisplayFormatter
import com.mydroidtools.webviewsource.domain.HtmlDocumentModel
import com.mydroidtools.webviewsource.domain.HtmlStructureExporter
import com.mydroidtools.webviewsource.domain.HtmlTreeParser
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(
    private val repository: SourceRepository,
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var currentDocument: HtmlDocumentModel? = null
    private var activeFetchJob: Job? = null
    private var activeFormatJob: Job? = null

    fun onUrlChanged(value: String) {
        _uiState.update { state ->
            state.copy(
                urlInput = value,
                errorState = if (state.errorState?.isEmptyUrl == true) null else state.errorState,
            )
        }
    }

    fun clearUrl() {
        _uiState.update { it.copy(urlInput = "") }
    }

    fun loadUrl(overrideUrl: String? = null) {
        val rawInput = overrideUrl ?: _uiState.value.urlInput
        val normalized = normalizeUrl(rawInput)
        if (normalized.isBlank() ||
            normalized.equals("https://", ignoreCase = true) ||
            normalized.equals("http://", ignoreCase = true)
        ) {
            activeFetchJob?.cancel()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorState = ErrorUiState(
                        message = "",
                        isSslError = false,
                        isEmptyUrl = true,
                    ),
                )
            }
            return
        }

        val ignoreSsl = _uiState.value.ignoreSsl
        activeFetchJob?.cancel()
        activeFormatJob?.cancel()

        _uiState.update {
            it.copy(
                urlInput = normalized,
                isLoading = true,
                errorState = null,
            )
        }

        activeFetchJob = viewModelScope.launch {
            val result = repository.fetchHtml(normalized, ignoreSsl)
            result.fold(
                onSuccess = { page ->
                    val parsed = try { withContext(computationDispatcher) {
                        val doc = HtmlTreeParser.parse(page.rawHtml)
                        val stateSnapshot = _uiState.value
                        val initialCollapsed = if (stateSnapshot.collapseAll) {
                            doc.collapseAllIds
                        } else {
                            emptySet()
                        }
                        val lines = HtmlDisplayFormatter.format(
                            document = doc,
                            showScript = stateSnapshot.showScript,
                            showStyle = stateSnapshot.showStyle,
                            collapsedIds = initialCollapsed,
                        )
                        ParsedDocumentResult(doc, initialCollapsed, lines)
                    } } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (t: Throwable) {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                hasDocument = false,
                                errorState = ErrorUiState(
                                    message = t.message?.takeIf { it.isNotBlank() } ?: t::class.java.simpleName,
                                    isSslError = false,
                                ),
                            )
                        }
                        return@launch
                    }

                    val doc = parsed.document
                    val initialCollapsed = parsed.collapsedIds
                    val lines = parsed.codeLines
                    currentDocument = doc

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            hasDocument = true,
                            collapsedIds = initialCollapsed,
                            codeLines = lines,
                            errorState = null,
                            pageMetadata = PageMetadata(
                                finalUrl = page.finalUrl,
                                statusCode = page.statusCode,
                                statusMessage = page.statusMessage,
                                byteSize = page.byteSize,
                                elapsedMs = page.elapsedMs,
                                visibleLineCount = lines.size,
                            ),
                        )
                    }
                },
                onFailure = { throwable ->
                    val isSsl = (throwable as? SourceFetchException)?.isSslError == true
                    val message = throwable.message?.takeIf { it.isNotBlank() }
                        ?: throwable::class.java.simpleName
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorState = ErrorUiState(
                                message = message,
                                isSslError = isSsl,
                                isEmptyUrl = false,
                            ),
                        )
                    }
                },
            )
        }
    }

    fun retryWithIgnoreSsl() {
        _uiState.update { it.copy(ignoreSsl = true) }
        loadUrl()
    }

    fun toggleIgnoreSsl() {
        _uiState.update { it.copy(ignoreSsl = !it.ignoreSsl) }
    }

    fun toggleWrap() {
        _uiState.update { it.copy(wrapLines = !it.wrapLines) }
    }

    fun toggleCollapseAll() {
        val doc = currentDocument
        val targetCollapseAll = !_uiState.value.collapseAll
        val nextCollapsed = if (doc != null && targetCollapseAll) {
            doc.collapseAllIds
        } else {
            emptySet()
        }
        _uiState.update {
            it.copy(
                collapseAll = targetCollapseAll,
                collapsedIds = nextCollapsed,
            )
        }
        reformatCurrentDocument()
    }

    fun toggleShowScript() {
        _uiState.update { it.copy(showScript = !it.showScript) }
        reformatCurrentDocument()
    }

    fun toggleShowStyle() {
        _uiState.update { it.copy(showStyle = !it.showStyle) }
        reformatCurrentDocument()
    }

    fun toggleNodeFold(nodeId: Int) {
        val doc = currentDocument ?: return
        if (nodeId !in doc.collapsibleIds) return

        val currentCollapsed = _uiState.value.collapsedIds
        val nextCollapsed = if (nodeId in currentCollapsed) {
            currentCollapsed - nodeId
        } else {
            currentCollapsed + nodeId
        }
        val allCollapsed = doc.collapseAllIds.isNotEmpty() &&
            nextCollapsed.containsAll(doc.collapseAllIds)

        _uiState.update {
            it.copy(
                collapsedIds = nextCollapsed,
                collapseAll = allCollapsed,
            )
        }
        reformatCurrentDocument()
    }

    fun exportVisibleStructure(): ExportedStructure? {
        val doc = currentDocument ?: return null
        val state = _uiState.value
        return HtmlStructureExporter.exportVisibleStructure(
            document = doc,
            showScript = state.showScript,
            showStyle = state.showStyle,
            collapsedIds = state.collapsedIds,
        )
    }

    fun onSharedTextReceived(sharedText: String) {
        val extracted = URL_REGEX.find(sharedText)?.value ?: sharedText.trim()
        if (extracted.isBlank()) return
        loadUrl(extracted)
    }

    private fun reformatCurrentDocument() {
        val doc = currentDocument ?: return
        val snapshot = _uiState.value
        activeFormatJob?.cancel()
        activeFormatJob = viewModelScope.launch {
            val formatted = try {
                withContext(computationDispatcher) {
                    HtmlDisplayFormatter.format(
                        document = doc,
                        showScript = snapshot.showScript,
                        showStyle = snapshot.showStyle,
                        collapsedIds = snapshot.collapsedIds,
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (t: Throwable) {
                return@launch
            }
            _uiState.update { state ->
                state.copy(
                    codeLines = formatted,
                    pageMetadata = state.pageMetadata?.copy(visibleLineCount = formatted.size),
                )
            }
        }
    }

    private data class ParsedDocumentResult(
        val document: HtmlDocumentModel,
        val collapsedIds: Set<Int>,
        val codeLines: List<CodeLine>,
    )

    companion object {
        private val URL_REGEX = Regex("https?://[^\\s\"'<>]+")

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository = OkHttpSourceRepository()) as T
            }
        }
    }
}
