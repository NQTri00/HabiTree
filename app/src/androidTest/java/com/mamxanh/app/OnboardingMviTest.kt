package com.mamxanh.app

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.feature.home.domain.repository.OnboardingRepository
import com.mamxanh.app.feature.home.domain.repository.OnboardingRequest
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingAction
import com.mamxanh.app.feature.home.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingMviTest {
    @Test
    fun restoredDraftSkipsOnceAndClearsTheSavedOperationOnAcknowledgement() {
        val saved = SavedStateHandle()
        val requests = mutableListOf<OnboardingRequest>()
        val submitted = CompletableDeferred<OnboardingRequest>()
        val repository =
            object : OnboardingRepository {
                override fun isComplete() = false

                override fun finish(request: OnboardingRequest): RepositoryResult<String> {
                    synchronized(requests) { requests.add(request) }
                    submitted.complete(request)
                    return RepositoryResult.Success("done")
                }
            }
        val original = OnboardingViewModel(repository, saved)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            original.dispatch(OnboardingAction.Next)
            original.dispatch(OnboardingAction.Choose(1, "cactus"))
            original.dispatch(OnboardingAction.Remind(true))
        }

        val restored = OnboardingViewModel(repository, saved)
        assertEquals(1, restored.state.value.step)
        assertEquals("cactus", restored.state.value.seed)
        assertTrue(restored.state.value.reminders)
        instrumentation.runOnMainSync {
            restored.dispatch(OnboardingAction.Skip)
            restored.dispatch(OnboardingAction.Skip)
        }
        val (request, completed) =
            runBlocking {
                withTimeout(5_000) { submitted.await() to restored.state.first { it.completed } }
            }
        assertEquals("done", completed.completionMessage)
        assertTrue(request.skip)
        assertEquals("cactus", request.seed)
        assertTrue(request.reminders)
        assertEquals(1, synchronized(requests) { requests.size })
        assertEquals(request.operationKey, saved.get<String>("operationKey"))
        instrumentation.runOnMainSync { restored.acknowledgeCompletion() }
        assertFalse(saved.contains("operationKey"))
        assertEquals(0, restored.state.value.step)
    }

    @Test
    fun recoveredCommittedSubmissionFinishesWithoutWritingAgain() {
        val saved = SavedStateHandle(mapOf("operationKey" to "committed", "step" to 4))
        val repository =
            object : OnboardingRepository {
                override fun isComplete() = true

                override fun finish(request: OnboardingRequest): RepositoryResult<String> =
                    error("Committed onboarding must never submit again")
            }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        lateinit var restored: OnboardingViewModel
        instrumentation.runOnMainSync { restored = OnboardingViewModel(repository, saved) }
        val completed = runBlocking { withTimeout(5_000) { restored.state.first { it.completed } } }
        assertEquals("", completed.completionMessage)
        assertTrue(restored.state.value.completed)
        instrumentation.runOnMainSync { restored.acknowledgeCompletion() }
        assertFalse(saved.contains("operationKey"))
    }

    @Test
    fun recoveredUncommittedSubmissionKeepsTheOriginalRetryKey() {
        val key = "interrupted"
        val saved = SavedStateHandle(mapOf("operationKey" to key, "step" to 4))
        val submitted = CompletableDeferred<OnboardingRequest>()
        val repository =
            object : OnboardingRepository {
                override fun isComplete() = false

                override fun finish(request: OnboardingRequest): RepositoryResult<String> {
                    submitted.complete(request)
                    return RepositoryResult.Success("done")
                }
            }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        lateinit var restored: OnboardingViewModel
        instrumentation.runOnMainSync { restored = OnboardingViewModel(repository, saved) }
        runBlocking { withTimeout(5_000) { restored.state.first { !it.submitting } } }
        assertFalse(restored.state.value.completed)
        instrumentation.runOnMainSync { restored.dispatch(OnboardingAction.Next) }
        assertEquals(key, runBlocking { withTimeout(5_000) { submitted.await().operationKey } })
    }
}
