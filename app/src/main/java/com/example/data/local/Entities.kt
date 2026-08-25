package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AssetType
import com.example.data.model.LogLevel
import com.example.data.model.Position
import com.example.data.model.PositionSide
import com.example.data.model.PositionStatus
import com.example.data.model.BotLog
import com.example.data.model.PriceAlert

@Entity(tableName = "positions")
data class PositionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String,
    val name: String,
    val type: String, // CRYPTO, STOCK
    val side: String, // BUY_LONG, SELL_SHORT
    val entryPrice: Double,
    val currentPrice: Double,
    val quantity: Double,
    val leverage: Int,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val isBotExecuted: Boolean,
    val strategyName: String,
    val openTime: Long,
    val status: String, // OPEN, CLOSED
    val closeTime: Long?,
    val closePrice: Double?,
    val realizedPnl: Double
) {
    fun toDomain(): Position {
        return Position(
            id = id,
            symbol = symbol,
            name = name,
            type = if (type == "CRYPTO") AssetType.CRYPTO else AssetType.STOCK,
            side = if (side == "SELL_SHORT") PositionSide.SELL_SHORT else PositionSide.BUY_LONG,
            entryPrice = entryPrice,
            currentPrice = currentPrice,
            quantity = quantity,
            leverage = leverage,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            isBotExecuted = isBotExecuted,
            strategyName = strategyName,
            openTime = openTime,
            status = if (status == "CLOSED") PositionStatus.CLOSED else PositionStatus.OPEN,
            closeTime = closeTime,
            closePrice = closePrice,
            realizedPnl = realizedPnl
        )
    }

    companion object {
        fun fromDomain(p: Position): PositionEntity {
            return PositionEntity(
                id = p.id,
                symbol = p.symbol,
                name = p.name,
                type = p.type.name,
                side = p.side.name,
                entryPrice = p.entryPrice,
                currentPrice = p.currentPrice,
                quantity = p.quantity,
                leverage = p.leverage,
                stopLoss = p.stopLoss,
                takeProfit = p.takeProfit,
                isBotExecuted = p.isBotExecuted,
                strategyName = p.strategyName,
                openTime = p.openTime,
                status = p.status.name,
                closeTime = p.closeTime,
                closePrice = p.closePrice,
                realizedPnl = p.realizedPnl
            )
        }
    }
}

@Entity(tableName = "bot_logs")
data class BotLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val level: String,
    val title: String,
    val message: String,
    val symbol: String?,
    val price: Double?
) {
    fun toDomain(): BotLog {
        val lvl = try {
            LogLevel.valueOf(level)
        } catch (e: Exception) {
            LogLevel.INFO
        }
        return BotLog(
            id = id,
            timestamp = timestamp,
            level = lvl,
            title = title,
            message = message,
            symbol = symbol,
            price = price
        )
    }

    companion object {
        fun fromDomain(log: BotLog): BotLogEntity {
            return BotLogEntity(
                id = log.id,
                timestamp = log.timestamp,
                level = log.level.name,
                title = log.title,
                message = log.message,
                symbol = log.symbol,
                price = log.price
            )
        }
    }
}

@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String,
    val targetPrice: Double,
    val isAbove: Boolean,
    val isTriggered: Boolean,
    val createdAt: Long,
    val triggeredAt: Long?,
    val note: String
) {
    fun toDomain(): PriceAlert {
        return PriceAlert(
            id = id,
            symbol = symbol,
            targetPrice = targetPrice,
            isAbove = isAbove,
            isTriggered = isTriggered,
            createdAt = createdAt,
            triggeredAt = triggeredAt,
            note = note
        )
    }

    companion object {
        fun fromDomain(a: PriceAlert): PriceAlertEntity {
            return PriceAlertEntity(
                id = a.id,
                symbol = a.symbol,
                targetPrice = a.targetPrice,
                isAbove = a.isAbove,
                isTriggered = a.isTriggered,
                createdAt = a.createdAt,
                triggeredAt = a.triggeredAt,
                note = a.note
            )
        }
    }
}

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val symbol: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "portfolio_settings")
data class PortfolioSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val cashBalance: Double = 50000.0,
    val initialBalance: Double = 50000.0,
    val isBotRunning: Boolean = true,
    val activeStrategyId: String = "MOMENTUM_TREND"
)
