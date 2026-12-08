package com.iregados.deckarr.core.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Stable

@Stable
data class ExpressiveButtonGroupItemState(
    val interactionSource: MutableInteractionSource,
    val isPressed: Boolean,
    val isFirst: Boolean,
    val isLast: Boolean,
)
