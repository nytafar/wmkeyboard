package com.wasimaster.wmkeyboard.ime.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A key label shrunk to its key, one layout at a time. */
class LabelFitTest {

    /** Lays a label out that is 40 wide at 20 sp, [scale] of that size, in a key [width] wide. */
    private fun LabelFit.layOut(width: Int, scale: Float) {
        val needed = 40f * scale
        onLayout(
            fontSize = 20f * scale,
            maxWidth = width,
            maxHeight = 100,
            neededWidth = if (needed > width) needed else 0f,
            neededHeight = 0f,
            overflows = needed > width,
        )
    }

    @Test
    fun `a label that fits is drawn at full size`() {
        val fit = LabelFit()
        fit.layOut(width = 60, scale = 1f)
        assertEquals(1f, fit.scale, 0f)
        assertFalse(fit.pending)
    }

    @Test
    fun `a label too wide is hidden until it is laid out smaller`() {
        val fit = LabelFit()
        fit.layOut(width = 30, scale = 1f)
        assertTrue(fit.pending)
        assertTrue(fit.scale < 0.75f)
        fit.layOut(width = 30, scale = fit.scale)
        assertFalse(fit.pending)
    }

    /**
     * A split board's key measured narrow and then at its own width in one
     * frame (#1973). The scale ends where it began, so no other layout comes.
     */
    @Test
    fun `a key that widens before the label is composed again keeps its label`() {
        val fit = LabelFit()
        fit.layOut(width = 30, scale = 1f)
        fit.layOut(width = 60, scale = 1f)
        assertEquals(1f, fit.scale, 0f)
        assertFalse(fit.pending)
    }

    @Test
    fun `a key that widens too little shrinks the label for the new width`() {
        val fit = LabelFit()
        fit.layOut(width = 20, scale = 1f)
        fit.layOut(width = 36, scale = 1f)
        assertEquals(36f / 40f * 0.98f, fit.scale, 0.001f)
        fit.layOut(width = 36, scale = fit.scale)
        assertFalse(fit.pending)
    }

    /** A panel's key that grew after its label shrank goes back to full size (#979). */
    @Test
    fun `a label grows back when its key does`() {
        val fit = LabelFit()
        fit.layOut(width = 30, scale = 1f)
        fit.layOut(width = 30, scale = fit.scale)
        fit.layOut(width = 60, scale = fit.scale)
        assertEquals(1f, fit.scale, 0f)
        fit.layOut(width = 60, scale = 1f)
        assertFalse(fit.pending)
    }
}
