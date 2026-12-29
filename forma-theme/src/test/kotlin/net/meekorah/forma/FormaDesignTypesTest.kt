/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */
package net.meekorah.forma

import net.meekorah.forma.color.FormaDarkColorScheme
import net.meekorah.forma.color.FormaLightColorScheme
import net.meekorah.forma.color.toFormaColors
import net.meekorah.forma.shape.formaShapes
import net.meekorah.forma.shape.toFormaShapeSet
import net.meekorah.forma.typography.formaTypography
import net.meekorah.forma.typography.toFormaTextStyles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class FormaDesignTypesTest {

    @Test
    fun colorRolesAreCopiedFromTheColorScheme() {
        val scheme = FormaLightColorScheme
        val colors = scheme.toFormaColors()

        assertEquals(scheme.primary, colors.primary)
        assertEquals(scheme.onErrorContainer, colors.onErrorContainer)
        assertEquals(scheme.surfaceContainerHighest, colors.surfaceContainerHighest)
        assertEquals(scheme.tertiaryFixedDim, colors.tertiaryFixedDim)
        assertEquals(scheme.onSecondaryFixedVariant, colors.onSecondaryFixedVariant)
    }

    @Test
    fun lightAndDarkSchemesMapToDifferentRoles() {
        assertNotEquals(FormaLightColorScheme.toFormaColors().surface, FormaDarkColorScheme.toFormaColors().surface)
    }

    @Test
    fun textStylesIncludeBaseAndEmphasizedRoles() {
        val typography = formaTypography(scale = 1.2f)
        val styles = typography.toFormaTextStyles()

        assertEquals(typography.bodyLarge, styles.bodyLarge)
        assertEquals(typography.labelSmallEmphasized, styles.labelSmallEmphasized)
        assertEquals(typography.displayLarge.fontSize, styles.displayLarge.fontSize)
    }

    @Test
    fun shapeSetFollowsTheRoundnessScale() {
        val shapes = formaShapes(roundness = 12)
        val set = shapes.toFormaShapeSet()

        assertEquals(shapes.extraLarge, set.extraLarge)
        assertEquals(shapes.extraExtraLarge, set.extraExtraLarge)
        assertNotEquals(formaShapes(roundness = 32).toFormaShapeSet().large, set.large)
    }
}
