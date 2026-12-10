package com.v2ray.ang.ui.vanadium

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.toSpeedString
import kotlin.math.max

fun protocolShortTag(configType: EConfigType?): String = when (configType) {
    EConfigType.VLESS -> "VLESS"
    EConfigType.VMESS -> "VMESS"
    EConfigType.TROJAN -> "TROJAN"
    EConfigType.SHADOWSOCKS -> "SS"
    EConfigType.WIREGUARD -> "WG"
    EConfigType.HYSTERIA2 -> "HY2"
    EConfigType.HYSTERIA -> "HY"
    EConfigType.SOCKS -> "SOCKS"
    EConfigType.HTTP -> "HTTP"
    EConfigType.MASQUE -> "MASQUE"
    EConfigType.POLICYGROUP -> "GROUP"
    EConfigType.PROXYCHAIN -> "CHAIN"
    EConfigType.CUSTOM_OUTBOUND -> "OUT"
    EConfigType.CUSTOM, null -> "CUSTOM"
}

@Composable
fun ProtocolBadge(
    tag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVanadiumColors.current
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceMuted)
            .border(1.dp, colors.borderSubtle, shape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tag,
            fontFamily = GeistMonoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            color = colors.textSec,
            maxLines = 1,
        )
    }
}

@Composable
fun LatencyBadge(
    delayMillis: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = LocalVanadiumColors.current
    val shape = RoundedCornerShape(999.dp)
    val (label, tint, bgColor) = when {
        delayMillis < 0L -> Triple(
            stringResource(R.string.vanadium_timeout),
            colors.danger,
            colors.danger.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
        )
        delayMillis == 0L -> Triple(
            "-- ms",
            colors.textMuted,
            colors.surfaceMuted,
        )
        delayMillis <= 150L -> Triple(
            "${delayMillis} ms",
            colors.success,
            colors.success.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
        )
        delayMillis < 400L -> Triple(
            "${delayMillis} ms",
            colors.warning,
            colors.warning.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
        )
        else -> Triple(
            "${delayMillis} ms",
            colors.danger,
            colors.danger.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
        )
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(1.dp, tint.copy(alpha = 0.28f), shape)
            .padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 2.dp else 3.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (delayMillis != 0L) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(tint),
            )
        }
        Text(
            text = label,
            style = VanadiumTabularLabelStyle.copy(
                fontSize = if (compact) 11.sp else 12.sp,
                fontFamily = GeistMonoFontFamily,
            ),
            color = tint,
            maxLines = 1,
        )
    }
}

@Composable
fun SpeedSparkbar(
    uplinkBps: Long,
    downlinkBps: Long,
    isConnected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVanadiumColors.current
    val history = remember { mutableStateListOf(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L) }

    LaunchedEffect(uplinkBps, downlinkBps, isConnected) {
        if (!isConnected) {
            for (i in history.indices) history[i] = 0L
        } else {
            if (history.size >= 8) {
                history.removeAt(0)
            }
            history.add(max(0L, uplinkBps + downlinkBps))
        }
    }

    val peak = remember(history.toList()) {
        max(1024L, history.maxOrNull() ?: 1024L)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .width(34.dp)
                .height(14.dp),
        ) {
            val barCount = history.size.coerceAtLeast(1)
            val gap = 2.dp.toPx()
            val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(1.5f)
            val minBarHeight = 2.dp.toPx()
            for (index in 0 until barCount) {
                val sample = history[index]
                val fraction = if (isConnected) {
                    (sample.toFloat() / peak.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val barHeight = minBarHeight + (size.height - minBarHeight) * fraction
                val x = index * (barWidth + gap)
                val y = size.height - barHeight
                drawRoundRect(
                    color = if (isConnected) colors.accent else colors.border,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(1.5f, 1.5f),
                )
            }
        }
        Text(
            text = stringResource(R.string.vanadium_speed_up, uplinkBps.toSpeedString()),
            style = VanadiumMonoStyle.copy(fontSize = 11.sp),
            color = if (isConnected) colors.textSec else colors.textMuted,
            maxLines = 1,
        )
        Text(
            text = stringResource(R.string.vanadium_speed_down, downlinkBps.toSpeedString()),
            style = VanadiumMonoStyle.copy(fontSize = 11.sp),
            color = if (isConnected) colors.fg else colors.textMuted,
            maxLines = 1,
        )
    }
}

@Composable
fun VanadiumBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    tint: Color? = null,
) {
    Image(
        painter = painterResource(
            if (tint != null) R.drawable.ic_vanadium_monochrome else R.drawable.ic_vanadium_mark,
        ),
        contentDescription = null,
        colorFilter = tint?.let { ColorFilter.tint(it) },
        modifier = modifier.size(size),
    )
}
