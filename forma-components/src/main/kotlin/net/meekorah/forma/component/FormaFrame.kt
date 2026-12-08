/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaElevationStyle
import net.meekorah.forma.FormaFrameStyle
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaElevationStyle
import net.meekorah.forma.LocalFormaFrameStyle

/** True when content is rendered inside a [FormaFrame]. */
val LocalInsideFormaFrame = compositionLocalOf { false }

/**
 * Renders content inside a semantic frame. The frame style comes from
 * [LocalFormaFrameStyle] — the caller never decides the visual treatment.
 *
 * MUI equivalent: MUIA_Frame_Group / MUIA_Frame_Button / etc.
 */
@Composable
fun FormaFrame(
    modifier: Modifier = Modifier,
    index: Int = 0,
    total: Int = 1,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit
) {
    val frameStyle = LocalFormaFrameStyle.current
    val elevationStyle = LocalFormaElevationStyle.current
    val roundness = LocalCardRoundness.current
    val shape = formaGroupedItemShape(index, total, roundness)

    CompositionLocalProvider(LocalInsideFormaFrame provides true) {
        when (frameStyle) {
            FormaFrameStyle.Card -> Surface(
                modifier = modifier,
                shape = shape,
                color = containerColor,
                shadowElevation = formaElevationDp(elevationStyle)
            ) {
                Box(Modifier.fillMaxWidth(), content = content)
            }

            FormaFrameStyle.Outlined -> Surface(
                modifier = modifier,
                shape = shape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(Modifier.fillMaxWidth(), content = content)
            }

            FormaFrameStyle.Divider -> Box(
                modifier = Modifier.fillMaxWidth().then(modifier),
                content = content
            )

            FormaFrameStyle.None -> Box(
                modifier = Modifier.fillMaxWidth().then(modifier),
                content = content
            )
        }
    }
}

/** Resolve elevation dp from [FormaElevationStyle]. */
fun formaElevationDp(style: FormaElevationStyle): Dp = when (style) {
    FormaElevationStyle.Flat -> 0.dp
    FormaElevationStyle.Subtle -> 1.dp
    FormaElevationStyle.Raised -> 4.dp
}
