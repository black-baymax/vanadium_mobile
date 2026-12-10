package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.SpeedTelemetryState
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.SpeedSparkbar
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.vanadiumPressScale
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MainBottomBar(
    displayText: String,
    isRunning: Boolean,
    isDarkTheme: Boolean,
    onAction: (MainAction) -> Unit,
    modifier: Modifier = Modifier,
    speedTelemetry: StateFlow<SpeedTelemetryState>? = null,
) {
    val colors = LocalVanadiumColors.current
    val tokens = LocalVanadiumTokens.current
    val dockShape = RoundedCornerShape(tokens.radiusXl)
    val buttonShape = RoundedCornerShape(tokens.radiusLg)
    val buttonInteraction = remember { MutableInteractionSource() }

    val containerColor = if (isRunning) colors.surfaceRaised else colors.surface
    val borderColor = if (isRunning) {
        colors.accent.copy(alpha = if (isDarkTheme) 0.45f else 0.35f)
    } else {
        colors.border
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = dockShape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = if (isDarkTheme) 0.dp else 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(tokens.radiusMd))
                        .clickable { onAction(MainAction.TestCurrentServer) }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                        .semantics { contentDescription = displayText },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) colors.success else colors.textMuted),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = displayText,
                            style = VanadiumTypography.titleSmall,
                            color = colors.fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (speedTelemetry != null) {
                            IsolatedDockSpeedTelemetry(
                                speedTelemetry = speedTelemetry,
                                isRunning = isRunning,
                            )
                        }
                    }
                }

                val toggleDesc = stringResource(
                    if (isRunning) R.string.acc_stop else R.string.acc_start,
                )
                val btnBg = if (isRunning) colors.success else colors.accent
                val btnFg = if (isRunning) Color.White else colors.accentFg

                Button(
                    onClick = { onAction(MainAction.ToggleService) },
                    shape = buttonShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnBg,
                        contentColor = btnFg,
                    ),
                    interactionSource = buttonInteraction,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 54.dp, minHeight = 46.dp)
                        .vanadiumPressScale(buttonInteraction)
                        .semantics { contentDescription = toggleDesc },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_power),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun IsolatedDockSpeedTelemetry(
    speedTelemetry: StateFlow<SpeedTelemetryState>,
    isRunning: Boolean,
) {
    val telemetry by speedTelemetry.collectAsStateWithLifecycle()
    if (isRunning && telemetry.hasSample) {
        SpeedSparkbar(
            uplinkBps = telemetry.uplinkBps,
            downlinkBps = telemetry.downlinkBps,
            isConnected = true,
        )
    }
}
