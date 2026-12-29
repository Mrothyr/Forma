/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.component.FormaCheckbox
import net.meekorah.forma.component.FormaCheckboxColors
import net.meekorah.forma.component.FormaExpressiveButton
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaFilterChip
import net.meekorah.forma.component.FormaIconButton
import net.meekorah.forma.component.FormaOptionRow
import net.meekorah.forma.component.FormaResetButton
import net.meekorah.forma.component.FormaSegmentedOptionRow
import net.meekorah.forma.component.FormaSliderListItem
import net.meekorah.forma.component.FormaSwitch
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTextField
import net.meekorah.forma.component.FormaTextFieldListItem
import net.meekorah.forma.component.FormaToggleButton
import net.meekorah.forma.component.FormaTonalIconButton
import net.meekorah.forma.component.FormaTooltip
import net.meekorah.forma.component.FormaWavySlider
import net.meekorah.forma.FormaSpacing

private const val LoadingDemoMillis = 1500L

/** Padded row used as the content of one group entry. */
@Composable
internal fun GroupRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(FormaSpacing.horizontalPadding()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
internal fun ButtonsSection() {
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(loading) {
        if (loading) {
            delay(LoadingDemoMillis)
            loading = false
        }
    }

    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaExpressiveButton(onClick = {}, icon = Icons.Outlined.Phone, label = stringResource(R.string.btn_call))
                FormaExpressiveButton(onClick = {}, icon = Icons.Outlined.Email, label = stringResource(R.string.btn_email))
                FormaExpressiveButton(onClick = {}, icon = Icons.Outlined.Share, label = stringResource(R.string.btn_share))
                FormaExpressiveButton(onClick = {}, icon = Icons.Outlined.Edit, label = stringResource(R.string.btn_edit))
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_filled), style = FormaActionButtonStyle.Filled)
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_tonal), style = FormaActionButtonStyle.Tonal)
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_outlined), style = FormaActionButtonStyle.Outlined)
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_text), style = FormaActionButtonStyle.Text)
            }
        }
        item {
            GroupRow {
                FormaActionButton(onClick = {}, text = stringResource(R.string.btn_add), icon = Icons.Outlined.Add)
                FormaActionButton(
                    onClick = {},
                    text = stringResource(R.string.btn_delete),
                    icon = Icons.Outlined.Delete,
                    style = FormaActionButtonStyle.Tonal,
                    destructive = true
                )
                FormaActionButton(
                    onClick = { loading = true },
                    text = stringResource(R.string.btn_save),
                    loading = loading
                )
            }
        }
        item {
            GroupRow {
                FormaResetButton(onClick = {}, text = stringResource(R.string.btn_reset))
            }
        }
    }
}

@Composable
internal fun IconButtonsSection() {
    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaTooltip(text = stringResource(R.string.tooltip_settings)) {
                    FormaIconButton(onClick = {}, icon = Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings))
                }
                FormaIconButton(onClick = {}, icon = Icons.Outlined.Notifications, contentDescription = stringResource(R.string.cd_notifications))
                FormaTonalIconButton(onClick = {}, icon = Icons.Outlined.Favorite, contentDescription = stringResource(R.string.cd_favorite))
                FormaTonalIconButton(onClick = {}, icon = Icons.Outlined.Share, contentDescription = stringResource(R.string.btn_share), enabled = false)
            }
        }
    }
}

@Composable
internal fun ChipsSection() {
    val all = stringResource(R.string.chip_all)
    val labels = listOf(all, stringResource(R.string.chip_favorites), stringResource(R.string.chip_recent))
    var selected by remember { mutableStateOf(all) }
    FormaExpressiveGroup {
        item {
            GroupRow {
                labels.forEach { label ->
                    FormaFilterChip(
                        label = label,
                        selected = selected == label,
                        onClick = { selected = it },
                        isAllFilter = label == all
                    )
                }
            }
        }
    }
}

