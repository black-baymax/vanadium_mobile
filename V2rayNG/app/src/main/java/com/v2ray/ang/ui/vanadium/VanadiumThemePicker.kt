package com.v2ray.ang.ui.vanadium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R

@Composable
fun VanadiumThemePicker(
    selectedLightTheme: VanadiumThemeId,
    selectedDarkTheme: VanadiumThemeId,
    onSelectLightTheme: (VanadiumThemeId) -> Unit,
    onSelectDarkTheme: (VanadiumThemeId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVanadiumColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.vanadium_theme_light_title),
            style = VanadiumTypography.labelLarge,
            color = colors.textSec,
        )
        ThemePresetGrid(
            presets = VanadiumThemeId.lightPresets,
            selected = selectedLightTheme,
            onSelect = onSelectLightTheme,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stringResource(R.string.vanadium_theme_dark_title),
            style = VanadiumTypography.labelLarge,
            color = colors.textSec,
        )
        ThemePresetGrid(
            presets = VanadiumThemeId.darkPresets,
            selected = selectedDarkTheme,
            onSelect = onSelectDarkTheme,
        )
    }
}

@Composable
private fun ThemePresetGrid(
    presets: List<VanadiumThemeId>,
    selected: VanadiumThemeId,
    onSelect: (VanadiumThemeId) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.chunked(2).forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowPresets.forEach { preset ->
                    ThemeSwatchTile(
                        themeId = preset,
                        selected = preset == selected,
                        onClick = { onSelect(preset) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowPresets.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThemeSwatchTile(
    themeId: VanadiumThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appColors = LocalVanadiumColors.current
    val preview = remember(themeId) { paletteFor(themeId) }
    val tokens = LocalVanadiumTokens.current
    val shape = RoundedCornerShape(tokens.radiusMd)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .vanadiumPressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = shape,
        color = if (selected) appColors.accentSubtle else appColors.surfaceRaised,
        border = BorderStroke(
            width = if (selected) 1.5.dp else tokens.hairline,
            color = if (selected) appColors.accent else appColors.border,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(tokens.radiusSm))
                    .background(preview.bg)
                    .border(1.dp, preview.border, RoundedCornerShape(tokens.radiusSm))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(preview.accent),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(preview.surface)
                        .border(1.dp, preview.borderSubtle, RoundedCornerShape(4.dp)),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(themeId.labelRes),
                    style = VanadiumTypography.labelMedium,
                    color = appColors.fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_action_done),
                        contentDescription = null,
                        tint = appColors.accent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
