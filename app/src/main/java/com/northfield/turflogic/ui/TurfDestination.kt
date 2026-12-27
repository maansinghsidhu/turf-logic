package com.northfield.turflogic.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.ui.graphics.vector.ImageVector
import com.northfield.turflogic.R

enum class TurfDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
) {
    DIAL("dial", R.string.nav_dial, Icons.Default.Speed, "nav_dial"),
    ALMANAC("almanac", R.string.nav_almanac, Icons.Default.CalendarMonth, "nav_almanac"),
    FIELD_KEY("field_key", R.string.nav_field_key, Icons.Default.Grass, "nav_field_key"),
    SETTINGS("settings", R.string.nav_settings, Icons.Default.Settings, "nav_settings"),
}
