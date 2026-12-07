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
    const val Short1: Int = 50
    const val Short2: Int = 100
    const val Short3: Int = 150
    const val Short4: Int = 200
    const val Medium1: Int = 250
    const val Medium2: Int = 300
    const val Medium3: Int = 350
    const val Medium4: Int = 400
    const val Long1: Int = 450
    const val Long2: Int = 500
    const val Long3: Int = 550
    const val Long4: Int = 600
    const val ExtraLong1: Int = 700
    const val ExtraLong2: Int = 800
    const val ExtraLong3: Int = 900
    const val ExtraLong4: Int = 1000
}

/** Cubic-bezier easing curves matching Material 3 Expressive motion tokens. */
object FormaEasing {
    val Emphasized: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val StandardAccelerate: Easing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val StandardDecelerate: Easing = CubicBezierEasing(0f, 0f, 0f, 1f)
    val Linear: Easing = CubicBezierEasing(0f, 0f, 1f, 1f)
}

/**
 * Non-composable animation specs using fixed spring/tween parameters.
 *
 * Use these in contexts where `MaterialTheme.motionScheme` is unavailable
 * (e.g. `LaunchedEffect`, non-composable builders). For composable contexts prefer [FormaMotion].
 */
object FormaStaticMotion {
    fun <T> spatialDefault(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 380f)

    fun <T> spatialFast(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = 800f)

    fun <T> spatialSlow(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> effectsDefault(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 1600f)

    fun <T> effectsFast(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 3800f)

    fun <T> effectsSlow(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 1f, stiffness = 800f)

    fun <T> screenEnter(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Long2, easing = FormaEasing.Emphasized)

    fun <T> screenExit(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Medium4, easing = FormaEasing.EmphasizedAccelerate)

    fun <T> screenEnterEffects(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Medium4, easing = FormaEasing.EmphasizedDecelerate)

    fun <T> screenExitEffects(): FiniteAnimationSpec<T> =
        tween(FormaDurations.Short4, easing = FormaEasing.EmphasizedAccelerate)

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
    @Composable
    fun <T> spatialDefault(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultSpatialSpec()

    @Composable
    fun <T> spatialFast(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastSpatialSpec()

    @Composable
    fun <T> spatialSlow(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowSpatialSpec()

    @Composable
    fun <T> effectsDefault(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultEffectsSpec()

    @Composable
    fun <T> effectsFast(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastEffectsSpec()

    @Composable
    fun <T> effectsSlow(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowEffectsSpec()

    @Composable
    fun <T> listItemEnter(): FiniteAnimationSpec<T> = spatialDefault()

    @Composable
    fun <T> listItemEnterEffects(): FiniteAnimationSpec<T> = effectsDefault()

    @Composable
    fun <T> listItemExit(): FiniteAnimationSpec<T> = spatialFast()

    @Composable
    fun <T> listItemExitEffects(): FiniteAnimationSpec<T> = effectsFast()

    @Composable
    fun <T> dialogEnter(): FiniteAnimationSpec<T> = spatialDefault()

    @Composable
    fun <T> dialogEnterEffects(): FiniteAnimationSpec<T> = effectsDefault()

    @Composable
    fun <T> dialogExit(): FiniteAnimationSpec<T> = spatialFast()

    @Composable
    fun <T> dialogExitEffects(): FiniteAnimationSpec<T> = effectsFast()

    @Composable
    fun <T> pressFeedback(): FiniteAnimationSpec<T> = spatialFast()

    @Composable
    fun <T> pressFeedbackEffects(): FiniteAnimationSpec<T> = effectsFast()

    @Composable
    fun <T> shapeMorph(): FiniteAnimationSpec<T> = spatialFast()

    @Composable
    fun <T> shapeMorphSlow(): FiniteAnimationSpec<T> = spatialSlow()

    @Composable
    fun <T> screenTransition(): FiniteAnimationSpec<T> = FormaStaticMotion.screenEnter()

    @Composable
    fun <T> screenTransitionEffects(): FiniteAnimationSpec<T> = FormaStaticMotion.screenEnterEffects()

    @Composable
    fun <T> colorChange(): FiniteAnimationSpec<T> = effectsDefault()

    @Composable
    fun <T> elevationChange(): FiniteAnimationSpec<T> = effectsFast()
}
