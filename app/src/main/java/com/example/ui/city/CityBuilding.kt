package com.example.ui.city

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class BuildingType(
    val title: String,
    val subtitle: String,
    val primaryColor: Color,
    val accentColor: Color,
    val iconSymbol: String,
    val gridX: Float,
    val gridY: Float,
    val heightRatio: Float
) {
    HOME(
        title = "My Apartment",
        subtitle = "Living & Lifestyle",
        primaryColor = Color(0xFF3B82F6),
        accentColor = Color(0xFF93C5FD),
        iconSymbol = "🏡",
        gridX = 1f,
        gridY = 1f,
        heightRatio = 1.3f
    ),
    CAREER_OFFICE(
        title = "Career Tower",
        subtitle = "Jobs & Promotions",
        primaryColor = Color(0xFF6366F1),
        accentColor = Color(0xFFA5B4FC),
        iconSymbol = "💼",
        gridX = 3f,
        gridY = 1f,
        heightRatio = 2.0f
    ),
    BANK(
        title = "Imperial Bank",
        subtitle = "FDs, Loans & CIBIL",
        primaryColor = Color(0xFFF59E0B),
        accentColor = Color(0xFFFDE68A),
        iconSymbol = "🏛️",
        gridX = 1f,
        gridY = 3f,
        heightRatio = 1.6f
    ),
    STOCK_EXCHANGE(
        title = "Stock Exchange",
        subtitle = "Equities & Mutual Funds",
        primaryColor = Color(0xFF10B981),
        accentColor = Color(0xFF6EE7B7),
        iconSymbol = "📈",
        gridX = 3f,
        gridY = 3f,
        heightRatio = 1.8f
    ),
    MARKETPLACE(
        title = "City Mall",
        subtitle = "Vehicles & Shopping",
        primaryColor = Color(0xFFEC4899),
        accentColor = Color(0xFFFBCFE8),
        iconSymbol = "🛍️",
        gridX = 0f,
        gridY = 2f,
        heightRatio = 1.4f
    ),
    REAL_ESTATE(
        title = "Real Estate Hub",
        subtitle = "Properties & Rent",
        primaryColor = Color(0xFF14B8A6),
        accentColor = Color(0xFF99F6E4),
        iconSymbol = "🏢",
        gridX = 4f,
        gridY = 2f,
        heightRatio = 1.9f
    ),
    BUSINESS_DISTRICT(
        title = "Startup Hub",
        subtitle = "Found Companies",
        primaryColor = Color(0xFF8B5CF6),
        accentColor = Color(0xFFDDD6FE),
        iconSymbol = "🚀",
        gridX = 2f,
        gridY = 0f,
        heightRatio = 1.7f
    ),
    FINANCIAL_ACADEMY(
        title = "Money Academy",
        subtitle = "Learn & Earn XP",
        primaryColor = Color(0xFF0EA5E9),
        accentColor = Color(0xFFBAE6FD),
        iconSymbol = "🎓",
        gridX = 2f,
        gridY = 4f,
        heightRatio = 1.5f
    ),
    CHAI_STALL(
        title = "Chai Tapri",
        subtitle = "Street Tea & Gossip",
        primaryColor = Color(0xFFD97706),
        accentColor = Color(0xFFFDE68A),
        iconSymbol = "☕",
        gridX = 2f,
        gridY = 2f,
        heightRatio = 1.1f
    )
}
