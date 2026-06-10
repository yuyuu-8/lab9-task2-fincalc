package by.stepuk.fincalc.presentation

import androidx.lifecycle.ViewModel
import by.stepuk.fincalc.calc.CalcResult
import by.stepuk.fincalc.calc.Compounding
import by.stepuk.fincalc.calc.FinanceCalculator
import by.stepuk.fincalc.calc.ValidationError
import by.stepuk.fincalc.data.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Состояние экрана калькулятора. */
data class CalcUiState(
    val amountText: String = "1000",
    val ratePercent: Float = 10f,
    val years: Int = 5,
    val compounding: Compounding = Compounding.MONTHLY,
    val result: CalcResult? = null,
    val error: ValidationError? = null,
)

/**
 * ViewModel калькулятора. Вычисления синхронные (мгновенные), поэтому корутины
 * не используются; состояние публикуется через [StateFlow].
 */
class CalculatorViewModel(
    private val history: HistoryRepository = HistoryRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(CalcUiState())
    val state: StateFlow<CalcUiState> = _state.asStateFlow()

    private val _historyItems = MutableStateFlow(history.load())
    val historyItems: StateFlow<List<CalcResult>> = _historyItems.asStateFlow()

    fun setAmount(value: String) = _state.update { it.copy(amountText = value) }
    fun setRate(value: Float) = _state.update { it.copy(ratePercent = value) }
    fun setYears(value: Int) = _state.update { it.copy(years = value) }
    fun setCompounding(value: Compounding) = _state.update { it.copy(compounding = value) }

    fun calculate() {
        val s = _state.value
        val principal = s.amountText.replace(',', '.').trim().toDoubleOrNull()
        val error: ValidationError? = FinanceCalculator.validate(principal, s.ratePercent.toDouble(), s.years)
        if (error != null) {
            println("FinCalc: ошибка валидации — $error")
            _state.update { it.copy(error = error, result = null) }
            return
        }
        val result = FinanceCalculator.compute(principal!!, s.ratePercent.toDouble(), s.years, s.compounding)
        _state.update { it.copy(result = result, error = null) }
    }

    fun saveToHistory() {
        val result = _state.value.result ?: return
        history.add(result)
        _historyItems.value = history.load()
    }

    fun clearHistory() {
        history.clear()
        _historyItems.value = emptyList()
    }
}
