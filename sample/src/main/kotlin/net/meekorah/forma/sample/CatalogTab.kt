/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.meekorah.forma.component.FormaAvatar
import net.meekorah.forma.component.FormaConfirmationDialog
import net.meekorah.forma.component.FormaDialog
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaEmptyState
import net.meekorah.forma.component.FormaExpressiveButton
import net.meekorah.forma.component.FormaExpressiveCard
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaFilterChip
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaLoadingIndicatorView
import net.meekorah.forma.component.FormaSectionHeader
import net.meekorah.forma.component.FormaSelectListItem
import net.meekorah.forma.component.FormaSelectionDialog
import net.meekorah.forma.component.FormaSliderListItem
import net.meekorah.forma.component.FormaSwitchListItem
import net.meekorah.forma.component.FormaToggleButton

@Composable
fun CatalogTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        // ── Buttons ──────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Buttons", icon = Icons.Outlined.Star) }
        item { ButtonsSection() }

        // ── Filter Chips ─────────────────────────────────────────────
        item { FormaSectionHeader(title = "Filter Chips") }
        item { FilterChipsSection() }

        // ── Toggle Buttons ───────────────────────────────────────────
        item { FormaSectionHeader(title = "Toggle Buttons") }
        item { ToggleButtonsSection() }

        // ── List Items ───────────────────────────────────────────────
        item { FormaSectionHeader(title = "List Items", icon = Icons.Outlined.Person) }
        item { ListItemsSection() }

        // ── Avatars ──────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Avatars") }
        item { AvatarsSection() }

        // ── Cards ────────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Cards") }
        item { CardsSection() }

        // ── Dialogs ──────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Dialogs") }
        item { DialogsSection() }

        // ── Empty State ──────────────────────────────────────────────
        item { FormaSectionHeader(title = "Empty State") }
        item {
            FormaExpressiveGroup {
                item {
                    FormaEmptyState(
                        icon = Icons.Outlined.Search,
                        title = "No results found",
                        message = "Try adjusting your search or filters."
                    )
                }
            }
        }

        // ── Slider ───────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Slider") }
        item { SliderSection() }

        // ── Loading ──────────────────────────────────────────────────
        item { FormaSectionHeader(title = "Loading Indicator") }
        item {
            FormaExpressiveGroup {
                item {
                    FormaLoadingIndicatorView()
                }
            }
        }

        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun ButtonsSection() {
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormaExpressiveButton(
                    onClick = {},
                    icon = Icons.Outlined.Phone,
                    label = "Call"
                )
                FormaExpressiveButton(
                    onClick = {},
                    icon = Icons.Outlined.Email,
                    label = "Email"
                )
                FormaExpressiveButton(
                    onClick = {},
                    icon = Icons.Outlined.Share,
                    label = "Share"
                )
                FormaExpressiveButton(
                    onClick = {},
                    icon = Icons.Outlined.Edit,
                    label = "Edit"
                )
            }
        }
    }
}

@Composable
private fun FilterChipsSection() {
    var selected by remember { mutableStateOf("All") }
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Favorites", "Recent").forEach { label ->
                    FormaFilterChip(
                        label = label,
                        selected = selected == label,
                        onClick = { selected = it },
                        isAllFilter = label == "All"
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleButtonsSection() {
    var starred by remember { mutableStateOf(false) }
    var liked by remember { mutableStateOf(true) }
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormaToggleButton(
                    checked = starred,
                    onCheckedChange = { starred = it },
                    label = "Star",
                    icon = Icons.Outlined.Star
                )
                FormaToggleButton(
                    checked = liked,
                    onCheckedChange = { liked = it },
                    label = "Favorite",
                    icon = Icons.Outlined.Favorite
                )
            }
        }
    }
}

