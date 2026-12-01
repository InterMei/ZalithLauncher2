package com.movtery.zalithlauncher.ui.screens.content.home

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LatestScreenshotsTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun newestPngFirstAndLimited() {
        listOf("old.png" to 1000L, "new.PNG" to 3000L, "mid.png" to 2000L, "note.txt" to 4000L)
            .forEach { (name, time) -> folder.newFile(name).setLastModified(time) }

        assertEquals(listOf("new.PNG", "mid.png"), latestScreenshots(folder.root, 2).map { it.name })
        assertEquals(emptyList<File>(), latestScreenshots(File(folder.root, "missing"), 2))
    }
}
