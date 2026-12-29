/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import android.os.Build
import android.view.WindowManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.FormaMaterialShapes
import net.meekorah.forma.shape.FormaMorphShape
import net.meekorah.forma.shape.FormaShapeDefaults
import net.meekorah.forma.shape.formaCornerDp
import net.meekorah.forma.shape.rememberFormaMorph
import net.meekorah.forma.shape.rememberFormaMorphShape
import androidx.compose.ui.res.stringResource
import net.meekorah.forma.components.R
import net.meekorah.forma.FormaSpacing
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.heightIn

/** Composition local providing an animated-dismiss callback. `null` outside a dialog. */
val LocalFormaDialogDismiss = compositionLocalOf<((() -> Unit) -> Unit)?> { null }

/** Describes a single action button inside a [FormaDialog] or [FormaBottomSheet]. */
@Immutable
data class FormaDialogAction(
    /** Text of the button. */
    val label: String,
    /** Called when the button is clicked. With [dismissOnClick] the dialog or sheet closes afterwards; do not call the dismiss callback here. */
    val onClick: () -> Unit,
    /** Styles the button with the error colors. */
    val destructive: Boolean = false,
    /** Whether the button can be clicked. */
    val enabled: Boolean = true,
    /** Whether the dialog or sheet closes after [onClick] ran. */
    val dismissOnClick: Boolean = true
)

private val DialogMaxWidth = 440.dp
private val DialogHeaderTileSize = 64.dp
private val DialogHeaderIconSize = 30.dp
private val SelectionTileSize = 44.dp
private val SelectionIconSize = 24.dp
private val SelectionPreviewSize = 52.dp
private const val ScrimAlpha = 0.40f
private const val DialogEnterScale = 0.82f
private const val DialogExitScale = 0.88f
private const val DialogExitDurationMs = 200

/** Applies a blur-behind effect to the dialog window on API 31+. No-op on older devices. */
@Composable
fun FormaApplyDialogBlurBehind(blurEnabled: Boolean = false) {
    val view = LocalView.current

    DisposableEffect(blurEnabled, view) {
        var p: android.view.ViewParent? = view.parent
        var dialogWindowProvider: androidx.compose.ui.window.DialogWindowProvider? = null
        while (p != null) {
            if (p is androidx.compose.ui.window.DialogWindowProvider) {
                dialogWindowProvider = p
                break
            }
            p = p.parent
        }
        val window = dialogWindowProvider?.window
            ?: (view.context as? android.app.Activity)?.window
            ?: run {
                var c: android.content.Context? = view.context
                while (c is android.content.ContextWrapper) {
                    if (c is android.app.Activity) return@run c.window
                    c = c.baseContext
                }
                null
            }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || window == null) {
            return@DisposableEffect onDispose { }
        }
        // Remember the window state so a shared window (e.g. the Activity window used as
        // fallback) does not keep our dim amount and blur radius after the dialog closed.
        val original = window.attributes
        val hadBlurFlag = (original.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
        val originalRadius = original.blurBehindRadius
        val originalDim = original.dimAmount

        if (blurEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            val lp = window.attributes
            lp.blurBehindRadius = 80
            window.attributes = lp
            window.setDimAmount(0.25f)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            val lp = window.attributes
            lp.blurBehindRadius = 0
            window.attributes = lp
            window.setDimAmount(0f)
        }
        onDispose {
            if (hadBlurFlag) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            }
            val lp = window.attributes
            lp.blurBehindRadius = originalRadius
            window.attributes = lp
            window.setDimAmount(originalDim)
        }
    }
}

/**
 * Full-screen scrim with the dialog [content] centered on top.
 *
 * The click layer that dismisses the dialog is a sibling of the content, not its parent: a clickable
 * node merges the semantics of its descendants, and the dialog pane (`paneTitle`) must not be a
 * descendant of a clickable node (Compose throws when such a tree is merged, e.g. by TalkBack).
 */
@Composable
private fun DialogScrim(
    scrimColor: Color,
    scrimAlpha: () -> Float,
    dismissOnClickOutside: Boolean,
    clickLabel: String,
    onScrimClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .drawBehind { drawRect(color = scrimColor, alpha = scrimAlpha()) }
    ) {
        if (dismissOnClickOutside) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = clickLabel,
                        onClick = onScrimClick
                    )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

