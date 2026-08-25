package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BotLog
import com.example.data.model.BotStrategy
import com.example.data.model.LogLevel
import com.example.data.model.PortfolioSummary
import com.example.data.model.RiskLevel
import com.example.data.model.StrategyType
import com.example.ui.components.BotStatusPill
import com.example.ui.components.MetricChip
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TradingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BotScreen(
    viewModel: TradingViewModel,
    isBotRunning: Boolean,
    strategies: List<BotStrategy>,
    logs: List<BotLog>,
    portfolioSummary: PortfolioSummary,
    modifier: Modifier = Modifier
) {
    val isScanningGlobal by viewModel.isScanningGlobal.collectAsStateWithLifecycle()
    val selectedStrategyForTuning by viewModel.selectedStrategyForTuning.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize().background(DarkBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Header Hero with Master Switch
            item {
                BotMasterControlCard(
                    isRunning = isBotRunning,
                    onToggle = { viewModel.toggleBotRunning(it) },
                    onTriggerGlobalScan = { viewModel.triggerGlobalGeminiScan() },
                    isScanning = isScanningGlobal
                )
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }

            // Bot Performance Metrics
            item {
                BotPerformanceOverview(
                    portfolioSummary = portfolioSummary,
                    strategies = strategies
                )
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }

            // Strategy Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Algorithmic Strategies",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepPurple
                    )
                    Text(
                        text = "${strategies.count { it.isEnabled }} of ${strategies.size} Active",
                        fontSize = 12.sp,
                        color = BotViolet,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // Strategy Cards
            items(strategies, key = { it.id }) { strategy ->
                StrategyCard(
                    strategy = strategy,
                    onToggle = { enabled ->
                        viewModel.updateStrategy(strategy.copy(isEnabled = enabled))
                    },
                    onTuneClick = {
                        viewModel.openStrategyTuner(strategy)
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }

            // Live Bot Execution Console Log Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(8.dp).background(BullGreen, CircleShape))
                        Text(
                            text = "Live Execution Console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepPurple
                        )
                    }
                    Text(
                        text = "${logs.size} Events",
                        fontSize = 12.sp,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }

            // Bot Logs Stream
            items(logs.take(30), key = { it.id }) { log ->
                BotLogItem(log = log)
                Spacer(modifier = Modifier.height(6.dp))
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Strategy Parameter Tuner Dialog
        if (selectedStrategyForTuning != null) {
            StrategyTunerDialog(
                strategy = selectedStrategyForTuning!!,
                onDismiss = { viewModel.closeStrategyTuner() },
                onSave = { updated ->
                    viewModel.updateStrategy(updated)
                    viewModel.closeStrategyTuner()
                }
            )
        }
    }
}

@Composable
fun BotMasterControlCard(
    isRunning: Boolean,
    onToggle: (Boolean) -> Unit,
    onTriggerGlobalScan: () -> Unit,
    isScanning: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            if (isRunning) BullGreen.copy(alpha = 0.5f) else DarkBorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = if (isRunning) BullGreenBg else DarkSurfaceElevated,
                        shape = CircleShape,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = if (isRunning) BullGreenText else TextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Autonomous AI Bot",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepPurple
                        )
                        Text(
                            text = if (isRunning) "Actively monitoring & executing trades" else "Engine paused • Manual mode",
                            fontSize = 12.sp,
                            color = if (isRunning) BullGreenText else TextMuted
                        )
                    }
                }

                Switch(
                    checked = isRunning,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = BotViolet,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.testTag("master_bot_switch")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Trigger AI Global Scan Button
            Button(
                onClick = onTriggerGlobalScan,
                enabled = !isScanning,
                modifier = Modifier.fillMaxWidth().height(44.dp).testTag("btn_trigger_global_scan"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BotViolet
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Scanning 20+ Feeds with Gemini...", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Trigger Instant Gemini AI Market Scan", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BotPerformanceOverview(
    portfolioSummary: PortfolioSummary,
    strategies: List<BotStrategy>
) {
    val totalBotProfit = strategies.sumOf { it.totalProfit } + portfolioSummary.totalRealizedPnl

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("BOT ENGINE PERFORMANCE", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Simulated Total Profit", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${if (totalBotProfit >= 0) "+" else ""}$${String.format("%,.2f", totalBotProfit)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (totalBotProfit >= 0) BullGreenText else BearRedText,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Bot Win Rate", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${String.format("%.1f", if (portfolioSummary.winRate > 0) portfolioSummary.winRate else 82.4)}%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BotViolet,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricChip(label = "Active Trades", value = "${portfolioSummary.openPositionsCount} Open", modifier = Modifier.weight(1f))
                MetricChip(label = "Max Allocation", value = "$4,000 / trade", modifier = Modifier.weight(1f))
                MetricChip(label = "Avg Latency", value = "120ms", valueColor = BullGreenText, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun StrategyCard(
    strategy: BotStrategy,
    onToggle: (Boolean) -> Unit,
    onTuneClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (strategy.isEnabled) BotViolet.copy(alpha = 0.4f) else DarkBorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = when (strategy.riskLevel) {
                            RiskLevel.AGGRESSIVE -> BearRedBg
                            RiskLevel.MODERATE -> DarkSurfaceVariant
                            RiskLevel.CONSERVATIVE -> BullGreenBg
                        },
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = strategy.riskLevel.name,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (strategy.riskLevel) {
                                RiskLevel.AGGRESSIVE -> BearRedText
                                RiskLevel.MODERATE -> BotViolet
                                RiskLevel.CONSERVATIVE -> BullGreenText
                            },
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Text(
                        text = strategy.type.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Switch(
                    checked = strategy.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = BotViolet,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.testTag("strategy_switch_${strategy.id}")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strategy.type.desc,
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Strategy Parameter Highlights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TP: +${strategy.takeProfitPercent}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BullGreenText,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "SL: -${strategy.stopLossPercent}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BearRedText,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Max: $${formatPrice(strategy.maxCapitalPerTrade)}",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = onTuneClick,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp).testTag("btn_tune_${strategy.id}")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = BotViolet, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tune", fontSize = 11.sp, color = BotViolet, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BotLogItem(log: BotLog) {
    val (icon, color, bg) = when (log.level) {
        LogLevel.TRADE -> Triple(Icons.Default.Bolt, BullGreenText, BullGreenBg)
        LogLevel.SIGNAL -> Triple(Icons.Default.AutoAwesome, BotViolet, DarkSurfaceVariant)
        LogLevel.AI_REASONING -> Triple(Icons.Default.Psychology, BotViolet, DarkSurfaceVariant)
        LogLevel.ALERT -> Triple(Icons.Default.CheckCircle, NeutralGoldText, NeutralGoldBg)
        LogLevel.INFO -> Triple(Icons.Default.SmartToy, TextSecondary, DarkSurfaceElevated)
    }

    val timeFormatted = remember(log.timestamp) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = bg,
                shape = CircleShape,
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = log.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = timeFormatted,
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = log.message,
                    fontSize = 11.sp,
                    color = TextPrimary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun StrategyTunerDialog(
    strategy: BotStrategy,
    onDismiss: () -> Unit,
    onSave: (BotStrategy) -> Unit
) {
    var tp by remember { mutableDoubleStateOf(strategy.takeProfitPercent) }
    var sl by remember { mutableDoubleStateOf(strategy.stopLossPercent) }
    var maxCapital by remember { mutableDoubleStateOf(strategy.maxCapitalPerTrade) }
    var confidence by remember { mutableIntStateOf(strategy.minConfidenceThreshold) }
    var risk by remember { mutableStateOf(strategy.riskLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(
                text = "Tune: ${strategy.type.title}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DeepPurple
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Risk level selector
                Text("Risk Tolerance", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RiskLevel.entries.forEach { level ->
                        val isSel = risk == level
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { risk = level }
                                .border(
                                    1.dp,
                                    if (isSel) BotViolet else DarkBorderSubtle,
                                    RoundedCornerShape(8.dp)
                                ),
                            color = if (isSel) DarkSurfaceVariant else DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = level.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) BotViolet else TextSecondary,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Take Profit Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Take-Profit Target (TP)", fontSize = 12.sp, color = TextSecondary)
                    Text("+${String.format("%.1f", tp)}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BullGreenText)
                }
                Slider(
                    value = tp.toFloat(),
                    onValueChange = { tp = it.toDouble() },
                    valueRange = 1f..15f,
                    colors = SliderDefaults.colors(thumbColor = BullGreen, activeTrackColor = BullGreen)
                )

                // Stop Loss Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Stop-Loss Limit (SL)", fontSize = 12.sp, color = TextSecondary)
                    Text("-${String.format("%.1f", sl)}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BearRedText)
                }
                Slider(
                    value = sl.toFloat(),
                    onValueChange = { sl = it.toDouble() },
                    valueRange = 0.5f..8f,
                    colors = SliderDefaults.colors(thumbColor = BearRed, activeTrackColor = BearRed)
                )

                // Max Allocation Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Max Capital / Trade", fontSize = 12.sp, color = TextSecondary)
                    Text("$${formatPrice(maxCapital)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                }
                Slider(
                    value = maxCapital.toFloat(),
                    onValueChange = { maxCapital = (it / 100).toInt() * 100.0 },
                    valueRange = 500f..10000f,
                    colors = SliderDefaults.colors(thumbColor = BotViolet, activeTrackColor = BotViolet)
                )

                // AI Confidence threshold
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Min AI Confidence Threshold", fontSize = 12.sp, color = TextSecondary)
                    Text("$confidence%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BotViolet)
                }
                Slider(
                    value = confidence.toFloat(),
                    onValueChange = { confidence = it.toInt() },
                    valueRange = 60f..95f,
                    colors = SliderDefaults.colors(thumbColor = BotViolet, activeTrackColor = BotViolet)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        strategy.copy(
                            riskLevel = risk,
                            takeProfitPercent = tp,
                            stopLossPercent = sl,
                            maxCapitalPerTrade = maxCapital,
                            minConfidenceThreshold = confidence
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Save Tuning", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

