/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import android.text.format.DateFormat
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import net.meekorah.forma.components.R

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Self-contained time-picker dialog that accepts and returns the time as a `HH:mm` string (24-hour
 * format, independent of how the picker is displayed).
 *
 * @param visible Whether the dialog is shown.
 * @param onDismiss Called when the dialog is dismissed, with or without selection.
 * @param onTimeSelected Called with the selected time as `HH:mm`.
 * @param initialTime Initial time as `HH:mm`, or `null` (or an unparsable value) for the current local time.
 * @param is24Hour Whether the picker uses the 24-hour clock; follows the system setting by default.
 * @param confirmText Label of the confirm button.
 * @param dismissText Label of the dismiss button.
 */
@Composable
fun FormaTimePickerDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onTimeSelected: (String) -> Unit,
    initialTime: String? = null,
    is24Hour: Boolean = DateFormat.is24HourFormat(LocalContext.current),
    confirmText: String = stringResource(R.string.forma_ok),
    dismissText: String = stringResource(R.string.forma_cancel)
) {
    if (!visible) return

    val initial = remember(initialTime) { parseTimeOrNow(initialTime) }
    val timeState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = is24Hour
    )

    FormaDialog(
        onDismissRequest = onDismiss,
        confirmAction = FormaDialogAction(
            label = confirmText,
            onClick = { onTimeSelected(LocalTime.of(timeState.hour, timeState.minute).format(TimeFormat)) }
        ),
        dismissAction = FormaDialogAction(label = dismissText, onClick = {}),
        showCloseButton = false
    ) {
        TimePicker(state = timeState)
    }
}

private fun parseTimeOrNow(value: String?): LocalTime {
    if (value.isNullOrBlank()) return LocalTime.now()
    return try {
        LocalTime.parse(value, TimeFormat)
    } catch (_: DateTimeParseException) {
        LocalTime.now() // unparsable initialTime: fall back to now, as documented
    }
}
