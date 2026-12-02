package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.engine.FinancialEngine
import com.example.model.*
import com.example.ui.city.BuildingType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface Screen {
    object MainMenu : Screen
    object CharacterCreation : Screen
    object City : Screen
    object Academy : Screen
    object Challenges : Screen
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)

    private val _screen = MutableStateFlow<Screen>(
        if (repository.hasSavedGame()) Screen.MainMenu else Screen.MainMenu
    )
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _gameState = MutableStateFlow(
        repository.loadGame() ?: GameState()
    )
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _marketCatalog = MutableStateFlow(DefaultMarketCatalog.createInitialCatalog())
    val marketCatalog: StateFlow<List<TradableAsset>> = _marketCatalog.asStateFlow()

    private val _marketTrend = MutableStateFlow(MarketTrend.STEADY)
    val marketTrend: StateFlow<MarketTrend> = _marketTrend.asStateFlow()

    private val _selectedBuilding = MutableStateFlow<BuildingType?>(null)
    val selectedBuilding: StateFlow<BuildingType?> = _selectedBuilding.asStateFlow()

    private val _activeEvent = MutableStateFlow<LifeEvent?>(null)
    val activeEvent: StateFlow<LifeEvent?> = _activeEvent.asStateFlow()

    private val _latestSummary = MutableStateFlow<MonthFinancialSummary?>(null)
    val latestSummary: StateFlow<MonthFinancialSummary?> = _latestSummary.asStateFlow()

    val hasSavedGame: Boolean
        get() = repository.hasSavedGame()

    private fun persist() {
        viewModelScope.launch {
            repository.saveGame(_gameState.value)
        }
    }

    fun navigateTo(screen: Screen) {
        _screen.value = screen
    }

    fun openBuilding(building: BuildingType) {
        _selectedBuilding.value = building
    }

    fun closeBuilding() {
        _selectedBuilding.value = null
    }

    fun startNewGame(name: String, avatarId: Int, profession: Profession) {
        val initialCareer = CareerState(
            profession = profession,
            currentRole = "Junior ${profession.displayName}",
            tier = 1,
            monthlySalary = profession.baseSalary,
            jobSatisfaction = 85,
            skillExperience = 25
        )
        val initialPlayer = PlayerProfile(
            name = name.ifBlank { "Arjun Sharma" },
            avatarId = avatarId,
            age = 22,
            month = 1,
            year = 2026,
            xp = 100,
            level = 1,
            levelTitle = "Financial Beginner",
            creditScore = 680
        )
        val newState = GameState(
            player = initialPlayer,
            career = initialCareer,
            bankBalance = 25000L,
            expenses = MonthlyExpenses()
        )
        _gameState.value = newState
        _marketCatalog.value = DefaultMarketCatalog.createInitialCatalog()
        _marketTrend.value = MarketTrend.STEADY
        _selectedBuilding.value = null
        _activeEvent.value = null
        _latestSummary.value = null
        persist()
        _screen.value = Screen.City
    }

    fun continueGame() {
        val loaded = repository.loadGame()
        if (loaded != null) {
            _gameState.value = loaded
            _screen.value = Screen.City
        } else {
            _screen.value = Screen.CharacterCreation
        }
    }

    fun endMonth() {
        val current = _gameState.value

        // 1. Simulate new market asset prices
        val (newCatalog, trend) = FinancialEngine.simulateMarketCycle(_marketCatalog.value)
        _marketCatalog.value = newCatalog
        _marketTrend.value = trend

        // 2. Process Month End Ledger
        val (nextState, summary) = FinancialEngine.processMonthEnd(
            state = current,
            marketCatalog = newCatalog
        )
        _gameState.value = nextState
        _latestSummary.value = summary
        persist()

        // 3. Roll for Life Event (e.g. 70% chance of random life event)
        if (Random.nextInt(100) < 70) {
            val allEvents = LifeEventCatalog.getAllEvents()
            val rolledEvent = allEvents.random()
            _activeEvent.value = rolledEvent
        }
    }

    fun resolveEventOption(option: EventOption) {
        val current = _gameState.value
        val cost = option.costRupees
        val newBalance = (current.bankBalance - cost)

        val newHappy = (current.player.happiness + option.happinessDelta).coerceIn(0, 100)
        val newHealth = (current.player.health + option.healthDelta).coerceIn(0, 100)
        val newXp = current.player.xp + option.xpReward
        val newLvl = ChallengeCatalog.getLevelForXp(newXp)

        val updatedPlayer = current.player.copy(
            happiness = newHappy,
            health = newHealth,
            xp = newXp,
            level = newLvl.levelNumber,
            levelTitle = newLvl.title
        )

        val updatedCareer = if (option.careerExperienceDelta != 0) {
            val exp = (current.career.skillExperience + option.careerExperienceDelta).coerceIn(0, 100)
            current.career.copy(skillExperience = exp)
        } else current.career

        _gameState.value = current.copy(
            bankBalance = newBalance,
            player = updatedPlayer,
            career = updatedCareer
        )
        _activeEvent.value = null
        persist()
    }

    fun dismissMonthlyReport() {
        _latestSummary.value = null
    }

    // --- Trading & Investment Actions ---
    fun buyAsset(asset: TradableAsset, units: Double) {
        val current = _gameState.value
        val cost = (units * asset.currentPrice).toLong()
        if (current.bankBalance < cost) return

        val holdings = current.portfolio.toMutableList()
        val index = holdings.indexOfFirst { it.assetId == asset.id }

        if (index >= 0) {
            val existing = holdings[index]
            val totalUnits = existing.units + units
            val totalCost = (existing.units * existing.avgBuyPrice) + cost
            val newAvg = totalCost / totalUnits
            holdings[index] = existing.copy(units = totalUnits, avgBuyPrice = newAvg)
        } else {
            holdings.add(
                AssetHolding(
                    assetId = asset.id,
                    symbol = asset.symbol,
                    name = asset.name,
                    units = units,
                    avgBuyPrice = asset.currentPrice,
                    category = asset.category
                )
            )
        }

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - cost,
            portfolio = holdings
        )
        persist()
    }

    fun sellAsset(asset: TradableAsset, units: Double) {
        val current = _gameState.value
        val holdings = current.portfolio.toMutableList()
        val index = holdings.indexOfFirst { it.assetId == asset.id }
        if (index < 0) return

        val existing = holdings[index]
        val unitsToSell = units.coerceAtMost(existing.units)
        val proceeds = (unitsToSell * asset.currentPrice).toLong()
        val remainingUnits = existing.units - unitsToSell

        if (remainingUnits > 0.001) {
            holdings[index] = existing.copy(units = remainingUnits)
        } else {
            holdings.removeAt(index)
        }

        _gameState.value = current.copy(
            bankBalance = current.bankBalance + proceeds,
            portfolio = holdings
        )
        persist()
    }

    fun addSip(sip: SipInstruction) {
        val current = _gameState.value
        val updated = current.sips + sip
        _gameState.value = current.copy(sips = updated)
        persist()
    }

    fun toggleSip(sipId: String, isEnabled: Boolean) {
        val current = _gameState.value
        val updated = current.sips.map {
            if (it.id == sipId) it.copy(isEnabled = isEnabled) else it
        }
        _gameState.value = current.copy(sips = updated)
        persist()
    }

    // --- Banking Actions ---
    fun createFd(principal: Long, interestRate: Double, tenureMonths: Int) {
        val current = _gameState.value
        if (current.bankBalance < principal) return

        val fd = FixedDeposit(
            id = java.util.UUID.randomUUID().toString(),
            principal = principal,
            interestRatePercent = interestRate,
            tenureMonths = tenureMonths,
            elapsedMonths = 0
        )
        _gameState.value = current.copy(
            bankBalance = current.bankBalance - principal,
            fixedDeposits = current.fixedDeposits + fd
        )
        persist()
    }

    fun breakFd(fdId: String) {
        val current = _gameState.value
        val fd = current.fixedDeposits.find { it.id == fdId } ?: return
        val returnAmount = fd.principal + fd.accruedInterest

        val updated = current.fixedDeposits.filter { it.id != fdId }
        _gameState.value = current.copy(
            bankBalance = current.bankBalance + returnAmount,
            fixedDeposits = updated
        )
        persist()
    }

    fun applyLoan(loan: Loan) {
        val current = _gameState.value
        _gameState.value = current.copy(
            bankBalance = current.bankBalance + loan.originalPrincipal,
            loans = current.loans + loan
        )
        persist()
    }

    fun prepayLoan(loanId: String, amount: Long) {
        val current = _gameState.value
        if (current.bankBalance < amount) return

        val updated = current.loans.mapNotNull { loan ->
            if (loan.id == loanId) {
                val newRem = (loan.remainingPrincipal - amount).coerceAtLeast(0L)
                if (newRem == 0L) null // Paid off!
                else loan.copy(remainingPrincipal = newRem)
            } else loan
        }

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - amount,
            loans = updated
        )
        persist()
    }

    fun payCreditCard(amount: Long) {
        val current = _gameState.value
        val amt = amount.coerceAtMost(current.bankBalance).coerceAtMost(current.creditCard.currentOutstanding)
        val newOutstanding = (current.creditCard.currentOutstanding - amt).coerceAtLeast(0L)

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - amt,
            creditCard = current.creditCard.copy(currentOutstanding = newOutstanding)
        )
        persist()
    }

    // --- Assets Actions ---
    fun buyVehicle(vehicle: OwnedVehicle, loan: Loan?) {
        val current = _gameState.value
        val downPayment = if (loan != null) (vehicle.purchasePrice * 0.2).toLong() else vehicle.purchasePrice
        if (current.bankBalance < downPayment) return

        val updatedLoans = if (loan != null) current.loans + loan else current.loans
        val updatedVehicles = current.vehicles + vehicle

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - downPayment,
            vehicles = updatedVehicles,
            loans = updatedLoans
        )
        persist()
    }

    fun buyLifestyleItem(cost: Long, happy: Int, health: Int, intel: Int) {
        val current = _gameState.value
        if (current.bankBalance < cost) return

        val newHappy = (current.player.happiness + happy).coerceIn(0, 100)
        val newHealth = (current.player.health + health).coerceIn(0, 100)
        val newIntel = (current.player.intelligence + intel).coerceIn(0, 100)

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - cost,
            player = current.player.copy(
                happiness = newHappy,
                health = newHealth,
                intelligence = newIntel
            )
        )
        persist()
    }

    fun buyProperty(property: OwnedProperty, loan: Loan?) {
        val current = _gameState.value
        val downPayment = if (loan != null) (property.purchasePrice * 0.2).toLong() else property.purchasePrice
        if (current.bankBalance < downPayment) return

        val updatedLoans = if (loan != null) current.loans + loan else current.loans
        val updatedProps = current.properties + property

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - downPayment,
            properties = updatedProps,
            loans = updatedLoans
        )
        persist()
    }

    fun sellProperty(property: OwnedProperty) {
        val current = _gameState.value
        val updatedProps = current.properties.filter { it.id != property.id }
        _gameState.value = current.copy(
            bankBalance = current.bankBalance + property.currentMarketValue,
            properties = updatedProps
        )
        persist()
    }

    fun togglePropertyOccupancy(propertyId: String, isRented: Boolean) {
        val current = _gameState.value
        val updated = current.properties.map {
            if (it.id == propertyId) it.copy(isRentedOut = isRented) else it
        }
        val rentExp = if (!isRented) 0L else 6000L
        _gameState.value = current.copy(
            properties = updated,
            expenses = current.expenses.copy(rent = rentExp)
        )
        persist()
    }

    // --- Business Actions ---
    fun startBusiness(business: OwnedBusiness) {
        val current = _gameState.value
        if (current.bankBalance < business.capitalInvested) return

        _gameState.value = current.copy(
            bankBalance = current.bankBalance - business.capitalInvested,
            businesses = current.businesses + business
        )
        persist()
    }

    fun upgradeBusiness(businessId: String, cost: Long) {
        val current = _gameState.value
        if (current.bankBalance < cost) return

        val updated = current.businesses.map { b ->
            if (b.id == businessId) {
                b.copy(
                    level = b.level + 1,
                    monthlyRevenue = (b.monthlyRevenue * 1.3).toLong(),
                    monthlyOperatingCost = (b.monthlyOperatingCost * 1.15).toLong(),
                    employees = b.employees + 2
                )
            } else b
        }
        _gameState.value = current.copy(
            bankBalance = current.bankBalance - cost,
            businesses = updated
        )
        persist()
    }

    fun sellBusiness(business: OwnedBusiness, exitValuation: Long) {
        val current = _gameState.value
        val updated = current.businesses.filter { it.id != business.id }
        _gameState.value = current.copy(
            bankBalance = current.bankBalance + exitValuation,
            businesses = updated
        )
        persist()
    }

    // --- Career & Living Expenses ---
    fun updateExpenses(expenses: MonthlyExpenses) {
        _gameState.value = _gameState.value.copy(expenses = expenses)
        persist()
    }

    fun updateCareer(career: CareerState) {
        _gameState.value = _gameState.value.copy(career = career)
        persist()
    }

    fun doFreelance(rupees: Long, xp: Int) {
        val current = _gameState.value
        val newXp = current.player.xp + xp
        val newLvl = ChallengeCatalog.getLevelForXp(newXp)
        _gameState.value = current.copy(
            bankBalance = current.bankBalance + rupees,
            player = current.player.copy(
                xp = newXp,
                level = newLvl.levelNumber,
                levelTitle = newLvl.title
            )
        )
        persist()
    }

    fun claimChallengeReward(challenge: GameChallenge) {
        val current = _gameState.value
        val updatedSet = current.completedChallenges + challenge.id
        val newXp = current.player.xp + challenge.rewardXp
        val newLvl = ChallengeCatalog.getLevelForXp(newXp)

        _gameState.value = current.copy(
            bankBalance = current.bankBalance + challenge.rewardRupees,
            completedChallenges = updatedSet,
            player = current.player.copy(
                xp = newXp,
                level = newLvl.levelNumber,
                levelTitle = newLvl.title
            )
        )
        persist()
    }

    fun completeAcademyLesson(lessonId: String, xpEarned: Int) {
        val current = _gameState.value
        val updatedSet = current.completedChallenges + "lesson_$lessonId"
        val newXp = current.player.xp + xpEarned
        val newLvl = ChallengeCatalog.getLevelForXp(newXp)

        _gameState.value = current.copy(
            completedChallenges = updatedSet,
            player = current.player.copy(
                xp = newXp,
                level = newLvl.levelNumber,
                levelTitle = newLvl.title
            )
        )
        persist()
    }

    fun resetGame() {
        repository.clearSavedGame()
        _screen.value = Screen.MainMenu
    }
}
