package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun <T> FilterSelector(
    filters: List<T>,
    selectedFilter: T,
    defaultFilter: T,
    filterLabel: (T) -> String,
    contentDescription: String,
    onFilterSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (filters.isEmpty()) return

    val listState = rememberLazyListState()
    val selectedIndex = filters.indexOf(selectedFilter)

    LaunchedEffect(selectedIndex) {
        if (selectedIndex < 0) return@LaunchedEffect
        val layoutInfo = listState.layoutInfo
        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        val visibleEnd = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding
        val isFullyVisible = itemInfo != null &&
            itemInfo.offset >= 0 &&
            (itemInfo.offset + itemInfo.size) <= visibleEnd
        if (!isFullyVisible) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .selectableGroup()
            .semantics { this.contentDescription = contentDescription },
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = filters,
            key = { filter -> filterLabel(filter) },
        ) { filter ->
            val isSelected = filter == selectedFilter
            FilterOptionButton(
                label = filterLabel(filter),
                isSelected = isSelected,
                onClick = {
                    val nextFilter = if (isSelected && filter != defaultFilter) {
                        defaultFilter
                    } else {
                        filter
                    }
                    onFilterSelected(nextFilter)
                },
            )
        }
    }
}

@Composable
private fun FilterOptionButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> PressedCornerRadius
            isSelected -> SelectedCornerRadius
            else -> UnselectedCornerRadius
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "FilterOptionCornerRadius",
    )

    DeckarrButton(
        onClick = onClick,
        modifier = modifier
            .height(FilterOptionHeight)
            .semantics { selected = isSelected },
        style = if (isSelected) DeckarrButtonStyle.Tonal else DeckarrButtonStyle.Surface,
        shape = RoundedCornerShape(cornerRadius.coerceAtLeast(0.dp)),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        interactionSource = interactionSource,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val FilterOptionHeight = 40.dp
private val SelectedCornerRadius = 20.dp
private val UnselectedCornerRadius = 12.dp
private val PressedCornerRadius = 8.dp
