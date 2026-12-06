package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.feature.shop.presentation.ui.shop.BioPurchaseQuantity

@Preview(name = "Purchase quantity", widthDp = 335, showBackground = true)
@Composable
private fun BioPurchaseQuantityPreview() {
    BioPurchaseQuantity(quantity = 1, busy = false) {}
}
