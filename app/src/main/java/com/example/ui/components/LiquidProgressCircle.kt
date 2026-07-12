package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TextGray
import kotlinx.coroutines.flow.SharedFlow
import kotlin.math.sin

@Composable
fun LiquidProgressCircle(
    currentMl: Int,
    goalMl: Int,
    additionEvent: SharedFlow<Int>,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 220.dp
) {
    val progress = if (goalMl > 0) currentMl.toFloat() / goalMl.toFloat() else 0f
    // Smooth progress level animation
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1.2f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LiquidLevel"
    )

    // Wave amplitude excitation animation upon additions
    var targetAmplitude by remember { mutableFloatStateOf(8f) }
    val waveAmplitude by animateFloatAsState(
        targetValue = targetAmplitude,
        animationSpec = if (targetAmplitude > 8f) {
            // Excited animation when added
            spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessVeryLow)
        } else {
            // Calm wave animation
            tween(1500)
        },
        finishedListener = {
            if (targetAmplitude > 8f) {
                targetAmplitude = 8f // return to calm wave
            }
        },
        label = "WaveAmplitude"
    )

    // Collect addition events to excite the liquid wave amplitude
    LaunchedEffect(additionEvent) {
        additionEvent.collect { amount ->
            // Excite wave based on amount added
            targetAmplitude = 25f + (amount / 10f) // larger additions = bigger waves
        }
    }

    // Continuous wave oscillation phase
    val infiniteTransition = rememberInfiniteTransition(label = "WavePhaseTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WavePhase"
    )

    // Secondary wave phase for cross wave effect
    val secondaryWavePhase by infiniteTransition.animateFloat(
        initialValue = Math.PI.toFloat(),
        targetValue = 3f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SecondaryWavePhase"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2f, height / 2f)

            // Outer ring parameters (similar to 12px stroke on 256px box)
            val strokeWidthPx = 10.dp.toPx()
            val outerRingRadius = (width / 2f) - (strokeWidthPx / 2f)

            // 1. Draw outer circle border ring (the track)
            drawCircle(
                color = backgroundColor, // CardSurface / #1A1D24
                radius = outerRingRadius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidthPx)
            )

            // 2. Draw active progress sweep arc
            val sweepAngle = (animatedProgress * 360f).coerceAtMost(360f)
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - outerRingRadius, center.y - outerRingRadius),
                size = androidx.compose.ui.geometry.Size(outerRingRadius * 2, outerRingRadius * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidthPx,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // 3. Inner Liquid Flask (approx 76% of total width)
            val innerRadius = (width / 2f) * 0.76f

            // Inner clipping path to keep liquid inside the inner flask
            val clipPath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(center, innerRadius))
            }

            clipPath(clipPath) {
                // Background of the flask
                drawCircle(color = backgroundColor, radius = innerRadius, center = center)

                // Determine water line Y coordinate (from bottom of the inner flask to top)
                val innerDiameter = innerRadius * 2
                val innerTopY = center.y - innerRadius
                val waterLineY = innerTopY + innerDiameter * (1f - animatedProgress.coerceAtMost(1.1f))

                if (animatedProgress > 0f) {
                    // Draw Secondary Liquid Wave (background layer for volume depth)
                    val secondaryWavePath = Path().apply {
                        val firstY = waterLineY + waveAmplitude * 0.7f * sin(0f + secondaryWavePhase)
                        moveTo(center.x - innerRadius, firstY)
                        for (x in (center.x - innerRadius).toInt()..(center.x + innerRadius).toInt()) {
                            val relativeX = x - (center.x - innerRadius)
                            val waveY = waterLineY + waveAmplitude * 0.7f * sin((relativeX / innerDiameter) * 2f * Math.PI.toFloat() * 1.2f + secondaryWavePhase)
                            lineTo(x.toFloat(), waveY)
                        }
                        lineTo(center.x + innerRadius, center.y + innerRadius)
                        lineTo(center.x - innerRadius, center.y + innerRadius)
                        close()
                    }
                    drawPath(
                        path = secondaryWavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                secondaryColor.copy(alpha = 0.5f),
                                primaryColor.copy(alpha = 0.2f)
                            ),
                            startY = waterLineY - 10.dp.toPx(),
                            endY = center.y + innerRadius
                        )
                    )

                    // Draw Primary Liquid Wave
                    val primaryWavePath = Path().apply {
                        val firstY = waterLineY + waveAmplitude * sin(0f + wavePhase)
                        moveTo(center.x - innerRadius, firstY)
                        for (x in (center.x - innerRadius).toInt()..(center.x + innerRadius).toInt()) {
                            val relativeX = x - (center.x - innerRadius)
                            // Combine two sine waves for organic liquid movement
                            val waveY = waterLineY + waveAmplitude * sin((relativeX / innerDiameter) * 2f * Math.PI.toFloat() * 1.5f + wavePhase)
                            lineTo(x.toFloat(), waveY)
                        }
                        lineTo(center.x + innerRadius, center.y + innerRadius)
                        lineTo(center.x - innerRadius, center.y + innerRadius)
                        close()
                    }
                    drawPath(
                        path = primaryWavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor,
                                secondaryColor.copy(alpha = 0.6f)
                            ),
                            startY = waterLineY - 20.dp.toPx(),
                            endY = center.y + innerRadius
                        )
                    )
                }
            }
        }

        // Center typography (real-time progress, e.g., "1250 ml")
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${currentMl} ml",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            val percent = if (goalMl > 0) (currentMl * 100) / goalMl else 0
            Text(
                text = "$percent%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = primaryColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Objectif: ${goalMl / 1000}L",
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                color = TextGray
            )
        }
    }
}
