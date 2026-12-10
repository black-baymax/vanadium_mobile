package com.v2ray.ang.ui.vanadium

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CountryBadgeTest {

    @Test
    fun `extracts unicode regional indicator flag emojis`() {
        val badge = extractCountryBadge("🇩🇪 Frankfurt 01", null)
        assertNotNull(badge)
        assertEquals("DE", badge?.code)
        assertTrue((badge?.colorArgb ?: 0L) != 0L)
    }

    @Test
    fun `extracts city and country keywords and normalizes UK to GB`() {
        assertEquals("JP", extractCountryBadge("Tokyo Node A", null)?.code)
        assertEquals("US", extractCountryBadge("United States 01", null)?.code)
        assertEquals("GB", extractCountryBadge("UK London", null)?.code)
        assertEquals("NL", extractCountryBadge("[NL] AMS", null)?.code)
        assertEquals("US", extractCountryBadge("USA-01", null)?.code)
    }

    @Test
    fun `ignores non-country uppercase tokens and falls back cleanly to valid ccTLD`() {
        assertNull(extractCountryBadge("VIP TLS CDN Server", "node.example.com"))
        assertNull(extractCountryBadge("Direct Node", null))
        assertEquals("JP", extractCountryBadge("Fast Edge", "edge.jp:443")?.code)
    }

    @Test
    fun `badge color assignment is deterministic`() {
        assertEquals(badgeColorArgb("SG"), badgeColorArgb("SG"))
    }
}
