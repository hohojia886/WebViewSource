// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mydroidtools.webviewsource.R
import com.mydroidtools.webviewsource.domain.CodeLine
import com.mydroidtools.webviewsource.domain.CodeTokenType
import com.mydroidtools.webviewsource.ui.theme.CodeTextStyle
import com.mydroidtools.webviewsource.ui.theme.LineNumberTextStyle
import com.mydroidtools.webviewsource.ui.theme.LocalSyntaxColors
import com.mydroidtools.webviewsource.ui.theme.SyntaxColors

@Composable
fun CodeViewer(
    codeLines: List<CodeLine>,
    wrapLines: Boolean,
    onToggleFold: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val syntaxColors = LocalSyntaxColors.current
    val horizontalScrollState = rememberScrollState()
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    LaunchedEffect(wrapLines) {
        if (wrapLines) {
            horizontalScrollState.scrollTo(0)
        }
    }

    val maxLineNumberDigits = remember(codeLines.size) {
        codeLines.lastOrNull()?.lineNumber?.toString()?.length?.coerceAtLeast(3) ?: 3
    }
    val lineNumberColumnWidth = remember(maxLineNumberDigits) {
        (maxLineNumberDigits * 8 + 14).dp
    }
    val gutterWidth = remember(lineNumberColumnWidth) {
        lineNumberColumnWidth + 24.dp
    }

    val measuredMaxTextWidthDp = remember(codeLines, wrapLines, textMeasurer, density) {
        if (wrapLines || codeLines.isEmpty()) {
            0.dp
        } else {
            val candidates = codeLines
                .sortedByDescending { line ->
                    line.indentLevel * 4 + line.tokens.sumOf { token ->
                        token.text.sumOf { ch -> if (ch.code > 0x7F) 2 else 1 }
                    }
                }
                .take(12)

            val maxPx = candidates.maxOfOrNull { line ->
                textMeasurer.measure(
                    text = line.plainText,
                    style = CodeTextStyle,
                    maxLines = 1,
                    softWrap = false,
                ).size.width
            } ?: 0

            with(density) { maxPx.toDp() }.coerceAtMost(MAX_CONTENT_WIDTH)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val viewportWidth = maxWidth
            val contentWidth = maxOf(
                viewportWidth,
                measuredMaxTextWidthDp + gutterWidth + 32.dp,
            ).coerceAtMost(maxOf(viewportWidth, MAX_CONTENT_WIDTH))

            SelectionContainer(modifier = Modifier.fillMaxSize()) {
                if (wrapLines) {
                    CodeLinesList(
                        codeLines = codeLines,
                        wrapLines = true,
                        lineNumberColumnWidth = lineNumberColumnWidth,
                        syntaxColors = syntaxColors,
                        onToggleFold = onToggleFold,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .horizontalScroll(horizontalScrollState),
                    ) {
                        CodeLinesList(
                            codeLines = codeLines,
                            wrapLines = false,
                            lineNumberColumnWidth = lineNumberColumnWidth,
                            syntaxColors = syntaxColors,
                            onToggleFold = onToggleFold,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(contentWidth),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeLinesList(
    codeLines: List<CodeLine>,
    wrapLines: Boolean,
    lineNumberColumnWidth: Dp,
    syntaxColors: SyntaxColors,
    onToggleFold: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 14.dp, bottom = 92.dp),
    ) {
        items(
            items = codeLines,
            key = { it.key },
        ) { line ->
            CodeLineRow(
                line = line,
                wrapLines = wrapLines,
                lineNumberColumnWidth = lineNumberColumnWidth,
                syntaxColors = syntaxColors,
                onToggleFold = onToggleFold,
            )
        }
    }
}

@Composable
private fun CodeLineRow(
    line: CodeLine,
    wrapLines: Boolean,
    lineNumberColumnWidth: Dp,
    syntaxColors: SyntaxColors,
    onToggleFold: (Int) -> Unit,
) {
    val nodeId = line.collapsibleNodeId
    val annotatedLine = remember(line, syntaxColors, onToggleFold) {
        buildAnnotatedCodeLine(
            line = line,
            syntaxColors = syntaxColors,
            onToggleFold = onToggleFold,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        DisableSelection {
            val gutterBaseModifier = Modifier
                .background(syntaxColors.gutterBackground)
                .padding(start = 6.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)

            val foldLabel = if (line.isCollapsed) {
                stringResource(R.string.cd_fold_expand)
            } else {
                stringResource(R.string.cd_fold_collapse)
            }

            val gutterModifier = if (nodeId != null) {
                gutterBaseModifier.clickable(
                    role = Role.Button,
                    onClickLabel = foldLabel,
                    onClick = { onToggleFold(nodeId) },
                )
            } else {
                gutterBaseModifier
            }

            Row(
                modifier = gutterModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = line.lineNumber.toString(),
                    modifier = Modifier.width(lineNumberColumnWidth),
                    style = LineNumberTextStyle,
                    color = syntaxColors.lineNumber,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    softWrap = false,
                )

                if (nodeId != null) {
                    Icon(
                        imageVector = if (line.isCollapsed) {
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight
                        } else {
                            Icons.Rounded.KeyboardArrowDown
                        },
                        contentDescription = foldLabel,
                        tint = syntaxColors.foldBadgeContent,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Spacer(modifier = Modifier.width(18.dp))
                }
            }
        }

        Text(
            text = annotatedLine,
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
            style = CodeTextStyle,
            softWrap = wrapLines,
        )
    }
}

private fun buildAnnotatedCodeLine(
    line: CodeLine,
    syntaxColors: SyntaxColors,
    onToggleFold: (Int) -> Unit,
): AnnotatedString = buildAnnotatedString {
    if (line.indentLevel > 0) {
        append("    ".repeat(line.indentLevel))
    }

    val nodeId = line.collapsibleNodeId
    if (nodeId != null) {
        pushLink(
            LinkAnnotation.Clickable(
                tag = "fold_$nodeId",
                styles = TextLinkStyles(),
                linkInteractionListener = { onToggleFold(nodeId) },
            )
        )
    }

    line.tokens.forEach { token ->
        val start = length
        append(token.text)
        val style = when (token.type) {
            CodeTokenType.Bracket -> SpanStyle(color = syntaxColors.bracket)
            CodeTokenType.TagName -> SpanStyle(
                color = syntaxColors.tag,
                fontWeight = FontWeight.Medium,
            )
            CodeTokenType.AttrName -> SpanStyle(color = syntaxColors.attribute)
            CodeTokenType.Equals -> SpanStyle(color = syntaxColors.bracket)
            CodeTokenType.AttrValue -> SpanStyle(color = syntaxColors.value)
            CodeTokenType.Text -> SpanStyle(color = syntaxColors.text)
            CodeTokenType.Data -> SpanStyle(color = syntaxColors.data)
            CodeTokenType.Comment -> SpanStyle(color = syntaxColors.comment)
            CodeTokenType.FoldEllipsis -> SpanStyle(
                color = syntaxColors.foldBadgeContent,
                background = syntaxColors.foldBadgeContainer,
                fontWeight = FontWeight.SemiBold,
            )
        }
        addStyle(style = style, start = start, end = length)
    }

    if (nodeId != null) {
        pop()
    }
}

/** Keeps layout widths safely below Compose's Constraints limit (~262k px). */
private val MAX_CONTENT_WIDTH = 20000.dp
