package com.example.ui.hubs

import androidx.compose.foundation.background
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
import com.example.model.CareerState
import com.example.model.GameState
import com.example.model.Profession
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerHub(
    gameState: GameState,
    onUpdateCareer: (CareerState) -> Unit,
    onDoFreelance: (earnedRupees: Long, xpEarned: Int) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("💼 Career & Income Center", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "${gameState.career.currentRole} • ${FinancialEngine.formatRupees(gameState.career.monthlySalary)}/mo",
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
                    text = { Text("Overview & Promotion", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Upskill & Training", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Freelance Gigs", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Switch Career", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> CareerOverviewTab(
                    gameState = gameState,
                    onPromote = { newRole, newSalary, newTier ->
                        val updated = gameState.career.copy(
                            currentRole = newRole,
                            monthlySalary = newSalary,
                            tier = newTier,
                            skillExperience = 10
                        )
                        onUpdateCareer(updated)
                        snackbarMessage = "🎉 Congratulations! Promoted to $newRole (New Salary: ${FinancialEngine.formatRupees(newSalary)}/mo)"
                    }
                )
                1 -> UpskillTab(
                    gameState = gameState,
                    onCompleteTraining = { title, cost, expGain ->
                        if (gameState.bankBalance >= cost) {
                            val newExp = (gameState.career.skillExperience + expGain).coerceAtMost(100)
                            val trainings = gameState.career.completedTrainings + title
                            onUpdateCareer(
                                gameState.career.copy(
                                    skillExperience = newExp,
                                    completedTrainings = trainings
                                )
                            )
                            snackbarMessage = "Completed $title! Skill experience increased by +$expGain%."
                        } else {
                            snackbarMessage = "Insufficient bank funds for this certification."
                        }
                    }
                )
                2 -> FreelanceTab(
                    onDoFreelance = { rupees, xp ->
                        onDoFreelance(rupees, xp)
                        snackbarMessage = "Freelance delivery accepted! Earned ${FinancialEngine.formatRupees(rupees)} and +$xp XP!"
                    }
                )
                3 -> SwitchCareerTab(
                    currentProfession = gameState.career.profession,
                    onSelectProfession = { prof ->
                        val initialRole = "Associate ${prof.displayName}"
                        val updated = CareerState(
                            profession = prof,
                            currentRole = initialRole,
                            tier = 1,
                            monthlySalary = prof.baseSalary,
                            jobSatisfaction = 85,
                            skillExperience = 25
                        )
                        onUpdateCareer(updated)
                        snackbarMessage = "Switched to ${prof.displayName}! Starting at ${FinancialEngine.formatRupees(prof.baseSalary)}/mo."
                    }
                )
            }
        }
    }
}

