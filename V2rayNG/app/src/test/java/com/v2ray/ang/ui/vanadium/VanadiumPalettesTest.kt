package com.v2ray.ang.ui.vanadium

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class VanadiumPalettesTest {

    @Test
    fun `default light and dark themes map to Flux Clean and Flux Clean Dark`() {
        assertEquals(7, VanadiumThemeId.entries.size)
        assertEquals(3, VanadiumThemeId.lightPresets.size)
        assertEquals(4, VanadiumThemeId.darkPresets.size)
        assertEquals(VanadiumThemeId.FLUX_CLEAN, VanadiumThemeId.fromKey(null, darkFallback = false))
        assertEquals(VanadiumThemeId.FLUX_CLEAN_DARK, VanadiumThemeId.fromKey(null, darkFallback = true))
        assertEquals(VanadiumThemeId.FLUX_CLEAN_DARK, VanadiumThemeId.fromKey("flux_clean", darkFallback = true))
        assertEquals(VanadiumThemeId.CREAM_EMBER, VanadiumThemeId.fromKey("cream_ember", darkFallback = false))
        assertFalse(paletteFor(VanadiumThemeId.FLUX_CLEAN).isDark)
        assertTrue(paletteFor(VanadiumThemeId.FLUX_CLEAN_DARK).isDark)
    }

    @Test
    fun `ui mode and server view mode defaults resolve cleanly`() {
        assertEquals(VanadiumUiMode.STANDARD, VanadiumUiMode.fromKey(null))
        assertEquals(VanadiumUiMode.SIMPLE, VanadiumUiMode.fromKey("simple"))
        assertEquals(ServerViewMode.CARDS, ServerViewMode.fromKey(null))
        assertEquals(ServerViewMode.LIST, ServerViewMode.fromKey("list"))
    }

    @Test
    fun `all palettes satisfy WCAG AA contrast ratios for foreground, secondary text, and accent labels`() {
        VanadiumThemeId.entries.forEach { preset ->
            val p = paletteFor(preset)
            assertTrue(contrastRatio(p.fg, p.bg) >= 7.0, "${preset.name} fg/bg contrast too low")
            assertTrue(contrastRatio(p.fg, p.surface) >= 7.0, "${preset.name} fg/surface contrast too low")
            assertTrue(contrastRatio(p.textSec, p.surface) >= 4.5, "${preset.name} textSec/surface contrast too low")
            assertTrue(contrastRatio(p.accentFg, p.accent) >= 4.5, "${preset.name} accentFg/accent contrast too low")
        }
    }
}
