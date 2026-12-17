// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main

import com.mydroidtools.webviewsource.domain.CodeLine

data class PageMetadata(
    val finalUrl: String,
    val statusCode: Int,
    val statusMessage: String,
    val byteSize: Int,
    val elapsedMs: Long,
    val visibleLineCount: Int,
)

data class ErrorUiState(
    val message: String,
    val isSslError: Boolean,
    val isEmptyUrl: Boolean = false,
)

data class MainUiState(
    val urlInput: String = "https://",
    val isLoading: Boolean = false,
    val ignoreSsl: Boolean = false,
    val wrapLines: Boolean = false,
    val collapseAll: Boolean = false,
    val showScript: Boolean = true,
    val showStyle: Boolean = true,
    val collapsedIds: Set<Int> = emptySet(),
    val pageMetadata: PageMetadata? = null,
    val codeLines: List<CodeLine> = emptyList(),
    val errorState: ErrorUiState? = null,
    val hasDocument: Boolean = false,
)
