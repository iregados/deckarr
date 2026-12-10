package com.iregados.deckarr.feature.navigation.home

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.composables.icons.materialsymbols.outlinedfilled.Settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.home.components.FloatingNavigationBar
import com.iregados.deckarr.feature.search.SearchType
import com.iregados.deckarr.feature.search.navigation.keys.SearchKey
import com.iregados.deckarr.feature.settings.navigation.keys.SettingsKey
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun HomeNavigationRoot(
    activeTab: BottomNavTab,
    showSnackbar: Boolean,
    isRefreshing: Boolean,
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
            TopAppBar(
                title = {
                    Text(
                        text = activeTab.label,
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                },
                actions = {
                    if (activeTab != BottomNavTab.DOWNLOADS) {
                        IconButton(
                            onClick = {
                                val initialSearchType = when (activeTab) {
                                    BottomNavTab.SERIES -> SearchType.Series
                                    BottomNavTab.MOVIES,
                                    BottomNavTab.HOME,
                                    BottomNavTab.DOWNLOADS -> SearchType.Movies
                                }
                                onNavigate(SearchKey(initialSearchType = initialSearchType))
                            }
                        ) {
                            Icon(
                                MaterialSymbols.OutlinedFilled.Search,
                                contentDescription = "Search"
                            )
                        }
                    }

                    IconButton(onClick = { onNavigate(SettingsKey) }) {
                        Icon(
                            MaterialSymbols.OutlinedFilled.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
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
                    content()
                }
            }

            val surfaceColor = MaterialTheme.colorScheme.surface
            val bottomGradientBrush = remember(surfaceColor) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        surfaceColor.copy(alpha = 0.5f),
                        surfaceColor,
                    )
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(floatingBarHeight + 16.dp)
                    .background(bottomGradientBrush)
            )

            FloatingNavigationBar(
                activeTab = activeTab,
                onTabSelect = onTabSelect,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size -> floatingBarHeightPx.intValue = size.height },
            )
        }
    }
}
