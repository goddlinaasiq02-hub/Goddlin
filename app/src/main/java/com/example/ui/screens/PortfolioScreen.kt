package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketAsset
import com.example.data.model.PortfolioSummary
import com.example.data.model.Position
import com.example.data.model.PositionSide
import com.example.data.model.PositionStatus
import com.example.ui.components.MetricChip
import com.example.ui.components.PortfolioAllocationChart
import com.example.ui.components.formatPrice
import com.example.ui.theme.BearRed
import com.example.ui.theme.BearRedBg
import com.example.ui.theme.BearRedText
import com.example.ui.theme.BotViolet
import com.example.ui.theme.BotVioletGlow
import com.example.ui.theme.BullGreen
import com.example.ui.theme.BullGreenBg
import com.example.ui.theme.BullGreenText
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.CyanText
import com.example.ui.theme.DarkBackground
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
import com.example.ui.viewmodel.TradingViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    viewModel: TradingViewModel,
    portfolioSummary: PortfolioSummary,
    openPositions: List<Position>,
    closedPositions: List<Position>,
    assets: List<MarketAsset>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Open Positions, 1 = History
    var showResetDialog by remember { mutableStateOf(false) }
    val showTradeModal by viewModel.showTradeModal.collectAsStateWithLifecycle()
    val selectedAsset by viewModel.selectedAsset.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize().background(DarkBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Hero Portfolio Equity Card
            item {
                PortfolioEquityHero(
                    summary = portfolioSummary,
                    onResetClick = { showResetDialog = true },
                    onNewTradeClick = {
                        val first = assets.firstOrNull()
                        if (first != null) viewModel.openTradeModal(first)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Tab Selector: Open vs Allocation vs Closed
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkSurface,
                    contentColor = BotViolet,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = BotViolet
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(0.5.dp, DarkBorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "Positions (${openPositions.size})",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 0) DeepPurple else TextSecondary
                            )
                        },
                        modifier = Modifier.testTag("tab_open_positions")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "Allocation (Pie)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 1) DeepPurple else TextSecondary
                            )
                        },
                        modifier = Modifier.testTag("tab_allocation_chart")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                text = "History (${closedPositions.size})",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == 2) DeepPurple else TextSecondary
                            )
                        },
                        modifier = Modifier.testTag("tab_closed_positions")
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    if (openPositions.isEmpty()) {
                        item {
                            EmptyPositionsPlaceholder(onStartTrade = {
                                val first = assets.firstOrNull()
                                if (first != null) viewModel.openTradeModal(first)
                            })
                        }
                    } else {
                        items(openPositions, key = { it.id }) { pos ->
                            OpenPositionCard(
                                position = pos,
                                onCloseClick = { viewModel.closePosition(pos.id) }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
                1 -> {
                    item {
                        PortfolioAllocationChart(
                            summary = portfolioSummary,
                            openPositions = openPositions
                        )
                    }
                }
                2 -> {
                    if (closedPositions.isEmpty()) {
                        item {
                            EmptyHistoryPlaceholder()
                        }
                    } else {
                        items(closedPositions, key = { it.id }) { pos ->
                            ClosedPositionCard(position = pos)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Manual Order Modal Sheet
        if (showTradeModal && selectedAsset != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.closeTradeModal() },
                sheetState = sheetState,
                containerColor = DarkSurface
            ) {
                ManualTradeOrderSheet(
                    asset = selectedAsset!!,
                    assets = assets,
                    cashAvailable = portfolioSummary.cashBalance,
                    onExecute = { side, invest, leverage, sl, tp ->
                        viewModel.executeManualTrade(selectedAsset!!, side, invest, leverage, sl, tp)
                    },
                    onSelectAnotherAsset = { viewModel.openTradeModal(it) },
                    onClose = { viewModel.closeTradeModal() }
                )
            }
        }

        // Reset Portfolio Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                containerColor = DarkSurface,
                title = { Text("Reset Paper Portfolio?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepPurple) },
                text = {
                    Text(
                        "This will close all open trades and restore your virtual starting balance to $50,000 USD.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetPortfolio()
                            showResetDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BearRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Reset to $50k", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
fun PortfolioEquityHero(
    summary: PortfolioSummary,
    onResetClick: () -> Unit,
    onNewTradeClick: () -> Unit
) {
    val isProfit = summary.totalUnrealizedPnl + summary.totalRealizedPnl >= 0
    val totalPnl = summary.totalUnrealizedPnl + summary.totalRealizedPnl
    val totalPnlPct = (totalPnl / summary.initialBalance) * 100.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("TOTAL NET EQUITY", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$${String.format("%,.2f", summary.totalEquity)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepPurple,
                        fontFamily = FontFamily.Monospace
                    )
                }

                IconButton(onClick = onResetClick, modifier = Modifier.testTag("btn_reset_portfolio")) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Total PnL Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    if (isProfit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                    contentDescription = null,
                    tint = if (isProfit) BullGreenText else BearRedText,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${if (isProfit) "+" else ""}$${String.format("%,.2f", totalPnl)} (${if (isProfit) "+" else ""}${String.format("%.2f", totalPnlPct)}%)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isProfit) BullGreenText else BearRedText,
                    fontFamily = FontFamily.Monospace
                )
                Text("All Time Return", fontSize = 11.sp, color = TextMuted)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stat Metrics
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(label = "Available Cash", value = "$${formatPrice(summary.cashBalance)}", modifier = Modifier.weight(1f))
                MetricChip(label = "Unrealized P&L", value = "${if (summary.totalUnrealizedPnl >= 0) "+" else ""}$${formatPrice(summary.totalUnrealizedPnl)}", valueColor = if (summary.totalUnrealizedPnl >= 0) BullGreenText else BearRedText, modifier = Modifier.weight(1f))
                MetricChip(label = "Realized P&L", value = "${if (summary.totalRealizedPnl >= 0) "+" else ""}$${formatPrice(summary.totalRealizedPnl)}", valueColor = if (summary.totalRealizedPnl >= 0) BullGreenText else BearRedText, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onNewTradeClick,
                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("btn_open_manual_trade"),
                colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Paper Trade Order", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun OpenPositionCard(
    position: Position,
    onCloseClick: () -> Unit
) {
    val isProfit = position.unrealizedPnl >= 0
    val pnlColor = if (isProfit) BullGreenText else BearRedText

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Symbol, Side Badge, Strategy Tag, Live PnL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = position.symbol,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Surface(
                        color = if (position.side == PositionSide.BUY_LONG) BullGreenBg else BearRedBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (position.side == PositionSide.BUY_LONG) "LONG ${position.leverage}X" else "SHORT ${position.leverage}X",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (position.side == PositionSide.BUY_LONG) BullGreenText else BearRedText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    if (position.isBotExecuted) {
                        Surface(color = DarkSurfaceVariant, shape = RoundedCornerShape(6.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.SmartToy, contentDescription = null, tint = BotViolet, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("AI BOT", fontSize = 9.sp, color = BotViolet, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Live PnL $ and %
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${if (isProfit) "+" else ""}$${String.format("%.2f", position.unrealizedPnl)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pnlColor,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${if (isProfit) "+" else ""}${String.format("%.2f", position.unrealizedPnlPercent)}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = pnlColor,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Entry vs Current Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Entry Price", fontSize = 10.sp, color = TextSecondary)
                    Text("$${formatPrice(position.entryPrice)}", fontSize = 12.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text("Current Price", fontSize = 10.sp, color = TextSecondary)
                    Text("$${formatPrice(position.currentPrice)}", fontSize = 12.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text("Size", fontSize = 10.sp, color = TextSecondary)
                    Text("${String.format("%.4f", position.quantity)}", fontSize = 12.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Margin", fontSize = 10.sp, color = TextSecondary)
                    Text("$${formatPrice(position.totalInvested)}", fontSize = 12.sp, color = TextPrimary, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stop Loss & Take Profit Indicators + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (position.takeProfit != null) {
                        Text("TP: $${formatPrice(position.takeProfit)}", fontSize = 10.sp, color = BullGreenText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    if (position.stopLoss != null) {
                        Text("SL: $${formatPrice(position.stopLoss)}", fontSize = 10.sp, color = BearRedText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onCloseClick,
                    colors = ButtonDefaults.buttonColors(containerColor = BearRedBg),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp).testTag("btn_close_position_${position.id}")
                ) {
                    Text("Close Position", fontSize = 11.sp, color = BearRedText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ClosedPositionCard(position: Position) {
    val isWin = position.realizedPnl >= 0
    val pnlColor = if (isWin) BullGreenText else BearRedText

    val timeFormatted = remember(position.closeTime) {
        if (position.closeTime != null) {
            val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            sdf.format(Date(position.closeTime))
        } else "Closed"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(position.symbol, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Surface(
                        color = if (isWin) BullGreenBg else BearRedBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isWin) "WIN" else "LOSS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = pnlColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(timeFormatted, fontSize = 10.sp, color = TextMuted)
                }

                Text(
                    text = "${if (isWin) "+" else ""}$${String.format("%.2f", position.realizedPnl)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = pnlColor,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${position.side.name} • Entry: $${formatPrice(position.entryPrice)} → Exit: $${formatPrice(position.closePrice ?: position.currentPrice)}",
                fontSize = 11.sp,
                color = TextSecondary,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun EmptyPositionsPlaceholder(onStartTrade: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BotViolet, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No Open Positions", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Your automated AI Bot and manual paper orders will appear here in real time.",
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onStartTrade,
                colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Open First Trade", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EmptyHistoryPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No Closed Trades Yet", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
            Text("Completed trades and P&L history will be archived here.", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

@Composable
fun ManualTradeOrderSheet(
    asset: MarketAsset,
    assets: List<MarketAsset>,
    cashAvailable: Double,
    onExecute: (side: PositionSide, invest: Double, leverage: Int, sl: Double?, tp: Double?) -> Unit,
    onSelectAnotherAsset: (MarketAsset) -> Unit,
    onClose: () -> Unit
) {
    var side by remember { mutableStateOf(PositionSide.BUY_LONG) }
    var investAmount by remember { mutableDoubleStateOf(min(2500.0, cashAvailable * 0.1).coerceAtLeast(100.0)) }
    var leverage by remember { mutableIntStateOf(1) }
    var takeProfitPct by remember { mutableDoubleStateOf(4.5) }
    var stopLossPct by remember { mutableDoubleStateOf(2.0) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Execute Paper Order", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                Text("Virtual Funds • Zero Risk Simulation", fontSize = 12.sp, color = BotViolet)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Asset Selector Ribbon
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(assets) { a ->
                val isSel = a.symbol == asset.symbol
                Surface(
                    modifier = Modifier
                        .clickable { onSelectAnotherAsset(a) }
                        .border(1.dp, if (isSel) BotViolet else DarkBorderSubtle, RoundedCornerShape(8.dp)),
                    color = if (isSel) DarkSurfaceVariant else DarkSurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = a.symbol,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) BotViolet else TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Order Side Selector (BUY LONG / SELL SHORT)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { side = PositionSide.BUY_LONG },
                modifier = Modifier.weight(1f).height(44.dp).testTag("btn_side_long"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (side == PositionSide.BUY_LONG) BullGreenBg else DarkSurfaceElevated
                ),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (side == PositionSide.BUY_LONG) BullGreen else DarkBorderSubtle)
            ) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = BullGreenText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("BUY / LONG", color = BullGreenText, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { side = PositionSide.SELL_SHORT },
                modifier = Modifier.weight(1f).height(44.dp).testTag("btn_side_short"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (side == PositionSide.SELL_SHORT) BearRedBg else DarkSurfaceElevated
                ),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (side == PositionSide.SELL_SHORT) BearRed else DarkBorderSubtle)
            ) {
                Icon(Icons.Default.TrendingDown, contentDescription = null, tint = BearRedText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SELL / SHORT", color = BearRedText, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Leverage Selector
        Text("Leverage Multiplier", fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(1, 2, 3, 5).forEach { lev ->
                val isSel = leverage == lev
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { leverage = lev }
                        .border(1.dp, if (isSel) BotViolet else DarkBorderSubtle, RoundedCornerShape(8.dp)),
                    color = if (isSel) DarkSurfaceVariant else DarkSurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${lev}x",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) BotViolet else TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Capital Investment Slider
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Investment Capital", fontSize = 12.sp, color = TextSecondary)
            Text("$${formatPrice(investAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
        }
        Slider(
            value = investAmount.toFloat(),
            onValueChange = { investAmount = it.toDouble() },
            valueRange = 100f..min(10000.0, cashAvailable).toFloat(),
            colors = SliderDefaults.colors(thumbColor = BotViolet, activeTrackColor = BotViolet)
        )

        // Take Profit & Stop Loss
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Take-Profit: +${String.format("%.1f", takeProfitPct)}%", fontSize = 11.sp, color = BullGreenText, fontWeight = FontWeight.Bold)
                Slider(
                    value = takeProfitPct.toFloat(),
                    onValueChange = { takeProfitPct = it.toDouble() },
                    valueRange = 1f..15f,
                    colors = SliderDefaults.colors(thumbColor = BullGreen, activeTrackColor = BullGreen)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Stop-Loss: -${String.format("%.1f", stopLossPct)}%", fontSize = 11.sp, color = BearRedText, fontWeight = FontWeight.Bold)
                Slider(
                    value = stopLossPct.toFloat(),
                    onValueChange = { stopLossPct = it.toDouble() },
                    valueRange = 0.5f..8f,
                    colors = SliderDefaults.colors(thumbColor = BearRed, activeTrackColor = BearRed)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Order Summary
        val positionSize = (investAmount * leverage) / asset.price
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total Position Value: $${formatPrice(investAmount * leverage)}", fontSize = 11.sp, color = TextSecondary)
                Text("Qty: ${String.format("%.4f", positionSize)} ${asset.symbol}", fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                onExecute(side, investAmount, leverage, stopLossPct, takeProfitPct)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_confirm_paper_order"),
            colors = ButtonDefaults.buttonColors(containerColor = if (side == PositionSide.BUY_LONG) BullGreen else BearRed),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Confirm ${if (side == PositionSide.BUY_LONG) "BUY LONG" else "SELL SHORT"} ($${formatPrice(investAmount)})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

