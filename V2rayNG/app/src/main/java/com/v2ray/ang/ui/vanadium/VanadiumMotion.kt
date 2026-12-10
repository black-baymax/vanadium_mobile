package com.v2ray.ang.ui.vanadium

import android.animation.ValueAnimator
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext

object VanadiumMotion {
    const val FastMs = 150
    const val EmphasisMs = 210

    val PressSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.85f,
        stiffness = 520f,
    )

    fun <T> fastTween(): TweenSpec<T> = tween(
        durationMillis = FastMs,
        easing = FastOutSlowInEasing,
    )

    fun <T> emphasisTween(): TweenSpec<T> = tween(
        durationMillis = EmphasisMs,
        easing = FastOutSlowInEasing,
    )
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val animatorsEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ValueAnimator.areAnimatorsEnabled()
        } else {
            true
        }
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        !animatorsEnabled || scale == 0f
    }
}

fun Modifier.vanadiumPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.98f,
): Modifier = composed {
    val reducedMotion = rememberReducedMotion()
    val pressed by interactionSource.collectIsPressedAsState()
    val target = if (enabled && pressed && !reducedMotion) pressedScale else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = VanadiumMotion.PressSpring,
        label = "vanadiumPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
