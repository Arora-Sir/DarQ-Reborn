package com.kieronquinn.app.darq.ui.screens.container

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TwoPaneTest {

    @Test
    fun tabletLandscapeAndOpenFoldableGetTwoPanes() {
        assertTrue(usesTwoPanes(800, 1280))
        assertTrue(usesTwoPanes(673, 841))
    }

    @Test
    fun phonesAndTabletPortraitKeepOnePane() {
        assertFalse(usesTwoPanes(384, 832))
        assertFalse(usesTwoPanes(411, 915))
        assertFalse(usesTwoPanes(800, 800))
    }

    @Test
    fun listPaneStaysReadable() {
        assertEquals(340f, listPaneWidthDp(840), 0f)
        assertEquals(420f, listPaneWidthDp(1280), 0f)
    }
}
