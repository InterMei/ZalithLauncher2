package com.movtery.zalithlauncher.ui.screens.content.home

import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionMenuSideTest {
    @Test
    fun screenThirdsPickSide() {
        assertEquals(ActionMenuSide.START, sideAt(10f, 300f, false))
        assertEquals(ActionMenuSide.CENTER, sideAt(150f, 300f, false))
        assertEquals(ActionMenuSide.END, sideAt(290f, 300f, false))
        assertEquals(ActionMenuSide.END, sideAt(10f, 300f, true))
        assertEquals(ActionMenuSide.START, sideAt(290f, 300f, true))
    }

    @Test
    fun statColumnsNeverOverlapTheMenu() {
        val menuStart = mapOf(ActionMenuSide.START to 0f, ActionMenuSide.CENTER to 0.3f, ActionMenuSide.END to 0.6f)
        ActionMenuSide.entries.forEach { side ->
            val (a, b) = statColumnSlots(side)
            val spans = listOf(a to a + STAT_COLUMN_FRACTION, b to b + STAT_COLUMN_FRACTION, menuStart.getValue(side).let { it to it + 0.4f })
                .sortedBy { it.first }
            spans.zipWithNext { left, right -> assertTrue("$side", left.second <= right.first + 0.001f) }
            assertEquals(1f, spans.last().second, 0.001f)
        }
    }
}
