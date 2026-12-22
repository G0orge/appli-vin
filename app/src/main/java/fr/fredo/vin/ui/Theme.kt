package fr.fredo.vin.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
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

/** Police des titres d'écran et de rubrique (même famille que Mets & vins). */
val PoliceTitre = FontFamily.Serif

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

/** Texte lisible posé sur [couleurForteVin] : blanc sur le rouge, encre sur les teintes claires. */
fun texteSurCouleurVin(couleur: Couleur?): Color = if (couleur == Couleur.ROUGE) Color.White else Encre

/** Couleur de la pastille d'état de garde (cave, recherche par plat). */
fun couleurStatut(statut: StatutGarde): Color = when (statut) {
    StatutGarde.TROP_JEUNE -> Color(0xFF5B7DB1)
    StatutGarde.BUVABLE -> Color(0xFF4E8B4E)
    StatutGarde.APOGEE -> Color(0xFFC9A44C)
    StatutGarde.DECLIN -> Color(0xFFD0731E)
    StatutGarde.PASSE -> Color(0xFFB3261E)
    StatutGarde.INCONNU -> Color.Gray
}

/** Pastille douce : fond clair et texte foncé de la même teinte que la courbe d'apogée. */
fun pastilleStatut(statut: StatutGarde): Pair<Color, Color> = when (statut) {
    StatutGarde.TROP_JEUNE -> Color(0xFFE6ECF5) to Color(0xFF3C5A8A)
    StatutGarde.BUVABLE -> Color(0xFFE5F0E5) to Color(0xFF3B6E3B)
    StatutGarde.APOGEE -> Color(0xFFF6ECD3) to Color(0xFF7E5E12)
    StatutGarde.DECLIN -> Color(0xFFF8E5D3) to Color(0xFF94500F)
    StatutGarde.PASSE -> Color(0xFFF6DEDC) to Color(0xFF9B2019)
    StatutGarde.INCONNU -> Color(0xFFEEEAE7) to Color(0xFF5C5457)
}

/** Petite bouteille dessinée, teintée selon la couleur du vin (remplace les emojis quand il n'y a pas de photo). */
@Composable
fun IconeBouteille(couleur: Couleur?, hauteur: Dp, modifier: Modifier = Modifier) {
    val teinte = couleurForteVin(couleur).copy(alpha = 0.88f)
    Canvas(modifier.size(hauteur / 2, hauteur)) {
        val u = size.width / 24f
        val p = Path().apply {
            moveTo(9 * u, 2 * u); lineTo(15 * u, 2 * u); lineTo(15 * u, 12 * u)
            cubicTo(15 * u, 14 * u, 19 * u, 16 * u, 19 * u, 21 * u)
            lineTo(19 * u, 44 * u); quadraticTo(19 * u, 46 * u, 17 * u, 46 * u)
            lineTo(7 * u, 46 * u); quadraticTo(5 * u, 46 * u, 5 * u, 44 * u)
            lineTo(5 * u, 21 * u); cubicTo(5 * u, 16 * u, 9 * u, 14 * u, 9 * u, 12 * u); close()
        }
        drawPath(p, teinte)
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(5 * u, 26 * u), Size(14 * u, 9 * u), CornerRadius(u))
    }
}