/**
 * Full-featured dialog with animated enter/exit, scrim, optional blur, header icon,
 * and confirm/dismiss action buttons. Supports spring-based scale and fade transitions.
 */
@Composable
fun FormaDialog(
    onDismissRequest: () -> Unit,
    title: String? = null,
    icon: ImageVector? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    confirmAction: FormaDialogAction? = null,
    dismissAction: FormaDialogAction? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    showCloseButton: Boolean = true,
    blurEnabled: Boolean = false,
    transitionTimeScale: Float = 1.0f,
    closeLabel: String = stringResource(R.string.forma_close),
    content: @Composable ColumnScope.() -> Unit
) {
    val timeScale = transitionTimeScale.coerceIn(0.2f, 5.0f)
    val scaledExitDurationMs = (DialogExitDurationMs * timeScale).toInt().coerceAtLeast(50)
    val scaledEnterDurationMs = (240 * timeScale).toInt().coerceAtLeast(60)

    val coroutineScope = rememberCoroutineScope()
    var isDismissing by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = {
            if (!isDismissing) {
                isDismissing = true
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        var isVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            isVisible = true
        }

        val dismissWithAnimation: (() -> Unit) -> Unit = { action ->
            if (!isDismissing) {
                isDismissing = true
                coroutineScope.launch {
                    delay(scaledExitDurationMs.toLong())
                    action()
                }
            }
        }

        // Single path to onDismissRequest: every close route only sets isDismissing.
        LaunchedEffect(isDismissing) {
            if (isDismissing) {
                delay(scaledExitDurationMs.toLong())
                onDismissRequest()
            }
        }

        val scale by animateFloatAsState(
            targetValue = if (isDismissing) DialogExitScale else if (isVisible) 1f else DialogEnterScale,
            animationSpec = if (!isDismissing) {
                spring(
                    dampingRatio = 0.72f,
                    stiffness = (Spring.StiffnessMediumLow / (timeScale * timeScale)).coerceIn(80f, 1500f)
                )
            } else {
                tween(
                    durationMillis = scaledExitDurationMs,
                    easing = FastOutLinearInEasing
                )
            },
            label = "FormaDialogScale"
        )
        val fade by animateFloatAsState(
            targetValue = if (isDismissing) 0f else if (isVisible) 1f else 0f,
            animationSpec = if (!isDismissing) {
                tween(durationMillis = scaledEnterDurationMs, easing = LinearOutSlowInEasing)
            } else {
                tween(durationMillis = scaledExitDurationMs, easing = LinearEasing)
            },
            label = "FormaDialogFade"
        )

        CompositionLocalProvider(LocalFormaDialogDismiss provides dismissWithAnimation) {
            FormaApplyDialogBlurBehind(blurEnabled = blurEnabled)

            val scrimColor = FormaDesign.colorScheme.scrim
            val currentScrimAlpha = if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.22f else ScrimAlpha

            DialogScrim(
                scrimColor = scrimColor,
                scrimAlpha = { currentScrimAlpha * fade },
                dismissOnClickOutside = dismissOnClickOutside,
                clickLabel = closeLabel,
                onScrimClick = { dismissWithAnimation {} }
            ) {
                val destructive = confirmAction?.destructive == true
                val headerContainer = if (destructive) {
                    FormaDesign.colorScheme.errorContainer
                } else {
                    FormaDesign.colorScheme.primaryContainer
                }
                val headerContent = if (destructive) {
                    FormaDesign.colorScheme.onErrorContainer
                } else {
                    FormaDesign.colorScheme.onPrimaryContainer
                }

                val roundness = LocalCardRoundness.current
                val dialogCornerDp = formaCornerDp(32, roundness).coerceAtLeast(24.dp)

                Surface(
                    modifier = modifier
                        .fillMaxWidth()
                        .widthIn(max = DialogMaxWidth)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            alpha = fade
                        }
                        .pointerInput(Unit) { detectTapGestures { } }
                        .animateContentSize(animationSpec = FormaMotion.spatialDefault<IntSize>())
                        .semantics { if (title != null) paneTitle = title },
                    shape = RoundedCornerShape(dialogCornerDp),
                    color = FormaDesign.colorScheme.surfaceContainerHigh,
                    contentColor = FormaDesign.colorScheme.onSurface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, FormaDesign.colorScheme.outlineVariant.copy(alpha = 0.22f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (showCloseButton) {
                            // 48 dp touch target around the 34 dp visual circle (same visual position as before).
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 7.dp)
                                    .size(FormaMinTouchTarget)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { dismissWithAnimation {} },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = FormaDesign.colorScheme.surfaceContainerHighest.copy(alpha = 0.75f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        FormaIcon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = closeLabel,
                                            tint = FormaDesign.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (icon != null || title != null || supportingText != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                        top = FormaSpacing.dialogContentPadding(),
                                        bottom = 6.dp,
                                        start = FormaSpacing.dialogPadding(),
                                        end = FormaSpacing.dialogPadding()
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (icon != null) {
                                        val headerMorph = rememberFormaMorphShape(FormaMaterialShapes.Cookie12Sided, FormaMaterialShapes.Circle) { scale }
                                        Surface(
                                            modifier = Modifier.size(DialogHeaderTileSize),
                                            shape = headerMorph,
                                            color = headerContainer,
                                            contentColor = headerContent,
                                            shadowElevation = 2.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                FormaIcon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(DialogHeaderIconSize)
                                                )
                                            }
                                        }
                                    }

                                    if (title != null) {
                                        FormaText(
                                            text = title,
                                            style = FormaDesign.typography.headlineSmallEmphasized,
                                            fontWeight = FontWeight.SemiBold,
                                            color = FormaDesign.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    if (supportingText != null) {
                                        FormaText(
                                            text = supportingText,
                                            style = FormaDesign.typography.bodyMedium,
                                            color = FormaDesign.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = FormaSpacing.dialogContentPadding(), vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                content = content
                            )

                            if (confirmAction != null || dismissAction != null) {
                                if (confirmAction != null && dismissAction != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                            start = FormaSpacing.dialogPadding(),
                                            end = FormaSpacing.dialogPadding(),
                                            top = FormaSpacing.dialogActionGap()
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(FormaSpacing.dialogActionGap()),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FormaDialogActionButton(
                                            action = dismissAction,
                                            prominent = false,
                                            onTrigger = dismissWithAnimation,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FormaDialogActionButton(
                                            action = confirmAction,
                                            prominent = true,
                                            onTrigger = dismissWithAnimation,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else if (confirmAction != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                            start = FormaSpacing.dialogPadding(),
                                            end = FormaSpacing.dialogPadding(),
                                            top = FormaSpacing.dialogActionGap()
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FormaDialogActionButton(
                                            action = confirmAction,
                                            prominent = true,
                                            onTrigger = dismissWithAnimation,
                                            modifier = Modifier.widthIn(min = 180.dp, max = 260.dp)
                                        )
                                    }
                                } else if (dismissAction != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                            start = FormaSpacing.dialogPadding(),
                                            end = FormaSpacing.dialogPadding(),
                                            top = FormaSpacing.dialogActionGap()
                                        ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FormaDialogActionButton(
                                            action = dismissAction,
                                            prominent = false,
                                            onTrigger = dismissWithAnimation,
                                            modifier = Modifier.widthIn(min = 180.dp, max = 260.dp)
                                        )
                                    }
                                }
                            } else if (confirmButton != null || dismissButton != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = FormaSpacing.dialogPadding(),
                                            end = FormaSpacing.dialogPadding(),
                                            top = FormaSpacing.dialogActionGap()
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(FormaSpacing.dialogActionGap(), Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (dismissButton != null) {
                                        dismissButton()
                                    }
                                    if (confirmButton != null) {
                                        confirmButton()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormaDialogActionButton(
    action: FormaDialogAction,
    prominent: Boolean,
    modifier: Modifier = Modifier,
    onTrigger: ((() -> Unit) -> Unit)? = null
) {
    val roundness = LocalCardRoundness.current
    val buttonCornerDp = formaCornerDp(FormaShapeDefaults.BaseExtraLarge, roundness).coerceAtLeast(22.dp)
    val buttonShape = RoundedCornerShape(buttonCornerDp)

    val handleClick = {
        if (action.dismissOnClick && onTrigger != null) {
            onTrigger { action.onClick() }
        } else {
            action.onClick()
        }
    }

    if (prominent) {
        Button(
            onClick = handleClick,
            shape = buttonShape,
            modifier = modifier.heightIn(min = FormaSpacing.dialogActionHeight()),
            enabled = action.enabled,
            colors = if (action.destructive) {
                ButtonDefaults.buttonColors(
                    containerColor = FormaDesign.colorScheme.error,
                    contentColor = FormaDesign.colorScheme.onError
                )
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = FormaDesign.colorScheme.primary,
                    contentColor = FormaDesign.colorScheme.onPrimary
                )
            },
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
        ) {
            FormaText(
                text = action.label,
                style = FormaDesign.typography.labelLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    } else {
        FilledTonalButton(
            onClick = handleClick,
            shape = buttonShape,
            modifier = modifier.heightIn(min = FormaSpacing.dialogActionHeight()),
            enabled = action.enabled,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = FormaDesign.colorScheme.surfaceContainerHighest,
                contentColor = FormaDesign.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
        ) {
            FormaText(
                text = action.label,
                style = FormaDesign.typography.labelLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Convenience [FormaDialog] preset for confirm/cancel prompts with optional destructive styling. */
@Composable
fun FormaConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    message: String,
    confirmLabel: String = stringResource(R.string.forma_confirm),
    dismissLabel: String = stringResource(R.string.forma_cancel),
    icon: ImageVector? = null,
    isDestructive: Boolean = false,
    blurEnabled: Boolean = false,
    transitionTimeScale: Float = 1.0f
) {
    FormaDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        icon = icon,
        blurEnabled = blurEnabled,
        transitionTimeScale = transitionTimeScale,
        confirmAction = FormaDialogAction(
            label = confirmLabel,
            onClick = onConfirm,
            destructive = isDestructive
        ),
        dismissAction = FormaDialogAction(
            label = dismissLabel,
            onClick = {} // FormaDialog calls onDismissRequest after the exit animation
        )
    ) {
        FormaText(
            text = message,
            style = FormaDesign.typography.bodyMedium,
            color = FormaDesign.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/** Dialog presenting a list of selectable items with animated selection rows and optional previews. */
@Composable
fun <T> FormaSelectionDialog(
    onDismissRequest: () -> Unit,
    title: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    itemSupporting: ((T) -> String)? = null,
    icon: ImageVector? = null,
    itemIcon: ((T) -> ImageVector)? = null,
    itemPreview: (@Composable (T) -> Unit)? = null,
    isSelected: (T) -> Boolean = { false },
    dismissLabel: String? = null,
    blurEnabled: Boolean = false,
    transitionTimeScale: Float = 1.0f,
    footer: (@Composable () -> Unit)? = null
) {
    FormaDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        icon = icon,
        blurEnabled = blurEnabled,
        transitionTimeScale = transitionTimeScale,
        dismissAction = dismissLabel?.let {
            FormaDialogAction(label = it, onClick = {}) // FormaDialog calls onDismissRequest itself
        }
    ) {
        val animatedDismiss = LocalFormaDialogDismiss.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                FormaSelectionRow(
                    label = itemLabel(item),
                    onClick = {
                        onItemSelected(item)
                        animatedDismiss?.invoke(onDismissRequest) ?: onDismissRequest()
                    },
                    supporting = itemSupporting?.invoke(item)?.takeIf { it.isNotBlank() },
                    icon = itemIcon?.invoke(item),
                    preview = itemPreview?.let { p -> { p(item) } },
                    selected = isSelected(item),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 380.dp)
                )
            }
            if (footer != null) {
                footer()
            }
        }
    }
}

/** Single row inside a [FormaSelectionDialog] with animated container/icon color and shape morphing. */
@Composable
fun FormaSelectionRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    icon: ImageVector? = null,
    preview: (@Composable () -> Unit)? = null,
    selected: Boolean = false
) {
    val roundness = LocalCardRoundness.current
    val animatedDismiss = LocalFormaDialogDismiss.current

    val selection by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = FormaMotion.shapeMorph(),
        label = "FormaSelectionRowMorph"
    )
    val corner by animateDpAsState(
        targetValue = formaCornerDp(
            if (selected) FormaShapeDefaults.BaseExtraLarge else FormaShapeDefaults.BaseLarge,
            roundness
        ),
        animationSpec = FormaMotion.shapeMorph(),
        label = "FormaSelectionRowCorner"
    )
    val container by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.primaryContainer
        } else {
            FormaDesign.colorScheme.surfaceContainer
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaSelectionRowContainer"
    )
    val content by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.onPrimaryContainer
        } else {
            FormaDesign.colorScheme.onSurface
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaSelectionRowContent"
    )
    val supportingColor by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        } else {
            FormaDesign.colorScheme.onSurfaceVariant
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaSelectionRowSupporting"
    )
    val tileContainer by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.primary
        } else {
            FormaDesign.colorScheme.secondaryContainer
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaSelectionRowTile"
    )
    val tileContent by animateColorAsState(
        targetValue = if (selected) {
            FormaDesign.colorScheme.onPrimary
        } else {
            FormaDesign.colorScheme.onSecondaryContainer
        },
        animationSpec = FormaMotion.colorChange(),
        label = "FormaSelectionRowTileContent"
    )

    val tileMorph = rememberFormaMorph(FormaMaterialShapes.Circle, FormaMaterialShapes.Cookie12Sided)
    val tileShape: Shape = FormaMorphShape(tileMorph) { selection }

    Surface(
        modifier = modifier
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = {
                    if (animatedDismiss != null) {
                        animatedDismiss { onClick() }
                    } else {
                        onClick()
                    }
                }
            ),
        shape = RoundedCornerShape(corner),
        color = container,
        contentColor = content
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = FormaSpacing.selectionRowVerticalPadding()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (preview != null) {
                Surface(
                    modifier = Modifier.size(SelectionPreviewSize),
                    shape = RoundedCornerShape(formaCornerDp(FormaShapeDefaults.BaseLarge, roundness)),
                    color = FormaDesign.colorScheme.surfaceContainerHighest,
                    border = if (selected) {
                        BorderStroke(2.dp, FormaDesign.colorScheme.primary)
                    } else {
                        null
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        preview()
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            } else if (icon != null) {
                Surface(
                    modifier = Modifier.size(SelectionTileSize),
                    shape = tileShape,
                    color = tileContainer,
                    contentColor = tileContent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaIcon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(SelectionIconSize)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = label,
                    style = if (selected) {
                        FormaDesign.typography.titleMediumEmphasized
                    } else {
                        FormaDesign.typography.titleMedium
                    },
                    color = content
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaDesign.typography.bodySmall,
                        color = supportingColor
                    )
                }
            }

            if (selection > 0f) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = FormaDesign.colorScheme.primary,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            scaleX = selection
                            scaleY = selection
                            alpha = selection
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FormaIcon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = FormaDesign.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Modal bottom sheet with Forma theming: rounded top corners, optional header, blur, and action row.
 *
 * Like [FormaDialog], an action with [FormaDialogAction.dismissOnClick] hides the sheet after its
 * `onClick` ran and then calls [onDismissRequest] — `onClick` must not call it again.
 *
 * @param sheetState Material sheet state. Prefer [state]; it takes precedence and will replace this
 *   parameter in 2.0.
 * @param state Forma sheet state created with [rememberFormaSheetState], e.g. to show or hide the sheet
 *   from outside.
 */
@Composable
fun FormaBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    supportingText: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(),
    confirmAction: FormaDialogAction? = null,
    dismissAction: FormaDialogAction? = null,
    blurEnabled: Boolean = false,
    state: FormaSheetState? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolvedSheetState = state?.state ?: sheetState
    val roundness = LocalCardRoundness.current
    val topCorner = formaCornerDp(FormaShapeDefaults.BaseExtraLarge, roundness)
    val destructive = confirmAction?.destructive == true
    val scope = rememberCoroutineScope()
    val hideThenDismiss: (() -> Unit) -> Unit = { action ->
        scope.launch {
            resolvedSheetState.hide()
            action()
            onDismissRequest()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = resolvedSheetState,
        shape = RoundedCornerShape(topStart = topCorner, topEnd = topCorner),
        containerColor = FormaDesign.colorScheme.surfaceContainerLow,
        contentColor = FormaDesign.colorScheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        FormaApplyDialogBlurBehind(blurEnabled = blurEnabled)

        if (icon != null || title != null || supportingText != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    val sheetHeaderMorph = rememberFormaMorphShape(FormaMaterialShapes.Cookie12Sided, FormaMaterialShapes.Circle) { 0.5f }
                    Surface(
                        modifier = Modifier.size(DialogHeaderTileSize),
                        shape = sheetHeaderMorph,
                        color = if (destructive) {
                            FormaDesign.colorScheme.errorContainer
                        } else {
                            FormaDesign.colorScheme.primaryContainer
                        },
                        contentColor = if (destructive) {
                            FormaDesign.colorScheme.onErrorContainer
                        } else {
                            FormaDesign.colorScheme.onPrimaryContainer
                        },
                        shadowElevation = 1.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            FormaIcon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(DialogHeaderIconSize)
                            )
                        }
                    }
                }
                if (title != null) {
                    FormaText(
                        text = title,
                        style = FormaDesign.typography.titleLargeEmphasized,
                        color = FormaDesign.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
                if (supportingText != null) {
                    FormaText(
                        text = supportingText,
                        style = FormaDesign.typography.bodyMedium,
                        color = FormaDesign.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )

        if (confirmAction != null || dismissAction != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dismissAction != null) {
                    FormaDialogActionButton(
                        action = dismissAction,
                        prominent = false,
                        onTrigger = hideThenDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (confirmAction != null) {
                    FormaDialogActionButton(
                        action = confirmAction,
                        prominent = true,
                        onTrigger = hideThenDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Dropdown menu with Forma-rounded corners and elevated surface coloring. */
@Composable
fun FormaDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    properties: PopupProperties = PopupProperties(focusable = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val roundness = LocalCardRoundness.current
    val cornerDp = formaCornerDp(FormaShapeDefaults.BaseExtraLarge, roundness)

    MaterialTheme(
        shapes = FormaDesign.shapes.copy(
            extraSmall = RoundedCornerShape(cornerDp)
        )
    ) {
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            offset = offset,
            scrollState = rememberScrollState(),
            properties = properties,
            shape = RoundedCornerShape(cornerDp),
            containerColor = FormaDesign.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            content = content
        )
    }
}

/** Single item inside a [FormaDropdownMenu] with optional [destructive] red tint. */
@Composable
fun FormaDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    destructive: Boolean = false
) {
    val contentColor = if (destructive) {
        FormaDesign.colorScheme.error
    } else {
        FormaDesign.colorScheme.onSurface
    }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        DropdownMenuItem(
            text = text,
            onClick = onClick,
            modifier = modifier,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            enabled = enabled,
            colors = MenuDefaults.itemColors(
                textColor = contentColor,
                leadingIconColor = contentColor,
                trailingIconColor = contentColor
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// FormaDatePickerDialog — date picker with string-based API
// ---------------------------------------------------------------------------

/**
 * Self-contained date-picker dialog that accepts and returns dates as
 * formatted strings.
 *
 * @param visible Whether the dialog is shown.
 * @param onDismiss Called when the dialog is dismissed without selection.
 * @param onDateSelected Called with the selected date formatted as [dateFormat].
 * @param initialDate Initial date as [dateFormat] string, or `null` for today.
 * @param dateFormat [java.text.SimpleDateFormat] pattern for parsing [initialDate]
 *   and formatting the result. Defaults to `"yyyy-MM-dd"`.
 * @param confirmText Label for the confirm button.
 * @param dismissText Label for the dismiss button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormaDatePickerDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit,
    initialDate: String? = null,
    dateFormat: String = "yyyy-MM-dd",
    confirmText: String = stringResource(R.string.forma_ok),
    dismissText: String = stringResource(R.string.forma_cancel)
) {
    if (!visible) return

    // An invalid pattern throws IllegalArgumentException here, not later on confirm.
    val formatter = remember(dateFormat) {
        java.text.SimpleDateFormat(dateFormat, java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
    }
    val initialMillis = remember(initialDate, formatter) {
        val parsed = if (initialDate.isNullOrBlank()) {
            null
        } else {
            try {
                formatter.parse(initialDate)?.time
            } catch (_: java.text.ParseException) {
                null // unparsable initialDate: fall back to today, as documented
            }
        }
        // DatePicker works with UTC midnight of the *local* calendar day.
        parsed ?: java.time.LocalDate.now()
            .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            FormaActionButton(
                text = confirmText,
                style = FormaActionButtonStyle.Text,
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(formatter.format(java.util.Date(millis)))
                    }
                    onDismiss()
                }
            )
        },
        dismissButton = {
            FormaActionButton(
                text = dismissText,
                style = FormaActionButtonStyle.Text,
                onClick = onDismiss
            )
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
