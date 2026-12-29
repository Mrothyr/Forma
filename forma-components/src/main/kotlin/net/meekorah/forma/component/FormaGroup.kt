/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.FormaSurfaceStyle
import net.meekorah.forma.LocalCardRoundness
import net.meekorah.forma.LocalFormaSurfaceStyle
import net.meekorah.forma.shape.formaCornerDp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** Remembered accessor for [formaSurfaceStyle]. Convenience wrapper. */
@Composable
fun rememberFormaSurfaceStyle(): FormaSurfaceStyle {
    return formaSurfaceStyle()
}

/**
 * Derives a [FormaSurfaceStyle] from [LocalFormaFrameStyle].
 * Provides backward compatibility for code still reading `showCards`/`showDividers`.
 */
@Composable
fun formaSurfaceStyle(): FormaSurfaceStyle {
    val provided = LocalFormaSurfaceStyle.current
    if (provided != null) return provided
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    return FormaSurfaceStyle(
        showCards = frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
            frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined,
        showDividers = frameStyle == net.meekorah.forma.FormaFrameStyle.Divider
    )
}

// ---------------------------------------------------------------------------
// formaGroupedItemShape
// ---------------------------------------------------------------------------

/**
 * Returns a [RoundedCornerShape] with outer corners on first/last items
 * and inner corners between.
 */
fun formaGroupedItemShape(
    index: Int,
    total: Int,
    cornerRadius: Dp = 20.dp,
    innerCorner: Dp = 4.dp
): Shape {
    return when {
        total <= 1 -> RoundedCornerShape(cornerRadius)
        index == 0 -> RoundedCornerShape(
            topStart = cornerRadius, topEnd = cornerRadius,
            bottomStart = innerCorner, bottomEnd = innerCorner
        )
        index == total - 1 -> RoundedCornerShape(
            topStart = innerCorner, topEnd = innerCorner,
            bottomStart = cornerRadius, bottomEnd = cornerRadius
        )
        else -> RoundedCornerShape(innerCorner)
    }
}

/** Composable overload that reads [LocalCardRoundness] and scales corners accordingly. */
@Composable
fun formaGroupedItemShape(
    index: Int,
    total: Int,
    roundness: Int = LocalCardRoundness.current,
    baseCorner: Int = 20,
    innerCorner: Int = 4
): Shape {
    val outerDp = formaCornerDp(baseCorner, roundness)
    val innerDp = formaCornerDp(innerCorner, roundness)
    return formaGroupedItemShape(index, total, outerDp, innerDp)
}

// ---------------------------------------------------------------------------
// FormaGroupedCardContainer
// ---------------------------------------------------------------------------

/** Clipped, colored container for one item in a grouped card stack. */
@Composable
fun FormaGroupedCardContainer(
    index: Int,
    total: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    cornerRadius: Dp = formaCornerDp(20, LocalCardRoundness.current),
    innerCorner: Dp = formaCornerDp(4, LocalCardRoundness.current),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = formaGroupedItemShape(index, total, cornerRadius, innerCorner)
    FormaGroupedCardContainer(
        shape = shape,
        modifier = modifier,
        containerColor = containerColor,
        content = content
    )
}

/** Clipped, colored container for one item in a grouped card stack. */
@Composable
fun FormaGroupedCardContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor),
        content = content
    )
}

// ---------------------------------------------------------------------------
// FormaGroupScope
// ---------------------------------------------------------------------------

/** DSL scope collecting items for [FormaExpressiveGroup]. */
class FormaGroupScope {
    internal val items = mutableListOf<Pair<Any?, @Composable () -> Unit>>()

    /**
     * Adds one entry to the group. Each entry gets its own frame, position-aware corners and divider.
     *
     * @param key Optional stable key for the entry; defaults to its index.
     * @param content Composable content of the entry.
     */
    fun item(key: Any? = null, content: @Composable () -> Unit) {
        items.add(key to content)
    }
}

