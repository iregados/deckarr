package com.iregados.deckarr.feature.navigation.shell.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_up
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.composables.icons.materialsymbols.outlinedfilled.Settings
import com.iregados.deckarr.core.util.extension.sharedSearchBarBounds
import com.iregados.deckarr.core.util.extension.toFormatedSpeed
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.DownloadsSpeedSummary
import com.iregados.deckarr.feature.search.SearchType
import kotlin.math.roundToInt

private val BarRowHeight = 56.dp
private val BarVerticalPadding = 8.dp
private val BarTotalHeight = BarRowHeight + BarVerticalPadding * 2
private const val ScrolledOverlapThreshold = 0.01f
private const val CollapseFadeMultiplier = 1.4f

@Composable
fun HomeTopBar(
    activeTab: BottomNavTab,
    downloadsSpeedSummary: DownloadsSpeedSummary,
    scrollBehavior: TopAppBarScrollBehavior,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val heightOffsetLimit = remember(density) {
        -with(density) { BarTotalHeight.roundToPx().toFloat() }
    }
    SideEffect {
        if (scrollBehavior.state.heightOffsetLimit != heightOffsetLimit) {
            scrollBehavior.state.heightOffsetLimit = heightOffsetLimit
        }
    }

    val isScrolled by remember(scrollBehavior) {
        derivedStateOf { scrollBehavior.state.overlappedFraction > ScrolledOverlapThreshold }
    }
    val containerColor = animateColorAsState(
        targetValue = if (isScrolled) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "HomeTopBarContainerColor",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind { drawRect(containerColor.value) }
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val heightOffset = scrollBehavior.state.heightOffset.roundToInt()
                    val height = (placeable.height + heightOffset).coerceAtLeast(0)
                    layout(placeable.width, height) {
                        placeable.placeRelative(0, heightOffset)
                    }
                }
                .graphicsLayer {
                    alpha = (1f - scrollBehavior.state.collapsedFraction * CollapseFadeMultiplier)
                        .coerceIn(0f, 1f)
                }
                .height(BarTotalHeight)
                .padding(horizontal = 16.dp, vertical = BarVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (activeTab) {
                BottomNavTab.MOVIES -> HomeSearchPill(
                    placeholder = "Search movies",
                    sharedKey = SearchType.Movies.name,
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f),
                )

                BottomNavTab.SERIES -> HomeSearchPill(
                    placeholder = "Search series",
                    sharedKey = SearchType.Series.name,
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f),
                )

                BottomNavTab.DOWNLOADS -> DownloadsTopBarTitle(
                    speedSummary = downloadsSpeedSummary,
                    modifier = Modifier.weight(1f),
                )
            }

            FilledTonalIconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(BarRowHeight),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = MaterialSymbols.OutlinedFilled.Settings,
                    contentDescription = "Settings",
                )
            }
        }
    }
}

@Composable
private fun HomeSearchPill(
    placeholder: String,
    sharedKey: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(BarRowHeight)
            .clip(CircleShape)
            .sharedSearchBarBounds(sharedKey),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                .height(BarRowHeight)
                .padding(start = 16.dp, end = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Search,
                contentDescription = null,
            )

            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DownloadsTopBarTitle(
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
