package by.stepuk.fincalc.data

import by.stepuk.fincalc.calc.CalcResult
import com.russhwolf.settings.Settings
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Хранилище истории расчётов. Сохраняет последние результаты в key-value
 * хранилище платформы (multiplatform-settings) в виде JSON.
 */
class HistoryRepository(private val settings: Settings = Settings()) {

    private val json = Json { ignoreUnknownKeys = true }

    fun load(): List<CalcResult> =
        settings.getStringOrNull(KEY)
            ?.let { runCatching { json.decodeFromString<List<CalcResult>>(it) }.getOrNull() }
            ?: emptyList()

    fun add(result: CalcResult) {
        val updated = (listOf(result) + load()).take(MAX_ITEMS)
        settings.putString(KEY, json.encodeToString(updated))
    }

    fun clear() = settings.remove(KEY)

    companion object {
        private const val KEY = "calc_history"
        private const val MAX_ITEMS = 10
    }
}
