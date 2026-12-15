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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.DownloadsSpeedSummary
import com.iregados.deckarr.feature.navigation.shell.components.FloatingNavigationBar
import com.iregados.deckarr.feature.navigation.shell.components.HomeTopBar
import com.iregados.deckarr.feature.search.SearchType
import com.iregados.deckarr.feature.search.navigation.keys.SearchKey
import com.iregados.deckarr.feature.settings.navigation.keys.SettingsKey
import kotlinx.coroutines.flow.SharedFlow

private val ScrimTopFeather = 28.dp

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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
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
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            CompositionLocalProvider(LocalNavigationBarInset provides floatingBarHeight) {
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
                    .navigationBarScrim(MaterialTheme.colorScheme.surface)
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
