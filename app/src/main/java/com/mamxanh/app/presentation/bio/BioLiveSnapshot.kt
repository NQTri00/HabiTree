package com.mamxanh.app.presentation.bio

import com.mamxanh.shared.data.GameStorage
import com.mamxanh.shared.time.currentDateKey

internal fun loadingNativeWorld(): BioWorld = BioWorld(loading = true, native = true, liveDate = currentDateKey())

internal fun nativeWorld(storage: GameStorage): BioWorld {
    val revision = storage.changes.value
    val status = storage.gameStatus()
    return BioWorld(
        liveDate = currentDateKey(),
        native = true,
        liveCoins = status.coins,
        liveOnboarded = status.onboarded,
        storageRevision = revision,
    )
}
