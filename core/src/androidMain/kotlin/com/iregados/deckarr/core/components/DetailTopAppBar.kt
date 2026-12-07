package com.iregados.deckarr.core.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_back

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DetailTopAppBar(
    title: String,
    scrollState: ScrollState?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    collapseThreshold: Dp = 146.dp,
) {
    val density = LocalDensity.current
    val collapseThresholdPx = remember(density, collapseThreshold) {
        with(density) { collapseThreshold.toPx() }
    }
    val showTitle by remember(scrollState, collapseThresholdPx) {
        derivedStateOf {
            scrollState != null &&
                collapseThresholdPx > 0f &&
                scrollState.value >= collapseThresholdPx
        }
    }

    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val scrimColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures {}
            }
            .drawBehind {
                if (scrollState != null && collapseThresholdPx > 0f) {
                    val alpha = (scrollState.value / collapseThresholdPx).coerceIn(0f, 1f)
                    if (alpha > 0f) {
                        drawRect(color = containerColor.copy(alpha = alpha))
                    }
                }
            },
    ) {
        TopAppBar(
            title = {
                AnimatedVisibility(
                    visible = showTitle && title.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    modifier = Modifier.drawBehind {
                        if (scrollState != null && collapseThresholdPx > 0f) {
                            val progress =
                                (scrollState.value / collapseThresholdPx).coerceIn(0f, 1f)
                            val scrimAlpha = 0.55f * (1f - progress)
                            if (scrimAlpha > 0f) {
                                drawCircle(
                                    color = scrimColor.copy(alpha = scrimAlpha),
                                    radius = 20.dp.toPx(),
                                )
                            }
                        }
                    },
                    onClick = onBackClick,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Arrow_back,
                        contentDescription = "Back",
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
        )
    }
}
