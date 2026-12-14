package fr.fredo.vin.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.StatutGarde

val Bordeaux = Color(0xFF7B1E3A)
val Or = Color(0xFFD4A84B)
val Creme = Color(0xFFF7F4F1)
/** Encre presque noire : barre du haut, boutons principaux, puces sélectionnées (look moderne). */
val Encre = Color(0xFF1F1A1C)

/** Dégradé sombre (encre vers aubergine) des cartes vedettes. */
val DegradeVin = Brush.linearGradient(listOf(Encre, Color(0xFF4A2335)))

/**
 * Thème toujours clair (crème, bordeaux, or), même si le téléphone est en mode sombre :
 * plus de fond noir.
 */
@Composable
fun ThemeVin(contenu: @Composable () -> Unit) {
    val couleurs = lightColorScheme(
        primary = Encre,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF4E8EC),
        onPrimaryContainer = Encre,
        secondary = Color(0xFFA77A1F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFBEFD3),
        onSecondaryContainer = Color(0xFF4A3508),
        tertiary = Color(0xFF3E7C6B),
        background = Creme,
        onBackground = Color(0xFF2B1A1F),
        surface = Creme,
        onSurface = Color(0xFF2B1A1F),
        surfaceVariant = Color(0xFFF4E6E0),
        onSurfaceVariant = Color(0xFF6B5359),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFFFBF7),
        surfaceContainer = Color(0xFFFDF1EA),
        surfaceContainerHigh = Color(0xFFFAEAE3),
        surfaceContainerHighest = Color(0xFFF6E3DC),
        outline = Color(0xFFB59AA1),
        outlineVariant = Color(0xFFE6D3D0),
    )
    val base = Typography()
    val typo = base.copy(
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Bold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
    val formes = Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )
    MaterialTheme(colorScheme = couleurs, typography = typo, shapes = formes, content = contenu)
}

/** Fond alterné : une ligne sur deux en crème dorée, pour faciliter la lecture. */
@Composable
fun fondAlterne(index: Int): Color =
    if (index % 2 == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.secondaryContainer

/** Fond pastel d'une carte selon le type de vin (rouge, blanc, rosé, bulles, liquoreux). */
fun fondCouleurVin(couleur: Couleur?): Color = when (couleur) {
    Couleur.ROUGE -> Color(0xFFF7DCE2) // bordeaux très clair
    Couleur.BLANC -> Color(0xFFFCF4D2) // jaune paille
    Couleur.ROSE -> Color(0xFFFFE8F0) // rose pâle
    Couleur.EFFERVESCENT -> Color(0xFFE2F0F5) // bleu « bulles »
    Couleur.LIQUOREUX -> Color(0xFFFBE5C4) // ambre
    null -> Color(0xFFF4ECE8)
}

/** Couleur vive du type de vin : bandeau des cartes, pastilles. */
fun couleurForteVin(couleur: Couleur?): Color = when (couleur) {
    Couleur.ROUGE -> Color(0xFF9B1B3F)
    Couleur.BLANC -> Color(0xFFE0B72E)
    Couleur.ROSE -> Color(0xFFF0789E)
    Couleur.EFFERVESCENT -> Color(0xFF4AA3C4)
    Couleur.LIQUOREUX -> Color(0xFFE08A1E)
    null -> Color(0xFFB59AA1)
}

/** Couleur de la pastille d'état de garde (cave, recherche par plat). */
fun couleurStatut(statut: StatutGarde): Color = when (statut) {
    StatutGarde.TROP_JEUNE -> Color(0xFF5B7DB1)
    StatutGarde.BUVABLE -> Color(0xFF4E8B4E)
    StatutGarde.APOGEE -> Color(0xFF2E7D32)
    StatutGarde.DECLIN -> Color(0xFFD08A1E)
    StatutGarde.PASSE -> Color(0xFFB3261E)
    StatutGarde.INCONNU -> Color.Gray
}

fun emojiVin(couleur: Couleur?): String = when (couleur) {
    Couleur.EFFERVESCENT -> "🥂"
    Couleur.LIQUOREUX -> "🍯"
    else -> "🍷"
}
