// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.data

/**
 * Result metadata and raw HTML payload returned from a webpage fetch.
 */
data class FetchedPage(
    val requestedUrl: String,
    val finalUrl: String,
    val statusCode: Int,
    val statusMessage: String,
    val contentType: String?,
    val rawHtml: String,
    val byteSize: Int,
    val elapsedMs: Long,
)

/**
 * Fetch exception carrying whether the failure originated from TLS/SSL validation.
 */
class SourceFetchException(
    message: String,
    val isSslError: Boolean,
    cause: Throwable? = null,
) : Exception(message, cause)

interface SourceRepository {
    suspend fun fetchHtml(url: String, ignoreSsl: Boolean): Result<FetchedPage>
}

/**
 * Trims [raw] and prepends `https://` when no HTTP(S) scheme is present.
 */
fun normalizeUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val lower = trimmed.lowercase()
    return if (lower.startsWith("http://") || lower.startsWith("https://")) {
        trimmed
    } else {
        "https://$trimmed"
    }
}
