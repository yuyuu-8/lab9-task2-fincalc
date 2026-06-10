package by.stepuk.fincalc.calc

import kotlinx.serialization.Serializable

/** Результат расчёта сложного процента. */
@Serializable
data class CalcResult(
    val principal: Double,
    val ratePercent: Double,
    val years: Int,
    val compounding: Compounding,
    val finalAmount: Double,
    val profit: Double,
    /** Баланс на конец каждого года: индекс 0 — старт, индекс years — итог. */
    val yearlyBalances: List<Double>,
)

/** Виды ошибок валидации ввода (локализуются в UI). */
enum class ValidationError {
    INVALID_AMOUNT,
    AMOUNT_NOT_POSITIVE,
    RATE_RANGE,
    YEARS_RANGE,
}
