package com.mamxanh.app.feature.home.domain.usecase

interface HomeTreeSelectionRepository {
    suspend fun read(): Long

    suspend fun write(treeId: Long)
}

class HomeTreeSelection(
    private val repository: HomeTreeSelectionRepository,
) {
    suspend fun savedId(): String = repository.read().toString()

    suspend fun save(id: String) {
        repository.write(id.toLongOrNull() ?: 0L)
    }

    fun resolve(
        currentId: String,
        availableIds: List<String>,
    ): String = currentId.takeIf(availableIds::contains) ?: availableIds.firstOrNull() ?: "0"
}
