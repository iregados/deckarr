package com.iregados.deckarr.feature.navigation.shell

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

@Composable
internal fun animateAmbientTint(
    baseColor: Color,
    ambientColor: Color?,
    darkMix: Float,
    lightMix: Float,
    label: String,
): State<Color> {
    val mix = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) darkMix else lightMix
    return animateColorAsState(
        targetValue = ambientColor?.let { lerp(baseColor, it, mix) } ?: baseColor,
        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
        label = label,
    )
}
