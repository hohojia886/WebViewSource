// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SyntaxColors(
    val tag: Color,
    val attribute: Color,
    val value: Color,
    val bracket: Color,
    val comment: Color,
    val text: Color,
    val data: Color,
    val foldBadgeContainer: Color,
    val foldBadgeContent: Color,
    val lineNumber: Color,
    val gutterBackground: Color,
)

val LightSyntaxColors = SyntaxColors(
    tag = Color(0xFF0550AE),
    attribute = Color(0xFF953800),
    value = Color(0xFF116329),
    bracket = Color(0xFF6E7781),
    comment = Color(0xFF57606A),
    text = Color(0xFF1F2328),
    data = Color(0xFF6639BA),
    foldBadgeContainer = Color(0xFFDDF4FF),
    foldBadgeContent = Color(0xFF0969DA),
    lineNumber = Color(0xFF59636E),
    gutterBackground = Color(0xFFF6F8FA),
)

val DarkSyntaxColors = SyntaxColors(
    tag = Color(0xFF79C0FF),
    attribute = Color(0xFFFFA657),
    value = Color(0xFF7EE787),
    bracket = Color(0xFF8B949E),
    comment = Color(0xFF8B949E),
    text = Color(0xFFE6EDF3),
    data = Color(0xFFD2A8FF),
    foldBadgeContainer = Color(0xFF1F334D),
    foldBadgeContent = Color(0xFF79C0FF),
    lineNumber = Color(0xFF8B949E),
    gutterBackground = Color(0xFF10151E),
)

val LocalSyntaxColors = staticCompositionLocalOf { LightSyntaxColors }
