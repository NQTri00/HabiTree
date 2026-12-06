package com.mamxanh.app.di

import com.mamxanh.app.feature.tasks.presentation.ui.engagement.EngagementUiState
import com.mamxanh.app.feature.tasks.presentation.ui.focus.FocusAction
import com.mamxanh.app.feature.tasks.presentation.ui.focus.FocusState
import com.mamxanh.shared.model.Task
import com.mamxanh.shared.model.TaskConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FocusSetupTest {
    @Test
    fun restoredUnavailableTaskUsesTheVisibleFreeTimer() {
        val state = FocusState(taskId = "7", minutes = "45")
        val engagement = EngagementUiState(tasks = listOf(timerTask.copy(available = false)))

        val display = state.display(engagement, "")

        assertEquals("0", display.task)
        assertEquals("45", display.minutes)
        assertEquals(FocusAction.Start(0, 45), display.startAction())
        assertNull(state.copy(minutes = "2").display(engagement, "").startAction())
    }

    @Test
    fun taskTimerStartsWithItsConfiguredDuration() {
        val display =
            FocusState(taskId = "7", minutes = "25")
                .display(EngagementUiState(tasks = listOf(timerTask)), "")

        assertEquals(FocusAction.Start(7, 150), display.startAction())
    }

    private val timerTask =
        Task(
            id = 7,
            title = "Read",
            kind = "DAILY",
            category = "Study",
            reward = 20,
            frequency = "EVERY_DAY",
            due = "",
            completed = "",
            streak = 0,
            lastDone = "",
            config = TaskConfig(title = "Read", verification = "TIMER", minutes = 150),
        )
}
