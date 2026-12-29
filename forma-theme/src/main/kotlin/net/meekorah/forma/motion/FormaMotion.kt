/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Standard duration constants (ms) for Forma animations, organized by Material 3 duration tiers. */
object FormaDurations {
    /** Duration token `Short1` (50 ms). */
    const val Short1: Int = 50
    /** Duration token `Short2` (100 ms). */
    const val Short2: Int = 100
    /** Duration token `Short3` (150 ms). */
    const val Short3: Int = 150
    /** Duration token `Short4` (200 ms). */
    const val Short4: Int = 200
    /** Duration token `Medium1` (250 ms). */
    const val Medium1: Int = 250
    /** Duration token `Medium2` (300 ms). */
    const val Medium2: Int = 300
    /** Duration token `Medium3` (350 ms). */
    const val Medium3: Int = 350
    /** Duration token `Medium4` (400 ms). */
    const val Medium4: Int = 400
    /** Duration token `Long1` (450 ms). */
    const val Long1: Int = 450
    /** Duration token `Long2` (500 ms). */
    const val Long2: Int = 500
    /** Duration token `Long3` (550 ms). */
    const val Long3: Int = 550
    /** Duration token `Long4` (600 ms). */
    const val Long4: Int = 600
    /** Duration token `ExtraLong1` (700 ms). */
    const val ExtraLong1: Int = 700
    /** Duration token `ExtraLong2` (800 ms). */
    const val ExtraLong2: Int = 800
    /** Duration token `ExtraLong3` (900 ms). */
    const val ExtraLong3: Int = 900
    /** Duration token `ExtraLong4` (1000 ms). */
    const val ExtraLong4: Int = 1000
}

/** Cubic-bezier easing curves matching Material 3 Expressive motion tokens. */
object FormaEasing {
    /** Emphasized curve for expressive transitions. */
    val Emphasized: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    /** Emphasized curve for elements leaving the screen. */
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    /** Emphasized curve for elements entering the screen. */
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    /** Standard curve for small, utility transitions. */
    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    /** Standard curve for elements leaving. */
    val StandardAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    /** Standard curve for elements entering. */
    val StandardDecelerate: Easing = CubicBezierEasing(0f, 0f, 0f, 1f)
    /** Constant speed, for looping ambient animations. */
    val Linear: Easing = CubicBezierEasing(0f, 0f, 1f, 1f)
}

/**
 * Non-composable animation specs using fixed spring/tween parameters.
 *
 * Use these in contexts where `MaterialTheme.motionScheme` is unavailable
 * (e.g. `LaunchedEffect`, non-composable builders). For composable contexts prefer [FormaMotion].
 */
object FormaStaticMotion {
    /** Default spring for position and size changes. */
    fun <T> spatialDefault(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f)

    /** Quick spring for small spatial changes. */
    fun <T> spatialFast(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = 800f)

    /** Slow spring for large spatial changes. */
    fun <T> spatialSlow(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 200f)

    /** Default spring for color and alpha changes. */
    fun <T> effectsDefault(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 1600f)

    /** Quick spring for color and alpha changes. */
    fun <T> effectsFast(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 3800f)

    /** Slow spring for color and alpha changes. */
    fun <T> effectsSlow(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 800f)

    /** Tween for the spatial part of an entering screen. */
    fun <T> screenEnter(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Long2, easing = FormaEasing.Emphasized)

    /** Tween for the spatial part of an exiting screen. */
    fun <T> screenExit(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Medium4, easing = FormaEasing.EmphasizedAccelerate)

    /** Tween for fade and color of an entering screen. */
    fun <T> screenEnterEffects(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Medium4, easing = FormaEasing.EmphasizedDecelerate)

    /** Tween for fade and color of an exiting screen. */
    fun <T> screenExitEffects(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Short4, easing = FormaEasing.EmphasizedAccelerate)

    /** Linear tween of [durationMillis] for looping ambient animations. */
    fun <T> ambientLoop(durationMillis: Int): FiniteAnimationSpec<T> =
        tween(durationMillis, easing = FormaEasing.Linear)
}

/**
 * Composable animation spec factory that delegates to [MaterialTheme.motionScheme].
 *
 * Provides semantic animation presets (spatial, effects, screen transitions, shape morphs)
 * that automatically adapt to the current Material 3 Expressive motion tokens.
 */
object FormaMotion {
    /** Default spec for position and size changes (from the motion scheme). */
    @Composable
    fun <T> spatialDefault(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultSpatialSpec()

    /** Quick spec for small spatial changes. */
    @Composable
    fun <T> spatialFast(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastSpatialSpec()

    /** Slow spec for large spatial changes. */
    @Composable
    fun <T> spatialSlow(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowSpatialSpec()

    /** Default spec for color and alpha changes. */
    @Composable
    fun <T> effectsDefault(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultEffectsSpec()

    /** Quick spec for color and alpha changes. */
    @Composable
    fun <T> effectsFast(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastEffectsSpec()

    /** Slow spec for color and alpha changes. */
    @Composable
    fun <T> effectsSlow(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowEffectsSpec()

    /** Spatial spec for list items appearing. */
    @Composable
    fun <T> listItemEnter(): FiniteAnimationSpec<T> = spatialDefault()

    /** Effects spec for list items appearing. */
    @Composable
    fun <T> listItemEnterEffects(): FiniteAnimationSpec<T> = effectsDefault()

    /** Spatial spec for list items disappearing. */
    @Composable
    fun <T> listItemExit(): FiniteAnimationSpec<T> = spatialFast()

    /** Effects spec for list items disappearing. */
    @Composable
    fun <T> listItemExitEffects(): FiniteAnimationSpec<T> = effectsFast()

    /** Spatial spec for dialogs appearing. */
    @Composable
    fun <T> dialogEnter(): FiniteAnimationSpec<T> = spatialDefault()

    /** Effects spec for dialogs appearing. */
    @Composable
    fun <T> dialogEnterEffects(): FiniteAnimationSpec<T> = effectsDefault()

    /** Spatial spec for dialogs disappearing. */
    @Composable
    fun <T> dialogExit(): FiniteAnimationSpec<T> = spatialFast()

    /** Effects spec for dialogs disappearing. */
    @Composable
    fun <T> dialogExitEffects(): FiniteAnimationSpec<T> = effectsFast()

    /** Spatial spec for press feedback (scale, corner). */
    @Composable
    fun <T> pressFeedback(): FiniteAnimationSpec<T> = spatialFast()

    /** Effects spec for press feedback. */
    @Composable
    fun <T> pressFeedbackEffects(): FiniteAnimationSpec<T> = effectsFast()

    /** Spec for shape morphing. */
    @Composable
    fun <T> shapeMorph(): FiniteAnimationSpec<T> = spatialFast()

    /** Slower spec for large shape morphs. */
    @Composable
    fun <T> shapeMorphSlow(): FiniteAnimationSpec<T> = spatialSlow()

    /** Spatial spec for screen transitions. */
    @Composable
    fun <T> screenTransition(): FiniteAnimationSpec<T> = FormaStaticMotion.screenEnter()

    /** Effects spec for screen transitions. */
    @Composable
    fun <T> screenTransitionEffects(): FiniteAnimationSpec<T> = FormaStaticMotion.screenEnterEffects()

    /** Spec for color changes. */
    @Composable
    fun <T> colorChange(): FiniteAnimationSpec<T> = effectsDefault()

    /** Spec for elevation changes. */
    @Composable
    fun <T> elevationChange(): FiniteAnimationSpec<T> = effectsFast()
}
