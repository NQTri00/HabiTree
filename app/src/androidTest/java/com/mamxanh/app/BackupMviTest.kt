package com.mamxanh.app

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mamxanh.app.feature.settings.domain.repository.BackupMetadata
import com.mamxanh.app.feature.settings.domain.repository.BackupMetadataRepository
import com.mamxanh.app.feature.settings.domain.repository.BackupOperations
import com.mamxanh.app.feature.settings.domain.repository.InspectedBackup
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupAction
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupEvent
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupOperation
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupScreenAction
import com.mamxanh.app.feature.settings.presentation.ui.backup.BackupViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupMviTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val files = TestBackupOperations()
    private var metadata = BackupMetadata(4 * 1024, false)

    private fun model(saved: SavedStateHandle = SavedStateHandle()) = BackupViewModel(saved, BackupMetadataRepository { metadata }, files)

    private fun BackupViewModel.nextEvent() = runBlocking { withTimeout(5_000) { events.first() } }

    @Test
    fun metadataLoadsThroughTheBackupModelAndRefreshesAfterAnOperation() {
        val model = model()
        instrumentation.runOnMainSync { model.dispatch(BackupAction.RefreshMetadata) }
        runBlocking { withTimeout(5_000) { model.state.first { it.display.sizeKiB == 4 } } }
        instrumentation.runOnMainSync {
            metadata = BackupMetadata(8 * 1024, true)
            model.dispatch(BackupAction.Confirm(BackupOperation.Clear))
        }
        assertEquals(BackupEvent.Completed(BackupOperation.Clear, true), model.nextEvent())
        val refreshed = runBlocking { withTimeout(5_000) { model.state.first { it.display.sizeKiB == 8 } } }
        assertTrue(refreshed.display.hasSafetyCopy)
    }

    @Test
    fun restoredPickerAcceptsItsDocumentAndIgnoresUnrelatedResults() {
        val saved = SavedStateHandle()
        val original = model(saved)
        val export = BackupOperation.Export
        val diagnostics = BackupOperation.Diagnostics
        instrumentation.runOnMainSync {
            original.dispatch(BackupAction.Screen(BackupScreenAction.Export))
            original.dispatch(BackupAction.Screen(BackupScreenAction.Diagnostics))
        }
        assertEquals(BackupEvent.OpenDocument(export), original.nextEvent())

        val restored = model(saved)
        instrumentation.runOnMainSync {
            restored.dispatch(BackupAction.DocumentReceived(diagnostics, "unrelated"))
        }
        assertEquals(export, restored.state.value.pending)
        assertTrue(restored.state.value.awaitingDocument)

        instrumentation.runOnMainSync {
            restored.dispatch(BackupAction.DocumentReceived(export, "backup"))
            restored.dispatch(BackupAction.DocumentReceived(export, "duplicate"))
        }
        assertTrue(restored.state.value.working)
        assertEquals(listOf("backup"), files.exports)
        assertNull(model(saved).state.value.pending)
        files.exportComplete.complete(Unit)
        assertEquals(BackupEvent.Completed(export, true), restored.nextEvent())
        assertFalse(restored.state.value.working)

        instrumentation.runOnMainSync {
            restored.dispatch(BackupAction.Screen(BackupScreenAction.Import))
            restored.dispatch(BackupAction.Cancelled)
            restored.dispatch(BackupAction.DocumentReceived(BackupOperation.Import, "stale-document"))
        }
        assertNull(restored.state.value.pending)
        assertNull(restored.state.value.importSummary)
        assertNull(model(saved).state.value.pending)
    }

    @Test
    fun inspectedImportStaysWithViewModelAndCanBeRetriedAfterRestoreFailure() {
        val model = model()
        instrumentation.runOnMainSync { model.dispatch(BackupAction.Screen(BackupScreenAction.Import)) }
        assertEquals(BackupEvent.OpenDocument(BackupOperation.Import), model.nextEvent())
        instrumentation.runOnMainSync {
            model.dispatch(BackupAction.DocumentReceived(BackupOperation.Import, "backup"))
        }
        val inspected = runBlocking { withTimeout(5_000) { model.state.first { it.importSummary != null } } }
        assertEquals(
            "3",
            inspected.importSummary?.trees,
        )
        instrumentation.runOnMainSync { model.dispatch(BackupAction.Screen(BackupScreenAction.Import)) }
        assertNull(model.state.value.pending)
        assertEquals(inspected.importSummary, model.state.value.importSummary)
        instrumentation.runOnMainSync { model.dispatch(BackupAction.Confirm(BackupOperation.Restore)) }
        assertEquals(BackupEvent.Completed(BackupOperation.Restore, false), model.nextEvent())
        assertEquals(BackupOperation.Restore, model.state.value.failedConfirmation)
        assertEquals(
            "3",
            model.state.value.importSummary
                ?.trees,
        )
        instrumentation.runOnMainSync { model.dispatch(BackupAction.Confirm(BackupOperation.Restore)) }
        assertEquals(BackupEvent.Completed(BackupOperation.Restore, true), model.nextEvent())
        assertEquals(null, model.state.value.failedConfirmation)
        assertEquals(2, files.restoreAttempts)
        assertNull(model.state.value.importSummary)
    }

    private class TestBackupOperations : BackupOperations {
        val exports = mutableListOf<String>()
        val exportComplete = CompletableDeferred<Unit>()
        var restoreAttempts = 0

        override suspend fun export(document: String) {
            exports += document
            exportComplete.await()
        }

        override suspend fun diagnostics(document: String) = Unit

        override suspend fun clear() = Unit

        override suspend fun recover() = Unit

        override suspend fun inspect(document: String): InspectedBackup =
            object : InspectedBackup {
                override val tasks = 2
                override val trees = 3
                override val occurrences = 4
                override val createdAt = 0L
                override val schema = 7

                override suspend fun restore() {
                    restoreAttempts++
                    check(restoreAttempts > 1)
                }
            }
    }
}
