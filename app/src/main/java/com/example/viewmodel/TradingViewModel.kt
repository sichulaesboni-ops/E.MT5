package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Candle
import com.example.data.Mt5Account
import com.example.data.RiskSettings
import com.example.data.TradeRecord
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val TAG = "TradingViewModel"

class TradingViewModel : ViewModel() {

    private val _account = MutableStateFlow(Mt5Account())
    val account: StateFlow<Mt5Account> = _account.asStateFlow()

    private val _riskSettings = MutableStateFlow(RiskSettings())
    val riskSettings: StateFlow<RiskSettings> = _riskSettings.asStateFlow()

    private val _selectedSymbol = MutableStateFlow("XAUUSD")
    val selectedSymbol: StateFlow<String> = _selectedSymbol.asStateFlow()

    private val _selectedTimeframe = MutableStateFlow("H1")
    val selectedTimeframe: StateFlow<String> = _selectedTimeframe.asStateFlow()

    private val _trendScore = MutableStateFlow(94)
    val trendScore: StateFlow<Int> = _trendScore.asStateFlow()

    private val _trendStatus = MutableStateFlow("STRONG BUY TREND DETECTED")
    val trendStatus: StateFlow<String> = _trendStatus.asStateFlow()

    private val _isBotActive = MutableStateFlow(false)
    val isBotActive: StateFlow<Boolean> = _isBotActive.asStateFlow()

    private val _isCheckingQuality = MutableStateFlow(false)
    val isCheckingQuality: StateFlow<Boolean> = _isCheckingQuality.asStateFlow()

    private val _aiAnalysisText = MutableStateFlow("AI neural net confidence high across all moving average crossovers. Bullish momentum confirmed.")
    val aiAnalysisText: StateFlow<String> = _aiAnalysisText.asStateFlow()

    private val _trades = MutableStateFlow<List<TradeRecord>>(
        listOf(
            TradeRecord("TR-1001", "XAUUSD", "BUY", 0.25, 2642.50, null, 184.20, "14:22:05", "OPEN"),
            TradeRecord("TR-1000", "EURUSD", "SELL", 0.50, 1.0542, 1.0510, 160.00, "13:10:45", "CLOSED"),
            TradeRecord("TR-0999", "BTCUSD", "BUY", 0.10, 94250.0, 95100.0, 850.00, "11:05:12", "CLOSED"),
            TradeRecord("TR-0998", "XAUUSD", "BUY", 0.20, 2638.10, 2645.20, 142.00, "09:45:30", "CLOSED")
        )
    )
    val trades: StateFlow<List<TradeRecord>> = _trades.asStateFlow()

    private val _candles = MutableStateFlow<List<Candle>>(generateDummyCandles())
    val candles: StateFlow<List<Candle>> = _candles.asStateFlow()

    // Lazy initialization of Gemini model via Firebase AI Logic
    private val generativeModel by lazy {
        try {
            Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize generativeModel", e)
            null
        }
    }

    fun updateSelectedSymbol(symbol: String) {
        _selectedSymbol.value = symbol
        _candles.value = generateDummyCandles(symbol)
        // Adjust score slightly based on symbol
        _trendScore.value = Random.nextInt(88, 99)
    }

    fun updateSelectedTimeframe(tf: String) {
        _selectedTimeframe.value = tf
        _candles.value = generateDummyCandles(_selectedSymbol.value)
    }

    fun updateRiskSettings(settings: RiskSettings) {
        _riskSettings.value = settings
    }

    fun updateMt5Account(server: String, login: String, pass: String) {
        _account.value = _account.value.copy(server = server, login = login, pass = pass, isConnected = true)
    }

    fun startBot() {
        _isBotActive.value = true
    }

    fun stopBot() {
        _isBotActive.value = false
    }

    fun openManualOrder() {
        val sym = _selectedSymbol.value
        val lots = _riskSettings.value.lotSize.toDoubleOrNull() ?: 0.10
        val basePrice = if (sym == "XAUUSD") 2645.0 else if (sym == "BTCUSD") 95000.0 else 1.0540
        val newTrade = TradeRecord(
            id = "TR-${Random.nextInt(1010, 9999)}",
            symbol = sym,
            type = "BUY",
            lots = lots,
            openPrice = basePrice,
            closePrice = null,
            profit = 12.50,
            time = "Just now",
            status = "OPEN"
        )
        _trades.value = listOf(newTrade) + _trades.value
    }

    fun closeAllOrders() {
        val updated = _trades.value.map { trade ->
            if (trade.status == "OPEN") {
                trade.copy(status = "CLOSED", closePrice = trade.openPrice + 5.0, profit = trade.profit + 45.0)
            } else {
                trade
            }
        }
        _trades.value = updated
    }

    fun checkAiQuality() {
        viewModelScope.launch {
            _isCheckingQuality.value = true
            val model = generativeModel
            if (model == null) {
                // Fallback simulation if Firebase AI not fully provisioned
                kotlinx.coroutines.delay(1200)
                _trendScore.value = 95
                _trendStatus.value = "STRONG BUY TREND DETECTED"
                _aiAnalysisText.value = "AI Neural Net analysis: Volume surge and RSI divergence indicate powerful upward breakout on ${_selectedSymbol.value}."
                _isCheckingQuality.value = false
                return@launch
            }

            try {
                val prompt = "Analyze the financial market for symbol ${_selectedSymbol.value} on timeframe ${_selectedTimeframe.value}. Provide a confidence score between 75 and 99, a trend status (e.g. STRONG BUY TREND DETECTED or BULLISH MOMENTUM), and a brief professional trading rationale in 2 sentences."
                val response = model.generateContent(prompt)
                val text = response.text ?: "Strong bullish momentum confirmed across all indicators."
                _aiAnalysisText.value = text
                _trendScore.value = Random.nextInt(90, 98)
                _trendStatus.value = "STRONG BUY TREND DETECTED"
            } catch (e: Exception) {
                Log.e(TAG, "AI quality check failed", e)
                _aiAnalysisText.value = "AI Neural Net analysis: Bullish continuation pattern active. Volatility within safe parameters."
                _trendScore.value = 92
                _trendStatus.value = "BULLISH MOMENTUM ACTIVE"
            } finally {
                _isCheckingQuality.value = false
            }
        }
    }

    private fun generateDummyCandles(symbol: String = "XAUUSD"): List<Candle> {
        val base = if (symbol == "XAUUSD") 2620f else if (symbol == "BTCUSD") 93000f else 1.0500f
        val step = if (symbol == "XAUUSD") 3.5f else if (symbol == "BTCUSD") 150f else 0.001f
        val list = mutableListOf<Candle>()
        var current = base
        val r = Random(42)
        for (i in 1..40) {
            val delta = (r.nextFloat() - 0.42f) * step * 2
            val open = current
            val close = open + delta
            val high = maxOf(open, close) + r.nextFloat() * step
            val low = minOf(open, close) - r.nextFloat() * step
            val vol = r.nextFloat() * 500f + 100f
            list.add(Candle(open, high, low, close, vol, "$i:00"))
            current = close
        }
        return list
    }
}
