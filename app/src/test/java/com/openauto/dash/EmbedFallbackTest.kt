package com.openauto.dash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmbedFallbackTest {

    @Test
    fun aFailedOpenFallsBackOnceADisplayCanBeMade() {
        assertTrue(EmbedFallback.useInside(embedUsable = true, stillFullscreenAfterConvert = true))
        assertTrue(EmbedFallback.useInside(embedUsable = true, gaveUp = true))
    }

    @Test
    fun aPreviousFailureAloneDoesNotSkipFreeform() {
        // A later open, or a window that comes back, must still be tried as a window.
        assertFalse(EmbedFallback.useInside(embedUsable = true))
        assertEquals(EmbedFallback.TRIES_AFTER_FAILURE, EmbedFallback.convertTriesBeforeInside(true))
        assertEquals(EmbedFallback.TRIES_FIRST, EmbedFallback.convertTriesBeforeInside(false))
    }

    @Test
    fun withoutADisplayTheTileDoesNotClaimToEmbed() {
        assertFalse(EmbedFallback.useInside(embedUsable = false, gaveUp = true, stillFullscreenAfterConvert = true))
    }

    @Test
    fun aWindowThatAppearedAnywayIsDockedAgain() {
        assertTrue(EmbedFallback.resumeWindow(floating = true, alreadyInside = false))
        assertFalse(EmbedFallback.resumeWindow(floating = true, alreadyInside = true))
        assertFalse(EmbedFallback.resumeWindow(floating = false, alreadyInside = false))
    }
}
