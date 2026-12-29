/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import net.meekorah.forma.FormaAvatarStyle
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.component.FormaAlphabetSideBar
import net.meekorah.forma.component.FormaAvatar
import net.meekorah.forma.component.FormaCircularProgressIndicator
import net.meekorah.forma.component.FormaContainedLoadingIndicatorView
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaEmptyState
import net.meekorah.forma.component.FormaExpressiveCard
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaLinearProgressIndicator
import net.meekorah.forma.component.FormaListItem
import net.meekorah.forma.component.FormaLoadingIndicatorView
import net.meekorah.forma.component.FormaPullToRefreshBox
import net.meekorah.forma.component.FormaSelectListItem
import net.meekorah.forma.component.FormaSwipeAction
import net.meekorah.forma.component.FormaSwipeToActionBox
import net.meekorah.forma.component.FormaSwipeToDismissBox
import net.meekorah.forma.component.FormaSwitchListItem
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.rememberColumnDragDropState
import net.meekorah.forma.shape.formaAvatarShape
import net.meekorah.forma.FormaSpacing

private val DemoNames = listOf("Alice Johnson", "Bob Smith", "Charlie Brown", "Diana Prince", "Eve Adams", "Frank Miller")
private const val ShapeCookie9 = 20
private const val DismissCount = 3
private val AvatarSize = 56.dp

@Composable
internal fun ListItemsSection() {
    var notificationsOn by remember { mutableStateOf(true) }
    var selectedRingtone by remember { mutableIntStateOf(0) }
    val ringtoneOptions = listOf(
        stringResource(R.string.ringtone_default) to 0,
        stringResource(R.string.ringtone_chime) to 1,
        stringResource(R.string.ringtone_bell) to 2
    )

    FormaExpressiveGroup {
        item {
            FormaListItem(
                headline = DemoNames[0],
                supporting = "+1 (555) 123-4567",
                avatarName = DemoNames[0],
                badgeIcon = Icons.Outlined.Star,
                onClick = {}
            )
        }
        item {
            FormaListItem(
                headline = DemoNames[1],
                supporting = "bob@example.com",
                supporting2 = stringResource(R.string.item_meta),
                avatarName = DemoNames[1],
                onClick = {}
            )
        }
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.item_notifications),
                supporting = stringResource(R.string.item_notifications_summary),
                leadingIcon = Icons.Outlined.Notifications,
                checked = notificationsOn,
                onCheckedChange = { notificationsOn = it }
            )
        }
        item {
            FormaSelectListItem(
                headline = stringResource(R.string.item_ringtone),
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
internal fun DisabledItemsSection() {
    FormaExpressiveGroup {
        item {
            FormaListItem(
                headline = stringResource(R.string.item_disabled),
                supporting = stringResource(R.string.item_disabled_summary),
                leadingIcon = Icons.Outlined.Info,
                enabled = false,
                onClick = {}
            )
        }
        item {
            FormaSwitchListItem(
                headline = stringResource(R.string.item_disabled_switch),
                checked = true,
                onCheckedChange = {},
                enabled = false
            )
        }
    }
}

@Composable
internal fun AvatarsSection() {
    val gradientStyle = FormaAvatarStyle(
        showPicture = true,
        showFirstLetter = true,
        colorful = true,
        gradient = true,
        shape = formaAvatarShape(ShapeCookie9)
    )
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(FormaSpacing.horizontalPadding()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DemoNames.take(4).forEach { name -> FormaAvatar(name = name, modifier = Modifier.size(AvatarSize)) }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(FormaSpacing.horizontalPadding()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DemoNames.take(2).forEach { name ->
                    FormaAvatar(name = name, modifier = Modifier.size(AvatarSize), style = gradientStyle)
                }
                FormaAvatar(
                    name = DemoNames[2],
                    modifier = Modifier.size(AvatarSize),
                    badgeIcon = Icons.Outlined.Star,
                    onClick = {},
                    morphOnPress = true
                )
                FormaAvatar(name = "", icon = Icons.Outlined.Person, modifier = Modifier.size(AvatarSize))
            }
        }
    }
}

@Composable
internal fun GroupsSection() {
    FormaExpressiveGroup(title = stringResource(R.string.group_title), icon = Icons.Outlined.Settings) {
        item { FormaListItem(headline = stringResource(R.string.group_first), onClick = {}) }
        item { FormaListItem(headline = stringResource(R.string.group_second), onClick = {}) }
        item { FormaListItem(headline = stringResource(R.string.group_third), onClick = {}) }
    }
}

@Composable
internal fun CardsSection() {
    FormaExpressiveCard(title = stringResource(R.string.card_contact), icon = Icons.Outlined.Person) {
        FormaListItem(
            headline = stringResource(R.string.card_phone),
            supporting = "+1 (555) 987-6543",
            leadingIcon = Icons.Outlined.Phone,
            onClick = {}
        )
        FormaListItem(
            headline = stringResource(R.string.card_email),
            supporting = "user@example.com",
            leadingIcon = Icons.Outlined.Email,
            onClick = {}
        )
    }
    Spacer(Modifier.height(8.dp))
    FormaExpressiveCard(title = stringResource(R.string.card_settings), icon = Icons.Outlined.Settings) {
        FormaListItem(
            headline = stringResource(R.string.card_about),
            supporting = stringResource(R.string.card_about_summary),
            leadingIcon = Icons.Outlined.Info,
            onClick = {}
        )
    }
}

@Composable
internal fun SwipeSection() {
    var lastAction by remember { mutableStateOf<Int?>(null) }
    val scheme = FormaDesign.colors
    FormaExpressiveGroup {
        item {
            FormaSwipeToActionBox(
                swipeRightAction = FormaSwipeAction(
                    icon = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.swipe_delete),
                    containerColor = scheme.errorContainer,
                    contentColor = scheme.onErrorContainer
                ),
                swipeLeftAction = FormaSwipeAction(
                    icon = Icons.Outlined.Archive,
                    contentDescription = stringResource(R.string.swipe_archive),
                    containerColor = scheme.tertiaryContainer,
                    contentColor = scheme.onTertiaryContainer
                ),
                onSwipeRight = { lastAction = R.string.swipe_delete },
                onSwipeLeft = { lastAction = R.string.swipe_archive }
            ) {
                FormaListItem(
                    headline = DemoNames[3],
                    supporting = stringResource(R.string.swipe_hint),
                    avatarName = DemoNames[3]
                )
            }
        }
        item {
            FormaText(
                text = stringResource(R.string.swipe_last, lastAction?.let { stringResource(it) } ?: "–"),
                style = FormaDesign.textStyles.bodySmall,
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
    }
}

@Composable
internal fun DismissSection() {
    val names = remember { mutableStateListOf(*DemoNames.take(DismissCount).toTypedArray()) }
    val scheme = FormaDesign.colors
    FormaExpressiveGroup {
        names.forEach { name ->
            item(key = name) {
                FormaSwipeToDismissBox(
                    onDismiss = { names.remove(name) },
                    startToEndAction = FormaSwipeAction(
                        icon = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.swipe_delete),
                        containerColor = scheme.errorContainer,
                        contentColor = scheme.onErrorContainer
                    ),
                    endToStartAction = FormaSwipeAction(
                        icon = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.swipe_delete),
                        containerColor = scheme.errorContainer,
                        contentColor = scheme.onErrorContainer
                    )
                ) {
                    FormaListItem(
                        headline = name,
                        avatarName = name,
                        containerColor = scheme.surfaceContainerLow
                    )
                }
            }
        }
        item {
            GroupRow {
                FormaActionButton(
                    onClick = {
                        names.clear()
                        names.addAll(DemoNames.take(DismissCount))
                    },
                    text = stringResource(R.string.dismiss_restore),
                    style = FormaActionButtonStyle.Text
                )
            }
        }
    }
}

