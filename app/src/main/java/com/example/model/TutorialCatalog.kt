package com.example.model

data class TutorialStep(
    val id: String,
    val title: String,
    val category: String, // "Basics", "City & Map", "Income & Living", "Banking & Debt", "Investing & Wealth", "Month-End Loop"
    val iconSymbol: String,
    val summary: String,
    val description: String,
    val mechanics: List<String>,
    val proTip: String
)

object TutorialCatalog {
    val steps: List<TutorialStep> = listOf(
        TutorialStep(
            id = "welcome_concept",
            title = "1. Welcome & Core Goal",
            category = "Basics",
            iconSymbol = "🎯",
            summary = "Master real-world personal finance starting from age 22 to achieve Financial Independence (FIRE).",
            description = "In MoneySchool, every turn is one calendar month. You begin with a starting salary of ₹30,000, initial bank savings of ₹25,000, and zero debt. Your objective is to build passive income, avoid high-interest debt traps, protect against emergencies, and grow your Net Worth.",
            mechanics = listOf(
                "One game turn = 1 financial month (12 months = 1 year of age)",
                "Track Net Worth = Total Assets (Cash, FDs, Stocks, Properties) minus Total Liabilities (Loans, Credit Cards)",
                "Health (❤️) and Happiness (😊) affect career stamina and life events",
                "Progress through 8 financial mastery levels by earning XP"
            ),
            proTip = "Your ultimate victory condition is F.I.R.E: Accumulating 300x your monthly living expenses in net worth so work becomes optional!"
        ),
        TutorialStep(
            id = "hud_system",
            title = "2. The In-Game HUD",
            category = "Basics",
            iconSymbol = "📊",
            summary = "Always monitor your real-time bank balance, net worth, health, and calendar in the top header.",
            description = "The top bar is your command center. It gives you instant situational awareness of your liquid liquidity, calendar date, level progression, and vitals before you make purchasing or investment choices.",
            mechanics = listOf(
                "Bank Balance: Liquid cash in your savings account. Used for daily trades, bill debits, and SIPs",
                "Simulated Net Worth: The true sum of your financial empire calculated dynamically",
                "Heart ❤️ & Smile 😊: Your health and joy. Keep both above 50% to prevent hospital penalties",
                "Calendar Badge: Shows your current month (1-12) and year"
            ),
            proTip = "Never let your bank balance fall below ₹5,000, or you risk bouncing your monthly rent or debt EMIs!"
        ),
        TutorialStep(
            id = "isometric_city",
            title = "3. Interactive Isometric City",
            category = "City & Map",
            iconSymbol = "🏙️",
            summary = "Explore an interactive 2.5D isometric city with animated streets, cars, and interactive hubs.",
            description = "The city is rendered in 2.5D isometric view. Each building represents a distinct financial institution or life center. You can navigate seamlessly between buildings either by tapping them directly in the city canvas or using the quick-dock carousel at the bottom.",
            mechanics = listOf(
                "Pinch to zoom in/out (from 0.65x to 2.2x zoom)",
                "Drag with one finger to pan across city blocks",
                "Tap any building or its floating status badge to open its gameplay interface",
                "Watch ambient traffic including the iconic green & yellow Auto Rickshaw cruising the streets"
            ),
            proTip = "Use the center focus button in the bottom-right corner anytime to immediately re-center the city view!"
        ),
        TutorialStep(
            id = "home_living",
            title = "4. Home & Budgeting",
            category = "Income & Living",
            iconSymbol = "🏡",
            summary = "Manage fixed living costs, upgrade your apartment, and enroll in insurance shields.",
            description = "The Home hub manages your non-negotiable living outflows: rent, food, commute, utilities, and lifestyle. On the 1st of every month, living expenses are auto-debited from your bank account.",
            mechanics = listOf(
                "Budget & Rent tab: View itemized breakdown of household expenses totaling ~₹18,000/mo",
                "Upgrades tab: Buy ergonomic desks, air purifiers, or solar kits that permanently cut utility bills",
                "Insurance Shields: Enroll in Health Insurance (₹850/mo) and Term Insurance (₹750/mo) to absorb catastrophic emergency events"
            ),
            proTip = "Buying Health Insurance is the cheapest way to prevent medical emergencies from wiping out your savings!"
        ),
        TutorialStep(
            id = "career_center",
            title = "5. Career & Freelancing",
            category = "Income & Living",
            iconSymbol = "💼",
            summary = "Climb corporate promotion tiers, take skill certifications, and complete freelance gigs.",
            description = "Your primary earning engine is your career. You start at Tier 1 (Junior) and can progress up to Tier 5 (Director/VP). Complete upskilling courses to fill your promotion readiness bar and request salary increments.",
            mechanics = listOf(
                "Promotion Readiness: Earn 75%+ skill experience to unlock the next role tier and 60%+ salary raise",
                "Upskilling Courses: Take AI, Cloud, or Finance courses to boost skill points",
                "Freelance Gigs: Work weekend consulting projects to earn immediate cash (₹16k to ₹35k) on demand",
                "Career Switch: Switch between 8 professions (Tech, Marketing, Finance, Teaching, Sales, Design, Analytics, Founder)"
            ),
            proTip = "Complete a freelance gig in your first month to instantly boost your seed capital for investments!"
        ),
        TutorialStep(
            id = "banking_loans",
            title = "6. Bank, FDs & Debt Mechanics",
            category = "Banking & Debt",
            iconSymbol = "🏛️",
            summary = "Grow money safely in 7.1% FDs, calculate loan EMIs, and understand the CIBIL score simulator.",
            description = "Imperial Bank of India offers wealth preservation and credit tools. Open Fixed Deposits for guaranteed compound interest, take structured loans, or prepay debt early to save on total interest paid.",
            mechanics = listOf(
                "Fixed Deposits (FD): Lock money at 7.10% p.a. for 12 months with zero market risk",
                "Loan Calculator: Real-time reducing balance EMI calculation for Personal, Vehicle, and Home loans",
                "Pre-payment: Pay off loan principal early to permanently eliminate monthly EMI deductions",
                "CIBIL Score (300-900): Timely payments boost your score into the Prime 780+ tier"
            ),
            proTip = "Build an Emergency Fund of 3-6 months living expenses in FDs before taking on any equity market risk!"
        ),
        TutorialStep(
            id = "credit_card_trap",
            title = "7. The Credit Card Minimum Due Trap",
            category = "Banking & Debt",
            iconSymbol = "💳",
            summary = "Learn why revolving credit card debt at 42% APR destroys personal wealth.",
            description = "The Titanium Credit Card gives you a ₹50,000 credit limit for convenience. However, if you fail to clear your balance, the bank charges a 3% monthly finance charge (36%-42% APR!) on the unpaid amount.",
            mechanics = listOf(
                "Pay Total Due: Clears balance completely, stops all finance charges, and boosts CIBIL score +5",
                "Pay Minimum Due (5%): A dangerous trap! The remaining 95% incurs steep 42% annualized interest",
                "Credit Utilization: Keep your credit card usage below 30% of the limit to maintain a high credit score"
            ),
            proTip = "Always pay the Total Amount Due before month end to enjoy free interest credit without paying a single rupee of penalty."
        ),
        TutorialStep(
            id = "stock_exchange_sip",
            title = "8. Stock Exchange & SIPs",
            category = "Investing & Wealth",
            iconSymbol = "📈",
            summary = "Trade simulated Indian equities, Index funds, Sovereign Gold, and automate compounding via SIPs.",
            description = "The National Stock Exchange (NSE Sim) lets you invest in Bharat 50 Index Fund, blue-chips (Tata Tech, HDFC Bank, Infosys), small caps, and Digital Gold. Prices fluctuate monthly following Bull, Bear, and Volatile market cycles.",
            mechanics = listOf(
                "Interactive Sparkline Charts: Visual price history over the past 9 months",
                "Buy & Sell: Purchase partial units or full shares with instant portfolio valuation and P&L tracking",
                "Systematic Investment Plan (SIP): Automate fixed monthly debits (₹2,000, ₹5,000, etc.) on the 1st of every month",
                "Dividends: Cash dividend yields are credited straight to your bank account every month"
            ),
            proTip = "Rupee Cost Averaging via an active SIP automatically buys more units during market dips. Never stop your SIP in a Bear market!"
        ),
        TutorialStep(
            id = "marketplace_vehicles",
            title = "9. Marketplace & Fleet Vehicles",
            category = "City & Map",
            iconSymbol = "🛍️",
            summary = "Buy electric scooters, hatchbacks, SUVs, iconic auto rickshaws, gadgets, and vacations.",
            description = "The City Mall offers lifestyle and transportation assets. You can purchase vehicles outright with cash or finance them via vehicle loan EMIs with a 20% down payment.",
            mechanics = listOf(
                "Bajaj Auto Rickshaw (₹2.4L): An iconic commercial asset that generates +₹4,000/month in passive transport rental cash flow!",
                "Electric Scooter (₹1.25L): Slashes your monthly transport commuting expenses by ₹800/month",
                "Tech Gadgets & Vacations: Boost your joy (😊) and mental recharge, preventing career burnout"
            ),
            proTip = "Buy an Auto Rickshaw early—its ₹4,000/mo passive rental cash flow pays for your groceries and bills!"
        ),
        TutorialStep(
            id = "real_estate_startups",
            title = "10. Real Estate & Startup District",
            category = "Investing & Wealth",
            iconSymbol = "🏢",
            summary = "Acquire high-yield rental properties and launch profitable startup companies.",
            description = "As your net worth grows, unlock advanced wealth engines: residential apartments, commercial high-street shops, and founding your own business ventures.",
            mechanics = listOf(
                "Real Estate: Buy starter apartments or commercial shops with 20% down payment and 20-year home mortgages",
                "Rental Income: Rented properties generate monthly passive rental yields (+₹10k to +₹42k/mo)",
                "Self-Occupancy: Move into your owned property to completely eliminate your monthly rent expense!",
                "Startup Incubation: Found Cloud Kitchens, SaaS apps, or Agencies. Upgrade operations to expand profit, or sell in multi-lakh buyout exits"
            ),
            proTip = "Commercial high-street shops provide the highest rental yield and steady capital appreciation over time."
        ),
        TutorialStep(
            id = "chai_tapri",
            title = "11. Chai Tapri & Street Wisdom",
            category = "City & Map",
            iconSymbol = "☕",
            summary = "Visit Sharmaji's cutting chai stall for quick refreshments, street money gossip, and auto rides.",
            description = "Located right at the central city crossroads plaza, Sharmaji's Chai Tapri is the social heart of the neighborhood. Stop by for cutting adrak chai, bun maska, or an auto rickshaw ride.",
            mechanics = listOf(
                "Hot Cutting Chai (₹25): Inexpensive health and joy recharge (+10 Joy)",
                "Street Adda Gossip (₹30): Chat with uncle and regulars to discover witty real-life Indian money tips and earn +30 XP",
                "Hail Auto Ride (₹60): Zoom through metro traffic in a green & yellow tuk-tuk",
                "Auto Rickshaw Fleet: Buy an auto rickshaw right from the tapri to start your transport empire"
            ),
            proTip = "Chatting with Sharmaji gives you valuable real-world Indian financial tips that can save you lakhs in taxes and hidden charges!"
        ),
        TutorialStep(
            id = "month_loop_events",
            title = "12. The End-Month Loop & Life Events",
            category = "Month-End Loop",
            iconSymbol = "⏭️",
            summary = "Advance your life month by month, resolve random events, and audit your financial report.",
            description = "Once you finish making your decisions in any month, tap the prominent green 'END MONTH' floating action button. The game engine processes your full financial cycle in a deterministic sequence.",
            mechanics = listOf(
                "Step 1: Salary, freelance income, dividends, rental yield, and business profits are credited to your bank balance",
                "Step 2: Living expenses, loan EMIs, credit card payments, and automated SIPs are deducted",
                "Step 3: Random Life Events occur (e.g. laptop crashes, medical emergencies, appraisals, wedding invitations) presenting 3-4 actionable choices with trade-offs",
                "Step 4: Monthly Financial Ledger displays your income, outflows, savings rate %, net worth change, and awards XP",
                "Step 5: Calendar advances to the next month and you continue building your wealth!"
            ),
            proTip = "Always check your bank balance before hitting 'END MONTH' to ensure you have enough cash for upcoming SIPs and loan EMIs!"
        )
    )
}
