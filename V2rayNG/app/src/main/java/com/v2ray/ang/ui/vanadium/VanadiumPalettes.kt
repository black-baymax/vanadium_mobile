package com.v2ray.ang.ui.vanadium

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class VanadiumThemeId(
    val key: String,
    val isDark: Boolean,
    @param:StringRes val labelRes: Int,
) {
    FLUX_CLEAN("flux_clean", false, R.string.vanadium_theme_flux_clean),
    CREAM_EMBER("cream_ember", false, R.string.vanadium_theme_cream_ember),
    MIST_EMERALD("mist_emerald", false, R.string.vanadium_theme_mist_emerald),
    FLUX_CLEAN_DARK("flux_clean_dark", true, R.string.vanadium_theme_flux_clean_dark),
    OBSIDIAN_EMERALD("obsidian_emerald", true, R.string.vanadium_theme_obsidian_emerald),
    CARBON_AMBER("carbon_amber", true, R.string.vanadium_theme_carbon_amber),
    MIDNIGHT_VIOLET("midnight_violet", true, R.string.vanadium_theme_midnight_violet),
    ;

    companion object {
        val lightPresets: List<VanadiumThemeId> = entries.filter { !it.isDark }
        val darkPresets: List<VanadiumThemeId> = entries.filter { it.isDark }

        fun fromKey(key: String?, darkFallback: Boolean): VanadiumThemeId {
            val match = entries.firstOrNull { it.key == key }
            if (match != null && match.isDark == darkFallback) {
                return match
            }
            return if (darkFallback) FLUX_CLEAN_DARK else FLUX_CLEAN
        }
    }
}

enum class VanadiumUiMode(val key: String) {
    STANDARD("standard"),
    SIMPLE("simple"),
    ;

    companion object {
        fun fromKey(key: String?): VanadiumUiMode =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

enum class ServerViewMode(val key: String) {
    CARDS("cards"),
    LIST("list"),
    ;

    companion object {
        fun fromKey(key: String?): ServerViewMode =
            entries.firstOrNull { it.key == key } ?: CARDS
    }
}

@Immutable
data class VanadiumColors(
    val id: VanadiumThemeId,
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceMuted: Color,
    val fg: Color,
    val textSec: Color,
    val textMuted: Color,
    val border: Color,
    val borderSubtle: Color,
    val borderStrong: Color,
    val accent: Color,
    val accentStrong: Color,
    val accentSubtle: Color,
    val accentFg: Color,
    val hover: Color,
    val active: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val glow: Color,
    val washTop: Color,
    val washBottom: Color,
    val scrim: Color,
)

@Immutable
data class VanadiumTokens(
    val radiusSm: Dp = 8.dp,
    val radiusMd: Dp = 10.dp,
    val radiusLg: Dp = 14.dp,
    val radiusXl: Dp = 18.dp,
    val hairline: Dp = 1.dp,
    val simpleRadius: Dp = 20.dp,
    val simpleHeroHeight: Dp = 80.dp,
    val simpleMinTouch: Dp = 56.dp,
)

val LocalVanadiumColors = staticCompositionLocalOf { paletteFor(VanadiumThemeId.FLUX_CLEAN) }
val LocalVanadiumTokens = staticCompositionLocalOf { VanadiumTokens() }

fun paletteFor(id: VanadiumThemeId): VanadiumColors = when (id) {
    VanadiumThemeId.FLUX_CLEAN -> VanadiumColors(
        id = id,
        isDark = false,
        bg = Color(0xFFF5F6F8),
        surface = Color(0xFFFFFFFF),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceMuted = Color(0xFFEFF1F5),
        fg = Color(0xFF111827),
        textSec = Color(0xFF4B5563),
        textMuted = Color(0xFF8B93A1),
        border = Color(0xFFE2E6ED),
        borderSubtle = Color(0xFFECEFF4),
        borderStrong = Color(0xFFCBD5E1),
        accent = Color(0xFF2563EB),
        accentStrong = Color(0xFF1D4ED8),
        accentSubtle = Color(0xFFEAF1FF),
        accentFg = Color(0xFFFFFFFF),
        hover = Color(0xFFEEF2F7),
        active = Color(0xFFE2E9F5),
        success = Color(0xFF16A34A),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        info = Color(0xFF0284C7),
        glow = Color(0xFF3B82F6),
        washTop = Color(0xFFEFF6FF),
        washBottom = Color(0xFFFFFFFF),
        scrim = Color(0x660F172A),
    )

    VanadiumThemeId.CREAM_EMBER -> VanadiumColors(
        id = id,
        isDark = false,
        bg = Color(0xFFF6F1E9),
        surface = Color(0xFFFFFDF9),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceMuted = Color(0xFFEFE8DC),
        fg = Color(0xFF1F1A16),
        textSec = Color(0xFF61564C),
        textMuted = Color(0xFF96897D),
        border = Color(0xFFE4DACE),
        borderSubtle = Color(0xFFECE4DA),
        borderStrong = Color(0xFFCEBFB0),
        accent = Color(0xFFC94B16),
        accentStrong = Color(0xFFA83B0E),
        accentSubtle = Color(0xFFFDECE3),
        accentFg = Color(0xFFFFFFFF),
        hover = Color(0xFFF2EAE0),
        active = Color(0xFFEADCD0),
        success = Color(0xFF15803D),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        info = Color(0xFF0284C7),
        glow = Color(0xFFF97316),
        washTop = Color(0xFFFFF3EB),
        washBottom = Color(0xFFFFFDF9),
        scrim = Color(0x661F1A16),
    )

    VanadiumThemeId.MIST_EMERALD -> VanadiumColors(
        id = id,
        isDark = false,
        bg = Color(0xFFEFF3F2),
        surface = Color(0xFFFFFFFF),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceMuted = Color(0xFFE6ECEA),
        fg = Color(0xFF10201E),
        textSec = Color(0xFF475E5A),
        textMuted = Color(0xFF7E9490),
        border = Color(0xFFD8E2E0),
        borderSubtle = Color(0xFFE5ECEA),
        borderStrong = Color(0xFFBDCBC8),
        accent = Color(0xFF0C7C72),
        accentStrong = Color(0xFF095E56),
        accentSubtle = Color(0xFFE3F7F4),
        accentFg = Color(0xFFFFFFFF),
        hover = Color(0xFFE8EFEE),
        active = Color(0xFFDCE8E6),
        success = Color(0xFF10B981),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        info = Color(0xFF0284C7),
        glow = Color(0xFF14B8A6),
        washTop = Color(0xFFECFDF9),
        washBottom = Color(0xFFFFFFFF),
        scrim = Color(0x6610201E),
    )

    VanadiumThemeId.FLUX_CLEAN_DARK -> VanadiumColors(
        id = id,
        isDark = true,
        bg = Color(0xFF0B0F17),
        surface = Color(0xFF111722),
        surfaceRaised = Color(0xFF18202F),
        surfaceMuted = Color(0xFF0E131D),
        fg = Color(0xFFF3F6FC),
        textSec = Color(0xFF9BA7BC),
        textMuted = Color(0xFF66738A),
        border = Color(0xFF222C3F),
        borderSubtle = Color(0xFF1A2232),
        borderStrong = Color(0xFF33415C),
        accent = Color(0xFF3B82F6),
        accentStrong = Color(0xFF60A5FA),
        accentSubtle = Color(0xFF152542),
        accentFg = Color(0xFF071021),
        hover = Color(0xFF161E2D),
        active = Color(0xFF1D283C),
        success = Color(0xFF22C55E),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171),
        info = Color(0xFF38BDF8),
        glow = Color(0xFF3B82F6),
        washTop = Color(0xFF142138),
        washBottom = Color(0xFF111722),
        scrim = Color(0x99020617),
    )

    VanadiumThemeId.OBSIDIAN_EMERALD -> VanadiumColors(
        id = id,
        isDark = true,
        bg = Color(0xFF0A1312),
        surface = Color(0xFF101C1B),
        surfaceRaised = Color(0xFF162624),
        surfaceMuted = Color(0xFF0E1817),
        fg = Color(0xFFECFDF8),
        textSec = Color(0xFF9BBAB4),
        textMuted = Color(0xFF64827C),
        border = Color(0xFF213633),
        borderSubtle = Color(0xFF192B28),
        borderStrong = Color(0xFF2E4A46),
        accent = Color(0xFF14B8A6),
        accentStrong = Color(0xFF2DD4BF),
        accentSubtle = Color(0xFF13332F),
        accentFg = Color(0xFF041513),
        hover = Color(0xFF162725),
        active = Color(0xFF1D3330),
        success = Color(0xFF22C55E),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171),
        info = Color(0xFF38BDF8),
        glow = Color(0xFF14B8A6),
        washTop = Color(0xFF162B28),
        washBottom = Color(0xFF101C1B),
        scrim = Color(0x99030A09),
    )

