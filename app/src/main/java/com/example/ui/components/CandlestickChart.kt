package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Candle
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalGreen
import com.example.ui.theme.TerminalRed
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalTextSecondary

@Composable
fun CandlestickChart(
    candles: List<Candle>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(TerminalSurface)
            .padding(8.dp)
    ) {
        if (candles.isEmpty()) {
            Text(
                "No chart data available",
                color = TerminalTextSecondary,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        val minPrice = candles.minOf { it.low }
        val maxPrice = candles.maxOf { it.high }
        val priceRange = (maxPrice - minPrice).coerceAtLeast(0.0001f)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height - 30.0f
            val candleWidth = width / candles.size.coerceAtLeast(1)

            val gridSteps = 4
            for (i in 0..gridSteps) {
                val y = (height / gridSteps) * i
                drawLine(
                    color = TerminalBorder,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            val maPoints = mutableListOf<Offset>()
            for (i in candles.indices) {
                val startIdx = maxOf(0, i - 4)
                val window = candles.subList(startIdx, i + 1)
                val avgClose = window.map { it.close }.average().toFloat()
                val x = i * candleWidth + candleWidth / 2f
                val y = height - ((avgClose - minPrice) / priceRange) * height
                maPoints.add(Offset(x, y))
            }

            candles.forEachIndexed { i, candle ->
                val x = i * candleWidth + candleWidth / 2f
                val isBullish = candle.close >= candle.open
                val candleColor = if (isBullish) TerminalGreen else TerminalRed

                val highY = height - ((candle.high - minPrice) / priceRange) * height
                val lowY = height - ((candle.low - minPrice) / priceRange) * height
                val openY = height - ((candle.open - minPrice) / priceRange) * height
                val closeY = height - ((candle.close - minPrice) / priceRange) * height

                drawLine(
                    color = candleColor,
                    start = Offset(x, highY),
                    end = Offset(x, lowY),
                    strokeWidth = 2f
                )

                val topY = minOf(openY, closeY)
                val bodyHeight = maxOf(kotlin.math.abs(closeY - openY), 3f)
                val bodyWidth = (candleWidth * 0.7f).coerceAtLeast(2f)

                drawRect(
                    color = candleColor,
                    topLeft = Offset(x - bodyWidth / 2f, topY),
                    size = androidx.compose.ui.geometry.Size(bodyWidth, bodyHeight)
                )

                val volHeight = (candle.volume / 600f) * 25f
                drawRect(
                    color = candleColor.copy(alpha = 0.4f),
                    topLeft = Offset(x - bodyWidth / 2f, size.height - volHeight),
                    size = androidx.compose.ui.geometry.Size(bodyWidth, volHeight)
                )
            }

            if (maPoints.size > 1) {
                val maPath = Path().apply {
                    moveTo(maPoints.first().x, maPoints.first().y)
                    for (p in maPoints.drop(1)) {
                        lineTo(p.x, p.y)
                    }
                }
                drawPath(
                    path = maPath,
                    color = Color(0xFFEAB308),
                    style = Stroke(width = 2f)
                )
            }
        }

        Text(
            text = "MA(5): Active | Vol: Realtime",
            fontSize = 10.sp,
            color = TerminalTextSecondary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
        )
    }
}
