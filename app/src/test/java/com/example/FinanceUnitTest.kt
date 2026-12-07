package com.example

import com.example.data.model.CalculatorEngine
import com.example.data.model.FinancialPlan
import com.example.data.model.MoneyTransaction
import com.example.data.model.ThaiDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceUnitTest {

    @Test
    fun calculator_evaluatesPrecedenceAndDecimals() {
        assertEquals(14.0, CalculatorEngine.evaluate("2+3*4")!!, 0.001)
        assertEquals(12.5, CalculatorEngine.evaluate("25/2")!!, 0.001)
        assertEquals(50.0, CalculatorEngine.evaluate("50+")!!, 0.001)
        assertNull(CalculatorEngine.evaluate("10/0"))
    }

    @Test
    fun calculator_formatEvaluated_neverUsesScientificNotation() {
        val formatted = CalculatorEngine.formatEvaluated(10_000_000.5)
        assertFalse(formatted.contains("E", ignoreCase = true))
        assertEquals("10000000.5", formatted)
        assertEquals(10_000_500.5, CalculatorEngine.evaluate("$formatted+500")!!, 0.001)
    }

    @Test
    fun calculator_appendInput_handlesLeadingZeroAndOperators() {
        var expr = "0"
        expr = CalculatorEngine.appendInput(expr, "5")
        assertEquals("5", expr)
        expr = CalculatorEngine.appendInput(expr, "+")
        expr = CalculatorEngine.appendInput(expr, "-")
        assertEquals("5-", expr)
        expr = CalculatorEngine.appendInput(expr, "0")
        expr = CalculatorEngine.appendInput(expr, "3")
        assertEquals("5-3", expr)
    }

    @Test
    fun thaiDateUtils_formatsBuddhistYearCorrectly() {
        assertEquals("7 ธันวาคม 2569", ThaiDateUtils.formatFullThaiDate("2026-12-07"))
        assertEquals("7 ธ.ค. 2569", ThaiDateUtils.formatShortThaiDate("2026-12-07"))
        assertEquals("ธันวาคม 2569", ThaiDateUtils.monthYearThai(2026, 11))
        assertEquals("1,250", ThaiDateUtils.formatCurrency(1250.0))
        assertEquals("1,250.50", ThaiDateUtils.formatCurrency(1250.5))
    }

    @Test
    fun firestorePayloads_excludeDocumentIdAndIncludeUserId() {
        val txPayload = MoneyTransaction.createPayload(
            userId = "uid_alice",
            type = MoneyTransaction.TYPE_INCOME,
            category = "เงินเดือน",
            note = "โบนัส",
            amount = 5000.0,
            dateStr = "2026-12-07",
        )
        assertFalse(txPayload.containsKey("id"))
        assertEquals("uid_alice", txPayload["userId"])
        assertEquals("income", txPayload["type"])

        val planPayload = FinancialPlan.createPayload(
            userId = "uid_alice",
            dateStr = "2026-12-15",
            title = "ออมเงิน",
            amount = 1500.0,
        )
        assertFalse(planPayload.containsKey("id"))
        assertEquals("uid_alice", planPayload["userId"])
        assertTrue(planPayload["completed"] == false)
    }
}
