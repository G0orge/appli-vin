package fr.fredo.vin.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.Ecran
import fr.fredo.vin.Photos
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.Appellation
import fr.fredo.vin.core.BaseAppellations
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.RechercheInternet
import fr.fredo.vin.core.ConseilGarde
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Domaines
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.RechercheParPlat
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.gout
import fr.fredo.vin.core.robeAttendue
import fr.fredo.vin.core.StatutGarde
import fr.fredo.vin.core.aVerifier
import fr.fredo.vin.core.cepagesReconnus
import fr.fredo.vin.core.degreOuBase
import fr.fredo.vin.core.nomAvecCuvee
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranPrincipal(vm: VinViewModel) {
    val ecran by vm.ecran.collectAsStateWithLifecycle()
    val cave by vm.cave.collectAsStateWithLifecycle()

    BackHandler(enabled = ecran !is Ecran.Cave) { vm.retourOuDemander() }
    // Au lancement et à chaque retour dans l'appli : y a-t-il une nouvelle version ?
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) { vm.verifierAuRetour() }
    val maj by vm.maj.collectAsStateWithLifecycle()
    val telechargement by vm.telechargementMaj.collectAsStateWithLifecycle()
    val messageCave by vm.messageCave.collectAsStateWithLifecycle()
    messageCave?.let { message ->
        AlertDialog(
            onDismissRequest = vm::effacerMessageCave,
            title = { Text("Ta cave") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = vm::effacerMessageCave) { Text("OK") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (val e = ecran) {
                            is Ecran.Fiche -> if (e.nouvelle) "Nouvelle bouteille" else "Ma bouteille"
                            Ecran.Accords -> "Mets & vins"
                            Ecran.Stats -> "Statistiques"
                            Ecran.Cave3D -> "Cave en 3D"
                            else -> Cave.totalBouteilles(cave).let { n -> if (n > 0) "Ma cave ($n)" else "Ma cave" }
                        },
                        fontWeight = FontWeight.Bold, fontFamily = PoliceTitre,
                    )
                },
                navigationIcon = {
                    // Les écrans principaux sont des onglets (barre du bas) : pas de « Retour » sur eux.
                    if (!ecran.estOnglet()) TextButton(onClick = vm::retourOuDemander) { Text("‹ Retour", color = Encre, fontWeight = FontWeight.SemiBold) }
                },
                actions = {
                    // Nouvelle version : un bouton bien visible, en un seul geste.
                    if (maj != null && ecran.estOnglet()) {
                        Button(
                            onClick = vm::installerMiseAJour, enabled = !telechargement,
                            colors = ButtonDefaults.buttonColors(containerColor = Or, contentColor = Encre,
                                disabledContainerColor = Or.copy(alpha = 0.6f), disabledContentColor = Encre),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (telechargement) " Téléchargement…" else " Mettre à jour", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (ecran.estOnglet()) MenuPrincipal(vm, cave)
                    val modifier = vm.actionModifier
                    if (ecran is Ecran.Fiche && modifier != null) {
                        Button(
                            onClick = modifier,
                            colors = ButtonDefaults.buttonColors(containerColor = Encre, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) { Text("Modifier", fontWeight = FontWeight.Bold) }
                    }
                    val enregistrer = vm.actionEnregistrer
                    if (ecran is Ecran.Fiche && enregistrer != null) {
                        Button(
                            onClick = enregistrer,
                            colors = ButtonDefaults.buttonColors(containerColor = Encre, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) { Text("Enregistrer", fontWeight = FontWeight.Bold) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Creme,
                    titleContentColor = Encre,
                    navigationIconContentColor = Encre,
                    actionIconContentColor = Encre,
                ),
            )
        },
        bottomBar = { if (ecran.estOnglet()) BarreOnglets(ecran, vm) },
    ) { marges ->
        Box(Modifier.padding(marges).fillMaxSize()) {
            when (val e = ecran) {
                Ecran.Cave -> EcranCave(vm, cave)
                is Ecran.Lecture -> EcranLecture(e.photo)
                is Ecran.DeuxiemePhoto -> EcranDeuxiemePhoto(vm, e)
                is Ecran.Fiche -> EcranFiche(vm, e)
                is Ecran.Erreur -> EcranErreur(e.message, vm::allerALaCave)
                Ecran.Accords -> EcranAccords(vm, cave)
                Ecran.Stats -> EcranStats(vm, cave)
                Ecran.Cave3D -> EcranCave3D(vm, cave)
            }
        }
    }
}

// ---------------------------------------------------------------- Cave

@Composable
private fun EcranCave(vm: VinViewModel, cave: List<BouteilleCave>) {
    val photo = rememberPrisePhoto(vm::analyser)
    var classement by rememberSaveable { mutableStateOf(Cave.Classement.URGENCE) }
    var couleur by rememberSaveable { mutableStateOf<Couleur?>(null) }
    // Onglets : les vins en stock, chaque bouteille bue (avec sa date), et les vins épuisés (quantité 0).
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    val ongletBus = onglet == 1
    // Recherche : domaine, appellation, millésime, région, notes… (tolérante aux fautes de frappe).
    var recherche by rememberSaveable { mutableStateOf("") }
    val filtre by vm.filtre.collectAsStateWithLifecycle()
    // Filtre venu des Statistiques : on affiche l'onglet « En cave ».
    LaunchedEffect(filtre) { if (filtre != null) onglet = 0 }
    val trouves = remember(cave, recherche, filtre) { Cave.rechercher(cave, recherche).filter { filtre?.garder?.invoke(it) ?: true } }
    val enCave = remember(trouves) { trouves.filter { it.quantite > 0 } }
    val epuises = remember(trouves) { trouves.filter { it.quantite == 0 } }
    val bues = remember(trouves) { Cave.historique(trouves) }
    val affiches = if (onglet == 2) epuises else enCave
    val groupes = remember(affiches, classement, couleur) { Cave.grouper(affiches, classement, vm.anneeCourante, couleur) }
    val infoMaj by vm.infoMaj.collectAsStateWithLifecycle()

    var menuAjout by remember { mutableStateOf(false) }

    var afficherTri by rememberSaveable { mutableStateOf(false) }
    val compacte = vm.vueCompacte
    // « Ajouter » s'efface quand on descend dans la liste, pour ne pas couvrir + et −.
    var ajoutVisible by remember { mutableStateOf(true) }
    LaunchedEffect(onglet, compacte, recherche, filtre, couleur, classement) { ajoutVisible = true }
    val defilement = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y < -2f) ajoutVisible = false
                else if (consumed.y > 2f || available.y > 2f) ajoutVisible = true
                return Offset.Zero
            }
        }
    }
    Box(Modifier.fillMaxSize().nestedScroll(defilement)) {
    Column(Modifier.fillMaxSize()) {
        // Ligne compacte : recherche (toujours visible) + bouton Trier. Les chiffres sont dans Statistiques.
        if (cave.isNotEmpty()) Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChampRecherche(recherche, { recherche = it }, Modifier.weight(1f))
            val filtreActif = classement != Cave.Classement.URGENCE || couleur != null
            Surface(
                onClick = { afficherTri = !afficherTri }, shape = CircleShape,
                color = if (afficherTri || filtreActif) Encre else Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2D9D2)),
            ) {
                val teinte = if (afficherTri || filtreActif) Color.White else Encre
                Row(Modifier.height(44.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, tint = teinte, modifier = Modifier.size(16.dp))
                    Text(if (filtreActif) " Trier •" else " Trier", color = teinte,
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        filtre?.let { f ->
            Surface(
                onClick = vm::effacerFiltre, shape = CircleShape, color = Encre,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp),
            ) {
                Text("${f.libelle}   ✕", color = Color.White, style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
            }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Rappel discret quand la cave n'a pas été sauvegardée depuis un mois.
            val derniereSauvegarde by vm.derniereSauvegarde.collectAsStateWithLifecycle()
            if (cave.isNotEmpty() && sauvegardeAncienne(derniereSauvegarde)) {
                Surface(onClick = vm::ouvrirStats, shape = MaterialTheme.shapes.small, color = Color(0xFFFFF3E0)) {
                    Text(
                        if (derniereSauvegarde == null) "Ta cave n'est sauvegardée nulle part. Touche ici pour la sauvegarder."
                        else "Dernière sauvegarde il y a plus d'un mois. Touche ici pour en refaire une.",
                        style = MaterialTheme.typography.bodySmall, color = Encre,
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                    )
                }
            }
            // Seulement sur la liste complète : ni pendant une recherche, ni sur les autres onglets.
            if (onglet == 0 && filtre == null && recherche.isBlank()) BandeauAlertes(vm, cave)
            infoMaj?.let { info ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(info, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = vm::effacerInfoMaj) { Text("OK") }
                }
            }
            if (menuAjout) {
                AlertDialog(
                    onDismissRequest = { menuAjout = false },
                    title = { Text("Ajouter une bouteille") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { menuAjout = false; photo.appareil() },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Scanner une étiquette") }
                            OutlinedButton(
                                onClick = { menuAjout = false; photo.galerie() },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Depuis une photo") }
                            OutlinedButton(
                                onClick = { menuAjout = false; vm.ficheManuelle() },
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Saisir à la main") }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { menuAjout = false }) { Text("Annuler") } },
                )
            }
            if (cave.isEmpty()) {
                IconeBouteille(Couleur.ROUGE, 72.dp, Modifier.align(Alignment.CenterHorizontally).padding(top = 24.dp))
                Text("Ta cave est vide. Scanne une première étiquette !", style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            if (cave.isNotEmpty() && recherche.isNotBlank()) {
                if (trouves.isEmpty()) {
                    Text("Aucun vin ne correspond à « $recherche » dans ta cave.", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Recherche libre sur Internet avec le texte tapé (ouvre le navigateur, gratuit, sans clé).
                val contexte = LocalContext.current
                TextButton(
                    onClick = { RechercheInternet.libre(recherche)?.let { ouvrirLien(contexte, it.url) } },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                ) {
                    Icon(Icons.Outlined.Public, contentDescription = null, tint = Encre, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chercher « ${recherche.trim()} » sur Internet", color = Encre, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (cave.isNotEmpty()) {
                TabRow(
                    selectedTabIndex = onglet,
                    containerColor = Color.Transparent, contentColor = Encre,
                ) {
                    listOf("En cave (${enCave.size})", "Consommées (${bues.size})", "Épuisées (${epuises.size})").forEachIndexed { i, t ->
                        Tab(selected = onglet == i, onClick = { onglet = i },
                            text = { Text(t, fontWeight = FontWeight.Bold, maxLines = 1, style = MaterialTheme.typography.labelLarge) })
                    }
                }
                if (onglet == 1 && bues.isEmpty()) {
                    Text("Aucune bouteille sortie pour l'instant. Touche « − » sur un vin quand tu en bois une : " +
                        "elle arrive ici avec sa date, même s'il t'en reste d'autres en cave.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (onglet == 2 && epuises.isEmpty()) {
                    Text("Aucune bouteille épuisée. Quand tu sors la dernière bouteille d'un vin, elle arrive ici : " +
                        "tu gardes sa fiche et tes notes, et tu peux le racheter avec +.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (afficherTri && !ongletBus) {
                Text("Classer par · ${affiches.size} vin${if (affiches.size > 1) "s" else ""}", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Cave.Classement.entries.forEach { c ->
                        FilterChip(selected = classement == c, onClick = { classement = c }, label = { Text(c.libelle) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Encre, selectedLabelColor = Color.White,
                                containerColor = Color.White,
                            ))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Grandes cartes" to false, "Vue compacte" to true).forEach { (nom, choix) ->
                        FilterChip(selected = compacte == choix, onClick = { vm.choisirVueCompacte(choix) }, label = { Text(nom) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Encre, selectedLabelColor = Color.White, containerColor = Color.White,
                            ))
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = couleur == null, onClick = { couleur = null }, label = { Text("Toutes") },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Encre, selectedLabelColor = Color.White, containerColor = Color.White,
                        ))
                    Couleur.entries.forEach { c ->
                        FilterChip(selected = couleur == c, onClick = { couleur = if (couleur == c) null else c },
                            label = { Text(c.libelle) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = fondCouleurVin(c),
                                selectedContainerColor = couleurForteVin(c), selectedLabelColor = texteSurCouleurVin(c),
                            ))
                    }
                }
                }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (ongletBus) {
                bues.groupBy { moisLisible(it.second.date) }.forEach { (mois, lignes) ->
                    item(key = "mois-$mois") {
                        Text(mois.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp, start = 4.dp))
                    }
                    items(lignes.size) { i -> val (b, sortie) = lignes[i]; LigneBue(vm, b, sortie) }
                }
            } else groupes.forEach { (titre, bouteilles) ->
                item(key = "titre-$titre") {
                    Text(titre.uppercase(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp, start = 4.dp))
                }
                items(bouteilles, key = { it.id }) { b -> if (compacte) LigneCompacte(vm, b) else LigneCave(vm, b) }
            }
        }
    }
        // Bouton flottant, en bas à droite.
        androidx.compose.animation.AnimatedVisibility(
            visible = ajoutVisible, modifier = Modifier.align(Alignment.BottomEnd),
            enter = androidx.compose.animation.fadeIn(), exit = androidx.compose.animation.fadeOut(),
        ) {
            ExtendedFloatingActionButton(
                onClick = { menuAjout = true },
                modifier = Modifier.padding(16.dp),
                containerColor = Encre, contentColor = Color.White,
                shape = MaterialTheme.shapes.large,
                icon = { Icon(Icons.Outlined.Add, contentDescription = "Ajouter un vin") },
                text = { Text("Ajouter", fontWeight = FontWeight.Bold) },
            )
        }
    }
}

/** Champ de recherche compact (44 dp de haut), arrondi, loupe à gauche et croix pour effacer. */
@Composable
fun ChampRecherche(valeur: String, onChange: (String) -> Unit, modifier: Modifier, indication: String = "Chercher dans ma cave", haut: Int = 44) {
    androidx.compose.foundation.text.BasicTextField(
        valeur, onChange, modifier, singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Encre),
        decorationBox = { champ ->
            Row(
                Modifier.height(haut.dp).background(Color.White, CircleShape)
                    .border(1.dp, Color(0xFFE2D9D2), CircleShape).padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = Encre.copy(alpha = 0.55f), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (valeur.isEmpty()) Text(indication, style = MaterialTheme.typography.bodyMedium,
                        color = Encre.copy(alpha = 0.68f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    champ()
                }
                if (valeur.isNotEmpty()) IconButton(onClick = { onChange("") }, Modifier.size(44.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Effacer", tint = Encre, modifier = Modifier.size(18.dp))
                }
            }
        },
    )
}

/** Une ligne par vin, pour parcourir une grande cave ; tout le reste est dans la fiche. */
@Composable
private fun LigneCompacte(vm: VinViewModel, b: BouteilleCave) {
    Card(
        Modifier.fillMaxWidth().clickable { vm.ouvrir(b) }.alpha(if (b.quantite == 0) 0.6f else 1f),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(couleurForteVin(b.couleur)))
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp).weight(1f), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(b.titre, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(listOfNotNull(b.appellation?.nom, b.millesime?.toString()).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Emplacement(b.rangement)
                }
                b.conseil(vm.anneeCourante)?.let { Pastille(it.statut, it.anneesAAttendre) }
                Text("× ${b.quantite}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LigneCave(vm: VinViewModel, b: BouteilleCave) {
    val conseil = b.conseil(vm.anneeCourante)
    val type = b.couleur
    // « − » : on sort une bouteille (bue, offerte…) ; une simple correction du nombre reste possible.
    var sortie by remember { mutableStateOf(false) }
    if (sortie) DialogueSortie(b, fermer = { sortie = false },
        valider = { m, c, n -> vm.sortir(b.id, m, c, n) }, corriger = { vm.changerQuantite(b.id, -1) })
    Card(
        Modifier.fillMaxWidth().clickable { vm.ouvrir(b) }.alpha(if (b.quantite == 0) 0.5f else 1f),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            // Barre verticale arrondie à la couleur du type de vin, décalée du bord (environ 2,5 mm), plus épaisse.
            Box(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp).width(8.dp).fillMaxHeight()
                .background(couleurForteVin(type), RoundedCornerShape(4.dp)))
            Row(Modifier.padding(start = 10.dp, top = 12.dp, end = 12.dp, bottom = 12.dp).weight(1f), verticalAlignment = Alignment.CenterVertically) {
                // Photo, avec le contenant écrit en petit juste dessous.
                Column(Modifier.align(Alignment.Top), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Millésime au-dessus de la vignette, à la hauteur du nom du domaine.
                    b.millesime?.let {
                        Surface(color = Encre, shape = MaterialTheme.shapes.small, modifier = Modifier.padding(bottom = 3.dp)) {
                            Text("$it", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp))
                        }
                    }
                    Miniature(b.photo, type)
                    b.contenance.takeIf { it.isNotBlank() }?.let { c ->
                        Text(if (c == "75 cl") c else "${Garde.nomContenance(c)}\n$c",
                            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold,
                            color = Encre, textAlign = TextAlign.Center, lineHeight = 13.sp,
                            modifier = Modifier.padding(top = 3.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).align(Alignment.Top), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    // Domaine en normal, type de vin (appellation) en gras, puis région et millésime.
                    val ap = b.appellation
                    if (b.producteur.isNotBlank()) {
                        Text(b.producteur, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(ap?.let { "${it.nom} ${b.couleur?.libelle?.lowercase().orEmpty()}".trim() } ?: b.titre,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        listOfNotNull(ap?.let { "${it.region}, ${it.pays}" }, if (b.millesime == null) "sans millésime" else null).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    // Années clés visibles directement dans la liste.
                    conseil?.let { c ->
                        val ap = c.apogee
                        val avant = c.boireAvant
                        if (ap != null && avant != null) {
                            // « À boire avant » seulement quand l'apogée est passée.
                            val passee = c.statut == StatutGarde.DECLIN || c.statut == StatutGarde.PASSE
                            Text(if (passee) "Apogée ${ap.first}–${ap.last} · à boire avant $avant" else "Apogée ${ap.first}–${ap.last}",
                                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Encre)
                        }
                    }
                    Emplacement(b.rangement)
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        conseil?.let { Pastille(it.statut, it.anneesAAttendre) }
                        b.noteSur100?.let { NoteSur100(it) }
                    }
                }
                // Compteur en colonne étroite (+ / nombre / −) pour laisser la place au nom du vin.
                Column(
                    Modifier.padding(start = 6.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TextButton(onClick = { vm.changerQuantite(b.id, +1) },
                        Modifier.size(44.dp).semantics { contentDescription = "Ajouter une bouteille" }, contentPadding = PaddingValues(0.dp)) {
                        Text("+", style = MaterialTheme.typography.titleLarge, color = Encre)
                    }
                    Text("${b.quantite}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    TextButton(onClick = { sortie = true },
                        Modifier.size(44.dp).semantics { contentDescription = "Sortir une bouteille" }, enabled = b.quantite > 0,
                        contentPadding = PaddingValues(0.dp)) {
                        Text("−", style = MaterialTheme.typography.titleLarge, color = Encre)
                    }
                }
            }
        }
    }
}

/** Une bouteille sortie de la cave, dans l'onglet « Consommées ». */
@Composable
private fun LigneBue(vm: VinViewModel, b: BouteilleCave, sortie: SortieCave) {
    Card(
        Modifier.fillMaxWidth().clickable { vm.ouvrir(b) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp).width(8.dp).fillMaxHeight()
                .background(couleurForteVin(b.couleur), RoundedCornerShape(4.dp)))
            Row(Modifier.padding(start = 10.dp, top = 12.dp, end = 12.dp, bottom = 12.dp).weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Miniature(b.photo, b.couleur)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (b.producteur.isNotBlank()) {
                        Text(b.producteur, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(listOfNotNull(b.appellation?.let { "${it.nom} ${b.couleur?.libelle?.lowercase().orEmpty()}".trim() } ?: b.titre,
                        b.millesime?.toString()).joinToString(" · "),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text("${sortie.motif.libelle} le ${dateLisible(sortie.date)}", style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold, color = Encre)
                    if (sortie.commentaire.isNotBlank()) Text(sortie.commentaire, style = MaterialTheme.typography.bodySmall)
                    Text(if (b.quantite > 0) "Encore ${b.quantite} en cave" else "Plus aucune en cave",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                sortie.noteSur100?.let { NoteSur100(it) }
            }
        }
    }
}

@Composable
private fun Miniature(chemin: String?, couleur: Couleur? = null) {
    val image by produceState<Bitmap?>(null, chemin) {
        value = chemin?.let { withContext(Dispatchers.IO) { Photos.miniature(it) } }
    }
    Box(
        Modifier.size(56.dp, 72.dp).clip(MaterialTheme.shapes.small).background(Color(0xFFF5F0EC)),
        contentAlignment = Alignment.Center,
    ) {
        // Photo entière et centrée (plus de recadrage qui coupait l'étiquette).
        image?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Fit,
            alignment = Alignment.Center) }
            ?: IconeBouteille(couleur, 40.dp)
    }
}

@Composable
fun Pastille(statut: StatutGarde, attendre: Int) {
    val texte = if (statut == StatutGarde.TROP_JEUNE) "${statut.libelle} $attendre an${if (attendre > 1) "s" else ""}" else statut.libelle
    val (fond, encre) = pastilleStatut(statut)
    Surface(color = fond, shape = CircleShape) {
        Text(texte, color = encre, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(10.dp, 3.dp))
    }
}

/** Ma note sur 100, en pastille sobre : fond encre, chiffre or. */
@Composable
private fun NoteSur100(note: Int, grande: Boolean = false) {
    Surface(color = Encre, shape = CircleShape) {
        Row(Modifier.padding(horizontal = if (grande) 12.dp else 9.dp, vertical = if (grande) 5.dp else 3.dp),
            verticalAlignment = Alignment.Bottom) {
            Text("$note", color = Or, fontWeight = FontWeight.ExtraBold,
                style = if (grande) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelMedium)
            Text("/100", color = Color.White.copy(alpha = 0.8f),
                style = if (grande) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall)
        }
    }
}

// ---------------------------------------------------------------- Zoom photo

/** Photo en plein écran : pincer pour zoomer, glisser pour se déplacer, double-toucher pour zoomer/dézoomer. */
@Composable
private fun PhotoZoomable(image: Bitmap, fermer: () -> Unit) {
    Dialog(onDismissRequest = fermer, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var echelle by remember { mutableFloatStateOf(1f) }
        var decalage by remember { mutableStateOf(Offset.Zero) }
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Color.Black)
                .pointerInput(Unit) {
                    detectTransformGestures { _, deplacement, zoom, _ ->
                        echelle = (echelle * zoom).coerceIn(1f, 6f)
                        decalage = if (echelle == 1f) Offset.Zero else decalage + deplacement
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { point ->
                        if (echelle > 1f) { echelle = 1f; decalage = Offset.Zero }
                        else { echelle = 3f; decalage = (Offset(size.width / 2f, size.height / 2f) - point) * 2f }
                    })
                },
        ) {
            // On empêche la photo de sortir complètement de l'écran.
            val maxX = constraints.maxWidth * (echelle - 1) / 2
            val maxY = constraints.maxHeight * (echelle - 1) / 2
            val d = Offset(decalage.x.coerceIn(-maxX, maxX), decalage.y.coerceIn(-maxY, maxY))
            Image(
                image.asImageBitmap(), "Photo de l'étiquette",
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = echelle; scaleY = echelle; translationX = d.x; translationY = d.y
                },
                contentScale = ContentScale.Fit,
            )
            TextButton(onClick = fermer, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Text("✕ Fermer", color = Color.White)
            }
            if (echelle == 1f) {
                Text("Pince pour zoomer · double-touche pour agrandir", color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------- Recherche par plat

/** Tuile de catégorie, style carte de restaurant : fond sombre et profond, titre à empattements, filet doré
 *  et, en sous-titre, deux appellations conseillées pour ce plat. */
@Composable
private fun TuileCategorie(cat: RechercheParPlat.CategoriePlat, index: Int, anneeCourante: Int, modifier: Modifier, onClick: () -> Unit) {
    val degrades = listOf(
        listOf(Color(0xFF4E0F25), Color(0xFF7B1E3A)), // bordeaux
        listOf(Color(0xFF2B2627), Color(0xFF4A4244)), // anthracite
        listOf(Color(0xFF2F3A22), Color(0xFF55633C)), // olive
        listOf(Color(0xFF1B2A3D), Color(0xFF34506F)), // bleu nuit
        listOf(Color(0xFF5A3D12), Color(0xFF8F6A2A)), // ocre
        listOf(Color(0xFF35182F), Color(0xFF5E3356)), // prune
    )
    val conseil = remember(cat) {
        RechercheParPlat.chercher(cat.terme, emptyList(), anneeCourante).styles
            .flatMap { it.appellations }.map { it.nom }.distinct().take(2).joinToString(" · ")
    }
    val photo = photoPlat(cat.terme)
    Box(
        modifier.height(190.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(degrades[index % degrades.size]))
            .clickable(onClick = onClick),
    ) {
        if (photo != null) {
            Image(photo, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            // Sans photo : grande initiale en filigrane sur fond profond.
            Text(
                cat.libelle.first().toString(), color = Color.White.copy(alpha = 0.10f),
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 110.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 10.dp),
            )
        }
        // Voile sombre en bas pour lire le titre sur la photo.
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0.35f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.78f))))
        Column(Modifier.align(Alignment.BottomStart).padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(Modifier.width(22.dp).height(2.dp).background(Or))
            Text(cat.libelle, color = Color.White, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium, lineHeight = 19.sp)
            if (conseil.isNotBlank()) {
                Text(conseil, color = Or, style = MaterialTheme.typography.labelSmall, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EcranAccords(vm: VinViewModel, cave: List<BouteilleCave>) {
    var plat by rememberSaveable { mutableStateOf("") }
    val resultat = remember(plat, cave) {
        if (plat.isBlank()) null else RechercheParPlat.chercher(plat, cave, vm.anneeCourante)
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            // En-tête épuré : grand titre à empattements, filet doré, recherche arrondie.
            Column(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.width(32.dp).height(2.dp).background(Or))
                Text("Quel vin pour ton plat ?", color = Encre, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall)
                ChampRecherche(plat, { plat = it }, Modifier.fillMaxWidth(), "Un plat, un ingrédient : gigot, huîtres…", haut = 46)
            }
        }
        if (resultat == null) {
            RechercheParPlat.categories.groupBy { it.groupe }.forEach { (groupe, cats) ->
                item(key = "groupe-$groupe") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                        Text(groupe, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = Encre,
                            style = MaterialTheme.typography.titleLarge)
                        // Carrousel horizontal de grandes tuiles photo.
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(cats, key = { "cat-" + it.terme }) { cat ->
                                TuileCategorie(cat, RechercheParPlat.categories.indexOf(cat), vm.anneeCourante,
                                    Modifier.width(150.dp)) { plat = cat.terme }
                            }
                        }
                    }
                }
            }
            return@LazyColumn
        }
        if (resultat.styles.isEmpty()) {
            item { Text("Je ne connais pas ce plat. Essaie avec l'ingrédient principal : bœuf, poisson, fromage, chocolat…") }
            return@LazyColumn
        }
        if (resultat.familles.isNotEmpty()) {
            // Le principe de l'accord, comme l'expliquerait un sommelier.
            items(resultat.familles.filter { it.conseil.isNotBlank() }, key = { "conseil-" + it.nom }) { fam ->
                Column(
                    Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.large).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.width(28.dp).height(2.dp).background(Or))
                    Text(fam.nom, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(fam.conseil, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Text("Dans ta cave", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
        }
        if (resultat.dansLaCave.isEmpty()) {
            item {
                Text(
                    if (resultat.aDefaut.isEmpty()) "Aucune bouteille de ta cave ne convient vraiment. Voici quoi acheter :"
                    else "Aucune bouteille de ta cave n'est idéale. À défaut, voici celle${if (resultat.aDefaut.size > 1) "s" else ""} qui s'en rapproche${if (resultat.aDefaut.size > 1) "nt" else ""} le plus :",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        run {
            val liste = resultat.dansLaCave.ifEmpty { resultat.aDefaut }
            itemsIndexed(liste, key = { _, b -> "cave-" + b.id }) { i, b ->
                val c = b.conseil(vm.anneeCourante)
                Card(Modifier.fillMaxWidth().clickable { vm.ouvrirDepuisAccords(b) },
                    colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Miniature(b.photo, b.couleur)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(b.titre, fontWeight = FontWeight.Bold)
                            Text(listOfNotNull(b.appellation?.libelle, b.millesime?.toString()).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall)
                            Emplacement(b.rangement)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                c?.let { Pastille(it.statut, it.anneesAAttendre) }
                                b.noteSur100?.let { NoteSur100(it) }
                            }
                        }
                        Text("× ${b.quantite}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        item {
            Text("Les vins conseillés", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
        }
        items(resultat.styles.take(4), key = { "style-" + it.style.nom }) { sc ->
            Carte(sc.style.nom) {
                Text(sc.pourquoi, style = MaterialTheme.typography.bodySmall)
                Text("Par exemple : " + sc.appellations.joinToString(", ") { it.nom }, style = MaterialTheme.typography.bodyMedium)
                Text("Service : ${sc.style.temperature} °C · ${sc.style.carafage}", style = MaterialTheme.typography.bodySmall)
                val autres = sc.style.accords.map { it.plat }.filter { it !in sc.pourquoi }.take(4)
                if (autres.isNotEmpty()) {
                    Text("Ce vin va aussi avec : ${autres.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Lecture

@Composable
private fun EcranLecture(photo: Bitmap) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Image(photo.asImageBitmap(), null, Modifier.height(260.dp), contentScale = ContentScale.Fit)
        CircularProgressIndicator()
        Text("Lecture de l'étiquette…")
    }
}

// ---------------------------------------------------------------- 2e photo

@Composable
private fun EcranDeuxiemePhoto(vm: VinViewModel, etape: Ecran.DeuxiemePhoto) {
    val photo = rememberPrisePhoto { vm.completer(etape, it) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(etape.photo.asImageBitmap(), null, Modifier.height(200.dp), contentScale = ContentScale.Fit)
        val autreCote = etape.numero == 2
        Text(if (autreCote) "Photo 1 lue ✓" else "Photos 1 et 2 lues ✓", fontWeight = FontWeight.Bold)
        Text(
            if (autreCote) "Sur une bouteille ronde, le nom est souvent coupé. Tourne un peu la bouteille et photographie " +
                "l'autre côté de l'étiquette : je recolle les deux morceaux pour retrouver le nom complet."
            else "Dernière photo, facultative : la contre-étiquette (au dos). Elle donne souvent le domaine, " +
                "l'appellation, le degré et le millésime en clair.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(
            onClick = photo.appareil,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (autreCote) "Photo 2 : l'autre côté de l'étiquette" else "Photo 3 : la contre-étiquette") }
        OutlinedButton(
            onClick = photo.galerie,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Choisir la photo dans la galerie") }
        TextButton(onClick = { vm.completer(etape, null) }) { Text(if (autreCote) "Continuer avec une seule photo" else "Terminer sans contre-étiquette") }
    }
}

// ---------------------------------------------------------------- Fiche

@Composable
private fun EcranFiche(vm: VinViewModel, fiche: Ecran.Fiche) {
    var producteur by remember(fiche) { mutableStateOf(fiche.bouteille.producteur) }
    var appellation by remember(fiche) { mutableStateOf(fiche.bouteille.appellation) }
    var millesime by remember(fiche) { mutableStateOf(fiche.bouteille.millesime?.toString().orEmpty()) }
    var quantite by remember(fiche) { mutableIntStateOf(fiche.bouteille.quantite) }
    var note by remember(fiche) { mutableStateOf(fiche.bouteille.note) }
    var cepagesPerso by remember(fiche) { mutableStateOf(fiche.bouteille.cepagesPerso) }
    var vinification by remember(fiche) { mutableStateOf(fiche.bouteille.vinification) }
    var recompenses by remember(fiche) { mutableStateOf(fiche.bouteille.recompenses) }
    var degre by remember(fiche) { mutableStateOf(fiche.bouteille.degre) }
    var contenance by remember(fiche) { mutableStateOf(fiche.bouteille.contenance) }
    var secondVin by remember(fiche) { mutableStateOf(fiche.bouteille.secondVin) }
    var noteSur100 by remember(fiche) { mutableStateOf(fiche.bouteille.noteSur100?.toString().orEmpty()) }
    var boireDes by remember(fiche) { mutableStateOf(fiche.bouteille.boireDes?.toString().orEmpty()) }
    var emplacement by remember(fiche) { mutableStateOf(fiche.bouteille.emplacement) }
    var boireAvant by remember(fiche) { mutableStateOf(fiche.bouteille.boireAvant?.toString().orEmpty()) }
    var notesDomaine by remember(fiche) { mutableStateOf(fiche.bouteille.notesDomaine) }
    var couleurPerso by remember(fiche) { mutableStateOf(fiche.bouteille.couleurPerso) }
    var texteLu by remember(fiche) { mutableStateOf(fiche.bouteille.texteLu) }
    var autresNoms by remember(fiche) { mutableStateOf(fiche.autresNoms) }
    var aVerifier by remember(fiche) { mutableStateOf(fiche.aVerifier) }
    var texteVisible by remember { mutableStateOf(false) }
    var confirmerSuppression by remember { mutableStateOf(false) }
    // Fiche verrouillée par défaut ; une nouvelle bouteille s'ouvre directement en édition pour vérifier la lecture.
    var edition by remember(fiche) { mutableStateOf(fiche.nouvelle) }
    val nouvellePhoto = rememberPrisePhoto(vm::remplacerPhoto)
    // Relancer l'identification : nouvelle photo, photo de la galerie, ou relecture du texte déjà lu.
    val photoReidentif = rememberPrisePhoto { vm.reidentifier(fiche, it) }
    var menuReidentif by remember { mutableStateOf(false) }
    val reidentification by vm.reidentification.collectAsStateWithLifecycle()
    val reidentificationEnCours by vm.reidentificationEnCours.collectAsStateWithLifecycle()
    LaunchedEffect(reidentification) {
        reidentification?.let { id ->
            if (id.producteur.isNotBlank()) producteur = id.nomAvecCuvee()
            id.appellation?.let { appellation = it; couleurPerso = null }
            // Cuvée reconnue : cépages et degré complétés s'ils n'étaient pas déjà saisis.
            if (cepagesPerso.isBlank()) cepagesPerso = id.cepagesReconnus()
            if (degre.isBlank()) degre = id.degreOuBase()
            id.millesime?.let { millesime = it.toString() }
            if (id.texteLu.isNotBlank()) texteLu = id.texteLu
            autresNoms = id.autresNoms
            aVerifier = id.aVerifier()
            vm.reidentificationAppliquee()
        }
    }
    val couleurVin = couleurPerso ?: appellation?.couleur

    val annee = millesime.toIntOrNull()?.takeIf { it in 1900..vm.anneeCourante }
    /** La bouteille telle qu'elle est saisie à l'écran (sert à l'enregistrement et au calcul de garde). */
    fun aEnregistrer() = fiche.bouteille.copy(
        producteur = producteur.trim(), appellationId = appellation?.id,
        millesime = annee, quantite = quantite, note = note.trim(),
        cepagesPerso = cepagesPerso.trim(), vinification = vinification.trim(),
        recompenses = recompenses.trim(), degre = degre.trim(), contenance = contenance.trim(),
        notesDomaine = notesDomaine.trim(), couleurPerso = couleurPerso, texteLu = texteLu,
        secondVin = secondVin,
        noteSur100 = noteSur100.toIntOrNull()?.coerceIn(0, 100),
        boireDes = boireDes.toIntOrNull()?.takeIf { it in 1900..2200 },
        boireAvant = boireAvant.toIntOrNull()?.takeIf { it in 1900..2200 },
        emplacement = emplacement.trim(),
    )
    val photoChoisie by vm.photoChoisie.collectAsStateWithLifecycle()
    // Saisie en cours : photo scannée ou choisie, ou un champ différent de ce qu'il était à l'ouverture.
    val auDepart = remember(fiche) { aEnregistrer() }
    val saisieNonEnregistree = edition &&
        ((fiche.nouvelle && fiche.jpeg != null) || photoChoisie != null || aEnregistrer() != auDepart)
    var quitter by remember { mutableStateOf(false) }
    val photoInternet by vm.photoInternet.collectAsStateWithLifecycle()
    val infoPhoto by vm.infoPhoto.collectAsStateWithLifecycle()
    // Photos décodées hors du fil d'affichage : l'écran ne se fige pas à l'ouverture de la fiche.
    val photo by produceState<Bitmap?>(null, fiche, photoChoisie) {
        value = withContext(Dispatchers.IO) { Photos.charger(photoChoisie ?: fiche.jpeg, fiche.bouteille.photo, 900) }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        var zoomOuvert by remember { mutableStateOf(false) }
        photo?.let {
            Box(Modifier.fillMaxWidth().clickable { zoomOuvert = true }) {
                Image(it.asImageBitmap(), "Photo de l'étiquette", Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
                Text("Toucher pour agrandir", style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.5f), MaterialTheme.shapes.small).padding(6.dp, 2.dp),
                    color = Color.White)
            }
        }
        if (zoomOuvert) {
            // En plein écran, on recharge la photo en pleine résolution.
            val grande by produceState<Bitmap?>(null, fiche, photoChoisie) {
                value = withContext(Dispatchers.IO) { Photos.charger(photoChoisie ?: fiche.jpeg, fiche.bouteille.photo, 1600) }
            }
            grande?.let { PhotoZoomable(it) { zoomOuvert = false } }
        }
        if (!edition) {
            // ---- Fiche verrouillée : lecture seule, crayon pour passer en édition.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(producteur.ifBlank { appellation?.nom ?: "Vin sans nom" }, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                    Text(listOfNotNull(appellation?.libelle, annee?.toString()).joinToString(" · "))
                    Text("$quantite bouteille${if (quantite > 1) "s" else ""} en cave", style = MaterialTheme.typography.bodySmall)
                }
                noteSur100.toIntOrNull()?.let { NoteSur100(it, grande = true) }
            }
            if (fiche.bouteille.quantite > 0) LigneEmplacement(vm, fiche.bouteille)
            if (fiche.bouteille.quantite > 0) LienCave3D(vm, fiche.bouteille)
            var sortie by remember { mutableStateOf(false) }
            if (fiche.bouteille.quantite > 0) {
                Button(onClick = { sortie = true }, Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Encre)) {
                    Text("Sortir une bouteille de la cave")
                }
            }
            if (sortie) DialogueSortie(fiche.bouteille, fermer = { sortie = false },
                valider = { m, c, n -> vm.sortir(fiche.bouteille.id, m, c, n) })
        } else {
            // ---- Mode édition
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = nouvellePhoto.appareil,
                    label = { Text("Reprendre la photo") })
                AssistChip(onClick = nouvellePhoto.galerie,
                    label = { Text("Galerie") })
                AssistChip(onClick = { vm.chercherPhoto(fiche.codeBarres, producteur, appellation?.nom) },
                    label = { Text("Internet") })
                if (photoChoisie != null) AssistChip(onClick = vm::remettreMaPhoto, label = { Text("Photo d'origine") })
                AssistChip(onClick = { menuReidentif = true }, enabled = !reidentificationEnCours,
                    label = { Text(if (reidentificationEnCours) "Lecture en cours…" else "Relancer l'identification") })
            }
            val rechercheEnCours by vm.rechercheEnCours.collectAsStateWithLifecycle()
            if (rechercheEnCours) Text("Recherche sur Open Food Facts…", style = MaterialTheme.typography.bodySmall)
            photoInternet?.let { p ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Photo trouvée sur Internet", fontWeight = FontWeight.SemiBold)
                        Text("${p.nomProduit} · ${p.source}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = vm::utiliserPhotoInternet) { Text("Utiliser cette photo") }
                            TextButton(onClick = vm::ignorerPhotoInternet) { Text("Non merci") }
                        }
                    }
                }
            }
            infoPhoto?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            if (menuReidentif) {
                AlertDialog(
                    onDismissRequest = { menuReidentif = false },
                    title = { Text("Relancer l'identification") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Le domaine, l'appellation, la couleur et le millésime seront relus. Tu pourras encore corriger avant d'enregistrer.",
                                style = MaterialTheme.typography.bodySmall)
                            Button(onClick = {
                                menuReidentif = false
                                photoReidentif.appareil()
                            }, modifier = Modifier.fillMaxWidth()) { Text("Nouvelle photo de l'étiquette") }
                            OutlinedButton(onClick = {
                                menuReidentif = false
                                photoReidentif.galerie()
                            }, modifier = Modifier.fillMaxWidth()) { Text("Depuis une photo") }
                            OutlinedButton(onClick = { menuReidentif = false; vm.reidentifier(fiche, null) },
                                modifier = Modifier.fillMaxWidth()) { Text("↻  Relire l'étiquette déjà scannée") }
                        }
                    },
                    confirmButton = {},
                    dismissButton = { TextButton(onClick = { menuReidentif = false }) { Text("Annuler") } },
                )
            }
        }

        if (edition && fiche.nouvelle && fiche.jpeg != null) {
            Text(
                if (appellation == null) "Je n'ai pas reconnu l'appellation. Choisis-la ci-dessous."
                else "Vérifie ce que j'ai lu et corrige si besoin.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        // Exactement le calcul de la cave (BouteilleCave.conseil), appliqué à la fiche telle qu'elle est saisie.
        val enCours = aEnregistrer()
        val conseilBouteille = enCours.conseil(vm.anneeCourante)
        val ap = appellation
        val cave by vm.cave.collectAsStateWithLifecycle()
        val ceVin = fiche.bouteille.copy(producteur = producteur)
        val dejaNote = remember(cave, producteur) { Domaines.infosConnues(cave, ceVin) }

        if (edition) {
            aVerifier.phrase(couleurVin, degre, cepagesPerso, ap)?.let {
                Text(it, Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp)).padding(12.dp),
                    style = MaterialTheme.typography.bodySmall)
            }

            Carte("Le vin") {
                OutlinedTextField(producteur, { producteur = it }, Modifier.fillMaxWidth(),
                    label = { Text("Domaine / château / cuvée") }, singleLine = true)
                if (autresNoms.isNotEmpty()) {
                    Text("Autres noms lus sur l'étiquette (touche pour choisir) :", style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        autresNoms.forEach { nom -> AssistChip(onClick = { producteur = nom }, label = { Text(nom) }) }
                    }
                }
                ChoixAppellation(appellation) { appellation = it; couleurPerso = null }
                SousTitre("Couleur")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Couleur.entries.forEach { c ->
                        FilterChip(
                            selected = couleurVin == c,
                            onClick = {
                                // Même appellation dans la bonne couleur si elle existe (garde et accords justes),
                                // sinon on garde l'appellation et on corrige seulement la couleur.
                                val variante = appellation?.let { BaseAppellations.enCouleur(it, c) }
                                if (variante != null) { appellation = variante; couleurPerso = null }
                                else couleurPerso = if (appellation?.couleur == c) null else c
                            },
                            label = { Text(c.libelle) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = fondCouleurVin(c),
                                selectedContainerColor = couleurForteVin(c), selectedLabelColor = texteSurCouleurVin(c),
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    millesime, { s -> millesime = s.filter(Char::isDigit).take(4) }, Modifier.fillMaxWidth(),
                    label = { Text("Millésime") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nombre de bouteilles", Modifier.weight(1f))
                    TextButton(onClick = { if (quantite > 0) quantite-- }, Modifier.semantics { contentDescription = "Une bouteille de moins" }) { Text("−") }
                    Text("$quantite", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { quantite++ }, Modifier.semantics { contentDescription = "Une bouteille de plus" }) { Text("+") }
                }
                ChampEmplacement(emplacement, { emplacement = it }, remember(cave) { Cave.emplacements(cave) })
                SousTitre("Contenant")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Garde.contenances.sortedBy { it != "75 cl" }.forEach { c ->
                        FilterChip(
                            selected = contenance == c, onClick = { contenance = c },
                            label = { Text(if (c == "75 cl") c else "$c · ${Garde.nomContenance(c)}") },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Encre, selectedLabelColor = Color.White),
                        )
                    }
                }
            }

            Carte("La garde") {
                Text(conseilBouteille?.takeIf { it.boireAPartirDe != null && it.boireAvant != null }?.let { c ->
                    "À boire de ${c.boireAPartirDe} à ${c.boireAvant}, idéalement ${c.apogee?.first}–${c.apogee?.last}."
                } ?: "Choisis l'appellation et le millésime pour obtenir une estimation.")
                val facteur = Garde.facteurContenance(contenance)
                if (contenance in Garde.contenances && facteur != 1.0) {
                    Text(if (facteur > 1) "Un grand format vieillit plus lentement : la garde est allongée."
                        else "Une petite bouteille évolue plus vite : la garde est raccourcie.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilterChip(
                    selected = secondVin, onClick = { secondVin = !secondVin },
                    label = { Text(if (secondVin) "✓ Second vin du château (garde plus courte)" else "Second vin du château ?") },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Encre, selectedLabelColor = Color.White),
                )
                Text("Une autre date en tête (guide, caviste, RVF…) ? Elle remplace l'estimation. Une seule des deux années suffit.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(boireDes, { boireDes = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), singleLine = true,
                        label = { Text("Prêt dès (année)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(boireAvant, { boireAvant = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), singleLine = true,
                        label = { Text("À boire avant") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            }

            Carte("Mes notes") {
                OutlinedTextField(
                    noteSur100, { s -> noteSur100 = s.filter(Char::isDigit).take(3).let { t -> if ((t.toIntOrNull() ?: 0) > 100) "100" else t } },
                    Modifier.fillMaxWidth(), singleLine = true, label = { Text("Ma note (sur 100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                ChampLibre("Note perso", note, { note = it }, "Occasion, souvenir, avec qui…")
            }

            // Ouvert d'office quand le degré ou les cépages viennent de la base : c'est là qu'ils se corrigent.
            key(aVerifier) {
                Carte("Plus de détails", ouverteAuDepart = aVerifier.phrase(null, degre, cepagesPerso) != null) {
                    OutlinedTextField(degre, { degre = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Degré (ex. 13,5 %)") })
                    OutlinedTextField(cepagesPerso, { cepagesPerso = it }, Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Cépages exacts de ma bouteille") })
                    ChampLibre("Vinification", vinification, { vinification = it }, "Ex. vendanges manuelles, élevage 12 mois en fût…")
                    ChampLibre("Récompenses", recompenses, { recompenses = it }, "Ex. 94/100 RVF, 1 étoile Guide RVF…")
                    ChampLibre("Le domaine", notesDomaine, { notesDomaine = it }, "Ce que tu sais du domaine : terroir, vigneron, étoiles…")
                    if (notesDomaine.isBlank() && dejaNote != null) {
                        OutlinedButton(onClick = { notesDomaine = dejaNote.notesDomaine }, modifier = Modifier.fillMaxWidth()) {
                            Text("Reprendre les infos notées sur « ${libelleVin(dejaNote)} »", color = Encre)
                        }
                    }
                }
            }
        } else {
            conseilBouteille?.let { ResumeGarde(it) }
            // Qualité de l'année (sauf si une fenêtre de garde a été saisie à la main, qui l'emporte).
            if (enCours.boireDes == null || enCours.boireAvant == null) {
                enCours.infoMillesime?.let { info ->
                    Text(info.phrase, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            conseilBouteille?.let { c -> CourbeApogee(c, annee ?: enCours.boireDes ?: vm.anneeCourante, vm.anneeCourante) }
            CarteDegustations(fiche.bouteille) { vm.annulerDerniereSortie(fiche.bouteille.id) }

            // ---- Rubriques repliables, sur le modèle des fiches de vin des guides.
            val conseil = conseilBouteille
            val evolue = conseil?.statut in setOf(StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE)

            Carte("Les détails", ouverteAuDepart = false) {
                SousTitre("Le vin")
                if (ap != null) {
                    Text("${ap.nom} ${(couleurVin ?: ap.couleur).libelle.lowercase()} (${ap.region}). ${ap.style.nom}. ${ap.style.gout?.bouche.orEmpty()}")
                    conseil?.let { Text(it.explication, style = MaterialTheme.typography.bodySmall) }
                } else {
                    Text("Choisis l'appellation pour obtenir la description.", style = MaterialTheme.typography.bodySmall)
                }
                SousTitre("La vinification")
                TexteOuVide(vinification)
                SousTitre("Récompenses")
                TexteOuVide(recompenses)
                SousTitre("Note perso")
                TexteOuVide(note)
            }

            Carte("La fiche technique", ouverteAuDepart = true) {
                LigneTechnique("Millésime", 0, annee?.toString() ?: "—")
                LigneTechnique("Pays", 1, ap?.pays ?: "—")
                LigneTechnique("Région", 2, ap?.region ?: "—")
                LigneTechnique("Type", 3, ap?.style?.nom ?: "—")
                LigneTechnique("Couleur", 4, couleurVin?.libelle ?: "—")
                LigneTechnique("Appellation", 5, ap?.nom ?: "—")
                LigneTechnique("Cépage", 6, cepagesPerso.ifBlank { ap?.composition ?: "—" })
                LigneTechnique("Température", 7, ap?.let { "À servir entre ${it.style.temperature.replace("-", " et ")} °C" } ?: "—")
                LigneTechnique("Carafage", 8, ap?.style?.carafage ?: "—")
                LigneTechnique("Garde", 9, conseil?.let { c ->
                    if (c.boireAPartirDe != null && c.boireAvant != null) "De ${c.boireAPartirDe} à ${c.boireAvant} (idéal ${c.apogee?.first}–${c.apogee?.last})"
                    else "${ap?.debut}–${ap?.fin} ans après le millésime"
                } ?: "—")
                LigneTechnique("Degré alcoolique", 10, degre.ifBlank { "—" })
                LigneTechnique("Contenance", 11, contenance.ifBlank { "—" })
            }

            if (ap != null) {
                val gout = ap.style.gout
                Carte("La dégustation", ouverteAuDepart = false) {
                    SousTitre("L'œil")
                    Text(robeAttendue(couleurVin ?: ap.couleur, evolue))
                    if (gout != null) {
                        SousTitre("Le nez")
                        Text(
                            if (evolue && gout.evolue.any { it != "—" }) "Avec l'âge : ${gout.evolue.joinToString(", ")}. Encore un peu de ${gout.jeune.take(2).joinToString(" et ")}."
                            else "Jeune : ${gout.jeune.joinToString(", ")}." +
                                (if (gout.evolue.any { it != "—" }) " Avec l'âge viendront : ${gout.evolue.joinToString(", ")}." else ""),
                        )
                        SousTitre("La bouche")
                        Text(gout.bouche)
                    }
                    Text("Description typique de l'appellation, pas propre à ce domaine.", style = MaterialTheme.typography.bodySmall)
                }

                Carte("Les accords mets et vins", ouverteAuDepart = false) {
                    ap.style.accords.forEach {
                        Text("• ${it.plat}", fontWeight = FontWeight.SemiBold)
                        Text(it.pourquoi, style = MaterialTheme.typography.bodySmall)
                    }
                    if (ap.style.aEviter.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("À éviter : ${ap.style.aEviter.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            val autresDuDomaine = remember(cave, producteur) { Domaines.autresVins(cave, ceVin) }
            Carte("Le domaine", ouverteAuDepart = false) {
                Text(producteur.ifBlank { "Domaine non renseigné" }, fontWeight = FontWeight.SemiBold)
                if (notesDomaine.isBlank() && dejaNote != null) {
                    // Rien de noté sur ce vin, mais le domaine est déjà décrit sur un autre de ses vins.
                    Text(dejaNote.notesDomaine)
                    Text("Noté sur « ${libelleVin(dejaNote)} »", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    TexteOuVide(notesDomaine)
                }
                if (autresDuDomaine.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Autres vins du domaine dans ta cave", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    autresDuDomaine.forEach { Text("• ${libelleVin(it)}", style = MaterialTheme.typography.bodySmall) }
                }
            }

            // Recherche sur Internet : la page de résultats s'ouvre dans le navigateur
            // (où l'utilisateur est déjà connecté à ses sites, RVF compris). L'appli ne lit aucun site elle-même.
            val texteInternet = RechercheInternet.texteBouteille(producteur, ap?.nom, millesime)
            if (texteInternet.isNotBlank()) Carte("Sur Internet", ouverteAuDepart = false) {
                val contexte = LocalContext.current
                Text("Avis, notes, cote et prix pour « $texteInternet ».",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                RechercheInternet.pourBouteille(texteInternet).chunked(2).forEach { ligne ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ligne.forEach { lien ->
                            OutlinedButton(onClick = { ouvrirLien(contexte, lien.url) }, modifier = Modifier.weight(1f)) {
                                Text(lien.libelle, color = Encre, maxLines = 1)
                            }
                        }
                    }
                }
            }
            // Contenant et service, en bas de chaque fiche.
            Garde.service(contenance)?.let { (verres, personnes) ->
                Row(
                    Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.large).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(44.dp).background(Encre, CircleShape), contentAlignment = Alignment.Center) {
                        Text(contenance.substringBefore(" ").substringBefore(","), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${Garde.nomContenance(contenance)} · $contenance", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                        Text("Environ $verres verres, de quoi servir $personnes personne${if (personnes > 1) "s" else ""} à table",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        // Infos du domaine modifiées : on propose de les recopier sur les autres vins du même domaine.
        var recopieDomaine by remember { mutableStateOf<Pair<BouteilleCave, List<BouteilleCave>>?>(null) }
        fun enregistrerPuisProposer(b: BouteilleCave) {
            val modifiees = fiche.nouvelle || b.notesDomaine != fiche.bouteille.notesDomaine.trim()
            val cibles = if (modifiees) Domaines.aRecopier(vm.cave.value, b) else emptyList()
            if (cibles.isEmpty()) vm.enregistrer(fiche, b) else recopieDomaine = b to cibles
        }
        recopieDomaine?.let { (b, cibles) ->
            var choisis by remember(cibles) { mutableStateOf(cibles.map { it.id }.toSet()) }
            AlertDialog(
                onDismissRequest = { recopieDomaine = null },
                title = { Text("Infos du domaine") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text("Recopier ce que tu as noté sur le domaine dans ses autres vins ?")
                        Spacer(Modifier.height(8.dp))
                        cibles.forEach { c ->
                            Row(Modifier.fillMaxWidth().clickable {
                                choisis = if (c.id in choisis) choisis - c.id else choisis + c.id
                            }, verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(c.id in choisis, { choisis = if (it) choisis + c.id else choisis - c.id })
                                Column {
                                    Text(libelleVin(c))
                                    if (c.notesDomaine.isNotBlank()) Text("Remplace ce qui y est noté",
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { recopieDomaine = null; vm.enregistrer(fiche, b, recopierDomaineSur = choisis) },
                        enabled = choisis.isNotEmpty()) {
                        Text(if (choisis.size > 1) "Recopier sur ${choisis.size} vins" else "Recopier")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recopieDomaine = null; vm.enregistrer(fiche, b) }) { Text("Seulement ce vin") }
                },
            )
        }
        var doublon by remember { mutableStateOf<BouteilleCave?>(null) }
        doublon?.let { d ->
            AlertDialog(
                onDismissRequest = { doublon = null },
                title = { Text("Déjà dans ta cave") },
                text = {
                    Text("« ${d.titre} » ${listOfNotNull(d.appellation?.libelle, d.millesime?.toString()).joinToString(" · ")} " +
                        "est déjà en cave (${d.quantite} bouteille${if (d.quantite > 1) "s" else ""}). Tu l'as peut-être déjà scannée.")
                },
                confirmButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        Button(onClick = { doublon = null; vm.ajouterADoublon(d, quantite, emplacement) }) {
                            Text("Ajouter ${maxOf(1, quantite)} à la quantité")
                        }
                        TextButton(onClick = { doublon = null; enregistrerPuisProposer(aEnregistrer()) }) {
                            Text("C'est un autre vin : créer une fiche")
                        }
                        TextButton(onClick = { doublon = null; vm.allerALaCave() }) { Text("Annuler l'ajout") }
                    }
                },
            )
        }
        // Le bouton 💾 est dans la barre du haut, à droite (à l'opposé de « Retour »).
        val enregistrerFiche: () -> Unit = {
            val b = aEnregistrer()
            val d = if (fiche.nouvelle) Cave.doublon(vm.cave.value, b) else null
            if (d != null) doublon = d else enregistrerPuisProposer(b)
        }
        SideEffect {
            vm.actionEnregistrer = if (edition) enregistrerFiche else null
            vm.actionModifier = if (!edition) ({ edition = true }) else null
            vm.demanderAvantDeQuitter = if (saisieNonEnregistree) ({ quitter = true }) else null
        }
        DisposableEffect(Unit) {
            onDispose { vm.actionEnregistrer = null; vm.actionModifier = null; vm.demanderAvantDeQuitter = null }
        }
        if (quitter) {
            AlertDialog(
                onDismissRequest = { quitter = false },
                title = { Text(if (fiche.nouvelle) "Enregistrer cette bouteille\u00A0?" else "Enregistrer tes modifications\u00A0?") },
                text = { Text(if (fiche.nouvelle) "Elle n'est pas encore dans ta cave." else "Elles seront perdues si tu quittes la fiche maintenant.") },
                confirmButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        Button(
                            onClick = { quitter = false; enregistrerFiche() },
                            colors = ButtonDefaults.buttonColors(containerColor = Encre, contentColor = Color.White),
                        ) { Text("Enregistrer") }
                        TextButton(onClick = { quitter = false; vm.retour() }) {
                            Text("Quitter sans enregistrer", color = MaterialTheme.colorScheme.error)
                        }
                        TextButton(onClick = { quitter = false }) { Text("Continuer la saisie", color = Encre) }
                    }
                },
            )
        }

        if (edition) {
            OutlinedButton(onClick = { vm.annulerEdition(fiche) }, modifier = Modifier.fillMaxWidth()) {
                Text("Annuler les modifications")
            }
            if (!fiche.nouvelle) {
                TextButton(onClick = { confirmerSuppression = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Retirer de la cave", color = MaterialTheme.colorScheme.error)
                }
            }
        } else {
            OutlinedButton(onClick = { edition = true }, modifier = Modifier.fillMaxWidth()) { Text("Modifier la fiche") }
        }

        if (texteLu.isNotBlank()) {
            TextButton(onClick = { texteVisible = !texteVisible }) {
                Text(if (texteVisible) "Masquer le texte lu" else "Voir le texte lu sur l'étiquette")
            }
            if (texteVisible) Text(texteLu, style = MaterialTheme.typography.bodySmall)
        }

    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text("Retirer ce vin ?") },
            text = { Text("La fiche et la photo seront supprimées. Pour noter une bouteille bue, utilise plutôt « − ».") },
            confirmButton = { TextButton(onClick = { vm.supprimer(fiche.bouteille) }) { Text("Retirer") } },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoixAppellation(actuelle: Appellation?, onChoix: (Appellation) -> Unit) {
    var saisie by remember(actuelle) { mutableStateOf(actuelle?.libelle.orEmpty()) }
    var ouvert by remember { mutableStateOf(false) }
    val suggestions = remember(saisie) {
        if (saisie == actuelle?.libelle) BaseAppellations.rechercher(actuelle.nom) else BaseAppellations.rechercher(saisie)
    }
    ExposedDropdownMenuBox(expanded = ouvert, onExpandedChange = { ouvert = it }) {
        OutlinedTextField(
            value = saisie,
            onValueChange = { saisie = it; ouvert = true },
            label = { Text("Appellation") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable),
        )
        ExposedDropdownMenu(expanded = ouvert && suggestions.isNotEmpty(), onDismissRequest = { ouvert = false }) {
            suggestions.forEach { ap ->
                DropdownMenuItem(
                    text = { Text("${ap.libelle} · ${ap.region}") },
                    onClick = { onChoix(ap); saisie = ap.libelle; ouvert = false },
                )
            }
        }
    }
}

/** Réponse à la question principale, toujours visible : faut-il l'ouvrir ou attendre ? */
@Composable
private fun ResumeGarde(conseil: ConseilGarde) {
    val titre = when (conseil.statut) {
        StatutGarde.TROP_JEUNE -> "${conseil.statut.libelle} encore ${conseil.anneesAAttendre} an${if (conseil.anneesAAttendre > 1) "s" else ""}"
        StatutGarde.INCONNU -> "Ajoute le millésime pour savoir quand l'ouvrir"
        else -> conseil.statut.libelle
    }
    Row(
        Modifier.fillMaxWidth().background(DegradeVin, MaterialTheme.shapes.large).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).background(couleurStatut(conseil.statut), CircleShape))
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(titre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            if (conseil.boireAPartirDe != null && conseil.boireAvant != null) {
                Text("À boire de ${conseil.boireAPartirDe} à ${conseil.boireAvant}, idéalement ${conseil.apogee?.first}–${conseil.apogee?.last}",
                    color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
private fun SousTitre(texte: String) {
    Text(texte, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun LigneTechnique(libelle: String, index: Int, valeur: String) {
    Row(
        Modifier.fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 8.dp),
    ) {
        Text("• $libelle", Modifier.width(120.dp), fontWeight = FontWeight.SemiBold)
        Text(valeur, Modifier.weight(1f))
    }
    HorizontalDivider(color = Color(0xFFEFE8E2))
}

/** « Domaine Gayda · Pays d'Oc rouge · 2022 », pour citer un vin de la cave. */
private fun libelleVin(b: BouteilleCave): String =
    listOfNotNull(b.titre, b.appellation?.libelle, b.millesime?.toString()).joinToString(" · ")

@Composable
private fun TexteOuVide(valeur: String) {
    if (valeur.isNotBlank()) Text(valeur)
    else Text("Non renseigné", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Champ de texte libre, sur plusieurs lignes. */
@Composable
private fun ChampLibre(libelle: String, valeur: String, onChange: (String) -> Unit, exemple: String) {
    OutlinedTextField(valeur, onChange, Modifier.fillMaxWidth(), label = { Text(libelle) },
        placeholder = { Text(exemple, style = MaterialTheme.typography.bodySmall) })
}

@Composable
private fun Carte(
    titre: String,
    /** null : carte toujours ouverte ; sinon carte repliable avec +/−, ouverte ou non au départ. */
    ouverteAuDepart: Boolean? = null,
    fond: Color? = null,
    contenu: @Composable ColumnScope.() -> Unit,
) {
    var ouverte by rememberSaveable(titre) { mutableStateOf(ouverteAuDepart ?: true) }
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = fond ?: Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (ouverteAuDepart == null) {
                Text(titre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre)
            } else {
                Row(Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .clickable(role = Role.Button) { ouverte = !ouverte }
                    .semantics { stateDescription = if (ouverte) "Ouvert" else "Fermé" }, verticalAlignment = Alignment.CenterVertically) {
                    Text(titre, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre)
                    Box(Modifier.padding(start = 8.dp).size(32.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape), contentAlignment = Alignment.Center) {
                        Text(if (ouverte) "−" else "+", style = MaterialTheme.typography.titleLarge, color = Encre)
                    }
                }
            }
            if (ouverte) contenu()
        }
    }
}

@Composable
private fun EcranErreur(message: String, retour: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message)
        Button(onClick = retour) { Text("Retour à la cave") }
    }
}

/**
 * Photo d'une catégorie de plat, intégrée à l'appli (dossier assets/plats, nom = terme sans espaces),
 * ou null s'il n'y en a pas encore : la tuile garde alors son fond profond.
 */
@Composable
private fun photoPlat(terme: String): androidx.compose.ui.graphics.ImageBitmap? {
    val context = LocalContext.current
    return remember(terme) {
        runCatching {
            context.assets.open("plats/${terme.replace(' ', '_')}.jpg").use {
                android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap()
            }
        }.getOrNull()
    }
}

/** Ouvre une adresse dans le navigateur du téléphone ; runCatching : pas de plantage si aucun navigateur. */
private fun ouvrirLien(contexte: android.content.Context, url: String) {
    runCatching { contexte.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
}
