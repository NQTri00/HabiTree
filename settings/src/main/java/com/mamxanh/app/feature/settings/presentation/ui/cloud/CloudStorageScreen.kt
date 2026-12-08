package com.mamxanh.app.feature.settings.presentation.ui.cloud

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.app.core.components.design.BioButton
import com.mamxanh.app.core.components.design.BioCard
import com.mamxanh.app.core.components.design.Bt
import com.mamxanh.app.core.components.design.bp
import com.mamxanh.app.core.domain.assets.AssetPackId
import com.mamxanh.app.core.domain.assets.AssetPackKind
import com.mamxanh.app.core.domain.assets.AssetPackState
import com.mamxanh.app.core.domain.auth.AuthSession
import com.mamxanh.app.core.domain.auth.AuthUser
import com.mamxanh.app.core.domain.sync.SyncState
import com.mamxanh.feature.settings.R

private const val BYTES_PER_KIB = 1024L
private const val BYTES_PER_MIB = 1024L * 1024L

@Composable
fun CloudStorageScreen(
    state: CloudStorageState,
    localRevision: Long,
    onAction: (CloudStorageAction) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp14)) {
        CloudAccountCard(state, localRevision, onAction)
        AssetPacksCard(state, onAction)
    }
}

@Composable
private fun CloudAccountCard(
    state: CloudStorageState,
    localRevision: Long,
    onAction: (CloudStorageAction) -> Unit,
) {
    BioCard(Modifier.fillMaxWidth()) {
        Bt(stringResource(R.string.settings_cloud_title), size = AppTypography.SIZE_17, bold = true)
        val accountLabel =
            when (val session = state.session) {
                AuthSession.Guest -> stringResource(R.string.settings_cloud_guest)
                is AuthSession.Authenticated -> stringResource(R.string.settings_cloud_signed_in, session.user.displayName)
            }
        Bt(accountLabel, size = AppTypography.SIZE_12, tint = bp.muted)
        val syncLabel =
            when (val sync = state.syncState) {
                SyncState.Idle -> stringResource(R.string.settings_cloud_sync_idle)
                SyncState.Syncing -> stringResource(R.string.settings_cloud_sync_syncing)
                SyncState.Offline -> stringResource(R.string.settings_cloud_sync_offline)
                is SyncState.Synced -> stringResource(R.string.settings_cloud_sync_synced, sync.syncedRevision)
                is SyncState.Error -> stringResource(R.string.settings_cloud_sync_error, sync.message)
            }
        Bt(syncLabel, size = AppTypography.SIZE_12, tint = bp.muted)
        Spacer(Modifier.height(AppDimensions.Dp12))
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp12)) {
            if (state.session is AuthSession.Guest) {
                BioButton(
                    label = stringResource(R.string.settings_cloud_sign_in_google),
                    onClick = { onAction(CloudStorageAction.SignInWithGoogle) },
                    modifier = Modifier.weight(1f),
                    enabled = !state.busy,
                )
            } else {
                BioButton(
                    label = stringResource(R.string.settings_cloud_sign_out),
                    onClick = { onAction(CloudStorageAction.SignOut) },
                    modifier = Modifier.weight(1f),
                    secondary = true,
                    enabled = !state.busy,
                )
            }
            BioButton(
                label = stringResource(R.string.settings_cloud_sync_now),
                onClick = { onAction(CloudStorageAction.TriggerSync(localRevision)) },
                modifier = Modifier.weight(1f),
                secondary = true,
                enabled = !state.busy,
            )
        }
    }
}

