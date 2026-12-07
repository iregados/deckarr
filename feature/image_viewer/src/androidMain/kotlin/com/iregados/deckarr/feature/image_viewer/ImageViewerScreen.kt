package com.iregados.deckarr.feature.image_viewer

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_back

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.util.LocalSharedTransitionScope
import com.iregados.deckarr.core.util.extension.sharedImageElement
import com.iregados.deckarr.feature.image_viewer.components.ZoomableImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun ImageViewerScreen(
    imageUrl: String,
    contentDescription: String?,
    aspectRatio: Float?,
    onBackClick: () -> Unit,
) {
    var dismissProgress by remember { mutableFloatStateOf(0f) }
    var isDismissed by remember { mutableStateOf(value = false) }
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val scope = rememberCoroutineScope()
    val dismiss = {
        if (!isDismissed) {
            isDismissed = true
            scope.launch {
                if (sharedTransitionScope != null) {
                    snapshotFlow { sharedTransitionScope.isTransitionActive }
                        .first { isActive -> !isActive }
                }
                onBackClick()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        ZoomableImage(
            modifier = Modifier.fillMaxSize(),
            model = imageUrl,
            contentDescription = contentDescription,
            aspectRatio = aspectRatio,
            imageModifier = Modifier.sharedImageElement(imageUrl),
            onDismiss = dismiss,
            onDismissProgressChange = { dismissProgress = it },
        )

        IconButton(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 8.dp)
                .graphicsLayer {
                    alpha = (1f - (dismissProgress * 2f)).coerceIn(0f, 1f)
                },
            onClick = dismiss,
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Arrow_back,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
