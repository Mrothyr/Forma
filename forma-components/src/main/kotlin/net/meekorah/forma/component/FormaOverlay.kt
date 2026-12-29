/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import net.meekorah.forma.LocalFormaOverlayMode

/**
 * Immersive full-screen overlay container. Sets [LocalFormaOverlayMode] to `true`,
 * causing nested Forma components (buttons, action bars, etc.) to automatically
 * adopt overlay-appropriate styling (semi-transparent containers, light-on-dark text).
 *
 * Typical use cases: photo crop dialogs, image viewers, camera UIs, QR scanners,
 * video player overlays — any screen where controls float over dark or image content.
 *
 * @param modifier Modifier applied to the outer container.
 * @param backgroundColor Overlay background color. Defaults to [Color.Black].
 * @param content Content rendered inside the overlay context.
 */
@Composable
fun FormaImmersiveOverlay(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Black,
    content: @Composable BoxScope.() -> Unit
) {
    // Text and icons default to white, as the buttons do in overlay mode; without it they would be dark on dark.
    CompositionLocalProvider(
        LocalFormaOverlayMode provides true,
        LocalContentColor provides Color.White
    ) {
        Box(
            modifier = modifier.background(backgroundColor),
            content = content
        )
    }
}
