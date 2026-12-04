package com.mamxanh.app.feature.garden.presentation.ui.garden

import com.mamxanh.app.feature.garden.domain.model.Garden
import com.mamxanh.app.feature.garden.domain.model.GardenPlot
import com.mamxanh.app.feature.garden.domain.model.Tree
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey

internal fun sampleGarden() =
    Garden(
        trees =
            listOf(
                Tree(1, "cherry", AppText.text(TextKey.CopyDaoHong76f74f), 68, "2026-01-01"),
                Tree(2, "pine", AppText.text(TextKey.CopyThongNho84a4db), 24, "2026-01-02", wateredToday = true),
                Tree(3, "succulent", AppText.text(TextKey.CopySenDaB2d005), 12, "2026-01-03"),
            ),
        inventory = mapOf("cherry" to 1, "pine" to 1),
    )

internal fun extendedGardenPreview() =
    sampleGarden().copy(
        plots =
            listOf(
                GardenPlot(1, true, 1L),
                GardenPlot(2, true, 2L),
                GardenPlot(3, true),
                GardenPlot(4, true, 3L),
                GardenPlot(5, true),
                GardenPlot(6, false),
            ),
        coins = 120,
    )
