package com.example.ui.hubs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.model.*
import com.example.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceHub(
    gameState: GameState,
    onBuyVehicle: (OwnedVehicle, loan: Loan?) -> Unit,
    onBuyLifestyleItem: (cost: Long, happiness: Int, health: Int, intelligence: Int) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🛍️ Phoenix City Marketplace", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Available Bank Balance: ${FinancialEngine.formatRupees(gameState.bankBalance)}",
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
                    text = { Text("Vehicles Showroom", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Electronics & Tech", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Travel & Vacations", fontWeight = FontWeight.SemiBold) }
                )
            }

            when (selectedTab) {
                0 -> VehiclesTab(
                    gameState = gameState,
                    onBuy = { vehicle, withLoan ->
                        if (withLoan) {
                            val downPayment = (vehicle.purchasePrice * 0.2).toLong()
                            val loanAmt = vehicle.purchasePrice - downPayment
                            if (gameState.bankBalance >= downPayment) {
                                val emi = FinancialEngine.calculateMonthlyEmi(loanAmt, 9.0, 36)
                                val loan = Loan(
                                    id = UUID.randomUUID().toString(),
                                    type = LoanType.VEHICLE,
                                    originalPrincipal = loanAmt,
                                    remainingPrincipal = loanAmt,
                                    annualInterestRate = 9.0,
                                    totalTenureMonths = 36,
                                    remainingTenureMonths = 36,
                                    monthlyEmi = emi
                                )
                                onBuyVehicle(vehicle.copy(loanId = loan.id), loan)
                                snackbarMessage = "Purchased ${vehicle.name} with 20% down payment (${FinancialEngine.formatRupees(downPayment)})! Monthly EMI: ${FinancialEngine.formatRupees(emi)}"
                            } else {
                                snackbarMessage = "Insufficient balance for 20% down payment (${FinancialEngine.formatRupees(downPayment)})."
                            }
                        } else {
                            if (gameState.bankBalance >= vehicle.purchasePrice) {
                                onBuyVehicle(vehicle, null)
                                snackbarMessage = "Purchased ${vehicle.name} outright with cash! Drive safe!"
                            } else {
                                snackbarMessage = "Insufficient funds for full cash purchase."
                            }
                        }
                    }
                )
                1 -> ElectronicsTab(
                    gameState = gameState,
                    onBuy = { cost, happy, health, intel, name ->
                        if (gameState.bankBalance >= cost) {
                            onBuyLifestyleItem(cost, happy, health, intel)
                            snackbarMessage = "Purchased $name! Enjoy your new gear."
                        } else {
                            snackbarMessage = "Insufficient funds in savings account."
                        }
                    }
                )
                2 -> TravelTab(
                    gameState = gameState,
                    onBook = { cost, happy, health, intel, name ->
                        if (gameState.bankBalance >= cost) {
                            onBuyLifestyleItem(cost, happy, health, intel)
                            snackbarMessage = "Booked vacation: $name! Unforgettable memories made."
                        } else {
                            snackbarMessage = "Insufficient funds for this vacation."
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun VehiclesTab(
    gameState: GameState,
    onBuy: (OwnedVehicle, withLoan: Boolean) -> Unit
) {
    val catalog = listOf(
        VehicleCatalogItem(
            name = "Bajaj RE Green & Yellow Auto Rickshaw",
            type = "Commercial Auto Fleet",
            price = 240000L,
            fuelMaint = 500L,
            desc = "Classic low-poly green & yellow Indian auto rickshaw. Generates passive daily fare revenue!"
        ),
        VehicleCatalogItem(
            name = "Ather 450X Electric Scooter",
            type = "Two-Wheeler EV",
            price = 125000L,
            fuelMaint = 400L,
            desc = "Zero emission electric commuter. Slashes city travel expenses by 60%."
        ),
        VehicleCatalogItem(
            name = "Tata Tiago.ev Smart Hatchback",
            type = "Compact Electric Car",
            price = 780000L,
            fuelMaint = 1500L,
            desc = "Ideal metro city compact car with rapid fast charging and great safety."
        ),
        VehicleCatalogItem(
            name = "Hyundai Creta Turbo SUV",
            type = "Midsize SUV",
            price = 1650000L,
            fuelMaint = 4500L,
            desc = "Spacious panoramic sunroof SUV for family road trips and highway cruising."
        ),
        VehicleCatalogItem(
            name = "BMW i4 Gran Coupe",
            type = "Luxury Electric Sedan",
            price = 4500000L,
            fuelMaint = 8000L,
            desc = "Pure luxury German sports sedan. High status symbol with instant torque."
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (gameState.vehicles.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Your Garage (${gameState.vehicles.size} vehicles)", fontWeight = FontWeight.Bold, color = TextLight)
                        gameState.vehicles.forEach { v ->
                            Text("🚗 ${v.name} • Market Value: ${FinancialEngine.formatRupees(v.currentMarketValue)}", fontSize = 13.sp, color = EmeraldLight)
                        }
                    }
                }
            }
        }

        items(catalog.size) { index ->
            val v = catalog[index]
            val downPayment = (v.price * 0.2).toLong()
            val estEmi = FinancialEngine.calculateMonthlyEmi(v.price - downPayment, 9.0, 36)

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
                            Text(v.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                            Text(v.type, color = SkyAccent, fontSize = 12.sp)
                        }
                        Text(FinancialEngine.formatRupees(v.price), fontWeight = FontWeight.ExtraBold, color = EmeraldLight, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(v.desc, color = TextMuted, fontSize = 12.sp)
                    Text("Monthly Fuel & Maintenance: ${FinancialEngine.formatRupees(v.fuelMaint)}", fontSize = 12.sp, color = GoldLight)

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                val vehicle = OwnedVehicle(
                                    id = UUID.randomUUID().toString(),
                                    name = v.name,
                                    type = v.type,
                                    purchasePrice = v.price,
                                    currentMarketValue = v.price,
                                    monthlyMaintenanceFuel = v.fuelMaint
                                )
                                onBuy(vehicle, true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Vehicle Loan EMI", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                                Text("${FinancialEngine.formatRupees(estEmi)}/mo", fontSize = 11.sp, color = Color.Black)
                            }
                        }

                        Button(
                            onClick = {
                                val vehicle = OwnedVehicle(
                                    id = UUID.randomUUID().toString(),
                                    name = v.name,
                                    type = v.type,
                                    purchasePrice = v.price,
                                    currentMarketValue = v.price,
                                    monthlyMaintenanceFuel = v.fuelMaint
                                )
                                onBuy(vehicle, false)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Buy Cash Full", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ElectronicsTab(
    gameState: GameState,
    onBuy: (cost: Long, happy: Int, health: Int, intel: Int, name: String) -> Unit
) {
    val items = listOf(
        LifestyleItem("Pro Smartphone Flagship", 75000L, 20, 0, 10, "Latest camera & fast chip for productivity and entertainment."),
        LifestyleItem("Noise-Cancelling Headphones", 24000L, 15, 0, 8, "Block out office clamor and study in peace."),
        LifestyleItem("Next-Gen Gaming Console", 48000L, 25, -5, 5, "Decompress with friends over weekend online gaming."),
        LifestyleItem("Fitness Smartwatch Ultra", 35000L, 12, 18, 5, "Continuous heart, sleep and VO2 max training tracker.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items.size) { index ->
            val item = items[index]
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
                        Text(item.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Text(item.desc, color = TextMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.happy > 0) Text("+${item.happy} Joy", color = GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (item.health > 0) Text("+${item.health} Health", color = EmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { onBuy(item.cost, item.happy, item.health, item.intel, item.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(FinancialEngine.formatRupees(item.cost), fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun TravelTab(
    gameState: GameState,
    onBook: (cost: Long, happy: Int, health: Int, intel: Int, name: String) -> Unit
) {
    val trips = listOf(
        LifestyleItem("Weekend Lonavala/Coorg Resort", 14000L, 20, 10, 0, "Quick rejuvenating getaway amidst lush rainforest and coffee estates."),
        LifestyleItem("Goa Beach & Water Sports Holiday", 32000L, 30, 5, 0, "4 days of ocean breeze, seafood shacks and sunset cruises."),
        LifestyleItem("Himalayan High-Altitude Trek (Kedarkantha)", 22000L, 25, 25, 5, "Crisp mountain air, endurance building and panoramic snow peaks."),
        LifestyleItem("Grand European Backpacking Odyssey", 190000L, 50, 15, 20, "10-day cultural journey through Paris, Swiss Alps, and Rome.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(trips.size) { index ->
            val trip = trips[index]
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
                        Text(trip.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 15.sp)
                        Text(trip.desc, color = TextMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("+${trip.happy} Happiness • +${trip.health} Health", color = GoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onBook(trip.cost, trip.happy, trip.health, trip.intel, trip.name) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(FinancialEngine.formatRupees(trip.cost), fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

private data class VehicleCatalogItem(
    val name: String,
    val type: String,
    val price: Long,
    val fuelMaint: Long,
    val desc: String
)

private data class LifestyleItem(
    val name: String,
    val cost: Long,
    val happy: Int,
    val health: Int,
    val intel: Int,
    val desc: String
)
