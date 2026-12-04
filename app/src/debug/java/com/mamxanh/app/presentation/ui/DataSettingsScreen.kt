package com.mamxanh.app.presentation.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mamxanh.app.BuildConfig
import com.mamxanh.app.data.BackupService
import com.mamxanh.shared.data.GameStorage
import com.mamxanh.shared.data.sql.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.mamxanh.core.ui.R as CopyR

@Composable
fun DataSettingsScreen(
    storage: GameStorage,
    onBack: () -> Unit,
    onReplaced: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val service = remember(context, storage) { BackupService(context.applicationContext, storage, BuildConfig.VERSION_NAME) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = busy) {}
    var pending by remember { mutableStateOf<GameBackup?>(null) }
    var confirmation by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("") }
    var bytes by remember { mutableLongStateOf(0) }
    var safety by remember { mutableStateOf(false) }
    val success = stringResource(CopyR.string.data_success)
    val error = stringResource(CopyR.string.data_error)

    fun run(
        action: () -> Unit,
        replace: Boolean = false,
    ) {
        if (busy)return
        busy = true
        message = ""
        scope.launch {
            try {
                val restored =
                    withContext(Dispatchers.IO) {
                        action()
                        if (replace)storage.backup(BuildConfig.VERSION_NAME, System.currentTimeMillis()) else null
                    }
                pending = null
                confirmation = 0
                message = success
                if (restored !=
                    null
                ) {
                    message +=
                        "\n" +
                        context.getString(
                            CopyR.string.data_counts,
                            restored.count("tasks"),
                            restored.count("trees"),
                            restored.count("occurrences"),
                        )
                }
                if (replace)onReplaced()
            } catch (_: Exception) {
                message = error
            } finally {
                val info = withContext(Dispatchers.IO) { service.sizeBytes() to service.hasSafety() }
                bytes = info.first
                safety = info.second
                busy = false
            }
        }
    }
    LaunchedEffect(service) {
        val info = withContext(Dispatchers.IO) { service.sizeBytes() to service.hasSafety() }
        bytes = info.first
        safety =
            info.second
    }
    val export =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            if (uri !=
                null
            ) {
                run({ service.export(uri) })
            }
        }
    val diagnostics =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri !=
                null
            ) {
                run({ service.diagnostics(uri) })
            }
        }
    val import =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null && !busy) {
                busy = true
                message = ""
                scope.launch {
                    try {
                        pending = withContext(Dispatchers.IO) { service.inspect(uri) }
                        confirmation = 1
                    } catch (
                        _: Exception,
                    ) {
                        message = error
                    } finally {
                        busy = false
                    }
                }
            }
        }
    DataSettingsContent(
        bytes,
        safety,
        busy,
        message,
        pending,
        confirmation,
        onBack = onBack,
        onExport = { export.launch("MamXanh-${System.currentTimeMillis()}.mamxanh") },
        onImport = { import.launch(arrayOf("application/octet-stream", "text/plain", "application/zip")) },
        onRecover = { confirmation = 2 },
        onClear = { confirmation = 3 },
        onConfirm = {
            when (confirmation) {
                1 -> pending?.let { backup -> run({ service.restore(backup) }, true) }
                2 -> run({ service.recover() }, true)
                3 -> confirmation = 4
                4 -> run({ service.clear() }, true)
            }
        },
        onCancel = {
            pending = null
            confirmation = 0
        },
        onDiagnostics = { diagnostics.launch("MamXanh-diagnostics.txt") },
        modifier = modifier,
    )
}
