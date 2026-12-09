package com.mamxanh.app.presentation.bio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.mamxanh.app.feature.stats.presentation.ui.achievements.AchievementDisplay
import com.mamxanh.app.feature.stats.presentation.ui.achievements.AchievementsAction
import com.mamxanh.app.feature.stats.presentation.ui.achievements.AchievementsEvent
import com.mamxanh.app.feature.stats.presentation.ui.achievements.AchievementsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun liveAchievements(
    refresh: LiveDataVersion,
    ui: BioController,
): List<AchievementDisplay> {
    val model = koinViewModel<AchievementsViewModel>()
    val state by model.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var lastSyncedRevision by remember(model) { mutableStateOf<Long?>(null) }
    val active = ui.route == "achievements"
    LaunchedEffect(model, refresh, active) {
        if (!refresh.loading && (lastSyncedRevision == null || (active && lastSyncedRevision != refresh.revision))) {
            lastSyncedRevision = refresh.revision
            model.dispatch(AchievementsAction.Refresh)
        }
    }
    LaunchedEffect(model, lifecycle, ui) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.events.collect { event ->
                if (ui.route == "achievements" && event is AchievementsEvent.Feedback) ui.message = event.message
            }
        }
    }
    return state.entries
}
