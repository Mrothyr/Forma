/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Voicemail
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.graphics.shapes.RoundedPolygon
import coil.compose.AsyncImage
import net.meekorah.forma.FormaAvatarStyle
import net.meekorah.forma.FormaDesign
import net.meekorah.forma.LocalFormaAvatarStyle
import net.meekorah.forma.motion.FormaMotion
import net.meekorah.forma.shape.FormaMaterialShapes
import net.meekorah.forma.shape.FORMA_AVATAR_SHAPE_SQUIRCLE
import net.meekorah.forma.shape.formaAvatarShape
import net.meekorah.forma.shape.rememberFormaMorphShape
import kotlin.math.abs
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// FormaAvatarColors
// ---------------------------------------------------------------------------

/** Container/content color pair for a single avatar instance. */
@androidx.compose.runtime.Immutable
data class FormaAvatarColors(
    /** Background color of the avatar. */
    val container: Color,
    /** Color of initials and icons on the avatar. */
    val content: Color
)

/** Default constants for avatar sizing, badge dimensions, and HSL color generation. */
object FormaAvatarDefaults {
    /** Number of hue buckets a contact name is mapped to. */
    const val HueCount: Int = 12

    /** Default icon size inside an avatar. */
    val IconSize: Dp = 24.dp
    /** Diameter of the badge in the avatar corner. */
    val BadgeSize: Dp = 18.dp
    /** Icon size inside the badge. */
    val BadgeIconSize: Dp = 12.dp

    /** HSL saturation of the tinted container in light themes. */
    const val LightContainerSaturation: Float = 0.62f
    /** HSL lightness of the tinted container in light themes. */
    const val LightContainerLightness: Float = 0.82f
    /** HSL saturation of initials/icons in light themes. */
    const val LightContentSaturation: Float = 0.88f
    /** HSL lightness of initials/icons in light themes. */
    const val LightContentLightness: Float = 0.22f

    /** HSL saturation of the tinted container in dark themes. */
    const val DarkContainerSaturation: Float = 0.34f
    /** HSL lightness of the tinted container in dark themes. */
    const val DarkContainerLightness: Float = 0.26f
    /** HSL saturation of initials/icons in dark themes. */
    const val DarkContentSaturation: Float = 0.80f
    /** HSL lightness of initials/icons in dark themes. */
    const val DarkContentLightness: Float = 0.88f
}

// ---------------------------------------------------------------------------
// FormaElevation
// ---------------------------------------------------------------------------

/** Standard elevation presets used across Forma components. */
object FormaElevation {
    /** No shadow. */
    val Flat: Dp = 0.dp
    /** Slightly raised surface (e.g. avatar badge). */
    val Raised: Dp = 3.dp
    /** Floating element such as a FAB. */
    val Floating: Dp = 6.dp
}

// ---------------------------------------------------------------------------
// Style resolution via CompositionLocal
// ---------------------------------------------------------------------------

/**
 * Resolve the current [FormaAvatarStyle] from the [LocalFormaAvatarStyle]
 * composition local. Falls back to sensible defaults when no style has been
 * provided (e.g. in previews or standalone usage).
 */
@Composable
fun formaAvatarStyle(): FormaAvatarStyle {
    val provided = LocalFormaAvatarStyle.current
    if (provided != null) return provided
    // Sensible defaults when no FormaTheme is in scope
    return FormaAvatarStyle(
        showPicture = true,
        showFirstLetter = true,
        colorful = true,
        gradient = false,
        shape = formaAvatarShape(FORMA_AVATAR_SHAPE_SQUIRCLE)
    )
}

// ---------------------------------------------------------------------------
// Title-prefix stripping (replaces ContactUtils.stripTitlePrefix)
// ---------------------------------------------------------------------------

private val TITLE_PREFIX_REGEX = Regex(
    "^(Dr|Mr|Mrs|Ms|Prof|Rev|Sir|Dame|Lord|Lady)\\.?\\s+",
    RegexOption.IGNORE_CASE
)

private fun stripTitlePrefix(name: String): String =
    name.replace(TITLE_PREFIX_REGEX, "")

// ---------------------------------------------------------------------------
// Color helpers
// ---------------------------------------------------------------------------

/** Maps a contact [name] to a stable hue bucket index (0..[FormaAvatarDefaults.HueCount]). */
fun formaAvatarHueIndex(name: String): Int =
    (abs(name.hashCode().toLong()) % FormaAvatarDefaults.HueCount).toInt()

private fun hslColor(hue: Float, saturation: Float, lightness: Float): Color =
    Color(ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness)))

private fun formaTintedAvatarColors(name: String, dark: Boolean): FormaAvatarColors {
    val hue = formaAvatarHueIndex(name) * (360f / FormaAvatarDefaults.HueCount)
    return if (dark) {
        FormaAvatarColors(
            container = hslColor(
                hue,
                FormaAvatarDefaults.DarkContainerSaturation,
                FormaAvatarDefaults.DarkContainerLightness
            ),
            content = hslColor(
                hue,
                FormaAvatarDefaults.DarkContentSaturation,
                FormaAvatarDefaults.DarkContentLightness
            )
        )
    } else {
        FormaAvatarColors(
            container = hslColor(
                hue,
                FormaAvatarDefaults.LightContainerSaturation,
                FormaAvatarDefaults.LightContainerLightness
            ),
            content = hslColor(
                hue,
                FormaAvatarDefaults.LightContentSaturation,
                FormaAvatarDefaults.LightContentLightness
            )
        )
    }
}