@Composable
private fun ListItemsSection() {
    var notificationsOn by remember { mutableStateOf(true) }
    var selectedRingtone by remember { mutableIntStateOf(0) }
    val ringtoneOptions = listOf("Default" to 0, "Chime" to 1, "Bell" to 2)

    FormaExpressiveGroup {
        item {
            FormaListItem(
                headline = "Alice Johnson",
                supporting = "+1 (555) 123-4567",
                avatarName = "Alice Johnson",
                leadingIcon = null,
                onClick = {}
            )
        }
        item {
            FormaListItem(
                headline = "Bob Smith",
                supporting = "bob@example.com",
                avatarName = "Bob Smith",
                onClick = {}
            )
        }
        item {
            FormaSwitchListItem(
                headline = "Notifications",
                supporting = "Enable push notifications",
                leadingIcon = Icons.Outlined.Notifications,
                checked = notificationsOn,
                onCheckedChange = { notificationsOn = it }
            )
        }
        item {
            FormaSelectListItem(
                headline = "Ringtone",
                supporting = ringtoneOptions.firstOrNull { it.second == selectedRingtone }?.first.orEmpty(),
                leadingIcon = Icons.Outlined.Notifications,
                options = ringtoneOptions,
                selectedValue = selectedRingtone,
                onValueChange = { selectedRingtone = it }
            )
        }
    }
}

@Composable
private fun AvatarsSection() {
    val names = listOf("Alice", "Bob", "Charlie", "Diana", "Eve")
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                names.forEach { name ->
                    FormaAvatar(name = name)
                }
            }
        }
    }
}

@Composable
private fun CardsSection() {
    FormaExpressiveCard(title = "Contact Info", icon = Icons.Outlined.Person) {
        FormaListItem(
            headline = "Phone",
            supporting = "+1 (555) 987-6543",
            leadingIcon = Icons.Outlined.Phone,
            onClick = {}
        )
        FormaListItem(
            headline = "Email",
            supporting = "user@example.com",
            leadingIcon = Icons.Outlined.Email,
            onClick = {}
        )
    }
    Spacer(Modifier.height(8.dp))
    FormaExpressiveCard(title = "Settings", icon = Icons.Outlined.Settings) {
        FormaListItem(
            headline = "About",
            supporting = "Version info and licenses",
            leadingIcon = Icons.Outlined.Info,
            onClick = {}
        )
    }
}

@Composable
private fun DialogsSection() {
    var showDialog by remember { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    var showSelection by remember { mutableStateOf(false) }

    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = { showDialog = true }) {
                    Text("Info Dialog")
                }
                TextButton(onClick = { showConfirmation = true }) {
                    Text("Confirm")
                }
                TextButton(onClick = { showSelection = true }) {
                    Text("Selection")
                }
            }
        }
    }

    if (showDialog) {
        FormaDialog(
            onDismissRequest = { showDialog = false },
            title = "Information",
            icon = Icons.Outlined.Info,
            confirmAction = FormaDialogAction(
                label = "OK",
                onClick = { showDialog = false }
            )
        ) {
            Text(
                "This is a Forma dialog showcasing the design system.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (showConfirmation) {
        FormaConfirmationDialog(
            onDismissRequest = { showConfirmation = false },
            onConfirm = { showConfirmation = false },
            title = "Delete contact?",
            message = "This action cannot be undone.",
            icon = Icons.Outlined.Delete,
            isDestructive = true
        )
    }

    if (showSelection) {
        FormaSelectionDialog(
            onDismissRequest = { showSelection = false },
            title = "Choose color",
            items = listOf("Red", "Green", "Blue", "Purple"),
            itemLabel = { it },
            onItemSelected = { showSelection = false }
        )
    }
}

@Composable
private fun SliderSection() {
    var sliderValue by remember { mutableFloatStateOf(0.5f) }
    FormaExpressiveGroup {
        item {
            FormaSliderListItem(
                headline = "Volume",
                value = sliderValue,
                onValueChange = { sliderValue = it },
                leadingIcon = Icons.Outlined.Notifications,
                valueLabel = "${(sliderValue * 100).toInt()}%"
            )
        }
    }
}
