package com.example.ui.hubs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.FinancialEngine
import com.example.model.GameState
import com.example.model.OwnedVehicle
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaiTapriHub(
    gameState: GameState,
    onTakeChai: (cost: Long, happiness: Int, health: Int) -> Unit,
    onTeaGossip: (cost: Long, xp: Int, tip: String) -> Unit,
    onRideAuto: (cost: Long, happiness: Int) -> Unit,
    onBuyAutoFleet: (OwnedVehicle) -> Unit,
    onClose: () -> Unit
) {
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var revealedTip by remember { mutableStateOf<String?>(null) }

    val streetTips = listOf(
        "Uncle Sharmaji: 'Beta, never buy gold jewelry thinking it's an investment! Making charges eat 15%. Buy SGB (Sovereign Gold Bonds) instead!'",
        "Auto Driver Ramesh: 'Always keep 6 months of EMI in a Fixed Deposit before buying a vehicle. Peace of mind is real wealth!'",
        "Chai Adda regular: 'Never buy ULIP endowment policies! Take a cheap pure Term Life cover and put the remaining premium into an Index Fund!'",
        "Local CA: 'If you earn under ₹7 Lakhs, the New Tax Regime offers full Section 87A rebate. Zero income tax!'",
        "Sharmaji: 'Credit card rewards are sweet, but paying only Minimum Due charges 42% interest! Always pay 100% full statement balance!'"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("☕ Sharmaji's Cutting Chai & Adda", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Bank Balance: ${FinancialEngine.formatRupees(gameState.bankBalance)}",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero graphic of the low-poly chai stall
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, GoldLight, RoundedCornerShape(20.dp))
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_chai_tapri),
                            contentDescription = "Sharmaji's Chai Stall",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("The Heart of Indian Street Life", fontWeight = FontWeight.ExtraBold, color = TextLight, fontSize = 16.sp)
                            Text(
                                "Steaming brass kettle on the LPG stove, cutting glasses in wire holders, colorful plastic stools and fresh clay matka water. This is where neighborhood gossip and real-world money wisdom meet!",
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            revealedTip?.let { tip ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF281C08)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GoldLight, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("💡 Street Adda Wisdom", fontWeight = FontWeight.Bold, color = GoldLight, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(tip, color = WarmCream, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }

            // Option 1: Cutting Chai & Bun Maska
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cutting Adrak Chai + Bun Maska", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            Text("Freshly brewed hot ginger cardamom tea with buttery bun.", color = TextMuted, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("+10 Joy • +5 Health", color = GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (gameState.bankBalance >= 25L) {
                                    onTakeChai(25L, 10, 5)
                                    snackbarMessage = "Sipped hot cutting chai! Mind feels recharged."
                                } else {
                                    snackbarMessage = "Need ₹25 for chai!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("₹25", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
            }

            // Option 2: Financial Gossip with Sharmaji
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tea Adda Financial Gossip", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            Text("Discuss Dalal street trends and real estate with uncle and locals.", color = TextMuted, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("+30 XP • +8 Joy", color = EmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (gameState.bankBalance >= 30L) {
                                    val tip = streetTips.random()
                                    revealedTip = tip
                                    onTeaGossip(30L, 30, tip)
                                    snackbarMessage = "Learned street financial wisdom! +30 XP gained."
                                } else {
                                    snackbarMessage = "Need ₹30 for tea gossip!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("₹30", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
            }

            // Option 3: Auto Rickshaw Ride
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hail an Auto Rickshaw (Meter Ride)", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                            Text("Hop into a classic green & yellow auto to zoom past traffic jams.", color = TextMuted, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("+12 Joy • Save Commute Fatigue", color = SkyAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (gameState.bankBalance >= 60L) {
                                    onRideAuto(60L, 12)
                                    snackbarMessage = "Cruised comfortably in an auto rickshaw! +12 Happiness."
                                } else {
                                    snackbarMessage = "Need ₹60 for auto fare!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("₹60", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
            }

            // Option 4: Buy Auto Rickshaw for Fleet
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_auto_rickshaw),
                                    contentDescription = "Bajaj Auto",
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Bajaj RE Auto Rickshaw", fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                                    Text("Green & Yellow Commercial Fleet", fontSize = 11.sp, color = SkyAccent)
                                }
                            }
                            Text(FinancialEngine.formatRupees(240000L), fontWeight = FontWeight.ExtraBold, color = EmeraldLight, fontSize = 15.sp)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Buy this iconic Indian three-wheeler and lease it out to a local driver. Generates +₹4,000/month in passive transport rental cash flow!",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (gameState.bankBalance >= 240000L) {
                                    val vehicle = OwnedVehicle(
                                        id = UUID.randomUUID().toString(),
                                        name = "Bajaj RE Green & Yellow Auto",
                                        type = "Commercial Auto Rickshaw",
                                        purchasePrice = 240000L,
                                        currentMarketValue = 240000L,
                                        monthlyMaintenanceFuel = 500L
                                    )
                                    onBuyAutoFleet(vehicle)
                                    snackbarMessage = "🛺 Auto Rickshaw added to your fleet! Generating passive daily rental income."
                                } else {
                                    snackbarMessage = "Need ₹2,40,000 in bank balance to purchase an auto rickshaw."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Invest ₹2,40,000 (Generates +₹4,000/mo)", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}
