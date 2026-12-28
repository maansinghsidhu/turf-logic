package com.northfield.turflogic.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class TurfExtendedPalette(
    val harvestBrass: Color,
    val onHarvestBrass: Color,
    val soilPrimeTeal: Color,
    val warningAmber: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val dangerRed: Color,
    val dialTrack: Color,
)

val LocalTurfPalette = staticCompositionLocalOf {
    TurfExtendedPalette(
        harvestBrass = Color(0xFFC68B2C),
        onHarvestBrass = Color(0xFF1A1405),
        soilPrimeTeal = Color(0xFF2D6A74),
        warningAmber = Color(0xFF7D4B00),
        warningContainer = Color(0xFFF6E3BA),
        onWarningContainer = Color(0xFF362100),
        dangerRed = Color(0xFFB3261E),
        dialTrack = Color(0xFFD5E2D0),
    )
}
