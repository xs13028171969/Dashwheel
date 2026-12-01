package com.openauto.dash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeformLaunchTest {

    @Test
    fun enableSettingsTurnsOnFreeformAndForcedResize() {
        val cmd = FreeformLaunch.enableSettingsCommand()
        assertTrue(cmd.contains("enable_freeform_support 1"))
        assertTrue(cmd.contains("force_resizable_activities 1"))
        assertTrue(cmd.contains("enable_non_resizable_multi_window 1"))
        assertTrue(cmd.contains("settings get global enable_freeform_support"))
    }

    @Test
    fun startCommandsUseFreeformWindowingModeAndTheComponent() {
        val cmds = FreeformLaunch.startCommands("com.autonavi.minimap/com.autonavi.minimap.Splash")
        assertEquals(
            "am start --windowingMode 5 -f 0x10000000 -n com.autonavi.minimap/com.autonavi.minimap.Splash",
            cmds[0]
        )
        assertTrue(cmds[1].startsWith("am start-activity --windowing-mode 5"))
        assertTrue(cmds[1].contains("-n com.autonavi.minimap/com.autonavi.minimap.Splash"))
    }

    @Test
    fun convertCommandsMarkTheTaskResizeableThenSizeIt() {
        val rect = ScreenRect(40, 80, 640, 480)
        assertEquals("am task resizeable 42 2", FreeformLaunch.resizeableCommand(42))
        assertEquals(
            listOf("am task resize 42 40 80 640 480", "cmd activity resize 42 40 80 640 480"),
            FreeformLaunch.resizeCommands(42, rect)
        )
    }

    @Test
    fun startOnDisplayUsesTheComponentAndTheDisplayId() {
        assertEquals(
            "am start -n com.autonavi.minimap/com.autonavi.minimap.Splash --display 7",
            FreeformLaunch.startOnDisplayCommand("com.autonavi.minimap/com.autonavi.minimap.Splash", 7)
        )
    }
}
