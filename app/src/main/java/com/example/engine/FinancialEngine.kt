package com.example.engine

import com.example.model.*
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.random.Random

object FinancialEngine {

    /**
     * Standard Reducing Balance Monthly EMI calculation.
     */
    fun calculateMonthlyEmi(principal: Long, annualRatePercent: Double, tenureMonths: Int): Long {
        if (principal <= 0L || tenureMonths <= 0) return 0L
        if (annualRatePercent <= 0.0) return principal / tenureMonths

        val monthlyRate = annualRatePercent / 12.0 / 100.0
        val numerator = principal * monthlyRate * (1.0 + monthlyRate).pow(tenureMonths.toDouble())
        val denominator = (1.0 + monthlyRate).pow(tenureMonths.toDouble()) - 1.0
        val emi = numerator / denominator
        return emi.roundToLong()
    }

    /**
     * Calculate Net Worth accurately:
     * Assets (Cash + Bank + FDs + RDs + Portfolio + Vehicles + Properties + Business) - Liabilities (Loans + CC).
     */
    fun calculateNetWorth(state: GameState, marketCatalog: List<TradableAsset>): Long {
        val cashAndBank = state.bankBalance

        val deposits = state.fixedDeposits.sumOf { it.principal + it.accruedInterest } +
                state.recurringDeposits.sumOf { it.totalInvested }

        val portfolioValue = state.portfolio.sumOf { holding ->
            val currentPrice = marketCatalog.find { it.id == holding.assetId }?.currentPrice
                ?: holding.avgBuyPrice
            (holding.units * currentPrice).toLong()
        }

        val vehiclesValue = state.vehicles.sumOf { it.currentMarketValue }
        val propertiesValue = state.properties.sumOf { it.currentMarketValue }
        val businessValue = state.businesses.sumOf { it.capitalInvested + (it.monthlyProfit * 12).coerceAtLeast(0L) }

        val totalAssets = cashAndBank + deposits + portfolioValue + vehiclesValue + propertiesValue + businessValue
        val totalLiabilities = state.loans.sumOf { it.remainingPrincipal } + state.creditCard.currentOutstanding

        return totalAssets - totalLiabilities
    }

    /**
     * Financial Health Score (0 - 100).
     */
    fun calculateFinancialHealthScore(state: GameState, marketCatalog: List<TradableAsset>): Int {
        var score = 0

        // 1. Savings Rate (up to 25 pts)
        val income = state.career.monthlySalary
        val expenses = state.expenses.totalLivingExpenses + state.loans.sumOf { it.monthlyEmi }
        val savingsRate = if (income > 0) ((income - expenses).toDouble() / income.toDouble()) * 100.0 else 0.0
        if (savingsRate >= 30.0) score += 25
        else if (savingsRate >= 20.0) score += 18
        else if (savingsRate >= 10.0) score += 10
        else if (savingsRate > 0.0) score += 5

        // 2. Debt-to-Income (DTI) (up to 25 pts)
        val totalEmi = state.loans.sumOf { it.monthlyEmi } + state.creditCard.minimumDue
        val dti = if (income > 0) (totalEmi.toDouble() / income.toDouble()) * 100.0 else 0.0
        if (dti == 0.0) score += 25
        else if (dti <= 20.0) score += 20
        else if (dti <= 35.0) score += 14
        else if (dti <= 50.0) score += 6

        // 3. Emergency Fund Buffer (up to 25 pts)
        val liquidReserve = state.bankBalance + state.totalDepositsValue
        val monthlyBurn = state.expenses.totalLivingExpenses
        val bufferMonths = if (monthlyBurn > 0) liquidReserve.toDouble() / monthlyBurn.toDouble() else 0.0
        if (bufferMonths >= 6.0) score += 25
        else if (bufferMonths >= 3.0) score += 18
        else if (bufferMonths >= 1.0) score += 10
        else if (bufferMonths > 0.0) score += 4

        // 4. Investment & Asset Diversification (up to 15 pts)
        if (state.portfolio.isNotEmpty()) score += 7
        if (state.fixedDeposits.isNotEmpty()) score += 4
        if (state.properties.isNotEmpty() || state.businesses.isNotEmpty()) score += 4

        // 5. Credit Score (up to 10 pts)
        if (state.player.creditScore >= 780) score += 10
        else if (state.player.creditScore >= 720) score += 7
        else if (state.player.creditScore >= 650) score += 4

        return score.coerceIn(0, 100)
    }