// ---------------------------------------------------------------------------
// FormaExpressiveGroup
// ---------------------------------------------------------------------------

/**
 * Grouped container that wraps items in a [FormaFrame]-based visual treatment
 * (card, outlined, divider, or none). Items are collected via [FormaGroupScope.item].
 *
 * Only content added with [FormaGroupScope.item] is framed. Composables called directly in
 * [content] are emitted unframed into the caller:
 * ```
 * FormaExpressiveGroup {
 *     item { FormaListItem(headline = "A") }
 *     item { FormaListItem(headline = "B") }
 * }
 * ```
 */
@Composable
fun FormaExpressiveGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    headerPadding: PaddingValues = PaddingValues(top = 16.dp, bottom = 4.dp),
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    content: @Composable FormaGroupScope.() -> Unit
) {
    val scope = FormaGroupScope()
    scope.content()
    if (scope.items.isEmpty() && title == null && icon == null) return

    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val spacing = net.meekorah.forma.FormaSpacing.groupItemGap()
    val hasContainer = frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (hasContainer) spacing else 0.dp)
    ) {
        if (title != null || icon != null) {
            FormaSectionHeader(
                title = title.orEmpty(),
                icon = icon,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier.padding(headerPadding)
            )
        }
        val total = scope.items.size
        scope.items.forEachIndexed { index, (itemKey, itemLambda) ->
            key(itemKey ?: index) {
                FormaFrame(
                    index = index,
                    total = total,
                    containerColor = containerColor
                ) {
                    itemLambda()
                }
                if (frameStyle == net.meekorah.forma.FormaFrameStyle.Divider && index < total - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = FormaDesign.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FormaExpressiveCard
// ---------------------------------------------------------------------------

/** Standalone styled card surface with animated press feedback and optional click action. */
@Composable
fun FormaExpressiveCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    shape: Shape? = null,
    containerColor: Color = FormaDesign.colorScheme.surfaceContainerLow,
    isCompact: Boolean = false,
    showCards: Boolean? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val cardsEnabled = showCards ?: (frameStyle == net.meekorah.forma.FormaFrameStyle.Card ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.Outlined)
    val roundness = LocalCardRoundness.current
    val resolvedShape = shape ?: RoundedCornerShape(formaCornerDp(20, roundness))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (title != null || icon != null) {
            FormaSectionHeader(
                title = title.orEmpty(),
                icon = icon,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
        }
        if (cardsEnabled) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = resolvedShape,
                color = containerColor
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    content()
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                content()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FormaDivider
// ---------------------------------------------------------------------------

/**
 * Thin horizontal divider using the current outline-variant color.
 *
 * @param modifier Modifier applied to the divider.
 * @param color Divider color override.
 * @param visible Explicit visibility override. When `null`, visibility is derived
 *   from [LocalFormaFrameStyle] — shown only in [FormaFrameStyle.Divider] mode.
 */
@Composable
fun FormaDivider(
    modifier: Modifier = Modifier,
    color: Color = FormaDesign.colorScheme.outlineVariant,
    visible: Boolean? = null
) {
    val frameStyle = net.meekorah.forma.LocalFormaFrameStyle.current
    val show = visible ?: (frameStyle == net.meekorah.forma.FormaFrameStyle.Divider ||
        frameStyle == net.meekorah.forma.FormaFrameStyle.None)
    if (show) {
        HorizontalDivider(modifier = modifier, color = color)
    }
}

// ---------------------------------------------------------------------------
// FormaSectionHeader
// ---------------------------------------------------------------------------

/** Section heading with optional leading icon, used above [FormaExpressiveGroup] blocks. */
@Composable
fun FormaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                FormaIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = FormaDesign.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            if (title.isNotEmpty()) {
                FormaText(
                    text = title,
                    style = FormaDesign.typography.labelLargeEmphasized,
                    color = FormaDesign.colorScheme.primary,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
