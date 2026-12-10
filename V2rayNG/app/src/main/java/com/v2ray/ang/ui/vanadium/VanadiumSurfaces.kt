package com.v2ray.ang.ui.vanadium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VanadiumAmbientBackdrop(
    modifier: Modifier = Modifier,
    gradientWashEnabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalVanadiumColors.current
    Box(
        modifier = modifier
            .background(colors.bg)
            .drawWithCache {
                if (!gradientWashEnabled) {
                    onDrawBehind { }
                } else {
                    val radial = Brush.radialGradient(
                        colors = listOf(
                            colors.glow.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.maxDimension * 0.72f,
                    )
                    val bottomWash = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.washTop.copy(alpha = if (colors.isDark) 0.28f else 0.35f),
                        ),
                        startY = size.height * 0.55f,
                        endY = size.height,
                    )
                    onDrawBehind {
                        drawRect(radial)
                        drawRect(bottomWash)
                    }
                }
            },
        content = content,
    )
}

@Composable
fun VanadiumCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentGlow: Boolean = false,
    shape: Shape? = null,
    containerColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val resolvedShape = shape ?: RoundedCornerShape(tokens.radiusLg)
    val resolvedBg = containerColor ?: when {
        selected -> colors.surfaceRaised
        else -> colors.surface
    }
    val resolvedBorder = borderColor ?: when {
        selected -> colors.accent
        else -> colors.border
    }
    val borderWidth = if (selected) 1.5.dp else tokens.hairline
    val interactionSource = remember { MutableInteractionSource() }

    val washModifier = if (selected && accentGlow) {
        Modifier.drawWithCache {
            val wash = Brush.horizontalGradient(
                colors = listOf(
                    colors.accentSubtle.copy(alpha = if (colors.isDark) 0.72f else 0.78f),
                    resolvedBg,
                ),
            )
            onDrawBehind {
                drawRect(wash)
            }
        }
    } else {
        Modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier
            .vanadiumPressScale(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(resolvedShape)
            .then(clickableModifier),
        shape = resolvedShape,
        color = resolvedBg,
        border = BorderStroke(borderWidth, resolvedBorder),
        shadowElevation = if (colors.isDark || !selected) 0.dp else 1.dp,
    ) {
        Column(
            modifier = washModifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun VanadiumSectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = VanadiumTypography.labelLarge,
                        color = colors.accent,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = VanadiumTypography.bodySmall,
                            color = colors.textSec,
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.radiusLg))
                .background(colors.surface)
                .border(
                    width = tokens.hairline,
                    color = colors.border,
                    shape = RoundedCornerShape(tokens.radiusLg),
                )
                .padding(contentPadding),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

@Composable
fun VanadiumHairlineDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 0.dp,
) {
    val colors = LocalVanadiumColors.current
    HorizontalDivider(
        modifier = modifier.padding(start = startIndent),
        thickness = LocalVanadiumTokens.current.hairline,
        color = colors.borderSubtle,
    )
}
