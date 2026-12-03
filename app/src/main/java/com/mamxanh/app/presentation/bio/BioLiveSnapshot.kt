package com.mamxanh.app.presentation.bio

import com.mamxanh.app.feature.garden.domain.usecase.GardenRepository
import com.mamxanh.shared.data.GameStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun currentDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

internal fun loadingNativeWorld(): BioWorld = BioWorld(loading = true, native = true, liveDate = currentDate())

internal fun nativeWorld(
    storage: GameStorage,
    garden: GardenRepository,
): BioWorld {
    val g = garden.loadGarden()
    val e = storage.engagementSnapshot()
    return BioWorld(
        liveDate = currentDate(),
        native = true,
        liveTrees = g.trees.map { BioShellTree(it.id.toString(), it.speciesId) },
        liveCoins = g.coins,
        liveOnboarded = e.onboarded,
    )
}

internal data class BioShellTree(
    val id: String,
    val species: String,
)

/** Native database/OS adapter. The presentation used here is also the preview target. */
