package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.example.ui.components.TradingDashboard
import com.example.ui.theme.ERobotTheme
import com.example.viewmodel.TradingViewModel

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = com.google.firebase.FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: TradingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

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
                    onDisconnectMt5 = { viewModel.disconnectMt5() },
                    onToggleBot = { viewModel.toggleBot(it) }
                )
            }
        }
    }
}
