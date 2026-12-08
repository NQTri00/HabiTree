package com.mamxanh.app.core.data.auth

import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.core.domain.auth.AuthRepository
import com.mamxanh.app.core.domain.auth.AuthSession

interface GoogleAuthPort {
    suspend fun signIn(): RepositoryResult<AuthSession.Authenticated>

    suspend fun signOut(): RepositoryResult<Unit>
}

class OfflineFirstAuthRepository(
    private val googleAuthPort: GoogleAuthPort? = null,
    private val onGuestUpgraded: (suspend (AuthSession.Authenticated) -> Unit)? = null,
) : AuthRepository {
    private var session: AuthSession = AuthSession.Guest

    override fun currentSession(): AuthSession = session

    override suspend fun signInWithGoogle(): RepositoryResult<AuthSession.Authenticated> {
        val port =
            googleAuthPort
                ?: return RepositoryResult.Error("Google Sign-In is not configured in offline mode.")
        val wasGuest = session is AuthSession.Guest
        return when (val result = port.signIn()) {
            is RepositoryResult.Error -> result
            is RepositoryResult.Success -> {
                session = result.value
                if (wasGuest) {
                    onGuestUpgraded?.invoke(result.value)
                }
                result
            }
        }
    }

    override suspend fun signOut(): RepositoryResult<Unit> {
        googleAuthPort?.signOut()
        session = AuthSession.Guest
        return RepositoryResult.Success(Unit)
    }
}
