package by.stepuk.fincalc.calc

import kotlinx.serialization.Serializable

/** Периодичность капитализации процентов. */
@Serializable
enum class Compounding(val periodsPerYear: Int) {
    MONTHLY(12),
    QUARTERLY(4),
    YEARLY(1),
}
