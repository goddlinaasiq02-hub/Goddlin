package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetType
import com.example.data.model.MarketAsset
import com.example.ui.components.BotStatusPill
import com.example.ui.components.CandlestickChart
import com.example.ui.components.MetricChip
import com.example.ui.components.SignalBadge
import com.example.ui.components.SparklineCanvas
import com.example.ui.components.TickerMarqueeBar
import com.example.ui.components.formatCompactNumber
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TradingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketScreen(
    viewModel: TradingViewModel,
    assets: List<MarketAsset>,
    isBotRunning: Boolean,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, CRYPTO, STOCKS, GAINERS, HIGH_AI
    val selectedAsset by viewModel.selectedAsset.collectAsStateWithLifecycle()
    val aiAnalysisText by viewModel.aiAnalysisText.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val filteredAssets = remember(assets, searchQuery, selectedFilter) {
        assets.filter { asset ->
            val matchSearch = asset.symbol.contains(searchQuery, ignoreCase = true) ||
                    asset.name.contains(searchQuery, ignoreCase = true)
            val matchFilter = when (selectedFilter) {
                "CRYPTO" -> asset.type == AssetType.CRYPTO
                "STOCKS" -> asset.type == AssetType.STOCK
                "GAINERS" -> asset.change24h > 2.0
                "HIGH_AI" -> asset.aiConfidence >= 85
                else -> true
            }
            matchSearch && matchFilter
        }
    }

    Box(modifier = modifier.fillMaxSize().background(DarkBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Live Marquee Ribbon
            item {
                TickerMarqueeBar(
                    assets = assets,
                    onAssetClick = { viewModel.selectAsset(it) }
                )
            }

            // Header Hero with Fear & Greed + Status
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Market Radar",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepPurple
                            )
                            Text(
                                text = "Real-Time AI Trend & Volatility Stream",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        BotStatusPill(isRunning = isBotRunning)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Market Pulse Banner
                    MarketPulseBanner(assets)

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("market_search_input"),
                        placeholder = { Text("Search 20+ Stocks & Crypto (e.g. BTC, NVDA, ETH)", fontSize = 13.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BotViolet) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BotViolet,
                            unfocusedBorderColor = DarkBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val filters = listOf(
                            "ALL" to "All Assets (${assets.size})",
                            "CRYPTO" to "Crypto (${assets.count { it.type == AssetType.CRYPTO }})",
                            "STOCKS" to "Stocks (${assets.count { it.type == AssetType.STOCK }})",
                            "GAINERS" to "Top Gainers",
                            "HIGH_AI" to "85%+ AI Confidence"
                        )
                        items(filters) { (key, label) ->
                            val isSelected = selectedFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = key },
                                label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DarkSurfaceVariant,
                                    selectedLabelColor = BotViolet,
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) BotViolet else DarkBorderSubtle
                                ),
                                modifier = Modifier.testTag("filter_chip_$key")
                            )
                        }
                    }
                }
            }

            // Asset Cards List
            items(filteredAssets, key = { it.symbol }) { asset ->
                MarketAssetCard(
                    asset = asset,
                    onClick = { viewModel.selectAsset(asset) },
                    onTradeClick = { viewModel.openTradeModal(asset) },
                    onAiAnalyzeClick = { viewModel.analyzeAssetWithGemini(asset) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("asset_card_${asset.symbol}")
                )
            }
        }

        // Asset Detail Bottom Sheet
        if (selectedAsset != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { viewModel.selectAsset(null) },
                sheetState = sheetState,
                containerColor = DarkSurface,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(width = 40.dp, height = 4.dp)
                            .background(DarkBorder, CircleShape)
                    )
                }
            ) {
                AssetDetailSheetContent(
                    asset = selectedAsset!!,
                    aiAnalysisText = aiAnalysisText,
                    isAnalyzing = isAnalyzing,
                    onTradeClick = {
                        viewModel.openTradeModal(selectedAsset!!)
                    },
                    onAlertClick = {
                        viewModel.openAlertModal(selectedAsset!!)
                    },
                    onTriggerAiAnalysis = {
                        viewModel.analyzeAssetWithGemini(selectedAsset!!)
                    },
                    onClose = { viewModel.selectAsset(null) }
                )
            }
        }
    }
}

@Composable
fun MarketPulseBanner(assets: List<MarketAsset>) {
    val gainersCount = assets.count { it.change24h > 0 }
    val losersCount = assets.size - gainersCount
    val avgSentiment = if (assets.isNotEmpty()) assets.map { it.sentimentScore }.average().toInt() else 68

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sentiment
            Column {
                Text("MARKET SENTIMENT", fontSize = 10.sp, color = DeepPurple.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "$avgSentiment/100",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepPurple,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (avgSentiment > 75) "Extreme Greed" else if (avgSentiment > 55) "Greed / Bullish" else "Neutral / Fear",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepPurple
                    )
                }
            }

            // Ratio
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = BullGreenBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = BullGreen, modifier = Modifier.size(14.dp))
                        Text("$gainersCount Bulls", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BullGreenText)
                    }
                }
                Surface(
                    color = BearRedBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.TrendingDown, contentDescription = null, tint = BearRed, modifier = Modifier.size(14.dp))
                        Text("$losersCount Bears", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BearRedText)
                    }
                }
            }
        }
    }
}

