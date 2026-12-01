package com.openauto.dash

/**
 * Shell commands that float an app in a window: turn the system's freeform
 * switches on, start an activity in that mode, or pull an already running
 * fullscreen task into one. Pure Kotlin, so the command lines are unit-tested
 * without a device. [DockShell] runs them.
 *
 * A regular [android.app.ActivityOptions] freeform launch is ignored on many
 * tablets: the app comes up full screen, or stays in a fullscreen task already
 * running behind the dashboard. The privileged shell (`am start --windowingMode`,
 * `am task resizeable` / `am task resize`) is what those units honour, once
 * "Enable freeform windows" and "Force activities to be resizable" are on.
 */
object FreeformLaunch {

    /** [android.app.WindowConfiguration.WINDOWING_MODE_FREEFORM], the `am start` value. */
    const val WINDOWING_MODE_FREEFORM = 5

    /**
     * [android.app.ActivityManager.TaskDescription] is not this: it is
     * `Task.RESIZE_MODE_FORCE_RESIZEABLE`, the `am task resizeable` value that
     * lets a non-resizeable app (Amap, among others) be moved into a window.
     */
    const val RESIZE_MODE_FORCE_RESIZEABLE = 2

    /** [android.content.Intent.FLAG_ACTIVITY_NEW_TASK], for `am start -f`. */
    const val FLAG_ACTIVITY_NEW_TASK = 0x10000000

    /**
     * One shell line that turns on freeform windows and forced resize. The
     * last `settings get` is only there so the command prints something the
     * caller can log. A reboot may still be needed before the window manager
     * honours the first switch on some builds.
     */
    fun enableSettingsCommand(): String =
        "settings put global enable_freeform_support 1; " +
            "settings put global force_resizable_activities 1; " +
            "settings put global enable_non_resizable_multi_window 1; " +
            "settings get global enable_freeform_support"

    /**
     * Commands that start [component] ("pkg/class") as a freeform window,
     * first the older `am start --windowingMode` form, then the newer
     * `am start-activity --windowing-mode`. Tried in order until one is accepted.
     */
    fun startCommands(component: String): List<String> {
        val flags = "-f 0x${FLAG_ACTIVITY_NEW_TASK.toString(16)} -n $component"
        return listOf(
            "am start --windowingMode $WINDOWING_MODE_FREEFORM $flags",
            "am start-activity --windowing-mode $WINDOWING_MODE_FREEFORM $flags"
        )
    }

    /** Marks task [taskId] force-resizeable, so a non-resizeable app can leave fullscreen. */
    fun resizeableCommand(taskId: Int): String =
        "am task resizeable $taskId $RESIZE_MODE_FORCE_RESIZEABLE"

    /**
     * Commands that size task [taskId] to [rect], which on many builds also
     * puts a resizeable fullscreen task into freeform. The `cmd activity`
     * form is what some Android 12+ builds kept after dropping `am task resize`.
     */
    fun resizeCommands(taskId: Int, rect: ScreenRect): List<String> {
        val bounds = "${rect.left} ${rect.top} ${rect.right} ${rect.bottom}"
        return listOf(
            "am task resize $taskId $bounds",
            "cmd activity resize $taskId $bounds"
        )
    }

    /** Starts [component] ("pkg/class") on virtual display [displayId], through the privileged shell. */
    fun startOnDisplayCommand(component: String, displayId: Int): String =
        "am start -n $component --display $displayId"
}

