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

/** Fond d'une ligne de la cave selon le type de vin (rouge, blanc, rosé, bulles, liquoreux). */
@Composable
fun fondCouleurVin(couleur: fr.fredo.vin.core.Couleur?): Color {
    val sombre = isSystemInDarkTheme()
    return when (couleur) {
        fr.fredo.vin.core.Couleur.ROUGE -> if (sombre) Color(0xFF4A1A26) else Color(0xFFEBC9D0) // bordeaux clair
        fr.fredo.vin.core.Couleur.BLANC -> if (sombre) Color(0xFF4A4320) else Color(0xFFFBF1C2) // jaune paille
        fr.fredo.vin.core.Couleur.ROSE -> if (sombre) Color(0xFF4D2A35) else Color(0xFFFDE3EC) // rose pâle
        fr.fredo.vin.core.Couleur.EFFERVESCENT -> if (sombre) Color(0xFF263C45) else Color(0xFFDCEBF1) // bleu « bulles »
        fr.fredo.vin.core.Couleur.LIQUOREUX -> if (sombre) Color(0xFF4D3418) else Color(0xFFF6D9AE) // ambre
        null -> MaterialTheme.colorScheme.surfaceVariant
    }
}
