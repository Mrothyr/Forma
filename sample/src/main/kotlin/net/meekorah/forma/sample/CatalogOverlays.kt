/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.component.FormaBottomSheet
import net.meekorah.forma.component.FormaConfirmationDialog
import net.meekorah.forma.component.FormaDatePickerDialog
import net.meekorah.forma.component.FormaDialog
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaDropdownMenu
import net.meekorah.forma.component.FormaDropdownMenuItem
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaFabElevation
import net.meekorah.forma.component.FormaFloatingActionButton
import net.meekorah.forma.component.FormaIcon
import net.meekorah.forma.component.FormaImmersiveOverlay
import net.meekorah.forma.component.FormaNavigationBar
import net.meekorah.forma.component.FormaNavigationBarItem
import net.meekorah.forma.component.FormaNavigationRail
import net.meekorah.forma.component.FormaNavigationRailItem
import net.meekorah.forma.component.FormaNumberPickerDialog
import net.meekorah.forma.component.FormaSelectionDialog
import net.meekorah.forma.component.FormaSnackbarHost
import net.meekorah.forma.component.FormaSnackbarResult
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTimePickerDialog
import net.meekorah.forma.component.rememberFormaSnackbarHostState
import kotlinx.coroutines.launch
import net.meekorah.forma.component.FormaTonalIconButton
import net.meekorah.forma.component.rememberFormaSheetState
import net.meekorah.forma.FormaSpacing

private val RailHeight = 220.dp
private const val InitialDate = "2026-12-29"
private const val InitialTime = "08:30"

@Composable
internal fun DialogsSection() {
    var showInfo by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    var showSelection by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    val colors = listOf(
        stringResource(R.string.color_red),
        stringResource(R.string.color_green),
        stringResource(R.string.color_blue),
        stringResource(R.string.color_purple)
    )

    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaActionButton(onClick = { showInfo = true }, text = stringResource(R.string.dialog_info), style = FormaActionButtonStyle.Text)
                FormaActionButton(onClick = { showConfirmation = true }, text = stringResource(R.string.dialog_confirm), style = FormaActionButtonStyle.Text)
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = { showSelection = true }, text = stringResource(R.string.dialog_selection), style = FormaActionButtonStyle.Text)
                FormaActionButton(onClick = { showSheet = true }, text = stringResource(R.string.dialog_sheet), style = FormaActionButtonStyle.Text)
            }
        }
    }

    if (showInfo) {
        FormaDialog(
            onDismissRequest = { showInfo = false },
            title = stringResource(R.string.dialog_info_title),
            icon = Icons.Outlined.Info,
            confirmAction = FormaDialogAction(label = stringResource(R.string.dialog_ok), onClick = {})
        ) {
            FormaText(text = stringResource(R.string.dialog_info_message), style = FormaDesign.textStyles.bodyMedium)
        }
    }

    if (showConfirmation) {
        FormaConfirmationDialog(
            onDismissRequest = { showConfirmation = false },
            onConfirm = {},
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_message),
            icon = Icons.Outlined.Delete,
            isDestructive = true
        )
    }

    if (showSelection) {
        FormaSelectionDialog(
            onDismissRequest = { showSelection = false },
            title = stringResource(R.string.dialog_choose_color),
            items = colors,
            itemLabel = { it },
            onItemSelected = {}
        )
    }

    if (showSheet) {
        FormaBottomSheet(
            onDismissRequest = { showSheet = false },
            title = stringResource(R.string.sheet_title),
            icon = Icons.Outlined.Settings,
            supportingText = stringResource(R.string.sheet_message),
            state = rememberFormaSheetState(),
            confirmAction = FormaDialogAction(label = stringResource(R.string.dialog_ok), onClick = {}),
            dismissAction = FormaDialogAction(label = stringResource(R.string.action_cancel), onClick = {})
        ) {
            FormaText(text = stringResource(R.string.sheet_content), style = FormaDesign.textStyles.bodyMedium)
        }
    }
}

@Composable
internal fun PickersSection() {
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var showNumber by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf(InitialDate) }
    var time by remember { mutableStateOf(InitialTime) }
    var number by remember { mutableStateOf<String?>(null) }

    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaActionButton(onClick = { showDate = true }, text = stringResource(R.string.picker_date), style = FormaActionButtonStyle.Tonal)
                FormaActionButton(onClick = { showTime = true }, text = stringResource(R.string.picker_time), style = FormaActionButtonStyle.Tonal)
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = { showNumber = true }, text = stringResource(R.string.picker_number), style = FormaActionButtonStyle.Tonal)
            }
        }
        item {
            FormaText(
                text = stringResource(R.string.picker_result, date, time, number ?: "–"),
                style = FormaDesign.textStyles.bodySmall,
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
    }

    FormaDatePickerDialog(
        visible = showDate,
        onDismiss = { showDate = false },
        onDateSelected = { date = it },
        initialDate = date
    )

    FormaTimePickerDialog(
        visible = showTime,
        onDismiss = { showTime = false },
        onTimeSelected = { time = it },
        initialTime = time
    )

    if (showNumber) {
        FormaNumberPickerDialog(
            numbers = listOf("+1 555 0100", "+1 555 0101", "+49 30 123456"),
            onDismissRequest = { showNumber = false },
            onNumberSelected = { number = it }
        )
    }
}

