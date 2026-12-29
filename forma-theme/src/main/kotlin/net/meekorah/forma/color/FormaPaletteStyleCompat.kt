@file:Suppress("DEPRECATION")
/*
 * Copyright (c) 2025-present Meekorah Contributors
 * SPDX-License-Identifier: BSD-3-Clause
 */

package net.meekorah.forma.color

/** Deprecated alias of [net.meekorah.forma.FormaPaletteStyle]. */
@Deprecated(
    "Moved to net.meekorah.forma.FormaPaletteStyle",
    replaceWith = ReplaceWith("net.meekorah.forma.FormaPaletteStyle")
)
typealias FormaPaletteStyle = net.meekorah.forma.FormaPaletteStyle

/** Deprecated forwarder to [net.meekorah.forma.formaPaletteStyleFromId]. */
@Deprecated(
    "Moved to net.meekorah.forma.formaPaletteStyleFromId",
    replaceWith = ReplaceWith("net.meekorah.forma.formaPaletteStyleFromId(id)", "net.meekorah.forma.formaPaletteStyleFromId")
)
fun formaPaletteStyleFromId(id: String?): net.meekorah.forma.FormaPaletteStyle =
    net.meekorah.forma.formaPaletteStyleFromId(id)
