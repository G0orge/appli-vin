package fr.fredo.vin.ui

import android.graphics.Paint
import android.graphics.Typeface
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import fr.fredo.vin.core.Clayette
import fr.fredo.vin.core.Facette
import fr.fredo.vin.core.FiltreGarde
import fr.fredo.vin.core.Peintre
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.SceneCave
import fr.fredo.vin.core.Teinte
import kotlin.math.ceil
import androidx.compose.ui.graphics.Canvas as Toile

private fun pluriel(n: Int, mot: String, motPluriel: String = mot + "s") = if (n > 1) motPluriel else mot

// ---------------------------------------------------------------- Dessin

private fun DrawScope.remplir(f: Facette, alpha: Float, joint: Boolean) {
    val chemin = Path().apply {
        moveTo(f.x[0], f.y[0])
        for (i in 1 until f.x.size) lineTo(f.x[i], f.y[i])
        close()
    }
    val couleur = Color(0xFF000000.toInt() or f.couleur)
    drawPath(chemin, couleur, alpha)
    // Un trait de la même couleur cache la jointure entre deux facettes voisines.
    if (joint) drawPath(chemin, couleur, style = Stroke(1.2f))
}

/** Une image de bouteille par teinte et par sens, refaite quand la cave tourne ou change de taille. */
private class ImagesBouteilles(private val scene: SceneCave) {
    private val images = mutableMapOf<Pair<Teinte, Boolean>, ImageBitmap>()
    private var version = -1

    fun de(teinte: Teinte, culot: Boolean): ImageBitmap {
        if (version != scene.version) { images.clear(); version = scene.version }
        return images.getOrPut(teinte to culot) {
            val cote = 2 * ceil(scene.rayonImage).toInt()
            ImageBitmap(cote, cote).also { image ->
                CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Toile(image), androidx.compose.ui.geometry.Size(cote.toFloat(), cote.toFloat())) {
                    drawContext.transform.translate(cote / 2f, cote / 2f)
                    scene.facettes(teinte, culot).forEach { remplir(it, 1f, joint = true) }
                }
            }
        }
    }
}

/**
 * La cave en 3D : tourne quand on glisse le doigt sur le côté, s'anime tant que quelque chose bouge.
 * [cle] change quand le contenu de la scène change ; [surPlace] reçoit la place touchée (null : à côté).
 */
@Composable
private fun VueCave(scene: SceneCave, description: String, cle: Any, surPlace: ((Place?) -> Unit)?, montrer: SceneCave.() -> Unit) {
    val contexte = LocalContext.current
    val densite = LocalDensity.current
    val sansAnimation = remember { Settings.Global.getFloat(contexte.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val images = remember(scene) { ImagesBouteilles(scene) }
    val ecriture = remember(densite) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF6B5359.toInt(); textSize = with(densite) { 13.dp.toPx() }; typeface = Typeface.DEFAULT_BOLD
        }
    }
    var image by remember { mutableIntStateOf(0) }
    val action by rememberUpdatedState(surPlace)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val largeur = constraints.maxWidth.toFloat()
        // Avant de mesurer la hauteur : elle dépend du casier montré.
        remember(scene, cle, largeur) { scene.montrer(); if (scene.largeur != largeur) scene.dimensionner(largeur); cle }
        LaunchedEffect(scene, cle, largeur) {
            if (sansAnimation) { scene.terminer(); image++; return@LaunchedEffect }
            var avant = 0L
            var bouge = true
            while (bouge) withFrameNanos { t ->
                bouge = scene.avancer(if (avant == 0L) 16f else ((t - avant) / 1e6f).coerceIn(1f, 60f))
                avant = t
                image++
            }
        }
        Canvas(
            Modifier.fillMaxWidth().height(with(densite) { scene.hauteur.toDp() })
                .semantics { contentDescription = description }
                .pointerInput(scene) { detectTapGestures { action?.invoke(scene.toucher(it.x, it.y)) } }
                .pointerInput(scene) {
                    detectHorizontalDragGestures { geste, dx -> geste.consume(); scene.tourner(dx / density * 0.35f); image++ }
                },
        ) {
            image // Relu à chaque image de l'animation.
            scene.dessiner(object : Peintre {
                override fun forme(f: Facette, alpha: Float) = remplir(f, alpha, joint = false)
                override fun bouteille(teinte: Teinte, culot: Boolean, x: Float, y: Float, alpha: Float) {
                    val i = images.de(teinte, culot)
                    drawImage(i, Offset(x - i.width / 2f, y - i.height / 2f), alpha)
                }
                override fun texte(texte: String, x: Float, y: Float, alpha: Float) {
                    ecriture.alpha = (alpha * 255).toInt()
                    drawContext.canvas.nativeCanvas.drawText(texte, x, y - (ecriture.ascent() + ecriture.descent()) / 2, ecriture)
                }
            })
        }
    }
}

