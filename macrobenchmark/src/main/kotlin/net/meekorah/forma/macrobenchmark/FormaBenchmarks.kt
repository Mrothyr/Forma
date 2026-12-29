/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma.macrobenchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Macrobenchmarks of the Forma Settings sample app (build type `benchmark`).
 *
 * The scroll benchmarks measure frame times (jank) of the long contact list and the component catalog;
 * the startup benchmark measures the cold start. Run on a physical device, not an emulator:
 * `./gradlew :macrobenchmark:connectedBenchmarkAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
class FormaBenchmarks {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    /** Cold start of the app with its default screen. */
    @Test
    fun startup() = benchmarkRule.measureRepeated(
        packageName = PackageName,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.Partial(),
        startupMode = StartupMode.COLD,
        iterations = Iterations
    ) {
        pressHome()
        startActivityAndWait()
    }

    /** Scrolling the 1000-entry contact list with avatars (the most expensive list of the library). */
    @Test
    fun scrollContactList() = scrollBenchmark(target = "contacts")

    /** Scrolling the component catalog (every component, with their different layouts). */
    @Test
    fun scrollCatalog() = scrollBenchmark(target = "catalog")

    private fun scrollBenchmark(target: String) = benchmarkRule.measureRepeated(
        packageName = PackageName,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Partial(),
        startupMode = StartupMode.WARM,
        iterations = Iterations,
        setupBlock = {
            pressHome()
            startActivityAndWait { intent -> intent.putExtra(ExtraTarget, target) }
        }
    ) {
        val list = device.findObject(By.scrollable(true))
        list.setGestureMargin(device.displayWidth / 5)
        repeat(FlingsPerIteration) {
            list.fling(Direction.DOWN)
            device.waitForIdle()
        }
        repeat(FlingsPerIteration) {
            list.fling(Direction.UP)
            device.waitForIdle()
        }
    }

    private companion object {
        const val PackageName = "net.meekorah.forma.sample"
        const val ExtraTarget = "forma.benchmark.target"
        const val Iterations = 5
        const val FlingsPerIteration = 4
    }
}
