package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.example.ui.components.TradingDashboard
import com.example.ui.theme.ERobotTheme
import com.example.viewmodel.TradingViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TradingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } catch (e: Exception) {
            // App check fallback
        }

        setContent {
            ERobotTheme {
                val account by viewModel.account.collectAsState()
                val riskSettings by viewModel.riskSettings.collectAsState()
                val selectedSymbol by viewModel.selectedSymbol.collectAsState()
                val selectedTimeframe by viewModel.selectedTimeframe.collectAsState()
                val trendScore by viewModel.trendScore.collectAsState()
                val trendStatus by viewModel.trendStatus.collectAsState()
                val isBotActive by viewModel.isBotActive.collectAsState()
                val isCheckingQuality by viewModel.isCheckingQuality.collectAsState()
                val aiAnalysisText by viewModel.aiAnalysisText.collectAsState()
                val trades by viewModel.trades.collectAsState()
                val candles by viewModel.candles.collectAsState()

                TradingDashboard(
                    account = account,
                    riskSettings = riskSettings,
                    selectedSymbol = selectedSymbol,
                    selectedTimeframe = selectedTimeframe,
                    trendScore = trendScore,
                    trendStatus = trendStatus,
                    isBotActive = isBotActive,
                    isCheckingQuality = isCheckingQuality,
                    aiAnalysisText = aiAnalysisText,
                    trades = trades,
                    candles = candles,
                    onSymbolSelected = { viewModel.updateSelectedSymbol(it) },
                    onTimeframeSelected = { viewModel.updateSelectedTimeframe(it) },
                    onUpdateRisk = { viewModel.updateRiskSettings(it) },
                    onUpdateMt5 = { s, l, p -> viewModel.updateMt5Account(s, l, p) },
                    onStartBot = { viewModel.startBot() },
                    onStopBot = { viewModel.stopBot() },
                    onCheckQuality = { viewModel.checkAiQuality() },
                    onOpenOrder = { viewModel.openManualOrder() },
                    onCloseAll = { viewModel.closeAllOrders() }
                )
            }
        }
    }
}
