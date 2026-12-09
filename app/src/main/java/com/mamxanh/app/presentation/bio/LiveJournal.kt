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
import com.mamxanh.app.feature.stats.domain.model.TimelineRelated
import com.mamxanh.app.feature.stats.domain.usecase.JournalNote
import com.mamxanh.app.feature.stats.presentation.ui.journal.JournalAction
import com.mamxanh.app.feature.stats.presentation.ui.journal.JournalEvent
import com.mamxanh.app.feature.stats.presentation.ui.journal.JournalState
import com.mamxanh.app.feature.stats.presentation.ui.journal.JournalViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun bindLiveJournal(
    ui: BioController,
    refresh: LiveDataVersion,
): LiveJournal {
    val model = koinViewModel<JournalViewModel>()
    val state by model.state.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var lastSyncedRevision by remember(model) { mutableStateOf<Long?>(null) }
    val active = ui.route == "timeline" || ui.route == "review"
    LaunchedEffect(model, refresh, active) {
        if (!refresh.loading && (lastSyncedRevision == null || (active && lastSyncedRevision != refresh.revision))) {
            lastSyncedRevision = refresh.revision
            model.dispatch(JournalAction.LoadTimeline)
            model.dispatch(JournalAction.LoadWeeklyReview)
        }
    }
    LaunchedEffect(model, lifecycle, ui) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.events.collect { event ->
                when (event) {
                    JournalEvent.OpenTasks -> if (ui.route == "review") ui.go("tasks") else Unit
                    JournalEvent.OpenRest -> if (ui.route == "review") ui.go("rest") else Unit
                    is JournalEvent.OpenRelated -> {
                        if (ui.route == "timeline") {
                            val destination = event.target.toBioDestination()
                            ui.go(destination.routeId, destination.argument)
                        }
                    }
                    is JournalEvent.Feedback -> if (ui.route == "review" || ui.route == "timeline") ui.message = event.message else Unit
                }
            }
        }
    }
    return LiveJournal(state) { source, action ->
        if (ui.route == source.id && ui.modal.isBlank()) model.dispatch(action)
    }
}

internal class LiveJournal(
    val state: JournalState,
    private val dispatch: (BioRoute, JournalAction) -> Unit,
) {
    fun openTasks() = dispatch(BioRoute.REVIEW, JournalAction.OpenTasks)

    fun openRest() = dispatch(BioRoute.REVIEW, JournalAction.OpenRest)

    fun openRelated(target: TimelineRelated) = dispatch(BioRoute.TIMELINE, JournalAction.OpenRelated(target))

    fun editReflection(
        week: String,
        note: String,
    ) = dispatch(BioRoute.REVIEW, JournalAction.Edit(JournalNote.WeeklyReflection(week, note)))

    fun saveReflection(
        week: String,
        note: String,
    ) = dispatch(BioRoute.REVIEW, JournalAction.Save(JournalNote.WeeklyReflection(week, note)))

    fun editMemory(
        id: String,
        note: String,
    ) = dispatch(BioRoute.TIMELINE, JournalAction.Edit(JournalNote.TimelineMemory(id, note)))

    fun saveMemory(
        id: String,
        note: String,
    ) = dispatch(BioRoute.TIMELINE, JournalAction.Save(JournalNote.TimelineMemory(id, note)))
}
