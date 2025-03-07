package com.ardakazanci.customprogresscomponent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ardakazanci.customprogresscomponent.ui.theme.CustomProgressComponentTheme
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomProgressComponentTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    InfinityProgressComponent(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}


@Composable
fun InfinityProgressComponent(modifier: Modifier = Modifier) {
    var strokeWidth by remember { mutableFloatStateOf(8f) }
    var segmentFactor by remember { mutableFloatStateOf(0.2f) }

    val infiniteTransition = rememberInfiniteTransition()
    val animatedProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(modifier = modifier.fillMaxSize()) {
        InfinityProgress(
            strokeWidth = strokeWidth,
            segmentFactor = segmentFactor,
            animatedProgress = animatedProgress,
            modifier = Modifier.weight(1f)
        )
        ProgressSettingsSliders(
            strokeWidth = strokeWidth,
            onStrokeWidthChange = { strokeWidth = it },
            segmentFactor = segmentFactor,
            onSegmentFactorChange = { segmentFactor = it },
            modifier = Modifier
        )
    }
}

@Composable
private fun InfinityProgress(
    strokeWidth: Float,
    segmentFactor: Float,
    animatedProgress: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.wrapContentSize()) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .drawWithCache {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = min(size.width, size.height) * 0.25f
                    val steps = 200

                    // canvas with remember ?
                    val pathPoints = List(steps + 1) { i ->
                        val t = i * (2 * PI / steps)
                        val denominator = sin(t).pow(2) + 1
                        val infinityX = (sqrt(2.0) * cos(t) / denominator).toFloat()
                        val infinityY = (sqrt(2.0) * cos(t) * sin(t) / denominator).toFloat()
                        Offset(center.x + infinityX * radius, center.y + infinityY * radius)
                    }


                    val basePath = Path().apply {
                        moveTo(pathPoints.first().x, pathPoints.first().y)
                        pathPoints.drop(1).forEach { lineTo(it.x, it.y) }
                    }


                    val gradientBrush = Brush.sweepGradient(
                        colors = listOf(Color.Blue, Color.Magenta, Color.Red),
                        center = center
                    )

                    onDrawWithContent {

                        val segmentLength = (steps * segmentFactor).toInt()
                        val startIndex = (animatedProgress * steps).toInt()
                        val gradientPath = Path().apply {
                            for (i in 0..segmentLength) {
                                val index = (startIndex + i) % steps
                                val p = pathPoints[index]
                                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                            }
                        }

                        drawPath(
                            path = basePath,
                            color = Color.LightGray.copy(alpha = 0.3f),
                            style = Stroke(width = strokeWidth)
                        )

                        drawPath(
                            path = gradientPath,
                            brush = gradientBrush,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
        ) {
            // not for used - non required
        }
    }
}

@Composable
private fun ProgressSettingsSliders(
    strokeWidth: Float,
    onStrokeWidthChange: (Float) -> Unit,
    segmentFactor: Float,
    onSegmentFactorChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "Stroke Width: ${String.format("%.1f 🍕", strokeWidth)}")
        Slider(
            value = strokeWidth,
            onValueChange = onStrokeWidthChange,
            valueRange = 2f..100f
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Gradient Line Length: ${String.format("%.2f 🍔", segmentFactor)}")
        Slider(
            value = segmentFactor,
            onValueChange = onSegmentFactorChange,
            valueRange = 0.05f..0.5f
        )
    }
}









