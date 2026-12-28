package com.northfield.turflogic.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.turflogic.R
import com.northfield.turflogic.ui.theme.LocalTurfPalette
import com.northfield.turflogic.ui.theme.TurfExtendedPalette
import com.northfield.turflogic.ui.theme.TurfMonoStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val DIAL_START_ANGLE = 135f
private const val DIAL_SWEEP_ANGLE = 270f
private const val MAX_TARGET_N = 1.50
private const val STEP_N = 0.05

@Composable
fun NpkSpreaderDialCanvas(
    targetNPer1000: Double,
    annualCapFraction: Float,
    projectedAnnualN: Double,
    maxAnnualN: Double,
    isCapExceeded: Boolean,
    isNearCapWarning: Boolean,
    spreaderSetting: String,
    useMetric: Boolean,
    onTargetNChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTurfPalette.current
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    val animatedTarget by animateFloatAsState(
        targetValue = (targetNPer1000 / MAX_TARGET_N).toFloat().coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 500f),
        label = "dialTarget",
    )
    val animatedBudget by animateFloatAsState(
        targetValue = annualCapFraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 380f),
        label = "annualBudget",
    )
    val budgetRingColor = when {
        isCapExceeded -> palette.dangerRed
        isNearCapWarning -> palette.harvestBrass
        else -> colors.primary
    }
    var lastHapticStep by remember { mutableDoubleStateOf(targetNPer1000) }
    val dialDescription = stringResource(
        R.string.dial_canvas_a11y,
        String.format(Locale.US, "%.2f", targetNPer1000),
        spreaderSetting,
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.defaultMinSize(minWidth = 248.dp, minHeight = 248.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .size(248.dp)
                    .testTag("dial_canvas")
                    .semantics { contentDescription = dialDescription }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val snapped = snapDialAngle(
                                pos = change.position,
                                width = size.width.toFloat(),
                                height = size.height.toFloat(),
                            )
                            if (snapped != null && snapped != lastHapticStep) {
                                lastHapticStep = snapped
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTargetNChange(snapped)
                            }
                        }
                    },
            ) {
                drawDialGeometry(
                    animatedTarget = animatedTarget,
                    animatedBudget = animatedBudget,
                    dialColors = DialColors(
                        palette = palette,
                        primaryColor = colors.primary,
                        budgetRingColor = budgetRingColor,
                        majorTickColor = colors.onSurfaceVariant,
                        minorTickColor = colors.outlineVariant,
                    ),
                )
            }
            DialCenterReadout(
                targetNPer1000 = targetNPer1000,
                projectedAnnualN = projectedAnnualN,
                maxAnnualN = maxAnnualN,
                useMetric = useMetric,
                budgetRingColor = budgetRingColor,
            )
        }
        DialStepperRow(
            targetNPer1000 = targetNPer1000,
            spreaderSetting = spreaderSetting,
            haptics = haptics,
            onTargetNChange = onTargetNChange,
        )
    }
}

private fun snapDialAngle(pos: Offset, width: Float, height: Float): Double? {
    val dx = pos.x - width / 2f
    val dy = pos.y - height / 2f
    var angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    if (angleDeg < 0f) angleDeg += 360f
    val relative = (angleDeg - DIAL_START_ANGLE + 360f) % 360f
    return if (relative <= DIAL_SWEEP_ANGLE) {
        val rawN = (relative / DIAL_SWEEP_ANGLE) * MAX_TARGET_N
        ((rawN / STEP_N).roundToInt() * STEP_N).coerceIn(0.05, MAX_TARGET_N)
    } else {
        null
    }
}

private data class DialColors(
    val palette: TurfExtendedPalette,
    val primaryColor: Color,
    val budgetRingColor: Color,
    val majorTickColor: Color,
    val minorTickColor: Color,
)

