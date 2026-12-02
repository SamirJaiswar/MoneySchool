package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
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
import com.example.model.Profession
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterCreationScreen(
    onStartGame: (name: String, avatarId: Int, profession: Profession) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("Arjun Sharma") }
    var selectedAvatarId by remember { mutableIntStateOf(1) }
    var selectedProfession by remember { mutableStateOf(Profession.SOFTWARE_DEV) }

    val avatars = listOf(
        Pair(1, "👨‍💻 Techie"),
        Pair(2, "👩‍💼 Consultant"),
        Pair(3, "👨‍🎨 Creative"),
        Pair(4, "👩‍🔬 Strategist")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Character Creation", fontWeight = FontWeight.Bold, color = TextLight) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavySurface,
                    titleContentColor = TextLight
                )
            )
        },
        containerColor = DeepNavy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Design Your Financial Avatar", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextLight)
            Text(
                "You begin your adult financial journey at age 22 right after graduation. Every decision you make will shape your net worth, health, and career trajectory.",
                fontSize = 13.sp,
                color = TextMuted,
                lineHeight = 18.sp
            )

            // Name Input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Character Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = NavyBorder,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // Avatar Selection
            Column {
                Text("Select Avatar Style", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    avatars.forEach { (id, label) ->
                        val isSelected = (selectedAvatarId == id)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) NavyBorder else NavyCard)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) EmeraldPrimary else NavyBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedAvatarId = id }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                        }
                    }
                }
            }

            // Starting Profession
            Column {
                Text("Choose Starting Profession", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Profession.values().forEach { prof ->
                        val isSelected = (selectedProfession == prof)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) NavySurface else NavyCard
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) GoldLight else NavyBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedProfession = prof }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(prof.displayName, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                                    Text(prof.category, color = SkyAccent, fontSize = 12.sp)
                                }
                                Text(
                                    "${FinancialEngine.formatRupees(prof.baseSalary)}/mo",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldLight,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Starting Financial Conditions Overview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Starting Financial Snapshot (Age 22)", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    ConditionRow("Initial Bank Savings", "₹25,000")
                    ConditionRow("Starting Monthly Salary", FinancialEngine.formatRupees(selectedProfession.baseSalary))
                    ConditionRow("Apartment Rent", "₹6,000/mo")
                    ConditionRow("Living Groceries & Commute", "₹6,000/mo")
                    ConditionRow("Utilities & Lifestyle", "₹6,000/mo")
                    ConditionRow("Initial Debt", "₹0 (100% Debt Free)")
                }
            }

            // Launch Button
            Button(
                onClick = {
                    onStartGame(name, selectedAvatarId, selectedProfession)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Begin Life in Month 1, 2026", fontWeight = FontWeight.ExtraBold, color = Color.Black, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ConditionRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = TextMuted)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextLight)
    }
}
