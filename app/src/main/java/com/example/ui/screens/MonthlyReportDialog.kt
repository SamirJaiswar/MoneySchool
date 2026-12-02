package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.engine.FinancialEngine
import com.example.model.MonthFinancialSummary
import com.example.ui.theme.*

@Composable
fun MonthlyReportDialog(
    summary: MonthFinancialSummary,
    onContinue: () -> Unit
) {
    val isNetWorthPositive = summary.netWorthChange >= 0

    Dialog(onDismissRequest = onContinue) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .border(2.dp, EmeraldLight, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("MONTHLY FINANCIAL LEDGER", fontSize = 11.sp, color = TextMuted, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                        Text(summary.monthYearText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextLight)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("+${summary.xpEarned} XP", color = EmeraldLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Income Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Monthly Inflow", fontWeight = FontWeight.Bold, color = TextLight)
                            Text("+${FinancialEngine.formatRupees(summary.totalIncome)}", fontWeight = FontWeight.ExtraBold, color = EmeraldLight)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        SummarySubRow("Career Salary", summary.salaryIncome)
                        if (summary.passiveIncome > 0) SummarySubRow("Passive Yield (Rent/Biz/Div)", summary.passiveIncome)
                        if (summary.freelanceIncome > 0) SummarySubRow("Freelance / Gigs", summary.freelanceIncome)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Outflow Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Monthly Outflows", fontWeight = FontWeight.Bold, color = TextLight)
                            Text("-${FinancialEngine.formatRupees(summary.totalExpenses)}", fontWeight = FontWeight.ExtraBold, color = CrimsonExpense)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        SummarySubRow("Household Living Burn", summary.livingExpenses)
                        if (summary.loanEmisPaid > 0) SummarySubRow("Debt EMIs Paid", summary.loanEmisPaid)
                        if (summary.creditCardInterestPaid > 0) SummarySubRow("Credit Card Finance Charge", summary.creditCardInterestPaid)
                        if (summary.sipsExecuted > 0) SummarySubRow("Automated SIP Investments", summary.sipsExecuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Performance Highlights
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Savings Rate", fontSize = 11.sp, color = TextMuted)
                            Text("${String.format("%.1f", summary.savingsRate)}%", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = GoldLight)
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Net Worth Change", fontSize = 11.sp, color = TextMuted)
                            Text(
                                "${if (isNetWorthPositive) "+" else ""}${FinancialEngine.formatRupees(summary.netWorthChange)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isNetWorthPositive) EmeraldLight else CrimsonExpense
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ending Bank Balance", color = TextMuted, fontSize = 13.sp)
                    Text(FinancialEngine.formatRupees(summary.endingBalance), fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Next Financial Month", fontWeight = FontWeight.ExtraBold, color = Color.Black, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun SummarySubRow(label: String, amount: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("• $label", fontSize = 12.sp, color = TextMuted)
        Text(FinancialEngine.formatRupees(amount), fontSize = 12.sp, color = TextLight)
    }
}