/** Returns [FormaAvatarColors] derived from the contact [name]'s hue bucket, or neutral if not [colorful]. */
@Composable
fun formaAvatarColors(name: String, colorful: Boolean = true): FormaAvatarColors {
    val scheme = FormaDesign.colorScheme
    val tinted = colorful && name.any { it.isLetter() }
    val dark = scheme.surface.luminance() < 0.5f
    val neutralContainer = scheme.secondaryContainer
    val neutralContent = scheme.onSecondaryContainer
    return remember(name, tinted, dark, neutralContainer, neutralContent) {
        if (tinted) {
            formaTintedAvatarColors(name, dark)
        } else {
            FormaAvatarColors(neutralContainer, neutralContent)
        }
    }
}

/** Creates a two-color linear gradient brush determined by the contact [name]'s hue bucket. */
fun gradientAvatarBrush(name: String): Brush {
    val hueIndex = formaAvatarHueIndex(name)
    val gradientColors = when (hueIndex % 12) {
        0 -> listOf(Color(0xFFE91E63), Color(0xFFFF5252))   // Pink to Coral
        1 -> listOf(Color(0xFF7C4DFF), Color(0xFF448AFF))   // Purple to Blue
        2 -> listOf(Color(0xFFE040FB), Color(0xFF536DFE))   // Magenta to Indigo
        3 -> listOf(Color(0xFF0091EA), Color(0xFF00B0FF))   // Deep Sky to Light Sky
        4 -> listOf(Color(0xFF00897B), Color(0xFF26A69A))   // Teal to Mint
        5 -> listOf(Color(0xFF2E7D32), Color(0xFF43A047))   // Forest Green to Green
        6 -> listOf(Color(0xFFEF6C00), Color(0xFFFFA726))   // Deep Orange to Amber
        7 -> listOf(Color(0xFFFF3D00), Color(0xFFFF7043))   // Red-Orange to Coral
        8 -> listOf(Color(0xFFD500F9), Color(0xFFFF4081))   // Electric Violet to Hot Pink
        9 -> listOf(Color(0xFF1E88E5), Color(0xFF42A5F5))   // Royal Blue to Dodger Blue
        10 -> listOf(Color(0xFFFF5722), Color(0xFFFF1744))  // Flame to Crimson
        else -> listOf(Color(0xFF8E24AA), Color(0xFF5E35B1)) // Rich Purple to Deep Indigo
    }
    return Brush.linearGradient(
        colors = gradientColors,
        start = Offset.Zero,
        end = Offset.Infinite
    )
}

// ---------------------------------------------------------------------------
// Initials
// ---------------------------------------------------------------------------

private val WHITESPACE_REGEX = Regex("\\s+")

/** Extracts one or two initials from [name], stripping title prefixes (Dr, Mr, etc.). */
fun contactInitials(name: String, useTwo: Boolean): String {
    val cleanName = stripTitlePrefix(name)
    val letters = cleanName.filter { it.isLetter() }
    if (letters.isEmpty()) return ""
    if (!useTwo) return letters.first().uppercase()
    val words = cleanName.trim().split(WHITESPACE_REGEX).filter { it.any { c -> c.isLetter() } }
    return if (words.size >= 2) {
        words.take(2).joinToString("") { word ->
            word.first { it.isLetter() }.uppercase()
        }
    } else {
        letters.take(2).uppercase()
    }
}

// ---------------------------------------------------------------------------
// Shape morph helper
// ---------------------------------------------------------------------------

@Composable
private fun rememberMorphShapeIfEnabled(
    morphEnabled: Boolean,
    morphSelected: Boolean,
    morphOnPress: Boolean,
    pressed: Boolean,
    morphStart: RoundedPolygon,
    morphEnd: RoundedPolygon
): Shape? {
    if (!morphEnabled) return null
    val morphTarget = if (morphSelected || (morphOnPress && pressed)) 1f else 0f
    val morphProgress by animateFloatAsState(
        targetValue = morphTarget,
        animationSpec = FormaMotion.shapeMorph(),
        label = "FormaAvatarMorph"
    )
    return rememberFormaMorphShape(morphStart, morphEnd) { morphProgress }
}

/**
 * Sizes an avatar icon: [explicit] if given, otherwise 48% of the available width for avatars wider than
 * 56 dp (never below the default icon size) and the default icon size for smaller ones.
 */
private fun Modifier.avatarIconSize(explicit: Dp?): Modifier =
    if (explicit != null) {
        size(explicit)
    } else {
        layout { measurable, constraints ->
            val minPx = FormaAvatarDefaults.IconSize.roundToPx()
            val maxWidth = constraints.maxWidth
            val iconPx = if (constraints.hasBoundedWidth && maxWidth > 56.dp.roundToPx()) {
                (maxWidth * 0.48f).roundToInt().coerceAtLeast(minPx)
            } else {
                minPx
            }
            val placeable = measurable.measure(Constraints.fixed(iconPx, iconPx))
            layout(iconPx, iconPx) { placeable.place(0, 0) }
        }
    }

