package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CandlePoint
import com.example.data.model.MarketAsset
import com.example.data.model.SignalType
import com.example.ui.theme.BearRed
import com.example.ui.theme.BearRedBg
import com.example.ui.theme.BearRedGlow
import com.example.ui.theme.BearRedText
import com.example.ui.theme.BotViolet
import com.example.ui.theme.BotVioletGlow
import com.example.ui.theme.BullGreen
import com.example.ui.theme.BullGreenBg
import com.example.ui.theme.BullGreenText
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanText
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.NeutralGold
import com.example.ui.theme.NeutralGoldBg
import com.example.ui.theme.NeutralGoldText
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.max
import kotlin.math.min

@Composable
fun TickerMarqueeBar(
    assets: List<MarketAsset>,
    onAssetClick: (MarketAsset) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurfaceElevated)
            .border(0.5.dp, DarkBorderSubtle)
            .horizontalScroll(scrollState)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        assets.forEach { asset ->
            val isPositive = asset.change24h >= 0
            val color = if (isPositive) BullGreen else BearRed
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onAssetClick(asset) }
                    .background(DarkSurface)
                    .border(0.5.dp, DarkBorderSubtle, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = asset.symbol,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = TextPrimary
                )
                Text(
                    text = "$${formatPrice(asset.price)}",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
                Text(
                    text = "${if (isPositive) "+" else ""}${String.format("%.1f", asset.change24h)}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

@Composable
fun SparklineCanvas(
    data: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val strokeColor = if (isPositive) BullGreen else BearRed
    val fillColor = if (isPositive) BullGreen.copy(alpha = 0.15f) else BearRed.copy(alpha = 0.15f)

    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val minVal = data.minOrNull() ?: 0.0
        val maxVal = data.maxOrNull() ?: 1.0
        val range = if (maxVal - minVal == 0.0) 1.0 else (maxVal - minVal)

        val w = size.width
        val h = size.height
        val stepX = w / (data.size - 1)

        val linePath = Path()
        val fillPath = Path()

        data.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = ((value - minVal) / range).toFloat()
            val y = h - (normalizedY * (h * 0.8f) + (h * 0.1f))

            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (index - 1) * stepX
                val prevNorm = ((data[index - 1] - minVal) / range).toFloat()
                val prevY = h - (prevNorm * (h * 0.8f) + (h * 0.1f))

                val cx = (prevX + x) / 2
                linePath.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
        }

        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(fillPath, brush = Brush.verticalGradient(listOf(fillColor, Color.Transparent)))
        drawPath(linePath, color = strokeColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun CandlestickChart(
    candles: List<CandlePoint>,
    ema9: Double,
    ema21: Double,
    rsi: Double,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Price Chart with Candlesticks
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.72f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (candles.isEmpty()) return@Canvas

                val minPrice = candles.minOf { it.low } * 0.998
                val maxPrice = candles.maxOf { it.high } * 1.002
                val priceRange = max(1.0, maxPrice - minPrice)

                val w = size.width
                val h = size.height

                // Draw background horizontal grid lines
                val gridSteps = 4
                for (i in 0..gridSteps) {
                    val y = h * (i / gridSteps.toFloat())
                    drawLine(
                        color = DarkBorderSubtle,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val candleWidth = max(2f, (w / candles.size) * 0.65f)
                val candleGap = w / candles.size

                candles.forEachIndexed { i, candle ->
                    val centerX = (i * candleGap) + (candleGap / 2)
                    val isBull = candle.close >= candle.open
                    val candleColor = if (isBull) BullGreen else BearRed

                    // High-Low Wick
                    val highY = (h - ((candle.high - minPrice) / priceRange * h)).toFloat()
                    val lowY = (h - ((candle.low - minPrice) / priceRange * h)).toFloat()
                    drawLine(
                        color = candleColor,
                        start = Offset(centerX, highY),
                        end = Offset(centerX, lowY),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Open-Close Body
                    val openY = (h - ((candle.open - minPrice) / priceRange * h)).toFloat()
                    val closeY = (h - ((candle.close - minPrice) / priceRange * h)).toFloat()
                    val bodyTop = min(openY, closeY)
                    val bodyHeight = max(2f, kotlin.math.abs(closeY - openY))

                    drawRect(
                        color = candleColor,
                        topLeft = Offset(centerX - (candleWidth / 2), bodyTop),
                        size = Size(candleWidth, bodyHeight)
                    )
                }

                // Draw EMA lines
                val ema9Y = (h - ((ema9 - minPrice) / priceRange * h)).toFloat().coerceIn(0f, h)
                val ema21Y = (h - ((ema21 - minPrice) / priceRange * h)).toFloat().coerceIn(0f, h)

                drawLine(
                    color = BotViolet,
                    start = Offset(0f, ema9Y),
                    end = Offset(w, ema9Y),
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    color = DeepPurple,
                    start = Offset(0f, ema21Y),
                    end = Offset(w, ema21Y),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // EMA Legends
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(BotViolet, CircleShape))
                    Text("EMA 9: $${formatPrice(ema9)}", fontSize = 10.sp, color = BotViolet, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(DeepPurple, CircleShape))
                    Text("EMA 21: $${formatPrice(ema21)}", fontSize = 10.sp, color = DeepPurple, fontWeight = FontWeight.SemiBold)
                }
            }
            Text("15m Timeframe", fontSize = 10.sp, color = TextMuted)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // RSI Sub-pane
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f),
            color = DarkSurfaceElevated,
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("RSI (14)", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${String.format("%.1f", rsi)} (${if (rsi < 35) "OVERSOLD" else if (rsi > 70) "OVERBOUGHT" else "NEUTRAL"})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rsi < 35) BullGreen else if (rsi > 70) BearRed else NeutralGold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Canvas(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    val w = size.width
                    val h = size.height

                    // Overbought (70) and Oversold (30) threshold lines
                    val y70 = h * 0.3f
                    val y30 = h * 0.7f

                    drawLine(
                        color = BearRed.copy(alpha = 0.4f),
                        start = Offset(0f, y70),
                        end = Offset(w, y70),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = BullGreen.copy(alpha = 0.4f),
                        start = Offset(0f, y30),
                        end = Offset(w, y30),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Current RSI Bar
                    val rsiBarY = h - (rsi.toFloat() / 100f * h)
                    drawCircle(
                        color = if (rsi < 35) BullGreen else if (rsi > 70) BearRed else BotViolet,
                        radius = 4.dp.toPx(),
                        center = Offset(w * 0.9f, rsiBarY)
                    )
                }
            }
        }
    }
}

@Composable
fun SignalBadge(
    signalType: SignalType,
    modifier: Modifier = Modifier
) {
    val (bg, textColor, border) = when (signalType) {
        SignalType.STRONG_BUY, SignalType.BUY -> Triple(BullGreenBg, BullGreenText, BullGreen.copy(alpha = 0.25f))
        SignalType.HOLD -> Triple(NeutralGoldBg, NeutralGoldText, NeutralGold.copy(alpha = 0.25f))
        SignalType.SELL, SignalType.STRONG_SELL -> Triple(BearRedBg, BearRedText, BearRed.copy(alpha = 0.25f))
    }

    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(20.dp))
            .border(0.5.dp, border, RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (signalType) {
                SignalType.STRONG_BUY, SignalType.BUY -> Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
                SignalType.STRONG_SELL, SignalType.SELL -> Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
                SignalType.HOLD -> Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
            }
            Text(
                text = signalType.label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun BotStatusPill(
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = if (isRunning) BullGreenBg else DarkSurfaceElevated,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            if (isRunning) BullGreen.copy(alpha = 0.4f) else DarkBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isRunning) BullGreen else TextMuted)
            )
            Text(
                text = if (isRunning) "ACTIVE MONITORING" else "BOT PAUSED",
                color = if (isRunning) BullGreenText else TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun MetricChip(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = DarkSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor, fontFamily = FontFamily.Monospace)
        }
    }
}

fun formatPrice(price: Double): String {
    return when {
        price >= 10000 -> String.format("%,.1f", price)
        price >= 100 -> String.format("%,.2f", price)
        price >= 1 -> String.format("%.2f", price)
        else -> String.format("%.4f", price)
    }
}

fun formatCompactNumber(number: Double): String {
    return when {
        number >= 1_000_000_000_000 -> String.format("%.2fT", number / 1_000_000_000_000.0)
        number >= 1_000_000_000 -> String.format("%.2fB", number / 1_000_000_000.0)
        number >= 1_000_000 -> String.format("%.2fM", number / 1_000_000.0)
        number >= 1_000 -> String.format("%.2fK", number / 1_000.0)
        else -> String.format("%.0f", number)
    }
}

