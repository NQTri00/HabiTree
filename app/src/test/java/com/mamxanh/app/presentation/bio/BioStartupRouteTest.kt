package com.mamxanh.app.presentation.bio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BioStartupRouteTest {
    @Test
    fun `fresh install starts directly on onboarding instead of flashing home`() {
        assertEquals("onboard", resolveInitialRoute(onboarded = false))
        assertFalse(loadingNativeWorld(onboarded = false).onboarded)
    }

    @Test
    fun `onboarded user starts directly on home`() {
        assertEquals("home", resolveInitialRoute(onboarded = true))
        assertTrue(loadingNativeWorld(onboarded = true).onboarded)
    }
}
