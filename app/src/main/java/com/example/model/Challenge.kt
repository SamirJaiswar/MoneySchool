package com.example.model

data class GameChallenge(
    val id: String,
    val title: String,
    val description: String,
    val rewardXp: Int,
    val rewardRupees: Long = 0L,
    val targetType: String,
    val isCompleted: Boolean = false,
    val progress: Float = 0f, // 0.0 to 1.0
    val progressText: String = ""
)

data class LevelInfo(
    val levelNumber: Int,
    val title: String,
    val minXp: Int,
    val maxXp: Int,
    val perksDescription: String
)

object ChallengeCatalog {
    val levels = listOf(
        LevelInfo(1, "Financial Beginner", 0, 300, "Starting out in your financial adulthood"),
        LevelInfo(2, "Smart Saver", 300, 800, "Unlocks Fixed Deposit specials and 5% shopping discounts"),
        LevelInfo(3, "Money Manager", 800, 1600, "Unlocks Mutual Fund SIPs and Personal Loan eligibility"),
        LevelInfo(4, "Debt Controller", 1600, 2600, "CIBIL Score boost and lower loan interest rates"),
        LevelInfo(5, "Investor", 2600, 4000, "Unlocks Stock Exchange Equities and SGB Gold"),
        LevelInfo(6, "Wealth Builder", 4000, 6000, "Unlocks Real Estate Mortgages and Rental properties"),
        LevelInfo(7, "Financial Strategist", 6000, 9000, "Unlocks Startup Business District and Angel Investing"),
        LevelInfo(8, "Financially Independent", 9000, 99999, "Simulated Financial Freedom (FIRE Achieved!)")
    )

    fun getLevelForXp(xp: Int): LevelInfo {
        return levels.lastOrNull { xp >= it.minXp } ?: levels.first()
    }

