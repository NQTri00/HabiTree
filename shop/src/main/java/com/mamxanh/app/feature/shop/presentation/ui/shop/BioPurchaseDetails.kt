package com.mamxanh.app.feature.shop.presentation.ui.shop

import com.mamxanh.shared.model.FertilizerTier
import com.mamxanh.shared.model.WateringCanTier

data class BioPurchaseDetails(
    val name: String,
    val price: Int,
    val description: String = "",
    val tier: String = "",
    val stages: Int = 0,
    val hours: Int = 0,
    val rate: String = "",
)

data class BioPurchaseProduct(
    val details: BioPurchaseDetails,
    val seed: Boolean = false,
    val permanent: Boolean = false,
)

fun shopPurchaseProduct(id: String): BioPurchaseProduct? {
    val species = shopCatalog.firstOrNull { it.id == id }
    val can = WateringCanTier.entries.firstOrNull { it.itemId == id }
    val fertilizer = FertilizerTier.fromId(id)
    return when {
        species != null ->
            BioPurchaseProduct(
                BioPurchaseDetails(species.name, species.price, species.description, species.tier, species.formCount),
                seed = true,
            )
        can != null ->
            BioPurchaseProduct(BioPurchaseDetails(can.label, can.price, hours = can.hours), permanent = true)
        fertilizer != null ->
            BioPurchaseProduct(
                BioPurchaseDetails(
                    fertilizer.label,
                    fertilizer.price,
                    hours = fertilizer.hours,
                    rate = (fertilizer.rate / 1000.0).toString(),
                ),
            )
        else -> null
    }
}
