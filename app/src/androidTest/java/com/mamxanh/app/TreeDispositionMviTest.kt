package com.mamxanh.app

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.feature.tree.domain.repository.TreeCareReceipt
import com.mamxanh.app.feature.tree.domain.repository.TreeRepository
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeAction
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeEvent
import com.mamxanh.app.feature.tree.presentation.ui.detail.TreeViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TreeDispositionMviTest {
    @Test
    fun disposalRequiresTheActiveTreeAndOperation() {
        val submitted = CompletableDeferred<Triple<Long, Boolean, String>>()
        val repository =
            object : TreeRepository {
                override fun water(treeId: Long) = error("Unexpected watering")

                override fun applyFertilizer(
                    treeId: Long,
                    tier: String,
                ) = error("Unexpected fertilizing")

                override fun saleQuote(treeId: Long) = RepositoryResult.Success(TreeCareReceipt("sale quoted", 180, 26))

                override fun dispose(
                    treeId: Long,
                    sell: Boolean,
                    key: String,
                ): RepositoryResult<TreeCareReceipt> {
                    submitted.complete(Triple(treeId, sell, key))
                    return RepositoryResult.Success(TreeCareReceipt("sold"))
                }

                override fun decorate(
                    treeId: Long,
                    decoration: String,
                ) = error("Unexpected decoration")

                override fun buyAccessory(
                    sku: String,
                    purchaseKey: String,
                ) = error("Unexpected accessory purchase")

                override fun equipAccessory(
                    sku: String,
                    treeId: Long?,
                    purchaseKey: String,
                ) = error("Unexpected equip")

                override fun unequipAccessory(treeId: Long) = error("Unexpected unequip")
            }
        val model = TreeViewModel(repository, SavedStateHandle()) { null }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            model.dispatch(TreeAction.Dispose(1, sell = true))
            assertFalse(model.state.value.isLoading)
            model.dispatch(TreeAction.AskDisposition(2, sell = true, openDialog = false))
        }
        val pending = runBlocking { withTimeout(5_000) { model.state.first { it.quote != null && !it.isLoading } } }
        instrumentation.runOnMainSync {
            model.dispatch(TreeAction.DismissDisposition(1, sell = true))
            model.dispatch(TreeAction.DismissDisposition(2, sell = false))
            assertEquals(pending, model.state.value)
            model.dispatch(TreeAction.Dispose(1, sell = true))
            assertFalse(model.state.value.isLoading)
            model.dispatch(TreeAction.Dispose(2, sell = false))
            assertFalse(model.state.value.isLoading)
            model.dispatch(TreeAction.Dispose(2, sell = true))
        }
        assertEquals(Triple(2L, true, pending.actionKey), runBlocking { withTimeout(5_000) { submitted.await() } })
        assertEquals(TreeEvent.Disposed(2L, "sold"), runBlocking { withTimeout(5_000) { model.events.first() } })
    }
}
