package com.example.ui.hubs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.FinancialEngine
import com.example.model.*
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockExchangeHub(
    gameState: GameState,
    marketCatalog: List<TradableAsset>,
    currentTrend: MarketTrend,
    onBuyAsset: (TradableAsset, units: Double) -> Unit,
    onSellAsset: (TradableAsset, units: Double) -> Unit,
    onAddSip: (SipInstruction) -> Unit,
    onToggleSip: (String, Boolean) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var tradeAsset by remember { mutableStateOf<TradableAsset?>(null) }
    var isTradeBuy by remember { mutableStateOf(true) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val totalPortfolioValue = remember(gameState.portfolio, marketCatalog) {
        gameState.portfolio.sumOf { holding ->
            val asset = marketCatalog.find { it.id == holding.assetId }
            val currentPrice = asset?.currentPrice ?: holding.avgBuyPrice
            (holding.units * currentPrice).toLong()
        }
    }

    val totalInvestedValue = remember(gameState.portfolio) {
        gameState.portfolio.sumOf { (it.units * it.avgBuyPrice).toLong() }
    }

    val totalProfitLoss = totalPortfolioValue - totalInvestedValue
    val profitLossPercent = if (totalInvestedValue > 0) (totalProfitLoss.toDouble() / totalInvestedValue.toDouble()) * 100.0 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("📈 National Stock Exchange (NSE Sim)", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Portfolio Value: ${FinancialEngine.formatRupees(totalPortfolioValue)} (${if (totalProfitLoss >= 0) "+" else ""}${FinancialEngine.formatRupees(totalProfitLoss)})",
                            fontSize = 12.sp,
                            color = if (totalProfitLoss >= 0) EmeraldLight else CrimsonExpense
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavySurface,
                    titleContentColor = TextLight
                )
            )
        },
        snackbarHost = {
            snackbarMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("OK", color = GoldLight)
                        }
                    }
                ) {
                    Text(msg)
                }
            }
        },
        containerColor = DeepNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Market Sentiment Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Market Trend: ", fontSize = 12.sp, color = TextMuted)
                        Text(currentTrend.displayName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                    }
                    Text("Simulated Market (₹ INR)", fontSize = 11.sp, color = GoldLight)
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NavySurface,
                contentColor = TextLight,
                indicator = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Market Watch", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Portfolio (${gameState.portfolio.size})", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("SIP Plans (${gameState.sips.size})", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> MarketWatchTab(
                    assets = marketCatalog,
                    onOpenTrade = { asset, isBuy ->
                        tradeAsset = asset
                        isTradeBuy = isBuy
                    }
                )
                1 -> PortfolioTab(
                    gameState = gameState,
                    marketCatalog = marketCatalog,
                    totalInvested = totalInvestedValue,
                    totalCurrent = totalPortfolioValue,
                    totalPnl = totalProfitLoss,
                    pnlPercent = profitLossPercent,
                    onSell = { asset ->
                        tradeAsset = asset
                        isTradeBuy = false
                    }
                )
                2 -> SipTab(
                    gameState = gameState,
                    marketCatalog = marketCatalog,
                    onAddSip = { sip ->
                        onAddSip(sip)
                        snackbarMessage = "Created automated monthly SIP of ${FinancialEngine.formatRupees(sip.monthlyAmount)} into ${sip.assetName}!"
                    },
                    onToggleSip = onToggleSip
                )
            }
        }

        // Trade Dialog (Buy / Sell)
        tradeAsset?.let { asset ->
            TradeBottomSheet(
                asset = asset,
                isBuy = isTradeBuy,
                gameState = gameState,
                onDismiss = { tradeAsset = null },
                onExecuteTrade = { units ->
                    if (isTradeBuy) {
                        val cost = (units * asset.currentPrice).toLong()
                        if (gameState.bankBalance >= cost) {
                            onBuyAsset(asset, units)
                            snackbarMessage = "Bought ${String.format("%.2f", units)} units of ${asset.symbol} for ${FinancialEngine.formatRupees(cost)}!"
                        } else {
                            snackbarMessage = "Insufficient funds in bank account."
                        }
                    } else {
                        onSellAsset(asset, units)
                        val proceeds = (units * asset.currentPrice).toLong()
                        snackbarMessage = "Sold ${String.format("%.2f", units)} units of ${asset.symbol} for ${FinancialEngine.formatRupees(proceeds)}!"
                    }
                    tradeAsset = null
                }
            )
        }
    }
}

