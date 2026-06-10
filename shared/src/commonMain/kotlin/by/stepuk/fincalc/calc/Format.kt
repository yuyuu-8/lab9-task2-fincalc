package by.stepuk.fincalc.calc

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Форматирование денежной суммы с двумя знаками после запятой и разделением
 * тысяч пробелом. Реализовано вручную, т.к. `String.format` недоступен в common.
 */
fun formatMoney(value: Double): String {
    val cents = (abs(value) * 100.0).roundToLong()
    val intPart = cents / 100
    val frac = (cents % 100).toString().padStart(2, '0')
    val grouped = intPart.toString()
        .reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
    val sign = if (value < 0) "-" else ""
    return "$sign$grouped.$frac"
}
