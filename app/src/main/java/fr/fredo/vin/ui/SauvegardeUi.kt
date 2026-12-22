package fr.fredo.vin.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.DepotCave
import fr.fredo.vin.Sauvegarde
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.MotifCopie
import fr.fredo.vin.dateEtHeure
import java.text.DateFormat
import java.util.Date

/** Une sauvegarde de plus de 30 jours (ou aucune) mérite un rappel. */
fun sauvegardeAncienne(derniere: Long?): Boolean =
    derniere == null || System.currentTimeMillis() - derniere > 30L * 24 * 3600 * 1000

/** Carte « Sauvegarde de ma cave » : un fichier .zip enregistré où l'on veut, et la restauration depuis ce fichier. */
@Composable
fun CarteSauvegarde(vm: VinViewModel) {
    val derniere by vm.derniereSauvegarde.collectAsStateWithLifecycle()
    val info by vm.infoMaj.collectAsStateWithLifecycle()
    val sauvegarde = rememberSauvegarde(vm)

    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sauvegarde de ma cave", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "Un fichier avec tous tes vins et leurs photos. Enregistre-le sur Google Drive pour le retrouver " +
                    "même si tu perds ou changes de téléphone.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                derniere?.let { "Dernière sauvegarde : ${DateFormat.getDateInstance(DateFormat.LONG).format(Date(it))}" }
                    ?: "Aucune sauvegarde pour l'instant.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (sauvegardeAncienne(derniere)) MaterialTheme.colorScheme.error else Encre,
            )
            Button(
                onClick = sauvegarde.sauvegarder,
                colors = ButtonDefaults.buttonColors(containerColor = Encre, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Sauvegarder ma cave", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = sauvegarde.restaurer,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restaurer une sauvegarde") }
            TextButton(onClick = sauvegarde.revenir, modifier = Modifier.fillMaxWidth()) {
                Text("Versions précédentes", color = Encre)
            }
            info?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

/** Les gestes de la sauvegarde, utilisables depuis la carte des Statistiques comme depuis le menu ⋮. */
class GestesSauvegarde(val sauvegarder: () -> Unit, val restaurer: () -> Unit, val revenir: () -> Unit)

@Composable
fun rememberSauvegarde(vm: VinViewModel): GestesSauvegarde {
    var confirmer by remember { mutableStateOf<android.net.Uri?>(null) }
    val enregistrer = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let(vm::sauvegarder)
    }
    val ouvrir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        confirmer = uri
    }
    confirmer?.let { uri ->
        AlertDialog(
            onDismissRequest = { confirmer = null },
            title = { Text("Remplacer ta cave ?") },
            text = {
                Text("La cave du téléphone sera remplacée par celle de la sauvegarde. " +
                    "Une copie de la cave actuelle est gardée dans l'appli par précaution.")
            },
            confirmButton = { TextButton(onClick = { confirmer = null; vm.restaurer(uri) }) { Text("Remplacer") } },
            dismissButton = { TextButton(onClick = { confirmer = null }) { Text("Annuler") } },
        )
    }
    var choisirVersion by remember { mutableStateOf(false) }
    if (choisirVersion) DialogueVersions(vm) { choisirVersion = false }
    return GestesSauvegarde(
        sauvegarder = { enregistrer.launch(Sauvegarde.nomFichier()) },
        restaurer = { ouvrir.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
        revenir = { choisirVersion = true },
    )
}

/** Versions gardées automatiquement par l'appli : on touche une date, on confirme, la cave d'alors revient. */
@Composable
private fun DialogueVersions(vm: VinViewModel, fermer: () -> Unit) {
    val versions by produceState<List<DepotCave.Version>?>(null) { value = vm.versions() }
    var choisie by remember { mutableStateOf<DepotCave.Version?>(null) }
    fun vins(n: Int) = "$n vin${if (n > 1) "s" else ""}"

    choisie?.let { v ->
        AlertDialog(
            onDismissRequest = fermer,
            title = { Text("Revenir à cette version\u00A0?") },
            text = {
                Text("Ta cave redeviendra celle du ${dateEtHeure(v.copie.date)}, avec ${vins(v.vins)}. " +
                    "La cave actuelle est gardée dans la liste. Les photos supprimées depuis ne reviennent pas.")
            },
            confirmButton = { TextButton(onClick = { fermer(); vm.revenirA(v) }) { Text("Revenir") } },
            dismissButton = { TextButton(onClick = { choisie = null }) { Text("Annuler") } },
        )
        return
    }
    AlertDialog(
        onDismissRequest = fermer,
        title = { Text("Versions précédentes") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("L'appli garde une copie de ta cave chaque jour où tu la modifies, avant le premier changement.",
                    style = MaterialTheme.typography.bodySmall)
                if (versions?.isEmpty() == true) Text("Aucune version pour l'instant : la première sera gardée à ta prochaine modification.")
                versions?.forEach { v ->
                    OutlinedButton(onClick = { choisie = v }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(dateEtHeure(v.copie.date), color = Encre, fontWeight = FontWeight.SemiBold)
                            Text(vins(v.vins) + if (v.copie.motif == MotifCopie.AVANT_RETOUR) " · avant une restauration" else "",
                                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = fermer) { Text("Fermer") } },
    )
}
