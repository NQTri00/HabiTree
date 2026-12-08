package com.mamxanh.app.feature.settings.presentation.ui.cloud

import com.mamxanh.app.core.presentation.UiEvent

sealed interface CloudStorageEvent : UiEvent {
    data class Feedback(
        val message: String,
    ) : CloudStorageEvent
}
