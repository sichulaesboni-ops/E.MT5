package com.example.data

data class Candle(
    val open: Float,
    val high: Float,
    val low: Float,
    val close: Float,
    val volume: Float,
    val time: String
)

data class TradeRecord(
    val id: String,
    val symbol: String,
    val type: String, // BUY / SELL
    val lots: Double,
    val openPrice: Double,
    val closePrice: Double?,
    val profit: Double,
    val time: String,
    val status: String // OPEN / CLOSED
)

data class RiskSettings(
    val lotSize: String = "0.10",
    val riskPercent: String = "1.5",
    val stopLossPips: String = "50",
    val takeProfitPips: String = "100",
    val maxDailyLossUSD: String = "500.00",
    val minQualityThreshold: String = "85"
)

data class Mt5Account(
    val server: String = "MetaQuotes-Demo",
    val login: String = "88294102",
    val pass: String = "********",
    val isConnected: Boolean = true,
    val latencyMs: Int = 12
)
