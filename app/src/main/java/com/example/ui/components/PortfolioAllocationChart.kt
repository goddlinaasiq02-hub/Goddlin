package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetType
import com.example.data.model.PortfolioSummary
import com.example.data.model.Position
import com.example.ui.theme.BearRed
import com.example.ui.theme.BotViolet
import com.example.ui.theme.BullGreen
import com.example.ui.theme.DarkBorderSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DeepPurple
import com.example.ui.theme.NeutralGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class PortfolioSlice(
    val id: String,
    val label: String,
    val subLabel: String,
    val value: Double,
    val percentage: Double,
    val color: Color,
    val category: String,
    val startAngle: Float = 0f,
    val sweepAngle: Float = 0f
)

private val SliceColors = listOf(
    BotViolet,
    Color(0xFF0284C7), // Sky Blue
    BullGreen,
    NeutralGold,
    Color(0xFFE11D48), // Rose
    Color(0xFF7C3AED), // Purple
    Color(0xFF0D9488), // Teal
    Color(0xFFD97706), // Amber
    Color(0xFF4F46E5), // Indigo
    Color(0xFF059669)  // Emerald
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioAllocationChart(
    summary: PortfolioSummary,
    openPositions: List<Position>,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0 = By Asset, 1 = By Class
    var selectedSliceId by remember { mutableStateOf<String?>(null) }

    // Build slices according to viewMode
    val totalEquity = max(summary.totalEquity, 1.0)
    val rawSlices = remember(summary, openPositions, viewMode) {
        if (viewMode == 0) {
            // Group by asset symbol
            val slices = mutableListOf<PortfolioSlice>()

            // Group open positions by symbol
            val positionGroups = openPositions.groupBy { it.symbol }
            var colorIdx = 0

            // Cash slice
            val cashValue = max(summary.cashBalance, 0.0)
            if (cashValue > 0.0) {
                slices.add(
                    PortfolioSlice(
                        id = "CASH",
                        label = "USD Cash",
                        subLabel = "Liquid Funds",
                        value = cashValue,
                        percentage = (cashValue / totalEquity) * 100.0,
                        color = SliceColors[colorIdx % SliceColors.size],
                        category = "Cash"
                    )
                )
                colorIdx++
            }

            positionGroups.forEach { (symbol, positions) ->
                val totalVal = positions.sumOf { pos ->
                    max(pos.totalInvested + pos.unrealizedPnl, 0.0)
                }
                val firstPos = positions.first()
                if (totalVal > 0.0) {
                    slices.add(
                        PortfolioSlice(
                            id = symbol,
                            label = symbol,
                            subLabel = firstPos.name,
                            value = totalVal,
                            percentage = (totalVal / totalEquity) * 100.0,
                            color = SliceColors[colorIdx % SliceColors.size],
                            category = if (firstPos.type == AssetType.CRYPTO) "Crypto" else "Stock"
                        )
                    )
                    colorIdx++
                }
            }

            if (slices.isEmpty()) {
                slices.add(
                    PortfolioSlice(
                        id = "CASH",
                        label = "USD Cash",
                        subLabel = "Available Capital",
                        value = summary.cashBalance,
                        percentage = 100.0,
                        color = BotViolet,
                        category = "Cash"
                    )
                )
            }
            slices
        } else {
            // Group by Asset Class (Cash, Crypto, Stocks)
            val slices = mutableListOf<PortfolioSlice>()
            val cashVal = max(summary.cashBalance, 0.0)
            var cryptoVal = 0.0
            var stockVal = 0.0

            openPositions.forEach { pos ->
                val valInPos = max(pos.totalInvested + pos.unrealizedPnl, 0.0)
                if (pos.type == AssetType.CRYPTO) {
                    cryptoVal += valInPos
                } else {
                    stockVal += valInPos
                }
            }

            if (cashVal > 0.0) {
                slices.add(
                    PortfolioSlice(
                        id = "CLASS_CASH",
                        label = "Cash Reserves",
                        subLabel = "Liquid USD",
                        value = cashVal,
                        percentage = (cashVal / totalEquity) * 100.0,
                        color = BotViolet,
                        category = "Liquidity"
                    )
                )
            }

            if (cryptoVal > 0.0) {
                slices.add(
                    PortfolioSlice(
                        id = "CLASS_CRYPTO",
                        label = "Cryptocurrency",
                        subLabel = "${openPositions.count { it.type == AssetType.CRYPTO }} Open Pairs",
                        value = cryptoVal,
                        percentage = (cryptoVal / totalEquity) * 100.0,
                        color = Color(0xFF0284C7),
                        category = "Crypto"
                    )
                )
            }

            if (stockVal > 0.0) {
                slices.add(
                    PortfolioSlice(
                        id = "CLASS_STOCKS",
                        label = "Equities & ETFs",
                        subLabel = "${openPositions.count { it.type == AssetType.STOCK }} Open Equities",
                        value = stockVal,
                        percentage = (stockVal / totalEquity) * 100.0,
                        color = BullGreen,
                        category = "Stocks"
                    )
                )
            }

            if (slices.isEmpty()) {
                slices.add(
                    PortfolioSlice(
                        id = "CLASS_CASH",
                        label = "Cash Reserves",
                        subLabel = "Liquid USD",
                        value = summary.cashBalance,
                        percentage = 100.0,
                        color = BotViolet,
                        category = "Liquidity"
                    )
                )
            }
            slices
        }
    }

    // Compute geometry (startAngle and sweepAngle for each slice)
    val totalSliceValue = rawSlices.sumOf { it.value }.takeIf { it > 0 } ?: 1.0
    val slicesWithAngles = remember(rawSlices, totalSliceValue) {
        var currentStart = -90f
        val gap = if (rawSlices.size > 1) 3f else 0f
        val totalGaps = gap * rawSlices.size
        val availableSweep = 360f - totalGaps

        rawSlices.map { slice ->
            val sweep = ((slice.value / totalSliceValue) * availableSweep).toFloat()
            val sliceStart = currentStart
            currentStart += sweep + gap
            slice.copy(startAngle = sliceStart, sweepAngle = sweep)
        }
    }

    // Animation transition
    val progress = remember { Animatable(0f) }
    LaunchedEffect(viewMode, rawSlices.size) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    val selectedSlice = slicesWithAngles.find { it.id == selectedSliceId }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("portfolio_pie_chart"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row: Title & Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.PieChart,
                        contentDescription = "Asset Distribution",
                        tint = BotViolet,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Asset Distribution",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepPurple
                    )
                }

                // Mode Selector Toggle
                Surface(
                    color = DarkSurfaceElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        ChartModePill(
                            label = "By Asset",
                            isSelected = viewMode == 0,
                            onClick = {
                                viewMode = 0
                                selectedSliceId = null
                            },
                            tag = "btn_chart_mode_asset"
                        )
                        ChartModePill(
                            label = "By Class",
                            isSelected = viewMode == 1,
                            onClick = {
                                viewMode = 1
                                selectedSliceId = null
                            },
                            tag = "btn_chart_mode_class"
                        )
                    }
                }
            }

            Text(
                text = "Live capital breakdown across open positions & cash balances",
                fontSize = 11.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
            )

            // Donut Chart Canvas with Center Hole Summary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                        .pointerInput(slicesWithAngles) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                var angle = (atan2(dy, dx) * 180f / PI).toFloat()
                                if (angle < -90f) {
                                    angle += 360f
                                }

                                val clicked = slicesWithAngles.find { slice ->
                                    val start = slice.startAngle
                                    val end = slice.startAngle + slice.sweepAngle
                                    if (end >= start) {
                                        angle >= start && angle <= end
                                    } else {
                                        angle >= start || angle <= end
                                    }
                                }

                                selectedSliceId = if (selectedSliceId == clicked?.id) null else clicked?.id
                            }
                        }
                ) {
                    val strokeWidth = 28.dp.toPx()
                    val selectedStrokeWidth = 36.dp.toPx()
                    val chartSize = Size(size.width - selectedStrokeWidth, size.height - selectedStrokeWidth)
                    val topLeft = Offset(selectedStrokeWidth / 2f, selectedStrokeWidth / 2f)

                    // Draw subtle background track ring
                    drawArc(
                        color = Color(0xFFF3EDF7),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = chartSize,
                        style = Stroke(width = strokeWidth)
                    )

                    // Draw Animated Slices
                    slicesWithAngles.forEach { slice ->
                        val isSelected = slice.id == selectedSliceId
                        val animatedSweep = slice.sweepAngle * progress.value

                        if (animatedSweep > 0.1f) {
                            drawArc(
                                color = if (selectedSliceId != null && !isSelected) slice.color.copy(alpha = 0.35f) else slice.color,
                                startAngle = slice.startAngle,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = chartSize,
                                style = Stroke(
                                    width = if (isSelected) selectedStrokeWidth else strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                    }
                }

                // Center Donut Details
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { selectedSliceId = null }
                        .padding(horizontal = 12.dp)
                ) {
                    if (selectedSlice != null) {
                        Surface(
                            color = selectedSlice.color.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = selectedSlice.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = selectedSlice.color,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$${formatPrice(selectedSlice.value)}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${String.format("%.1f", selectedSlice.percentage)}% of Portfolio",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "TOTAL VALUE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )
                        Text(
                            text = "$${formatPrice(summary.totalEquity)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${rawSlices.size} Asset Slices",
                            fontSize = 11.sp,
                            color = BotViolet,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Legend / Breakdown List
            Text(
                text = "ALLOCATION BREAKDOWN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                slicesWithAngles.forEach { slice ->
                    val isSelected = slice.id == selectedSliceId
                    val animatedWidth by animateFloatAsState(
                        targetValue = (slice.percentage / 100.0).toFloat().coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 600)
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedSliceId = if (isSelected) null else slice.id
                            }
                            .testTag("pie_legend_item_${slice.id}"),
                        color = if (isSelected) DarkSurfaceVariant else DarkSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            if (isSelected) 1.dp else 0.5.dp,
                            if (isSelected) slice.color else DarkBorderSubtle
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(slice.color, CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = slice.label,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = slice.subLabel,
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$${formatPrice(slice.value)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "${String.format("%.1f", slice.percentage)}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = slice.color,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Mini allocation percentage bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DarkBorderSubtle)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = animatedWidth)
                                        .height(4.dp)
                                        .background(slice.color)
                                )
                            }
                        }
                    }
                }
            }

            if (selectedSliceId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSliceId = null },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = BotViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tap anywhere or tap slice again to clear focus",
                        fontSize = 11.sp,
                        color = BotViolet,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartModePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag),
        color = if (isSelected) BotViolet else Color.Transparent,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else TextSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
