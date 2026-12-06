package com.mamxanh.app.presentation.bio

import com.mamxanh.app.feature.shop.presentation.ui.shop.BioPurchaseDetails
import org.json.JSONObject

internal fun JSONObject.referencePurchaseDetails() =
    BioPurchaseDetails(
        s("name"),
        i("price"),
        s("description"),
        s("tier"),
        i("stages"),
        i("hours"),
        s("rate"),
    )
