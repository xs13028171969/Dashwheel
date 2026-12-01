package com.openauto.dash

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tile touches as display coordinates and as `input` commands (TileInput). */
class TileInputTest {

    @Test
    fun motionNamesMatchThePlatformActions() {
        assertEquals("DOWN", TileInput.motionName(MotionEvent.ACTION_DOWN))
        assertEquals("UP", TileInput.motionName(MotionEvent.ACTION_UP))
        assertEquals("MOVE", TileInput.motionName(MotionEvent.ACTION_MOVE))
        assertEquals("CANCEL", TileInput.motionName(MotionEvent.ACTION_CANCEL))
        assertNull(TileInput.motionName(MotionEvent.ACTION_POINTER_DOWN))
    }

    @Test
    fun aMatchingTileAndDisplayKeepsThePoint() {
        assertEquals(120f, TileInput.onDisplay(120f, viewSize = 800, displaySize = 800), 0f)
        assertEquals(1f, TileInput.scale(800, 800), 0f)
    }

    @Test
    fun aSmallerTileScalesOntoALargerDisplay() {
        // Tile 400 wide, display 800: a tap at 100 on the tile is at 200 on the app.
        assertEquals(200f, TileInput.onDisplay(100f, viewSize = 400, displaySize = 800), 0f)
        assertEquals(2f, TileInput.scale(400, 800), 0f)
    }

    @Test
    fun aMissingSizeLeavesThePointAlone() {
        assertEquals(50f, TileInput.onDisplay(50f, viewSize = 0, displaySize = 800), 0f)
        assertEquals(50f, TileInput.onDisplay(50f, viewSize = 400, displaySize = 0), 0f)
        assertEquals(1f, TileInput.scale(0, 800), 0f)
    }

    @Test
    fun motionCommandNamesTheDisplayAndThePoint() {
        assertEquals(
            "input --display 7 motionevent DOWN 120 568",
            TileInput.motionCommand(7, "DOWN", 120.4f, 568.9f),
        )
        assertEquals(
            listOf(
                "input --display 7 motionevent DOWN 120 568",
                "input -d 7 motionevent DOWN 120 568",
                "cmd input motionevent --display 7 DOWN 120 568",
            ),
            TileInput.motionCommands(7, "DOWN", 120.4f, 568.9f),
        )
    }

    @Test
    fun keyCommandNamesTheDisplayAndTheCode() {
        assertEquals("input --display 7 keyevent 4", TileInput.keyCommand(7, 4))
    }
}
