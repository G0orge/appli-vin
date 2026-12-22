package fr.fredo.vin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import fr.fredo.vin.ui.EcranPrincipal
import fr.fredo.vin.ui.ThemeVin

class MainActivity : ComponentActivity() {
    private val viewModel: VinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Barre d'état transparente au-dessus de la barre claire (icônes sombres),
        // barre de navigation claire : jamais de noir, même en mode sombre.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        Rappels.programmer(this)
        setContent {
            ThemeVin { EcranPrincipal(viewModel) }
        }
    }
}
