/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp

private const val TAG = "FormaA11y"

/** Minimum size of a touch target recommended by Android accessibility guidelines. */
internal val FormaMinTouchTarget = 48.dp

/**
 * Logs a warning (debuggable apps only, once per composition) when an icon-only control has no
 * accessibility description, because TalkBack would then announce nothing useful.
 */
@Composable
internal fun FormaWarnMissingDescription(component: String, contentDescription: String?) {
    if (!contentDescription.isNullOrBlank() || LocalInspectionMode.current) return
    val context = LocalContext.current
    val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    if (!debuggable) return
    LaunchedEffect(component) {
        Log.w(TAG, "$component has no contentDescription; TalkBack cannot announce it.")
    }
}
