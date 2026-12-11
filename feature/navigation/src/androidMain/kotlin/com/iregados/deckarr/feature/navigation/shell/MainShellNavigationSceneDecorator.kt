package com.iregados.deckarr.feature.navigation.shell

import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.feature.navigation.BottomNavTab
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

object TopLevelChromeKey : NavMetadataKey<BottomNavTab>

fun topLevelChrome(tab: BottomNavTab): Map<String, Any> = metadata {
    put(TopLevelChromeKey, tab)
}

@Composable
fun rememberMainShellNavigationSceneDecoratorStrategy(
    onTabSelect: (BottomNavTab) -> Unit,
    onNavigate: (NavKey) -> Unit,
    notificationFlow: SharedFlow<Notification>,
    refreshingTabs: StateFlow<Set<BottomNavTab>>,
    onRefresh: (BottomNavTab) -> Unit,
): SceneDecoratorStrategy<NavKey> {
    val currentOnTabSelect by rememberUpdatedState(onTabSelect)
    val currentOnNavigate by rememberUpdatedState(onNavigate)
    val currentOnRefresh by rememberUpdatedState(onRefresh)

    return remember(notificationFlow, refreshingTabs) {
        MainShellNavigationSceneDecoratorStrategy(
            onTabSelect = { currentOnTabSelect(it) },
            onNavigate = { currentOnNavigate(it) },
            notificationFlow = notificationFlow,
            refreshingTabs = refreshingTabs,
            onRefresh = { currentOnRefresh(it) },
        )
    }
}

private class MainShellNavigationSceneDecoratorStrategy(
    private val onTabSelect: (BottomNavTab) -> Unit,
    private val onNavigate: (NavKey) -> Unit,
    private val notificationFlow: SharedFlow<Notification>,
    private val refreshingTabs: StateFlow<Set<BottomNavTab>>,
    private val onRefresh: (BottomNavTab) -> Unit,
) : SceneDecoratorStrategy<NavKey> {
    override fun SceneDecoratorStrategyScope<NavKey>.decorateScene(
        scene: Scene<NavKey>,
    ): Scene<NavKey> {
        val sceneTab = scene.entries.lastOrNull()?.metadata?.get(TopLevelChromeKey)
            ?: return scene

        return MainShellChromeScene(
            scene = scene,
            sceneTab = sceneTab,
            onTabSelect = onTabSelect,
            onNavigate = onNavigate,
            notificationFlow = notificationFlow,
            refreshingTabs = refreshingTabs,
            onRefresh = onRefresh,
        )
    }
}

private class MainShellChromeScene<T : Any>(
    private val scene: Scene<T>,
    private val sceneTab: BottomNavTab,
    private val onTabSelect: (BottomNavTab) -> Unit,
    private val onNavigate: (NavKey) -> Unit,
    private val notificationFlow: SharedFlow<Notification>,
    private val refreshingTabs: StateFlow<Set<BottomNavTab>>,
    private val onRefresh: (BottomNavTab) -> Unit,
) : Scene<T> by scene {
    override val key: Any = scene::class to scene.key

    override val content: @Composable () -> Unit = {
        val animatedContentScope = LocalNavAnimatedContentScope.current
        val isTarget = animatedContentScope.transition.targetState == EnterExitState.Visible
        val currentRefreshingTabs by refreshingTabs.collectAsStateWithLifecycle()

        MainShellNavigationRoot(
            activeTab = sceneTab,
            showSnackbar = isTarget,
            isRefreshing = sceneTab in currentRefreshingTabs,
            onTabSelect = onTabSelect,
            onNavigate = onNavigate,
            notificationFlow = notificationFlow,
            onRefresh = { onRefresh(sceneTab) },
            content = { scene.content() },
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MainShellChromeScene<*>) return false
        return key == other.key &&
                sceneTab == other.sceneTab &&
                entries == other.entries &&
                previousEntries == other.previousEntries
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + sceneTab.hashCode()
        result = 31 * result + entries.hashCode()
        result = 31 * result + previousEntries.hashCode()
        return result
    }
}
