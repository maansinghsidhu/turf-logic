package com.northfield.turflogic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.turflogic.R
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import com.northfield.turflogic.ui.theme.TurfMonoStyle

private const val MIN_SOIL_F = 35f
private const val MAX_SOIL_F = 95f

@Composable
fun SoilTempGaugeCanvas(
    soilTempF: Double,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTurfPalette.current
    val colors = MaterialTheme.colorScheme
    val fraction = ((soilTempF.toFloat() - MIN_SOIL_F) / (MAX_SOIL_F - MIN_SOIL_F)).coerceIn(0f, 1f)
    val f55 = (55f - MIN_SOIL_F) / (MAX_SOIL_F - MIN_SOIL_F)
    val f70 = (70f - MIN_SOIL_F) / (MAX_SOIL_F - MIN_SOIL_F)
    val f85 = (85f - MIN_SOIL_F) / (MAX_SOIL_F - MIN_SOIL_F)

    val a11yText = stringResource(R.string.soil_gauge_a11y, soilTempF.toInt())

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .testTag("soil_temp_gauge_canvas")
                .semantics { contentDescription = a11yText },
        ) {
            val barTop = size.height * 0.35f
            val barHeight = 12.dp.toPx()
            val barWidth = size.width

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        palette.soilPrimeTeal,
                        colors.primary,
                        palette.harvestBrass,
                        palette.dangerRed,
                    ),
                ),
                topLeft = Offset(0f, barTop),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )

            listOf(f55, f70, f85).forEach { markerFrac ->
                val x = barWidth * markerFrac
                drawLine(
                    color = colors.onSurface,
                    start = Offset(x, barTop - 5.dp.toPx()),
                    end = Offset(x, barTop + barHeight + 5.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                )
            }

            val pointerX = barWidth * fraction
            drawCircle(
                color = colors.onSurface,
                radius = 9.dp.toPx(),
                center = Offset(pointerX, barTop + barHeight / 2f),
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(pointerX, barTop + barHeight / 2f),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "35°F",
                style = TurfMonoStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                color = colors.onSurfaceVariant,
            )
            Text(
                text = "55°F",
                style = TurfMonoStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                color = colors.primary,
            )
            Text(
                text = "70°F",
                style = TurfMonoStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                color = palette.harvestBrass,
            )
            Text(
                text = "85°F+",
                style = TurfMonoStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                color = palette.dangerRed,
            )
        }
    }
}