// ---------------------------------------------------------------- Écran

/** Sur la fiche d'un vin : le retrouver dans la cave en 3D, ou lui donner une place. */
@Composable
fun LienCave3D(vm: VinViewModel, b: BouteilleCave) {
    val casiers by vm.casiers.collectAsStateWithLifecycle()
    if (casiers.isEmpty()) return
    val rangee = Casiers.aRanger(b, casiers) < b.quantite
    OutlinedButton(onClick = { vm.montrerDansCave3D(b) }, Modifier.fillMaxWidth()) {
        Icon(Icons.Outlined.ViewInAr, contentDescription = null, tint = Encre, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (rangee) "Voir dans la cave 3D" else "Ranger dans la cave 3D", color = Encre)
    }
}

@Composable
private fun Puce(texte: String, choisie: Boolean, action: () -> Unit) = FilterChip(
    selected = choisie, onClick = action, label = { Text(texte) }, shape = CircleShape,
    colors = FilterChipDefaults.filterChipColors(containerColor = Color.White, selectedContainerColor = Encre, selectedLabelColor = Color.White),
)

@Composable
fun EcranCave3D(vm: VinViewModel, cave: List<BouteilleCave>) {
    val casiers by vm.casiers.collectAsStateWithLifecycle()
    val e = vm.vue3D
    e.brouillon?.let { ConstructionCasier(vm, cave, casiers, it); return }
    if (casiers.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Icon(Icons.Outlined.ViewInAr, contentDescription = null, tint = Encre, modifier = Modifier.size(72.dp))
            Text("Construis ta cave, puis range chaque bouteille à sa place.", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Button(onClick = { e.brouillon = vm.nouveauCasier("Ma cave") }) { Text("Construire ma cave") }
        }
        return
    }

    val casier = casiers.firstOrNull { it.id == e.casier } ?: casiers.first()
    val occupants = remember(cave, casier) { Casiers.occupants(cave, casier) }
    // Bouteille sortie ou déplacée entre-temps : plus rien n'est choisi.
    val choisie = e.choisie?.takeIf { it in occupants }
    val choisi = choisie?.let(occupants::get)
    val deplacement = e.deplacement && choisi != null
    val aPlacer = cave.firstOrNull { it.id == e.aPlacer && Casiers.aRanger(it, casiers) > 0 }
    val cherches = remember(cave, e.recherche, e.filtre) { Casiers.cherches(cave, e.recherche, e.filtre, vm.anneeCourante) }
    val ids = when {
        aPlacer != null -> setOf(aPlacer.id)
        choisi != null -> setOf(choisi.id)
        else -> cherches?.map { it.id }?.toSet()
    }
    val lot = e.lot
    fun trouvees(c: Casier) = if (lot.isNotEmpty()) lot.filter(c::contient).toSet() else Casiers.occupants(cave, c).filterValues { ids != null && it.id in ids }.keys
    val visees = if (ids == null && lot.isEmpty()) null else trouvees(casier)
    var listeOuverte by remember { mutableStateOf(false) }
    var placeVide by remember { mutableStateOf<Place?>(null) }
    var sortie by remember { mutableStateOf<Pair<BouteilleCave, Place>?>(null) }

    /** Si le casier affiché n'a aucune bouteille cherchée, montre le premier qui en a une. */
    fun chercher(recherche: String, filtre: FiltreGarde?) {
        e.reposer(); e.recherche = recherche; e.filtre = filtre
        val trouves = Casiers.cherches(cave, recherche, filtre, vm.anneeCourante)?.map { it.id }?.toSet() ?: return
        fun contient(c: Casier) = Casiers.occupants(cave, c).values.any { it.id in trouves }
        if (!contient(casier)) casiers.firstOrNull(::contient)?.let { e.casier = it.id }
    }

    fun toucher(p: Place?) {
        if (p != null && lot.isNotEmpty()) e.reposer()
        when {
            p == null -> if (aPlacer == null && !deplacement) e.choisie = null
            aPlacer != null -> if (p !in occupants) vm.placer(aPlacer.id, p)
            deplacement -> if (p !in occupants) { vm.deplacer(choisie!!, p); e.choisie = p; e.deplacement = false }
            p in occupants -> { e.deplacement = false; e.choisie = if (choisie == p) null else p }
            else -> { e.choisie = null; placeVide = p; listeOuverte = true }
        }
    }

    val scene = rememberScene()
    val defilement = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp)) {
            ChampRecherche(e.recherche, { chercher(it, e.filtre) }, Modifier.fillMaxWidth(), "Où est mon vin ?")
            Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                FiltreGarde.entries.forEach { f -> Puce(f.libelle, e.filtre == f) { chercher(e.recherche, if (e.filtre == f) null else f) } }
            }
            if (casiers.size > 1) Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                casiers.forEach { c ->
                    val n = if (ids == null && lot.isEmpty()) 0 else trouvees(c).size
                    Puce(if (n > 0) "${c.nom} ($n)" else c.nom, c.id == casier.id) {
                        if (c.id != casier.id) { e.casier = c.id; if (aPlacer == null && lot.isEmpty()) e.reposer() }
                    }
                }
            }
        }
        // Hauteur connue de la zone visible : sert à faire défiler jusqu'à la bouteille touchée.
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val visible = constraints.maxHeight
            var hautScene by remember { mutableIntStateOf(0) }
            LaunchedEffect(choisie, visible) {
                if (choisie == null) return@LaunchedEffect
                val y = hautScene + scene.positionY(choisie).toInt()
                val marge = visible / 5
                if (y < defilement.value + marge || y > defilement.value + visible - marge) defilement.animateScrollTo(maxOf(0, y - visible / 2))
            }
            Column(Modifier.fillMaxSize().verticalScroll(defilement).padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
                Column(Modifier.fillMaxWidth().onHauteur { hautScene = it }) {
                    val reste = cave.sumOf { Casiers.aRanger(it, casiers) }
                    if (aPlacer == null && choisi == null && lot.isEmpty()) {
                        if (cherches != null) {
                            val rangees = casiers.sumOf { trouvees(it).size }
                            val sansPlace = cherches.sumOf { Casiers.aRanger(it, casiers) }
                            Text(when {
                                cherches.isEmpty() -> "Aucun vin ne correspond."
                                rangees == 0 -> "$sansPlace ${pluriel(sansPlace, "bouteille trouvée", "bouteilles trouvées")}, sans place dans la cave 3D."
                                else -> "$rangees ${pluriel(rangees, "bouteille")} en vert" + if (sansPlace > 0) ", $sansPlace sans place." else "."
                            }, Modifier.padding(vertical = 8.dp), fontWeight = FontWeight.Bold, color = Color(0xFF0F6B40))
                        } else if (reste > 0) OutlinedButton(onClick = { placeVide = null; listeOuverte = true }, Modifier.fillMaxWidth()) {
                            Text("$reste ${pluriel(reste, "bouteille")} à ranger", color = Encre)
                        }
                    }
                }
                VueCave(
                    scene, "${casier.nom} en 3D : ${occupants.size} ${pluriel(occupants.size, "bouteille")} sur ${casier.capacite} places" +
                        if (visees != null) ", ${visees.size} en vert" else "",
                    listOf(casier, occupants.mapValues { it.value.couleur }, visees, choisie, aPlacer != null, deplacement),
                    // Refaite à chaque passage : « ::toucher » serait jugée identique et garderait l'ancien état de l'écran.
                    @DontMemoize { p -> toucher(p) },
                ) {
                    montrer(casier, occupants.mapValues { Teinte.de(it.value.couleur) }, visees, choisie, aPlacer != null || deplacement)
                }
                Text("Glisse le doigt pour tourner la cave.", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                    OutlinedButton(onClick = { e.reposer(); e.brouillon = casier }) { Text("Modifier ce casier", color = Encre) }
                    OutlinedButton(onClick = { e.reposer(); e.brouillon = vm.nouveauCasier("Casier ${casiers.size + 1}") }) { Text("Ajouter un casier", color = Encre) }
                }
            }
        }
        if (aPlacer != null || choisi != null || lot.isNotEmpty()) Card(
            Modifier.fillMaxWidth().padding(12.dp), shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        ) {
            Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
                if (aPlacer != null) {
                    val n = Casiers.aRanger(aPlacer, casiers)
                    Text(aPlacer.titre, fontWeight = FontWeight.Bold)
                    val libres = Casiers.libres(cave, casiers)
                    Text(when {
                        libres == 0 -> "Ta cave est pleine. Ajoute un casier, ou des couches à une rangée."
                        n > 1 && !e.uneParUne -> "$n bouteilles à ranger. Touche une place verte : elles se rangent toutes à partir de là."
                        else -> "Touche une place verte. Encore $n ${pluriel(n, "bouteille")} à ranger."
                    }, style = MaterialTheme.typography.bodySmall)
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (libres > 0) Button(onClick = { vm.rangerLot(aPlacer.id) }) { Text("Choisir pour moi") }
                        if (libres > 0 && n > 1) OutlinedButton(onClick = { e.uneParUne = !e.uneParUne }) { Text(if (e.uneParUne) "Toutes ensemble" else "Une par une", color = Encre) }
                        OutlinedButton(onClick = e::reposer) { Text("Terminé", color = Encre) }
                    }
                } else if (lot.isNotEmpty()) {
                    Text("${lot.size} ${pluriel(lot.size, "bouteille rangée", "bouteilles rangées")}", fontWeight = FontWeight.Bold)
                    cave.firstOrNull { it.id == e.lotVin }?.let {
                        Text("${it.titre} : ${Casiers.description(lot.toList(), casiers)}.", style = MaterialTheme.typography.bodySmall)
                    }
                    val sansPlace = cave.filter { e.lotVin == null || it.id == e.lotVin }.sumOf { Casiers.aRanger(it, casiers) }
                    if (sansPlace > 0) Text("$sansPlace ${pluriel(sansPlace, "bouteille reste", "bouteilles restent")} à ranger, faute de place ici.",
                        style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = e::reposer) { Text("OK") }
                        OutlinedButton(onClick = vm::annulerLot) { Text("Annuler", color = Encre) }
                    }
                } else if (choisi != null) {
                    BouteilleChoisie(vm, choisi, casier, choisie, visees.orEmpty().size, deplacement) { sortie = choisi to choisie }
                }
            }
        }
    }
    if (listeOuverte) ListeARanger(cave, casiers, placeVide, { listeOuverte = false }, { listeOuverte = false; vm.rangerTout() }) { b ->
        listeOuverte = false
        e.reposer()
        e.aPlacer = b.id
        placeVide?.let { vm.placer(b.id, it) }
    }
    sortie?.let { (b, place) ->
        DialogueSortie(b, fermer = { sortie = null }, valider = { m, c, n -> vm.sortir(b.id, m, c, n, place) })
    }
}

