// SPDX-License-Identifier: GPL-3.0-or-later

package com.mydroidtools.webviewsource.ui.main.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.GppMaybe
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mydroidtools.webviewsource.R

@Composable
fun FilterChipsBar(
    showScript: Boolean,
    showStyle: Boolean,
    collapseAll: Boolean,
    wrapLines: Boolean,
    ignoreSsl: Boolean,
    onToggleShowScript: () -> Unit,
    onToggleShowStyle: () -> Unit,
    onToggleCollapseAll: () -> Unit,
    onToggleWrap: () -> Unit,
    onToggleIgnoreSsl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "script") {
            FilterChip(
                selected = showScript,
                onClick = onToggleShowScript,
                label = { Text(text = stringResource(R.string.filter_script)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }

        item(key = "css") {
            FilterChip(
                selected = showStyle,
                onClick = onToggleShowStyle,
                label = { Text(text = stringResource(R.string.filter_css)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }

        item(key = "collapse") {
            FilterChip(
                selected = collapseAll,
                onClick = onToggleCollapseAll,
                label = { Text(text = stringResource(R.string.filter_collapse_all)) },
                leadingIcon = {
                    Icon(
                        imageVector = if (collapseAll) {
                            Icons.Rounded.UnfoldMore
                        } else {
                            Icons.Rounded.UnfoldLess
                        },
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }

        item(key = "wrap") {
            FilterChip(
                selected = wrapLines,
                onClick = onToggleWrap,
                label = { Text(text = stringResource(R.string.filter_wrap)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.WrapText,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }

        item(key = "ignore_ssl") {
            FilterChip(
                selected = ignoreSsl,
                onClick = onToggleIgnoreSsl,
                label = { Text(text = stringResource(R.string.filter_ignore_ssl)) },
                leadingIcon = {
                    Icon(
                        imageVector = if (ignoreSsl) {
                            Icons.Rounded.GppMaybe
                        } else {
                            Icons.Rounded.VerifiedUser
                        },
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            )
        }
    }
}
