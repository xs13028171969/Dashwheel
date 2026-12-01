package com.openauto.dash

import android.view.MotionEvent

/**
 * A touch on a tile, as a point on the app's display and as an `input`
 * command when the helper cannot inject the event itself.
 *
 * The tile and the virtual display can differ in size (a resize still on
 * its way, a zoom that changed the tile's pixels): without a scale the tap
 * would land to the side of the button the finger was on, and look as if
 * the card could not be touched at all.
 */
object TileInput {

    /** The `input motionevent` name for [actionMasked], or null when that action has none. */
    fun motionName(actionMasked: Int): String? = when (actionMasked) {
        MotionEvent.ACTION_DOWN -> "DOWN"
        MotionEvent.ACTION_UP -> "UP"
        MotionEvent.ACTION_MOVE -> "MOVE"
        MotionEvent.ACTION_CANCEL -> "CANCEL"
        else -> null
    }

    /**
     * [x] on a tile [viewSize] pixels across, on a display [displaySize]
     * pixels across. Unchanged when either size is missing or they match.
     */
    fun onDisplay(x: Float, viewSize: Int, displaySize: Int): Float =
        if (viewSize <= 0 || displaySize <= 0 || viewSize == displaySize) x
        else x * displaySize / viewSize

    /** Scale from the tile's pixels to the display's; 1 when they match or a size is missing. */
    fun scale(viewSize: Int, displaySize: Int): Float =
        if (viewSize <= 0 || displaySize <= 0 || viewSize == displaySize) 1f
        else displaySize.toFloat() / viewSize

    /** `input` on display [displayId] at ([x], [y]). */
    fun motionCommand(displayId: Int, action: String, x: Float, y: Float): String =
        "input --display $displayId motionevent $action ${x.toInt()} ${y.toInt()}"

    /** Same event in the forms units have been seen to accept, first the usual one. */
    fun motionCommands(displayId: Int, action: String, x: Float, y: Float): List<String> {
        val xi = x.toInt()
        val yi = y.toInt()
        return listOf(
            "input --display $displayId motionevent $action $xi $yi",
            "input -d $displayId motionevent $action $xi $yi",
            "cmd input motionevent --display $displayId $action $xi $yi",
        )
    }

    /** `input` of a key on display [displayId] (a Down; `keyevent` presses and lifts). */
    fun keyCommand(displayId: Int, keyCode: Int): String =
        "input --display $displayId keyevent $keyCode"
}
