package com.example.model

/**
 * Representation of player details and life metrics.
 */
data class PlayerProfile(
    val name: String = "Arjun Sharma",
    val avatarId: Int = 1,
    val age: Int = 22,
    val month: Int = 1, // 1 to 12
    val year: Int = 2026,
    val totalMonthsPlayed: Int = 0,
    val xp: Int = 100,
    val level: Int = 1,
    val levelTitle: String = "Financial Beginner",
    val happiness: Int = 85, // 0 - 100
    val health: Int = 90,    // 0 - 100
    val intelligence: Int = 75, // 0 - 100
    val creditScore: Int = 680 // 300 - 900
)

/**
 * Career professions and roles.
 */
enum class Profession(val displayName: String, val baseSalary: Long, val category: String) {
    SOFTWARE_DEV("Software Developer", 30000L, "Technology"),
    MARKETING("Marketing Specialist", 26000L, "Media & Business"),
    ACCOUNTANT("Financial Accountant", 28000L, "Finance"),
    TEACHER("Educator / Teacher", 24000L, "Education"),
    SALES("Sales Executive", 25000L, "Commercial"),
    DESIGNER("UI/UX Designer", 28000L, "Creative"),
    ANALYST("Business Analyst", 32000L, "Analytics"),
    ENTREPRENEUR("Startup Founder", 20000L, "Business")
}

data class CareerState(
    val profession: Profession = Profession.SOFTWARE_DEV,
    val currentRole: String = "Junior Developer",
    val tier: Int = 1, // 1 to 5
    val monthlySalary: Long = 30000L,
    val jobSatisfaction: Int = 80,
    val skillExperience: Int = 20, // out of 100 towards next promotion
    val completedTrainings: List<String> = emptyList(),
    val freelanceHoursAvailable: Int = 20
)

/**
 * Fixed & Variable monthly household budget.
 */
data class MonthlyExpenses(
    val rent: Long = 6000L,
    val groceries: Long = 4000L,
    val transportation: Long = 2000L,
    val utilities: Long = 1500L,
    val entertainment: Long = 2500L,
    val other: Long = 2000L,
    val healthInsurance: Long = 0L,
    val termInsurance: Long = 0L
) {
    val totalLivingExpenses: Long
        get() = rent + groceries + transportation + utilities + entertainment + other + healthInsurance + termInsurance
}

/**
 * Banking: Fixed Deposits, Recurring Deposits, Loans, Credit Cards.
 */
data class FixedDeposit(
    val id: String,
    val principal: Long,
    val interestRatePercent: Double = 7.1, // e.g., 7.1% per annum
    val tenureMonths: Int = 12,
    val elapsedMonths: Int = 0
) {
    val maturityAmount: Long
        get() {
            val r = interestRatePercent / 100.0 / 12.0
            val factor = Math.pow(1.0 + r, tenureMonths.toDouble())
            return (principal * factor).toLong()
        }
    val accruedInterest: Long
        get() {
            val r = interestRatePercent / 100.0 / 12.0
            val factor = Math.pow(1.0 + r, elapsedMonths.toDouble())
            return ((principal * factor) - principal).toLong()
        }
}

data class RecurringDeposit(
    val id: String,
    val monthlyDeposit: Long,
    val interestRatePercent: Double = 6.8,
    val tenureMonths: Int = 12,
    val elapsedMonths: Int = 0,
    val totalInvested: Long = 0L
)

enum class LoanType(val displayName: String, val defaultInterestRate: Double) {
    PERSONAL("Personal Loan", 13.5),
    VEHICLE("Vehicle Loan", 9.0),
    HOME("Home Loan", 8.5),
    EDUCATION("Education Loan", 9.5),
    BUSINESS("Business Expansion Loan", 11.0)
}

data class Loan(
    val id: String,
    val type: LoanType,
    val originalPrincipal: Long,
    val remainingPrincipal: Long,
    val annualInterestRate: Double,
    val totalTenureMonths: Int,
    val remainingTenureMonths: Int,
    val monthlyEmi: Long
)

data class CreditCard(
    val limit: Long = 50000L,
    val currentOutstanding: Long = 0L,
    val minDuePercentage: Double = 5.0, // 5% minimum
    val aprPercent: Double = 36.0 // 3% per month = 36% APR
) {
    val minimumDue: Long
        get() = Math.max(500L, (currentOutstanding * (minDuePercentage / 100.0)).toLong()).coerceAtMost(currentOutstanding)
    val availableLimit: Long
        get() = (limit - currentOutstanding).coerceAtLeast(0L)
}

