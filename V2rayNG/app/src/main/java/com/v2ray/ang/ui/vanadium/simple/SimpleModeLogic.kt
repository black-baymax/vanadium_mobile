package com.v2ray.ang.ui.vanadium.simple

import com.v2ray.ang.ui.mobile.main.AutoPickState
import com.v2ray.ang.ui.mobile.main.MainStatus

enum class SimpleQuality {
    FAST,
    GOOD,
    SLOW,
    UNTESTED,
}

enum class SimpleConnectionState {
    DISCONNECTED,
    CONNECTED,
    PICKING,
    ISSUE,
}

fun classifySimpleQuality(delayMillis: Long): SimpleQuality = when {
    delayMillis == 0L -> SimpleQuality.UNTESTED
    delayMillis < 0L -> SimpleQuality.SLOW
    delayMillis <= 150L -> SimpleQuality.FAST
    delayMillis < 400L -> SimpleQuality.GOOD
    else -> SimpleQuality.SLOW
}

fun pickFastestServerGuid(candidates: List<Pair<String, Long>>): String? {
    var bestGuid: String? = null
    var bestDelay = Long.MAX_VALUE
    for ((guid, delay) in candidates) {
        if (guid.isNotBlank() && delay > 0L && delay < bestDelay) {
            bestDelay = delay
            bestGuid = guid
        }
    }
    return bestGuid
}

fun resolveSimpleConnectionState(
    isRunning: Boolean,
    autoPickState: AutoPickState,
    status: MainStatus,
): SimpleConnectionState = when {
    autoPickState == AutoPickState.TESTING -> SimpleConnectionState.PICKING
    autoPickState == AutoPickState.NO_WORKING_SERVER -> SimpleConnectionState.ISSUE
    status is MainStatus.ConnectionTest && status.result.delayMillis < 0L -> SimpleConnectionState.ISSUE
    isRunning -> SimpleConnectionState.CONNECTED
    else -> SimpleConnectionState.DISCONNECTED
}
