/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.sample

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaFontFamilyIds
import net.meekorah.forma.FormaSpacing
import net.meekorah.forma.LocalCallColors
import net.meekorah.forma.component.FormaActionButton
import net.meekorah.forma.component.FormaActionButtonStyle
import net.meekorah.forma.component.FormaDialog
import net.meekorah.forma.component.FormaDialogAction
import net.meekorah.forma.component.FormaExpressiveGroup
import net.meekorah.forma.component.FormaIconButton
import net.meekorah.forma.component.FormaSectionHeader
import net.meekorah.forma.component.FormaSurface
import net.meekorah.forma.component.FormaText
import net.meekorah.forma.component.FormaTonalIconButton
import net.meekorah.forma.typography.formaFontFamilyFromId

private val TouchTargetSize = 48.dp
private const val FontSampleText = "Hamburgefonstiv 0123 gjpqy"

/**
 * Checks that cannot be verified by an automated test: each entry shows the real component and says what to look for.
 * Opened from the catalog; meant to be walked through by hand on a device.
 */
internal fun LazyListScope.checksItems() {
    item { CheckIntro() }

    item { FormaSectionHeader(title = stringResource(R.string.check_font_title)) }
    item { FontCheck() }

    item { FormaSectionHeader(title = stringResource(R.string.check_call_title)) }
    item { CallColorsCheck() }

    item { FormaSectionHeader(title = stringResource(R.string.check_blur_title)) }
    item { BlurCheck() }

    item { FormaSectionHeader(title = stringResource(R.string.check_touch_title)) }
    item { TouchTargetCheck() }

    item { FormaSectionHeader(title = stringResource(R.string.check_talkback_title)) }
    item { TalkBackCheck() }
}

/** One line telling what to look for. */
@Composable
private fun Expectation(text: String) {
    FormaText(
        text = stringResource(R.string.check_expect, text),
        style = FormaDesign.textStyles.bodySmall,
        color = FormaDesign.colors.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FormaSpacing.horizontalPadding(), vertical = 4.dp)
    )
}

@Composable
private fun CheckIntro() {
    FormaText(
        text = stringResource(R.string.check_intro),
        style = FormaDesign.textStyles.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FormaSpacing.horizontalPadding())
    )
}

/** The Samsung One UI font next to the plain sans-serif and Roboto, to compare by eye. */
@Composable
private fun FontCheck() {
    val fonts = listOf(
        R.string.check_font_default to FontFamily.SansSerif,
        R.string.check_font_roboto to formaFontFamilyFromId(FormaFontFamilyIds.ROBOTO),
        R.string.check_font_samsung to formaFontFamilyFromId(FormaFontFamilyIds.SAMSUNG_ONE)
    )
    FormaExpressiveGroup {
        fonts.forEach { (label, family) ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(FormaSpacing.horizontalPadding()),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FormaText(text = stringResource(label), style = FormaDesign.textStyles.labelMedium)
                    FormaText(text = FontSampleText, fontFamily = family, style = FormaDesign.textStyles.bodyLarge)
                }
            }
        }
    }
    Expectation(stringResource(R.string.check_font_expect))
}