@Composable
internal fun MenusSection() {
    var expanded by remember { mutableStateOf(false) }
    FormaExpressiveGroup {
        item {
            Box(modifier = Modifier.padding(FormaSpacing.horizontalPadding())) {
                FormaActionButton(
                    onClick = { expanded = true },
                    text = stringResource(R.string.menu_open),
                    style = FormaActionButtonStyle.Outlined
                )
                FormaDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    FormaDropdownMenuItem(
                        text = { FormaText(text = stringResource(R.string.btn_edit)) },
                        onClick = { expanded = false },
                        leadingIcon = { FormaIcon(imageVector = Icons.Outlined.Edit, contentDescription = null) }
                    )
                    FormaDropdownMenuItem(
                        text = { FormaText(text = stringResource(R.string.btn_delete)) },
                        onClick = { expanded = false },
                        leadingIcon = { FormaIcon(imageVector = Icons.Outlined.Delete, contentDescription = null) },
                        destructive = true
                    )
                }
            }
        }
    }
}

@Composable
internal fun NavigationSection() {
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf(
        stringResource(R.string.nav_home) to Icons.Outlined.Home,
        stringResource(R.string.nav_search) to Icons.Outlined.Search,
        stringResource(R.string.nav_profile) to Icons.Outlined.Person
    )
    FormaNavigationBar {
        items.forEachIndexed { index, (label, icon) ->
            FormaNavigationBarItem(
                selected = selected == index,
                onClick = { selected = index },
                icon = { FormaIcon(imageVector = icon, contentDescription = null) },
                label = { FormaText(text = label) }
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    FormaNavigationRail(modifier = Modifier.height(RailHeight)) {
        items.forEachIndexed { index, (label, icon) ->
            FormaNavigationRailItem(
                selected = selected == index,
                onClick = { selected = index },
                icon = { FormaIcon(imageVector = icon, contentDescription = null) },
                label = { FormaText(text = label) }
            )
        }
    }
}

@Composable
internal fun FabsSection() {
    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaFloatingActionButton(onClick = {}, fabElevation = FormaFabElevation(default = 8.dp, pressed = 12.dp)) {
                    FormaIcon(imageVector = Icons.Outlined.Add, contentDescription = stringResource(R.string.btn_add))
                }
                FormaFloatingActionButton(onClick = {}, blurEnabled = true) {
                    FormaIcon(imageVector = Icons.Outlined.Star, contentDescription = stringResource(R.string.toggle_star))
                }
            }
        }
    }
}

@Composable
internal fun OverlaySection() {
    FormaImmersiveOverlay(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(FormaSpacing.horizontalPadding()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FormaText(text = stringResource(R.string.overlay_hint), style = FormaDesign.textStyles.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_outlined), style = FormaActionButtonStyle.Outlined)
                FormaTonalIconButton(
                    onClick = {},
                    icon = Icons.Outlined.Notifications,
                    contentDescription = stringResource(R.string.cd_notifications)
                )
            }
        }
    }
}

@Composable
internal fun SnackbarSection() {
    val hostState = rememberFormaSnackbarHostState()
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<FormaSnackbarResult?>(null) }
    val message = stringResource(R.string.snackbar_message)
    val action = stringResource(R.string.snackbar_action)

    FormaExpressiveGroup {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SnackbarDemoHeight)
            ) {
                GroupRow {
                    FormaActionButton(
                        onClick = { scope.launch { result = hostState.showSnackbar(message, actionLabel = action) } },
                        text = stringResource(R.string.snackbar_show),
                        style = FormaActionButtonStyle.Tonal
                    )
                    result?.let { ended ->
                        FormaText(
                            text = stringResource(
                                if (ended == FormaSnackbarResult.ActionPerformed) R.string.snackbar_result_action
                                else R.string.snackbar_result_dismissed
                            ),
                            style = FormaDesign.textStyles.bodySmall,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                FormaSnackbarHost(hostState = hostState, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

private val SnackbarDemoHeight = 160.dp
