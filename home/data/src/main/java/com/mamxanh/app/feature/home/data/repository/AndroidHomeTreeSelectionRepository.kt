package com.mamxanh.app.feature.home.data.repository

import android.content.Context
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mamxanh.app.feature.home.domain.usecase.HomeTreeSelectionRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

private const val LEGACY_PREFERENCES = "bio_ui"
private const val HOME_TREE_ID = "home_tree_id"
private val homeTreeKey = longPreferencesKey(HOME_TREE_ID)
private val Context.homeTreeDataStore by preferencesDataStore(
    name = "home_tree",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, LEGACY_PREFERENCES, setOf(HOME_TREE_ID)))
    },
)

internal class AndroidHomeTreeSelectionRepository(
    context: Context,
) : HomeTreeSelectionRepository {
    private val preferences = context.applicationContext.homeTreeDataStore

    override suspend fun read(): Long =
        preferences.data
            .catch { failure ->
                if (failure is IOException) emit(emptyPreferences()) else throw failure
            }.first()[homeTreeKey] ?: 0L

    override suspend fun write(treeId: Long) {
        preferences.edit { it[homeTreeKey] = treeId }
    }
}
