// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mydroidtools.webviewsource.R
import com.mydroidtools.webviewsource.domain.HtmlDisplayFormatter
import com.mydroidtools.webviewsource.domain.HtmlTreeParser
import com.mydroidtools.webviewsource.ui.main.components.AppBrandIcon
import com.mydroidtools.webviewsource.ui.main.components.CodeViewer
import com.mydroidtools.webviewsource.ui.main.components.EmptySourceState
import com.mydroidtools.webviewsource.ui.main.components.ErrorSourceState
import com.mydroidtools.webviewsource.ui.main.components.FilterChipsBar
import com.mydroidtools.webviewsource.ui.main.components.UrlInputBar
import com.mydroidtools.webviewsource.ui.theme.WebViewSourceTheme
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val resources = LocalResources.current

    MainScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onUrlChanged = viewModel::onUrlChanged,
        onClearUrl = viewModel::clearUrl,
        onLoadClick = { viewModel.loadUrl() },
        onSampleUrlClick = { sample -> viewModel.loadUrl(sample) },
        onRetryClick = { viewModel.loadUrl() },
        onRetryIgnoreSslClick = viewModel::retryWithIgnoreSsl,
        onToggleIgnoreSsl = viewModel::toggleIgnoreSsl,
        onToggleWrap = viewModel::toggleWrap,
        onToggleCollapseAll = viewModel::toggleCollapseAll,
        onToggleShowScript = viewModel::toggleShowScript,
        onToggleShowStyle = viewModel::toggleShowStyle,
        onToggleNodeFold = viewModel::toggleNodeFold,
        onCopyStructureClick = {
            val exported = viewModel.exportVisibleStructure()
            if (exported == null || exported.text.isBlank()) {
                val emptyMsg = resources.getString(R.string.nothing_to_copy_message)
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(emptyMsg)
                }
            } else {
                val clipboard = ContextCompat.getSystemService(context, ClipboardManager::class.java)
                clipboard?.setPrimaryClip(ClipData.newPlainText("HTML Structure", exported.text))
                val copiedMsg = resources.getString(
                    R.string.copied_structure_message,
                    exported.lineCount,
                )
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(copiedMsg)
                }
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContent(
    uiState: MainUiState,
    snackbarHostState: SnackbarHostState,
    onUrlChanged: (String) -> Unit,
    onClearUrl: () -> Unit,
    onLoadClick: () -> Unit,
    onSampleUrlClick: (String) -> Unit,
    onRetryClick: () -> Unit,
    onRetryIgnoreSslClick: () -> Unit,
    onToggleIgnoreSsl: () -> Unit,
    onToggleWrap: () -> Unit,
    onToggleCollapseAll: () -> Unit,
    onToggleShowScript: () -> Unit,
    onToggleShowStyle: () -> Unit,
    onToggleNodeFold: (Int) -> Unit,
    onCopyStructureClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showCopyFab = uiState.hasDocument && uiState.codeLines.isNotEmpty() && uiState.errorState == null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppBrandIcon(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentDescription = stringResource(R.string.cd_app_icon),
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                uiState.pageMetadata?.let { meta ->
                                    Text(
                                        text = stringResource(
                                            R.string.metadata_summary,
                                            meta.statusCode,
                                            formatByteSize(meta.byteSize),
                                            meta.visibleLineCount,
                                            meta.elapsedMs,
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                AnimatedVisibility(visible = uiState.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showCopyFab,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                ExtendedFloatingActionButton(
                    onClick = onCopyStructureClick,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(text = stringResource(R.string.action_copy_structure))
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) {
            UrlInputBar(
                urlInput = uiState.urlInput,
                isLoading = uiState.isLoading,
                onUrlChanged = onUrlChanged,
                onClearClick = onClearUrl,
                onLoadClick = onLoadClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )

            FilterChipsBar(
                showScript = uiState.showScript,
                showStyle = uiState.showStyle,
                collapseAll = uiState.collapseAll,
                wrapLines = uiState.wrapLines,
                ignoreSsl = uiState.ignoreSsl,
                onToggleShowScript = onToggleShowScript,
                onToggleShowStyle = onToggleShowStyle,
                onToggleCollapseAll = onToggleCollapseAll,
                onToggleWrap = onToggleWrap,
                onToggleIgnoreSsl = onToggleIgnoreSsl,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp),
            ) {
                when {
                    uiState.errorState != null -> {
                        ErrorSourceState(
                            error = uiState.errorState,
                            onRetry = onRetryClick,
                            onRetryIgnoreSsl = onRetryIgnoreSslClick,
                        )
                    }

                    uiState.hasDocument -> {
                        CodeViewer(
                            codeLines = uiState.codeLines,
                            wrapLines = uiState.wrapLines,
                            onToggleFold = onToggleNodeFold,
                        )
                    }

                    else -> {
                        EmptySourceState(
                            onSampleUrlClick = onSampleUrlClick,
                        )
                    }
                }
            }
        }
    }
}

private fun formatByteSize(bytes: Int): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
}

private fun previewSampleUiState(): MainUiState {
    val sampleHtml = """
        <!doctype html>
        <html lang="en">
        <head>
            <meta charset="utf-8">
            <title>WebViewSource Demo</title>
            <style>body { font-family: sans-serif; }</style>
        </head>
        <body>
            <!-- Hero section -->
            <header class="top-bar">
                <h1>Example Domain</h1>
                <nav id="main-nav">
                    <a href="https://example.com/docs">Docs</a>
                </nav>
            </header>
            <main>
                <p>Inspect clean HTML syntax and copy pure tag structure.</p>
            </main>
            <script>console.log("ready");</script>
        </body>
        </html>
    """.trimIndent()
    val doc = HtmlTreeParser.parse(sampleHtml)
    val collapsed = setOf(doc.collapseAllIds.first())
    val lines = HtmlDisplayFormatter.format(
        document = doc,
        showScript = true,
        showStyle = true,
        collapsedIds = collapsed,
    )
    return MainUiState(
        urlInput = "https://example.com",
        hasDocument = true,
        collapsedIds = collapsed,
        codeLines = lines,
        pageMetadata = PageMetadata(
            finalUrl = "https://example.com/",
            statusCode = 200,
            statusMessage = "OK",
            byteSize = 14560,
            elapsedMs = 142,
            visibleLineCount = lines.size,
        ),
    )
}

@Preview(name = "Main Screen - Loaded Light", showSystemUi = true, device = Devices.PHONE)
@Composable
private fun MainScreenLoadedLightPreview() {
    WebViewSourceTheme(darkTheme = false, dynamicColor = false) {
        MainScreenContent(
            uiState = previewSampleUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onUrlChanged = {},
            onClearUrl = {},
            onLoadClick = {},
            onSampleUrlClick = {},
            onRetryClick = {},
            onRetryIgnoreSslClick = {},
            onToggleIgnoreSsl = {},
            onToggleWrap = {},
            onToggleCollapseAll = {},
            onToggleShowScript = {},
            onToggleShowStyle = {},
            onToggleNodeFold = {},
            onCopyStructureClick = {},
        )
    }
}

@Preview(
    name = "Main Screen - Loaded Dark",
    showSystemUi = true,
    device = Devices.PHONE,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun MainScreenLoadedDarkPreview() {
    WebViewSourceTheme(darkTheme = true, dynamicColor = false) {
        MainScreenContent(
            uiState = previewSampleUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onUrlChanged = {},
            onClearUrl = {},
            onLoadClick = {},
            onSampleUrlClick = {},
            onRetryClick = {},
            onRetryIgnoreSslClick = {},
            onToggleIgnoreSsl = {},
            onToggleWrap = {},
            onToggleCollapseAll = {},
            onToggleShowScript = {},
            onToggleShowStyle = {},
            onToggleNodeFold = {},
            onCopyStructureClick = {},
        )
    }
}

@Preview(name = "Main Screen - Empty", showSystemUi = true, device = Devices.PHONE)
@Composable
private fun MainScreenEmptyLightPreview() {
    WebViewSourceTheme(darkTheme = false, dynamicColor = false) {
        MainScreenContent(
            uiState = MainUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onUrlChanged = {},
            onClearUrl = {},
            onLoadClick = {},
            onSampleUrlClick = {},
            onRetryClick = {},
            onRetryIgnoreSslClick = {},
            onToggleIgnoreSsl = {},
            onToggleWrap = {},
            onToggleCollapseAll = {},
            onToggleShowScript = {},
            onToggleShowStyle = {},
            onToggleNodeFold = {},
            onCopyStructureClick = {},
        )
    }
}

@Preview(
    name = "Main Screen - SSL Error Dark",
    showSystemUi = true,
    device = Devices.PHONE,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun MainScreenSslErrorDarkPreview() {
    WebViewSourceTheme(darkTheme = true, dynamicColor = false) {
        MainScreenContent(
            uiState = MainUiState(
                urlInput = "https://self-signed.badssl.com",
                errorState = ErrorUiState(
                    message = "javax.net.ssl.SSLHandshakeException: Trust anchor for certification path not found.",
                    isSslError = true,
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onUrlChanged = {},
            onClearUrl = {},
            onLoadClick = {},
            onSampleUrlClick = {},
            onRetryClick = {},
            onRetryIgnoreSslClick = {},
            onToggleIgnoreSsl = {},
            onToggleWrap = {},
            onToggleCollapseAll = {},
            onToggleShowScript = {},
            onToggleShowStyle = {},
            onToggleNodeFold = {},
            onCopyStructureClick = {},
        )
    }
}

@Preview(name = "App Icon (Code Lens)")
@Composable
private fun AppIconPreview() {
    WebViewSourceTheme(darkTheme = false, dynamicColor = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppBrandIcon(
                modifier = Modifier.size(96.dp),
                shape = RoundedCornerShape(22.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            AppBrandIcon(
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
            )
        }
    }
}