    VanadiumThemeId.CARBON_AMBER -> VanadiumColors(
        id = id,
        isDark = true,
        bg = Color(0xFF111113),
        surface = Color(0xFF18181B),
        surfaceRaised = Color(0xFF202025),
        surfaceMuted = Color(0xFF141417),
        fg = Color(0xFFFAFAFA),
        textSec = Color(0xFFB4B4BC),
        textMuted = Color(0xFF767680),
        border = Color(0xFF2A2A31),
        borderSubtle = Color(0xFF222228),
        borderStrong = Color(0xFF3A3A44),
        accent = Color(0xFFF59E0B),
        accentStrong = Color(0xFFFBBF24),
        accentSubtle = Color(0xFF32250D),
        accentFg = Color(0xFF171003),
        hover = Color(0xFF222227),
        active = Color(0xFF2B2B32),
        success = Color(0xFF22C55E),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171),
        info = Color(0xFF38BDF8),
        glow = Color(0xFFF97316),
        washTop = Color(0xFF241E15),
        washBottom = Color(0xFF18181B),
        scrim = Color(0x9909090B),
    )

    VanadiumThemeId.MIDNIGHT_VIOLET -> VanadiumColors(
        id = id,
        isDark = true,
        bg = Color(0xFF0C0D12),
        surface = Color(0xFF13151D),
        surfaceRaised = Color(0xFF1A1D28),
        surfaceMuted = Color(0xFF101219),
        fg = Color(0xFFF4F4FB),
        textSec = Color(0xFFA6AAC2),
        textMuted = Color(0xFF6D728E),
        border = Color(0xFF242838),
        borderSubtle = Color(0xFF1D202D),
        borderStrong = Color(0xFF343A50),
        accent = Color(0xFF946BFF),
        accentStrong = Color(0xFFA78BFA),
        accentSubtle = Color(0xFF231B3E),
        accentFg = Color(0xFF0C0D12),
        hover = Color(0xFF1B1E2B),
        active = Color(0xFF232738),
        success = Color(0xFF22C55E),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171),
        info = Color(0xFF38BDF8),
        glow = Color(0xFF8B5CF6),
        washTop = Color(0xFF1C192E),
        washBottom = Color(0xFF13151D),
        scrim = Color(0x9906070B),
    )
}

fun relativeLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
        val c = channel.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linearize(color.red) +
        0.7152 * linearize(color.green) +
        0.0722 * linearize(color.blue)
}

fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = relativeLuminance(foreground)
    val l2 = relativeLuminance(background)
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}
