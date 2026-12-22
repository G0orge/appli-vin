package fr.fredo.vin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave

/** Où trouver la bouteille, sur les cartes ; rien si ce n'est pas noté. */
@Composable
fun Emplacement(lieu: String) {
    if (lieu.isBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Place, contentDescription = "Emplacement", tint = Encre, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text(lieu, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Encre)
    }
}

/** Champ « Emplacement » avec, dessous, les emplacements déjà utilisés dans la cave : un toucher suffit. */
@Composable
fun ChampEmplacement(valeur: String, onChange: (String) -> Unit, connus: List<String>) {
    Column {
        OutlinedTextField(valeur, onChange, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Emplacement") },
            placeholder = { Text("Casier B, étagère 3…", style = MaterialTheme.typography.bodySmall) })
        if (connus.isNotEmpty()) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                connus.forEach { lieu ->
                    FilterChip(
                        selected = valeur.trim() == lieu, onClick = { onChange(lieu) }, label = { Text(lieu) }, shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Encre, selectedLabelColor = Color.White),
                    )
                }
            }
        }
    }
}

/** Sur la fiche : l'emplacement, ou de quoi le noter, sans passer par « Modifier ». */
@Composable
fun LigneEmplacement(vm: VinViewModel, b: BouteilleCave) {
    var ouvert by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { ouvert = true },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Place, contentDescription = null, tint = Encre, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(b.rangement.ifBlank { "Noter l'emplacement" }, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = Encre)
        if (b.rangement.isNotBlank()) Text("Changer", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (!ouvert) return
    val cave by vm.cave.collectAsStateWithLifecycle()
    var saisie by remember { mutableStateOf(b.emplacement) }
    AlertDialog(
        onDismissRequest = { ouvert = false },
        title = { Text("Où est cette bouteille ?") },
        text = { ChampEmplacement(saisie, { saisie = it }, remember(cave) { Cave.emplacements(cave) }) },
        confirmButton = { TextButton(onClick = { ouvert = false; vm.ranger(b.id, saisie) }) { Text("Ranger ici") } },
        dismissButton = { TextButton(onClick = { ouvert = false }) { Text("Annuler") } },
    )
}
