package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PositionDao {
    @Query("SELECT * FROM positions WHERE status = 'OPEN' ORDER BY openTime DESC")
    fun getOpenPositions(): Flow<List<PositionEntity>>

    @Query("SELECT * FROM positions WHERE status = 'CLOSED' ORDER BY closeTime DESC")
    fun getClosedPositions(): Flow<List<PositionEntity>>

    @Query("SELECT * FROM positions ORDER BY openTime DESC")
    fun getAllPositions(): Flow<List<PositionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosition(position: PositionEntity): Long

    @Update
    suspend fun updatePosition(position: PositionEntity)

    @Query("UPDATE positions SET currentPrice = :price WHERE symbol = :symbol AND status = 'OPEN'")
    suspend fun updateCurrentPriceForSymbol(symbol: String, price: Double)

    @Query("DELETE FROM positions WHERE id = :id")
    suspend fun deletePosition(id: Long)

    @Query("DELETE FROM positions")
    suspend fun clearAllPositions()
}

@Dao
interface BotLogDao {
    @Query("SELECT * FROM bot_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<BotLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: BotLogEntity): Long

    @Query("DELETE FROM bot_logs")
    suspend fun clearLogs()
}

@Dao
interface PriceAlertDao {
    @Query("SELECT * FROM price_alerts ORDER BY createdAt DESC")
    fun getAllAlerts(): Flow<List<PriceAlertEntity>>

    @Query("SELECT * FROM price_alerts WHERE isTriggered = 0")
    fun getActiveAlerts(): Flow<List<PriceAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: PriceAlertEntity): Long

    @Update
    suspend fun updateAlert(alert: PriceAlertEntity)

    @Query("DELETE FROM price_alerts WHERE id = :id")
    suspend fun deleteAlert(id: Long)
}

@Dao
interface WatchlistDao {
    @Query("SELECT symbol FROM watchlist")
    fun getWatchlistSymbols(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE symbol = :symbol")
    suspend fun removeFromWatchlist(symbol: String)
}

@Dao
interface PortfolioSettingsDao {
    @Query("SELECT * FROM portfolio_settings WHERE id = 1")
    fun getSettings(): Flow<PortfolioSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: PortfolioSettingsEntity)
}
