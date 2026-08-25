package com.example.data.repository

import com.example.data.api.GeminiClient
import com.example.data.local.AppDatabase
import com.example.data.local.BotLogEntity
import com.example.data.local.PortfolioSettingsEntity
import com.example.data.local.PositionEntity
import com.example.data.local.PriceAlertEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.AssetType
import com.example.data.model.BotLog
import com.example.data.model.BotStrategy
import com.example.data.model.CandlePoint
import com.example.data.model.LogLevel
import com.example.data.model.MarketAsset
import com.example.data.model.PortfolioSummary
import com.example.data.model.Position
import com.example.data.model.PositionSide
import com.example.data.model.PositionStatus
import com.example.data.model.PriceAlert
import com.example.data.model.RiskLevel
import com.example.data.model.SignalType
import com.example.data.model.StrategyType
import com.example.data.model.TradeSignal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class MarketRepository(
    private val database: AppDatabase,
    private val geminiClient: GeminiClient = GeminiClient()
) {
    private val repositoryScope = CoroutineScope(Dispatchers.Default + Job())

    private val _assets = MutableStateFlow<List<MarketAsset>>(emptyList())
    val assets: StateFlow<List<MarketAsset>> = _assets.asStateFlow()

    private val _activeSignals = MutableStateFlow<List<TradeSignal>>(emptyList())
    val activeSignals: StateFlow<List<TradeSignal>> = _activeSignals.asStateFlow()

    private val _botStrategies = MutableStateFlow<List<BotStrategy>>(emptyList())
    val botStrategies: StateFlow<List<BotStrategy>> = _botStrategies.asStateFlow()

    private val _isBotRunning = MutableStateFlow(true)
    val isBotRunning: StateFlow<Boolean> = _isBotRunning.asStateFlow()

    private val _cashBalance = MutableStateFlow(50000.0)
    val cashBalance: StateFlow<Double> = _cashBalance.asStateFlow()

    private var simulationJob: Job? = null

    init {
        initializeStrategies()
        initializeAssets()
        loadPersistedSettings()
        startMarketSimulation()
    }

    private fun initializeStrategies() {
        _botStrategies.value = listOf(
            BotStrategy(
                id = "SCALPING",
                type = StrategyType.SCALPING,
                riskLevel = RiskLevel.AGGRESSIVE,
                isEnabled = false,
                maxCapitalPerTrade = 2500.0,
                takeProfitPercent = 2.0,
                stopLossPercent = 1.2,
                minConfidenceThreshold = 85,
                totalTrades = 18,
                winTrades = 14,
                totalProfit = 1420.50
            ),
            BotStrategy(
                id = "MOMENTUM_TREND",
                type = StrategyType.MOMENTUM_TREND,
                riskLevel = RiskLevel.MODERATE,
                isEnabled = true,
                maxCapitalPerTrade = 4000.0,
                takeProfitPercent = 4.5,
                stopLossPercent = 2.2,
                minConfidenceThreshold = 80,
                totalTrades = 24,
                winTrades = 19,
                totalProfit = 3850.80
            ),
            BotStrategy(
                id = "GRID_VOLATILITY",
                type = StrategyType.GRID_VOLATILITY,
                riskLevel = RiskLevel.CONSERVATIVE,
                isEnabled = false,
                maxCapitalPerTrade = 3000.0,
                takeProfitPercent = 3.0,
                stopLossPercent = 2.0,
                minConfidenceThreshold = 75,
                totalTrades = 31,
                winTrades = 26,
                totalProfit = 2190.00
            ),
            BotStrategy(
                id = "SENTIMENT_SURFER",
                type = StrategyType.SENTIMENT_SURFER,
                riskLevel = RiskLevel.MODERATE,
                isEnabled = true,
                maxCapitalPerTrade = 3500.0,
                takeProfitPercent = 5.0,
                stopLossPercent = 2.5,
                minConfidenceThreshold = 85,
                totalTrades = 12,
                winTrades = 10,
                totalProfit = 2740.20
            )
        )
    }

    private fun initializeAssets() {
        val initialList = listOf(
            // Cryptocurrencies
            createInitialAsset("BTC", "Bitcoin", AssetType.CRYPTO, 96450.0, 3.42, 97800.0, 93200.0, 42800000000.0, 1890000000000.0, 58.4, 185.0, 82),
            createInitialAsset("ETH", "Ethereum", AssetType.CRYPTO, 2780.50, 4.15, 2840.0, 2650.0, 21400000000.0, 335000000000.0, 62.1, 14.2, 78),
            createInitialAsset("SOL", "Solana", AssetType.CRYPTO, 198.40, 6.82, 204.50, 184.20, 7800000000.0, 92000000000.0, 69.5, 3.8, 88),
            createInitialAsset("BNB", "BNB Chain", AssetType.CRYPTO, 642.10, -0.85, 655.0, 638.0, 1600000000.0, 93000000000.0, 48.2, -1.2, 54),
            createInitialAsset("XRP", "Ripple", AssetType.CRYPTO, 2.45, 12.30, 2.62, 2.15, 8900000000.0, 139000000000.0, 74.2, 0.08, 91),
            createInitialAsset("DOGE", "Dogecoin", AssetType.CRYPTO, 0.264, -2.40, 0.282, 0.258, 2400000000.0, 38000000000.0, 43.1, -0.005, 49),
            createInitialAsset("AVAX", "Avalanche", AssetType.CRYPTO, 32.80, 5.10, 34.10, 30.90, 890000000.0, 13200000000.0, 61.0, 0.45, 75),
            createInitialAsset("LINK", "Chainlink", AssetType.CRYPTO, 18.90, 8.40, 19.50, 17.20, 940000000.0, 11800000000.0, 67.4, 0.32, 84),
            createInitialAsset("SUI", "Sui Network", AssetType.CRYPTO, 3.85, 14.50, 4.10, 3.30, 1800000000.0, 11200000000.0, 76.8, 0.12, 93),
            createInitialAsset("NEAR", "Near Protocol", AssetType.CRYPTO, 6.20, 4.90, 6.45, 5.85, 620000000.0, 7600000000.0, 59.2, 0.09, 72),

            // Stocks
            createInitialAsset("NVDA", "NVIDIA Corp", AssetType.STOCK, 138.60, 4.25, 141.20, 132.80, 52000000000.0, 3400000000000.0, 68.3, 2.45, 89),
            createInitialAsset("AAPL", "Apple Inc", AssetType.STOCK, 234.50, 0.95, 236.80, 232.10, 28000000000.0, 3550000000000.0, 52.6, 0.82, 64),
            createInitialAsset("TSLA", "Tesla Inc", AssetType.STOCK, 345.80, 7.80, 354.00, 320.50, 39000000000.0, 1100000000000.0, 71.4, 6.80, 86),
            createInitialAsset("MSFT", "Microsoft Corp", AssetType.STOCK, 428.90, 1.15, 432.00, 424.50, 22000000000.0, 3180000000000.0, 54.1, 1.10, 67),
            createInitialAsset("AMZN", "Amazon.com Inc", AssetType.STOCK, 218.40, 2.30, 221.50, 214.20, 29000000000.0, 2280000000000.0, 58.7, 1.85, 73),
            createInitialAsset("GOOGL", "Alphabet Inc", AssetType.STOCK, 186.20, -1.10, 189.50, 184.80, 19000000000.0, 2300000000000.0, 46.5, -0.65, 52),
            createInitialAsset("AMD", "Advanced Micro Dev", AssetType.STOCK, 142.10, 5.60, 145.00, 134.20, 18000000000.0, 230000000000.0, 64.9, 1.95, 80),
            createInitialAsset("META", "Meta Platforms", AssetType.STOCK, 685.40, 3.10, 692.00, 664.00, 24000000000.0, 1740000000000.0, 63.8, 4.30, 79),
            createInitialAsset("SPY", "S&P 500 ETF Trust", AssetType.STOCK, 598.70, 0.85, 601.20, 595.00, 64000000000.0, 580000000000.0, 55.4, 0.75, 68),
            createInitialAsset("QQQ", "Invesco QQQ Trust", AssetType.STOCK, 518.20, 1.75, 522.00, 511.40, 48000000000.0, 310000000000.0, 61.2, 1.45, 76)
        )
        _assets.value = initialList
        generateSignals(initialList)
    }

    private fun createInitialAsset(
        symbol: String,
        name: String,
        type: AssetType,
        price: Double,
        change24h: Double,
        high24h: Double,
        low24h: Double,
        volume: Double,
        marketCap: Double,
        rsi: Double,
        macd: Double,
        sentimentScore: Int
    ): MarketAsset {
        val candles = mutableListOf<CandlePoint>()
        val sparkline = mutableListOf<Double>()
        var curr = price * (1.0 - (change24h / 100.0))
        val now = System.currentTimeMillis()

        for (i in 20 downTo 0) {
            val stepTime = now - (i * 15 * 60 * 1000L)
            val open = curr
            val delta = (Random.nextDouble(-0.015, 0.018)) * open
            val close = (open + delta).coerceAtLeast(1.0)
            val high = max(open, close) + Random.nextDouble(0.0, 0.008 * open)
            val low = min(open, close) - Random.nextDouble(0.0, 0.008 * open)
            val vol = (volume / 96.0) * Random.nextDouble(0.7, 1.4)
            candles.add(CandlePoint(stepTime, open, high, low, close, vol))
            sparkline.add(close)
            curr = close
        }

        // Final candle aligns with current price
        sparkline[sparkline.size - 1] = price

        val ema9 = price * 0.994
        val ema21 = price * 0.985
        val signal = when {
            rsi < 35 -> SignalType.STRONG_BUY
            rsi in 35.0..65.0 && change24h > 0 -> SignalType.BUY
            rsi > 70 -> SignalType.STRONG_SELL
            change24h < -3.0 -> SignalType.SELL
            else -> SignalType.HOLD
        }
        val confidence = when (signal) {
            SignalType.STRONG_BUY -> (88..96).random()
            SignalType.BUY -> (78..88).random()
            SignalType.STRONG_SELL -> (85..93).random()
            SignalType.SELL -> (74..85).random()
            SignalType.HOLD -> (60..72).random()
        }

        return MarketAsset(
            symbol = symbol,
            name = name,
            type = type,
            price = price,
            change24h = change24h,
            high24h = high24h,
            low24h = low24h,
            volume24h = volume,
            marketCap = marketCap,
            sparkline = sparkline,
            candles = candles,
            rsi = rsi,
            macd = macd,
            ema9 = ema9,
            ema21 = ema21,
            currentSignal = signal,
            aiConfidence = confidence,
            sentimentScore = sentimentScore
        )
    }

    private fun loadPersistedSettings() {
        repositoryScope.launch {
            val settings = database.portfolioSettingsDao().getSettings().firstOrNull()
            if (settings != null) {
                _cashBalance.value = settings.cashBalance
                _isBotRunning.value = settings.isBotRunning
            } else {
                database.portfolioSettingsDao().saveSettings(
                    PortfolioSettingsEntity(1, 50000.0, 50000.0, true, "MOMENTUM_TREND")
                )
            }
        }
    }

    private fun startMarketSimulation() {
        simulationJob?.cancel()
        simulationJob = repositoryScope.launch {
            var cycleCount = 0
            while (isActive) {
                delay(1800) // 1.8s live tick cycle
                updateLiveMarketTick()
                cycleCount++

                // Every 6 cycles (~10 seconds), run bot check & alert evaluations
                if (cycleCount % 6 == 0) {
                    evaluatePriceAlerts()
                    if (_isBotRunning.value) {
                        evaluateAutomatedBotTrades()
                    }
                }
            }
        }
    }

    private fun updateLiveMarketTick() {
        val updated = _assets.value.map { asset ->
            // Volatility parameter: crypto has slightly higher beta than stocks
            val volScale = if (asset.type == AssetType.CRYPTO) 0.0035 else 0.0018
            val deltaPct = (Random.nextDouble(-1.0, 1.05) * volScale)
            val newPrice = (asset.price * (1.0 + deltaPct)).coerceAtLeast(0.001)

            val newChange = asset.change24h + (deltaPct * 10.0)
            val newHigh = max(asset.high24h, newPrice)
            val newLow = min(asset.low24h, newPrice)

            // Sparkline update
            val newSpark = asset.sparkline.toMutableList()
            if (newSpark.isNotEmpty()) {
                newSpark[newSpark.size - 1] = newPrice
                if (Random.nextInt(5) == 0 && newSpark.size < 30) {
                    newSpark.add(newPrice)
                }
            }

            // RSI micro adjustment
            val rsiDelta = if (deltaPct > 0) Random.nextDouble(0.1, 0.4) else -Random.nextDouble(0.1, 0.4)
            val newRsi = (asset.rsi + rsiDelta).coerceIn(10.0, 95.0)

            // Signals update
            val newSignal = when {
                newRsi < 32 -> SignalType.STRONG_BUY
                newRsi in 32.0..64.0 && newChange > 0 -> SignalType.BUY
                newRsi > 72 -> SignalType.STRONG_SELL
                newChange < -4.0 -> SignalType.SELL
                else -> SignalType.HOLD
            }

            asset.copy(
                price = newPrice,
                change24h = newChange,
                high24h = newHigh,
                low24h = newLow,
                rsi = newRsi,
                sparkline = newSpark,
                ema9 = asset.ema9 * 0.95 + newPrice * 0.05,
                ema21 = asset.ema21 * 0.98 + newPrice * 0.02,
                currentSignal = newSignal
            )
        }
        _assets.value = updated

        // Update current price of open positions in DB
        repositoryScope.launch {
            updated.forEach { asset ->
                database.positionDao().updateCurrentPriceForSymbol(asset.symbol, asset.price)
            }
        }
    }

    private fun generateSignals(assetList: List<MarketAsset>) {
        val signals = assetList
            .filter { it.currentSignal != SignalType.HOLD }
            .take(6)
            .map { asset ->
                val targetMul = if (asset.currentSignal == SignalType.STRONG_BUY || asset.currentSignal == SignalType.BUY) 1.055 else 0.95
                val slMul = if (asset.currentSignal == SignalType.STRONG_BUY || asset.currentSignal == SignalType.BUY) 0.975 else 1.025
                TradeSignal(
                    id = UUID.randomUUID().toString(),
                    assetSymbol = asset.symbol,
                    assetName = asset.name,
                    assetType = asset.type,
                    signalType = asset.currentSignal,
                    entryPrice = asset.price,
                    targetPrice = asset.price * targetMul,
                    stopLossPrice = asset.price * slMul,
                    confidenceScore = asset.aiConfidence,
                    timeframe = "1h",
                    rationale = "${asset.currentSignal.label} triggered by RSI (${String.format("%.1f", asset.rsi)}) & EMA momentum convergence.",
                    indicators = listOf("RSI 14", "EMA 9/21", "Vol Delta")
                )
            }
        _activeSignals.value = signals
    }

    private suspend fun evaluatePriceAlerts() {
        val activeAlerts = database.priceAlertDao().getActiveAlerts().firstOrNull() ?: return
        val currentAssets = _assets.value.associateBy { it.symbol }

        activeAlerts.forEach { alertEntity ->
            val asset = currentAssets[alertEntity.symbol] ?: return@forEach
            val isConditionMet = if (alertEntity.isAbove) {
                asset.price >= alertEntity.targetPrice
            } else {
                asset.price <= alertEntity.targetPrice
            }

            if (isConditionMet) {
                database.priceAlertDao().updateAlert(
                    alertEntity.copy(isTriggered = true, triggeredAt = System.currentTimeMillis())
                )
                database.botLogDao().insertLog(
                    BotLogEntity(
                        timestamp = System.currentTimeMillis(),
                        level = LogLevel.ALERT.name,
                        title = "🔔 Price Alert Triggered: ${alertEntity.symbol}",
                        message = "${alertEntity.symbol} reached target $${String.format("%.2f", alertEntity.targetPrice)} (Current: $${String.format("%.2f", asset.price)})",
                        symbol = alertEntity.symbol,
                        price = asset.price
                    )
                )
            }
        }
    }

    private suspend fun evaluateAutomatedBotTrades() {
        val openPositions = database.positionDao().getOpenPositions().firstOrNull() ?: emptyList()
        val currentAssets = _assets.value.associateBy { it.symbol }

        // 1. Check open positions for Take Profit / Stop Loss
        openPositions.forEach { posEntity ->
            val pos = posEntity.toDomain()
            val asset = currentAssets[pos.symbol] ?: return@forEach
            val currentPrice = asset.price

            var shouldClose = false
            var closeReason = ""

            if (pos.takeProfit != null) {
                val tpHit = if (pos.side == PositionSide.BUY_LONG) currentPrice >= pos.takeProfit else currentPrice <= pos.takeProfit
                if (tpHit) {
                    shouldClose = true
                    closeReason = "🎯 Take Profit Triggered (+${String.format("%.2f", pos.unrealizedPnlPercent)}%)"
                }
            }

            if (pos.stopLoss != null && !shouldClose) {
                val slHit = if (pos.side == PositionSide.BUY_LONG) currentPrice <= pos.stopLoss else currentPrice >= pos.stopLoss
                if (slHit) {
                    shouldClose = true
                    closeReason = "🛡️ Stop Loss Triggered (${String.format("%.2f", pos.unrealizedPnlPercent)}%)"
                }
            }

            if (shouldClose) {
                closePosition(pos.id, closeReason)
            }
        }

        // 2. Open new automated trades if capacity and setup exists
        if (openPositions.size < 4 && _cashBalance.value > 5000.0) {
            val enabledStrategies = _botStrategies.value.filter { it.isEnabled }
            if (enabledStrategies.isEmpty()) return

            val activeStrategy = enabledStrategies.random()
            val candidateAssets = _assets.value.filter { asset ->
                openPositions.none { it.symbol == asset.symbol } &&
                        (asset.currentSignal == SignalType.STRONG_BUY || asset.currentSignal == SignalType.BUY) &&
                        asset.aiConfidence >= activeStrategy.minConfidenceThreshold
            }

            if (candidateAssets.isNotEmpty()) {
                val targetAsset = candidateAssets.random()
                val tradeCapital = min(activeStrategy.maxCapitalPerTrade, _cashBalance.value * 0.15)
                val quantity = tradeCapital / targetAsset.price

                val tpPrice = targetAsset.price * (1.0 + (activeStrategy.takeProfitPercent / 100.0))
                val slPrice = targetAsset.price * (1.0 - (activeStrategy.stopLossPercent / 100.0))

                val newPos = Position(
                    symbol = targetAsset.symbol,
                    name = targetAsset.name,
                    type = targetAsset.type,
                    side = PositionSide.BUY_LONG,
                    entryPrice = targetAsset.price,
                    currentPrice = targetAsset.price,
                    quantity = quantity,
                    leverage = 1,
                    stopLoss = slPrice,
                    takeProfit = tpPrice,
                    isBotExecuted = true,
                    strategyName = activeStrategy.type.title,
                    openTime = System.currentTimeMillis()
                )

                executeBuyOrder(newPos, tradeCapital, "🤖 AI Bot auto-executed BUY for ${targetAsset.symbol} via ${activeStrategy.type.title} (Conf: ${targetAsset.aiConfidence}%)")
            }
        }
    }

    suspend fun executeBuyOrder(pos: Position, capitalToDeduct: Double, logMessage: String): Long {
        _cashBalance.value = (_cashBalance.value - capitalToDeduct).coerceAtLeast(0.0)
        database.portfolioSettingsDao().saveSettings(
            PortfolioSettingsEntity(1, _cashBalance.value, 50000.0, _isBotRunning.value, "MOMENTUM_TREND")
        )

        val id = database.positionDao().insertPosition(PositionEntity.fromDomain(pos))
        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.TRADE.name,
                title = "⚡ Order Placed: ${pos.side.name} ${pos.symbol}",
                message = logMessage,
                symbol = pos.symbol,
                price = pos.entryPrice
            )
        )
        return id
    }

    suspend fun closePosition(positionId: Long, reason: String) {
        val allPositions = database.positionDao().getAllPositions().firstOrNull() ?: return
        val posEntity = allPositions.find { it.id == positionId && it.status == "OPEN" } ?: return
        val currentAssets = _assets.value.associateBy { it.symbol }
        val currentPrice = currentAssets[posEntity.symbol]?.price ?: posEntity.currentPrice

        val domainPos = posEntity.copy(currentPrice = currentPrice).toDomain()
        val realizedPnl = domainPos.unrealizedPnl
        val capitalReturned = domainPos.totalInvested + realizedPnl

        _cashBalance.value = (_cashBalance.value + capitalReturned).coerceAtLeast(0.0)
        database.portfolioSettingsDao().saveSettings(
            PortfolioSettingsEntity(1, _cashBalance.value, 50000.0, _isBotRunning.value, "MOMENTUM_TREND")
        )

        val closedEntity = posEntity.copy(
            status = PositionStatus.CLOSED.name,
            closeTime = System.currentTimeMillis(),
            closePrice = currentPrice,
            realizedPnl = realizedPnl
        )
        database.positionDao().updatePosition(closedEntity)

        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.TRADE.name,
                title = "🏁 Position Closed: ${closedEntity.symbol} (${if (realizedPnl >= 0) "+" else ""}$${String.format("%.2f", realizedPnl)})",
                message = "$reason | Price: $${String.format("%.2f", currentPrice)}",
                symbol = closedEntity.symbol,
                price = currentPrice
            )
        )
    }

    suspend fun setBotRunning(running: Boolean) {
        _isBotRunning.value = running
        database.portfolioSettingsDao().saveSettings(
            PortfolioSettingsEntity(1, _cashBalance.value, 50000.0, running, "MOMENTUM_TREND")
        )
        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.INFO.name,
                title = if (running) "🟢 AI Trading Bot Activated" else "⏸️ AI Trading Bot Paused",
                message = if (running) "Autonomous execution engine is actively scanning market feeds." else "Autonomous order placement suspended.",
                symbol = null,
                price = null
            )
        )
    }

    fun updateStrategy(strategy: BotStrategy) {
        _botStrategies.value = _botStrategies.value.map {
            if (it.id == strategy.id) strategy else it
        }
    }

    suspend fun runManualGeminiScan(): String {
        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.AI_REASONING.name,
                title = "🧠 Gemini AI Global Market Scan Triggered",
                message = "Scanning multi-asset volatility matrices & macro technical setups...",
                symbol = null,
                price = null
            )
        )

        // Select top candidate to analyze
        val candidate = _assets.value.maxByOrNull { it.aiConfidence } ?: _assets.value.first()
        val analysis = geminiClient.analyzeAsset(candidate)

        val newSignal = geminiClient.generateTradeSignal(candidate)
        _activeSignals.value = listOf(newSignal) + _activeSignals.value.take(5)

        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.SIGNAL.name,
                title = "🎯 AI Trade Signal Generated: ${newSignal.assetSymbol}",
                message = "${newSignal.signalType.label} (Conf: ${newSignal.confidenceScore}%) | Target: $${String.format("%.2f", newSignal.targetPrice)} | ${newSignal.rationale}",
                symbol = newSignal.assetSymbol,
                price = newSignal.entryPrice
            )
        )

        return analysis
    }

    suspend fun addPriceAlert(symbol: String, targetPrice: Double, isAbove: Boolean, note: String) {
        val alert = PriceAlertEntity(
            symbol = symbol,
            targetPrice = targetPrice,
            isAbove = isAbove,
            isTriggered = false,
            createdAt = System.currentTimeMillis(),
            triggeredAt = null,
            note = note
        )
        database.priceAlertDao().insertAlert(alert)
        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.INFO.name,
                title = "🔔 Price Alert Created: $symbol",
                message = "Alert set for $symbol when price ${if (isAbove) "crosses above" else "drops below"} $${String.format("%.2f", targetPrice)}",
                symbol = symbol,
                price = targetPrice
            )
        )
    }

    suspend fun deletePriceAlert(id: Long) {
        database.priceAlertDao().deleteAlert(id)
    }

    suspend fun resetPortfolio() {
        database.positionDao().clearAllPositions()
        _cashBalance.value = 50000.0
        database.portfolioSettingsDao().saveSettings(
            PortfolioSettingsEntity(1, 50000.0, 50000.0, _isBotRunning.value, "MOMENTUM_TREND")
        )
        database.botLogDao().clearLogs()
        database.botLogDao().insertLog(
            BotLogEntity(
                timestamp = System.currentTimeMillis(),
                level = LogLevel.INFO.name,
                title = "🔄 Portfolio Reset to Initial $50,000",
                message = "All paper trading positions and logs cleared.",
                symbol = null,
                price = null
            )
        )
    }

    // Flows for UI
    val openPositions: Flow<List<Position>> = database.positionDao().getOpenPositions().map { list ->
        list.map { it.toDomain() }
    }

    val closedPositions: Flow<List<Position>> = database.positionDao().getClosedPositions().map { list ->
        list.map { it.toDomain() }
    }

    val botLogs: Flow<List<BotLog>> = database.botLogDao().getRecentLogs().map { list ->
        list.map { it.toDomain() }
    }

    val priceAlerts: Flow<List<PriceAlert>> = database.priceAlertDao().getAllAlerts().map { list ->
        list.map { it.toDomain() }
    }

    val portfolioSummary: Flow<PortfolioSummary> = combine(
        _cashBalance,
        database.positionDao().getOpenPositions(),
        database.positionDao().getClosedPositions()
    ) { cash, openEntities, closedEntities ->
        val open = openEntities.map { it.toDomain() }
        val closed = closedEntities.map { it.toDomain() }

        val totalInvested = open.sumOf { it.totalInvested }
        val totalUnrealizedPnl = open.sumOf { it.unrealizedPnl }
        val totalRealizedPnl = closed.sumOf { it.realizedPnl }
        val totalEquity = cash + totalInvested + totalUnrealizedPnl

        val winCount = closed.count { it.realizedPnl > 0 }
        val winRate = if (closed.isNotEmpty()) (winCount.toDouble() / closed.size.toDouble()) * 100.0 else 0.0

        PortfolioSummary(
            cashBalance = cash,
            initialBalance = 50000.0,
            openPositionsCount = open.size,
            totalEquity = totalEquity,
            totalUnrealizedPnl = totalUnrealizedPnl,
            totalRealizedPnl = totalRealizedPnl,
            winRate = winRate
        )
    }

    val geminiService: GeminiClient get() = geminiClient
}
