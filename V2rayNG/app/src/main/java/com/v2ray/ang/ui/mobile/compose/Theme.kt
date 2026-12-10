package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.vanadium.LocalVanadiumColors
import com.v2ray.ang.ui.vanadium.LocalVanadiumTokens
import com.v2ray.ang.ui.vanadium.ServerViewMode
import com.v2ray.ang.ui.vanadium.VanadiumColors
import com.v2ray.ang.ui.vanadium.VanadiumThemeId
import com.v2ray.ang.ui.vanadium.VanadiumTokens
import com.v2ray.ang.ui.vanadium.VanadiumTypography
import com.v2ray.ang.ui.vanadium.VanadiumUiMode
import com.v2ray.ang.ui.vanadium.paletteFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

val colorPing = Color(0xFF16A34A)
val colorPingRed = Color(0xFFDC2626)
val colorConfigType = Color(0xFF2563EB)
val colorFabActive = Color(0xFF2563EB)
val colorFabInactiveLight = Color(0xFF8B93A1)
val colorFabInactiveDark = Color(0xFF475569)
val dividerColorLight = Color(0xFFECEFF4)
val dividerColorDark = Color(0xFF1A2232)

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0",
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, false),
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    private val _lightThemeId = MutableStateFlow(
        VanadiumThemeId.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_LIGHT_THEME),
            darkFallback = false,
        ),
    )
    val lightThemeId: StateFlow<VanadiumThemeId> = _lightThemeId.asStateFlow()

    private val _darkThemeId = MutableStateFlow(
        VanadiumThemeId.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_DARK_THEME),
            darkFallback = true,
        ),
    )
    val darkThemeId: StateFlow<VanadiumThemeId> = _darkThemeId.asStateFlow()

    private val _uiMode = MutableStateFlow(
        VanadiumUiMode.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_UI_MODE),
        ),
    )
    val uiMode: StateFlow<VanadiumUiMode> = _uiMode.asStateFlow()

    private val _onboardingDone = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_ONBOARDING_DONE, false),
    )
    val onboardingDone: StateFlow<Boolean> = _onboardingDone.asStateFlow()

    private val _serverViewMode = MutableStateFlow(
        ServerViewMode.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_SERVER_VIEW_MODE),
        ),
    )
    val serverViewMode: StateFlow<ServerViewMode> = _serverViewMode.asStateFlow()

    private val _gradientWashEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_GRADIENT_WASH, true),
    )
    val gradientWashEnabled: StateFlow<Boolean> = _gradientWashEnabled.asStateFlow()

    private val _simpleAllowQr = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_QR, true),
    )
    val simpleAllowQr: StateFlow<Boolean> = _simpleAllowQr.asStateFlow()

    private val _simpleAllowSubRefresh = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_SUB_REFRESH, true),
    )
    val simpleAllowSubRefresh: StateFlow<Boolean> = _simpleAllowSubRefresh.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun setLightThemeId(id: VanadiumThemeId) {
        val safe = if (id.isDark) VanadiumThemeId.FLUX_CLEAN else id
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_LIGHT_THEME, safe.key)
        _lightThemeId.value = safe
    }

    fun setDarkThemeId(id: VanadiumThemeId) {
        val safe = if (!id.isDark) VanadiumThemeId.FLUX_CLEAN_DARK else id
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_DARK_THEME, safe.key)
        _darkThemeId.value = safe
    }

    fun setUiMode(mode: VanadiumUiMode) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_UI_MODE, mode.key)
        _uiMode.value = mode
    }

    fun markOnboardingDone(mode: VanadiumUiMode) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_UI_MODE, mode.key)
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_ONBOARDING_DONE, true)
        _uiMode.value = mode
        _onboardingDone.value = true
    }

    fun setServerViewMode(mode: ServerViewMode) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_SERVER_VIEW_MODE, mode.key)
        _serverViewMode.value = mode
    }

    fun setGradientWashEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_GRADIENT_WASH, enabled)
        _gradientWashEnabled.value = enabled
    }

    fun setSimpleAllowQr(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_QR, enabled)
        _simpleAllowQr.value = enabled
    }

    fun setSimpleAllowSubRefresh(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_SUB_REFRESH, enabled)
        _simpleAllowSubRefresh.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, false)
        _lightThemeId.value = VanadiumThemeId.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_LIGHT_THEME),
            darkFallback = false,
        )
        _darkThemeId.value = VanadiumThemeId.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_DARK_THEME),
            darkFallback = true,
        )
        _uiMode.value = VanadiumUiMode.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_UI_MODE),
        )
        _onboardingDone.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_ONBOARDING_DONE, false)
        _serverViewMode.value = ServerViewMode.fromKey(
            MmkvManager.decodeSettingsString(AppConfig.PREF_VANADIUM_SERVER_VIEW_MODE),
        )
        _gradientWashEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_GRADIENT_WASH, true)
        _simpleAllowQr.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_QR, true)
        _simpleAllowSubRefresh.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_VANADIUM_SIMPLE_ALLOW_SUB_REFRESH, true)
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