    /**
     * Simulates next month's market price movements.
     */
    fun simulateMarketCycle(
        currentCatalog: List<TradableAsset>,
        random: Random = Random
    ): Pair<List<TradableAsset>, MarketTrend> {
        val trendRoll = random.nextInt(100)
        val currentTrend = when {
            trendRoll < 35 -> MarketTrend.BULL
            trendRoll < 60 -> MarketTrend.STEADY
            trendRoll < 85 -> MarketTrend.VOLATILE
            else -> MarketTrend.BEAR
        }

        val updatedCatalog = currentCatalog.map { asset ->
            val volatilityMultiplier = when (asset.riskLevel) {
                "Low" -> 0.015
                "Moderate" -> 0.04
                "High" -> 0.08
                else -> 0.12 // Very High
            }

            val trendBias = when (currentTrend) {
                MarketTrend.BULL -> 0.04
                MarketTrend.STEADY -> 0.015
                MarketTrend.VOLATILE -> (random.nextDouble() - 0.5) * 0.06
                MarketTrend.BEAR -> -0.04
            }

            val assetFluctuation = (random.nextDouble() - 0.48) * volatilityMultiplier * 2.0
            val percentDelta = (trendBias + assetFluctuation).coerceIn(-0.15, 0.20)

            val newPrice = (asset.currentPrice * (1.0 + percentDelta)).coerceAtLeast(1.0)
            val roundedPrice = (newPrice * 100.0).roundToLong() / 100.0

            val newHistory = (asset.priceHistory.takeLast(9) + roundedPrice)

            asset.copy(
                previousPrice = asset.currentPrice,
                currentPrice = roundedPrice,
                priceHistory = newHistory
            )
        }

        return Pair(updatedCatalog, currentTrend)
    }