/**
 * Investments: Stocks, Mutual Funds, ETFs, SGB Gold, SIP.
 */
data class AssetHolding(
    val assetId: String,
    val symbol: String,
    val name: String,
    val units: Double,
    val avgBuyPrice: Double,
    val category: String // "STOCKS", "MUTUAL_FUNDS", "ETF", "GOLD"
)

data class SipInstruction(
    val id: String,
    val assetId: String,
    val assetName: String,
    val monthlyAmount: Long,
    val isEnabled: Boolean = true
)

/**
 * Physical Assets: Vehicles, Properties, Businesses.
 */
data class OwnedVehicle(
    val id: String,
    val name: String,
    val type: String, // Scooter, Hatchback, Sedan, SUV, Luxury EV
    val purchasePrice: Long,
    val currentMarketValue: Long,
    val monthlyMaintenanceFuel: Long,
    val loanId: String? = null
)

data class OwnedProperty(
    val id: String,
    val name: String,
    val location: String,
    val purchasePrice: Long,
    val currentMarketValue: Long,
    val monthlyRentalIncome: Long, // 0 if self-occupied
    val monthlyMaintenance: Long,
    val isRentedOut: Boolean = true,
    val loanId: String? = null
)

data class OwnedBusiness(
    val id: String,
    val name: String,
    val type: String, // Cloud Kitchen, SaaS, Digital Agency, Retail
    val capitalInvested: Long,
    val monthlyRevenue: Long,
    val monthlyOperatingCost: Long,
    val employees: Int,
    val level: Int = 1
) {
    val monthlyProfit: Long
        get() = monthlyRevenue - monthlyOperatingCost
}

/**
 * Comprehensive ledger record for end of month.
 */
data class MonthFinancialSummary(
    val monthNumber: Int,
    val monthYearText: String,
    val startingBalance: Long,
    val totalIncome: Long,
    val salaryIncome: Long,
    val passiveIncome: Long,
    val freelanceIncome: Long,
    val totalExpenses: Long,
    val livingExpenses: Long,
    val loanEmisPaid: Long,
    val creditCardInterestPaid: Long,
    val sipsExecuted: Long,
    val endingBalance: Long,
    val netWorth: Long,
    val netWorthChange: Long,
    val savingsRate: Double,
    val eventOccurred: String? = null,
    val eventImpactRupees: Long = 0L,
    val xpEarned: Int = 0
)

/**
 * Full Root Game State.
 */
data class GameState(
    val player: PlayerProfile = PlayerProfile(),
    val career: CareerState = CareerState(),
    val bankBalance: Long = 25000L,
    val expenses: MonthlyExpenses = MonthlyExpenses(),
    val fixedDeposits: List<FixedDeposit> = emptyList(),
    val recurringDeposits: List<RecurringDeposit> = emptyList(),
    val loans: List<Loan> = emptyList(),
    val creditCard: CreditCard = CreditCard(),
    val portfolio: List<AssetHolding> = emptyList(),
    val sips: List<SipInstruction> = emptyList(),
    val vehicles: List<OwnedVehicle> = emptyList(),
    val properties: List<OwnedProperty> = emptyList(),
    val businesses: List<OwnedBusiness> = emptyList(),
    val completedChallenges: Set<String> = emptySet(),
    val unlockedAchievements: Set<String> = emptySet(),
    val financialHistory: List<MonthFinancialSummary> = emptyList(),
    val isSoundEnabled: Boolean = true,
    val isHapticsEnabled: Boolean = true,
    val isGameOver: Boolean = false,
    val retirementGoalAchieved: Boolean = false
) {
    val totalDepositsValue: Long
        get() = fixedDeposits.sumOf { it.principal + it.accruedInterest } +
                recurringDeposits.sumOf { it.totalInvested }

    val totalLoanDebt: Long
        get() = loans.sumOf { it.remainingPrincipal } + creditCard.currentOutstanding

    val totalVehiclesValue: Long
        get() = vehicles.sumOf { it.currentMarketValue }

    val totalPropertiesValue: Long
        get() = properties.sumOf { it.currentMarketValue }

    val totalBusinessValue: Long
        get() = businesses.sumOf { it.capitalInvested + (it.monthlyProfit * 12).coerceAtLeast(0L) }
}
