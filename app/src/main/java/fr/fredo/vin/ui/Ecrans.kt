package fr.fredo.vin.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.Etat
import fr.fredo.vin.Photos
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.AnalyseVin
import fr.fredo.vin.core.StatutGarde

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranPrincipal(vm: VinViewModel) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val cle by vm.cleApi.collectAsStateWithLifecycle()
    var reglagesOuverts by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Appli Vin") },
                actions = { TextButton(onClick = { reglagesOuverts = true }) { Text("Réglages") } },
            )
        },
    ) { marges ->
        Box(Modifier.padding(marges).fillMaxSize()) {
            when (val e = etat) {
                Etat.Accueil -> Accueil(vm, cleManquante = cle.isBlank()) { reglagesOuverts = true }
                is Etat.EnCours -> EnCours(e.photo)
                is Etat.Resultat -> Resultat(e.photo, e.analyse, vm::recommencer)
                is Etat.Erreur -> Erreur(e.message, vm::recommencer)
            }
        }
    }

    if (reglagesOuverts) {
        DialogueCle(cle, onValider = { vm.enregistrerCle(it); reglagesOuverts = false }) { reglagesOuverts = false }
    }
}

@Composable
private fun Accueil(vm: VinViewModel, cleManquante: Boolean, ouvrirReglages: () -> Unit) {
    val context = LocalContext.current
    var uriPhoto by remember { mutableStateOf<Uri?>(null) }
    val appareil = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) uriPhoto?.let(vm::analyser)
    }
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(vm::analyser)
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Photographie l'étiquette", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Bien à plat, nette et éclairée. Je te dis quel vin c'est, s'il est prêt à boire et avec quoi le servir.",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (cleManquante) {
            OutlinedButton(onClick = ouvrirReglages) { Text("Ajouter ma clé API") }
        }
        Button(
            onClick = { Photos.nouvelleUri(context).also { uriPhoto = it; appareil.launch(it) } },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Scanner une étiquette") }
        OutlinedButton(
            onClick = { galerie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Choisir une photo") }
    }
}

@Composable
private fun EnCours(photo: Bitmap) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Image(photo.asImageBitmap(), null, Modifier.height(240.dp), contentScale = ContentScale.Fit)
        CircularProgressIndicator()
        Text("Le sommelier lit l'étiquette…")
    }
}

@Composable
private fun Resultat(photo: Bitmap, a: AnalyseVin, recommencer: () -> Unit) {
    val b = a.bouteille
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(photo.asImageBitmap(), null, Modifier.width(96.dp).height(128.dp), contentScale = ContentScale.Crop)
            Column {
                Text(listOf(b.producteur, b.cuvee).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Vin non identifié" },
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(listOf(b.appellation, b.region, b.pays).filter { it.isNotBlank() }.joinToString(", "))
                Text(listOfNotNull(b.couleur.ifBlank { null }, b.millesime.takeIf { it > 0 }?.toString()).joinToString(" · "))
                if (b.cepages.isNotEmpty()) Text(b.cepages.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                if (b.confiance < 60) Text("Identification incertaine (${b.confiance} %)", color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        CarteGarde(a)

        Carte("Avec quoi le servir") {
            a.accords.forEach { Text("• ${it.plat}", fontWeight = FontWeight.SemiBold); Text(it.pourquoi, style = MaterialTheme.typography.bodySmall) }
            if (a.aEviter.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("À éviter : ${a.aEviter.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
            }
        }

        Carte("Service") {
            Text("Température : ${a.service.temperature} °C")
            Text("Carafage : ${a.service.carafage}")
        }

        Button(onClick = recommencer, modifier = Modifier.fillMaxWidth()) { Text("Scanner une autre bouteille") }
    }
}

@Composable
private fun CarteGarde(a: AnalyseVin) {
    val g = a.garde
    val titre = when (StatutGarde.depuis(g.statut)) {
        StatutGarde.TROP_JEUNE -> if (g.anneesAAttendre > 0) "À garder encore ${g.anneesAAttendre} an${if (g.anneesAAttendre > 1) "s" else ""}" else "Encore jeune"
        StatutGarde.BUVABLE -> "Prêt à boire"
        StatutGarde.APOGEE -> "À son apogée : c'est le moment"
        StatutGarde.DECLIN -> "À boire sans tarder"
        StatutGarde.PASSE -> "Probablement passé"
        StatutGarde.INCONNU -> "Garde difficile à estimer"
    }
    Carte(titre) {
        if (g.boireAPartirDe > 0 || g.boireAvant > 0) {
            Text("À boire entre ${g.boireAPartirDe.takeIf { it > 0 } ?: "?"} et ${g.boireAvant.takeIf { it > 0 } ?: "?"}")
        }
        Text(g.explication, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Carte(titre: String, contenu: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            contenu()
        }
    }
}

@Composable
private fun Erreur(message: String, recommencer: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message)
        Button(onClick = recommencer) { Text("Recommencer") }
    }
}

@Composable
private fun DialogueCle(actuelle: String, onValider: (String) -> Unit, onFermer: () -> Unit) {
    var saisie by remember { mutableStateOf(actuelle) }
    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text("Clé API Anthropic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Crée une clé sur console.anthropic.com (rubrique API Keys) et colle-la ici. Elle reste sur ton téléphone.",
                    style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = saisie, onValueChange = { saisie = it }, singleLine = true,
                    label = { Text("sk-ant-…") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onValider(saisie) }) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onFermer) { Text("Annuler") } },
    )
}