@Composable
fun MarketAssetCard(
    asset: MarketAsset,
    onClick: () -> Unit,
    onTradeClick: () -> Unit,
    onAiAnalyzeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPositive = asset.change24h >= 0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Symbol, Name, Price, Change
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Type Badge
                    Surface(
                        color = if (asset.type == AssetType.CRYPTO) DarkSurfaceVariant else CyanGlow,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (asset.type == AssetType.CRYPTO) "CRYPTO" else "STOCK",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (asset.type == AssetType.CRYPTO) BotViolet else CyanText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column {
                        Text(
                            text = asset.symbol,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = asset.name,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Price and 24h Change
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${formatPrice(asset.price)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (isPositive) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (isPositive) BullGreen else BearRed,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${if (isPositive) "+" else ""}${String.format("%.2f", asset.change24h)}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) BullGreen else BearRed,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Middle Row: Sparkline + Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sparkline
                SparklineCanvas(
                    data = asset.sparkline,
                    isPositive = isPositive,
                    modifier = Modifier
                        .width(120.dp)
                        .height(36.dp)
                )

                // Quick Indicators
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricChip(label = "RSI", value = String.format("%.0f", asset.rsi))
                    MetricChip(label = "CONF", value = "${asset.aiConfidence}%", valueColor = BotViolet)
                }

                // Signal Badge
                SignalBadge(signalType = asset.currentSignal)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Quick Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAiAnalyzeClick,
                    modifier = Modifier.weight(1f).height(36.dp).testTag("btn_ai_analyze_${asset.symbol}"),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BotViolet, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Deep Dive", fontSize = 12.sp, color = BotViolet, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onTradeClick,
                    modifier = Modifier.weight(1f).height(36.dp).testTag("btn_trade_${asset.symbol}"),
                    colors = ButtonDefaults.buttonColors(containerColor = BullGreenBg),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BullGreenText, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Trade Now", fontSize = 12.sp, color = BullGreenText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AssetDetailSheetContent(
    asset: MarketAsset,
    aiAnalysisText: String?,
    isAnalyzing: Boolean,
    onTradeClick: () -> Unit,
    onAlertClick: () -> Unit,
    onTriggerAiAnalysis: () -> Unit,
    onClose: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = asset.symbol,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    SignalBadge(signalType = asset.currentSignal)
                }
                Text(
                    text = "${asset.name} • ${asset.type.name}",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${formatPrice(asset.price)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = TextPrimary
                )
                Text(
                    text = "${if (asset.change24h >= 0) "+" else ""}${String.format("%.2f", asset.change24h)}% (24h)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (asset.change24h >= 0) BullGreen else BearRed
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive Candlestick Chart
        Text("Real-Time Candlestick & Technical Radar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))

        CandlestickChart(
            candles = asset.candles,
            ema9 = asset.ema9,
            ema21 = asset.ema21,
            rsi = asset.rsi,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(DarkSurfaceElevated, RoundedCornerShape(14.dp))
                .border(1.dp, DarkBorderSubtle, RoundedCornerShape(14.dp))
                .padding(10.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Key Stats Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricChip(label = "24h High", value = "$${formatPrice(asset.high24h)}", modifier = Modifier.weight(1f))
            MetricChip(label = "24h Low", value = "$${formatPrice(asset.low24h)}", modifier = Modifier.weight(1f))
            MetricChip(label = "24h Volume", value = "$${formatCompactNumber(asset.volume24h)}", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Gemini AI Deep Analysis Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = BotViolet, modifier = Modifier.size(20.dp))
                        Text("Gemini AI Market Intelligence", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                    }

                    Button(
                        onClick = onTriggerAiAnalysis,
                        enabled = !isAnalyzing,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_refresh_ai_analysis")
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(color = BotViolet, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Text(if (aiAnalysisText == null) "Generate" else "Re-Analyze", fontSize = 11.sp, color = BotViolet, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (aiAnalysisText != null) {
                    Text(
                        text = aiAnalysisText,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        lineHeight = 19.sp
                    )
                } else {
                    Text(
                        text = "Tap 'Generate' to run a deep quantitative breakdown powered by Gemini 3.5 Flash (Support/Resistance, Sentiment momentum, and exact Take Profit/Stop Loss targets).",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action Buttons Row: Set Price Alert & Trade
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAlertClick,
                modifier = Modifier.weight(0.8f).height(48.dp).testTag("btn_sheet_set_alert"),
                colors = ButtonDefaults.buttonColors(containerColor = NeutralGoldBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, NeutralGold.copy(alpha = 0.3f))
            ) {
                Icon(Icons.Default.AddAlert, contentDescription = null, tint = NeutralGoldText, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Set Alert", fontSize = 13.sp, color = NeutralGoldText, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onTradeClick,
                modifier = Modifier.weight(1.2f).height(48.dp).testTag("btn_sheet_trade_action"),
                colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Execute Paper Trade", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

