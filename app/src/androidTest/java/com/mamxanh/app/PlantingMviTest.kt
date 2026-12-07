package com.mamxanh.app

import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mamxanh.app.feature.garden.domain.model.Garden
import com.mamxanh.app.feature.garden.domain.model.GardenPlot
import com.mamxanh.app.feature.garden.domain.usecase.GardenActionResult
import com.mamxanh.app.feature.garden.domain.usecase.GardenRepository
import com.mamxanh.app.feature.garden.presentation.ui.garden.PlantingAction
import com.mamxanh.app.feature.garden.presentation.ui.garden.PlantingViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlantingMviTest {
    @Test
    fun staleSeedCallbacksCannotEditOrSubmitTheCurrentDraft() {
        val submission = CompletableDeferred<Triple<String, String, Int?>>()
        val repository =
            object : GardenRepository {
                override fun loadGarden() =
                    Garden(
                        inventory = mapOf("succulent" to 1, "cactus" to 1),
                        plots = listOf(GardenPlot(1, true), GardenPlot(2, true)),
                    )

                override fun plant(
                    speciesId: String,
                    name: String,
                    plotId: Int?,
                ): Boolean {
                    submission.complete(Triple(speciesId, name, plotId))
                    return true
                }

                override fun waterAll(key: String): GardenActionResult = error("Unexpected watering command")

                override fun synchronizeCollection() = error("Unexpected collection synchronization")

                override fun unlockPlot(plotId: Int): Boolean = error("Unexpected unlock command")
            }
        val model = PlantingViewModel(repository, SavedStateHandle())
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync { model.dispatch(PlantingAction.Open("succulent", 1)) }
        runBlocking { withTimeout(5_000) { model.state.first { it.seed == "succulent" && !it.loading } } }
        instrumentation.runOnMainSync { model.dispatch(PlantingAction.Open("cactus", 2)) }
        runBlocking { withTimeout(5_000) { model.state.first { it.seed == "cactus" && !it.loading } } }
        instrumentation.runOnMainSync {
            model.dispatch(PlantingAction.SetName("cactus", "Current draft"))
            model.dispatch(PlantingAction.SetName("succulent", "Stale draft"))
            model.dispatch(PlantingAction.SelectPlot("succulent", 1))
            model.dispatch(PlantingAction.Plant("succulent"))
            assertFalse(model.state.value.busy)
            assertEquals("Current draft", model.state.value.name)
            assertEquals(2, model.state.value.plotId)
            model.dispatch(PlantingAction.Plant("cactus"))
        }
        assertEquals(Triple("cactus", "Current draft", 2), runBlocking { withTimeout(5_000) { submission.await() } })
    }
}
