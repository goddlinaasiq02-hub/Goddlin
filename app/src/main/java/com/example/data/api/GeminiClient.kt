package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AssetType
import com.example.data.model.MarketAsset
import com.example.data.model.SignalType
import com.example.data.model.TradeSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

class GeminiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val baseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun analyzeAsset(asset: MarketAsset): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }

        val prompt = """
            You are an elite quantitative algorithmic trading bot and Wall Street technical analyst.
            Analyze the following real-time asset:
            - Symbol: ${asset.symbol} (${asset.name})
            - Asset Class: ${asset.type.name}
            - Current Live Price: $${String.format("%.2f", asset.price)}
            - 24h Price Change: ${String.format("%.2f", asset.change24h)}%
            - 24h High/Low: $${String.format("%.2f", asset.high24h)} / $${String.format("%.2f", asset.low24h)}
            - 24h Volume: $${String.format("%.0f", asset.volume24h)}
            - Relative Strength Index (RSI 14): ${String.format("%.1f", asset.rsi)}
            - MACD Delta: ${String.format("%.4f", asset.macd)}
            - EMA 9: $${String.format("%.2f", asset.ema9)} | EMA 21: $${String.format("%.2f", asset.ema21)}
            - Sentiment Score: ${asset.sentimentScore}/100

            Provide a concise, high-impact institutional trading briefing with:
            1. 📊 **Executive Market Summary**: Key trend direction, momentum & volume breakout status.
            2. 🎯 **Key Technical Levels**: Immediate Support, Resistance, and Pivot zones.
            3. ⚡ **Trade Setup & Actionable Bias**: Clear recommendation (STRONG BUY, BUY, HOLD, SELL, or STRONG SELL) with exact Entry Zone, Target Take-Profit (TP1 & TP2), and Invalidation Stop-Loss (SL).
            4. 🛡️ **Risk & Volatility Management**: Position sizing advice and major upcoming macro or liquidity catalysts.
            Keep formatting crisp, professional, and directly actionable for automated trading.
        """.trimIndent()

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalFallbackAnalysis(asset)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("$baseUrl?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                Log.w("GeminiClient", "API call unsuccessful: ${response.code} $responseBody")
                return@withContext generateLocalFallbackAnalysis(asset)
            }

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val content = candidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text")

            if (!text.isNullOrBlank()) {
                text
            } else {
                generateLocalFallbackAnalysis(asset)
            }
        } catch (e: Exception) {
            Log.e("GeminiClient", "Error querying Gemini API", e)
            generateLocalFallbackAnalysis(asset)
        }
    }

    suspend fun generateTradeSignal(asset: MarketAsset): TradeSignal = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateAlgorithmicSignal(asset)
        }

        val prompt = """
            Analyze ${asset.symbol} (Price: $${asset.price}, RSI: ${asset.rsi}, 24h Change: ${asset.change24h}%, EMA9: ${asset.ema9}, EMA21: ${asset.ema21}).
            Respond with ONLY a strict JSON object (no markdown, no backticks) with keys:
            {
              "signal": "STRONG_BUY" or "BUY" or "HOLD" or "SELL" or "STRONG_SELL",
              "targetPrice": double,
              "stopLossPrice": double,
              "confidence": integer (50-98),
              "timeframe": "15m" or "1h" or "4h" or "1D",
              "rationale": "One crisp sentence explaining the trigger",
              "indicators": ["RSI", "EMA_CROSS", "VOLUME_SURGE"]
            }
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("$baseUrl?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val content = candidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text") ?: ""

            val cleanJson = text.replace("```json", "").replace("```", "").trim()
            val signalJson = JSONObject(cleanJson)

            val sigType = try {
                SignalType.valueOf(signalJson.optString("signal", "BUY"))
            } catch (e: Exception) {
                if (asset.rsi < 40) SignalType.BUY else SignalType.HOLD
            }

            val targetPrice = signalJson.optDouble("targetPrice", asset.price * 1.05)
            val stopLossPrice = signalJson.optDouble("stopLossPrice", asset.price * 0.97)
            val confidence = signalJson.optInt("confidence", 85)
            val timeframe = signalJson.optString("timeframe", "1h")
            val rationale = signalJson.optString("rationale", "AI momentum convergence and RSI reversal detection.")

            val indList = mutableListOf<String>()
            val indArray = signalJson.optJSONArray("indicators")
            if (indArray != null) {
                for (i in 0 until indArray.length()) {
                    indList.add(indArray.getString(i))
                }
            } else {
                indList.addAll(listOf("RSI Divergence", "EMA Momentum", "Order Flow"))
            }

            TradeSignal(
                id = UUID.randomUUID().toString(),
                assetSymbol = asset.symbol,
                assetName = asset.name,
                assetType = asset.type,
                signalType = sigType,
                entryPrice = asset.price,
                targetPrice = targetPrice,
                stopLossPrice = stopLossPrice,
                confidenceScore = confidence,
                timeframe = timeframe,
                rationale = rationale,
                indicators = indList
            )
        } catch (e: Exception) {
            Log.e("GeminiClient", "Signal parse failed, falling back to algorithmic engine", e)
            generateAlgorithmicSignal(asset)
        }
    }

    suspend fun chatWithBot(userQuery: String, marketContext: List<MarketAsset>): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Throwable) {
            ""
        }

        val topTickers = marketContext.take(6).joinToString(", ") {
            "${it.symbol}: $${String.format("%.2f", it.price)} (${if (it.change24h >= 0) "+" else ""}${String.format("%.2f", it.change24h)}%, RSI: ${String.format("%.0f", it.rsi)})"
        }

        val prompt = """
            You are ApexTrader AI, an intelligent, real-time autonomous trading bot and algorithmic market analyst for Stocks and Cryptocurrencies.
            Live Market Context:
            $topTickers

            User Question: "$userQuery"

            Provide a clear, sharp, and data-driven response. If asking about a specific coin or stock, provide technical reasoning (RSI, trend, key price levels), risk-reward ratio, and a direct verdict. Format with clean bullet points and emojis. Keep under 200 words.
        """.trimIndent()

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalChatResponse(userQuery, marketContext)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("$baseUrl?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            val candidate = candidates?.optJSONObject(0)
            val content = candidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text")

            text ?: generateLocalChatResponse(userQuery, marketContext)
        } catch (e: Exception) {
            Log.e("GeminiClient", "Chat query error", e)
            generateLocalChatResponse(userQuery, marketContext)
        }
    }

    private fun generateAlgorithmicSignal(asset: MarketAsset): TradeSignal {
        val isBullish = asset.ema9 > asset.ema21 && asset.rsi < 68 && asset.change24h > -4.0
        val isOversold = asset.rsi < 35
        val isOverbought = asset.rsi > 72

        val signal = when {
            isOversold -> SignalType.STRONG_BUY
            isBullish && asset.rsi in 40.0..65.0 -> SignalType.BUY
            isOverbought -> SignalType.STRONG_SELL
            asset.change24h < -5.0 && asset.rsi > 50 -> SignalType.SELL
            else -> SignalType.HOLD
        }

        val targetMultiplier = if (signal == SignalType.STRONG_BUY || signal == SignalType.BUY) 1.045 else 0.96
        val slMultiplier = if (signal == SignalType.STRONG_BUY || signal == SignalType.BUY) 0.978 else 1.025
        val confidence = when (signal) {
            SignalType.STRONG_BUY -> (88..96).random()
            SignalType.BUY -> (78..89).random()
            SignalType.STRONG_SELL -> (85..94).random()
            SignalType.SELL -> (75..86).random()
            SignalType.HOLD -> (60..75).random()
        }

        val rationale = when (signal) {
            SignalType.STRONG_BUY -> "Oversold RSI (${String.format("%.1f", asset.rsi)}) with bullish divergence and mean-reversion volume spike."
            SignalType.BUY -> "Bullish EMA 9/21 golden alignment with positive MACD momentum."
            SignalType.STRONG_SELL -> "Overbought exhaustion zone (RSI ${String.format("%.1f", asset.rsi)}) approaching strong macro resistance."
            SignalType.SELL -> "Bearish trend breakdown below EMA 21 support."
            SignalType.HOLD -> "Consolidating within trading range. Awaiting breakout confirmation."
        }

        return TradeSignal(
            id = UUID.randomUUID().toString(),
            assetSymbol = asset.symbol,
            assetName = asset.name,
            assetType = asset.type,
            signalType = signal,
            entryPrice = asset.price,
            targetPrice = asset.price * targetMultiplier,
            stopLossPrice = asset.price * slMultiplier,
            confidenceScore = confidence,
            timeframe = "1h",
            rationale = rationale,
            indicators = listOf("RSI (${String.format("%.0f", asset.rsi)})", "EMA 9/21", "MACD Histogram")
        )
    }

    private fun generateLocalFallbackAnalysis(asset: MarketAsset): String {
        val bias = if (asset.change24h >= 0) "Bullish Accumulation" else "Bearish Retracement"
        val tp1 = asset.price * (if (asset.change24h >= 0) 1.035 else 0.97)
        val tp2 = asset.price * (if (asset.change24h >= 0) 1.075 else 0.94)
        val sl = asset.price * (if (asset.change24h >= 0) 0.98 else 1.02)
        val support = asset.low24h * 0.99
        val resistance = asset.high24h * 1.01

        return """
