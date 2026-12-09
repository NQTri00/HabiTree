package com.mamxanh.app.feature.tree.presentation.ui.detail.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EffectCountdownTest {
    @Test
    fun `formatEffectCountdown returns null for zero or negative duration`() {
        assertNull(formatEffectCountdown(0L))
        assertNull(formatEffectCountdown(-5_000L))
    }

    @Test
    fun `formatEffectCountdown formats hours minutes seconds with leading zeros`() {
        assertEquals("00:00:01", formatEffectCountdown(1L))
        assertEquals("00:00:01", formatEffectCountdown(1_000L))
        assertEquals("00:05:09", formatEffectCountdown((5 * 60 + 9) * 1_000L))
        assertEquals("07:42:15", formatEffectCountdown((7 * 3_600 + 42 * 60 + 15) * 1_000L))
        assertEquals("24:00:00", formatEffectCountdown(24 * 3_600 * 1_000L))
    }
}
