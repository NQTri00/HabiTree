package com.mamxanh.app.core.domain.auth

import com.mamxanh.app.core.domain.RepositoryResult

enum class AuthProvider {
    GOOGLE,
}

data class AuthUser(
    val uid: String,
    val displayName: String,
    val email: String?,
    val photoUrl: String? = null,
    val provider: AuthProvider = AuthProvider.GOOGLE,
)

sealed interface AuthSession {
    data object Guest : AuthSession

    data class Authenticated(
        val user: AuthUser,
        val expiresAtEpochMs: Long,
    ) : AuthSession
}

interface AuthRepository {
    fun currentSession(): AuthSession

    suspend fun signInWithGoogle(): RepositoryResult<AuthSession.Authenticated>

    suspend fun signOut(): RepositoryResult<Unit>
}

class GetAuthSessionUseCase(
    private val repository: AuthRepository,
) {
    operator fun invoke(): AuthSession = repository.currentSession()
}

class SignInWithGoogleUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): RepositoryResult<AuthSession.Authenticated> = repository.signInWithGoogle()
}

class SignOutUseCase(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): RepositoryResult<Unit> = repository.signOut()
}
