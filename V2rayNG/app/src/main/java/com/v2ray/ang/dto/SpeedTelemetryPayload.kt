package com.v2ray.ang.dto

import java.io.Serializable

data class SpeedTelemetryPayload(
    val uplinkBps: Long,
    val downlinkBps: Long,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}
