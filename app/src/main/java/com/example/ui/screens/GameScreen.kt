package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.ui.city.BuildingType
import com.example.ui.city.IsometricCityCanvas
import com.example.ui.hubs.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onOpenMainMenu: () -> Unit
) {
    val gameState by viewModel.gameState.collectAsState()
    val marketCatalog by viewModel.marketCatalog.collectAsState()
    val marketTrend by viewModel.marketTrend.collectAsState()
    val selectedBuilding by viewModel.selectedBuilding.collectAsState()
    val activeEvent by viewModel.activeEvent.collectAsState()
    val latestSummary by viewModel.latestSummary.collectAsState()

    var showChallengesModal by remember { mutableStateOf(false) }
    var showTutorialWalkthrough by remember { mutableStateOf(false) }
    var showTutorialGuidebook by remember { mutableStateOf(false) }

    val netWorth = remember(gameState, marketCatalog) {
        FinancialEngine.calculateNetWorth(gameState, marketCatalog)
    }

    // Intercept back button if building hub or modal is open
    BackHandler(enabled = selectedBuilding != null || showChallengesModal || showTutorialWalkthrough || showTutorialGuidebook) {
        when {
            showTutorialWalkthrough -> showTutorialWalkthrough = false
            showTutorialGuidebook -> showTutorialGuidebook = false
            showChallengesModal -> showChallengesModal = false
            else -> viewModel.closeBuilding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
    ) {
        // 1. Isometric City Canvas
        IsometricCityCanvas(
            gameState = gameState,
            selectedBuilding = selectedBuilding,
            onBuildingSelected = { building ->
                viewModel.openBuilding(building)
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top In-Game HUD Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavySurface.copy(alpha = 0.94f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NavyBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Top Row: Avatar, Name, Calendar, Menu
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(gameState.player.name, fontWeight = FontWeight.Bold, color = TextLight, fontSize = 14.sp)
                                Text("Age ${gameState.player.age} • Month ${gameState.player.month}, ${gameState.player.year}", fontSize = 11.sp, color = SkyAccent)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Tutorial & Guidebook button
                            FilledTonalIconButton(
                                onClick = { showTutorialGuidebook = true },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = NavyCard,
                                    contentColor = SkyAccent
                                ),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.HelpOutline, contentDescription = "Tutorial & Guidebook", modifier = Modifier.size(18.dp))
                            }

                            // Missions button
                            FilledTonalIconButton(
                                onClick = { showChallengesModal = true },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = NavyCard,
                                    contentColor = GoldLight
                                ),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = "Missions", modifier = Modifier.size(18.dp))
                            }

                            // Main menu button
                            FilledTonalIconButton(
                                onClick = onOpenMainMenu,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = NavyCard,
                                    contentColor = TextLight
                                ),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Middle Row: Bank Balance, Net Worth, Health/Joy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Bank Balance", fontSize = 10.sp, color = TextMuted)
                            Text(
                                FinancialEngine.formatRupees(gameState.bankBalance),
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldLight,
                                fontSize = 16.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Simulated Net Worth", fontSize = 10.sp, color = TextMuted)
                            Text(
                                FinancialEngine.formatRupees(netWorth),
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldLight,
                                fontSize = 15.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NavyCard)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text("❤️ ${gameState.player.health}", fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NavyCard)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text("😊 ${gameState.player.happiness}", fontSize = 11.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Level & XP Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lv.${gameState.player.level} ${gameState.player.levelTitle}", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                        Text("${gameState.player.xp} XP", fontSize = 11.sp, color = SkyAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Bottom Dock & END MONTH Floating Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 12.dp)
        ) {
            // End Month Big Floating Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.endMonth() },
                    containerColor = EmeraldPrimary,
                    contentColor = Color.Black,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp),
                    icon = { Icon(Icons.Default.FastForward, contentDescription = null, tint = Color.Black) },
                    text = {
                        Text(
                            "END MONTH (${gameState.player.month}/12)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                )
            }

            // Quick Access Building Dock (Horizontal Carousel)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(NavySurface.copy(alpha = 0.95f))
                    .border(1.dp, NavyBorder, RoundedCornerShape(20.dp))
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Spacer(modifier = Modifier.width(4.dp))
                    BuildingType.values().forEach { building ->
                        val isSelected = (building == selectedBuilding)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) NavyBorder else NavyCard)
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                    color = if (isSelected) building.primaryColor else NavyBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.openBuilding(building) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(building.iconSymbol, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(building.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextLight)
                                    Text(building.subtitle, fontSize = 9.sp, color = TextMuted)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        }

        // 4. Overlays & Modals for Building Hubs
        AnimatedVisibility(
            visible = (selectedBuilding != null),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            when (selectedBuilding) {
                BuildingType.HOME -> HomeHub(
                    gameState = gameState,
                    onUpdateExpenses = { viewModel.updateExpenses(it) },
                    onBuyUpgrade = { cost, happy, health, intel, utilSave ->
                        viewModel.buyLifestyleItem(cost, happy, health, intel)
                        if (utilSave > 0) {
                            val newUtil = (gameState.expenses.utilities - utilSave).coerceAtLeast(0L)
                            viewModel.updateExpenses(gameState.expenses.copy(utilities = newUtil))
                        }
                    },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.CAREER_OFFICE -> CareerHub(
                    gameState = gameState,
                    onUpdateCareer = { viewModel.updateCareer(it) },
                    onDoFreelance = { rupees, xp -> viewModel.doFreelance(rupees, xp) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.BANK -> BankHub(
                    gameState = gameState,
                    onCreateFd = { p, rate, tenure -> viewModel.createFd(p, rate, tenure) },
                    onBreakFd = { viewModel.breakFd(it) },
                    onApplyLoan = { viewModel.applyLoan(it) },
                    onPrepayLoan = { id, amt -> viewModel.prepayLoan(id, amt) },
                    onPayCreditCard = { viewModel.payCreditCard(it) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.STOCK_EXCHANGE -> StockExchangeHub(
                    gameState = gameState,
                    marketCatalog = marketCatalog,
                    currentTrend = marketTrend,
                    onBuyAsset = { asset, units -> viewModel.buyAsset(asset, units) },
                    onSellAsset = { asset, units -> viewModel.sellAsset(asset, units) },
                    onAddSip = { viewModel.addSip(it) },
                    onToggleSip = { id, en -> viewModel.toggleSip(id, en) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.MARKETPLACE -> MarketplaceHub(
                    gameState = gameState,
                    onBuyVehicle = { v, loan -> viewModel.buyVehicle(v, loan) },
                    onBuyLifestyleItem = { c, happy, health, intel -> viewModel.buyLifestyleItem(c, happy, health, intel) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.REAL_ESTATE -> RealEstateHub(
                    gameState = gameState,
                    onBuyProperty = { p, loan -> viewModel.buyProperty(p, loan) },
                    onSellProperty = { viewModel.sellProperty(it) },
                    onToggleOccupancy = { id, rented -> viewModel.togglePropertyOccupancy(id, rented) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.BUSINESS_DISTRICT -> BusinessHub(
                    gameState = gameState,
                    onStartBusiness = { viewModel.startBusiness(it) },
                    onUpgradeBusiness = { id, cost -> viewModel.upgradeBusiness(id, cost) },
                    onSellBusiness = { b, exitVal -> viewModel.sellBusiness(b, exitVal) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.FINANCIAL_ACADEMY -> AcademyHub(
                    gameState = gameState,
                    onCompleteLesson = { id, xp -> viewModel.completeAcademyLesson(id, xp) },
                    onClose = { viewModel.closeBuilding() }
                )
                BuildingType.CHAI_STALL -> ChaiTapriHub(
                    gameState = gameState,
                    onTakeChai = { cost, happy, health ->
                        viewModel.buyLifestyleItem(cost, happy, health, 0)
                    },
                    onTeaGossip = { cost, xp, tip ->
                        viewModel.buyLifestyleItem(cost, 8, 0, 5)
                        viewModel.doFreelance(0L, xp)
                    },
                    onRideAuto = { cost, happy ->
                        viewModel.buyLifestyleItem(cost, happy, 0, 0)
                    },
                    onBuyAutoFleet = { vehicle ->
                        viewModel.buyVehicle(vehicle, null)
                    },
                    onClose = { viewModel.closeBuilding() }
                )
                null -> {}
            }
        }

        // Challenges & Missions Modal
        if (showChallengesModal) {
            ChallengesHub(
                gameState = gameState,
                marketCatalog = marketCatalog,
                onClaimReward = { viewModel.claimChallengeReward(it) },
                onClose = { showChallengesModal = false }
            )
        }

        // 5. Random Life Event Dialog
        activeEvent?.let { event ->
            RandomEventDialog(
                event = event,
                playerBalance = gameState.bankBalance,
                onOptionSelected = { opt ->
                    viewModel.resolveEventOption(opt)
                }
            )
        }

        // 6. Monthly Financial Report Dialog
        latestSummary?.let { summary ->
            MonthlyReportDialog(
                summary = summary,
                onContinue = {
                    viewModel.dismissMonthlyReport()
                }
            )
        }

        // 7. Tutorial Guidebook Dialog
        if (showTutorialGuidebook) {
            TutorialGuidebookDialog(
                onDismiss = { showTutorialGuidebook = false },
                onStartInteractiveTour = {
                    showTutorialGuidebook = false
                    showTutorialWalkthrough = true
                }
            )
        }

        // 8. Interactive Step-by-Step Tutorial Walkthrough Overlay
        if (showTutorialWalkthrough) {
            TutorialWalkthroughOverlay(
                onDismiss = { showTutorialWalkthrough = false }
            )
        }
    }
}
