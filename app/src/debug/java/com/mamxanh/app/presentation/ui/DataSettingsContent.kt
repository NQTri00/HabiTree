package com.mamxanh.app.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.BuildConfig
import com.mamxanh.app.R
import com.mamxanh.app.core.components.Deep
import com.mamxanh.app.core.components.Green
import com.mamxanh.app.core.components.MamXanhPreviewTheme
import com.mamxanh.app.core.components.Muted
import com.mamxanh.app.core.components.components.*
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.shared.data.sql.*
import com.mamxanh.shared.localization.AppText
import com.mamxanh.shared.localization.TextKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.mamxanh.core.ui.R as CopyR

@Composable
internal fun DataSettingsContent(
    bytes: Long,
    safety: Boolean,
    busy: Boolean,
    message: String,
    pending: GameBackup?,
    confirmation: Int,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onRecover: () -> Unit,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showLicense by remember { mutableStateOf(false) }
    var license by remember { mutableStateOf("") }
    LaunchedEffect(showLicense) {
        if (showLicense && license.isEmpty()) {
            license =
                withContext(Dispatchers.IO) {
                    context.resources
                        .openRawResource(R.raw.apache_license)
                        .bufferedReader()
                        .use { it.readText() }
                }
        }
    }
    MintBackdrop(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onBack, enabled = !busy) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        stringResource(CopyR.string.data_back),
                        Modifier.size(AppDimensions.Dp18),
                        tint = Green,
                    )
                }
                Text(stringResource(CopyR.string.data_title), fontSize = AppTypography.Sp14, fontWeight = FontWeight.Bold, color = Deep)
            }
            val scroll = rememberScrollState()
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .mintScrollEdges(scroll.canScrollBackward, scroll.canScrollForward)
                    .verticalScroll(scroll)
                    .padding(horizontal = AppDimensions.Dp24, vertical = AppDimensions.Dp12),
                verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12),
            ) {
                if (busy)LinearProgressIndicator(Modifier.fillMaxWidth())
                if (message.isNotBlank())Text(message, color = Green, fontSize = AppTypography.Sp13, lineHeight = AppTypography.Sp19)
                if (confirmation > 0) {
                    DataPanel {
                        Label(if (confirmation >= 3)CopyR.string.data_clear else CopyR.string.data_replace)
                        Copy(
                            if (confirmation >=
                                3
                            ) {
                                CopyR.string.data_clear_warning
                            } else if (confirmation ==
                                2
                            ) {
                                CopyR.string.data_safety_note
                            } else {
                                CopyR.string.data_replace_warning
                            },
                        )
                        pending?.let { backup ->
                            Text(
                                stringResource(
                                    CopyR.string.data_counts,
                                    backup.count("tasks"),
                                    backup.count("trees"),
                                    backup.count("occurrences"),
                                ),
                                fontSize = AppTypography.Sp11,
                                color = Deep,
                            )
                            Text(
                                stringResource(
                                    CopyR.string.data_created,
                                    java.text
                                        .SimpleDateFormat(
                                            "dd/MM/yyyy HH:mm",
                                            java.util.Locale.getDefault(),
                                        ).format(java.util.Date(backup.createdAt)),
                                    backup.appVersion,
                                ),
                                fontSize = AppTypography.Sp10,
                                color = Muted,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
                            Action(
                                if (confirmation ==
                                    4
                                ) {
                                    CopyR.string.data_clear_again
                                } else {
                                    CopyR.string.data_confirm
                                },
                                onConfirm,
                                !busy,
                                Modifier.weight(1f),
                                true,
                            )
                            Action(CopyR.string.data_cancel, onCancel, !busy, Modifier.weight(1f))
                        }
                    }
                }
                DataPanel {
                    Label(CopyR.string.data_backup)
                    Text(stringResource(CopyR.string.data_size, (bytes / 1024).toString()), fontSize = AppTypography.Sp10, color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
                        Action(CopyR.string.data_export, onExport, !busy, Modifier.weight(1f), primary = true)
                        Action(CopyR.string.data_import, onImport, !busy, Modifier.weight(1f))
                    }
                    GardenExpandableSection(AppText.text(TextKey.CopyQuyenRiengTuCuaBanSaoF03d3e)) { Copy(CopyR.string.data_warning) }
                }
                if (safety)Action(CopyR.string.data_recover, onRecover, !busy)
                Action(CopyR.string.data_clear, onClear, !busy)
                GardenExpandableSection(stringResource(CopyR.string.data_about)) {
                    Copy(CopyR.string.data_privacy)
                    Copy(CopyR.string.data_policy)
                    Copy(CopyR.string.data_accessibility)
                    Text(
                        stringResource(CopyR.string.data_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, GameSchema.VERSION),
                        fontSize = AppTypography.Sp10,
                        color = Muted,
                    )
                    Text(
                        AppText.text(TextKey.LegalTechnologyCredits),
                        fontSize = AppTypography.Sp12,
                        lineHeight = AppTypography.Sp17,
                        color = Muted,
                    )
                    Action(CopyR.string.data_licenses, { showLicense = !showLicense }, !busy)
                    if (showLicense)Text(license, fontSize = AppTypography.Sp12, lineHeight = AppTypography.Sp17, color = Deep)
                }
                GardenExpandableSection(AppText.text(TextKey.CopyChanDoan906791)) {
                    Copy(CopyR.string.data_diagnostics_note)
                    Action(CopyR.string.data_diagnostics, onDiagnostics, !busy)
                }
            }
        }
    }
}

@Composable private fun DataPanel(content: @Composable ColumnScope.() -> Unit) {
    GardenBotanicalFrame(Modifier.fillMaxWidth(), contentPadding = PaddingValues(AppDimensions.Dp18), cornerSize = AppDimensions.Dp22) {
        Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp12), content = content)
    }
}

@Composable private fun Label(id: Int) {
    Text(stringResource(id), fontSize = AppTypography.Sp15, lineHeight = AppTypography.Sp21, color = Deep, fontWeight = FontWeight.Bold)
}

@Composable private fun Copy(id: Int) {
    Text(stringResource(id), fontSize = AppTypography.Sp13, lineHeight = AppTypography.Sp19, color = Muted)
}

@Composable private fun Action(
    id: Int,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    Box(modifier.heightIn(min = AppDimensions.Dp48), contentAlignment = Alignment.Center) {
        MintDialogAction(
            stringResource(id),
            onClick,
            Modifier.fillMaxWidth(),
            primary = primary,
            enabled = enabled,
            destructive =
                id == CopyR.string.data_clear,
        )
    }
}

@Preview(
    name = "Data settings · full document",
    locale = "vi",
    widthDp = 360,
    heightDp = 1000,
    device = "spec:width=360dp,height=1000dp,dpi=160",
)
@Composable
fun DataSettingsPreview() {
    MamXanhPreviewTheme { DataSettingsContent(24000, true, false, "", null, 0, {}, {}, {}, {}, {}, {}, {}, {}) }
}

@Preview(
    name = "Restore confirmation · large text",
    locale = "vi",
    widthDp = 320,
    heightDp = 1500,
    fontScale = 1.3f,
    device = "spec:width=320dp,height=1500dp,dpi=160",
)
@Composable
fun DataRestorePreview() {
    MamXanhPreviewTheme {
        DataSettingsContent(24000, true, false, "", GameBackup(7, "0.1.0", 1794486579000, emptyList()), 1, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
