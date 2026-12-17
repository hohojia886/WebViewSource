// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.data

import android.annotation.SuppressLint
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.security.SecureRandom
import java.security.cert.CertPathValidatorException
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlin.coroutines.resume

/**
 * OkHttp-backed [SourceRepository] supporting both strict TLS verification and an explicit
 * user-toggled trust-all client for inspecting self-signed / staging endpoints.
 */
class OkHttpSourceRepository : SourceRepository {

    private val defaultClient: OkHttpClient by lazy {
        baseClientBuilder().build()
    }

    private val unsafeClient: OkHttpClient by lazy {
        createUnsafeOkHttpClient()
    }

    override suspend fun fetchHtml(url: String, ignoreSsl: Boolean): Result<FetchedPage> {
        val normalizedUrl = normalizeUrl(url)
        if (normalizedUrl.isBlank()) {
            return Result.failure(SourceFetchException("URL cannot be empty", isSslError = false))
        }

        val request = try {
            Request.Builder()
                .url(normalizedUrl)
                .header("User-Agent", DEFAULT_USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()
        } catch (e: IllegalArgumentException) {
            return Result.failure(
                SourceFetchException(
                    message = e.message ?: "Invalid URL",
                    isSslError = false,
                    cause = e,
                )
            )
        }

        val client = if (ignoreSsl) unsafeClient else defaultClient
        val startNanos = System.nanoTime()

        return suspendCancellableCoroutine { continuation ->
            val call = client.newCall(request)
            continuation.invokeOnCancellation {
                call.cancel()
            }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isCancelled) return
                    val sslFailure = isSslException(e)
                    val message = e.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: e::class.java.simpleName
                    continuation.resume(
                        Result.failure(
                            SourceFetchException(
                                message = message,
                                isSslError = sslFailure,
                                cause = e,
                            )
                        )
                    )
                }

                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isCancelled) {
                        response.close()
                        return
                    }
                    try {
                        response.use { res ->
                            val rawHtml = res.body.string()
                            val elapsedMs = ((System.nanoTime() - startNanos) / 1_000_000L)
                                .coerceAtLeast(1L)

                            if (!res.isSuccessful && rawHtml.isBlank()) {
                                val httpMsg = buildString {
                                    append("HTTP ")
                                    append(res.code)
                                    if (res.message.isNotBlank()) {
                                        append(' ')
                                        append(res.message)
                                    }
                                }
                                continuation.resume(
                                    Result.failure(
                                        SourceFetchException(
                                            message = httpMsg,
                                            isSslError = false,
                                        )
                                    )
                                )
                                return
                            }

                            val byteSize = rawHtml.toByteArray(Charsets.UTF_8).size
                            continuation.resume(
                                Result.success(
                                    FetchedPage(
                                        requestedUrl = normalizedUrl,
                                        finalUrl = res.request.url.toString(),
                                        statusCode = res.code,
                                        statusMessage = res.message,
                                        contentType = res.header("Content-Type"),
                                        rawHtml = rawHtml,
                                        byteSize = byteSize,
                                        elapsedMs = elapsedMs,
                                    )
                                )
                            )
                        }
                    } catch (e: Exception) {
                        if (continuation.isCancelled) return
                        continuation.resume(
                            Result.failure(
                                SourceFetchException(
                                    message = e.localizedMessage ?: "Failed to read response",
                                    isSslError = isSslException(e),
                                    cause = e,
                                )
                            )
                        )
                    }
                }
            })
        }
    }

    private fun baseClientBuilder(): OkHttpClient.Builder {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
    }

    @SuppressLint("CustomX509TrustManager", "TrustAllX509TrustManager")
    private fun createUnsafeOkHttpClient(): OkHttpClient {
        // Explicit opt-in client enabled only when the user activates "Ignore SSL" for dev/testing.
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            }
        )
        val sslContext = SSLContext.getInstance("TLS").apply {
            init(null, trustAllCerts, SecureRandom())
        }
        val trustManager = trustAllCerts[0] as X509TrustManager
        return baseClientBuilder()
            .sslSocketFactory(sslContext.socketFactory, trustManager)
            .hostnameVerifier { _, _ -> true }
            .build()
    }

    private fun isSslException(throwable: Throwable): Boolean {
        val visited = HashSet<Throwable>()
        var current: Throwable? = throwable
        while (current != null && visited.add(current)) {
            if (current is SSLException ||
                current is CertPathValidatorException ||
                current is CertificateException
            ) {
                return true
            }
            current = current.cause
        }
        return false
    }

    private companion object {
        const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}
