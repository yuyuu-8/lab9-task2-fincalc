package by.stepuk.fincalc.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import by.stepuk.fincalc.PlatformType

/**
 * График роста капитала, нарисованный через Compose [Canvas]. Линия отрисовывается
 * с анимацией (слева направо). На Android — градиентная заливка под линией,
 * на iOS — более тонкая линия (требования к верстке варианта).
 */
@Composable
fun CapitalChart(balances: List<Double>, platform: PlatformType, modifier: Modifier = Modifier) {
    if (balances.size < 2) return

    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = lineColor.copy(alpha = 0.35f)
    val useGradient = platform == PlatformType.ANDROID
    val strokeWidth = if (platform == PlatformType.IOS) 2f else 4f

    val maxV = balances.maxOrNull() ?: 0.0
    val minV = balances.minOrNull() ?: 0.0
    val range = (maxV - minV).takeIf { it > 0.0 } ?: 1.0

    val progress = remember(balances) { Animatable(0f) }
    LaunchedEffect(balances) { progress.animateTo(1f, animationSpec = tween(durationMillis = 800)) }

    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        val n = balances.size
        val stepX = size.width / (n - 1)
        val points = balances.mapIndexed { i, v ->
            Offset(
                x = i * stepX,
                y = size.height - (((v - minV) / range).toFloat() * size.height),
            )
        }
        val shown = (progress.value * (n - 1)).toInt().coerceIn(1, n - 1)

        val line = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1..shown) lineTo(points[i].x, points[i].y)
        }
        if (useGradient) {
            val fill = Path().apply {
                addPath(line)
                lineTo(points[shown].x, size.height)
                lineTo(points[0].x, size.height)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(fillColor, Color.Transparent)))
        }
        drawPath(line, color = lineColor, style = Stroke(width = strokeWidth))
    }
}
