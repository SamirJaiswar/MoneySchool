package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.window.Dialog
import com.example.engine.FinancialEngine
import com.example.model.EventOption
import com.example.model.LifeEvent
import com.example.ui.theme.*

@Composable
fun RandomEventDialog(
    event: LifeEvent,
    playerBalance: Long,
    onOptionSelected: (EventOption) -> Unit
) {
    var selectedOption by remember { mutableStateOf<EventOption?>(null) }

    Dialog(onDismissRequest = { /* Must make an explicit choice */ }) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .border(2.dp, GoldLight, RoundedCornerShape(24.dp))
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(event.category.name, color = GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Bank: ${FinancialEngine.formatRupees(playerBalance)}", color = EmeraldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(event.title, fontWeight = FontWeight.ExtraBold, color = TextLight, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(event.description, color = TextMuted, fontSize = 13.sp, lineHeight = 18.sp)

                Spacer(modifier = Modifier.height(16.dp))
                Text("How do you respond?", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))

                event.options.forEach { opt ->
                    val isSelected = (selectedOption?.id == opt.id)
                    val isIncome = (opt.costRupees < 0L)
                    val hasFunds = (opt.costRupees <= playerBalance)

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) NavySurface else NavyCard
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) EmeraldPrimary else NavyBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedOption = opt
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(opt.title, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                if (opt.costRupees != 0L) {
                                    Text(
                                        if (isIncome) "+${FinancialEngine.formatRupees(-opt.costRupees)}"
                                        else FinancialEngine.formatRupees(opt.costRupees),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isIncome) EmeraldLight else CrimsonExpense,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(opt.description, fontSize = 12.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (opt.happinessDelta != 0) {
                                    Text("${if (opt.happinessDelta > 0) "+" else ""}${opt.happinessDelta} Joy", fontSize = 11.sp, color = GoldLight)
                                }
                                if (opt.healthDelta != 0) {
                                    Text("${if (opt.healthDelta > 0) "+" else ""}${opt.healthDelta} Health", fontSize = 11.sp, color = EmeraldLight)
                                }
                                if (opt.careerExperienceDelta != 0) {
                                    Text("+${opt.careerExperienceDelta}% Skill", fontSize = 11.sp, color = SkyAccent)
                                }
                            }
                        }
                    }
                }

                selectedOption?.let { opt ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("💡 Financial Takeaway", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 12.sp)
                            Text(opt.financialLesson, fontSize = 12.sp, color = TextLight, lineHeight = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        selectedOption?.let { onOptionSelected(it) }
                    },
                    enabled = (selectedOption != null),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        disabledContainerColor = NavyBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Confirm Decision", fontWeight = FontWeight.ExtraBold, color = Color.Black, fontSize = 15.sp)
                }
            }
        }
    }
}
