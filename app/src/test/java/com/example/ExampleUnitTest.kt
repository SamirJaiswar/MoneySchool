package com.example

import com.example.engine.FinancialEngine
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testEmiCalculation() {
        // Loan of ₹1,00,000 at 12% annual interest for 12 months
        val emi = FinancialEngine.calculateMonthlyEmi(100000L, 12.0, 12)
        // Standard formula gives ~ ₹8,885
        assertTrue(emi in 8800L..8950L)
    }

    @Test
    fun testNetWorthCalculation() {
        val state = GameState(
            bankBalance = 50000L,
            loans = listOf(
                Loan(
                    id = "test_loan",
                    type = LoanType.PERSONAL,
                    originalPrincipal = 20000L,
                    remainingPrincipal = 20000L,
                    annualInterestRate = 12.0,
                    totalTenureMonths = 12,
                    remainingTenureMonths = 12,
                    monthlyEmi = 1777L
                )
            ),
            portfolio = listOf(
                AssetHolding(
                    assetId = "nifty_50",
                    symbol = "NIFTY50",
                    name = "Bharat 50 Index Fund",
                    units = 100.0,
                    avgBuyPrice = 200.0,
                    category = "MUTUAL_FUNDS"
                )
            )
        )
        val catalog = listOf(
            TradableAsset(
                id = "nifty_50",
                symbol = "NIFTY50",
                name = "Bharat 50 Index Fund",
                category = "MUTUAL_FUNDS",
                currentPrice = 250.0,
                previousPrice = 240.0,
                priceHistory = listOf(240.0, 250.0),
                riskLevel = "Moderate",
                description = "",
                expectedAnnualReturn = "12%"
            )
        )
        // Bank: 50,000 + Portfolio: 100 * 250 = 25,000 -> Total Assets = 75,000
        // Debt: 20,000 -> Net Worth = 55,000
        val netWorth = FinancialEngine.calculateNetWorth(state, catalog)
        assertEquals(55000L, netWorth)
    }

    @Test
    fun testMonthEndFinancialCycle() {
        val initial = GameState(
            bankBalance = 25000L,
            career = CareerState(monthlySalary = 30000L),
            expenses = MonthlyExpenses(rent = 6000L, groceries = 4000L, transportation = 2000L, utilities = 1500L, entertainment = 2500L, other = 2000L)
        )
        val catalog = DefaultMarketCatalog.createInitialCatalog()
        val (nextState, summary) = FinancialEngine.processMonthEnd(initial, catalog)

        // Starting: 25,000 + Salary: 30,000 - Living: 18,000 = Ending: 37,000
        assertEquals(37000L, nextState.bankBalance)
        assertEquals(2, nextState.player.month)
        assertEquals(30000L, summary.salaryIncome)
        assertEquals(18000L, summary.livingExpenses)
    }

    @Test
    fun testTutorialCatalogCompleteness() {
        val steps = TutorialCatalog.steps
        assertTrue(steps.size >= 12)
        steps.forEach { step ->
            assertFalse(step.title.isBlank())
            assertFalse(step.description.isBlank())
            assertTrue(step.mechanics.isNotEmpty())
            assertFalse(step.proTip.isBlank())
        }
    }
}
