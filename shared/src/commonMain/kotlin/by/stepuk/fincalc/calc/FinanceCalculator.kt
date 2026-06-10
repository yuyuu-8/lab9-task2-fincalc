package by.stepuk.fincalc.calc

import kotlin.math.pow

/** Чистая логика финансового калькулятора (сложный процент). */
object FinanceCalculator {

    const val MAX_RATE = 100.0
    const val MAX_YEARS = 50

    /** Проверка ввода. Возвращает ошибку или null, если данные корректны. */
    fun validate(principal: Double?, ratePercent: Double, years: Int): ValidationError? = when {
        principal == null || principal.isNaN() -> ValidationError.INVALID_AMOUNT
        principal <= 0.0 -> ValidationError.AMOUNT_NOT_POSITIVE
        ratePercent < 0.0 || ratePercent > MAX_RATE -> ValidationError.RATE_RANGE
        years <= 0 || years > MAX_YEARS -> ValidationError.YEARS_RANGE
        else -> null
    }

    /**
     * Расчёт по формуле сложного процента: A = P · (1 + r/n)^(n·t),
     * где r — годовая ставка (доля), n — число капитализаций в год, t — годы.
     */
    fun compute(principal: Double, ratePercent: Double, years: Int, compounding: Compounding): CalcResult {
        val n = compounding.periodsPerYear
        val r = ratePercent / 100.0
        val balances = (0..years).map { year ->
            principal * (1.0 + r / n).pow((n * year).toDouble())
        }
        val finalAmount = balances.last()
        return CalcResult(
            principal = principal,
            ratePercent = ratePercent,
            years = years,
            compounding = compounding,
            finalAmount = finalAmount,
            profit = finalAmount - principal,
            yearlyBalances = balances,
        )
    }
}