    /**
     * Executes the monthly financial turn sequence.
     */
    fun processMonthEnd(
        state: GameState,
        marketCatalog: List<TradableAsset>,
        freelanceBonusEarned: Long = 0L,
        random: Random = Random
    ): Pair<GameState, MonthFinancialSummary> {
        val initialBalance = state.bankBalance
        var balance = initialBalance

        // 1. Income Crediting
        val salary = state.career.monthlySalary
        balance += salary

        // Passive Income: Rental Yield
        val rentalIncome = state.properties.filter { it.isRentedOut }.sumOf { it.monthlyRentalIncome }
        balance += rentalIncome

        // Passive Income: Business Profit
        val businessProfit = state.businesses.sumOf { it.monthlyProfit }
        balance += businessProfit

        // Dividends from portfolio
        val dividendIncome = state.portfolio.sumOf { holding ->
            val asset = marketCatalog.find { it.id == holding.assetId }
            val divYield = asset?.dividendYieldPercent ?: 0.0
            if (divYield > 0.0) {
                val assetVal = holding.units * (asset?.currentPrice ?: holding.avgBuyPrice)
                ((assetVal * (divYield / 100.0)) / 12.0).toLong()
            } else 0L
        }
        balance += dividendIncome

        // Freelance / Side Gig Income
        val totalFreelance = freelanceBonusEarned
        balance += totalFreelance

        val totalIncome = salary + rentalIncome + businessProfit + dividendIncome + totalFreelance

        // 2. Fixed Living Expenses
        val livingExpenses = state.expenses.totalLivingExpenses
        balance -= livingExpenses

        // 3. Process Loans and EMIs
        var totalEmisPaid = 0L
        val updatedLoans = mutableListOf<Loan>()
        var creditScoreDelta = 0

        for (loan in state.loans) {
            val emi = loan.monthlyEmi
            if (balance >= emi) {
                balance -= emi
                totalEmisPaid += emi

                val monthlyRate = loan.annualInterestRate / 12.0 / 100.0
                val interestPart = (loan.remainingPrincipal * monthlyRate).toLong()
                val principalPaid = (emi - interestPart).coerceAtLeast(0L)
                val newRemainingPrincipal = (loan.remainingPrincipal - principalPaid).coerceAtLeast(0L)
                val newRemainingMonths = loan.remainingTenureMonths - 1

                if (newRemainingPrincipal > 0 && newRemainingMonths > 0) {
                    updatedLoans.add(
                        loan.copy(
                            remainingPrincipal = newRemainingPrincipal,
                            remainingTenureMonths = newRemainingMonths
                        )
                    )
                }
                creditScoreDelta += 2
            } else {
                // Short on cash to pay EMI! Default penalization
                creditScoreDelta -= 15
                updatedLoans.add(loan)
            }
        }

        // 4. Process Credit Card
        var creditCardInterest = 0L
        var updatedCreditCard = state.creditCard
        if (state.creditCard.currentOutstanding > 0L) {
            // Apply 3% monthly finance charge on outstanding
            val financeCharge = (state.creditCard.currentOutstanding * 0.03).toLong()
            creditCardInterest = financeCharge
            val totalDue = state.creditCard.currentOutstanding + financeCharge

            // Auto-pay if enabled/sufficient funds
            val paymentAmount = if (balance >= totalDue) {
                totalDue
            } else {
                val minDue = (totalDue * 0.05).toLong().coerceAtLeast(500L).coerceAtMost(balance.coerceAtLeast(0L))
                minDue
            }

            balance -= paymentAmount
            val newOutstanding = (totalDue - paymentAmount).coerceAtLeast(0L)
            updatedCreditCard = state.creditCard.copy(currentOutstanding = newOutstanding)

            if (newOutstanding == 0L) creditScoreDelta += 4
            else creditScoreDelta -= 2
        }

        // 5. Execute Automated SIPs
        var totalSipsExecuted = 0L
        val updatedPortfolio = state.portfolio.toMutableList()

        for (sip in state.sips.filter { it.isEnabled }) {
            if (balance >= sip.monthlyAmount) {
                balance -= sip.monthlyAmount
                totalSipsExecuted += sip.monthlyAmount

                val asset = marketCatalog.find { it.id == sip.assetId }
                val currentPrice = asset?.currentPrice ?: 100.0
                val unitsPurchased = sip.monthlyAmount.toDouble() / currentPrice

                val existingIndex = updatedPortfolio.indexOfFirst { it.assetId == sip.assetId }
                if (existingIndex >= 0) {
                    val existing = updatedPortfolio[existingIndex]
                    val totalUnits = existing.units + unitsPurchased
                    val totalCost = (existing.units * existing.avgBuyPrice) + sip.monthlyAmount
                    val newAvgPrice = totalCost / totalUnits

                    updatedPortfolio[existingIndex] = existing.copy(
                        units = totalUnits,
                        avgBuyPrice = newAvgPrice
                    )
                } else {
                    updatedPortfolio.add(
                        AssetHolding(
                            assetId = sip.assetId,
                            symbol = asset?.symbol ?: "ASSET",
                            name = sip.assetName,
                            units = unitsPurchased,
                            avgBuyPrice = currentPrice,
                            category = asset?.category ?: "MUTUAL_FUNDS"
                        )
                    )
                }
            }
        }

        // 6. Advance Fixed Deposits & Recurring Deposits
        val updatedFds = mutableListOf<FixedDeposit>()
        for (fd in state.fixedDeposits) {
            val newElapsed = fd.elapsedMonths + 1
            if (newElapsed >= fd.tenureMonths) {
                // Matured!
                balance += fd.maturityAmount
            } else {
                updatedFds.add(fd.copy(elapsedMonths = newElapsed))
            }
        }

        // 7. Physical Asset Value Adjustments (Depreciation & Appreciation)
        val updatedVehicles = state.vehicles.map { vehicle ->
            // Vehicles depreciate ~0.8% monthly
            val depreciated = (vehicle.currentMarketValue * 0.992).roundToLong().coerceAtLeast(5000L)
            vehicle.copy(currentMarketValue = depreciated)
        }

        val updatedProperties = state.properties.map { property ->
            // Real estate appreciates ~0.5% monthly on average
            val appreciated = (property.currentMarketValue * 1.005).roundToLong()
            property.copy(currentMarketValue = appreciated)
        }

        // 8. Update Player Calendar & Metrics
        val currentMonth = state.player.month
        val currentYear = state.player.year
        val nextMonth = if (currentMonth == 12) 1 else currentMonth + 1
        val nextYear = if (currentMonth == 12) currentYear + 1 else currentYear
        val nextAge = if (currentMonth == 12) state.player.age + 1 else state.player.age

        val newCreditScore = (state.player.creditScore + creditScoreDelta).coerceIn(300, 900)

        // XP Calculation for month performance
        var xpGained = 50
        val totalExpenses = livingExpenses + totalEmisPaid + creditCardInterest + totalSipsExecuted
        val savingsRate = if (totalIncome > 0) ((totalIncome - totalExpenses).toDouble() / totalIncome.toDouble()) * 100.0 else 0.0

        if (savingsRate >= 20.0) xpGained += 50
        if (savingsRate >= 35.0) xpGained += 50
        if (updatedCreditCard.currentOutstanding == 0L) xpGained += 25
        if (totalSipsExecuted > 0L) xpGained += 35

        val updatedXp = state.player.xp + xpGained
        val newLevelInfo = ChallengeCatalog.getLevelForXp(updatedXp)

        val updatedPlayer = state.player.copy(
            month = nextMonth,
            year = nextYear,
            age = nextAge,
            totalMonthsPlayed = state.player.totalMonthsPlayed + 1,
            xp = updatedXp,
            level = newLevelInfo.levelNumber,
            levelTitle = newLevelInfo.title,
            creditScore = newCreditScore
        )

        val endingState = state.copy(
            player = updatedPlayer,
            bankBalance = balance,
            loans = updatedLoans,
            creditCard = updatedCreditCard,
            portfolio = updatedPortfolio,
            fixedDeposits = updatedFds,
            vehicles = updatedVehicles,
            properties = updatedProperties
        )

        val initialNetWorth = calculateNetWorth(state, marketCatalog)
        val finalNetWorth = calculateNetWorth(endingState, marketCatalog)
        val netWorthChange = finalNetWorth - initialNetWorth

        val monthName = getMonthName(currentMonth)
        val summary = MonthFinancialSummary(
            monthNumber = state.player.totalMonthsPlayed + 1,
            monthYearText = "$monthName $currentYear",
            startingBalance = initialBalance,
            totalIncome = totalIncome,
            salaryIncome = salary,
            passiveIncome = rentalIncome + businessProfit + dividendIncome,
            freelanceIncome = totalFreelance,
            totalExpenses = totalExpenses,
            livingExpenses = livingExpenses,
            loanEmisPaid = totalEmisPaid,
            creditCardInterestPaid = creditCardInterest,
            sipsExecuted = totalSipsExecuted,
            endingBalance = balance,
            netWorth = finalNetWorth,
            netWorthChange = netWorthChange,
            savingsRate = savingsRate,
            xpEarned = xpGained
        )

        val updatedHistory = state.financialHistory + summary
        return Pair(endingState.copy(financialHistory = updatedHistory), summary)
    }

