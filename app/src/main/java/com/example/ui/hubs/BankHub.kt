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
import com.example.model.*
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankHub(
    gameState: GameState,
    onCreateFd: (principal: Long, rate: Double, tenureMonths: Int) -> Unit,
    onBreakFd: (fdId: String) -> Unit,
    onApplyLoan: (Loan) -> Unit,
    onPrepayLoan: (loanId: String, amount: Long) -> Unit,
    onPayCreditCard: (amount: Long) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏛️ Imperial Bank of India", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Savings Balance: ${FinancialEngine.formatRupees(gameState.bankBalance)}",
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
                    text = { Text("Fixed Deposits", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Loans & EMIs", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Credit Card", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("CIBIL Score", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> FdTab(
                    gameState = gameState,
                    onCreate = { principal ->
                        if (gameState.bankBalance >= principal) {
                            onCreateFd(principal, 7.1, 12)
                            snackbarMessage = "Opened 1-Year Fixed Deposit of ${FinancialEngine.formatRupees(principal)} @ 7.1% p.a."
                        } else {
                            snackbarMessage = "Insufficient savings account balance."
                        }
                    },
                    onBreak = { id ->
                        onBreakFd(id)
                        snackbarMessage = "Fixed deposit liquidated prematurely to savings account."
                    }
                )
                1 -> LoansTab(
                    gameState = gameState,
                    onApply = { type, principal, tenure ->
                        val emi = FinancialEngine.calculateMonthlyEmi(principal, type.defaultInterestRate, tenure)
                        val loan = Loan(
                            id = UUID.randomUUID().toString(),
                            type = type,
                            originalPrincipal = principal,
                            remainingPrincipal = principal,
                            annualInterestRate = type.defaultInterestRate,
                            totalTenureMonths = tenure,
                            remainingTenureMonths = tenure,
                            monthlyEmi = emi
                        )
                        onApplyLoan(loan)
                        snackbarMessage = "Approved ${type.displayName} of ${FinancialEngine.formatRupees(principal)}! Monthly EMI: ${FinancialEngine.formatRupees(emi)}"
                    },
                    onPrepay = { id, amt ->
                        if (gameState.bankBalance >= amt) {
                            onPrepayLoan(id, amt)
                            snackbarMessage = "Pre-payment of ${FinancialEngine.formatRupees(amt)} applied. Principal reduced!"
                        } else {
                            snackbarMessage = "Insufficient bank balance for pre-payment."
                        }
                    }
                )
                2 -> CreditCardTab(
                    gameState = gameState,
                    onPay = { amt ->
                        if (gameState.bankBalance >= amt) {
                            onPayCreditCard(amt)
                            snackbarMessage = "Credit card payment of ${FinancialEngine.formatRupees(amt)} processed!"
                        } else {
                            snackbarMessage = "Insufficient bank balance."
                        }
                    }
                )
                3 -> CibilTab(score = gameState.player.creditScore)
            }
        }
    }
}

