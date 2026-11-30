package com.movtery.zalithlauncher.game.version.installed

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.GregorianCalendar

class PlayTimeDaysTest {
    @Test
    fun lastDaysCrossesMonth() {
        val now = GregorianCalendar(2026, 11, 1, 12, 0).time
        assertEquals(
            listOf("2026-11-29", "2026-11-30", "2026-12-01"),
            PlayTimeRepository.lastDays(3, now)
        )
    }
}