    private fun getMonthName(monthNumber: Int): String {
        return when (monthNumber) {
            1 -> "Jan"
            2 -> "Feb"
            3 -> "Mar"
            4 -> "Apr"
            5 -> "May"
            6 -> "Jun"
            7 -> "Jul"
            8 -> "Aug"
            9 -> "Sep"
            10 -> "Oct"
            11 -> "Nov"
            12 -> "Dec"
            else -> "Month"
        }
    }

    /**
     * Helper to format Rupee amounts cleanly (e.g. ₹30,000 or ₹1.5L).
     */
    fun formatRupees(amount: Long): String {
        val isNegative = amount < 0
        val absVal = Math.abs(amount)
        val formatted = when {
            absVal >= 10000000L -> String.format("%.2f Cr", absVal / 10000000.0)
            absVal >= 100000L -> String.format("%.2f L", absVal / 100000.0)
            absVal >= 1000L -> {
                // Indian comma formatting standard
                val str = absVal.toString()
                if (str.length <= 3) str
                else {
                    val lastThree = str.substring(str.length - 3)
                    val rest = str.substring(0, str.length - 3)
                    val chunks = rest.reversed().chunked(2).joinToString(",").reversed()
                    "$chunks,$lastThree"
                }
            }
            else -> absVal.toString()
        }
        return if (isNegative) "-₹$formatted" else "₹$formatted"
    }
}
