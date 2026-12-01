package com.movtery.zalithlauncher.ui.screens.game.elements.log_parser

import org.junit.Assert.assertEquals
import org.junit.Test

class LogTidyTest {
    @Test
    fun stripsPrefixes() {
        assertEquals("Setting user", tidyLogLine("[18:10:36] [Render thread/INFO]: Setting user"))
        assertEquals("SDL_Hook: releasing", tidyLogLine("[INFO] SDL_Hook: releasing"))
        assertEquals("Patch target", tidyLogLine("[MioLibPatcher/INFO]: Patch target"))
        assertEquals("[authlib-injector] [INFO] Httpd", tidyLogLine("[authlib-injector] [INFO] Httpd"))
        assertEquals("[18:10:36]", tidyLogLine("[18:10:36]"))
    }

    @Test
    fun detectsLevel() {
        assertEquals(LineLevel.ERROR, lineLevel("[18:10:36] [main/ERROR]: boom"))
        assertEquals(LineLevel.WARN, lineLevel("[WARN] careful"))
        assertEquals(LineLevel.NORMAL, lineLevel("[main/INFO]: no ERROR here"))
    }
}
