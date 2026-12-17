package fr.fredo.vin.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.SortieCave

/** « 2026-12-16 » → « 16/12/2026 ». */
fun dateLisible(iso: String): String = iso.split("-").takeIf { it.size == 3 }?.reversed()?.joinToString("/") ?: iso

private val mois = listOf("janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août",
    "septembre", "octobre", "novembre", "décembre")

/** « 2026-12-16 » → « décembre 2026 ». */
fun moisLisible(iso: String): String {
    val p = iso.split("-")
    val m = p.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..12 } ?: return iso
    return "${mois[m - 1]} ${p[0]}"
}

/**
 * Fenêtre « Sortir une bouteille » : bue, offerte ou abîmée, avec un mot et une note facultatifs.
 * [corriger] (facultatif) retire une bouteille sans rien noter dans l'historique (erreur de stock).
 */
@Composable
fun DialogueSortie(
    b: BouteilleCave,
    fermer: () -> Unit,
    valider: (MotifSortie, String, Int?) -> Unit,
    corriger: (() -> Unit)? = null,
) {
    var motif by remember { mutableStateOf(MotifSortie.BUE) }
    var commentaire by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val reste = b.quantite - 1
    AlertDialog(
        onDismissRequest = fermer,
        title = { Text("Sortir une bouteille") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(listOfNotNull(b.titre, b.millesime?.toString()).joinToString(" · "), fontWeight = FontWeight.SemiBold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MotifSortie.entries.forEach { m ->
                        FilterChip(
                            selected = motif == m, onClick = { motif = m }, label = { Text(m.libelle) }, shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Encre, selectedLabelColor = Color.White),
                        )
                    }
                }
                OutlinedTextField(commentaire, { commentaire = it }, Modifier.fillMaxWidth(),
                    label = { Text(if (motif == MotifSortie.OFFERTE) "À qui ? (facultatif)" else "Avec quel plat, quelle occasion ? (facultatif)") })
                if (motif == MotifSortie.BUE) {
                    OutlinedTextField(
                        note, { s -> note = s.filter(Char::isDigit).take(3).let { t -> if ((t.toIntOrNull() ?: 0) > 100) "100" else t } },
                        Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Ma note sur 100 (facultatif)") },
                        supportingText = { Text("Elle remplace la note du vin.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                Text(
                    if (reste > 0) "Il en restera $reste en cave." else "C'était la dernière : la bouteille passera dans « Épuisées ».",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                corriger?.let {
                    Text("Juste corriger le nombre (sans historique)", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { it(); fermer() }.padding(vertical = 4.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                valider(motif, commentaire, if (motif == MotifSortie.BUE) note.toIntOrNull() else null)
                fermer()
            }, colors = ButtonDefaults.buttonColors(containerColor = Encre)) { Text("Sortir de la cave") }
        },
        dismissButton = { TextButton(onClick = fermer) { Text("Annuler") } },
    )
}

@Composable
private fun LigneSortie(s: SortieCave, titre: String? = null, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            titre?.let { Text(it, fontWeight = FontWeight.SemiBold) }
            Text("${dateLisible(s.date)} · ${s.motif.libelle}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (s.commentaire.isNotBlank()) Text(s.commentaire, style = MaterialTheme.typography.bodySmall)
        }
        s.noteSur100?.let { Text("$it/100", fontWeight = FontWeight.ExtraBold, color = Encre) }
    }
}

/** Historique d'une bouteille, dans sa fiche. */
@Composable
fun CarteDegustations(b: BouteilleCave, annulerDerniere: () -> Unit) {
    if (b.sorties.isEmpty()) return
    var confirmer by remember { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Mes dégustations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            b.sorties.asReversed().forEach { LigneSortie(it) }
            TextButton(onClick = { confirmer = true }, contentPadding = PaddingValues(0.dp)) {
                Text("Annuler la dernière sortie", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    if (confirmer) {
        AlertDialog(
            onDismissRequest = { confirmer = false },
            title = { Text("Annuler la dernière sortie ?") },
            text = { Text("La bouteille revient en cave et la ligne du ${dateLisible(b.sorties.last().date)} est effacée.") },
            confirmButton = { Button(onClick = { confirmer = false; annulerDerniere() }) { Text("Oui, annuler") } },
            dismissButton = { TextButton(onClick = { confirmer = false }) { Text("Non") } },
        )
    }
}

/** Dernières bouteilles sorties de toute la cave, dans les statistiques. */
@Composable
fun CarteHistorique(vm: VinViewModel, cave: List<BouteilleCave>) {
    val historique = remember(cave) { Cave.historique(cave) }
    if (historique.isEmpty()) return
    var tout by remember { mutableStateOf(false) }
    val bues = remember(cave) { Cave.buesEn(cave, vm.anneeCourante) }
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Mes dernières bouteilles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text("$bues bouteille${if (bues > 1) "s" else ""} bue${if (bues > 1) "s" else ""} en ${vm.anneeCourante}",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            (if (tout) historique else historique.take(5)).forEach { (b, s) ->
                LigneSortie(s, listOfNotNull(b.titre, b.millesime?.toString()).joinToString(" · ")) { vm.ouvrirDepuisStats(b) }
            }
            if (historique.size > 5) TextButton(onClick = { tout = !tout }, contentPadding = PaddingValues(0.dp)) {
                Text(if (tout) "Voir moins" else "Tout voir (${historique.size})")
            }
        }
    }
}
