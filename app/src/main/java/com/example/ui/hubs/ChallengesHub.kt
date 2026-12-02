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
import com.example.model.ChallengeCatalog
import com.example.model.GameChallenge
import com.example.model.GameState
import com.example.model.TradableAsset
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengesHub(
    gameState: GameState,
    marketCatalog: List<TradableAsset>,
    onClaimReward: (GameChallenge) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val challenges = remember(gameState) {
        ChallengeCatalog.getInitialChallenges(gameState)
    }

    val healthScore = remember(gameState, marketCatalog) {
        FinancialEngine.calculateFinancialHealthScore(gameState, marketCatalog)
    }

    val netWorth = remember(gameState, marketCatalog) {
        FinancialEngine.calculateNetWorth(gameState, marketCatalog)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏆 Financial Missions & Health", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Net Worth: ${FinancialEngine.formatRupees(netWorth)} • Health Score: $healthScore/100",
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
                    text = { Text("Missions & Badges", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Level Hierarchy", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Financial Health", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> MissionsTab(
                    challenges = challenges,
                    completedSet = gameState.completedChallenges,
                    onClaim = { ch ->
                        onClaimReward(ch)
                        snackbarMessage = "Claimed reward for ${ch.title}! +${ch.rewardXp} XP and ${FinancialEngine.formatRupees(ch.rewardRupees)} cash bonus!"
                    }
                )
                1 -> LevelsTab(currentXp = gameState.player.xp, currentLevel = gameState.player.level)
                2 -> HealthTab(healthScore = healthScore, gameState = gameState, netWorth = netWorth)
            }
        }
    }
}

@Composable
private fun MissionsTab(
    challenges: List<GameChallenge>,
    completedSet: Set<String>,
    onClaim: (GameChallenge) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(challenges.size) { index ->
            val ch = challenges[index]
            val isClaimed = completedSet.contains(ch.id)
            val canClaim = ch.isCompleted && !isClaimed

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ch.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            Text(ch.description, color = TextMuted, fontSize = 12.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("+${ch.rewardXp} XP", fontSize = 10.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                            }
                            if (ch.rewardRupees > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GoldContainer)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("+${FinancialEngine.formatRupees(ch.rewardRupees)}", fontSize = 10.sp, color = GoldLight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { ch.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (ch.isCompleted) EmeraldPrimary else GoldAccent,
                        trackColor = NavyBorder
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ch.progressText, fontSize = 12.sp, color = TextMuted)
                        if (isClaimed) {
                            Text("✅ Completed & Claimed", color = EmeraldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (canClaim) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onClaim(ch) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Claim Reward (+${ch.rewardXp} XP)", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelsTab(currentXp: Int, currentLevel: Int) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ChallengeCatalog.levels.size) { index ->
            val lvl = ChallengeCatalog.levels[index]
            val isCurrent = (lvl.levelNumber == currentLevel)
            val isReached = (lvl.levelNumber <= currentLevel)

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) NavySurface else NavyCard
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isCurrent) 2.dp else 0.dp,
                        color = if (isCurrent) GoldLight else Color.Transparent,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isReached) EmeraldContainer else NavyBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${lvl.levelNumber}", fontWeight = FontWeight.ExtraBold, color = if (isReached) EmeraldLight else TextMuted, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(lvl.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            if (isCurrent) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("• YOU ARE HERE", color = GoldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Required XP: ${lvl.minXp} - ${if (lvl.maxXp > 50000) "∞" else lvl.maxXp.toString()}", fontSize = 12.sp, color = SkyAccent)
                        Text(lvl.perksDescription, fontSize = 12.sp, color = TextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthTab(
    healthScore: Int,
    gameState: GameState,
    netWorth: Long
) {
    val grade = when {
        healthScore >= 80 -> "A+ (Financial Independence Ready)"
        healthScore >= 65 -> "B+ (Solid & Growing Wealth)"
        healthScore >= 50 -> "C (Moderate Stability)"
        else -> "D (High Fragility / Debt Risk)"
    }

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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Overall Financial Health Score", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(NavySurface)
                            .border(4.dp, if (healthScore >= 70) EmeraldLight else GoldLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$healthScore", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = if (healthScore >= 70) EmeraldLight else GoldLight)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(grade, fontWeight = FontWeight.Bold, color = EmeraldLight, fontSize = 15.sp)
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
                    Text("Score Factors Audit", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    AuditRow("Net Worth", FinancialEngine.formatRupees(netWorth), netWorth > 0)
                    AuditRow("Monthly Cash Balance", FinancialEngine.formatRupees(gameState.bankBalance), gameState.bankBalance >= 20000L)
                    AuditRow("Total Active Debt", FinancialEngine.formatRupees(gameState.totalLoanDebt), gameState.totalLoanDebt == 0L)
                    AuditRow("Emergency Buffer", "${gameState.fixedDeposits.size} FDs", gameState.fixedDeposits.isNotEmpty())
                    AuditRow("Equity Holdings", "${gameState.portfolio.size} Assets", gameState.portfolio.isNotEmpty())
                    AuditRow("CIBIL Credit Score", "${gameState.player.creditScore} / 900", gameState.player.creditScore >= 720)
                }
            }
        }
    }
}

@Composable
private fun AuditRow(label: String, value: String, isHealthy: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextLight, fontSize = 13.sp)
        Text(
            value,
            fontWeight = FontWeight.Bold,
            color = if (isHealthy) EmeraldLight else GoldLight,
            fontSize = 13.sp
        )
    }
}
