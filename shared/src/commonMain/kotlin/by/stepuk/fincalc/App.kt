package by.stepuk.fincalc

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import by.stepuk.fincalc.i18n.Language
import by.stepuk.fincalc.i18n.LocalStrings
import by.stepuk.fincalc.i18n.stringsFor
import by.stepuk.fincalc.ui.CalculatorScreen

@Composable
@Preview
fun App() {
    var language by remember { mutableStateOf(Language.RU) }
    MaterialTheme {
        CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
            CalculatorScreen(
                language = language,
                onLanguageChange = { language = it },
            )
        }
    }
}
