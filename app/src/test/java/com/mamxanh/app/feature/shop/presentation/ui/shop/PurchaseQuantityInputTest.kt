package com.mamxanh.app.feature.shop.presentation.ui.shop

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PurchaseQuantityInputTest {
    @Test
    fun `empty input returns null so user can clear field without re-inserting 1`() {
        assertNull(parsePurchaseQuantityInput(""))
        assertNull(parsePurchaseQuantityInput("   "))
    }

    @Test
    fun `valid numeric input parses and clamps to 1 through 99`() {
        assertEquals(5, parsePurchaseQuantityInput("5"))
        assertEquals(1, parsePurchaseQuantityInput("0"))
        assertEquals(99, parsePurchaseQuantityInput("99"))
        assertEquals(99, parsePurchaseQuantityInput("120"))
        assertEquals(5, parsePurchaseQuantityInput("5a"))
    }
}