@Composable
private fun MarketWatchTab(
    assets: List<TradableAsset>,
    onOpenTrade: (TradableAsset, isBuy: Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(assets.size) { index ->
            val asset = assets[index]
            val isPositive = asset.monthlyPercentChange >= 0.0

            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(asset.symbol, fontWeight = FontWeight.ExtraBold, color = TextLight, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(NavySurface)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(asset.category, fontSize = 10.sp, color = SkyAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(asset.name, fontSize = 12.sp, color = TextMuted)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(FinancialEngine.formatRupees(asset.currentPrice.toLong()), fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                            Text(
                                "${if (isPositive) "+" else ""}${String.format("%.2f", asset.monthlyPercentChange)}%",
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPositive) EmeraldLight else CrimsonExpense,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mini Canvas Price Sparkline
                    SparklineChart(
                        history = asset.priceHistory,
                        isPositive = isPositive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Risk: ${asset.riskLevel}", fontSize = 11.sp, color = GoldLight)
                            if (asset.dividendYieldPercent > 0.0) {
                                Text("• Div: ${asset.dividendYieldPercent}%", fontSize = 11.sp, color = EmeraldLight)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpenTrade(asset, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("BUY", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SparklineChart(
    history: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val chartColor = if (isPositive) EmeraldLight else CrimsonExpense

    Canvas(modifier = modifier) {
        if (history.size < 2) return@Canvas
        val min = history.minOrNull() ?: 0.0
        val max = history.maxOrNull() ?: 1.0
        val range = (max - min).coerceAtLeast(0.001)

        val path = Path()
        val stepX = size.width / (history.size - 1)

        history.forEachIndexed { i, value ->
            val normY = (1.0 - ((value - min) / range)).toFloat()
            val x = i * stepX
            val y = normY * (size.height - 8f) + 4f

            if (i == 0) path.moveTo(x, y)
            else path.lineTo(x, y)
        }

        drawPath(path = path, color = chartColor, style = Stroke(width = 2.5f))
    }
}

@Composable
private fun PortfolioTab(
    gameState: GameState,
    marketCatalog: List<TradableAsset>,
    totalInvested: Long,
    totalCurrent: Long,
    totalPnl: Long,
    pnlPercent: Double,
    onSell: (TradableAsset) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Portfolio Performance Overview", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Invested", fontSize = 11.sp, color = TextMuted)
                            Text(FinancialEngine.formatRupees(totalInvested), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        }
                        Column {
                            Text("Current Value", fontSize = 11.sp, color = TextMuted)
                            Text(FinancialEngine.formatRupees(totalCurrent), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total P&L", fontSize = 11.sp, color = TextMuted)
                            Text(
                                "${if (totalPnl >= 0) "+" else ""}${FinancialEngine.formatRupees(totalPnl)} (${String.format("%.1f", pnlPercent)}%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (totalPnl >= 0) EmeraldLight else CrimsonExpense
                            )
                        }
                    }
                }
            }
        }

        if (gameState.portfolio.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No stock or fund holdings yet. Explore Market Watch or set up an SIP!", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(gameState.portfolio.size) { index ->
                val holding = gameState.portfolio[index]
                val asset = marketCatalog.find { it.id == holding.assetId }
                val curPrice = asset?.currentPrice ?: holding.avgBuyPrice
                val curVal = (holding.units * curPrice).toLong()
                val invested = (holding.units * holding.avgBuyPrice).toLong()
                val pnl = curVal - invested

                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(holding.symbol, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            Text("${String.format("%.2f", holding.units)} units • Avg: ${FinancialEngine.formatRupees(holding.avgBuyPrice.toLong())}", fontSize = 12.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Current Value: ${FinancialEngine.formatRupees(curVal)} (${if (pnl >= 0) "+" else ""}${FinancialEngine.formatRupees(pnl)})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (pnl >= 0) EmeraldLight else CrimsonExpense
                            )
                        }
                        if (asset != null) {
                            Button(
                                onClick = { onSell(asset) },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("SELL", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SipTab(
    gameState: GameState,
    marketCatalog: List<TradableAsset>,
    onAddSip: (SipInstruction) -> Unit,
    onToggleSip: (String, Boolean) -> Unit
) {
    var selectedAssetId by remember { mutableStateOf(marketCatalog.firstOrNull()?.id ?: "") }
    var sipAmountText by remember { mutableStateOf("5000") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Monthly SIP (Systematic Investment Plan)", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                    }
                    Text("Automate wealth creation. Invests fixed rupee amount every month regardless of market mood.", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Preset SIP amounts
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2000L, 5000L, 10000L, 25000L).forEach { amt ->
                            OutlinedButton(
                                onClick = { sipAmountText = amt.toString() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLight),
                                border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(NavyBorder)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(FinancialEngine.formatRupees(amt), fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = sipAmountText,
                        onValueChange = { sipAmountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly SIP Amount (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = NavyBorder,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val targetAsset = marketCatalog.find { it.id == selectedAssetId } ?: marketCatalog.first()
                            val amt = sipAmountText.toLongOrNull() ?: 0L
                            if (amt > 0L) {
                                onAddSip(
                                    SipInstruction(
                                        id = UUID.randomUUID().toString(),
                                        assetId = targetAsset.id,
                                        assetName = targetAsset.name,
                                        monthlyAmount = amt,
                                        isEnabled = true
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Activate Automated Monthly SIP", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        item {
            Text("Active Monthly SIPs (${gameState.sips.size})", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
        }

        if (gameState.sips.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No active SIPs configured. Start one above to automate Rupee Cost Averaging!", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(gameState.sips.size) { index ->
                val sip = gameState.sips[index]
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sip.assetName, fontWeight = FontWeight.Bold, color = TextLight)
                            Text("Monthly Debit: ${FinancialEngine.formatRupees(sip.monthlyAmount)}", fontSize = 13.sp, color = EmeraldLight, fontWeight = FontWeight.SemiBold)
                            Text(if (sip.isEnabled) "Status: Active • Auto-debits on 1st" else "Status: Paused", fontSize = 12.sp, color = if (sip.isEnabled) SkyAccent else TextMuted)
                        }
                        Switch(
                            checked = sip.isEnabled,
                            onCheckedChange = { onToggleSip(sip.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TradeBottomSheet(
    asset: TradableAsset,
    isBuy: Boolean,
    gameState: GameState,
    onDismiss: () -> Unit,
    onExecuteTrade: (Double) -> Unit
) {
    var amountRupeesText by remember { mutableStateOf("10000") }
    val enteredRupees = amountRupeesText.toDoubleOrNull() ?: 0.0
    val calculatedUnits = if (asset.currentPrice > 0) enteredRupees / asset.currentPrice else 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NavyCard,
        dragHandle = { BottomSheetDefaults.DragHandle(color = NavyBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                "${if (isBuy) "BUY" else "SELL"} ${asset.symbol}",
                fontWeight = FontWeight.ExtraBold,
                color = if (isBuy) EmeraldLight else CrimsonExpense,
                fontSize = 20.sp
            )
            Text(asset.name, fontSize = 13.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Market Price per unit", color = TextMuted, fontSize = 13.sp)
                    Text(FinancialEngine.formatRupees(asset.currentPrice.toLong()), fontWeight = FontWeight.Bold, color = TextLight)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = amountRupeesText,
                onValueChange = { amountRupeesText = it.filter { c -> c.isDigit() } },
                label = { Text("Total Order Value (₹)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isBuy) EmeraldPrimary else CrimsonExpense,
                    unfocusedBorderColor = NavyBorder,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Est. Units: ${String.format("%.4f", calculatedUnits)} shares/units", color = SkyAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (calculatedUnits > 0.0) onExecuteTrade(calculatedUnits)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBuy) EmeraldPrimary else CrimsonExpense
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "${if (isBuy) "Confirm Buy" else "Confirm Sell"} for ${FinancialEngine.formatRupees(enteredRupees.toLong())}",
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isBuy) Color.Black else Color.White,
                    fontSize = 15.sp
                )
            }
        }
    }
}