@Composable
internal fun OptionsSection() {
    var segmented by remember { mutableIntStateOf(0) }
    var option by remember { mutableIntStateOf(1) }
    val options = listOf(
        stringResource(R.string.opt_day) to 0,
        stringResource(R.string.opt_week) to 1,
        stringResource(R.string.opt_month) to 2
    )
    FormaExpressiveGroup {
        item {
            FormaSegmentedOptionRow(
                options = options,
                selectedValue = segmented,
                onValueChange = { segmented = it },
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
        item {
            FormaOptionRow(
                headline = stringResource(R.string.opt_range),
                supporting = stringResource(R.string.opt_range_summary),
                options = options,
                selectedValue = option,
                onValueChange = { option = it },
                leadingIcon = Icons.Outlined.Settings
            )
        }
    }
}

@Composable
internal fun TogglesSection() {
    var starred by remember { mutableStateOf(false) }
    var liked by remember { mutableStateOf(true) }
    var switchOn by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(false) }
    FormaExpressiveGroup {
        item {
            GroupRow {
                FormaToggleButton(
                    checked = starred,
                    onCheckedChange = { starred = it },
                    label = stringResource(R.string.toggle_star),
                    icon = Icons.Outlined.Star
                )
                FormaToggleButton(
                    checked = liked,
                    onCheckedChange = { liked = it },
                    label = stringResource(R.string.toggle_favorite),
                    icon = Icons.Outlined.Favorite
                )
            }
        }
        item {
            GroupRow {
                FormaSwitch(checked = switchOn, onCheckedChange = { switchOn = it })
                FormaSwitch(checked = true, onCheckedChange = null, enabled = false)
                FormaCheckbox(
                    checked = checked,
                    onCheckedChange = { checked = it },
                    colorSet = FormaCheckboxColors(checked = FormaDesign.colors.tertiary)
                )
                FormaCheckbox(checked = true, onCheckedChange = null, enabled = false)
            }
        }
    }
}

@Composable
internal fun TextFieldsSection() {
    var text by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("Alice") }
    FormaExpressiveGroup {
        item {
            FormaTextField(
                value = text,
                onValueChange = { text = it },
                label = stringResource(R.string.tf_label),
                placeholder = stringResource(R.string.tf_placeholder),
                supportingText = stringResource(R.string.tf_supporting),
                leadingIcon = Icons.Outlined.Edit,
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
        item {
            FormaTextField(
                value = "",
                onValueChange = {},
                label = stringResource(R.string.tf_error),
                isError = true,
                supportingText = stringResource(R.string.tf_error_summary),
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
        item {
            FormaTextFieldListItem(
                headline = stringResource(R.string.tf_name),
                supporting = stringResource(R.string.tf_name_summary),
                value = name,
                onValueChange = { name = it },
                leadingIcon = Icons.Outlined.Edit
            )
        }
    }
}

@Composable
internal fun SlidersSection() {
    var volume by remember { mutableFloatStateOf(0.5f) }
    var progress by remember { mutableFloatStateOf(0.4f) }
    var playing by remember { mutableStateOf(true) }
    FormaExpressiveGroup {
        item {
            FormaSliderListItem(
                headline = stringResource(R.string.slider_volume),
                value = volume,
                onValueChange = { volume = it },
                leadingIcon = Icons.Outlined.Notifications
            )
        }
        item {
            FormaSliderListItem(
                headline = stringResource(R.string.slider_percent),
                value = volume,
                onValueChange = { volume = it },
                valueLabel = stringResource(R.string.percent_value, (volume * 100).toInt())
            )
        }
        item {
            FormaWavySlider(
                value = progress,
                onValueChange = { progress = it },
                isPlaying = playing,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FormaSpacing.horizontalPadding(), vertical = 8.dp)
            )
        }
        item {
            GroupRow {
                FormaText(text = stringResource(R.string.slider_playing))
                FormaSwitch(checked = playing, onCheckedChange = { playing = it })
            }
        }
    }
}
