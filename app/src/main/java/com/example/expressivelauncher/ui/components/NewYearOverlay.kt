package com.example.expressivelauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private const val SNOWFLAKES = 90
private val BULBS = listOf(Color(0xFFFF4D4D), Color(0xFFFFD23F), Color(0xFF3DDC84), Color(0xFF4DA6FF))

private class Flake(val x: Float, val y: Float, val radius: Float, val speed: Float, val phase: Float)

/** Новогодняя тема: снег и гирлянда поверх рабочего стола. Касания не перехватывает. */
@Composable
fun NewYearOverlay(modifier: Modifier = Modifier) {
    val flakes = remember {
        List(SNOWFLAKES) {
            Flake(Random.nextFloat(), Random.nextFloat(), 1.5f + Random.nextFloat() * 2f, 0.03f + Random.nextFloat() * 0.06f, Random.nextFloat() * 6.28f)
        }
    }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1_000_000_000f }
    }
    Canvas(modifier) {
        flakes.forEach { f ->
            val y = (f.y + time * f.speed) % 1f * size.height
            val x = f.x * size.width + sin(time + f.phase) * 12.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.8f), f.radius.dp.toPx(), Offset(x, y))
        }

        val waves = 6
        val w = size.width / waves
        val top = 34.dp.toPx()
        val sag = 16.dp.toPx()
        repeat(waves) { i ->
            val wire = Path().apply {
                moveTo(i * w, top)
                quadraticTo(i * w + w / 2, top + sag * 2, (i + 1) * w, top)
            }
            drawPath(wire, Color(0xFF1F5C3A), style = Stroke(2.dp.toPx()))
            for (j in 1..3) {
                val t = j / 4f
                val n = i * 3 + j
                val on = (n + (time * 2).toInt()) % 3 != 0
                val color = BULBS[n % BULBS.size]
                val center = Offset(i * w + w * t, top + 4 * sag * t * (1 - t) + 5.dp.toPx())
                if (on) drawCircle(color.copy(alpha = 0.3f), 10.dp.toPx(), center)
                drawCircle(color.copy(alpha = if (on) 1f else 0.4f), 5.dp.toPx(), center)
            }
        }
    }
}
