package com.mamxanh.app.feature.settings.domain.repository

fun interface BackupMetadataRepository {
    suspend fun read(): BackupMetadata
}

data class BackupMetadata(
    val sizeBytes: Long,
    val hasRecoveryCopy: Boolean,
)
