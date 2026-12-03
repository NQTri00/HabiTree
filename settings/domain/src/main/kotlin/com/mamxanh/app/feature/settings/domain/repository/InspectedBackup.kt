package com.mamxanh.app.feature.settings.domain.repository

interface InspectedBackup {
    val tasks: Int
    val trees: Int
    val occurrences: Int
    val createdAt: Long
    val schema: Int

    suspend fun restore()
}
