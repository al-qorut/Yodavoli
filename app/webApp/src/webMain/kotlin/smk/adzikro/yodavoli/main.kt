package smk.adzikro.yodavoli

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import smk.adzikro.yodavoli.shared.di.initKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    try {
        initKoin()
    } catch (_: Exception) {}
    ComposeViewport {
        App()
    }
}