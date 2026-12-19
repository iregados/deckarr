package com.iregados.deckarr.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

enum class DeckarrButtonStyle {
    Primary,
    Tonal,
    Surface,
    Destructive,
    Text,
}

@Composable
fun DeckarrButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    style: DeckarrButtonStyle = DeckarrButtonStyle.Primary,
    shape: Shape = ButtonDefaults.shape,
    contentPadding: PaddingValues = if (style == DeckarrButtonStyle.Text) {
        ButtonDefaults.TextButtonContentPadding
    } else {
        ButtonDefaults.ContentPadding
    },
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val baseColors = when (style) {
        DeckarrButtonStyle.Primary -> ButtonDefaults.buttonColors()
        DeckarrButtonStyle.Tonal -> ButtonDefaults.filledTonalButtonColors()
        DeckarrButtonStyle.Surface -> ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DeckarrButtonStyle.Destructive -> ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
        DeckarrButtonStyle.Text -> ButtonDefaults.textButtonColors()
    }

    val containerColor by animateColorAsState(
        targetValue = baseColors.containerColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "DeckarrButtonContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = baseColors.contentColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "DeckarrButtonContentColor",
    )

    val colors = baseColors.copy(
        containerColor = containerColor,
        contentColor = contentColor,
        disabledContainerColor = if (isLoading) containerColor else baseColors.disabledContainerColor,
        disabledContentColor = if (isLoading) contentColor else baseColors.disabledContentColor,
    )

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !isLoading,
        shape = shape,
        colors = colors,
        elevation = if (style == DeckarrButtonStyle.Text || style == DeckarrButtonStyle.Surface) {
            null
        } else {
            ButtonDefaults.buttonElevation()
        },
        contentPadding = contentPadding,
        interactionSource = interactionSource,
    ) {
        if (isLoading) {
            LoadingIndicator(
                modifier = Modifier.size(24.dp),
                color = LocalContentColor.current,
            )
        } else {
            content()
        }
    }
}
