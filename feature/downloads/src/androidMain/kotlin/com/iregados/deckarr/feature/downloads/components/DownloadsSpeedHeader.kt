package com.iregados.deckarr.feature.downloads.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_up

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.util.extension.toFormatedSpeed

@Composable
fun DownloadsSpeedHeader(
    totalDownloadSpeed: Int,
    totalUploadSpeed: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(18.dp),
            imageVector = MaterialSymbols.OutlinedFilled.Keyboard_arrow_down,
            contentDescription = "Download",
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = totalDownloadSpeed.toFormatedSpeed(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = totalUploadSpeed.toFormatedSpeed(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            modifier = Modifier.size(18.dp),
            imageVector = MaterialSymbols.OutlinedFilled.Keyboard_arrow_up,
            contentDescription = "Upload",
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}
