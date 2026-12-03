package com.mamxanh.app.presentation.bio

import com.mamxanh.shared.data.GameStorage
import com.mamxanh.shared.time.currentDateKey

internal fun loadingNativeWorld(): BioWorld =
    BioWorld(native = true, liveDataVersion = LiveDataVersion(date = currentDateKey(), loading = true))

internal fun nativeWorld(storage: GameStorage): BioWorld {
    val revision = storage.changes.value
    val status = storage.gameStatus()
    return BioWorld(
        liveDataVersion = LiveDataVersion(revision = revision, date = currentDateKey()),
        native = true,
        liveCoins = status.coins,
        liveOnboarded = status.onboarded,
    )
}