/** Hauteur, en pixels, de ce qui est placé au-dessus de la cave. */
private fun Modifier.onHauteur(change: (Int) -> Unit) = this.then(
    Modifier.layout { mesurable, contraintes ->
        val p = mesurable.measure(contraintes)
        change(p.height)
        layout(p.width, p.height) { p.place(0, 0) }
    },
)

@Composable
private fun rememberScene(): SceneCave {
    val densite = LocalDensity.current.density
    return remember(densite) { SceneCave(densite) }
}

@Composable
private fun BouteilleChoisie(vm: VinViewModel, b: BouteilleCave, casier: Casier, place: Place, enVert: Int, deplacement: Boolean, sortir: () -> Unit) {
    val e = vm.vue3D
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(b.titre, fontWeight = FontWeight.Bold)
            Text(listOfNotNull(b.appellation?.nom, b.millesime?.toString()).joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(casier.nomPlace(place) +
                if (enVert > 1) " · $enVert bouteilles de ce vin ici" else "", style = MaterialTheme.typography.bodySmall)
        }
        b.conseil(vm.anneeCourante)?.let { Pastille(it.statut, it.anneesAAttendre) }
    }
    if (deplacement) Text("Touche la nouvelle place, en vert.", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
        if (deplacement) {
            OutlinedButton(onClick = { vm.liberer(place); e.reposer() }) { Text("Enlever de sa place", color = Encre) }
            OutlinedButton(onClick = { e.deplacement = false }) { Text("Annuler", color = Encre) }
        } else {
            Button(onClick = { vm.ouvrirDepuisCave3D(b) }) { Text("Voir la fiche") }
            OutlinedButton(onClick = { e.deplacement = true }) { Text("Déplacer", color = Encre) }
            OutlinedButton(onClick = sortir) { Text("Sortir", color = Encre) }
        }
    }
}