@Composable
private fun AssetPacksCard(
    state: CloudStorageState,
    onAction: (CloudStorageAction) -> Unit,
) {
    BioCard(Modifier.fillMaxWidth()) {
        Bt(stringResource(R.string.settings_cloud_assets_title), size = AppTypography.SIZE_17, bold = true)
        Bt(
            stringResource(R.string.settings_cloud_assets_cache, formatBytes(state.cachedBytes)),
            size = AppTypography.SIZE_12,
            tint = bp.muted,
        )
        Spacer(Modifier.height(AppDimensions.Dp12))
        Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp10)) {
            state.packs.forEach { pack ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Bt(pack.id.value, size = AppTypography.SIZE_14, bold = true)
                        Bt(
                            "${packStatusLabel(pack.state)} · ${formatBytes(pack.sizeBytes)}",
                            size = AppTypography.SIZE_12,
                            tint = bp.muted,
                        )
                    }
                    when (pack.state) {
                        AssetPackState.Bundled -> Unit
                        AssetPackState.NotDownloaded, is AssetPackState.Failed ->
                            BioButton(
                                label = stringResource(R.string.settings_cloud_pack_download),
                                onClick = { onAction(CloudStorageAction.DownloadPack(pack.id)) },
                                secondary = true,
                                enabled = !state.busy,
                            )

                        is AssetPackState.Downloading ->
                            Bt("${pack.state.progressPercent}%", size = AppTypography.SIZE_12, tint = bp.muted)

                        is AssetPackState.Downloaded ->
                            BioButton(
                                label = stringResource(R.string.settings_cloud_pack_clear),
                                onClick = { onAction(CloudStorageAction.EvictPack(pack.id)) },
                                secondary = true,
                                enabled = !state.busy,
                            )
                    }
                }
            }
        }
    }
}

@Composable
private fun packStatusLabel(state: AssetPackState): String =
    when (state) {
        AssetPackState.Bundled -> stringResource(R.string.settings_cloud_pack_bundled)
        AssetPackState.NotDownloaded -> stringResource(R.string.settings_cloud_pack_not_downloaded)
        is AssetPackState.Downloading -> stringResource(R.string.settings_cloud_pack_downloading, state.progressPercent)
        is AssetPackState.Downloaded -> stringResource(R.string.settings_cloud_pack_downloaded)
        is AssetPackState.Failed -> stringResource(R.string.settings_cloud_pack_failed)
    }

private fun formatBytes(bytes: Long): String =
    when {
        bytes >= BYTES_PER_MIB -> "${bytes / BYTES_PER_MIB} MB"
        bytes >= BYTES_PER_KIB -> "${bytes / BYTES_PER_KIB} KB"
        else -> "$bytes B"
    }

@Preview(showBackground = true)
@Composable
private fun CloudStorageScreenPreview() {
    CloudStorageScreen(
        state =
            CloudStorageState(
                packs =
                    listOf(
                        AssetPackRow(
                            id = AssetPackId("starter-core"),
                            kind = AssetPackKind.STARTER_CORE,
                            sizeBytes = 4_200_000L,
                            bundled = true,
                            state = AssetPackState.Bundled,
                        ),
                        AssetPackRow(
                            id = AssetPackId("species-sakura-growth"),
                            kind = AssetPackKind.GROWTH_ANIMATION,
                            sizeBytes = 12_500_000L,
                            bundled = false,
                            state = AssetPackState.NotDownloaded,
                        ),
                    ),
            ),
        localRevision = 1L,
        onAction = {},
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CloudStorageScreenAuthenticatedDarkPreview() {
    CloudStorageScreen(
        state =
            CloudStorageState(
                session = AuthSession.Authenticated(AuthUser("u1", "Tri", "tri@example.test"), 999_999L),
                syncState = SyncState.Synced(123_456L, 12L),
                cachedBytes = 12_500_000L,
                packs =
                    listOf(
                        AssetPackRow(
                            id = AssetPackId("species-sakura-growth"),
                            kind = AssetPackKind.GROWTH_ANIMATION,
                            sizeBytes = 12_500_000L,
                            bundled = false,
                            state = AssetPackState.Downloaded("/cache/sakura", "abc", 12_500_000L),
                        ),
                    ),
            ),
        localRevision = 12L,
        onAction = {},
    )
}
