package com.example.model

enum class MarketTrend(val displayName: String, val description: String) {
    BULL("Bull Market", "Markets are soaring with high economic optimism (+4% to +12%)"),
    BEAR("Bear Market", "Corrections and market pullbacks offer value buying (-3% to -10%)"),
    VOLATILE("High Volatility", "Sharp swings driven by global macro factors (-6% to +8%)"),
    STEADY("Steady Growth", "Consistent compounding with normal index growth (+1% to +3%)")
}

data class TradableAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val category: String, // "STOCKS", "MUTUAL_FUNDS", "ETF", "GOLD"
    val currentPrice: Double,
    val previousPrice: Double,
    val priceHistory: List<Double>,
    val riskLevel: String, // "Low", "Moderate", "High", "Very High"
    val dividendYieldPercent: Double = 0.0,
    val description: String,
    val expectedAnnualReturn: String
) {
    val monthlyPercentChange: Double
        get() = if (previousPrice > 0.0) ((currentPrice - previousPrice) / previousPrice) * 100.0 else 0.0
}

object DefaultMarketCatalog {
    fun createInitialCatalog(): List<TradableAsset> = listOf(
        TradableAsset(
            id = "nifty_50",
            symbol = "NIFTY50",
            name = "Bharat 50 Index Fund",
            category = "MUTUAL_FUNDS",
            currentPrice = 245.0,
            previousPrice = 242.0,
            priceHistory = listOf(220.0, 225.0, 230.0, 238.0, 242.0, 245.0),
            riskLevel = "Moderate",
            dividendYieldPercent = 1.2,
            description = "Tracks the top 50 blue-chip companies in India. Ideal core for long term wealth creation.",
            expectedAnnualReturn = "12% - 14% p.a."
        ),
        TradableAsset(
            id = "tata_tech",
            symbol = "TATATECH",
            name = "Tata Engineering & Tech",
            category = "STOCKS",
            currentPrice = 1120.0,
            previousPrice = 1090.0,
            priceHistory = listOf(950.0, 990.0, 1030.0, 1070.0, 1090.0, 1120.0),
            riskLevel = "High",
            dividendYieldPercent = 1.8,
            description = "Leader in digital engineering and electric mobility embedded software.",
            expectedAnnualReturn = "15% - 18% p.a."
        ),
        TradableAsset(
            id = "hdfc_fin",
            symbol = "HDFCBANK",
            name = "HDFC Banking Corp",
            category = "STOCKS",
            currentPrice = 1680.0,
            previousPrice = 1675.0,
            priceHistory = listOf(1580.0, 1600.0, 1630.0, 1660.0, 1675.0, 1680.0),
            riskLevel = "Moderate",
            dividendYieldPercent = 1.4,
            description = "India's premier private banking institution with low NPA and steady loan growth.",
            expectedAnnualReturn = "12% - 15% p.a."
        ),
        TradableAsset(
            id = "infy_cloud",
            symbol = "INFYCLOUD",
            name = "Infosys AI Cloud",
            category = "STOCKS",
            currentPrice = 1840.0,
            previousPrice = 1860.0,
            priceHistory = listOf(1720.0, 1750.0, 1800.0, 1820.0, 1860.0, 1840.0),
            riskLevel = "Moderate",
            dividendYieldPercent = 2.4,
            description = "Global IT consultancy consulting tier-1 enterprises on cloud transformation & AI.",
            expectedAnnualReturn = "13% - 16% p.a."
        ),
        TradableAsset(
            id = "parag_flexi",
            symbol = "PPFAS_FLEXI",
            name = "Parag Parikh Flexi Cap",
            category = "MUTUAL_FUNDS",
            currentPrice = 78.5,
            previousPrice = 77.2,
            priceHistory = listOf(68.0, 71.0, 73.5, 75.0, 77.2, 78.5),
            riskLevel = "Moderate",
            dividendYieldPercent = 0.8,
            description = "Diversified equity fund investing in Indian large caps and select global leaders.",
            expectedAnnualReturn = "14% - 16% p.a."
        ),
        TradableAsset(
            id = "small_cap_alpha",
            symbol = "NIPPON_SML",
            name = "Emerging Small Cap Discovery",
            category = "MUTUAL_FUNDS",
            currentPrice = 135.0,
            previousPrice = 129.0,
            priceHistory = listOf(105.0, 112.0, 118.0, 124.0, 129.0, 135.0),
            riskLevel = "Very High",
            dividendYieldPercent = 0.5,
            description = "High alpha small-cap fund. High returns potential with steeper volatility dips.",
            expectedAnnualReturn = "16% - 22% p.a."
        ),
        TradableAsset(
            id = "gold_beas",
            symbol = "GOLDBEES",
            name = "Digital Gold ETF (SGB Sim)",
            category = "GOLD",
            currentPrice = 72.0,
            previousPrice = 71.5,
            priceHistory = listOf(65.0, 66.5, 68.0, 69.5, 71.5, 72.0),
            riskLevel = "Low",
            dividendYieldPercent = 2.5,
            description = "Simulates 24k physical gold backed asset. Perfect hedge against inflation and rupee depreciation.",
            expectedAnnualReturn = "8% - 10% p.a."
        ),
        TradableAsset(
            id = "zomato_growth",
            symbol = "QUICKFOOD",
            name = "QuickDeliver & Commerce Ltd",
            category = "STOCKS",
            currentPrice = 260.0,
            previousPrice = 245.0,
            priceHistory = listOf(180.0, 195.0, 215.0, 230.0, 245.0, 260.0),
            riskLevel = "Very High",
            dividendYieldPercent = 0.0,
            description = "Hypergrowth food tech and 10-minute grocery platform expanding across Tier-2 cities.",
            expectedAnnualReturn = "18% - 25% p.a."
        )
    )
}