/** Vins à ranger ; si une place vide a été touchée ([place]), les bouteilles du vin choisi se rangent à partir d'elle. */
@Composable
private fun ListeARanger(cave: List<BouteilleCave>, casiers: List<Casier>, place: Place?, fermer: () -> Unit, toutRanger: () -> Unit, choisir: (BouteilleCave) -> Unit) {
    val vins = remember(cave, casiers) { cave.filter { Casiers.aRanger(it, casiers) > 0 }.sortedBy { it.titre } }
    AlertDialog(
        onDismissRequest = fermer,
        title = { Text(if (place != null) "Quel vin ranger ici ?" else "Quel vin ranger ?") },
        text = {
            if (vins.isEmpty()) Text("Toutes tes bouteilles ont déjà une place.")
            else LazyColumn {
                if (place == null && vins.size > 1 && Casiers.libres(cave, casiers) > 0) item {
                    Button(onClick = toutRanger, Modifier.fillMaxWidth()) { Text("Tout ranger pour moi") }
                }
                items(vins, key = { it.id }) { b ->
                    Column(Modifier.fillMaxWidth().clickable { choisir(b) }.padding(vertical = 10.dp)) {
                        Text(b.titre, fontWeight = FontWeight.SemiBold)
                        Text(listOfNotNull(b.appellation?.nom, b.millesime?.toString(), "${Casiers.aRanger(b, casiers)} à ranger").joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = fermer) { Text(if (vins.isEmpty()) "OK" else "Annuler") } },
    )
}

// ---------------------------------------------------------------- Construction d'un casier

@Composable
private fun ConstructionCasier(vm: VinViewModel, cave: List<BouteilleCave>, casiers: List<Casier>, casier: Casier) {
    val e = vm.vue3D
    val existant = casiers.firstOrNull { it.id == casier.id }
    val occupants = remember(cave, casier) { Casiers.occupants(cave, casier) }
    var supprimer by remember { mutableStateOf(false) }
    /** Rangée que l'on règle ; null : toutes à la fois. */
    var choix by remember { mutableStateOf<Int?>(null) }
    val rangee = choix?.takeIf { it < casier.rangees }
    val reglees = casier.clayettes.filterIndexed { i, _ -> rangee == null || rangee == i }
    val scene = rememberScene()
    BackHandler { e.brouillon = null }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(casier.nom, { e.brouillon = casier.copy(nom = it) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Nom") })
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Compteur("Rangées", casier.rangees, Casier.RANGEES_MAX) { e.brouillon = casier.avecRangees(it) }
                Text("Devant, on voit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                    Puce("Les goulots", !casier.culots) { e.brouillon = casier.copy(culots = false) }
                    Puce("Les fonds de bouteille", casier.culots) { e.brouillon = casier.copy(culots = true) }
                }
                Text("Rangée à régler", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                    Puce("Toutes", rangee == null) { choix = null }
                    casier.clayettes.indices.forEach { r -> Puce("R${r + 1}", rangee == r) { choix = r } }
                }
                /** Un réglage de la rangée choisie ; « 5 à 6 » quand toutes ne sont pas pareilles. */
                @Composable
                fun Reglage(nom: String, maximum: Int, lire: (Clayette) -> Int, change: (Clayette, Int) -> Clayette) {
                    val petit = reglees.minOf(lire)
                    val grand = reglees.maxOf(lire)
                    Compteur(nom, grand, maximum, if (petit == grand) "$grand" else "$petit à $grand") { v ->
                        e.brouillon = casier.regler(rangee) { change(it, v) }
                    }
                }
                Reglage("Bouteilles côte à côte", Casier.COLONNES_MAX, { it.colonnes }) { c, v -> c.copy(colonnes = v) }
                Reglage("Couches empilées", Casier.COUCHES_MAX, { it.couches }) { c, v -> c.copy(couches = v) }
                Reglage("Bouteilles en profondeur", Casier.PROFONDEUR_MAX, { it.profondeur }) { c, v -> c.copy(profondeur = v) }
                Text("${casier.capacite} ${pluriel(casier.capacite, "place")}. La rangée 1 est en haut. Touche une rangée du dessin pour la régler.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val perdues = (existant?.let { Casiers.occupants(cave, it).size } ?: 0) - occupants.size
                if (perdues > 0) Text("$perdues ${pluriel(perdues, "bouteille n'aura plus de place", "bouteilles n'auront plus de place")} : à ranger de nouveau.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        // Le casier se montre plein : bouteilles déjà rangées en couleur, les autres en pâle.
        VueCave(scene, "Aperçu du casier : ${casier.rangees} rangées, ${casier.capacite} places", listOf(casier.copy(nom = ""), rangee), @DontMemoize { p -> choix = p?.rangee }) {
            montrer(casier, casier.places().associateWith { p -> occupants[p]?.let { Teinte.de(it.couleur) } ?: Teinte.PALE }, rangee?.let { casier.places(it).toSet() }, null, false)
        }
        Button(onClick = {
            val fini = casier.copy(nom = casier.nom.trim().ifEmpty { "Ma cave" })
            vm.changerCasiers(if (existant == null) casiers + fini else casiers.map { if (it.id == fini.id) fini else it })
            e.casier = fini.id
            e.brouillon = null
        }, Modifier.fillMaxWidth()) { Text(if (existant == null) "Construire" else "Enregistrer") }
        if (existant != null) OutlinedButton(onClick = { supprimer = true }, Modifier.fillMaxWidth()) {
            Text("Supprimer ce casier", color = MaterialTheme.colorScheme.error)
        }
        TextButton(onClick = { e.brouillon = null }, Modifier.fillMaxWidth()) { Text("Annuler") }
    }
    if (supprimer && existant != null) AlertDialog(
        onDismissRequest = { supprimer = false },
        title = { Text("Supprimer « ${existant.nom} » ?") },
        text = { Text("Tes bouteilles restent dans ta cave ; elles seront à ranger ailleurs.") },
        confirmButton = {
            Button(onClick = { vm.changerCasiers(casiers.filter { it.id != existant.id }); e.casier = null; e.brouillon = null },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Supprimer le casier") }
        },
        dismissButton = { TextButton(onClick = { supprimer = false }) { Text("Annuler") } },
    )
}

@Composable
private fun Compteur(nom: String, valeur: Int, maximum: Int, affichage: String = "$valeur", change: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(nom, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
        TextButton(onClick = { change(valeur - 1) }, enabled = valeur > 1, modifier = Modifier.semantics { contentDescription = "$nom : une de moins" }) { Text("−") }
        Text(affichage, Modifier.widthIn(min = 28.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { change(valeur + 1) }, enabled = valeur < maximum, modifier = Modifier.semantics { contentDescription = "$nom : une de plus" }) { Text("+") }
    }
}
