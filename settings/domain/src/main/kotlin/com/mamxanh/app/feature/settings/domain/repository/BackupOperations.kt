package com.mamxanh.app.feature.settings.domain.repository

interface BackupOperations {
    suspend fun export(document: String)

    suspend fun diagnostics(document: String)

    suspend fun inspect(document: String): InspectedBackup

    suspend fun clear()

    suspend fun recover()
}
