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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.MarketAsset
import com.example.data.model.PriceAlert
import com.example.data.model.SignalType
import com.example.data.model.TradeSignal
import com.example.ui.components.SignalBadge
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

@Composable
fun IntelligenceScreen(
    viewModel: TradingViewModel,
    signals: List<TradeSignal>,
    chatMessages: List<ChatMessage>,
    isChatLoading: Boolean,
    priceAlerts: List<PriceAlert>,
    assets: List<MarketAsset>,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = AI Signals, 1 = Gemini Chat, 2 = Price Alerts
    var showCreateAlertDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(DarkBackground)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Tab Selector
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
                    .border(0.5.dp, DarkBorderSubtle)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("AI Signals (${signals.size})", fontSize = 13.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 0) DeepPurple else TextSecondary) },
                    modifier = Modifier.testTag("tab_ai_signals")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Gemini AI Trader", fontSize = 13.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 1) DeepPurple else TextSecondary) },
                    modifier = Modifier.testTag("tab_gemini_chat")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Alerts (${priceAlerts.count { !it.isTriggered }})", fontSize = 13.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 2) DeepPurple else TextSecondary) },
                    modifier = Modifier.testTag("tab_price_alerts")
                )
            }

            // Tab Content
            when (selectedTab) {
                0 -> SignalsTabContent(
                    signals = signals,
                    onExecuteSignal = { viewModel.executeSignalTrade(it) },
                    onTriggerGlobalScan = { viewModel.triggerGlobalGeminiScan() }
                )
                1 -> GeminiChatTabContent(
                    messages = chatMessages,
                    isLoading = isChatLoading,
                    onSendMessage = { viewModel.sendChatMessage(it) }
                )
                2 -> AlertsTabContent(
                    alerts = priceAlerts,
                    onDeleteAlert = { viewModel.deletePriceAlert(it) },
                    onCreateNew = { showCreateAlertDialog = true }
                )
            }
        }

        if (showCreateAlertDialog) {
            CreatePriceAlertDialog(
                assets = assets,
                onDismiss = { showCreateAlertDialog = false },
                onCreate = { symbol, targetPrice, isAbove, note ->
                    viewModel.createPriceAlert(symbol, targetPrice, isAbove, note)
                    showCreateAlertDialog = false
                }
            )
        }
    }
}

