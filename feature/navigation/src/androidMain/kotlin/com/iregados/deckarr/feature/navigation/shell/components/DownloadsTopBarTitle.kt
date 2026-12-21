package com.iregados.deckarr.feature.navigation.shell.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_up
import com.iregados.deckarr.core.util.extension.toFormatedSpeed
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.DownloadsSpeedSummary

@Composable
internal fun DownloadsTopBarTitle(
    speedSummary: DownloadsSpeedSummary,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(start = 4.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = BottomNavTab.DOWNLOADS.label,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        AnimatedVisibility(
            visible = speedSummary.isVisible,
            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SpeedStat(
                    icon = MaterialSymbols.OutlinedFilled.Keyboard_arrow_down,
                    contentDescription = "Download",
                    speed = speedSummary.totalDownloadSpeed,
                    color = MaterialTheme.colorScheme.primary,
                )

                SpeedStat(
                    icon = MaterialSymbols.OutlinedFilled.Keyboard_arrow_up,
                    contentDescription = "Upload",
                    speed = speedSummary.totalUploadSpeed,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SpeedStat(
    icon: ImageVector,
    contentDescription: String,
    speed: Int,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(16.dp),
            tint = color,
        )
        Text(
            text = speed.toFormatedSpeed(),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            maxLines = 1,
        )
    }
}