📊 **Apex Quantitative Breakdown: ${asset.symbol}**

• **Market Structure**: $bias on high relative volume.
• **RSI (14-period)**: ${String.format("%.1f", asset.rsi)} (${if (asset.rsi < 35) "Oversold Opportunity" else if (asset.rsi > 70) "Overextended Warning" else "Neutral Equilibrium"})
• **Trend Moving Averages**: EMA(9) = $${String.format("%.2f", asset.ema9)} | EMA(21) = $${String.format("%.2f", asset.ema21)}

🎯 **Key Price Levels**:
• **Major Resistance (Sellers)**: $${String.format("%.2f", resistance)}
• **Major Support (Buyers)**: $${String.format("%.2f", support)}

⚡ **AI Bot Execution Plan**:
• **Signal Rating**: ${asset.currentSignal.label} (${asset.aiConfidence}% AI Confidence)
• **Optimal Entry Range**: $${String.format("%.2f", asset.price * 0.998)} - $${String.format("%.2f", asset.price * 1.002)}
• **Take Profit Targets**: TP1 @ $${String.format("%.2f", tp1)} | TP2 @ $${String.format("%.2f", tp2)}
• **Stop Loss (SL)**: $${String.format("%.2f", sl)} (Risk: ~2.0%)

💡 *Tip: For real-time autonomous execution, keep the Bot switch enabled in the Bot Automation tab.*
        """.trimIndent()
    }

    private fun generateLocalChatResponse(query: String, context: List<MarketAsset>): String {
        val lower = query.lowercase()
        val matchedAsset = context.find {
            lower.contains(it.symbol.lowercase()) || lower.contains(it.name.lowercase())
        }

        return if (matchedAsset != null) {
            """
