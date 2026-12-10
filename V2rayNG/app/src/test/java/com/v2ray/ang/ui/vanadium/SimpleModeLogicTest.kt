package com.v2ray.ang.ui.vanadium.simple

import com.v2ray.ang.dto.ConnectionTestResult
import com.v2ray.ang.dto.SpeedTelemetryPayload
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.handler.NotificationManager
import com.v2ray.ang.ui.mobile.main.AutoPickState
import com.v2ray.ang.ui.mobile.main.MainStatus
import com.v2ray.ang.ui.mobile.main.ServerStatusFilter
import com.v2ray.ang.ui.mobile.main.component.ServerRowUiModel
import com.v2ray.ang.ui.mobile.main.component.filterServerRows
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class SimpleModeLogicTest {

    @Test
    fun `classifySimpleQuality maps untested, fast, good, and slow thresholds`() {
        assertEquals(SimpleQuality.UNTESTED, classifySimpleQuality(0L))
        assertEquals(SimpleQuality.SLOW, classifySimpleQuality(-1L))
        assertEquals(SimpleQuality.FAST, classifySimpleQuality(42L))
        assertEquals(SimpleQuality.FAST, classifySimpleQuality(150L))
        assertEquals(SimpleQuality.GOOD, classifySimpleQuality(151L))
        assertEquals(SimpleQuality.GOOD, classifySimpleQuality(399L))
        assertEquals(SimpleQuality.SLOW, classifySimpleQuality(400L))
    }

    @Test
    fun `pickFastestServerGuid ignores zero and negative latencies and breaks ties deterministically`() {
        val candidates = listOf(
            "untested" to 0L,
            "failed" to -1L,
            "slow" to 180L,
            "fast-first" to 52L,
            "fast-second" to 52L,
        )
        assertEquals("fast-first", pickFastestServerGuid(candidates))
        assertNull(pickFastestServerGuid(listOf("a" to 0L, "b" to -1L)))
        assertNull(pickFastestServerGuid(emptyList()))
    }

    @Test
    fun `resolveSimpleConnectionState maps running, auto-pick, and connection errors`() {
        assertEquals(
            SimpleConnectionState.DISCONNECTED,
            resolveSimpleConnectionState(false, AutoPickState.IDLE, MainStatus.Disconnected),
        )
        assertEquals(
            SimpleConnectionState.CONNECTED,
            resolveSimpleConnectionState(true, AutoPickState.IDLE, MainStatus.Connected),
        )
        assertEquals(
            SimpleConnectionState.PICKING,
            resolveSimpleConnectionState(false, AutoPickState.TESTING, MainStatus.Testing),
        )
        assertEquals(
            SimpleConnectionState.ISSUE,
            resolveSimpleConnectionState(false, AutoPickState.NO_WORKING_SERVER, MainStatus.Disconnected),
        )
        assertEquals(
            SimpleConnectionState.ISSUE,
            resolveSimpleConnectionState(
                true,
                AutoPickState.IDLE,
                MainStatus.ConnectionTest(ConnectionTestResult(delayMillis = -1L, errorMessage = "timeout")),
            ),
        )
    }

    @Test
    fun `filterServerRows filters by ALL, FAST, ACTIVE, and UNTESTED`() {
        val profile = ProfileItem(configType = EConfigType.VLESS)
        val rows = listOf(
            ServerRowUiModel("fast", profile, "Fast", "", "", 85L, ""),
            ServerRowUiModel("slow", profile, "Slow", "", "", 320L, ""),
            ServerRowUiModel("untested", profile, "Untested", "", "", 0L, ""),
            ServerRowUiModel("failed", profile, "Failed", "", "", -1L, ""),
        )
        assertEquals(listOf("fast", "slow", "untested", "failed"), filterServerRows(rows, ServerStatusFilter.ALL, "slow").map { it.guid })
        assertEquals(listOf("fast"), filterServerRows(rows, ServerStatusFilter.FAST, "slow").map { it.guid })
        assertEquals(listOf("slow"), filterServerRows(rows, ServerStatusFilter.ACTIVE, "slow").map { it.guid })
        assertEquals(listOf("untested"), filterServerRows(rows, ServerStatusFilter.UNTESTED, "slow").map { it.guid })
    }

    @Test
    fun `computeSpeedTelemetry handles positive elapsed, zero guard, and negative counters`() {
        assertEquals(
            SpeedTelemetryPayload(uplinkBps = 500L, downlinkBps = 1000L),
            NotificationManager.computeSpeedTelemetry(1000L, 2000L, 500L, 1000L, 3.0),
        )
        assertEquals(
            SpeedTelemetryPayload(0L, 0L),
            NotificationManager.computeSpeedTelemetry(1000L, 2000L, 0L, 0L, 0.0),
        )
        assertEquals(
            SpeedTelemetryPayload(0L, 300L),
            NotificationManager.computeSpeedTelemetry(-50L, 300L, 0L, 0L, 1.0),
        )
    }
}
