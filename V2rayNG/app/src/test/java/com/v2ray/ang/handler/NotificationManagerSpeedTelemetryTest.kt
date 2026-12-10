package com.v2ray.ang.handler

import com.v2ray.ang.dto.SpeedTelemetryPayload
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NotificationManagerSpeedTelemetryTest {

    @Test
    fun `sums proxy and direct bytes divided by elapsed seconds`() {
        val result = NotificationManager.computeSpeedTelemetry(
            proxyUplink = 2_000L,
            proxyDownlink = 8_000L,
            directUplink = 500L,
            directDownlink = 1_500L,
            elapsedSeconds = 2.0,
        )

        assertEquals(SpeedTelemetryPayload(uplinkBps = 1_250L, downlinkBps = 4_750L), result)
    }

    @Test
    fun `returns zero speed for non positive or non finite elapsed seconds`() {
        val zero = SpeedTelemetryPayload(uplinkBps = 0L, downlinkBps = 0L)

        assertEquals(zero, NotificationManager.computeSpeedTelemetry(1_000L, 2_000L, 500L, 500L, 0.0))
        assertEquals(zero, NotificationManager.computeSpeedTelemetry(1_000L, 2_000L, 500L, 500L, -1.5))
        assertEquals(zero, NotificationManager.computeSpeedTelemetry(1_000L, 2_000L, 500L, 500L, Double.NaN))
        assertEquals(zero, NotificationManager.computeSpeedTelemetry(1_000L, 2_000L, 500L, 500L, Double.POSITIVE_INFINITY))
    }

    @Test
    fun `clamps negative byte deltas to zero before summing`() {
        val result = NotificationManager.computeSpeedTelemetry(
            proxyUplink = -500L,
            proxyDownlink = 4_000L,
            directUplink = 1_000L,
            directDownlink = -200L,
            elapsedSeconds = 2.0,
        )

        assertEquals(SpeedTelemetryPayload(uplinkBps = 500L, downlinkBps = 2_000L), result)
    }
}
