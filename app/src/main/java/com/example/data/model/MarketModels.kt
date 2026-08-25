package com.example.data.model

enum class AssetType {
    CRYPTO, STOCK
}

enum class SignalType(val label: String) {
    STRONG_BUY("STRONG BUY"),
    BUY("BUY"),
    HOLD("HOLD"),
    SELL("SELL"),
    STRONG_SELL("STRONG SELL")
}

enum class PositionSide {
    BUY_LONG, SELL_SHORT
}

enum class PositionStatus {
    OPEN, CLOSED
}

enum class StrategyType(val title: String, val desc: String) {
    SCALPING("AI High-Freq Scalper", "Captures fast micro-swings using 1m/5m RSI extremes and order book imbalances."),
    MOMENTUM_TREND("AI Trend Rider (DCA)", "Follows EMA 9/21 crossovers & MACD momentum with progressive position scaling."),
    GRID_VOLATILITY("AI Grid Matrix", "Places dynamic volatility buy/sell limits across support and resistance bands."),
    SENTIMENT_SURFER("AI Sentiment & News Surfer", "Leverages Gemini market sentiment scores to front-run trend surges.")
}

enum class RiskLevel {
    CONSERVATIVE, MODERATE, AGGRESSIVE
}

enum class LogLevel {
    INFO, SIGNAL, TRADE, ALERT, AI_REASONING
}

data class CandlePoint(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

data class MarketAsset(
    val symbol: String,
    val name: String,
    val type: AssetType,
    val price: Double,
    val change24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val sparkline: List<Double>,
    val candles: List<CandlePoint>,
    val rsi: Double,
    val macd: Double,
    val ema9: Double,
    val ema21: Double,
    val currentSignal: SignalType,
    val aiConfidence: Int,
    val sentimentScore: Int, // 0 - 100
    val isFavorite: Boolean = false
)

data class TradeSignal(
    val id: String,
    val assetSymbol: String,
    val assetName: String,
    val assetType: AssetType,
    val signalType: SignalType,
    val entryPrice: Double,
    val targetPrice: Double,
    val stopLossPrice: Double,
    val confidenceScore: Int,
    val timeframe: String,
    val rationale: String,
    val indicators: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)

data class BotStrategy(
    val id: String,
    val type: StrategyType,
    val riskLevel: RiskLevel,
    val isEnabled: Boolean,
    val maxCapitalPerTrade: Double,
    val takeProfitPercent: Double,
    val stopLossPercent: Double,
    val minConfidenceThreshold: Int,
    val totalTrades: Int = 0,
    val winTrades: Int = 0,
    val totalProfit: Double = 0.0
)

data class Position(
    val id: Long = 0,
    val symbol: String,
    val name: String,
    val type: AssetType,
    val side: PositionSide,
    val entryPrice: Double,
    val currentPrice: Double,
    val quantity: Double,
    val leverage: Int = 1,
    val stopLoss: Double? = null,
    val takeProfit: Double? = null,
    val isBotExecuted: Boolean = false,
    val strategyName: String = "",
    val openTime: Long = System.currentTimeMillis(),
    val status: PositionStatus = PositionStatus.OPEN,
    val closeTime: Long? = null,
    val closePrice: Double? = null,
    val realizedPnl: Double = 0.0
) {
    val totalInvested: Double get() = (entryPrice * quantity) / leverage
    val unrealizedPnl: Double get() {
        val diff = if (side == PositionSide.BUY_LONG) (currentPrice - entryPrice) else (entryPrice - currentPrice)
        return (diff * quantity) * leverage
    }
    val unrealizedPnlPercent: Double get() {
        if (totalInvested == 0.0) return 0.0
        return (unrealizedPnl / totalInvested) * 100.0
    }
}

data class BotLog(
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val level: LogLevel,
    val title: String,
    val message: String,
    val symbol: String? = null,
    val price: Double? = null
)

data class PriceAlert(
    val id: Long = 0,
    val symbol: String,
    val targetPrice: Double,
    val isAbove: Boolean,
    val isTriggered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val triggeredAt: Long? = null,
    val note: String = ""
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val tradeSignal: TradeSignal? = null,
    val suggestedPrompts: List<String> = emptyList()
)

data class PortfolioSummary(
    val cashBalance: Double,
    val initialBalance: Double = 50000.0,
    val openPositionsCount: Int,
    val totalEquity: Double,
    val totalUnrealizedPnl: Double,
    val totalRealizedPnl: Double,
    val winRate: Double
)
