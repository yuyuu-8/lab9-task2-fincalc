package by.stepuk.fincalc.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import by.stepuk.fincalc.PlatformType
import by.stepuk.fincalc.calc.CalcResult
import by.stepuk.fincalc.calc.Compounding
import by.stepuk.fincalc.calc.formatMoney
import by.stepuk.fincalc.i18n.Language
import by.stepuk.fincalc.i18n.LocalStrings
import by.stepuk.fincalc.platformType
import by.stepuk.fincalc.presentation.CalcUiState
import by.stepuk.fincalc.presentation.CalculatorViewModel
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    language: Language,
    onLanguageChange: (Language) -> Unit,
    viewModel: CalculatorViewModel = viewModel { CalculatorViewModel() },
) {
    val state by viewModel.state.collectAsState()
    val history by viewModel.historyItems.collectAsState()
    CalculatorScreenContent(
        state = state,
        history = history,
        language = language,
        onLanguageChange = onLanguageChange,
        onAmountChange = viewModel::setAmount,
        onRateChange = viewModel::setRate,
        onYearsChange = viewModel::setYears,
        onCompoundingChange = viewModel::setCompounding,
        onCalculate = viewModel::calculate,
        onSave = viewModel::saveToHistory,
        onClearHistory = viewModel::clearHistory,
    )
}

/** Stateless-версия для детерминированных UI-тестов. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalculatorScreenContent(
    state: CalcUiState,
    history: List<CalcResult>,
    language: Language,
    onLanguageChange: (Language) -> Unit,
    onAmountChange: (String) -> Unit,
    onRateChange: (Float) -> Unit,
    onYearsChange: (Int) -> Unit,
    onCompoundingChange: (Compounding) -> Unit,
    onCalculate: () -> Unit,
    onSave: () -> Unit,
    onClearHistory: () -> Unit,
    platform: PlatformType = platformType(),
) {
    val s = LocalStrings.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().safeContentPadding().padding(16.dp)
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(s.appTitle, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                LanguageBar(language, onLanguageChange)
            }
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.amountText,
                onValueChange = onAmountChange,
                label = { Text(s.initialAmount) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))

            RateControl(state.ratePercent, platform, onRateChange)
            Spacer(Modifier.height(12.dp))
            YearsControl(state.years, platform, onYearsChange)
            Spacer(Modifier.height(12.dp))

            Text(s.compounding, style = MaterialTheme.typography.labelLarge)
            CompoundingSelector(state.compounding, onCompoundingChange)
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onCalculate) { Text(s.calculate) }
                OutlinedButton(onClick = onSave, enabled = state.result != null) { Text(s.save) }
            }

            state.error?.let { err ->
                Spacer(Modifier.height(12.dp))
                Text(
                    s.error(err),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            AnimatedVisibility(visible = state.result != null) {
                state.result?.let { ResultSection(it, platform) }
            }

            Spacer(Modifier.height(24.dp))
            HistorySection(history, onClearHistory)
        }
    }
}

@Composable
private fun LanguageBar(current: Language, onSelect: (Language) -> Unit) {
    val pad = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Language.entries.forEach { lang ->
            if (lang == current) {
                Button(onClick = { onSelect(lang) }, contentPadding = pad) { Text(lang.label) }
            } else {
                OutlinedButton(onClick = { onSelect(lang) }, contentPadding = pad) { Text(lang.label) }
            }
        }
    }
}

@Composable
private fun RateControl(value: Float, platform: PlatformType, onValue: (Float) -> Unit) {
    val s = LocalStrings.current
    Column {
        Text("${s.annualRate}: ${formatRate(value)}", style = MaterialTheme.typography.labelLarge)
        if (platform == PlatformType.ANDROID || platform == PlatformType.WEB) {
            Slider(value = value, onValueChange = onValue, valueRange = 0f..100f)
        } else {
            Stepper(value, 0f..100f, step = 0.5f, onValue = onValue) { formatRate(it) }
        }
    }
}

@Composable
private fun YearsControl(value: Int, platform: PlatformType, onValue: (Int) -> Unit) {
    val s = LocalStrings.current
    Column {
        Text("${s.term}: ${s.termYears(value)}", style = MaterialTheme.typography.labelLarge)
        if (platform == PlatformType.ANDROID || platform == PlatformType.WEB) {
            Slider(
                value = value.toFloat(),
                onValueChange = { onValue(it.roundToInt().coerceIn(1, 50)) },
                valueRange = 1f..50f,
            )
        } else {
            Stepper(value.toFloat(), 1f..50f, step = 1f, onValue = { onValue(it.roundToInt()) }) {
                it.roundToInt().toString()
            }
        }
    }
}

@Composable
private fun Stepper(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    onValue: (Float) -> Unit,
    format: (Float) -> String,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onValue((value - step).coerceIn(range.start, range.endInclusive)) }) { Text("−") }
        Text(format(value), modifier = Modifier.widthIn(min = 64.dp), style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = { onValue((value + step).coerceIn(range.start, range.endInclusive)) }) { Text("+") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompoundingSelector(selected: Compounding, onSelect: (Compounding) -> Unit) {
    val s = LocalStrings.current
    val options = listOf(
        Compounding.MONTHLY to s.monthly,
        Compounding.QUARTERLY to s.quarterly,
        Compounding.YEARLY to s.yearly,
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (compounding, label) ->
            SegmentedButton(
                selected = compounding == selected,
                onClick = { onSelect(compounding) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
            ) { Text(label, maxLines = 1) }
        }
    }
}

@Composable
private fun ResultSection(result: CalcResult, platform: PlatformType) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(16.dp))
        val shape = RoundedCornerShape(if (platform == PlatformType.DESKTOP) 8.dp else 18.dp)
        val styled = when (platform) {
            PlatformType.ANDROID -> Modifier.shadow(6.dp, shape)
            PlatformType.DESKTOP -> Modifier.border(1.dp, MaterialTheme.colorScheme.outline, shape)
            else -> Modifier
        }
        Box(
            Modifier.fillMaxWidth().then(styled).clip(shape)
                .background(MaterialTheme.colorScheme.primaryContainer).padding(20.dp)
        ) {
            Column {
                Text("${s.finalAmount}: ${formatMoney(result.finalAmount)}", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${s.profit}: ${formatMoney(result.profit)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(s.growthChart, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        CapitalChart(result.yearlyBalances, platform)
    }
}

@Composable
private fun HistorySection(history: List<CalcResult>, onClear: () -> Unit) {
    val s = LocalStrings.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(s.history, style = MaterialTheme.typography.titleMedium)
        if (history.isNotEmpty()) TextButton(onClick = onClear) { Text(s.clearHistory) }
    }
    Spacer(Modifier.height(8.dp))
    if (history.isEmpty()) {
        Text(
            s.noHistory,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        history.forEach { r ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("${formatMoney(r.principal)} → ${formatMoney(r.finalAmount)}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${r.ratePercent}% · ${r.years} · ${r.compounding.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatRate(value: Float): String {
    val rounded = (value * 10f).roundToInt() / 10.0
    return "$rounded%"
}