@Composable
fun SignalsTabContent(
    signals: List<TradeSignal>,
    onExecuteSignal: (TradeSignal) -> Unit,
    onTriggerGlobalScan: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BotViolet, modifier = Modifier.size(16.dp))
                            Text("Gemini Quantitative Signals", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                        }
                        Text("High probability setups filtered by AI momentum matrices", fontSize = 11.sp, color = TextSecondary)
                    }

                    Button(
                        onClick = onTriggerGlobalScan,
                        colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp).testTag("btn_rescan_signals")
                    ) {
                        Text("Re-Scan", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        items(signals, key = { it.id }) { signal ->
            TradeSignalCard(signal = signal, onExecute = { onExecuteSignal(signal) })
            Spacer(modifier = Modifier.height(12.dp))
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun TradeSignalCard(
    signal: TradeSignal,
    onExecute: () -> Unit
) {
    val isBuy = signal.signalType == SignalType.STRONG_BUY || signal.signalType == SignalType.BUY
    val signalColor = if (isBuy) BullGreen else BearRed

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(signal.assetSymbol, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    SignalBadge(signalType = signal.signalType)
                }

                Surface(
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${signal.confidenceScore}% AI CONF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BotViolet,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rationale
            Text(
                text = signal.rationale,
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Target vs SL Price Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Entry Price", fontSize = 10.sp, color = TextMuted)
                    Text("$${formatPrice(signal.entryPrice)}", fontSize = 12.sp, color = TextPrimary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
                }
                Column {
                    Text("Target (TP)", fontSize = 10.sp, color = TextMuted)
                    Text("$${formatPrice(signal.targetPrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BullGreen, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text("Stop Loss (SL)", fontSize = 10.sp, color = TextMuted)
                    Text("$${formatPrice(signal.stopLossPrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BearRed, fontFamily = FontFamily.Monospace)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("R:R Ratio", fontSize = 10.sp, color = TextMuted)
                    Text("1:2.4", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeutralGoldText, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1-Tap Execute Signal Button
            Button(
                onClick = onExecute,
                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_execute_signal_${signal.assetSymbol}"),
                colors = ButtonDefaults.buttonColors(containerColor = if (isBuy) BullGreenBg else BearRedBg),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = if (isBuy) BullGreenText else BearRedText, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "1-Tap Execute Signal ($3,000 Allocation)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isBuy) BullGreenText else BearRedText
                )
            }
        }
    }
}

@Composable
fun GeminiChatTabContent(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    onSendMessage: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val submitMessage = {
        if (inputText.isNotBlank() && !isLoading) {
            val textToSend = inputText.trim()
            inputText = ""
            keyboardController?.hide()
            focusManager.clearFocus()
            onSendMessage(textToSend)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg, onPromptClick = { prompt ->
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onSendMessage(prompt)
                })
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = BotViolet, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Gemini AI is analyzing market feeds...", fontSize = 12.sp, color = BotViolet)
                    }
                }
            }
        }

        // Quick Suggestion Chips Ribbon
        val samplePrompts = listOf(
            "Analyze Bitcoin breakout",
            "What stocks have high RSI?",
            "Explain scalp bot risk",
            "Evaluate NVDA targets"
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth().background(DarkSurface).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(samplePrompts) { prompt ->
                Surface(
                    modifier = Modifier
                        .clickable {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            onSendMessage(prompt)
                        }
                        .border(0.5.dp, DarkBorderSubtle, RoundedCornerShape(16.dp)),
                    color = DarkSurfaceVariant,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        color = BotViolet,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Message Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurfaceElevated)
                .border(0.5.dp, DarkBorderSubtle)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f).testTag("chat_input_field"),
                placeholder = { Text("Ask Gemini AI anything about trading...", fontSize = 12.sp, color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submitMessage() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BotViolet,
                    unfocusedBorderColor = DarkBorder,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(20.dp)
            )

            IconButton(
                onClick = { submitMessage() },
                enabled = inputText.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(42.dp)
                    .background(if (inputText.isNotBlank()) BotViolet else DarkBorderSubtle, CircleShape)
                    .testTag("btn_send_chat")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(70.dp))
    }
}

@Composable
fun ChatBubble(
    msg: ChatMessage,
    onPromptClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (msg.isUser) DarkSurfaceVariant else DarkSurface,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 16.dp
            ),
            border = androidx.compose.foundation.BorderStroke(
                0.5.dp,
                if (msg.isUser) BotViolet.copy(alpha = 0.3f) else DarkBorderSubtle
            ),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (!msg.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = BotViolet, modifier = Modifier.size(16.dp))
                        Text("ApexTrader AI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                    }
                }

                Text(
                    text = msg.text,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )

                if (msg.suggestedPrompts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Suggested inquiries:", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    msg.suggestedPrompts.forEach { prompt ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable { onPromptClick(prompt) }
                                .border(0.5.dp, DarkBorderSubtle, RoundedCornerShape(8.dp)),
                            color = DarkSurfaceElevated,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "→ $prompt",
                                fontSize = 11.sp,
                                color = BotViolet,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertsTabContent(
    alerts: List<PriceAlert>,
    onDeleteAlert: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, DarkBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Automated Price Radar", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepPurple)
                        Text("Triggers alerts and logs when targets are hit", fontSize = 11.sp, color = TextSecondary)
                    }

                    Button(
                        onClick = onCreateNew,
                        colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_create_price_alert")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Alert", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }

        if (alerts.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    color = DarkSurface,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Price Alerts Configured", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Set alert targets on any stock or cryptocurrency.", fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        } else {
            items(alerts, key = { it.id }) { alert ->
                PriceAlertItem(alert = alert, onDelete = { onDeleteAlert(alert.id) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun PriceAlertItem(alert: PriceAlert, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(
            0.5.dp,
            if (alert.isTriggered) BullGreen.copy(alpha = 0.5f) else DarkBorderSubtle
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = if (alert.isTriggered) BullGreenBg else NeutralGoldBg,
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (alert.isTriggered) Icons.Default.CheckCircle else Icons.Default.AddAlert,
                            contentDescription = null,
                            tint = if (alert.isTriggered) BullGreenText else NeutralGoldText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(alert.symbol, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            text = if (alert.isAbove) "≥ $${formatPrice(alert.targetPrice)}" else "≤ $${formatPrice(alert.targetPrice)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeutralGoldText,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = if (alert.isTriggered) "TRIGGERED" else alert.note.ifBlank { "Monitoring real-time ticks" },
                        fontSize = 11.sp,
                        color = if (alert.isTriggered) BullGreenText else TextSecondary
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun CreatePriceAlertDialog(
    assets: List<MarketAsset>,
    onDismiss: () -> Unit,
    onCreate: (symbol: String, targetPrice: Double, isAbove: Boolean, note: String) -> Unit
) {
    var selectedSymbol by remember { mutableStateOf(assets.firstOrNull()?.symbol ?: "BTC") }
    val currentAsset = remember(selectedSymbol, assets) { assets.find { it.symbol == selectedSymbol } }
    var targetPriceText by remember(selectedSymbol) { mutableStateOf(currentAsset?.price?.let { String.format("%.2f", it * 1.05) } ?: "100.00") }
    var isAbove by remember { mutableStateOf(true) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = { Text("Set Real-Time Price Alert", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepPurple) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Select Asset", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(assets.take(10)) { a ->
                        val isSel = a.symbol == selectedSymbol
                        Surface(
                            modifier = Modifier
                                .clickable {
                                    selectedSymbol = a.symbol
                                    targetPriceText = String.format("%.2f", a.price * 1.05)
                                }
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

                Spacer(modifier = Modifier.height(12.dp))

                // Condition: Crosses Above / Drops Below
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isAbove = true }
                            .border(1.dp, if (isAbove) BullGreen else DarkBorderSubtle, RoundedCornerShape(8.dp)),
                        color = if (isAbove) BullGreenBg else DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Crosses Above (≥)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAbove) BullGreenText else TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isAbove = false }
                            .border(1.dp, if (!isAbove) BearRed else DarkBorderSubtle, RoundedCornerShape(8.dp)),
                        color = if (!isAbove) BearRedBg else DarkSurfaceElevated,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Drops Below (≤)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isAbove) BearRedText else TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = targetPriceText,
                    onValueChange = { targetPriceText = it },
                    label = { Text("Target Price ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BotViolet,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional Alert Note") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        val price = targetPriceText.toDoubleOrNull() ?: 100.0
                        onCreate(selectedSymbol, price, isAbove, note)
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BotViolet,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = targetPriceText.toDoubleOrNull() ?: 100.0
                    onCreate(selectedSymbol, price, isAbove, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BotViolet),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Set Alert", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