private fun VanadiumColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = accentFg,
        primaryContainer = accentSubtle,
        onPrimaryContainer = fg,
        secondary = accentStrong,
        onSecondary = accentFg,
        secondaryContainer = surfaceMuted,
        onSecondaryContainer = fg,
        tertiary = info,
        onTertiary = Color(0xFF04131E),
        background = bg,
        onBackground = fg,
        surface = surface,
        onSurface = fg,
        surfaceVariant = surfaceMuted,
        onSurfaceVariant = textSec,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surfaceMuted,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceRaised,
        surfaceContainerHighest = active,
        outline = border,
        outlineVariant = borderSubtle,
        error = danger,
        onError = Color(0xFF1F0505),
        scrim = scrim,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = accentFg,
        primaryContainer = accentSubtle,
        onPrimaryContainer = fg,
        secondary = accentStrong,
        onSecondary = accentFg,
        secondaryContainer = surfaceMuted,
        onSecondaryContainer = fg,
        tertiary = info,
        onTertiary = Color.White,
        background = bg,
        onBackground = fg,
        surface = surface,
        onSurface = fg,
        surfaceVariant = surfaceMuted,
        onSurfaceVariant = textSec,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surfaceMuted,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceRaised,
        surfaceContainerHighest = active,
        outline = border,
        outlineVariant = borderSubtle,
        error = danger,
        onError = Color.White,
        scrim = scrim,
    )
}

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit,
) {
    val dynamicColor by ThemeManager.dynamicColorEnabled.collectAsState()
    val lightThemeId by ThemeManager.lightThemeId.collectAsState()
    val darkThemeId by ThemeManager.darkThemeId.collectAsState()
    val tokens = remember { VanadiumTokens() }

    val vanadiumColors = remember(darkTheme, lightThemeId, darkThemeId) {
        paletteFor(if (darkTheme) darkThemeId else lightThemeId)
    }

    val context = LocalContext.current
    val colorScheme = remember(darkTheme, dynamicColor, vanadiumColors, context) {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            vanadiumColors.toMaterialColorScheme()
        }
    }

    val shapes = remember(tokens) {
        Shapes(
            extraSmall = RoundedCornerShape(6.dp),
            small = RoundedCornerShape(tokens.radiusSm),
            medium = RoundedCornerShape(tokens.radiusMd),
            large = RoundedCornerShape(tokens.radiusLg),
            extraLarge = RoundedCornerShape(tokens.radiusXl),
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var ctx = view.context
            while (ctx is ContextWrapper && ctx !is Activity) {
                ctx = ctx.baseContext
            }
            val window = (ctx as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalVanadiumColors provides vanadiumColors,
        LocalVanadiumTokens provides tokens,
        LocalAppNotification provides AppNotificationManager,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VanadiumTypography,
            shapes = shapes,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
                AppNotificationBridge()
            }
        }
    }
}
