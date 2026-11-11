package smk.adzikro.yodavoli

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import smk.adzikro.yodavoli.shared.di.initKoin

fun main() {
    try {
        initKoin()
    } catch (_: Exception) {}

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Yodavoli",
        ) {
            App()
        }
    }
}
