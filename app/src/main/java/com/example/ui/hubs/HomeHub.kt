package com.example.ui.hubs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.FinancialEngine
import com.example.model.GameState
import com.example.model.MonthlyExpenses
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeHub(
    gameState: GameState,
    onUpdateExpenses: (MonthlyExpenses) -> Unit,
    onBuyUpgrade: (cost: Long, happiness: Int, health: Int, intelligence: Int, utilitySaving: Long) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏡 My Home & Living", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Monthly Fixed Living Burn: ${FinancialEngine.formatRupees(gameState.expenses.totalLivingExpenses)}",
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
                    text = { Text("Budget & Rent", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Lifestyle Upgrades", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Insurance Shield", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> BudgetTab(gameState, onUpdateExpenses)
                1 -> UpgradesTab(gameState) { cost, happy, health, intel, utilSave ->
                    if (gameState.bankBalance >= cost) {
                        onBuyUpgrade(cost, happy, health, intel, utilSave)
                        snackbarMessage = "Purchased! Enjoy your lifestyle upgrade."
                    } else {
                        snackbarMessage = "Insufficient funds in bank account (Need ${FinancialEngine.formatRupees(cost)})"
                    }
                }
                2 -> InsuranceTab(gameState, onUpdateExpenses)
            }
        }
    }
}

@Composable
private fun BudgetTab(
    gameState: GameState,
    onUpdateExpenses: (MonthlyExpenses) -> Unit
) {
    val expenses = gameState.expenses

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
                    Text("Monthly Living Expenses Breakdown", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Text("These essential outflows are deducted automatically on the 1st of every month.", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(16.dp))

                    ExpenseRow("Rent & Society Maintenance", expenses.rent, "Housing")
                    ExpenseRow("Groceries & Food", expenses.groceries, "Nutrition")
                    ExpenseRow("Transport & Fuel", expenses.transportation, "Commute")
                    ExpenseRow("Utilities (WiFi, Electricity)", expenses.utilities, "Bills")
                    ExpenseRow("Entertainment & Dining Out", expenses.entertainment, "Lifestyle")
                    ExpenseRow("Miscellaneous / Other", expenses.other, "Discretionary")
                    if (expenses.healthInsurance > 0L) ExpenseRow("Health Insurance Premium", expenses.healthInsurance, "Shield")
                    if (expenses.termInsurance > 0L) ExpenseRow("Term Life Insurance Premium", expenses.termInsurance, "Shield")

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = NavyBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Monthly Living Expenses", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            FinancialEngine.formatRupees(expenses.totalLivingExpenses),
                            fontWeight = FontWeight.ExtraBold,
                            color = CrimsonExpense,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Living Optimization Tip", fontWeight = FontWeight.Bold, color = GoldLight)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Your rent is ₹${expenses.rent}/month. Purchasing a starter apartment in the Real Estate Hub or buying an Electric Scooter from the Marketplace can permanently reduce your monthly housing and commuting burn!",
                        fontSize = 13.sp,
                        color = TextLight,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(label: String, amount: Long, categoryTag: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(NavyBorder)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(categoryTag, fontSize = 10.sp, color = TextLight, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = TextLight, fontSize = 14.sp)
        }
        Text(FinancialEngine.formatRupees(amount), fontWeight = FontWeight.SemiBold, color = TextLight, fontSize = 14.sp)
    }
}

