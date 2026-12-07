package com.mamxanh.app.feature.tasks.domain.usecase

import com.mamxanh.app.feature.tasks.domain.repository.TaskRepository

enum class TaskReminderDestination {
    Focus,
    Insights,
}

class ResolveTaskReminderUseCase(
    private val repository: TaskRepository,
) {
    operator fun invoke(taskId: Long): TaskReminderDestination? {
        val task = repository.observeSnapshot().firstOrNull { it.id == taskId } ?: return null
        return if (task.config.verification == "TIMER") TaskReminderDestination.Focus else TaskReminderDestination.Insights
    }
}
