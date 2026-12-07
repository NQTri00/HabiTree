package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mamxanh.app.feature.settings.presentation.navigation.SettingsRouteContent
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupViewModel
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsAction
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun settingsViewModel(): SettingsViewModel = koinViewModel()

@Composable
internal fun backupViewModel(): BackupViewModel = koinViewModel()

@Composable
internal fun liveSettingsRouteContent(ui: BioController): SettingsRouteContent {
    val model = settingsViewModel()
    val state by model.state.collectAsStateWithLifecycle()
    val display = state.display()

    fun dispatch(action: SettingsAction) {
        if (ui.route == "settings" && ui.modal.isBlank()) model.dispatch(action)
    }
    return SettingsRouteContent(
        state = display,
        onLanguage = { dispatch(SettingsAction.ChangeLanguage(it)) },
        onToggle = { key, value -> dispatch(SettingsAction.Toggle(key, value)) },
        onSave = { _, _ -> dispatch(SettingsAction.Save) },
        onLink = { dispatch(SettingsAction.Open(it)) },
        editQuietHours = { start, end -> dispatch(SettingsAction.EditQuietHours(start, end)) },
        busy = state.busy || state.persisted == null,
    )
}
