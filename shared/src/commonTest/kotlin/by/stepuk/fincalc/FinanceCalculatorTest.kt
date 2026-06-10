package by.stepuk.fincalc

import by.stepuk.fincalc.calc.Compounding
import by.stepuk.fincalc.calc.FinanceCalculator
import by.stepuk.fincalc.calc.ValidationError
import by.stepuk.fincalc.calc.formatMoney
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Модульные тесты расчётов и валидации. */
class FinanceCalculatorTest {

    @Test
    fun monthlyCompounding() {
        val r = FinanceCalculator.compute(1000.0, 12.0, 1, Compounding.MONTHLY)
        // 1000 * (1 + 0.12/12)^12 = 1000 * 1.01^12 ≈ 1126.825
        assertEquals(1126.825, r.finalAmount, 0.01)
        assertEquals(126.825, r.profit, 0.01)
        assertEquals(2, r.yearlyBalances.size) // годы 0..1
    }

    @Test
    fun yearlyCompounding() {
        val r = FinanceCalculator.compute(1000.0, 10.0, 2, Compounding.YEARLY)
        assertEquals(1210.0, r.finalAmount, 1e-6) // 1000 * 1.1^2
        assertEquals(3, r.yearlyBalances.size)
        assertEquals(1000.0, r.yearlyBalances.first(), 1e-6)
        assertEquals(1210.0, r.yearlyBalances.last(), 1e-6)
    }

    @Test
    fun quarterlyCompounding() {
        val r = FinanceCalculator.compute(1000.0, 8.0, 1, Compounding.QUARTERLY)
        assertEquals(1082.432, r.finalAmount, 0.01) // 1000 * 1.02^4
    }

    @Test
    fun validationDetectsErrors() {
        assertEquals(ValidationError.INVALID_AMOUNT, FinanceCalculator.validate(null, 10.0, 5))
        assertEquals(ValidationError.AMOUNT_NOT_POSITIVE, FinanceCalculator.validate(0.0, 10.0, 5))
        assertEquals(ValidationError.RATE_RANGE, FinanceCalculator.validate(100.0, 150.0, 5))
        assertEquals(ValidationError.YEARS_RANGE, FinanceCalculator.validate(100.0, 10.0, 0))
        assertNull(FinanceCalculator.validate(100.0, 10.0, 5))
    }

    @Test
    fun formatsMoneyWithGroupingAndCents() {
        assertEquals("1 234.50", formatMoney(1234.5))
        assertEquals("0.00", formatMoney(0.0))
        assertEquals("1 000 000.00", formatMoney(1_000_000.0))
    }
}