@Composable
private fun FdTab(
    gameState: GameState,
    onCreate: (Long) -> Unit,
    onBreak: (String) -> Unit
) {
    var customAmtText by remember { mutableStateOf("25000") }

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
                        Icon(Icons.Default.Savings, contentDescription = null, tint = GoldLight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open a High-Interest Fixed Deposit", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    }
                    Text("Guaranteed 7.10% annual return. Maturity in 12 months with compound interest.", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10000L, 25000L, 50000L, 100000L).forEach { amt ->
                            OutlinedButton(
                                onClick = { customAmtText = amt.toString() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLight),
                                border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(NavyBorder)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(FinancialEngine.formatRupees(amt), fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customAmtText,
                        onValueChange = { customAmtText = it.filter { char -> char.isDigit() } },
                        label = { Text("Deposit Principal (₹)") },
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
                            val amt = customAmtText.toLongOrNull() ?: 0L
                            if (amt > 0L) onCreate(amt)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lock in Fixed Deposit @ 7.1% p.a.", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        item {
            Text("Your Active Fixed Deposits (${gameState.fixedDeposits.size})", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
        }

        if (gameState.fixedDeposits.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No active Fixed Deposits. Open one above to earn safe guaranteed interest!", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(gameState.fixedDeposits.size) { index ->
                val fd = gameState.fixedDeposits[index]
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
                            Text("FD #${fd.id.take(6)} • ${fd.interestRatePercent}% p.a.", fontWeight = FontWeight.Bold, color = TextLight)
                            Text("Principal: ${FinancialEngine.formatRupees(fd.principal)}", fontSize = 13.sp, color = SkyAccent)
                            Text("Accrued Interest: ${FinancialEngine.formatRupees(fd.accruedInterest)}", fontSize = 12.sp, color = EmeraldLight)
                            Text("Tenure: ${fd.elapsedMonths} / ${fd.tenureMonths} months elapsed", fontSize = 12.sp, color = TextMuted)
                        }
                        Button(
                            onClick = { onBreak(fd.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Liquidate", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoansTab(
    gameState: GameState,
    onApply: (LoanType, Long, Int) -> Unit,
    onPrepay: (String, Long) -> Unit
) {
    var selectedType by remember { mutableStateOf(LoanType.PERSONAL) }
    var loanAmountText by remember { mutableStateOf("100000") }
    var tenureMonthsText by remember { mutableStateOf("24") }

    val calculatedEmi = remember(selectedType, loanAmountText, tenureMonthsText) {
        val p = loanAmountText.toLongOrNull() ?: 0L
        val t = tenureMonthsText.toIntOrNull() ?: 12
        FinancialEngine.calculateMonthlyEmi(p, selectedType.defaultInterestRate, t)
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
                    Text("Apply for Loan & Credit Facility", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Text("Calculate monthly EMI based on standard reducing balance interest.", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LoanType.values().take(3).forEach { type ->
                            FilterChip(
                                selected = (selectedType == type),
                                onClick = { selectedType = type },
                                label = { Text(type.displayName, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary,
                                    selectedLabelColor = Color.Black,
                                    containerColor = NavySurface,
                                    labelColor = TextLight
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = loanAmountText,
                        onValueChange = { loanAmountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Loan Principal (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = NavyBorder,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tenureMonthsText,
                        onValueChange = { tenureMonthsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Tenure (Months)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = NavyBorder,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Calculated Monthly EMI", fontSize = 12.sp, color = TextMuted)
                                Text(FinancialEngine.formatRupees(calculatedEmi), fontWeight = FontWeight.Bold, color = EmeraldLight, fontSize = 18.sp)
                            }
                            Text("@ ${selectedType.defaultInterestRate}% p.a.", fontWeight = FontWeight.SemiBold, color = GoldLight)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val p = loanAmountText.toLongOrNull() ?: 0L
                            val t = tenureMonthsText.toIntOrNull() ?: 12
                            if (p > 0L && t > 0) onApply(selectedType, p, t)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Disburse Loan to Savings Account", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        item {
            Text("Active Outstanding Loans (${gameState.loans.size})", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
        }

        if (gameState.loans.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("You are 100% Debt-Free! Zero loan EMIs.", color = EmeraldLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            items(gameState.loans.size) { index ->
                val loan = gameState.loans[index]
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
                            Text(loan.type.displayName, fontWeight = FontWeight.Bold, color = TextLight)
                            Text("EMI: ${FinancialEngine.formatRupees(loan.monthlyEmi)}/mo", fontWeight = FontWeight.Bold, color = CrimsonExpense)
                        }
                        Text("Remaining Principal: ${FinancialEngine.formatRupees(loan.remainingPrincipal)}", fontSize = 13.sp, color = SkyAccent)
                        Text("${loan.remainingTenureMonths} months remaining @ ${loan.annualInterestRate}% p.a.", fontSize = 12.sp, color = TextMuted)

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onPrepay(loan.id, 10000L.coerceAtMost(loan.remainingPrincipal)) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Prepay ₹10,000", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onPrepay(loan.id, loan.remainingPrincipal) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Pay Off Full", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreditCardTab(
    gameState: GameState,
    onPay: (Long) -> Unit
) {
    val card = gameState.creditCard
    val utilization = if (card.limit > 0) (card.currentOutstanding.toDouble() / card.limit.toDouble()) * 100.0 else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Virtual Credit Card Visual
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E1B4B)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.5.dp, GoldLight.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("MONEYSCHOOL TITANIUM", fontWeight = FontWeight.ExtraBold, color = GoldLight, letterSpacing = 2.sp)
                        Icon(Icons.Default.CreditCard, contentDescription = null, tint = GoldLight)
                    }

                    Column {
                        Text("•••• •••• •••• 8842", fontSize = 18.sp, color = TextLight, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(gameState.player.name.uppercase(), fontSize = 12.sp, color = TextMuted)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("CURRENT OUTSTANDING", fontSize = 10.sp, color = TextMuted)
                            Text(FinancialEngine.formatRupees(card.currentOutstanding), fontWeight = FontWeight.ExtraBold, color = if (card.currentOutstanding > 0) CrimsonExpense else EmeraldLight, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TOTAL LIMIT", fontSize = 10.sp, color = TextMuted)
                            Text(FinancialEngine.formatRupees(card.limit), fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        item {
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
                        Text("Credit Utilization", fontWeight = FontWeight.Bold, color = TextLight)
                        Text("${String.format("%.1f", utilization)}%", fontWeight = FontWeight.Bold, color = if (utilization <= 30.0) EmeraldLight else CrimsonExpense)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (utilization / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (utilization <= 30.0) EmeraldPrimary else CrimsonExpense,
                        trackColor = NavyBorder
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Pro tip: Keep utilization below 30% to maximize your CIBIL score.", fontSize = 12.sp, color = TextMuted)

                    Spacer(modifier = Modifier.height(16.dp))

                    if (card.currentOutstanding > 0L) {
                        Text("Repayment Options", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { onPay(card.currentOutstanding) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Pay Total Due", fontWeight = FontWeight.Bold, color = Color.Black)
                                    Text(FinancialEngine.formatRupees(card.currentOutstanding), fontSize = 11.sp, color = Color.Black)
                                }
                            }

                            Button(
                                onClick = { onPay(card.minimumDue) },
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Pay Minimum Due", fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(FinancialEngine.formatRupees(card.minimumDue), fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("⚠️ Paying only minimum due accrues 3.5%/month (42% APR) on all unpaid balances!", color = CrimsonExpense, fontSize = 11.sp)
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldContainer)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✅ Zero Credit Card Outstanding. No interest accrued!", color = EmeraldLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CibilTab(score: Int) {
    val tierTitle = when {
        score >= 780 -> "Excellent (Prime Tier)"
        score >= 720 -> "Good (Favorable Rates)"
        score >= 650 -> "Fair (Standard Approval)"
        else -> "Subprime / Poor (High Risk)"
    }
    val tierColor = when {
        score >= 750 -> EmeraldLight
        score >= 680 -> GoldLight
        else -> CrimsonExpense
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
                    Text("CIBIL Credit Score Simulator", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                    Text("Educational representation of your creditworthiness (Range: 300 - 900)", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(20.dp))

                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(NavySurface)
                            .border(4.dp, tierColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$score", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = tierColor)
                            Text("out of 900", fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(tierTitle, fontWeight = FontWeight.Bold, color = tierColor, fontSize = 16.sp)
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
                    Text("What Affects Your Credit Score?", fontWeight = FontWeight.Bold, color = TextLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    CibilFactorRow("Payment History (35%)", "Paying loan EMIs and credit cards on time every month.", EmeraldLight)
                    CibilFactorRow("Credit Utilization (30%)", "Using less than 30% of your credit card limit.", GoldLight)
                    CibilFactorRow("Credit History Length (15%)", "Maintaining older credit accounts responsibly.", SkyAccent)
                    CibilFactorRow("Credit Mix (10%)", "Balanced blend of secured (Home) & unsecured (CC) credit.", TextLight)
                    CibilFactorRow("Hard Inquiries (10%)", "Avoiding multiple loan applications in short periods.", TextMuted)
                }
            }
        }
    }
}

@Composable
private fun CibilFactorRow(title: String, desc: String, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = color, fontSize = 13.sp)
        Text(desc, fontSize = 12.sp, color = TextMuted)
    }
}
