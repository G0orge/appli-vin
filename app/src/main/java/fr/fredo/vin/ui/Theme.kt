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
        darkColorScheme(
            primary = Color(0xFFE48AA3), secondary = Or,
            primaryContainer = Color(0xFF5A1A2E), secondaryContainer = Color(0xFF3D3424),
        )
    } else {
        lightColorScheme(
            primary = Bordeaux, secondary = Or,
            primaryContainer = Color(0xFFF6E1E6), // rosé clair
            secondaryContainer = Color(0xFFF5ECD7), // crème dorée
        )
    }
    MaterialTheme(colorScheme = couleurs, content = contenu)
}

/** Fond alterné : une ligne sur deux en crème dorée, pour faciliter la lecture. */
@Composable
fun fondAlterne(index: Int): Color =
    if (index % 2 == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.secondaryContainer
