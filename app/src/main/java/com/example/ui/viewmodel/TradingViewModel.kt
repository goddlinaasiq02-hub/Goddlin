package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AssetType
import com.example.data.model.BotLog
import com.example.data.model.BotStrategy
import com.example.data.model.ChatMessage
import com.example.data.model.MarketAsset
import com.example.data.model.PortfolioSummary
import com.example.data.model.Position
import com.example.data.model.PositionSide
import com.example.data.model.PositionStatus
import com.example.data.model.PriceAlert
import com.example.data.model.TradeSignal
import com.example.data.repository.MarketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.min

class TradingViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MarketRepository(database)

    val assets: StateFlow<List<MarketAsset>> = repository.assets
    val activeSignals: StateFlow<List<TradeSignal>> = repository.activeSignals
    val botStrategies: StateFlow<List<BotStrategy>> = repository.botStrategies
    val isBotRunning: StateFlow<Boolean> = repository.isBotRunning
    val cashBalance: StateFlow<Double> = repository.cashBalance

    val openPositions: StateFlow<List<Position>> = repository.openPositions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val closedPositions: StateFlow<List<Position>> = repository.closedPositions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val botLogs: StateFlow<List<BotLog>> = repository.botLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val priceAlerts: StateFlow<List<PriceAlert>> = repository.priceAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val portfolioSummary: StateFlow<PortfolioSummary> = repository.portfolioSummary
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            PortfolioSummary(50000.0, 50000.0, 0, 50000.0, 0.0, 0.0, 0.0)
        )

    // UI States
    private val _selectedAsset = MutableStateFlow<MarketAsset?>(null)
    val selectedAsset: StateFlow<MarketAsset?> = _selectedAsset.asStateFlow()

    private val _aiAnalysisText = MutableStateFlow<String?>(null)
    val aiAnalysisText: StateFlow<String?> = _aiAnalysisText.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _isScanningGlobal = MutableStateFlow(false)
    val isScanningGlobal: StateFlow<Boolean> = _isScanningGlobal.asStateFlow()

    private val _showTradeModal = MutableStateFlow(false)
    val showTradeModal: StateFlow<Boolean> = _showTradeModal.asStateFlow()

    private val _showAlertModal = MutableStateFlow(false)
    val showAlertModal: StateFlow<Boolean> = _showAlertModal.asStateFlow()

    private val _selectedStrategyForTuning = MutableStateFlow<BotStrategy?>(null)
    val selectedStrategyForTuning: StateFlow<BotStrategy?> = _selectedStrategyForTuning.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    init {
        initializeChat()
    }

    private fun initializeChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome_msg",
                isUser = false,
                text = "👋 Welcome to **ApexTrader AI**!\nI am your real-time autonomous trading bot and quantitative market intelligence engine.\n\nYou can ask me for deep technical setups, backtests, sentiment analysis, or risk management strategies.",
                suggestedPrompts = listOf(
                    "Analyze Bitcoin (BTC) breakout potential",
                    "What are the best trading setups right now?",
                    "How should I configure the AI Scalping Bot?",
                    "Evaluate NVDA technical resistance levels"
                )
            )
        )
    }

    fun selectAsset(asset: MarketAsset?) {
        _selectedAsset.value = asset
        _aiAnalysisText.value = null
    }

    fun openTradeModal(asset: MarketAsset) {
        _selectedAsset.value = asset
        _showTradeModal.value = true
    }

    fun closeTradeModal() {
        _showTradeModal.value = false
    }

    fun openAlertModal(asset: MarketAsset) {
        _selectedAsset.value = asset
        _showAlertModal.value = true
    }

    fun closeAlertModal() {
        _showAlertModal.value = false
    }

    fun openStrategyTuner(strategy: BotStrategy) {
        _selectedStrategyForTuning.value = strategy
    }

    fun closeStrategyTuner() {
        _selectedStrategyForTuning.value = null
    }

    fun toggleBotRunning(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBotRunning(enabled)
        }
    }

    fun updateStrategy(strategy: BotStrategy) {
        repository.updateStrategy(strategy)
    }

    fun analyzeAssetWithGemini(asset: MarketAsset) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _selectedAsset.value = asset
            val analysis = repository.geminiService.analyzeAsset(asset)
            _aiAnalysisText.value = analysis
            _isAnalyzing.value = false
        }
    }

    fun triggerGlobalGeminiScan() {
        viewModelScope.launch {
            _isScanningGlobal.value = true
            repository.runManualGeminiScan()
            _isScanningGlobal.value = false
        }
    }

    fun executeManualTrade(
        asset: MarketAsset,
        side: PositionSide,
        investAmount: Double,
        leverage: Int,
        stopLossPct: Double?,
        takeProfitPct: Double?
    ) {
        viewModelScope.launch {
            val entryPrice = asset.price
            val effectiveInvest = min(investAmount, cashBalance.value)
            val totalPositionValue = effectiveInvest * leverage
            val quantity = totalPositionValue / entryPrice

            val slPrice = stopLossPct?.let {
                if (side == PositionSide.BUY_LONG) entryPrice * (1.0 - (it / 100.0))
                else entryPrice * (1.0 + (it / 100.0))
            }

            val tpPrice = takeProfitPct?.let {
                if (side == PositionSide.BUY_LONG) entryPrice * (1.0 + (it / 100.0))
                else entryPrice * (1.0 - (it / 100.0))
            }

            val position = Position(
                symbol = asset.symbol,
                name = asset.name,
                type = asset.type,
                side = side,
                entryPrice = entryPrice,
                currentPrice = entryPrice,
                quantity = quantity,
                leverage = leverage,
                stopLoss = slPrice,
                takeProfit = tpPrice,
                isBotExecuted = false,
                strategyName = "Manual Execution",
                openTime = System.currentTimeMillis()
            )

            repository.executeBuyOrder(
                position,
                effectiveInvest,
                "👤 User executed manual ${side.name} order on ${asset.symbol} ($${formatPrice(effectiveInvest)}, ${leverage}x)"
            )
            _showTradeModal.value = false
        }
    }

    fun executeSignalTrade(signal: TradeSignal) {
        viewModelScope.launch {
            val asset = assets.value.find { it.symbol == signal.assetSymbol } ?: return@launch
            val side = if (signal.signalType == com.example.data.model.SignalType.STRONG_SELL || signal.signalType == com.example.data.model.SignalType.SELL) {
                PositionSide.SELL_SHORT
            } else {
                PositionSide.BUY_LONG
            }
            val invest = min(3000.0, cashBalance.value * 0.2)
            val quantity = invest / asset.price

            val position = Position(
                symbol = asset.symbol,
                name = asset.name,
                type = asset.type,
                side = side,
                entryPrice = asset.price,
                currentPrice = asset.price,
                quantity = quantity,
                leverage = 1,
                stopLoss = signal.stopLossPrice,
                takeProfit = signal.targetPrice,
                isBotExecuted = false,
                strategyName = "AI Signal Trigger: ${signal.signalType.label}",
                openTime = System.currentTimeMillis()
            )

            repository.executeBuyOrder(
                position,
                invest,
                "🎯 User executed AI Signal on ${asset.symbol} (Target: $${formatPrice(signal.targetPrice)})"
            )
        }
    }

    fun closePosition(positionId: Long) {
        viewModelScope.launch {
            repository.closePosition(positionId, "👤 Position closed manually by user")
        }
    }

    fun createPriceAlert(symbol: String, targetPrice: Double, isAbove: Boolean, note: String) {
        viewModelScope.launch {
            repository.addPriceAlert(symbol, targetPrice, isAbove, note)
            _showAlertModal.value = false
        }
    }

    fun deletePriceAlert(alertId: Long) {
        viewModelScope.launch {
            repository.deletePriceAlert(alertId)
        }
    }

    fun resetPortfolio() {
        viewModelScope.launch {
            repository.resetPortfolio()
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = text
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val response = repository.geminiService.chatWithBot(text, assets.value)
            val botMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = response,
                suggestedPrompts = listOf(
                    "Show live AI trading signals",
                    "Scan markets for momentum",
                    "What's my portfolio P&L?"
                )
            )
            _chatMessages.value = _chatMessages.value + botMsg
            _isChatLoading.value = false
        }
    }

    private fun formatPrice(price: Double): String {
        return when {
            price >= 100 -> String.format("%.2f", price)
            price >= 1 -> String.format("%.2f", price)
            else -> String.format("%.4f", price)
        }
    }
}
