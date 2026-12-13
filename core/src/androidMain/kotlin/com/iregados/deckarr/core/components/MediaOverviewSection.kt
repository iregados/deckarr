package com.iregados.deckarr.core.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun MediaOverviewSection(
    overview: String,
    contentKey: Any,
    modifier: Modifier = Modifier,
) {
    if (overview.isBlank()) return

    var expanded by remember(contentKey) { mutableStateOf(false) }
    var hasOverflow by remember(contentKey) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Overview",
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
        Text(
            text = overview,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!expanded) {
                    hasOverflow = result.hasVisualOverflow
                }
            },
        )
        if (hasOverflow || expanded) {
            DeckarrButton(
                onClick = { expanded = !expanded },
                style = DeckarrButtonStyle.Text,
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(if (expanded) "Show less" else "Show more")
            }
        }
    }
}
