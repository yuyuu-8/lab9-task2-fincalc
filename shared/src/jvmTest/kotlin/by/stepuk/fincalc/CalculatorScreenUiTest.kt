package by.stepuk.fincalc

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import by.stepuk.fincalc.calc.Compounding
import by.stepuk.fincalc.calc.FinanceCalculator
import by.stepuk.fincalc.calc.ValidationError
import by.stepuk.fincalc.i18n.Language
import by.stepuk.fincalc.i18n.LocalStrings
import by.stepuk.fincalc.i18n.stringsFor
import by.stepuk.fincalc.presentation.CalcUiState
import by.stepuk.fincalc.ui.CalculatorScreenContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** UI-тесты (виджеты) экрана калькулятора. Выполняются на desktop (JVM). */
@OptIn(ExperimentalTestApi::class)
class CalculatorScreenUiTest {

    @Composable
    private fun Host(
        state: CalcUiState,
        onLanguageChange: (Language) -> Unit = {},
        onCalculate: () -> Unit = {},
    ) {
        MaterialTheme {
            CompositionLocalProvider(LocalStrings provides stringsFor(Language.RU)) {
                CalculatorScreenContent(
                    state = state,
                    history = emptyList(),
                    language = Language.RU,
                    onLanguageChange = onLanguageChange,
                    onAmountChange = {},
                    onRateChange = {},
                    onYearsChange = {},
                    onCompoundingChange = {},
                    onCalculate = onCalculate,
                    onSave = {},
                    onClearHistory = {},
                    platform = PlatformType.DESKTOP,
                )
            }
        }
    }

    @Test
    fun rendersTitleAndCalculateButton() = runComposeUiTest {
        setContent { Host(CalcUiState()) }
        onNodeWithText("Финансовый калькулятор").assertIsDisplayed()
        onNodeWithText("Рассчитать").assertIsDisplayed()
    }

    @Test
    fun calculateButtonTriggersCallback() = runComposeUiTest {
        var clicked = false
        setContent { Host(CalcUiState(), onCalculate = { clicked = true }) }
        onNodeWithText("Рассчитать").performClick()
        assertTrue(clicked)
    }

    @Test
    fun showsResultWhenPresent() = runComposeUiTest {
        val result = FinanceCalculator.compute(1000.0, 10.0, 5, Compounding.YEARLY)
        setContent { Host(CalcUiState(result = result)) }
        onNodeWithText("Итоговая сумма", substring = true).assertIsDisplayed()
        onNodeWithText("Прибыль", substring = true).assertIsDisplayed()
    }

    @Test
    fun showsValidationError() = runComposeUiTest {
        setContent { Host(CalcUiState(error = ValidationError.INVALID_AMOUNT)) }
        onNodeWithText("Введите корректную сумму").assertIsDisplayed()
    }

    @Test
    fun languageSwitchTriggersCallback() = runComposeUiTest {
        var selected: Language? = null
        setContent { Host(CalcUiState(), onLanguageChange = { selected = it }) }
        onNodeWithText("EN").performClick()
        assertEquals(Language.EN, selected)
    }
}
