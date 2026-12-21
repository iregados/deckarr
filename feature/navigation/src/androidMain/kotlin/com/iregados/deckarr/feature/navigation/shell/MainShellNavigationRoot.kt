package com.iregados.deckarr.feature.navigation.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.LocalAmbientImageUpdater
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.rememberDominantColor
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.DownloadsSpeedSummary
import com.iregados.deckarr.feature.navigation.shell.components.FloatingNavigationBar
import com.iregados.deckarr.feature.navigation.shell.components.HomeTopBar
import com.iregados.deckarr.feature.search.SearchType
import com.iregados.deckarr.feature.search.navigation.keys.SearchKey
import com.iregados.deckarr.feature.settings.navigation.keys.SettingsKey
import kotlinx.coroutines.flow.SharedFlow

private val ScrimTopFeather = 28.dp
private val AmbientBackdropHeight = 380.dp
private val AmbientScrollFadeDistance = 280.dp
private const val DarkAmbientBackdropMix = 0.42f
private const val LightAmbientBackdropMix = 0.28f

@Composable
fun MainShellNavigationRoot(
    activeTab: BottomNavTab,
    showSnackbar: Boolean,
    isRefreshing: Boolean,
    downloadsSpeedSummary: DownloadsSpeedSummary,
    onNavigate: (NavKey) -> Unit,
    notificationFlow: SharedFlow<Notification>,
    onRefresh: () -> Unit,
    onTabSelect: (BottomNavTab) -> Unit,
    content: @Composable () -> Unit,
) {
    val floatingBarHeightPx = remember { mutableIntStateOf(0) }
    val floatingBarHeight = with(LocalDensity.current) {
        floatingBarHeightPx.intValue.toDp()
    }
    val pullToRefreshState = rememberPullToRefreshState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var ambientImageUrl by rememberSaveable(activeTab) { mutableStateOf<String?>(null) }
    val setAmbientImageUrl = remember(activeTab) { { url: String? -> ambientImageUrl = url } }
    val ambientColor by rememberDominantColor(ambientImageUrl)
    val surface = MaterialTheme.colorScheme.surface
    val animatedBackdropTopColor = animateAmbientTint(
        baseColor = surface,
        ambientColor = ambientColor,
        darkMix = DarkAmbientBackdropMix,
        lightMix = LightAmbientBackdropMix,
        label = "ShellAmbientBackdropColor",
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .ambientBackdrop(
                baseColor = surface,
                topColor = { animatedBackdropTopColor.value },
                scrollOffset = { -scrollBehavior.state.contentOffset },
            ),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            if (showSnackbar) {
                SmartSnackBar(
                    notificationFlow,
                    modifier = Modifier.padding(bottom = floatingBarHeight),
                )
            }
        },
        topBar = {
            HomeTopBar(
                activeTab = activeTab,
                downloadsSpeedSummary = downloadsSpeedSummary,
                scrollBehavior = scrollBehavior,
                onSearchClick = {
                    val initialSearchType = when (activeTab) {
                        BottomNavTab.SERIES -> SearchType.Series
                        BottomNavTab.MOVIES,
                        BottomNavTab.DOWNLOADS -> SearchType.Movies
                    }
                    onNavigate(SearchKey(initialSearchType = initialSearchType))
                },
                onSettingsClick = { onNavigate(SettingsKey) },
                ambientColor = ambientColor,
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            CompositionLocalProvider(
                LocalNavigationBarInset provides floatingBarHeight,
                LocalAmbientImageUpdater provides setAmbientImageUrl,
            ) {
                PullToRefreshBox(
                    modifier = Modifier.fillMaxSize(),
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    state = pullToRefreshState,
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = pullToRefreshState,
                            isRefreshing = isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                    ) {
                        content()
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarScrim(surface)
                    .padding(top = ScrimTopFeather),
                contentAlignment = Alignment.BottomCenter,
            ) {
                FloatingNavigationBar(
                    activeTab = activeTab,
                    onTabSelect = onTabSelect,
                    modifier = Modifier
                        .onSizeChanged { size -> floatingBarHeightPx.intValue = size.height },
                )
            }
        }
    }
}

private fun Modifier.navigationBarScrim(color: Color): Modifier = drawWithCache {
    val brush = Brush.verticalGradient(
        0.00f to color.copy(alpha = 0f),
        0.15f to color.copy(alpha = 0.03f),
        0.30f to color.copy(alpha = 0.14f),
        0.50f to color.copy(alpha = 0.42f),
        0.70f to color.copy(alpha = 0.74f),
        0.85f to color.copy(alpha = 0.93f),
        1.00f to color,
        startY = 0f,
        endY = size.height,
    )
    onDrawBehind {
        drawRect(brush = brush)
    }
}

private fun Modifier.ambientBackdrop(
    baseColor: Color,
    topColor: () -> Color,
    scrollOffset: () -> Float,
): Modifier = drawBehind {
    drawRect(color = baseColor)
    val tint = topColor()
    if (tint == baseColor) return@drawBehind

    val scrollAlpha = (1f - scrollOffset().coerceAtLeast(0f) / AmbientScrollFadeDistance.toPx())
        .coerceIn(0f, 1f)
    if (scrollAlpha <= 0f) return@drawBehind

    val heightPx = AmbientBackdropHeight.toPx().coerceAtMost(size.height)
    drawRect(
        brush = Brush.verticalGradient(
            0.00f to tint,
            0.20f to tint.copy(alpha = 0.88f),
            0.45f to tint.copy(alpha = 0.52f),
            0.72f to tint.copy(alpha = 0.18f),
            1.00f to tint.copy(alpha = 0f),
            startY = 0f,
            endY = heightPx,
        ),
        size = size.copy(height = heightPx),
        alpha = scrollAlpha,
    )
}
