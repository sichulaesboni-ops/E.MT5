package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Mt5Account
import com.example.data.RiskSettings
import com.example.data.TradeRecord
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradingDashboard(
    account: Mt5Account,
    riskSettings: RiskSettings,
    selectedSymbol: String,
    selectedTimeframe: String,
    trendScore: Int,
    trendStatus: String,
    isBotActive: Boolean,
    isCheckingQuality: Boolean,
    aiAnalysisText: String,
    trades: List<TradeRecord>,
    candles: List<com.example.data.Candle>,
    onSymbolSelected: (String) -> Unit,
    onTimeframeSelected: (String) -> Unit,
    onUpdateRisk: (RiskSettings) -> Unit,
    onUpdateMt5: (String, String, String) -> Unit,
    onStartBot: () -> Unit,
    onStopBot: () -> Unit,
    onCheckQuality: () -> Unit,
    onOpenOrder: () -> Unit,
    onCloseAll: () -> Unit
) {
    var serverInput by remember(account.server) { mutableStateOf(account.server) }
    var loginInput by remember(account.login) { mutableStateOf(account.login) }
    var passInput by remember(account.pass) { mutableStateOf(account.pass) }

    var lotSizeInput by remember(riskSettings.lotSize) { mutableStateOf(riskSettings.lotSize) }
    var riskPercentInput by remember(riskSettings.riskPercent) { mutableStateOf(riskSettings.riskPercent) }
    var slInput by remember(riskSettings.stopLossPips) { mutableStateOf(riskSettings.stopLossPips) }
    var tpInput by remember(riskSettings.takeProfitPips) { mutableStateOf(riskSettings.takeProfitPips) }
    var maxLossInput by remember(riskSettings.maxDailyLossUSD) { mutableStateOf(riskSettings.maxDailyLossUSD) }
    var minQualityInput by remember(riskSettings.minQualityThreshold) { mutableStateOf(riskSettings.minQualityThreshold) }

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Surface(
                color = TerminalSurface,
                tonalElevation = 4.dp,
                modifier = Modifier.border(width = 1.dp, color = TerminalBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(TerminalBlue, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ER", fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Monospace)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("E.ROBOT", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TerminalTextPrimary, fontFamily = FontFamily.Monospace)
                                Text("TREND TRADING TERMINAL", fontSize = 10.sp, color = TerminalTextSecondary, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            BadgeTag(label = "MT5: CONNECTED", color = TerminalGreen)
                            BadgeTag(label = "Latency: 12ms", color = TerminalBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = TerminalTextPrimary,
                        edgePadding = 0.dp
                    ) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Dashboard") })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("MT5 & Risk") })
                        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Chart & AI") })
                        Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("History") })
                    }
                }
            }
        },
        containerColor = TerminalBackground
    ) { paddingVals ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingVals)) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 900.dp

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Mt5ConnectionPanel(
                                server = serverInput,
                                onServerChange = { serverInput = it },
                                login = loginInput,
                                onLoginChange = { loginInput = it },
                                pass = passInput,
                                onPassChange = { passInput = it },
                                onConnect = { onUpdateMt5(serverInput, loginInput, passInput) }
                            )

                            RiskManagementPanel(
                                lotSize = lotSizeInput,
                                onLotChange = { lotSizeInput = it },
                                riskPct = riskPercentInput,
                                onRiskPctChange = { riskPercentInput = it },
                                sl = slInput,
                                onSlChange = { slInput = it },
                                tp = tpInput,
                                onTpChange = { tpInput = it },
                                maxLoss = maxLossInput,
                                onMaxLossChange = { maxLossInput = it },
                                minQual = minQualityInput,
                                onMinQualChange = { minQualityInput = it },
                                onSave = {
                                    onUpdateRisk(RiskSettings(lotSizeInput, riskPercentInput, slInput, tpInput, maxLossInput, minQualityInput))
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1.8f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SymbolAiPanel(
                                selectedSymbol = selectedSymbol,
                                selectedTimeframe = selectedTimeframe,
                                trendScore = trendScore,
                                trendStatus = trendStatus,
                                isCheckingQuality = isCheckingQuality,
                                aiAnalysisText = aiAnalysisText,
                                candles = candles,
                                onSymbolSelected = onSymbolSelected,
                                onTimeframeSelected = onTimeframeSelected,
                                onCheckQuality = onCheckQuality
                            )

                            TradeHistoryPanel(trades = trades)
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ActionButtonsPanel(
                                isBotActive = isBotActive,
                                onStartBot = onStartBot,
                                onStopBot = onStopBot,
                                onCheckQuality = onCheckQuality,
                                onOpenOrder = onOpenOrder,
                                onCloseAll = onCloseAll
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (selectedTab) {
                            0 -> {
                                SymbolAiPanel(
                                    selectedSymbol = selectedSymbol,
                                    selectedTimeframe = selectedTimeframe,
                                    trendScore = trendScore,
                                    trendStatus = trendStatus,
                                    isCheckingQuality = isCheckingQuality,
                                    aiAnalysisText = aiAnalysisText,
                                    candles = candles,
                                    onSymbolSelected = onSymbolSelected,
                                    onTimeframeSelected = onTimeframeSelected,
                                    onCheckQuality = onCheckQuality
                                )
                                ActionButtonsPanel(
                                    isBotActive = isBotActive,
                                    onStartBot = onStartBot,
                                    onStopBot = onStopBot,
                                    onCheckQuality = onCheckQuality,
                                    onOpenOrder = onOpenOrder,
                                    onCloseAll = onCloseAll
                                )
                                TradeHistoryPanel(trades = trades)
                            }
                            1 -> {
                                Mt5ConnectionPanel(
                                    server = serverInput,
                                    onServerChange = { serverInput = it },
                                    login = loginInput,
                                    onLoginChange = { loginInput = it },
                                    pass = passInput,
                                    onPassChange = { passInput = it },
                                    onConnect = { onUpdateMt5(serverInput, loginInput, passInput) }
                                )
                                RiskManagementPanel(
                                    lotSize = lotSizeInput,
                                    onLotChange = { lotSizeInput = it },
                                    riskPct = riskPercentInput,
                                    onRiskPctChange = { riskPercentInput = it },
                                    sl = slInput,
                                    onSlChange = { slInput = it },
                                    tp = tpInput,
                                    onTpChange = { tpInput = it },
                                    maxLoss = maxLossInput,
                                    onMaxLossChange = { maxLossInput = it },
                                    minQual = minQualityInput,
                                    onMinQualChange = { minQualityInput = it },
                                    onSave = {
                                        onUpdateRisk(RiskSettings(lotSizeInput, riskPercentInput, slInput, tpInput, maxLossInput, minQualityInput))
                                    }
                                )
                            }
                            2 -> {
                                SymbolAiPanel(
                                    selectedSymbol = selectedSymbol,
                                    selectedTimeframe = selectedTimeframe,
                                    trendScore = trendScore,
                                    trendStatus = trendStatus,
                                    isCheckingQuality = isCheckingQuality,
                                    aiAnalysisText = aiAnalysisText,
                                    candles = candles,
                                    onSymbolSelected = onSymbolSelected,
                                    onTimeframeSelected = onTimeframeSelected,
                                    onCheckQuality = onCheckQuality
                                )
                            }
                            3 -> {
                                TradeHistoryPanel(trades = trades)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeTag(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TerminalPanel(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TerminalBorder, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = TerminalSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TerminalTextSecondary,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun Mt5ConnectionPanel(
    server: String,
    onServerChange: (String) -> Unit,
    login: String,
    onLoginChange: (String) -> Unit,
    pass: String,
    onPassChange: (String) -> Unit,
    onConnect: () -> Unit
) {
    TerminalPanel(title = "MT5 ACCOUNT CONNECTION") {
        OutlinedTextField(
            value = server,
            onValueChange = onServerChange,
            label = { Text("Server", fontFamily = FontFamily.Monospace) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = login,
            onValueChange = onLoginChange,
            label = { Text("Login ID", fontFamily = FontFamily.Monospace) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = onPassChange,
            label = { Text("Password", fontFamily = FontFamily.Monospace) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onConnect,
            colors = ButtonDefaults.buttonColors(containerColor = TerminalBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CONNECT MT5", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RiskManagementPanel(
    lotSize: String,
    onLotChange: (String) -> Unit,
    riskPct: String,
    onRiskPctChange: (String) -> Unit,
    sl: String,
    onSlChange: (String) -> Unit,
    tp: String,
    onTpChange: (String) -> Unit,
    maxLoss: String,
    onMaxLossChange: (String) -> Unit,
    minQual: String,
    onMinQualChange: (String) -> Unit,
    onSave: () -> Unit
) {
    TerminalPanel(title = "RISK MANAGEMENT") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = lotSize,
                onValueChange = onLotChange,
                label = { Text("Lot Size", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = riskPct,
                onValueChange = onRiskPctChange,
                label = { Text("Risk %", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = sl,
                onValueChange = onSlChange,
                label = { Text("Stop Loss (pips)", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = tp,
                onValueChange = onTpChange,
                label = { Text("Take Profit", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = maxLoss,
                onValueChange = onMaxLossChange,
                label = { Text("Max Daily Loss", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = minQual,
                onValueChange = onMinQualChange,
                label = { Text("Min Quality", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onSave,
            colors = ButtonDefaults.buttonColors(containerColor = TerminalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("UPDATE RISK RULES", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
    }
}

@Composable
fun SymbolAiPanel(
    selectedSymbol: String,
    selectedTimeframe: String,
    trendScore: Int,
    trendStatus: String,
    isCheckingQuality: Boolean,
    aiAnalysisText: String,
    candles: List<com.example.data.Candle>,
    onSymbolSelected: (String) -> Unit,
    onTimeframeSelected: (String) -> Unit,
    onCheckQuality: () -> Unit
) {
    TerminalPanel(title = "SYMBOL & AI TREND QUALITY") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val symbols = listOf("XAUUSD", "EURUSD", "GBPUSD", "BTCUSD")
            val timeframes = listOf("M15", "H1", "H4", "D1")

            Box(modifier = Modifier.weight(1f)) {
                var expanded by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedSymbol, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    symbols.forEach { sym ->
                        DropdownMenuItem(
                            text = { Text(sym, fontFamily = FontFamily.Monospace) },
                            onClick = {
                                onSymbolSelected(sym)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                var tfExpanded by remember { mutableStateOf(false) }
                OutlinedButton(onClick = { tfExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedTimeframe, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
                DropdownMenu(expanded = tfExpanded, onDismissRequest = { tfExpanded = false }) {
                    timeframes.forEach { tf ->
                        DropdownMenuItem(
                            text = { Text(tf, fontFamily = FontFamily.Monospace) },
                            onClick = {
                                onTimeframeSelected(tf)
                                tfExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
                    val arcSize = size.minDimension - stroke
                    drawArc(
                        color = TerminalBorder,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                    drawArc(
                        color = TerminalGreen,
                        startAngle = 180f,
                        sweepAngle = (trendScore / 100f) * 180f,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$trendScore%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TerminalGreen, fontFamily = FontFamily.Monospace)
                    Text("AI SCORE", fontSize = 9.sp, color = TerminalTextSecondary, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                BadgeTag(label = trendStatus, color = TerminalGreen)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = aiAnalysisText,
                    fontSize = 12.sp,
                    color = TerminalTextPrimary,
                    fontFamily = FontFamily.Monospace
                )
                if (isCheckingQuality) {
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp), color = TerminalBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        CandlestickChart(candles = candles)
    }
}

@Composable
fun TradeHistoryPanel(trades: List<TradeRecord>) {
    TerminalPanel(title = "TRADE HISTORY & PERFORMANCE") {
        val total = trades.size
        val wins = trades.count { it.profit > 0 }
        val winRate = if (total > 0) (wins * 100 / total) else 0
        val netProfit = trades.sumOf { it.profit }

        Row(
            modifier = Modifier.fillMaxWidth().background(TerminalBackground, RoundedCornerShape(6.dp)).padding(8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem(label = "TOTAL TRADES", value = "$total")
            StatItem(label = "WIN RATE", value = "$winRate%")
            StatItem(label = "NET PROFIT", value = "$${String.format("%.2f", netProfit)}", color = if (netProfit >= 0) TerminalGreen else TerminalRed)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Text("ID", fontSize = 10.sp, color = TerminalTextSecondary, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
            Text("SYM", fontSize = 10.sp, color = TerminalTextSecondary, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
            Text("LOTS", fontSize = 10.sp, color = TerminalTextSecondary, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace)
            Text("PROFIT", fontSize = 10.sp, color = TerminalTextSecondary, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace, textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }

        Divider(color = TerminalBorder)

        trades.take(6).forEach { trade ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trade.id, fontSize = 11.sp, color = TerminalTextPrimary, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
                Text(trade.symbol, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TerminalTextPrimary, modifier = Modifier.weight(1f), fontFamily = FontFamily.Monospace)
                Text("${trade.lots}", fontSize = 11.sp, color = TerminalTextSecondary, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace)
                val pColor = if (trade.profit >= 0) TerminalGreen else TerminalRed
                val sign = if (trade.profit >= 0) "+" else ""
                Text(
                    text = "$sign$${String.format("%.2f", trade.profit)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = pColor,
                    modifier = Modifier.weight(1f),
                    fontFamily = FontFamily.Monospace,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color = TerminalTextPrimary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 9.sp, color = TerminalTextSecondary, fontFamily = FontFamily.Monospace)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun ActionButtonsPanel(
    isBotActive: Boolean,
    onStartBot: () -> Unit,
    onStopBot: () -> Unit,
    onCheckQuality: () -> Unit,
    onOpenOrder: () -> Unit,
    onCloseAll: () -> Unit
) {
    TerminalPanel(title = "E.ROBOT CONTROLS") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onStartBot,
                colors = ButtonDefaults.buttonColors(containerColor = TerminalGreen),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                enabled = !isBotActive
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBotActive) "E.ROBOT ACTIVE" else "START E.ROBOT",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Button(
                onClick = onStopBot,
                colors = ButtonDefaults.buttonColors(containerColor = TerminalRed),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                enabled = isBotActive
            ) {
                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("STOP E.ROBOT", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Button(
                onClick = onCheckQuality,
                colors = ButtonDefaults.buttonColors(containerColor = TerminalBlue),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CHECK QUALITY", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
            }

            OutlinedButton(
                onClick = onOpenOrder,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, TerminalBlue)
            ) {
                Text("OPEN ORDER", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerminalBlue)
            }

            Button(
                onClick = onCloseAll,
                colors = ButtonDefaults.buttonColors(containerColor = TerminalOrange),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CLOSE ALL", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
