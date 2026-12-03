package com.mamxanh.app.presentation.bio

/** Identifies the persisted data and local day a live feature should read. */
internal data class LiveDataVersion(
    val revision: Long = 0,
    val date: String = "",
    val loading: Boolean = false,
)
