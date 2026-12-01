package com.movtery.zalithlauncher.ui.screens.content.home

import com.movtery.zalithlauncher.setting.enums.ActionMenuSide
import org.junit.Assert.assertEquals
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
}
