package fr.fredo.vin.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WineBar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import fr.fredo.vin.Ecran
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave

/** Les quatre écrans principaux, accessibles par la barre d'onglets du bas. */
fun Ecran.estOnglet(): Boolean = this is Ecran.Cave || this is Ecran.Accords || this is Ecran.Stats || this is Ecran.Cave3D

private class Onglet(val libelle: String, val icone: ImageVector, val ecran: Ecran, val ouvrir: (VinViewModel) -> Unit)

private val onglets = listOf(
    Onglet("Ma cave", Icons.Outlined.WineBar, Ecran.Cave) { it.allerALaCave() },
    Onglet("Cave 3D", Icons.Outlined.ViewInAr, Ecran.Cave3D) { it.ouvrirCave3D() },
    Onglet("Mets & vins", Icons.Outlined.Restaurant, Ecran.Accords) { it.ouvrirAccords() },
    Onglet("Statistiques", Icons.Outlined.BarChart, Ecran.Stats) { it.ouvrirStats() },
)

/** Barre d'onglets du bas : icônes sobres et nom sous chacune, l'onglet actif en encre sur fond crème. */
@Composable
fun BarreOnglets(ecran: Ecran, vm: VinViewModel) {
    NavigationBar(containerColor = Color.White, tonalElevation = dp_zero()) {
        onglets.forEach { o ->
            val actif = ecran == o.ecran
            NavigationBarItem(
                selected = actif,
                onClick = { if (!actif) o.ouvrir(vm) },
                icon = { Icon(o.icone, contentDescription = null) },
                label = { Text(o.libelle, maxLines = 1, fontWeight = if (actif) FontWeight.ExtraBold else FontWeight.Medium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Encre, selectedTextColor = Encre, indicatorColor = Color(0xFFEFE6E0),
                    unselectedIconColor = Encre.copy(alpha = 0.72f), unselectedTextColor = Encre.copy(alpha = 0.72f),
                ),
            )
        }
    }
}

private fun dp_zero() = androidx.compose.ui.unit.Dp(0f)

/** Menu ⋮ de la barre du haut : ce qui sert rarement (sauvegarde, partage, mise à jour). */
@Composable
fun MenuPrincipal(vm: VinViewModel, cave: List<BouteilleCave>) {
    var ouvert by remember { mutableStateOf(false) }
    val sauvegarde = rememberSauvegarde(vm)
    val contexte = LocalContext.current
    val notifications = rememberNotifications(vm)
    IconButton(onClick = { ouvert = true }) { Icon(Icons.Outlined.MoreVert, contentDescription = "Menu", tint = Encre) }
    DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }, containerColor = Color.White) {
        @Composable
        fun Ligne(texte: String, icone: ImageVector, action: () -> Unit) = DropdownMenuItem(
            text = { Text(texte) },
            leadingIcon = { Icon(icone, contentDescription = null, tint = Encre) },
            onClick = { ouvert = false; action() },
        )
        Ligne("Sauvegarder ma cave", Icons.Outlined.Save, sauvegarde.sauvegarder)
        Ligne("Restaurer une sauvegarde", Icons.Outlined.CloudDownload, sauvegarde.restaurer)
        Ligne("Versions précédentes", Icons.Outlined.History, sauvegarde.revenir)
        Ligne("Partager la liste de ma cave", Icons.Outlined.Share) { partagerCave(contexte, cave, vm.anneeCourante) }
        if (!notifications.autorisees) Ligne("Me prévenir quand boire", Icons.Outlined.NotificationsNone, notifications.demander)
        Ligne("Chercher une mise à jour", Icons.Outlined.SystemUpdate) { vm.verifierMiseAJour(manuel = true) }
    }
}
