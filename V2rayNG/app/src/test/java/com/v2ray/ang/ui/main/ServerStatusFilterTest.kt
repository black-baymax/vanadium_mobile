package com.v2ray.ang.ui.main

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.ui.mobile.main.ServerStatusFilter
import com.v2ray.ang.ui.mobile.main.component.ServerRowUiModel
import com.v2ray.ang.ui.mobile.main.component.filterServerRows
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ServerStatusFilterTest {
    private val profile = ProfileItem(configType = EConfigType.VLESS)

    private fun row(guid: String, delayMillis: Long) = ServerRowUiModel(
        guid = guid,
        profile = profile,
        remarks = guid,
        statistics = "",
        typeDescription = "VLESS",
        testDelayMillis = delayMillis,
        subscriptionBadge = "",
    )

    private val rows = listOf(
        row("untested", 0L),
        row("fast-1", 1L),
        row("fast-250", 250L),
        row("slow-251", 251L),
        row("failed", -1L),
    )

    @Test
    fun `ALL returns all rows unchanged`() {
        assertEquals(rows, filterServerRows(rows, ServerStatusFilter.ALL, selectedGuid = "slow-251"))
    }

    @Test
    fun `FAST returns only rows with delay between 1ms and 250ms inclusive`() {
        val result = filterServerRows(rows, ServerStatusFilter.FAST, selectedGuid = "fast-1")
        assertEquals(listOf("fast-1", "fast-250"), result.map { it.guid })
    }

    @Test
    fun `ACTIVE returns only row matching selectedGuid`() {
        assertEquals(
            listOf("slow-251"),
            filterServerRows(rows, ServerStatusFilter.ACTIVE, selectedGuid = "slow-251").map { it.guid },
        )
        assertEquals(
            emptyList<String>(),
            filterServerRows(rows, ServerStatusFilter.ACTIVE, selectedGuid = null).map { it.guid },
        )
    }

    @Test
    fun `UNTESTED returns only rows with zero delay`() {
        val result = filterServerRows(rows, ServerStatusFilter.UNTESTED, selectedGuid = "fast-1")
        assertEquals(listOf("untested"), result.map { it.guid })
    }
}
