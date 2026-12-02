package com.example.model

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AcademyLesson(
    val id: String,
    val title: String,
    val category: String,
    val estimatedReadMinutes: Int,
    val summary: String,
    val detailedContent: String,
    val keyTakeaways: List<String>,
    val quiz: QuizQuestion,
    val xpReward: Int = 100
)

object AcademyCatalog {
    val lessons: List<AcademyLesson> = listOf(
        AcademyLesson(
            id = "rule_50_30_20",
            title = "The 50/30/20 Budgeting Rule",
            category = "Budgeting",
            estimatedReadMinutes = 3,
            summary = "The classic baseline framework for structuring your monthly paycheck into Needs, Wants, and Wealth building.",
            detailedContent = """
                When your salary arrives, divide your net in-hand take-home pay into three fundamental buckets:
                
                1. 50% for Needs: Non-negotiable essentials to survive and work (Rent, Groceries, Electricity, Water, Basic commuting, Essential loan EMIs).
                
                2. 30% for Wants: Lifestyle upgrades that make life joyful (Dining out, OTT subscriptions, weekend trips, gadgets, shopping).
                
                3. 20% for Savings & Investments: Pay your future self first! (Emergency fund, Index mutual funds, SIPs, PPF/NPS, debt pre-payment).
                
                In early careers (especially in high-cost metro cities like Mumbai, Bangalore, or Delhi), your needs might temporarily touch 60%. The goal is to gradually compress wants as your income grows, boosting your savings rate above 30%.
            """.trimIndent(),
            keyTakeaways = listOf(
                "Needs = 50% max of net take-home salary",
                "Wants = 30% max for lifestyle and entertainment",
                "Savings & Investing = 20% minimum to build compounding wealth",
                "Automate your 20% investment on salary credit day before spending"
            ),
            quiz = QuizQuestion(
                question = "If your monthly salary is ₹50,000, how much should ideally go directly towards Savings & Investments under the 50/30/20 rule?",
                options = listOf("₹5,000", "₹10,000", "₹25,000", "₹15,000"),
                correctIndex = 1,
                explanation = "20% of ₹50,000 is ₹10,000 dedicated to savings and wealth-building assets."
            )
        ),
        AcademyLesson(
            id = "compound_interest",
            title = "The Magic of Compound Interest & Rule of 72",
            category = "Investing",
            estimatedReadMinutes = 3,
            summary = "Understanding exponential growth: how small monthly SIPs snowball into multi-crore wealth over decades.",
            detailedContent = """
                Albert Einstein famously called compound interest the eighth wonder of the world.
                
                Simple interest pays returns only on your initial capital. Compound interest pays returns on your capital PLUS all previously accumulated returns.
                
                The Rule of 72:
                A quick mental math shortcut to calculate how many years it takes for your money to double:
                Years to Double = 72 / Expected Annual Return (%)
                
                - Fixed Deposit at 7.2%: 72 / 7.2 = 10 years to double.
                - Nifty 50 Index Fund at 12%: 72 / 12 = 6 years to double!
                - High-alpha equity at 14.4%: 72 / 14.4 = 5 years to double!
                
                Time in the market beats timing the market. Starting at age 22 with ₹5,000/month generates vastly more wealth than starting at age 32 with ₹15,000/month.
            """.trimIndent(),
            keyTakeaways = listOf(
                "Compound interest creates exponential curves, not linear lines",
                "Rule of 72 gives quick estimation of doubling time",
                "At 12% annual return, your money doubles roughly every 6 years",
                "Starting early is your single greatest financial superpower"
            ),
            quiz = QuizQuestion(
                question = "According to the Rule of 72, how many years does an investment earning 12% annual return take to double in value?",
                options = listOf("12 years", "8 years", "6 years", "4 years"),
                correctIndex = 2,
                explanation = "72 divided by 12 = 6 years to double your invested capital."
            )
        ),
        AcademyLesson(
            id = "emergency_fund",
            title = "Emergency Fund: Your Financial Bulletproof Vest",
            category = "Safety & Risk",
            estimatedReadMinutes = 3,
            summary = "Why you should never invest in the stock market without a 3 to 6-month liquid cash cushion first.",
            detailedContent = """
                An Emergency Fund is money strictly reserved for unpredictable life crises: sudden job layoffs, medical surgeries, urgent family needs, or laptop/vehicle breakdowns.
                
                How large should it be?
                3 to 6 months of mandatory living expenses (Rent + Food + Utilities + EMIs).
                If your monthly fixed expense is ₹20,000, your target fund is ₹60,000 to ₹1,20,000.
                
                Where to park it?
                NEVER in volatile stocks or locked crypto. Keep it in:
                1. High-interest Bank Savings Account (instant access)
                2. Sweep-in Fixed Deposits (auto-liquidating with zero penalty)
                3. Overnight or Liquid Mutual Funds (T+1 withdrawal)
                
                Having an emergency fund prevents you from selling your stocks at a loss during market crashes or taking exorbitant 36% credit card personal loans.
            """.trimIndent(),
            keyTakeaways = listOf(
                "Maintain 3 to 6 months of non-negotiable living expenses",
                "Prioritize high liquidity and safety over high returns",
                "Never invest emergency funds in volatile stocks",
                "Replenish immediately whenever utilized"
            ),
            quiz = QuizQuestion(
                question = "Where is the worst place to keep your emergency fund?",
                options = listOf(
                    "High-interest savings account",
                    "Sweep-in Fixed Deposit",
                    "Volatile high-risk stocks or crypto",
                    "Liquid mutual fund"
                ),
                correctIndex = 2,
                explanation = "Stocks fluctuate wildly; a crash might wipe out 30% of your fund right when you need money."
            )
        ),
        AcademyLesson(
            id = "credit_card_trap",
            title = "The Credit Card Minimum Due Trap",
            category = "Debt",
            estimatedReadMinutes = 4,
            summary = "Demystifying revolving credit, the 36%-42% APR interest spiral, and simulated CIBIL score dynamics.",
            detailedContent = """
                Credit cards are powerful tools for free 45-day interest-free credit and reward points IF paid in full every single month.
                
                However, banks include a deceptive line on statements: 'Minimum Amount Due' (usually 5% of total balance).
                
                If you owe ₹50,000 and pay only the ₹2,500 minimum due:
                1. You lose your interest-free grace period on ALL future purchases immediately.
                2. The remaining ₹47,500 attracts interest of 3.5% per month (approx. 42% APR!), calculated daily from the transaction date!
                3. It can take up to 14 years to clear that ₹50,000 balance, paying over ₹1,50,000 in interest alone!
                
                Golden Rule: Always set up Auto-Debit for 'Total Amount Due', never 'Minimum Due'.
            """.trimIndent(),
            keyTakeaways = listOf(
                "Paying only Minimum Due triggers 36% to 42% annual finance charges",
                "Revolving debt destroys credit scores and traps cash flow",
                "Always pay 100% of the total statement balance before the due date",
                "Keep credit utilization under 30% of your total credit limit"
            ),
            quiz = QuizQuestion(
                question = "What typically happens when you pay only the 'Minimum Due' on your credit card bill?",
                options = listOf(
                    "Your debt is forgiven by the bank",
                    "High interest (36%-42% APR) is charged on the remaining balance and new purchases",
                    "Your credit score automatically reaches 900",
                    "You earn double reward points"
                ),
                correctIndex = 1,
                explanation = "Paying only minimum due triggers massive revolving interest charges up to 42% per annum."
            )
        ),
        AcademyLesson(
            id = "sip_rupee_cost_averaging",
            title = "SIP & Rupee Cost Averaging",
            category = "Investing",
            estimatedReadMinutes = 3,
            summary = "How systematic investing automatically buys more shares when markets drop and fewer when markets peak.",
            detailedContent = """
                A Systematic Investment Plan (SIP) is a method of investing a fixed sum (e.g., ₹2,000, ₹5,000, ₹10,000) into a mutual fund or index fund on the same date every month.
                
                Rupee Cost Averaging in Action:
                Suppose you invest ₹5,000 every month into an Index Fund:
                - Month 1: NAV is ₹100 -> You get 50 units.
                - Month 2: Market crashes! NAV falls to ₹50 -> Your ₹5,000 gets 100 units!
                - Month 3: Market rebounds! NAV reaches ₹80 -> Your ₹5,000 gets 62.5 units.
                
                Total invested: ₹15,000 for 212.5 units.
                Your average purchase cost is ₹70.58 per unit, even though the latest market price is ₹80!
                
                You actually profit when markets temporarily dip because your monthly SIP acquires more units on discount without emotional panic.
            """.trimIndent(),
            keyTakeaways = listOf(
                "SIP automates investment discipline every month",
                "Rupee cost averaging eliminates the impossible stress of market timing",
                "Market corrections are buying opportunities for ongoing SIPs",
                "Step-up your SIP by 10% each year as your salary increases"
            ),
            quiz = QuizQuestion(
                question = "What is the primary benefit of Rupee Cost Averaging through an SIP during a market correction?",
                options = listOf(
                    "You automatically buy more fund units at a discounted price",
                    "The fund manager waives all expense ratios",
                    "Your returns are guaranteed by the government",
                    "You receive immediate tax refunds"
                ),
                correctIndex = 0,
                explanation = "When prices fall, your fixed monthly rupee amount purchases more units at bargain prices."
            )
        ),
        AcademyLesson(
            id = "good_debt_vs_bad_debt",
            title = "Good Debt vs. Bad Debt",
            category = "Loans",
            estimatedReadMinutes = 3,
            summary = "How to differentiate between leverage that builds your net worth versus liabilities that erode your future.",
            detailedContent = """
                Not all debt is equal.
                
                Bad Debt (Consumptive):
                - Money borrowed for assets that depreciate in value or vanish immediately.
                - Examples: Credit card balances for vacations, personal loans for designer clothes, high-interest consumer durable loans for luxury phones.
                - Interest rates: Typically 14% to 42%.
                
                Good Debt (Productive Leverage):
                - Money borrowed at reasonable interest rates to acquire appreciating assets or enhance earning capability.
                - Examples: Education loans that multiply lifetime career salary, prudent home mortgages where rental yield + long term capital appreciation outpace inflation.
                - Interest rates: Typically 8% to 10% with potential tax deductions (Section 24, 80E).
            """.trimIndent(),
            keyTakeaways = listOf(
                "Bad debt pays for depreciating goods at steep interest rates",
                "Good debt finances assets that appreciate or increase earning power",
                "Never let total monthly EMIs exceed 40% of your net income (DTI ratio)",
                "Aggressively pay off high-interest debt first before expanding equities"
            ),
            quiz = QuizQuestion(
                question = "Which of the following is considered 'Bad Debt'?",
                options = listOf(
                    "An education loan for a high-ROI Master's degree",
                    "A 36% APR credit card balance used to fund an international luxury holiday",
                    "A home mortgage within 30% of your monthly income",
                    "A low-interest loan for a critical professional machine that generates revenue"
                ),
                correctIndex = 1,
                explanation = "Borrowing at 36% APR for a consumed experience produces no financial return and drains cash."
            )
        )
    )
}
