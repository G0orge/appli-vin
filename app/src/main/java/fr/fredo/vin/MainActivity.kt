package fr.fredo.vin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import fr.fredo.vin.ui.EcranPrincipal
import fr.fredo.vin.ui.ThemeVin

class MainActivity : ComponentActivity() {
    private val viewModel: VinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ThemeVin { EcranPrincipal(viewModel) }
        }
    }
}
