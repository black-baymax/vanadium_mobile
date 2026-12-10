package com.v2ray.ang.ui.vanadium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.ui.tv.compose.dpadClickable
import com.v2ray.ang.ui.tv.compose.dpadFocusOutline

@Composable
fun ModeOnboardingScreen(
    isTv: Boolean,
    onComplete: (VanadiumUiMode) -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    var selectedMode by remember { mutableStateOf(VanadiumUiMode.STANDARD) }
    val standardFocus = remember { FocusRequester() }
    val simpleFocus = remember { FocusRequester() }
    val continueFocus = remember { FocusRequester() }

    if (isTv) {
        LaunchedEffect(Unit) {
            try {
                standardFocus.requestFocus()
            } catch (_: IllegalStateException) {
            }
        }
    }

    VanadiumAmbientBackdrop(
        modifier = Modifier.fillMaxSize(),
        gradientWashEnabled = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                VanadiumBrandMark(size = if (isTv) 60.dp else 56.dp)

                Text(
                    text = stringResource(R.string.vanadium_welcome_title),
                    style = VanadiumTypography.headlineMedium,
                    color = colors.fg,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(R.string.vanadium_welcome_subtitle),
                    style = VanadiumTypography.bodyLarge,
                    color = colors.textSec,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                OnboardingModeCard(
                    title = stringResource(R.string.vanadium_ui_mode_standard),
                    description = stringResource(R.string.vanadium_ui_mode_standard_desc),
                    iconRes = R.drawable.ic_lucide_layout_grid,
                    selected = selectedMode == VanadiumUiMode.STANDARD,
                    isTv = isTv,
                    focusRequester = standardFocus,
                    onClick = { selectedMode = VanadiumUiMode.STANDARD },
                )

                OnboardingModeCard(
                    title = stringResource(R.string.vanadium_ui_mode_simple),
                    description = stringResource(R.string.vanadium_ui_mode_simple_desc),
                    iconRes = R.drawable.ic_lucide_shield_check,
                    selected = selectedMode == VanadiumUiMode.SIMPLE,
                    isTv = isTv,
                    focusRequester = simpleFocus,
                    onClick = { selectedMode = VanadiumUiMode.SIMPLE },
                )

                Spacer(modifier = Modifier.height(6.dp))

                val continueModifier = if (isTv) {
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .dpadFocusOutline(focusRequester = continueFocus, cornerRadius = tokens.radiusLg)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                }

                Button(
                    onClick = { onComplete(selectedMode) },
                    shape = RoundedCornerShape(tokens.radiusLg),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.accentFg,
                    ),
                    modifier = continueModifier,
                ) {
                    Text(
                        text = stringResource(R.string.vanadium_welcome_continue),
                        style = VanadiumTypography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingModeCard(
    title: String,
    description: String,
    iconRes: Int,
    selected: Boolean,
    isTv: Boolean,
    focusRequester: FocusRequester,
    onClick: () -> Unit,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val shape = RoundedCornerShape(tokens.radiusLg)
    val interactionSource = remember { MutableInteractionSource() }

    val navModifier = if (isTv) {
        Modifier
            .dpadFocusOutline(focusRequester = focusRequester, cornerRadius = tokens.radiusLg)
            .dpadClickable(onClick = onClick)
    } else {
        Modifier
            .vanadiumPressScale(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(navModifier),
        shape = shape,
        color = if (selected) colors.accentSubtle else colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else tokens.hairline,
            color = if (selected) colors.accent else colors.border,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(tokens.radiusMd),
                color = if (selected) colors.accent else colors.surfaceMuted,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) colors.accentFg else colors.textSec,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(24.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = VanadiumTypography.titleMedium,
                    color = colors.fg,
                )
                Text(
                    text = description,
                    style = VanadiumTypography.bodyMedium,
                    color = colors.textSec,
                )
            }

            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_action_done),
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
