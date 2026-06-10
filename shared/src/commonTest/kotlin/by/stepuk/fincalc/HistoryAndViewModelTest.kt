package by.stepuk.fincalc

import by.stepuk.fincalc.calc.Compounding
import by.stepuk.fincalc.calc.FinanceCalculator
import by.stepuk.fincalc.calc.ValidationError
import by.stepuk.fincalc.data.HistoryRepository
import by.stepuk.fincalc.presentation.CalculatorViewModel
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Интеграционные тесты: сохранение истории + ViewModel. */
class HistoryAndViewModelTest {

    private fun sample(principal: Double) =
        FinanceCalculator.compute(principal, 10.0, 3, Compounding.YEARLY)

    @Test
    fun addThenLoad() {
        val repo = HistoryRepository(MapSettings())
        assertTrue(repo.load().isEmpty())
        repo.add(sample(1000.0))
        val list = repo.load()
        assertEquals(1, list.size)
        assertEquals(1000.0, list[0].principal, 1e-6)
    }

    @Test
    fun keepsNewestFirstAndCapsAtTen() {
        val repo = HistoryRepository(MapSettings())
        repeat(12) { repo.add(sample((it + 1) * 100.0)) }
        val list = repo.load()
        assertEquals(10, list.size)               // ограничение размера
        assertEquals(1200.0, list.first().principal, 1e-6) // самый новый сверху
    }

    @Test
    fun clearRemovesHistory() {
        val repo = HistoryRepository(MapSettings())
        repo.add(sample(500.0))
        repo.clear()
        assertTrue(repo.load().isEmpty())
    }

    @Test
    fun viewModelCalculatesAndSaves() {
        val vm = CalculatorViewModel(HistoryRepository(MapSettings()))
        vm.setAmount("2000")
        vm.setRate(10f)
        vm.setYears(2)
        vm.setCompounding(Compounding.YEARLY)
        vm.calculate()

        assertNotNull(vm.state.value.result)
        assertEquals(2420.0, vm.state.value.result!!.finalAmount, 0.01) // 2000 * 1.1^2

        vm.saveToHistory()
        assertEquals(1, vm.historyItems.value.size)
    }

    @Test
    fun viewModelReportsValidationError() {
        val vm = CalculatorViewModel(HistoryRepository(MapSettings()))
        vm.setAmount("abc")
        vm.calculate()
        assertEquals(ValidationError.INVALID_AMOUNT, vm.state.value.error)
        assertNull(vm.state.value.result)
    }
}