private fun DrawScope.drawDialGeometry(
    animatedTarget: Float,
    animatedBudget: Float,
    dialColors: DialColors,
) {
    val palette = dialColors.palette
    val primaryColor = dialColors.primaryColor
    val budgetRingColor = dialColors.budgetRingColor
    val majorTickColor = dialColors.majorTickColor
    val minorTickColor = dialColors.minorTickColor
    val outerStroke = 18.dp.toPx()
    val innerStroke = 10.dp.toPx()
    val pad = outerStroke / 2f + 10.dp.toPx()
    val outerTopLeft = Offset(pad, pad)
    val outerSize = Size(size.width - pad * 2f, size.height - pad * 2f)

    drawArc(
        color = palette.dialTrack,
        startAngle = DIAL_START_ANGLE,
        sweepAngle = DIAL_SWEEP_ANGLE,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
    )
    drawArc(
        color = primaryColor,
        startAngle = DIAL_START_ANGLE,
        sweepAngle = DIAL_SWEEP_ANGLE * animatedTarget,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
    )

    val radius = outerSize.width / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    for (i in 0..15) {
        val rad = (DIAL_START_ANGLE + DIAL_SWEEP_ANGLE * (i / 15f)) * (PI / 180.0)
        val tickInner = radius - outerStroke / 2f - 6.dp.toPx()
        val tickOuter = radius - outerStroke / 2f - 1.dp.toPx()
        val isMajor = i % 5 == 0
        drawLine(
            color = if (isMajor) majorTickColor else minorTickColor,
            start = Offset(center.x + (tickInner * cos(rad)).toFloat(), center.y + (tickInner * sin(rad)).toFloat()),
            end = Offset(center.x + (tickOuter * cos(rad)).toFloat(), center.y + (tickOuter * sin(rad)).toFloat()),
            strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    val innerInset = outerStroke + 18.dp.toPx()
    val innerTopLeft = Offset(pad + innerInset, pad + innerInset)
    val innerSize = Size(
        (outerSize.width - innerInset * 2f).coerceAtLeast(24f),
        (outerSize.height - innerInset * 2f).coerceAtLeast(24f),
    )
    drawArc(
        color = palette.dialTrack.copy(alpha = 0.65f),
        startAngle = DIAL_START_ANGLE,
        sweepAngle = DIAL_SWEEP_ANGLE,
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
    )
    drawArc(
        color = budgetRingColor,
        startAngle = DIAL_START_ANGLE,
        sweepAngle = DIAL_SWEEP_ANGLE * animatedBudget,
        useCenter = false,
        topLeft = innerTopLeft,
        size = innerSize,
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
    )

    val handleRad = (DIAL_START_ANGLE + DIAL_SWEEP_ANGLE * animatedTarget) * (PI / 180.0)
    val handlePos = Offset(
        center.x + (radius * cos(handleRad)).toFloat(),
        center.y + (radius * sin(handleRad)).toFloat(),
    )
    drawCircle(color = palette.harvestBrass, radius = 11.dp.toPx(), center = handlePos)
    drawCircle(color = Color.White, radius = 5.dp.toPx(), center = handlePos)
}

@Composable
private fun DialCenterReadout(
    targetNPer1000: Double,
    projectedAnnualN: Double,
    maxAnnualN: Double,
    useMetric: Boolean,
    budgetRingColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 36.dp),
    ) {
        Text(
            text = stringResource(R.string.dial_target_n_label),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Text(
            text = if (useMetric) {
                String.format(Locale.US, "%.2f kg", targetNPer1000 * 0.488243)
            } else {
                String.format(Locale.US, "%.2f lb", targetNPer1000)
            },
            style = TurfMonoStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            color = colors.onSurface,
            modifier = Modifier.testTag("txt_target_n_value"),
        )
        Text(
            text = stringResource(
                if (useMetric) R.string.unit_n_per_100_sqm else R.string.unit_n_per_1000_sqft,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(
                R.string.dial_annual_budget_fmt,
                String.format(Locale.US, "%.2f", projectedAnnualN),
                String.format(Locale.US, "%.1f", maxAnnualN),
            ),
            style = TurfMonoStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
            color = budgetRingColor,
        )
    }
}

@Composable
private fun DialStepperRow(
    targetNPer1000: Double,
    spreaderSetting: String,
    haptics: HapticFeedback,
    onTargetNChange: (Double) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val palette = LocalTurfPalette.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(
            onClick = {
                val next = (targetNPer1000 - STEP_N).coerceAtLeast(0.05)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTargetNChange((next * 20.0).roundToInt() / 20.0)
            },
            modifier = Modifier.size(48.dp).testTag("btn_target_n_minus"),
        ) {
            Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.cd_decrease_target_n))
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(min = 120.dp),
        ) {
            Text(
                text = stringResource(R.string.dial_spreader_setting_label),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = spreaderSetting,
                style = TurfMonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                color = palette.warningAmber,
                modifier = Modifier.testTag("txt_spreader_setting"),
            )
        }
        FilledTonalIconButton(
            onClick = {
                val next = (targetNPer1000 + STEP_N).coerceAtMost(MAX_TARGET_N)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTargetNChange((next * 20.0).roundToInt() / 20.0)
            },
            modifier = Modifier.size(48.dp).testTag("btn_target_n_plus"),
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_increase_target_n))
        }
    }
}
