package com.v2ray.ang.ui.tv.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.ui.mobile.main.SpeedTelemetryState
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.SpeedSparkbar
import com.v2ray.ang.ui.vanadium.VanadiumHairlineDivider
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun MainTvStatusBar(
    displayText: String,
    testDisplayText: String,
    isRunning: Boolean = false,
    speedTelemetry: StateFlow<SpeedTelemetryState>? = null,
) {
    val colors = LocalVanadiumColors.current
    val statusDescription = listOf(displayText, testDisplayText)
        .filter { it.isNotBlank() }
        .joinToString(". ")

    Column(modifier = Modifier.fillMaxWidth()) {
        VanadiumHairlineDivider()
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(64.dp),
            color = colors.surface,
            border = BorderStroke(0.dp, colors.borderSubtle),
            tonalElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
                    .semantics { contentDescription = statusDescription },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) colors.success else colors.textMuted),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = displayText,
                        style = VanadiumTypography.bodyMedium,
                        color = colors.fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (testDisplayText.isNotBlank()) {
                        Text(
                            text = testDisplayText,
                            style = VanadiumTypography.bodySmall,
                            color = colors.textSec,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (speedTelemetry != null) {
                    IsolatedTvSpeedTelemetry(
                        speedTelemetry = speedTelemetry,
                        isRunning = isRunning,
                    )
                }
            }
        }
    }
}

@Composable
private fun IsolatedTvSpeedTelemetry(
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
