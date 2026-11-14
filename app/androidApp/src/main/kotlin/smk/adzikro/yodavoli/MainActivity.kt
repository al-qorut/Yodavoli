package smk.adzikro.yodavoli

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.koin.android.ext.koin.androidContext
import smk.adzikro.yodavoli.core.auth.TokenStorage
import smk.adzikro.yodavoli.shared.di.initKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        TokenStorage.init(applicationContext)

        try {
            initKoin {
                androidContext(applicationContext)
            }
        } catch (_: Exception) {
            // Already started if configuration changes/recreation
        }

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
