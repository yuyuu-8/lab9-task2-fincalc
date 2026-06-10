package by.stepuk.fincalc

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "FinCalculator",
    ) {
        App()
    }
}