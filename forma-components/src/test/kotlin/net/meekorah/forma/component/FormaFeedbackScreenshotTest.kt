/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Screenshots of feedback and option components: snackbar, immersive overlay, option rows, selection row. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class FormaFeedbackScreenshotTest(
    private val colorMode: TestColorMode
) : FormaScreenshotTestBase() {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = TestColorMode.entries.map { arrayOf(it) }
    }

    private fun shot(base: String, content: @androidx.compose.runtime.Composable () -> Unit) =
        captureFormaScreenshot("${base}_${colorModeName(colorMode)}", testConfig(colorMode = colorMode), content)

    @Test
    fun formaSnackbarHost() = shot("FormaSnackbarHost") {
        val hostState = rememberFormaSnackbarHostState()
        // With an action the snackbar stays (Indefinite), so it is still visible when the screenshot is taken.
        LaunchedEffect(Unit) { hostState.showSnackbar("Message sent", actionLabel = "Undo", withDismissAction = true) }
        Box(modifier = Modifier.width(360.dp).height(120.dp)) {
            FormaSnackbarHost(hostState = hostState, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }

    @Test
    fun formaImmersiveOverlay() = shot("FormaImmersiveOverlay") {
        FormaImmersiveOverlay(modifier = Modifier.width(320.dp).height(140.dp)) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormaText(text = "Over dark content")
                FormaActionButton(onClick = {}, text = "Outlined", style = FormaActionButtonStyle.Outlined)
                FormaTonalIconButton(onClick = {}, icon = Icons.Default.Favorite, contentDescription = "Favorite")
            }
        }
    }

    @Test
    fun formaOptionRows() = shot("FormaOptionRows") {
        Column(modifier = Modifier.width(360.dp)) {
            FormaOptionRow(
                headline = "Density",
                supporting = "Spacing of lists",
                leadingIcon = Icons.Default.Home,
                options = listOf("Compact" to 0, "Standard" to 1, "Comfortable" to 2),
                selectedValue = 1,
                onValueChange = {}
            )
            FormaSegmentedOptionRow(
                options = listOf("One" to 0, "Two" to 1, "Three" to 2),
                selectedValue = 2,
                onValueChange = {},
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            FormaSegmentedOptionRow(
                options = listOf("One" to 0, "Two" to 1),
                selectedValue = 0,
                onValueChange = {},
                enabled = false,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }

    @Test
    fun formaSelectionRows() = shot("FormaSelectionRows") {
        Column(modifier = Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormaSelectionRow(label = "Selected", supporting = "Supporting", icon = Icons.Default.Home, onClick = {}, selected = true, modifier = Modifier.fillMaxWidth())
            FormaSelectionRow(label = "Not selected", supporting = "Supporting", icon = Icons.Default.Home, onClick = {}, modifier = Modifier.fillMaxWidth())
            FormaSelectionRow(label = "Without icon", onClick = {}, modifier = Modifier.fillMaxWidth())
        }
    }
}
