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
fun RealEstateHub(
    gameState: GameState,
    onBuyProperty: (OwnedProperty, loan: Loan?) -> Unit,
    onSellProperty: (OwnedProperty) -> Unit,
    onToggleOccupancy: (propertyId: String, isRented: Boolean) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val catalog = listOf(
        PropertyListing(
            name = "Suburban 1BHK Starter Apartment",
            location = "Whitefield / Hinjewadi Suburbs",
            price = 2800000L,
            rentalYield = 10000L,
            maintenance = 1200L,
            desc = "Compact suburban flat close to tech parks. Steady IT tenant demand."
        ),
        PropertyListing(
            name = "City Center 2BHK High-Rise",
            location = "Indiranagar / Bandra West",
            price = 6800000L,
            rentalYield = 24000L,
            maintenance = 2500L,
            desc = "Premium high-rise apartment with clubhouse, pool and metro connectivity."
        ),
        PropertyListing(
            name = "Commercial High-Street Retail Space",
            location = "Connaught Place / MG Road",
            price = 9500000L,
            rentalYield = 42000L,
            maintenance = 3500L,
            desc = "High footfall commercial shop leased to branded retail franchise."
        ),
        PropertyListing(
            name = "Luxury Sea-Facing 3BHK Penthouse",
            location = "Worli Sea Face / ECR",
            price = 18000000L,
            rentalYield = 70000L,
            maintenance = 6000L,
            desc = "Ultra-luxury penthouse with private elevator and panoramic ocean views."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏢 Real Estate Office", fontWeight = FontWeight.Bold, color = TextLight)
                        Text(
                            "Bank Balance: ${FinancialEngine.formatRupees(gameState.bankBalance)} • ${gameState.properties.size} Properties Owned",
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
                    text = { Text("Available Properties", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Properties (${gameState.properties.size})", fontWeight = FontWeight.SemiBold) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(catalog.size) { index ->
                        val item = catalog[index]
                        val downPayment = (item.price * 0.2).toLong()
                        val loanAmt = item.price - downPayment
                        val emi = FinancialEngine.calculateMonthlyEmi(loanAmt, 8.5, 240) // 20 years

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
                                        Text(item.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                                        Text(item.location, color = SkyAccent, fontSize = 12.sp)
                                    }
                                    Text(FinancialEngine.formatRupees(item.price), fontWeight = FontWeight.ExtraBold, color = EmeraldLight, fontSize = 16.sp)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(item.desc, color = TextMuted, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Monthly Rental Yield: ${FinancialEngine.formatRupees(item.rentalYield)}/mo", fontWeight = FontWeight.SemiBold, color = GoldLight, fontSize = 13.sp)

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = {
                                            if (gameState.bankBalance >= downPayment) {
                                                val loan = Loan(
                                                    id = UUID.randomUUID().toString(),
                                                    type = LoanType.HOME,
                                                    originalPrincipal = loanAmt,
                                                    remainingPrincipal = loanAmt,
                                                    annualInterestRate = 8.5,
                                                    totalTenureMonths = 240,
                                                    remainingTenureMonths = 240,
                                                    monthlyEmi = emi
                                                )
                                                val property = OwnedProperty(
                                                    id = UUID.randomUUID().toString(),
                                                    name = item.name,
                                                    location = item.location,
                                                    purchasePrice = item.price,
                                                    currentMarketValue = item.price,
                                                    monthlyRentalIncome = item.rentalYield,
                                                    monthlyMaintenance = item.maintenance,
                                                    isRentedOut = true,
                                                    loanId = loan.id
                                                )
                                                onBuyProperty(property, loan)
                                                snackbarMessage = "Acquired ${item.name} with Home Loan! Down payment: ${FinancialEngine.formatRupees(downPayment)} paid."
                                            } else {
                                                snackbarMessage = "Insufficient balance for 20% down payment (${FinancialEngine.formatRupees(downPayment)})."
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Home Loan EMI", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                                            Text("20% Down (${FinancialEngine.formatRupees(downPayment)})", fontSize = 10.sp, color = Color.Black)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (gameState.bankBalance >= item.price) {
                                                val property = OwnedProperty(
                                                    id = UUID.randomUUID().toString(),
                                                    name = item.name,
                                                    location = item.location,
                                                    purchasePrice = item.price,
                                                    currentMarketValue = item.price,
                                                    monthlyRentalIncome = item.rentalYield,
                                                    monthlyMaintenance = item.maintenance,
                                                    isRentedOut = true,
                                                    loanId = null
                                                )
                                                onBuyProperty(property, null)
                                                snackbarMessage = "Bought ${item.name} outright for ${FinancialEngine.formatRupees(item.price)} cash!"
                                            } else {
                                                snackbarMessage = "Insufficient balance for full cash purchase."
                                            }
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
            } else {
                // My Properties
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (gameState.properties.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text("You don't own any real estate yet. Buy a property to unlock monthly rental yields and appreciation!", color = TextMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(gameState.properties.size) { index ->
                            val prop = gameState.properties[index]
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
                                        Text(prop.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 16.sp)
                                        Text("Value: ${FinancialEngine.formatRupees(prop.currentMarketValue)}", fontWeight = FontWeight.ExtraBold, color = EmeraldLight)
                                    }
                                    Text(prop.location, color = SkyAccent, fontSize = 12.sp)

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                if (prop.isRentedOut) "Status: Rented Out (+${FinancialEngine.formatRupees(prop.monthlyRentalIncome)}/mo)"
                                                else "Status: Self-Occupied (Eliminates rent)",
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (prop.isRentedOut) GoldLight else EmeraldLight,
                                                fontSize = 13.sp
                                            )
                                        }

                                        Button(
                                            onClick = { onToggleOccupancy(prop.id, !prop.isRentedOut) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NavySurface),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(if (prop.isRentedOut) "Switch to Self-Use" else "Rent to Tenants", fontSize = 12.sp, color = TextLight)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            onSellProperty(prop)
                                            snackbarMessage = "Sold ${prop.name} for ${FinancialEngine.formatRupees(prop.currentMarketValue)}!"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Sell Property for ${FinancialEngine.formatRupees(prop.currentMarketValue)} Cash", color = Color.White, fontWeight = FontWeight.Bold)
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

private data class PropertyListing(
    val name: String,
    val location: String,
    val price: Long,
    val rentalYield: Long,
    val maintenance: Long,
    val desc: String
)
