package com.mamxanh.app.feature.tasks.domain.repository
import com.mamxanh.app.feature.tasks.domain.model.Task
import com.mamxanh.app.feature.tasks.domain.model.TaskConfig
import com.mamxanh.app.feature.tasks.domain.model.TaskProgress
import kotlinx.coroutines.flow.StateFlow

data class TaskOperationResult(
    val success: Boolean,
    val message: String,
)

interface TaskRepository {
    val changes: StateFlow<Long>

    fun snapshot(): TaskProgress

    fun observeSnapshot(): List<Task>

    fun save(
        id: Long?,
        config: TaskConfig,
        requestId: String? = null,
    ): TaskOperationResult

    fun lifecycle(
        id: Long,
        state: String,
    ): TaskOperationResult

    fun timer(
        id: Long,
        action: String,
    ): TaskOperationResult

    fun completeResult(id: Long): TaskOperationResult

    fun addTemplates(
        ids: List<String>,
        operationKey: String,
    ): TaskOperationResult

    fun claimDailyBonus(): Boolean

    fun isDailyBonusClaimed(): Boolean

    fun canClaimDailyBonus(): Boolean
}