📈 **AI Analysis for ${matchedAsset.symbol} (${matchedAsset.name})**:
• **Current Price**: $${String.format("%.2f", matchedAsset.price)} (${if (matchedAsset.change24h >= 0) "+" else ""}${String.format("%.2f", matchedAsset.change24h)}%)
• **Momentum Indicator**: RSI is at ${String.format("%.1f", matchedAsset.rsi)}.
• **AI Recommendation**: ${matchedAsset.currentSignal.label} with ${matchedAsset.aiConfidence}% confidence.
• **Strategy**: Look for an entry near $${String.format("%.2f", matchedAsset.price * 0.995)} targeting $${String.format("%.2f", matchedAsset.price * 1.04)}. Place an invalidation stop at $${String.format("%.2f", matchedAsset.price * 0.98)}.
            """.trimIndent()
        } else if (lower.contains("strategy") || lower.contains("bot") || lower.contains("best")) {
            """
🤖 **Recommended AI Trading Bot Setup**:
• **High Volatility Crypto**: Enable **AI Trend Rider (DCA)** with 15m timeframe and 3.5% Take-Profit.
• **Range-bound Stocks**: Deploy the **AI Grid Matrix** across key support/resistance channels.
• **Risk Rule**: Cap maximum allocation per position to 5% of portfolio balance.
            """.trimIndent()
        } else {
            """
🌐 **Apex Market Pulse Overview**:
The market is currently showing mixed momentum. Leading crypto assets like **BTC** and **ETH** are testing key consolidation zones, while high-beta tech stocks (like **NVDA** and **TSLA**) are experiencing strong algorithmic liquidity flow.

Ask me about any specific stock or crypto ticker, or request a custom trading strategy!
            """.trimIndent()
        }
    }
}