    fun getInitialChallenges(state: GameState): List<GameChallenge> {
        val challenges = mutableListOf<GameChallenge>()

        // 1. Save first 10,000
        val isFirst10k = state.bankBalance >= 10000L
        challenges.add(
            GameChallenge(
                id = "save_10k",
                title = "Seed Capital: First ₹10,000",
                description = "Maintain a bank balance of at least ₹10,000.",
                rewardXp = 150,
                rewardRupees = 1000L,
                targetType = "BANK_BALANCE",
                isCompleted = isFirst10k,
                progress = (state.bankBalance.toFloat() / 10000f).coerceIn(0f, 1f),
                progressText = "₹${state.bankBalance.coerceAtMost(10000L)} / ₹10,000"
            )
        )

        // 2. Emergency fund of ₹50,000
        val emergencyTarget = 50000L
        val currentLiquid = state.bankBalance + state.totalDepositsValue
        val isEmergencyDone = currentLiquid >= emergencyTarget
        challenges.add(
            GameChallenge(
                id = "emergency_50k",
                title = "Emergency Armor: ₹50,000 Buffer",
                description = "Accumulate ₹50,000 in liquid savings or FDs to protect against unforeseen events.",
                rewardXp = 300,
                rewardRupees = 2500L,
                targetType = "EMERGENCY_FUND",
                isCompleted = isEmergencyDone,
                progress = (currentLiquid.toFloat() / emergencyTarget).coerceIn(0f, 1f),
                progressText = "₹${currentLiquid.coerceAtMost(emergencyTarget)} / ₹50,000"
            )
        )

        // 3. Become Debt-Free
        val hasNoDebt = state.loans.isEmpty() && state.creditCard.currentOutstanding == 0L
        challenges.add(
            GameChallenge(
                id = "debt_free",
                title = "Freedom from EMI Chains",
                description = "Keep total loan liabilities and credit card outstanding at zero.",
                rewardXp = 250,
                rewardRupees = 1500L,
                targetType = "ZERO_DEBT",
                isCompleted = hasNoDebt,
                progress = if (hasNoDebt) 1f else 0.4f,
                progressText = if (hasNoDebt) "Debt Free! (0 EMIs)" else "Outstanding: ₹${state.totalLoanDebt}"
            )
        )

        // 4. ₹1 Lakh Investment Portfolio
        val portfolioVal = state.portfolio.sumOf { it.units * it.avgBuyPrice }.toLong()
        val target1Lakh = 100000L
        challenges.add(
            GameChallenge(
                id = "portfolio_1lakh",
                title = "Market Maven: ₹1,000,000 Portfolio",
                description = "Build a simulated stock and mutual fund portfolio worth ₹1,00,000.",
                rewardXp = 450,
                rewardRupees = 5000L,
                targetType = "PORTFOLIO_VALUE",
                isCompleted = portfolioVal >= target1Lakh,
                progress = (portfolioVal.toFloat() / target1Lakh).coerceIn(0f, 1f),
                progressText = "₹${portfolioVal.coerceAtMost(target1Lakh)} / ₹1,00,000"
            )
        )

        // 5. First Vehicle Wheels
        val hasVehicle = state.vehicles.isNotEmpty()
        challenges.add(
            GameChallenge(
                id = "first_vehicle",
                title = "On The Road: First Vehicle",
                description = "Purchase a two-wheeler, hatchback, or car from the Marketplace.",
                rewardXp = 200,
                rewardRupees = 2000L,
                targetType = "VEHICLE",
                isCompleted = hasVehicle,
                progress = if (hasVehicle) 1f else 0f,
                progressText = if (hasVehicle) "Owned: ${state.vehicles.first().name}" else "No vehicles owned yet"
            )
        )

        // 6. First Real Estate Property
        val hasProperty = state.properties.isNotEmpty()
        challenges.add(
            GameChallenge(
                id = "first_property",
                title = "Landlord Status: First Property",
                description = "Acquire your first residential apartment or commercial space.",
                rewardXp = 800,
                rewardRupees = 10000L,
                targetType = "PROPERTY",
                isCompleted = hasProperty,
                progress = if (hasProperty) 1f else 0f,
                progressText = if (hasProperty) "Owned: ${state.properties.first().name}" else "0 / 1 Property"
            )
        )

        // 7. High Savings Rate (>= 35%)
        val recentSummary = state.financialHistory.lastOrNull()
        val savingsRate = recentSummary?.savingsRate ?: 0.0
        val isHighSavings = savingsRate >= 35.0
        challenges.add(
            GameChallenge(
                id = "savings_rate_35",
                title = "Frugal Titan: 35% Savings Rate",
                description = "Achieve a monthly savings rate of 35% or more in any calendar month.",
                rewardXp = 350,
                rewardRupees = 3000L,
                targetType = "SAVINGS_RATE",
                isCompleted = isHighSavings,
                progress = (savingsRate.toFloat() / 35f).coerceIn(0f, 1f),
                progressText = "${String.format("%.1f", savingsRate)}% / 35.0%"
            )
        )

        // 8. Financial Independence (FIRE)
        // 300x monthly living expenses
        val fireTarget = state.expenses.totalLivingExpenses * 300L
        val netWorth = (state.bankBalance + state.totalDepositsValue + portfolioVal + state.totalVehiclesValue + state.totalPropertiesValue + state.totalBusinessValue - state.totalLoanDebt)
        val isFire = netWorth >= fireTarget && fireTarget > 0
        challenges.add(
            GameChallenge(
                id = "fire_freedom",
                title = "The Ultimate Goal: F.I.R.E.",
                description = "Achieve Financial Independence with a Net Worth exceeding 25 years of expenses (₹${fireTarget / 100000} Lakhs).",
                rewardXp = 2000,
                rewardRupees = 50000L,
                targetType = "FIRE",
                isCompleted = isFire,
                progress = (netWorth.toFloat() / fireTarget.toFloat()).coerceIn(0f, 1f),
                progressText = "₹${(netWorth / 100000)}L / ₹${(fireTarget / 100000)}L"
            )
        )

        return challenges
    }
}
