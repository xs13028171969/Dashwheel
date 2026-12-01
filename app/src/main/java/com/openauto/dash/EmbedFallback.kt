package com.openauto.dash

/**
 * When a window tile should show its app inside the tile (a virtual display)
 * instead of as a freeform window. Pure, so the rule is unit-tested without a
 * device.
 *
 * Freeform is the usual path, and some units (including some generic rooted
 * tablets) do float an app after all — a later open or a window coming back
 * must still be able to dock. The in-tile host is only a fallback after this
 * attempt failed to produce a freeform or pinned window, not a verdict that
 * the unit can never float apps.
 */
object EmbedFallback {

    /** Tries before falling back to an in-tile display, after a unit already failed once. */
    const val TRIES_AFTER_FAILURE = 1

    /** Tries on a unit that has not yet failed to float a window. */
    const val TRIES_FIRST = 3

    /**
     * [embedUsable]: a system display helper is up, or Dashwheel already has
     * INTERNAL_SYSTEM_WINDOW. [gaveUp]: this session's tile gave up opening a
     * window. [stillFullscreenAfterConvert]: privileged resizes were tried
     * and the app is still a fullscreen task.
     *
     * A previous failure on this unit is not enough by itself: the next open
     * still tries to float the app first.
     */
    fun useInside(
        embedUsable: Boolean,
        gaveUp: Boolean = false,
        stillFullscreenAfterConvert: Boolean = false
    ): Boolean = embedUsable && (gaveUp || stillFullscreenAfterConvert)

    /** How many privileged convert tries to make before [useInside] may apply. */
    fun convertTriesBeforeInside(freeformFailedBefore: Boolean): Int =
        if (freeformFailedBefore) TRIES_AFTER_FAILURE else TRIES_FIRST

    /**
     * A freeform (or pinned) window is here after all: the tile should dock it
     * and leave the in-tile fallback, unless that host already has the app.
     */
    fun resumeWindow(floating: Boolean, alreadyInside: Boolean): Boolean = floating && !alreadyInside
}
