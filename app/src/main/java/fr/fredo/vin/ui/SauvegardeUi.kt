package fr.fredo.vin.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.Sauvegarde
import fr.fredo.vin.VinViewModel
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
    var confirmer by remember { mutableStateOf<android.net.Uri?>(null) }
    val enregistrer = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let(vm::sauvegarder)
    }
    val ouvrir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        confirmer = uri
    }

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
                onClick = { enregistrer.launch(Sauvegarde.nomFichier()) },
                colors = ButtonDefaults.buttonColors(containerColor = Encre, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("💾  Sauvegarder ma cave", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = { ouvrir.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restaurer une sauvegarde") }
            info?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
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
}
