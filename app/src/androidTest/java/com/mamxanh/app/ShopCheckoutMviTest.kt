package com.mamxanh.app

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mamxanh.app.core.domain.RepositoryResult
import com.mamxanh.app.feature.shop.domain.model.ShopWallet
import com.mamxanh.app.feature.shop.domain.repository.PlantCheckoutReceipt
import com.mamxanh.app.feature.shop.domain.repository.ShopRepository
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopAction
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopEvent
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopPendingAction
import com.mamxanh.app.feature.shop.presentation.ui.shop.ShopViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ShopCheckoutMviTest {
    @Test
    fun checkoutUsesOnlyTheActiveProductAndQuantity() {
        val submitted = CompletableDeferred<Pair<String, Int>>()
        val repository =
            object : ShopRepository {
                override fun loadWallet() = ShopWallet(coins = 1_000, inventory = emptyMap())

                override fun dailyEarnings(): List<Int> = emptyList()

                override fun purchase(
                    id: String,
                    quantity: Int,
                    key: String,
                ): RepositoryResult<String> {
                    submitted.complete(id to quantity)
                    return RepositoryResult.Success("purchased")
                }

                override fun equipCan(id: String): RepositoryResult<String> = error("Unexpected equip")

                override fun purchaseAndEquip(
                    id: String,
                    quantity: Int,
                    key: String,
                ): RepositoryResult<String> = error("Unexpected purchase and equip")

                override fun purchaseAndPlant(
                    id: String,
                    quantity: Int,
                    preferredPlot: Int?,
                    key: String,
                ): RepositoryResult<PlantCheckoutReceipt> = error("Unexpected purchase and plant")
            }
        val model = ShopViewModel(repository, SavedStateHandle())
        runBlocking { withTimeout(5_000) { model.state.first { !it.isLoading } } }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            model.dispatch(ShopAction.SelectTab("care"))
            model.dispatch(ShopAction.SelectProduct("succulent", sourceTab = "seeds", accessoryTarget = null))
            model.dispatch(ShopAction.SelectProduct("can_copper", sourceTab = "care", accessoryTarget = null))
        }
        val product = runBlocking { withTimeout(5_000) { model.events.first { it is ShopEvent.ShowProduct } } }
        assertEquals(ShopEvent.ShowProduct("can_copper", sourceTab = "care", accessoryTarget = null), product)

        instrumentation.runOnMainSync {
            model.dispatch(ShopAction.OpenPurchase("succulent"))
            model.dispatch(ShopAction.SetQuantity("succulent", 7))
            model.dispatch(ShopAction.OpenPurchase("cactus"))
            model.dispatch(ShopAction.SetQuantity("cactus", 3))
            model.dispatch(ShopAction.SetQuantity("succulent", 9))
            model.dispatch(ShopAction.ConfirmCheckout("succulent", ShopPendingAction.Buy))
            assertEquals(3, model.state.value.quantity)
            assertFalse(model.state.value.isPurchasing)
            model.dispatch(ShopAction.ConfirmCheckout("cactus", ShopPendingAction.Buy))
        }
        assertEquals("cactus" to 3, runBlocking { withTimeout(5_000) { submitted.await() } })
    }
}
