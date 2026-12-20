package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.composables.icons.materialsymbols.outlinedfilled.Subtitles

@Composable
fun MediaSearchActionsRow(
    onSearchReleasesClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSubtitlesButton: Boolean = false,
    onSearchSubtitlesClick: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DeckarrButton(
            onClick = onSearchReleasesClick,
            modifier = Modifier.weight(1f),
            style = DeckarrButtonStyle.Tonal,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Search,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (showSubtitlesButton) "Releases" else "Search releases",
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (showSubtitlesButton) {
            DeckarrButton(
                onClick = onSearchSubtitlesClick,
                modifier = Modifier.weight(1f),
                style = DeckarrButtonStyle.Tonal,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = MaterialSymbols.OutlinedFilled.Subtitles,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Subtitles",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
