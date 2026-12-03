package com.mamxanh.app.di

import android.net.Uri
import com.mamxanh.app.data.BackupService
import com.mamxanh.app.feature.settings.domain.repository.BackupOperations
import com.mamxanh.app.feature.settings.domain.repository.InspectedBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AndroidBackupOperations(
    private val service: BackupService,
) : BackupOperations {
    override suspend fun export(document: String) =
        withContext(Dispatchers.IO) {
            service.export(Uri.parse(document))
        }

    override suspend fun diagnostics(document: String) =
        withContext(Dispatchers.IO) {
            service.diagnostics(Uri.parse(document))
        }

    override suspend fun inspect(document: String): InspectedBackup =
        withContext(Dispatchers.IO) {
            val backup = service.inspect(Uri.parse(document))
            object : InspectedBackup {
                override val tasks = backup.count("tasks")
                override val trees = backup.count("trees")
                override val occurrences = backup.count("occurrences")
                override val createdAt = backup.createdAt
                override val schema = backup.schema

                override suspend fun restore() = withContext(Dispatchers.IO) { service.restore(backup) }
            }
        }

    override suspend fun clear() = withContext(Dispatchers.IO) { service.clear() }

    override suspend fun recover() = withContext(Dispatchers.IO) { service.recover() }
}
