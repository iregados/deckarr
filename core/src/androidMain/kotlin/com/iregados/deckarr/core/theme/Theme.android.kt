package com.iregados.deckarr.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.util.dto.ThemeOption
import org.koin.compose.koinInject

private val LocalIsDarkTheme = staticCompositionLocalOf<Boolean?> { null }

@Composable
actual fun DeckarrTheme(
    darkSystem: Boolean,
    dynamicColor: Boolean,
    content: @Composable (() -> Unit)
) {
    val preferences: PreferencesRepository = koinInject()
    val theme by preferences.getTheme()
        .collectAsStateWithLifecycle(ThemeOption.System)

    val isDark = (theme == ThemeOption.System && darkSystem) || theme == ThemeOption.Dark
    val context = LocalContext.current
    val colorScheme = remember(isDark, dynamicColor, context) {
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            isDark -> darkScheme
            else -> lightScheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

actual val ColorScheme.successGreen: Color
    @Composable get() {
        val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
        return if (isDark) successGreenDark else successGreenLight
    }
actual val ColorScheme.warningYellow: Color
    @Composable get() {
        val isDark = LocalIsDarkTheme.current ?: isSystemInDarkTheme()
        return if (isDark) warningYellowDark else warningYellowLight
    }