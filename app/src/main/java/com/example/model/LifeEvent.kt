package com.example.model

enum class EventCategory {
    CAREER,
    HEALTH,
    FAMILY,
    SHOPPING,
    MARKET,
    LIFESTYLE,
    OPPORTUNITY,
    EMERGENCY
}

data class EventOption(
    val id: String,
    val title: String,
    val description: String,
    val costRupees: Long = 0L,
    val happinessDelta: Int = 0,
    val healthDelta: Int = 0,
    val careerExperienceDelta: Int = 0,
    val xpReward: Int = 20,
    val financialLesson: String
)

data class LifeEvent(
    val id: String,
    val title: String,
    val category: EventCategory,
    val description: String,
    val iconName: String,
    val options: List<EventOption>
)

object LifeEventCatalog {
    fun getAllEvents(): List<LifeEvent> = listOf(
        LifeEvent(
            id = "laptop_crash",
            title = "Laptop Sudden Breakdown",
            category = EventCategory.EMERGENCY,
            description = "Your work laptop started smoking and the motherboard failed right before a major project submission!",
            iconName = "laptop",
            options = listOf(
                EventOption(
                    id = "repair",
                    title = "Repair locally (₹6,000)",
                    description = "Take it to Nehru Place / Lamington Road for component repair.",
                    costRupees = 6000L,
                    happinessDelta = -5,
                    healthDelta = 0,
                    careerExperienceDelta = 5,
                    xpReward = 40,
                    financialLesson = "Repairing instead of replacing saves ₹35,000 and prolongs device lifespan."
                ),
                EventOption(
                    id = "new_premium",
                    title = "Buy New M3 Pro Laptop (₹85,000)",
                    description = "Splurge on top-tier machine for seamless performance and coding.",
                    costRupees = 85000L,
                    happinessDelta = 25,
                    healthDelta = 0,
                    careerExperienceDelta = 20,
                    xpReward = 20,
                    financialLesson = "High capital expenditure gives productivity boost, but depletes emergency cash reserve."
                ),
                EventOption(
                    id = "refurbished",
                    title = "Certified Refurbished (₹24,000)",
                    description = "Get a tested corporate return laptop with 1-year warranty.",
                    costRupees = 24000L,
                    happinessDelta = 10,
                    healthDelta = 0,
                    careerExperienceDelta = 10,
                    xpReward = 50,
                    financialLesson = "Refurbished electronics offer 70% of new performance at 30% of the cost."
                ),
                EventOption(
                    id = "borrow",
                    title = "Borrow room-mate's spare",
                    description = "Manage with a sluggish borrowed PC for free.",
                    costRupees = 0L,
                    happinessDelta = -15,
                    healthDelta = 0,
                    careerExperienceDelta = -5,
                    xpReward = 15,
                    financialLesson = "Frugality is admirable, but starving your core productivity tool can stunt career progression."
                )
            )
        ),
        LifeEvent(
            id = "wedding_invitation",
            title = "Best Friend's Big Fat Indian Wedding",
            category = EventCategory.FAMILY,
            description = "Your childhood best friend is getting married in Udaipur! 3 days of grand celebrations, clothes, gifts and flights.",
            iconName = "celebration",
            options = listOf(
                EventOption(
                    id = "full_attend",
                    title = "Attend all days in style (₹35,000)",
                    description = "Book flights, designer sherwani/lehenga, and generous wedding gift.",
                    costRupees = 35000L,
                    happinessDelta = 35,
                    healthDelta = -5,
                    careerExperienceDelta = 0,
                    xpReward = 30,
                    financialLesson = "Social memories are valuable, but always budget for wedding season in advance."
                ),
                EventOption(
                    id = "budget_attend",
                    title = "Attend smartly on train/budget (₹12,000)",
                    description = "Take overnight train, rent wedding outfit, send thoughtful group gift.",
                    costRupees = 12000L,
                    happinessDelta = 20,
                    healthDelta = 0,
                    careerExperienceDelta = 0,
                    xpReward = 60,
                    financialLesson = "Smart budgeting lets you be present for loved ones without entering credit card debt."
                ),
                EventOption(
                    id = "send_gift_only",
                    title = "Decline politely & send gift (₹3,000)",
                    description = "Send warm blessings and a ₹3,000 gift card citing work deadlines.",
                    costRupees = 3000L,
                    happinessDelta = -10,
                    healthDelta = 0,
                    careerExperienceDelta = 5,
                    xpReward = 25,
                    financialLesson = "Setting boundaries protects cash flow, but weighs on relationship happiness."
                )
            )
        ),
        LifeEvent(
            id = "freelance_gig",
            title = "Weekend Freelance Consulting Gig",
            category = EventCategory.OPPORTUNITY,
            description = "A Bangalore startup founder approached you to audit their systems over two weekends for a cash payout!",
            iconName = "work",
            options = listOf(
                EventOption(
                    id = "accept_gig",
                    title = "Grind & take the project (+₹28,000)",
                    description = "Sacrifice weekend rest to build extra cash flow and connections.",
                    costRupees = -28000L, // Negative cost = income!
                    happinessDelta = -5,
                    healthDelta = -10,
                    careerExperienceDelta = 25,
                    xpReward = 75,
                    financialLesson = "Side hustles accelerate initial capital accumulation and diversify income streams."
                ),
                EventOption(
                    id = "subcontract",
                    title = "Team up with a junior buddy (+₹15,000)",
                    description = "Supervise the architecture while delegating coding tasks.",
                    costRupees = -15000L,
                    happinessDelta = 5,
                    healthDelta = 0,
                    careerExperienceDelta = 15,
                    xpReward = 80,
                    financialLesson = "Delegation and leverage allow you to earn without sacrificing health."
                ),
                EventOption(
                    id = "rest",
                    title = "Decline & focus on mental recharge",
                    description = "Enjoy restful weekends with family and hobbies.",
                    costRupees = 0L,
                    happinessDelta = 15,
                    healthDelta = 15,
                    careerExperienceDelta = 0,
                    xpReward = 20,
                    financialLesson = "Preventing burnout is crucial; health is the greatest wealth asset."
                )
            )
        ),
        LifeEvent(
            id = "medical_emergency",
            title = "Sudden Dental / Health Treatment",
            category = EventCategory.HEALTH,
            description = "Severe tooth root infection required immediate root canal and ceramic crown surgery.",
            iconName = "medical_services",
            options = listOf(
                EventOption(
                    id = "pay_cash",
                    title = "Top clinic specialist (₹18,000)",
                    description = "Pay out of pocket for premium painless laser procedure.",
                    costRupees = 18000L,
                    happinessDelta = 10,
                    healthDelta = 20,
                    careerExperienceDelta = 0,
                    xpReward = 40,
                    financialLesson = "This is why an emergency fund of 3-6 months expenses is critical for peace of mind."
                ),
                EventOption(
                    id = "budget_clinic",
                    title = "Government hospital / Dental college (₹4,000)",
                    description = "Wait in line for subsidized student supervised clinic treatment.",
                    costRupees = 4000L,
                    happinessDelta = -10,
                    healthDelta = 10,
                    careerExperienceDelta = 0,
                    xpReward = 30,
                    financialLesson = "Public infrastructure provides low-cost care when cash is constrained."
                )
            )
        ),
        LifeEvent(
            id = "market_bull_run",
            title = "Dalal Street Bullish Surge!",
            category = EventCategory.MARKET,
            description = "FII foreign inflows and strong GDP manufacturing figures pushed Indian markets into new all-time highs!",
            iconName = "trending_up",
            options = listOf(
                EventOption(
                    id = "rebalance",
                    title = "Rebalance portfolio and hold disciplined",
                    description = "Don't get greedy. Stick to your monthly SIP plan.",
                    costRupees = 0L,
                    happinessDelta = 15,
                    healthDelta = 0,
                    careerExperienceDelta = 0,
                    xpReward = 70,
                    financialLesson = "Disciplined investors avoid FOMO at market peaks and maintain target asset allocation."
                ),
                EventOption(
                    id = "lumpsum_fomo",
                    title = "Invest extra lumpsum ₹15,000 now",
                    description = "Ride the momentum with additional capital.",
                    costRupees = 15000L,
                    happinessDelta = 10,
                    healthDelta = 0,
                    careerExperienceDelta = 0,
                    xpReward = 35,
                    financialLesson = "Lump sum investing at all-time highs carries risk of short-term drawdown."
                )
            )
        ),
        LifeEvent(
            id = "rent_increase",
            title = "Landlord Announces Rent Hike",
            category = EventCategory.LIFESTYLE,
            description = "Your apartment society lease is up for renewal and the owner wants a 15% rent increase (+₹1,000/month).",
            iconName = "apartment",
            options = listOf(
                EventOption(
                    id = "negotiate",
                    title = "Negotiate 2-year lock-in (+₹500/mo)",
                    description = "Offer to sign a 2-year lockin for half the increase.",
                    costRupees = 500L,
                    happinessDelta = 5,
                    healthDelta = 0,
                    careerExperienceDelta = 5,
                    xpReward = 50,
                    financialLesson = "Negotiating fixed overhead costs can save tens of thousands of rupees over years."
                ),
                EventOption(
                    id = "accept_hike",
                    title = "Accept the hike to avoid moving hassle (+₹1,000/mo)",
                    description = "Pay the extra ₹1,000 to keep your convenient location.",
                    costRupees = 1000L,
                    happinessDelta = -5,
                    healthDelta = 0,
                    careerExperienceDelta = 0,
                    xpReward = 20,
                    financialLesson = "Convenience has a tangible monthly price tag. Factor it against your career salary."
                ),
                EventOption(
                    id = "move_out",
                    title = "Move to shared apartment further out (-₹1,500/mo, ₹6,000 moving cost)",
                    description = "Pay moving van ₹6,000 upfront but reduce monthly rent permanently.",
                    costRupees = 6000L,
                    happinessDelta = -10,
                    healthDelta = -5,
                    careerExperienceDelta = 0,
                    xpReward = 65,
                    financialLesson = "Downsizing housing costs is the fastest way to boost your monthly savings rate."
                )
            )
        ),
        LifeEvent(
            id = "annual_appraisal",
            title = "Annual Company Performance Appraisal",
            category = EventCategory.CAREER,
            description = "Your manager reviewed your quarterly milestones, stakeholder feedback and code deliveries.",
            iconName = "grade",
            options = listOf(
                EventOption(
                    id = "stellar_pitch",
                    title = "Present data-backed promotion case",
                    description = "Showcase key metrics and request a promotion.",
                    costRupees = 0L,
                    happinessDelta = 20,
                    healthDelta = 0,
                    careerExperienceDelta = 30,
                    xpReward = 90,
                    financialLesson = "Advocating for your market value directly compounds your primary earning engine."
                ),
                EventOption(
                    id = "upskill_course",
                    title = "Request company to sponsor AI certification",
                    description = "Exchange modest cash hike for advanced executive certification.",
                    costRupees = 0L,
                    happinessDelta = 10,
                    healthDelta = 0,
                    careerExperienceDelta = 40,
                    xpReward = 85,
                    financialLesson = "Investing in your human capital pays higher dividends than any financial instrument."
                )
            )
        )
    )
}
