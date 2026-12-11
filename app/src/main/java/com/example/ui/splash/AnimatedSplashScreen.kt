package com.example.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliTealPrimary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AnimatedSplashScreen(
    onFinished: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fishOrbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val floodProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(1850L)
        floodProgress.animateTo(
            targetValue = 1.12f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val density = LocalDensity.current
    val orbitRadiusPx = with(density) { 118.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MiliTealGlow,
                        Color(0xFF7FD1D8),
                        MiliTealPrimary,
                        Color(0xFF33A3AC)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Stationary Lotus flower centered on water surface with 4 fish swimming in orbit around it
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.systemBarsPadding()
        ) {
            Box(
                modifier = Modifier.size(310.dp),
                contentAlignment = Alignment.Center
            ) {
                // Subtle water ripple ring guiding the circular swim path
                Canvas(modifier = Modifier.size(252.dp)) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.22f),
                        radius = size.minDimension / 2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }

                // 4 fish evenly spaced at 90-degree intervals swimming counter-clockwise around the stationary Lotus.
                // mili_fish.png faces bottom-left (~145 deg in screen coordinates);
                // counter-clockwise tangent at `angleDeg` is `angleDeg - 90f`,
                // so rotationZ = (angleDeg - 90f) - 145f = angleDeg + 125f.
                val fishOffsets = listOf(0f, 90f, 180f, 270f)
                fishOffsets.forEachIndexed { index, offsetDeg ->
                    val currentAngleDeg = (offsetDeg - orbitAngle + 360f) % 360f
                    val rad = Math.toRadians(currentAngleDeg.toDouble())
                    val xPx = (orbitRadiusPx * cos(rad)).roundToInt()
                    val yPx = (orbitRadiusPx * sin(rad)).roundToInt()
                    val tangentRotation = currentAngleDeg + 125f

                    Image(
                        painter = painterResource(id = R.drawable.mili_fish),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .size(if (index % 2 == 0) 56.dp else 48.dp)
                            .graphicsLayer {
                                rotationZ = tangentRotation
                            }
                    )
                }

                // Stationary Lotus flower & lily pads in the center (zero rotation)
                Image(
                    painter = painterResource(id = R.drawable.mili_lotus),
                    contentDescription = "Mili Lotus Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(164.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Mili",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
            Text(
                text = "UM Smart Campus Water & Sanitation",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Rising Water-Wave Flood Transition from bottom to top
        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = floodProgress.value
            if (progress > 0f) {
                val width = size.width
                val height = size.height
                val baseWaterTop = height * (1f - progress)
                val waveAmplitude = 24.dp.toPx() * (1f - (progress - 0.85f).coerceAtLeast(0f) / 0.27f)

                val foamPath = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, baseWaterTop - 16.dp.toPx())
                    val steps = 40
                    for (i in 0..steps) {
                        val x = width * (i.toFloat() / steps)
                        val y = (baseWaterTop - 16.dp.toPx()) +
                            sin((x / width) * 3.2f * PI + wavePhase).toFloat() * waveAmplitude
                        lineTo(x, y)
                    }
                    lineTo(width, height)
                    close()
                }
                drawPath(path = foamPath, color = MiliTealLight)

                val oceanPath = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, baseWaterTop)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = width * (i.toFloat() / steps)
                        val y = baseWaterTop +
                            sin((x / width) * 3.2f * PI + wavePhase + 0.7f).toFloat() * waveAmplitude
                        lineTo(x, y)
                    }
                    lineTo(width, height)
                    close()
                }
                drawPath(path = oceanPath, color = MiliDeepOcean)
            }
        }
    }
}
