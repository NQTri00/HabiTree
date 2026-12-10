package com.mamxanh.app.core.components.design

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mamxanh.app.core.components.design.AppDimensions
import com.mamxanh.app.core.components.design.AppIcons
import com.mamxanh.app.core.components.design.AppTypography
import com.mamxanh.core.ui.R
import com.mamxanh.shared.localization.AppText
import java.util.Calendar
import java.util.Locale

@Composable private fun BioPickerField(
    label: String,
    shown: String,
    placeholder: String,
    icon: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val visibleValue = shown.ifBlank { placeholder }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp7)) {
        if (label.isNotBlank())Bt(label, size = AppTypography.SIZE_12)
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(
                    min = AppDimensions.Dp48,
                ).background(
                    bp.surface,
                    RoundedCornerShape(AppDimensions.Dp12),
                ).border(
                    AppDimensions.Dp1,
                    bp.control,
                    RoundedCornerShape(AppDimensions.Dp12),
                ).clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) {
                    if (label.isNotBlank()) contentDescription = label
                    stateDescription = visibleValue
                }.padding(AppDimensions.Dp12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Bt(
                visibleValue,
                Modifier.weight(1f),
                size = AppTypography.SIZE_14,
                tint = if (shown.isBlank())bp.muted else bp.ink,
            )
            Bi(icon, size = AppIcons.SIZE_15, tint = bp.ink)
        }
    }
}

@Composable fun BioDateField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    futureOnly: Boolean = false,
) {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    val iso = remember { bioIsoDateFormat() }
    val display = remember(AppText.language) { bioDateFormat() }
    val shown = remember(value, AppText.language) { runCatching { display.format(iso.parse(value)!!) }.getOrDefault(value) }
    val clearLabel = stringResource(R.string.copy_xoa_57435a)
    BioPickerField(label, shown, stringResource(R.string.copy_chon_ngay_d724ec), "calendar", modifier) {
        if (!inspection) {
            val calendar = Calendar.getInstance()
            runCatching { calendar.time = iso.parse(value)!! }
            val picker =
                DatePickerDialog(
                    context,
                    { _, year, month, day -> onChange(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)) },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH),
                )
            if (futureOnly) {
                val tomorrow =
                    Calendar.getInstance().apply {
                        add(Calendar.DATE, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                picker.datePicker.minDate =
                    tomorrow.timeInMillis
            }
            if (!futureOnly)picker.setButton(android.content.DialogInterface.BUTTON_NEUTRAL, clearLabel) { _, _ -> onChange("") }
            picker.show()
        }
    }
}

@Composable fun BioTimeField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val inspection = LocalInspectionMode.current
    var open by remember { mutableStateOf(false) }
    val hour = value.substringBefore(':').toIntOrNull()?.coerceIn(0, 23) ?: 9
    val minute = value.substringAfter(':', "0").toIntOrNull()?.coerceIn(0, 59) ?: 0
    val shown = if (value.isBlank()) "" else String.format(Locale.US, "%02d:%02d", hour, minute)
    val defaultTitle = stringResource(R.string.copy_chon_gio_b73bd9)
    BioPickerField(label, shown, defaultTitle, "clock", modifier) {
        if (!inspection) open = true
    }
    if (open) {
        BioTimePickerDialog(
            title = label.ifBlank { defaultTitle },
            initialHour = hour,
            initialMinute = minute,
            onClear = {
                open = false
                onChange("")
            },
            onDismiss = { open = false },
            onConfirm = { h, m ->
                open = false
                onChange(String.format(Locale.US, "%02d:%02d", h, m))
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BioTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = true)
    val shape = bioShape(AppRadii.VALUE_26)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = AppDimensions.Dp20)
                .clip(shape)
                .background(bp.bg, shape)
                .border(AppDimensions.Dp1, AppColors.White.copy(alpha = AppOpacity.VALUE_75), shape)
                .padding(AppDimensions.Dp20),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp14),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
            ) {
                Bt(title, Modifier.weight(1f), size = AppTypography.SIZE_17, bold = true)
                BioIconButton("close", onDismiss, iconSize = AppIcons.SIZE_18)
            }
            TimePicker(
                state = state,
                colors =
                    TimePickerDefaults.colors(
                        clockDialColor = bp.soft,
                        clockDialSelectedContentColor = AppColors.White,
                        clockDialUnselectedContentColor = bp.ink,
                        selectorColor = bp.deep,
                        containerColor = bp.bg,
                        periodSelectorBorderColor = bp.line,
                        periodSelectorSelectedContainerColor = bp.accent,
                        periodSelectorUnselectedContainerColor = bp.surface,
                        periodSelectorSelectedContentColor = bp.deep,
                        periodSelectorUnselectedContentColor = bp.muted,
                        timeSelectorSelectedContainerColor = bp.accent,
                        timeSelectorUnselectedContainerColor = bp.surface,
                        timeSelectorSelectedContentColor = bp.deep,
                        timeSelectorUnselectedContentColor = bp.ink,
                    ),
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppDimensions.Dp8),
            ) {
                BioTextAction(stringResource(R.string.copy_xoa_57435a), onClear)
                Spacer(Modifier.weight(1f))
                BioButton(stringResource(R.string.copy_huy_74fcd3), onDismiss, secondary = true)
                BioButton(stringResource(R.string.copy_xac_nhan_1503b0), { onConfirm(state.hour, state.minute) })
            }
        }
    }
}

@Preview(name = "Date field", widthDp = 335, showBackground = true)
@Composable
private fun BioDateFieldPreview() {
    Column {
        BioDateField(label = "Start date", value = "2026-11-20", onChange = {})
        BioDateField(label = "End date", value = "", onChange = {})
    }
}

@Preview(name = "Time field", widthDp = 280, fontScale = 1.5f, showBackground = true)
@Composable
private fun BioTimeFieldPreview() {
    BioTimeField(label = "Quiet hours begin", value = "22:00", onChange = {})
}
