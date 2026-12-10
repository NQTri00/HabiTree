package com.mamxanh.app.core.components.design

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class BioPaletteLerpTest {
    private val start =
        BioPalette(
            accent = Color(0xFFF4C7D8),
            soft = Color(0xFFF6E3EB),
            bg = Color(0xFFEEE8EB),
            deep = Color(0xFF71354F),
            muted = Color(0xFF705F68),
            line = Color(0xFFD3C3CB),
            hue = 339f,
            controlOverride = Color(0xFFC2AAB6),
        )

    private val stop =
        BioPalette(
            accent = Color(0xFFC3E0D2),
            soft = Color(0xFFE1EEE7),
            bg = Color(0xFFE5EDE8),
            deep = Color(0xFF345B4A),
            muted = Color(0xFF5A6B62),
            line = Color(0xFFB8CCC1),
            hue = 162f,
            controlOverride = Color(0xFF9FB8AA),
        )

    @Test
    fun `lerpBioPalette returns exact endpoints at 0 and 1`() {
        assertEquals(start, lerpBioPalette(start, stop, 0f))
        assertEquals(start, lerpBioPalette(start, stop, -0.5f))
        assertEquals(stop, lerpBioPalette(start, stop, 1f))
        assertEquals(stop, lerpBioPalette(start, stop, 1.5f))
    }

    @Test
    fun `lerpBioPalette interpolates midpoint colors and hue smoothly`() {
        val mid = lerpBioPalette(start, stop, 0.5f)
        assertEquals((start.hue + stop.hue) / 2f, mid.hue, 0.01f)
        assertEquals((start.bg.red + stop.bg.red) / 2f, mid.bg.red, 0.02f)
        assertEquals((start.deep.green + stop.deep.green) / 2f, mid.deep.green, 0.02f)
        assertEquals((start.control.blue + stop.control.blue) / 2f, mid.control.blue, 0.02f)
    }
}