@Composable
private fun UpgradesTab(
    gameState: GameState,
    onBuy: (cost: Long, happiness: Int, health: Int, intelligence: Int, utilitySaving: Long) -> Unit
) {
    val upgrades = listOf(
        UpgradeItem(
            id = "ergonomic_desk",
            title = "Ergonomic Home Office & 4K Monitor",
            desc = "Boosts focus, productivity and reduces spinal fatigue while coding.",
            cost = 18000L,
            happinessDelta = 15,
            healthDelta = 10,
            intelligenceDelta = 12,
            utilitySaving = 0L,
            icon = Icons.Default.Computer
        ),
        UpgradeItem(
            id = "smart_energy",
            title = "Smart Solar LED & Energy Kit",
            desc = "Reduces monthly apartment electricity bill by ₹400 every single month.",
            cost = 8500L,
            happinessDelta = 5,
            healthDelta = 0,
            intelligenceDelta = 5,
            utilitySaving = 400L,
            icon = Icons.Default.Bolt
        ),
        UpgradeItem(
            id = "hepa_purifier",
            title = "HEPA Air & Water Filtration System",
            desc = "Filters city smog and tap water, boosting long term health and sleep quality.",
            cost = 14000L,
            happinessDelta = 10,
            healthDelta = 20,
            intelligenceDelta = 0,
            utilitySaving = 0L,
            icon = Icons.Default.Air
        ),
        UpgradeItem(
            id = "home_gym",
            title = "Compact Dumbbells & Yoga Setup",
            desc = "Daily fitness ritual inside your living room without expensive gym fees.",
            cost = 9500L,
            happinessDelta = 12,
            healthDelta = 25,
            intelligenceDelta = 0,
            utilitySaving = 0L,
            icon = Icons.Default.FitnessCenter
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(upgrades.size) { index ->
            val item = upgrades[index]
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NavySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = EmeraldLight)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Text(item.desc, color = TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (item.healthDelta > 0) StatPill("+${item.healthDelta} Health", EmeraldLight)
                            if (item.happinessDelta > 0) StatPill("+${item.happinessDelta} Joy", GoldLight)
                            if (item.utilitySaving > 0) StatPill("-₹${item.utilitySaving}/mo Bills", SkyAccent)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onBuy(item.cost, item.happinessDelta, item.healthDelta, item.intelligenceDelta, item.utilitySaving) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(FinancialEngine.formatRupees(item.cost), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsuranceTab(
    gameState: GameState,
    onUpdateExpenses: (MonthlyExpenses) -> Unit
) {
    val hasHealth = gameState.expenses.healthInsurance > 0L
    val hasTerm = gameState.expenses.termInsurance > 0L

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
                    Text("🛡️ Financial Risk Shields", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Text(
                        "Without insurance, a single hospital emergency can wipe out years of savings and force liquidation of investments. Insurance transfers catastrophic risk away from your balance sheet.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (hasHealth) NavySurface else NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (hasHealth) EmeraldLight else NavyBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Comprehensive Health Insurance (₹10 Lakh Cover)", fontWeight = FontWeight.Bold, color = TextLight)
                        Text("Zero deductible hospital cashless coverage. Shields from medical emergency events.", fontSize = 12.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Premium: ₹850 / month", fontWeight = FontWeight.SemiBold, color = EmeraldLight)
                    }
                    Button(
                        onClick = {
                            val newExp = gameState.expenses.copy(
                                healthInsurance = if (hasHealth) 0L else 850L
                            )
                            onUpdateExpenses(newExp)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasHealth) CrimsonContainer else EmeraldPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (hasHealth) "Cancel" else "Enroll", color = if (hasHealth) Color.White else Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (hasTerm) NavySurface else NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (hasTerm) EmeraldLight else NavyBorder,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Term Life Insurance (₹1 Crore Cover)", fontWeight = FontWeight.Bold, color = TextLight)
                        Text("Pure term cover securing your family against unexpected mortality.", fontSize = 12.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Premium: ₹750 / month", fontWeight = FontWeight.SemiBold, color = EmeraldLight)
                    }
                    Button(
                        onClick = {
                            val newExp = gameState.expenses.copy(
                                termInsurance = if (hasTerm) 0L else 750L
                            )
                            onUpdateExpenses(newExp)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasTerm) CrimsonContainer else EmeraldPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (hasTerm) "Cancel" else "Enroll", color = if (hasTerm) Color.White else Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = 11.sp, color = color, fontWeight = FontWeight.Bold)
    }
}

private data class UpgradeItem(
    val id: String,
    val title: String,
    val desc: String,
    val cost: Long,
    val happinessDelta: Int,
    val healthDelta: Int,
    val intelligenceDelta: Int,
    val utilitySaving: Long,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