/** The answer, decline and hold colors with their content colors. Switch Light/Dark in the Theme tab to compare. */
@Composable
private fun CallColorsCheck() {
    val calls = LocalCallColors.current
    val swatches = listOf(
        Triple(R.string.check_call_answer, calls.answer, calls.onAnswer),
        Triple(R.string.check_call_decline, calls.decline, calls.onDecline),
        Triple(R.string.check_call_hold, calls.hold, calls.onHold),
        Triple(R.string.check_call_answer_container, calls.answerContainer, calls.onAnswerContainer),
        Triple(R.string.check_call_decline_container, calls.declineContainer, calls.onDeclineContainer),
        Triple(R.string.check_call_hold_container, calls.holdContainer, calls.onHoldContainer)
    )
    FormaExpressiveGroup {
        swatches.chunked(3).forEach { row ->
            item {
                GroupRow {
                    row.forEach { (label, container, content) ->
                        FormaSurface(color = container, contentColor = content, modifier = Modifier.weight(1f)) {
                            FormaText(
                                text = stringResource(label),
                                style = FormaDesign.textStyles.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    Expectation(stringResource(R.string.check_call_expect))
}

/** A dialog with `blurEnabled`; the blur must go away again when it closes. */
@Composable
private fun BlurCheck() {
    var show by remember { mutableStateOf(false) }
    // The system can switch window blur off (power saving, developer option, vendor setting): then no app gets a blur.
    val context = LocalContext.current
    val systemAllowsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        context.getSystemService(WindowManager::class.java)?.isCrossWindowBlurEnabled == true
    FormaExpressiveGroup {
        item {
            FormaText(
                text = stringResource(
                    R.string.check_blur_status,
                    Build.VERSION.SDK_INT,
                    stringResource(if (systemAllowsBlur) R.string.check_yes else R.string.check_no)
                ),
                style = FormaDesign.textStyles.bodyMedium,
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
        item {
            GroupRow {
                FormaActionButton(
                    onClick = { show = true },
                    text = stringResource(R.string.check_blur_open),
                    style = FormaActionButtonStyle.Tonal
                )
            }
        }
    }
    Expectation(stringResource(R.string.check_blur_expect))
    if (show) {
        FormaDialog(
            onDismissRequest = { show = false },
            title = stringResource(R.string.check_blur_dialog_title),
            icon = Icons.Outlined.Info,
            blurEnabled = true,
            confirmAction = FormaDialogAction(label = stringResource(R.string.dialog_ok), onClick = {})
        ) {
            FormaText(text = stringResource(R.string.check_blur_dialog_message), style = FormaDesign.textStyles.bodyMedium)
        }
    }
}

/** Icon buttons inside a 48 dp outline: the outline is the size the touch area must have. */
@Composable
private fun TouchTargetCheck() {
    var taps by remember { mutableIntStateOf(0) }
    val outline = FormaDesign.colors.outline
    val frame = Modifier
        .size(TouchTargetSize)
        .border(1.dp, outline)
    FormaExpressiveGroup {
        item {
            GroupRow {
                Box(frame, contentAlignment = Alignment.Center) {
                    FormaIconButton(onClick = { taps++ }, icon = Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings))
                }
                Box(frame, contentAlignment = Alignment.Center) {
                    FormaIconButton(onClick = { taps++ }, icon = Icons.Outlined.Notifications, contentDescription = stringResource(R.string.cd_notifications))
                }
                Box(frame, contentAlignment = Alignment.Center) {
                    FormaTonalIconButton(onClick = { taps++ }, icon = Icons.Outlined.Favorite, contentDescription = stringResource(R.string.cd_favorite))
                }
            }
        }
        item {
            FormaText(
                text = stringResource(R.string.check_touch_taps, taps),
                style = FormaDesign.textStyles.bodyMedium,
                modifier = Modifier.padding(FormaSpacing.horizontalPadding())
            )
        }
    }
    Expectation(stringResource(R.string.check_touch_expect))
}

/** The controls whose semantics changed, each with the announcement and actions TalkBack should give. */
@Composable
private fun TalkBackCheck() {
    FormaText(
        text = stringResource(R.string.check_talkback_intro),
        style = FormaDesign.textStyles.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FormaSpacing.horizontalPadding())
    )
    FormaText(text = stringResource(R.string.cat_swipe), style = FormaDesign.textStyles.titleSmall, modifier = Modifier.padding(horizontal = FormaSpacing.horizontalPadding(), vertical = 4.dp))
    SwipeSection()
    Expectation(stringResource(R.string.check_talkback_swipe))
    FormaText(text = stringResource(R.string.cat_sliders), style = FormaDesign.textStyles.titleSmall, modifier = Modifier.padding(horizontal = FormaSpacing.horizontalPadding(), vertical = 4.dp))
    SlidersSection()
    Expectation(stringResource(R.string.check_talkback_slider))
    FormaText(text = stringResource(R.string.cat_alphabet), style = FormaDesign.textStyles.titleSmall, modifier = Modifier.padding(horizontal = FormaSpacing.horizontalPadding(), vertical = 4.dp))
    AlphabetSection()
    Expectation(stringResource(R.string.check_talkback_alphabet))
}
