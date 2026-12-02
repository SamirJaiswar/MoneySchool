package com.example.ui.hubs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.FinancialEngine
import com.example.model.GameState
import com.example.model.OwnedBusiness
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessHub(
    gameState: GameState,
    onStartBusiness: (OwnedBusiness) -> Unit,
    onUpgradeBusiness: (businessId: String, cost: Long) -> Unit,
    onSellBusiness: (OwnedBusiness, exitValuation: Long) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val startupOpportunities = listOf(
        BusinessOpportunity(
            name = "Boutique Cloud Kitchen",
            type = "Food & Hospitality",
            requiredCapital = 350000L,
            estRevenue = 140000L,
            estOpCost = 95000L,
            employees = 4,
            desc = "Multi-brand virtual kitchen delivering healthy grain bowls and biryani via food aggregators."
        ),
        BusinessOpportunity(
            name = "Micro-SaaS AI Automation",
            type = "Software & Tech",
            requiredCapital = 220000L,
            estRevenue = 110000L,
            estOpCost = 45000L,
            employees = 2,
            desc = "Subscription B2B tool automating customer support summaries and lead qualification."
        ),
        BusinessOpportunity(
            name = "Performance Marketing Agency",
            type = "Services & Media",
            requiredCapital = 280000L,
            estRevenue = 180000L,
            estOpCost = 115000L,
            employees = 5,
            desc = "Helping fast-growing Indian D2C brands optimize ad spend, ROAS, and video creative."
        ),
        BusinessOpportunity(
            name = "Artisanal Specialty Coffee Cafe",
            type = "Retail & F&B",
            requiredCapital = 900000L,
            estRevenue = 320000L,
            estOpCost = 210000L,
            employees = 6,
            desc = "Chic neighborhood third-wave cafe with single-origin beans and artisanal bakery."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🚀 Startup & Business District", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Bank Balance: ${FinancialEngine.formatRupees(gameState.bankBalance)} • ${gameState.businesses.size} Ventures Founded",
                            fontSize = 12.sp,
                            color = EmeraldLight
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NavyCard,
                contentColor = TextLight,
                indicator = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Launch Venture", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Active Companies (${gameState.businesses.size})", fontWeight = FontWeight.SemiBold) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(startupOpportunities.size) { index ->
                        val opp = startupOpportunities[index]
                        val estProfit = opp.estRevenue - opp.estOpCost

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
                                        Text(opp.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                                        Text(opp.type, color = SkyAccent, fontSize = 12.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Capital Req.", fontSize = 10.sp, color = TextMuted)
                                        Text(FinancialEngine.formatRupees(opp.requiredCapital), fontWeight = FontWeight.ExtraBold, color = GoldLight, fontSize = 16.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(opp.desc, color = TextMuted, fontSize = 12.sp)

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Est. Revenue: ${FinancialEngine.formatRupees(opp.estRevenue)}/mo", fontSize = 12.sp, color = TextLight)
                                    Text("Est. Net Profit: +${FinancialEngine.formatRupees(estProfit)}/mo", fontSize = 12.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        if (gameState.bankBalance >= opp.requiredCapital) {
                                            val business = OwnedBusiness(
                                                id = UUID.randomUUID().toString(),
                                                name = opp.name,
                                                type = opp.type,
                                                capitalInvested = opp.requiredCapital,
                                                monthlyRevenue = opp.estRevenue,
                                                monthlyOperatingCost = opp.estOpCost,
                                                employees = opp.employees,
                                                level = 1
                                            )
                                            onStartBusiness(business)
                                            snackbarMessage = "🎉 Successfully incorporated ${opp.name}! Starting operations."
                                        } else {
                                            snackbarMessage = "Need ${FinancialEngine.formatRupees(opp.requiredCapital)} in bank balance to launch."
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Invest Capital & Launch Startup", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            } else {
                // Active Ventures
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (gameState.businesses.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text("No businesses founded yet. Review opportunities in the Launch tab!", color = TextMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(gameState.businesses.size) { index ->
                            val b = gameState.businesses[index]
                            val upgradeCost = (b.capitalInvested * 0.4).toLong()
                            val exitValuation = b.capitalInvested + (b.monthlyProfit * 18L).coerceAtLeast(0L)

                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavyCard),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(b.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                                            Text("Scale Level ${b.level} • ${b.employees} Team Members", color = SkyAccent, fontSize = 12.sp)
                                        }
                                        Text("+${FinancialEngine.formatRupees(b.monthlyProfit)}/mo", fontWeight = FontWeight.ExtraBold, color = EmeraldLight, fontSize = 16.sp)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Monthly Revenue: ${FinancialEngine.formatRupees(b.monthlyRevenue)}", fontSize = 12.sp, color = TextLight)
                                        Text("Operating Costs: ${FinancialEngine.formatRupees(b.monthlyOperatingCost)}", fontSize = 12.sp, color = CrimsonExpense)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                if (gameState.bankBalance >= upgradeCost) {
                                                    onUpgradeBusiness(b.id, upgradeCost)
                                                    snackbarMessage = "Upgraded ${b.name} to Level ${b.level + 1}! Monthly profit expanded."
                                                } else {
                                                    snackbarMessage = "Need ${FinancialEngine.formatRupees(upgradeCost)} to scale operations."
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Scale (+20% Profit)\n${FinancialEngine.formatRupees(upgradeCost)}", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                onSellBusiness(b, exitValuation)
                                                snackbarMessage = "🚀 Acquired! Exited ${b.name} for ${FinancialEngine.formatRupees(exitValuation)} cash!"
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Exit / Acquisition\n${FinancialEngine.formatRupees(exitValuation)}", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class BusinessOpportunity(
    val name: String,
    val type: String,
    val requiredCapital: Long,
    val estRevenue: Long,
    val estOpCost: Long,
    val employees: Int,
    val desc: String
)