// ---------------------------------------------------------------------------
// FormaAvatar composable
// ---------------------------------------------------------------------------

/**
 * Contact avatar composable supporting photo, initials, icon, colorful tinting,
 * gradient backgrounds, expressive clip shapes, and optional shape-morph on press/selection.
 */
@Composable
fun FormaAvatar(
    name: String,
    photoUri: String? = null,
    icon: ImageVector? = null,
    iconSize: Dp? = null,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    badgeIcon: ImageVector? = null,
    badgeColor: Color? = null,
    textStyle: TextStyle = FormaDesign.typography.titleLarge,
    style: FormaAvatarStyle = formaAvatarStyle(),
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    morphOnPress: Boolean = false,
    morphSelected: Boolean = false,
    morphStart: RoundedPolygon = FormaMaterialShapes.AvatarMorphStart,
    morphEnd: RoundedPolygon = FormaMaterialShapes.AvatarMorphEnd
) {
    val morphEnabled = morphOnPress || morphSelected
    val resolvedInteractionSource = if (morphEnabled || onClick != null) {
        interactionSource ?: remember { MutableInteractionSource() }
    } else {
        null
    }
    val pressed = if (morphEnabled && resolvedInteractionSource != null) {
        val pressedState by resolvedInteractionSource.collectIsPressedAsState()
        pressedState
    } else {
        false
    }

    val morphShape = rememberMorphShapeIfEnabled(
        morphEnabled = morphEnabled,
        morphSelected = morphSelected,
        morphOnPress = morphOnPress,
        pressed = pressed,
        morphStart = morphStart,
        morphEnd = morphEnd
    )

    val avatarShape = when {
        morphEnabled && morphShape != null -> morphShape
        shape != null -> shape
        else -> style.shape
    }

    // A photo that fails to load falls back to icon/initials instead of leaving an empty tile.
    var photoFailed by remember(photoUri) { mutableStateOf(false) }

    val colors = formaAvatarColors(name, style.colorful)
    val gradientBrush = if (style.gradient) {
        remember(name) { gradientAvatarBrush(name) }
    } else null
    val contentColor = if (gradientBrush != null) Color.White else colors.content
    val hasLetters = name.any { it.isLetter() }
    val initials = if (style.showFirstLetter && hasLetters) {
        remember(name, style.gradient) { contactInitials(name, style.gradient) }
    } else ""
    val description = contentDescription

    val rootModifier = modifier
        .then(
            if (description != null) {
                Modifier.semantics { this.contentDescription = description }
            } else {
                Modifier
            }
        )
        .then(
            if (onClick != null) {
                Modifier
                    .clip(avatarShape)
                    .clickable(
                        interactionSource = resolvedInteractionSource,
                        indication = LocalIndication.current,
                        enabled = enabled,
                        onClick = onClick
                    )
            } else {
                Modifier
            }
        )

    val backgroundModifier = if (gradientBrush != null) {
        Modifier.background(gradientBrush, avatarShape)
    } else {
        Modifier.background(colors.container, avatarShape)
    }

    // A plain Box: sizing the icon from the incoming constraints avoids a SubcomposeLayout per avatar in lists.
    Box(modifier = rootModifier) {
        val iconModifier = Modifier.avatarIconSize(iconSize)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(backgroundModifier)
                .clip(avatarShape),
            contentAlignment = Alignment.Center
        ) {
            if (style.showPicture && !photoUri.isNullOrEmpty() && photoUri != "voicemail://icon" && !photoFailed) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { photoFailed = true }
                )
            } else if (icon != null) {
                FormaIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = iconModifier
                )
            } else if (photoUri == "voicemail://icon" || name.equals("Voicemail", ignoreCase = true) || name.equals("Messagerie vocale", ignoreCase = true) || name.equals("Poczta g\u0142osowa", ignoreCase = true)) {
                FormaIcon(
                    imageVector = Icons.Outlined.Voicemail,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = iconModifier
                )
            } else if (style.showFirstLetter && hasLetters) {
                FormaText(
                    text = initials,
                    style = if (gradientBrush != null) textStyle.copy(fontWeight = FontWeight.SemiBold) else textStyle,
                    color = contentColor
                )
            } else {
                FormaIcon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = iconModifier
                )
            }
        }

        if (badgeIcon != null) {
            Surface(
                modifier = Modifier
                    .size(FormaAvatarDefaults.BadgeSize)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = FormaDesign.colorScheme.surface,
                shadowElevation = FormaElevation.Raised
            ) {
                Box(contentAlignment = Alignment.Center) {
                    FormaIcon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = badgeColor ?: FormaDesign.colorScheme.primary,
                        modifier = Modifier.size(FormaAvatarDefaults.BadgeIconSize)
                    )
                }
            }
        }
    }
}
