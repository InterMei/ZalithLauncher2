package com.movtery.zalithlauncher.game.account.wardrobe

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CapeSizeTest {
    @Test
    fun capeSize() {
        assertTrue(isValidCapeSize(64, 32))
        assertTrue(isValidCapeSize(512, 256))
        assertFalse(isValidCapeSize(64, 64))
        assertFalse(isValidCapeSize(100, 50))
        assertFalse(isValidCapeSize(-1, -1))
        assertFalse(isValidCapeSize(2048, 1024))
    }
}