@Composable
internal fun ReorderSection() {
    val names = remember { mutableStateListOf(*DemoNames.toTypedArray()) }
    val listState = rememberLazyListState()
    val dragState = rememberColumnDragDropState(listState) { from, to -> names.add(to, names.removeAt(from)) }
    LaunchedEffect(dragState) {
        for (delta in dragState.scrollChannel) listState.scrollBy(delta)
    }

    FormaExpressiveGroup {
        item {
            Column {
                FormaText(
                    text = stringResource(R.string.reorder_hint),
                    style = FormaDesign.textStyles.bodySmall,
                    modifier = Modifier.padding(FormaSpacing.horizontalPadding())
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .height(240.dp)
                        .pointerInput(dragState) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { dragState.onDragStart(it) },
                                onDrag = { change, offset ->
                                    change.consume()
                                    dragState.onDrag(offset)
                                },
                                onDragEnd = { dragState.onDragInterrupted() },
                                onDragCancel = { dragState.onDragInterrupted() }
                            )
                        }
                ) {
                    itemsIndexed(names, key = { _, name -> name }) { index, name ->
                        val dragging = dragState.draggingItemIndex == index
                        FormaListItem(
                            headline = name,
                            selected = dragging,
                            modifier = if (dragging) {
                                Modifier.graphicsLayer { translationY = dragState.draggingItemOffset.y }
                            } else {
                                Modifier
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AlphabetSection() {
    val alphabet = remember { ('A'..'H').toList() }
    var selected by remember { mutableStateOf<Char?>(null) }
    FormaExpressiveGroup {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(FormaSpacing.horizontalPadding()),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FormaText(text = stringResource(R.string.alphabet_selected, selected?.toString() ?: "–"))
                FormaAlphabetSideBar(
                    alphabet = alphabet,
                    selectedChar = selected,
                    onLetterSelected = { selected = it },
                    onDragEnd = {}
                )
            }
        }
    }
}

@Composable
internal fun EmptyStateSection() {
    FormaExpressiveGroup {
        item {
            FormaEmptyState(
                icon = Icons.Outlined.Search,
                title = stringResource(R.string.empty_title),
                message = stringResource(R.string.empty_message),
                action = FormaDialogAction(label = stringResource(R.string.empty_action), onClick = {})
            )
        }
    }
}

@Composable
internal fun LoadingSection() {
    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaLoadingIndicatorView()
                FormaContainedLoadingIndicatorView()
                FormaCircularProgressIndicator()
                FormaCircularProgressIndicator(progress = { LoadingProgress })
            }
        }
        item {
            Column(
                modifier = Modifier.padding(FormaSpacing.horizontalPadding()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormaLinearProgressIndicator()
                FormaLinearProgressIndicator(progress = { LoadingProgress })
            }
        }
    }
}

private const val LoadingProgress = 0.6f

@Composable
internal fun RefreshSection() {
    var refreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(RefreshDemoMillis)
            refreshing = false
        }
    }
    FormaExpressiveGroup {
        item {
            FormaPullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = { refreshing = true },
                modifier = Modifier.height(RefreshHeight)
            ) {
                LazyColumn {
                    items(DemoNames) { name -> FormaListItem(headline = name, avatarName = name) }
                }
            }
        }
    }
}

private const val RefreshDemoMillis = 1500L
private val RefreshHeight = 240.dp
