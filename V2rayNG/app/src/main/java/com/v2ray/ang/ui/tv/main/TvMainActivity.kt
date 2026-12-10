package com.v2ray.ang.ui.tv.main

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.v2ray.ang.ui.mobile.compose.ThemeManager
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.ui.mobile.main.MainActivity
import com.v2ray.ang.ui.mobile.main.component.MainDestination
import com.v2ray.ang.ui.tv.assets.TvUserAssetActivity
import com.v2ray.ang.ui.tv.settings.TvSettingsActivity
import com.v2ray.ang.ui.tv.subscription.TvSubSettingActivity
import com.v2ray.ang.ui.vanadium.ModeOnboardingScreen
import com.v2ray.ang.ui.vanadium.VanadiumUiMode
import com.v2ray.ang.vm.MainViewModel
import kotlin.math.roundToInt

/** Owns only the TV presentation; activity results and actions are shared with the phone. */
class TvMainActivity : MainActivity() {
    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun MainContent(mainViewModel: MainViewModel, onAction: (MainAction) -> Unit, onNavigate: (MainDestination) -> Unit) {
        val platform = LocalBringIntoViewSpec.current
        val scrollSpec = remember(platform) { PixelAlignedBringIntoViewSpec(platform) }
        val onboardingDone by ThemeManager.onboardingDone.collectAsState()
        val uiMode by ThemeManager.uiMode.collectAsState()
        val tvNavigate: (MainDestination) -> Unit = { destination ->
            when (destination) {
                MainDestination.Settings -> startActivity(Intent(this, TvSettingsActivity::class.java))
                MainDestination.Subscriptions -> startActivity(Intent(this, TvSubSettingActivity::class.java))
                MainDestination.UserAssets -> startActivity(Intent(this, TvUserAssetActivity::class.java))
                else -> onNavigate(destination)
            }
        }
        CompositionLocalProvider(LocalBringIntoViewSpec provides scrollSpec) {
            when {
                !onboardingDone -> ModeOnboardingScreen(
                    isTv = true,
                    onComplete = ThemeManager::markOnboardingDone,
                )
                uiMode == VanadiumUiMode.SIMPLE -> TvSimpleMainScreen(
                    mainViewModel = mainViewModel,
                    onAction = onAction,
                    onNavigate = tvNavigate,
                )
                else -> TvMainScreen(mainViewModel, onAction, tvNavigate)
            }
        }
    }
}

internal fun pixelAlignedScrollDistance(distance: Float): Float = distance.roundToInt().toFloat()

/**
 * Isolates [ExperimentalFoundationApi] while retaining the platform focus policy and rounding its
 * movement to lazy-list pixels, preventing one-pixel oscillation on Android TV. Reevaluate when
 * BringIntoViewSpec becomes stable; remove this adapter when the stable platform policy returns
 * pixel-aligned distances on the supported Compose and TV versions.
 */
@OptIn(ExperimentalFoundationApi::class)
private class PixelAlignedBringIntoViewSpec(
    private val delegate: BringIntoViewSpec
) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float
    ): Float = pixelAlignedScrollDistance(
        delegate.calculateScrollDistance(offset = offset, size = size, containerSize = containerSize)
    )
}