@Composable
private fun CareerOverviewTab(
    gameState: GameState,
    onPromote: (String, Long, Int) -> Unit
) {
    val career = gameState.career
    val isEligibleForPromotion = career.skillExperience >= 75

    val nextPromotionTier = when (career.tier) {
        1 -> Triple("Mid-Level ${career.profession.displayName}", (career.monthlySalary * 1.6).toLong(), 2)
        2 -> Triple("Senior ${career.profession.displayName}", (career.monthlySalary * 1.7).toLong(), 3)
        3 -> Triple("Lead / Principal ${career.profession.displayName}", (career.monthlySalary * 1.65).toLong(), 4)
        4 -> Triple("Director / VP of ${career.profession.displayName}", (career.monthlySalary * 1.6).toLong(), 5)
        else -> null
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
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(career.currentRole, fontWeight = FontWeight.ExtraBold, color = TextLight, fontSize = 20.sp)
                            Text(career.profession.category, color = SkyAccent, fontSize = 13.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Tier ${career.tier} of 5", color = EmeraldLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricCard(label = "Monthly Salary", value = FinancialEngine.formatRupees(career.monthlySalary), color = EmeraldLight)
                        MetricCard(label = "Job Satisfaction", value = "${career.jobSatisfaction}%", color = GoldLight)
                        MetricCard(label = "Completed Courses", value = "${career.completedTrainings.size}", color = SkyAccent)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Promotion Readiness Progress", fontWeight = FontWeight.SemiBold, color = TextLight, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { career.skillExperience / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = EmeraldPrimary,
                        trackColor = NavyBorder
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${career.skillExperience}% / 100% (Need 75% for promotion)",
                        fontSize = 12.sp,
                        color = if (isEligibleForPromotion) EmeraldLight else TextMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (nextPromotionTier != null) {
                        Button(
                            onClick = {
                                onPromote(nextPromotionTier.first, nextPromotionTier.second, nextPromotionTier.third)
                            },
                            enabled = isEligibleForPromotion,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                disabledContainerColor = NavyBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (isEligibleForPromotion) "Request Promotion to ${nextPromotionTier.first} (${FinancialEngine.formatRupees(nextPromotionTier.second)}/mo)"
                                else "Complete Upskill Training to Unlock Promotion",
                                color = if (isEligibleForPromotion) Color.Black else TextMuted,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldContainer.copy(alpha = 0.4f))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👑 Maximum Corporate Tier Reached!", color = GoldLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, color: Color) {
    Column {
        Text(label, fontSize = 11.sp, color = TextMuted)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun UpskillTab(
    gameState: GameState,
    onCompleteTraining: (String, Long, Int) -> Unit
) {
    val trainings = listOf(
        TrainingCourse(
            title = "Generative AI & Cloud Architecture",
            category = "Technology",
            cost = 14000L,
            expGain = 35,
            durationWeeks = 3,
            desc = "Master modern AI toolchains, cloud deployment and systems design."
        ),
        TrainingCourse(
            title = "Executive Financial Modeling & Analysis",
            category = "Finance",
            cost = 18000L,
            expGain = 40,
            durationWeeks = 4,
            desc = "DCF valuation, balance sheet forecasting, and budget stewardship."
        ),
        TrainingCourse(
            title = "High-Performance Leadership & Public Speaking",
            category = "Management",
            cost = 9500L,
            expGain = 25,
            durationWeeks = 2,
            desc = "Persuasive negotiation, conflict resolution and executive presentations."
        ),
        TrainingCourse(
            title = "Product Strategy & Data Analytics",
            category = "Product",
            cost = 12000L,
            expGain = 30,
            durationWeeks = 3,
            desc = "User retention metrics, A/B testing and growth experimentation."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(trainings.size) { index ->
            val course = trainings[index]
            val isDone = gameState.career.completedTrainings.contains(course.title)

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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(course.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        }
                        Text(course.desc, color = TextMuted, fontSize = 12.sp, lineHeight = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(EmeraldContainer)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("+${course.expGain}% Skill Exp", fontSize = 11.sp, color = EmeraldLight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onCompleteTraining(course.title, course.cost, course.expGain) },
                        enabled = !isDone,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            disabledContainerColor = NavyBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (isDone) "Completed" else FinancialEngine.formatRupees(course.cost),
                            color = if (isDone) TextMuted else Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FreelanceTab(
    onDoFreelance: (Long, Int) -> Unit
) {
    val gigs = listOf(
        FreelanceGig(
            title = "Weekend UI Redesign Audit",
            client = "Fintech Startup",
            payout = 16000L,
            xp = 45,
            hours = 10,
            desc = "Review onboarding conversion funnel and wireframe new payment screens."
        ),
        FreelanceGig(
            title = "Backend API Integration Sprint",
            client = "E-Commerce App",
            payout = 26000L,
            xp = 70,
            hours = 16,
            desc = "Connect Razorpay webhook handlers and optimize PostgreSQL database indices."
        ),
        FreelanceGig(
            title = "Corporate Growth Strategy Deck",
            client = "D2C Brand",
            payout = 35000L,
            xp = 90,
            hours = 20,
            desc = "Synthesize quarterly customer cohorts, CAC/LTV and investor memo."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Monetize Spare Hours", fontWeight = FontWeight.Bold, color = GoldLight)
                    }
                    Text(
                        "Freelance projects convert spare time into immediate cash flow without waiting for the monthly salary cycle. Excellent for building your seed investment corpus early on!",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        items(gigs.size) { index ->
            val gig = gigs[index]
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
                        Text(gig.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Text("${gig.client} • ~${gig.hours} hrs effort", fontSize = 12.sp, color = SkyAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(gig.desc, fontSize = 12.sp, color = TextMuted, lineHeight = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onDoFreelance(gig.payout, gig.xp) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(FinancialEngine.formatRupees(gig.payout), color = Color.Black, fontWeight = FontWeight.ExtraBold)
                            Text("+${gig.xp} XP", fontSize = 10.sp, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchCareerTab(
    currentProfession: Profession,
    onSelectProfession: (Profession) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(Profession.values().size) { index ->
            val prof = Profession.values()[index]
            val isCurrent = (prof == currentProfession)

            Card(
                colors = CardDefaults.cardColors(containerColor = if (isCurrent) NavySurface else NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prof.displayName, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Text(prof.category, fontSize = 12.sp, color = SkyAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Base Salary: ${FinancialEngine.formatRupees(prof.baseSalary)}/month", fontSize = 13.sp, color = EmeraldLight, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onSelectProfession(prof) },
                        enabled = !isCurrent,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            disabledContainerColor = NavyBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isCurrent) "Current" else "Switch", color = if (isCurrent) TextMuted else Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class TrainingCourse(
    val title: String,
    val category: String,
    val cost: Long,
    val expGain: Int,
    val durationWeeks: Int,
    val desc: String
)

private data class FreelanceGig(
    val title: String,
    val client: String,
    val payout: Long,
    val xp: Int,
    val hours: Int,
    val desc: String
)
