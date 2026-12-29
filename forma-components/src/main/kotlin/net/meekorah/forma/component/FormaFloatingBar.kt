/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import net.meekorah.forma.FormaDesign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import net.meekorah.forma.FormaSpacing

/** Tab descriptor for the floating bar slider preview. */
data class FormaFloatingBarTab(
    /** Label of the tab. */
    val label: String,
    /** Icon shown while the tab is selected. */
    val selectedIcon: ImageVector,
    /** Icon shown while the tab is not selected. */
    val unselectedIcon: ImageVector
)

/** Interactive slider with a live floating-bar preview showing how the selected radius looks. */
@Composable
fun FormaInteractiveFloatingBarSlider(
    headline: String,
    supporting: String?,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = 12f..40f,
    steps: Int = 28,
    iconOnly: Boolean = false,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Outlined.DashboardCustomize,
    previewTabs: List<FormaFloatingBarTab> = emptyList()
) {
    var previewSelectedIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = FormaSpacing.horizontalPadding(),
                vertical = FormaSpacing.itemVerticalPadding()
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FormaLeadingIconTile(icon = leadingIcon)
            Spacer(modifier = Modifier.width(FormaSpacing.itemSpacing()))
            Column(modifier = Modifier.weight(1f)) {
                FormaText(
                    text = headline,
                    style = FormaListItemDefaults.headlineStyle()
                )
                if (supporting != null) {
                    FormaText(
                        text = supporting,
                        style = FormaListItemDefaults.supportingStyle(),
                        color = FormaDesign.colorScheme.onSurfaceVariant
                    )
                }
            }
            FormaText(
                text = "${value.roundToInt()} dp",
                style = FormaDesign.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FormaDesign.colorScheme.primary
            )
        }

        if (previewTabs.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FormaDesign.colorScheme.surfaceContainerHighest.copy(alpha = 0.40f))
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val previewBarShape = RoundedCornerShape(value.roundToInt().dp)
                val previewBarColor = FormaDesign.colorScheme.surfaceContainerHigh

                Surface(
                    shape = previewBarShape,
                    color = previewBarColor,
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp,
                    modifier = Modifier.wrapContentWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        previewTabs.forEachIndexed { index, tab ->
                            val isSelected = previewSelectedIndex == index
                            val contentColor by animateColorAsState(
                                targetValue = if (isSelected) {
                                    FormaDesign.colorScheme.onSecondaryContainer
                                } else {
                                    FormaDesign.colorScheme.onSurfaceVariant
                                },
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "previewItemContent"
                            )
                            val itemScale by animateFloatAsState(
                                targetValue = if (isSelected) 1.05f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                                label = "previewItemScale"
                            )

                            val itemCornerRadius = (value.roundToInt() - 6).coerceAtLeast(10).dp
                            val itemShape = RoundedCornerShape(itemCornerRadius)

                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                    }
                                    .clip(itemShape)
                                    .background(
                                        if (isSelected) {
                                            FormaDesign.colorScheme.secondaryContainer
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable { previewSelectedIndex = index }
                            ) {
                                if (iconOnly) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FormaIcon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = contentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        FormaIcon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = contentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        FormaText(
                                            text = tab.label,
                                            style = FormaDesign.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = contentColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
