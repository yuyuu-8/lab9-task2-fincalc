package by.stepuk.fincalc.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import by.stepuk.fincalc.calc.ValidationError

/** Поддерживаемые языки интерфейса. */
enum class Language(val code: String, val label: String) {
    RU("ru", "RU"),
    EN("en", "EN"),
    BE("be", "BE"),
}

/** Набор строк интерфейса для одного языка. */
data class Strings(
    val appTitle: String,
    val initialAmount: String,
    val annualRate: String,
    val term: String,
    val termYears: (Int) -> String,
    val compounding: String,
    val monthly: String,
    val quarterly: String,
    val yearly: String,
    val calculate: String,
    val save: String,
    val finalAmount: String,
    val profit: String,
    val growthChart: String,
    val history: String,
    val clearHistory: String,
    val noHistory: String,
    val errInvalidAmount: String,
    val errAmountPositive: String,
    val errRateRange: String,
    val errYearsRange: String,
) {
    fun error(e: ValidationError): String = when (e) {
        ValidationError.INVALID_AMOUNT -> errInvalidAmount
        ValidationError.AMOUNT_NOT_POSITIVE -> errAmountPositive
        ValidationError.RATE_RANGE -> errRateRange
        ValidationError.YEARS_RANGE -> errYearsRange
    }
}

private val ru = Strings(
    appTitle = "Финансовый калькулятор",
    initialAmount = "Начальная сумма",
    annualRate = "Годовая ставка, %",
    term = "Срок",
    termYears = { y -> "$y лет" },
    compounding = "Капитализация",
    monthly = "Ежемесячно",
    quarterly = "Ежеквартально",
    yearly = "Ежегодно",
    calculate = "Рассчитать",
    save = "Сохранить",
    finalAmount = "Итоговая сумма",
    profit = "Прибыль",
    growthChart = "Рост капитала",
    history = "История",
    clearHistory = "Очистить",
    noHistory = "Нет сохранённых расчётов",
    errInvalidAmount = "Введите корректную сумму",
    errAmountPositive = "Сумма должна быть больше 0",
    errRateRange = "Ставка вне диапазона 0–100%",
    errYearsRange = "Срок вне диапазона 1–50 лет",
)

private val en = Strings(
    appTitle = "Financial calculator",
    initialAmount = "Initial amount",
    annualRate = "Annual rate, %",
    term = "Term",
    termYears = { y -> "$y years" },
    compounding = "Compounding",
    monthly = "Monthly",
    quarterly = "Quarterly",
    yearly = "Yearly",
    calculate = "Calculate",
    save = "Save",
    finalAmount = "Final amount",
    profit = "Profit",
    growthChart = "Capital growth",
    history = "History",
    clearHistory = "Clear",
    noHistory = "No saved calculations",
    errInvalidAmount = "Enter a valid amount",
    errAmountPositive = "Amount must be greater than 0",
    errRateRange = "Rate is out of range 0–100%",
    errYearsRange = "Term is out of range 1–50 years",
)

private val be = Strings(
    appTitle = "Фінансавы калькулятар",
    initialAmount = "Пачатковая сума",
    annualRate = "Гадавая стаўка, %",
    term = "Тэрмін",
    termYears = { y -> "$y гадоў" },
    compounding = "Капіталізацыя",
    monthly = "Штомесяц",
    quarterly = "Штоквартал",
    yearly = "Штогод",
    calculate = "Разлічыць",
    save = "Захаваць",
    finalAmount = "Выніковая сума",
    profit = "Прыбытак",
    growthChart = "Рост капіталу",
    history = "Гісторыя",
    clearHistory = "Ачысціць",
    noHistory = "Няма захаваных разлікаў",
    errInvalidAmount = "Увядзіце карэктную суму",
    errAmountPositive = "Сума павінна быць больш за 0",
    errRateRange = "Стаўка па-за дыяпазонам 0–100%",
    errYearsRange = "Тэрмін па-за дыяпазонам 1–50 гадоў",
)

fun stringsFor(language: Language): Strings = when (language) {
    Language.RU -> ru
    Language.EN -> en
    Language.BE -> be
}

/** Текущие строки интерфейса, предоставляются через CompositionLocalProvider. */
val LocalStrings = staticCompositionLocalOf { ru }
