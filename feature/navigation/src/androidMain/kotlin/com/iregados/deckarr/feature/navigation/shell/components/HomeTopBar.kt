package com.iregados.deckarr.feature.navigation.shell.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.composables.icons.materialsymbols.outlinedfilled.Settings
import com.iregados.deckarr.core.util.extension.sharedSearchBarBounds
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.DownloadsSpeedSummary
import com.iregados.deckarr.feature.navigation.shell.animateAmbientTint
import com.iregados.deckarr.feature.search.SearchType
import kotlin.math.roundToInt

private val BarRowHeight = 56.dp
private val BarVerticalPadding = 8.dp
private val BarTotalHeight = BarRowHeight + BarVerticalPadding * 2
private val ScrolledFadeDistance = 96.dp
private const val CollapseFadeMultiplier = 1.4f
private const val DarkTopBarTintMix = 0.22f
private const val LightTopBarTintMix = 0.16f
private const val DarkPillTintMix = 0.08f
private const val LightPillTintMix = 0.04f

@Composable
fun HomeTopBar(
    activeTab: BottomNavTab,
    downloadsSpeedSummary: DownloadsSpeedSummary,
    scrollBehavior: TopAppBarScrollBehavior,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    ambientColor: Color? = null,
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

    val scrolledContainerColor = animateAmbientTint(
        baseColor = MaterialTheme.colorScheme.surfaceContainer,
        ambientColor = ambientColor,
        darkMix = DarkTopBarTintMix,
        lightMix = LightTopBarTintMix,
        label = "HomeTopBarScrolledContainerColor",
    )
    val pillBaseColor = if (ambientColor != null) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val pillContainerColor by animateAmbientTint(
        baseColor = pillBaseColor,
        ambientColor = ambientColor,
        darkMix = DarkPillTintMix,
        lightMix = LightPillTintMix,
        label = "HomeTopBarPillContainerColor",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val alpha = (-scrollBehavior.state.contentOffset / ScrolledFadeDistance.toPx())
                    .coerceIn(0f, 1f)
                if (alpha > 0f) {
                    drawRect(scrolledContainerColor.value.copy(alpha = alpha))
                }
            }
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
                    containerColor = pillContainerColor,
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f),
                )

                BottomNavTab.SERIES -> HomeSearchPill(
                    placeholder = "Search series",
                    sharedKey = SearchType.Series.name,
                    containerColor = pillContainerColor,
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
                    containerColor = pillContainerColor,
                    contentColor = MaterialTheme.colorScheme.onSurface,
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
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(BarRowHeight)
            .clip(CircleShape)
            .sharedSearchBarBounds(sharedKey),
        shape = CircleShape,
        color = containerColor,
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
                tint = MaterialTheme.colorScheme.onSurface,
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
