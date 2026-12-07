package fr.fredo.vin.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Bordeaux = Color(0xFF7B1E3A)
private val Or = Color(0xFFC9A44C)

@Composable
fun ThemeVin(contenu: @Composable () -> Unit) {
    val couleurs = if (isSystemInDarkTheme()) {
        darkColorScheme(primary = Color(0xFFE48AA3), secondary = Or)
    } else {
        lightColorScheme(primary = Bordeaux, secondary = Or)
    }
    MaterialTheme(colorScheme = couleurs, content = contenu)
}
