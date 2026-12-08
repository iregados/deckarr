package com.iregados.deckarr.core.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class ExpressiveActionButtonItem(
    val icon: ImageVector,
    val contentDescription: String?,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val isLoading: Boolean = false,
    val style: ExpressiveActionButtonStyle = ExpressiveActionButtonStyle.Tonal,
)
