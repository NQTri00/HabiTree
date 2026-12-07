package com.mamxanh.app.presentation.bio

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.*
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.app.feature.garden.domain.model.GardenWatering
import com.mamxanh.app.feature.garden.presentation.ui.garden.BioUnlockPlotBody
import com.mamxanh.app.feature.garden.presentation.ui.garden.BioWaterAllBody
import com.mamxanh.app.feature.settings.presentation.BackupImportSummary
import com.mamxanh.app.feature.settings.presentation.ui.settings.BioSettingsConfirmationBody
import com.mamxanh.app.feature.settings.presentation.ui.settings.SettingsConfirmation
import com.mamxanh.app.feature.tasks.presentation.ui.confirmation.BioTaskConfirmationBody
import com.mamxanh.app.feature.tasks.presentation.ui.confirmation.TaskConfirmation
import com.mamxanh.app.feature.tree.domain.repository.TreeCareReceipt
import com.mamxanh.app.feature.tree.presentation.ui.detail.BioDispositionBody
import com.mamxanh.app.feature.tree.presentation.ui.detail.BioFertilizerHelpBody
import org.json.JSONObject

@Composable
internal fun BioModalMessages(
    type: String,
    world: BioWorld,
    ui: BioController,
    tree: JSONObject?,
    dismiss: () -> Unit,
    requestPermission: (() -> Unit)? = null,
    openPermissionSettings: (() -> Unit)? = null,
    importSummary: BackupImportSummary? = null,
    dispositionName: String? = null,
    saleQuote: TreeCareReceipt? = null,
    watering: GardenWatering? = null,
    unlockCost: Int? = null,
    unlockCoins: Int = world.coins,
) {
    when (type) {
        "water-all" -> {
            val counts =
                watering ?: if (!world.native) {
                    GardenWatering(
                        eligible = world.trees.count { !it.b("watered") && it.s("state") != "dead" },
                        active = world.trees.count { it.b("watered") },
                        dead = world.trees.count { it.s("state") == "dead" },
                    )
                } else {
                    null
                }
            if (counts != null) BioWaterAllBody(counts)
        }
        "unlock" -> {
            val cost = unlockCost ?: if (!world.native) 400 + (world.state.i("unlocked", 5) - 5).coerceAtLeast(0) * 200 else null
            if (cost != null) BioUnlockPlotBody(cost, unlockCoins)
        }
        "fertilizer-help" -> BioFertilizerHelpBody()
        "remove", "sell" -> {
            if (world.native && (dispositionName == null || type == "sell" && saleQuote == null)) return
            val name = dispositionName ?: tree?.s("name").orEmpty()
            val sale =
                if (type == "sell") {
                    saleQuote?.nominal ?: world.species(tree?.s("species") ?: "succulent").i("sale")
                } else {
                    null
                }
            val granted = saleQuote?.granted ?: sale?.let { minOf(it, (50 - world.state.i("earned")).coerceAtLeast(0)) } ?: 0
            BioDispositionBody(name, sale, granted)
        }
        "archive", "discard", "ticket", "adjust", "focus-end" ->
            TaskConfirmation.entries.firstOrNull { it.dialogId == type }?.let { BioTaskConfirmationBody(it) }
        "permission", "permission-choice", "permission-settings", "clear", "clear-final", "recover", "confirm-import" ->
            SettingsConfirmation.entries.firstOrNull { it.dialogId == type }?.let { confirmation ->
                BioSettingsConfirmationBody(
                    confirmation,
                    dismiss,
                    requestPermission,
                    openPermissionSettings,
                    if (world.native) importSummary else ui.preview.settingsRequests.backupImport,
                )
            }
        "license" -> {
            val context = LocalContext.current
            val license =
                remember {
                    context.resources
                        .openRawResource(com.mamxanh.app.R.raw.apache_license)
                        .bufferedReader()
                        .use {
                            it.readText()
                        }.replace("\r\n", "\n")
                        .trimEnd('\n')
                        // Permit the same line break as the browser while keeping the bundled license intact.
                        .replace("LICENSE-2.0", "LICENSE-\u200B2.0")
                }
            Bt(license, size = AppTypography.SIZE_13, line = AppTypography.LINE_HEIGHT_21_45)
        }
    }
}

@Preview(name = "Focus warning content", widthDp = 335, showBackground = true)
@Composable
private fun BioModalMessagesPreview() {
    val world = rememberBioPreviewWorld()
    BioTheme(world, "1") {
        Column {
            BioModalMessages("focus-end", world, remember { BioController("focus") }, null, {})
        }
    }
}
