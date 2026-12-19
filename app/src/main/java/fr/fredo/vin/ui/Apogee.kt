package fr.fredo.vin.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.ConseilGarde
import fr.fredo.vin.core.StatutGarde

/** Les 4 grandes étapes de la vie d'un vin. */
enum class Phase(val libelle: String, val couleur: Color) {
    // Mêmes mots que les pastilles de la cave et de la fiche.
    JEUNESSE("À garder", Color(0xFF5B7DB1)),
    MATURITE("Buvable, à garder", Color(0xFF4E8B4E)),
    APOGEE("À son apogée", Color(0xFFC9A44C)),
    DECLIN("À boire vite", Color(0xFFD0731E)),
}

fun phaseDe(statut: StatutGarde?): Phase? = when (statut) {
    StatutGarde.TROP_JEUNE -> Phase.JEUNESSE
    StatutGarde.BUVABLE -> Phase.MATURITE
    StatutGarde.APOGEE -> Phase.APOGEE
    StatutGarde.DECLIN, StatutGarde.PASSE -> Phase.DECLIN
    else -> null
}

private val Courbe = Color(0xFFC08A5B)

/** Hauteur (0 à 1) de la courbe de vie à la position x (0 à 1) : montée, plateau d'apogée, descente. */
private fun hauteur(x: Float, debutApogee: Float, finApogee: Float): Float {
    fun lisse(t: Float) = t.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
    return when {
        x < debutApogee -> 0.08f + 0.92f * lisse(x / debutApogee)
        x <= finApogee -> 1f
        else -> 1f - 0.85f * lisse((x - finApogee) / (1f - finApogee))
    }
}

/** Dessine la courbe, avec la zone d'apogée en or et un point sur la position donnée (0 à 1), si elle est connue. */
@Composable
private fun DessinCourbe(debutApogee: Float, finApogee: Float, position: Float?, couleurPoint: Color, modifier: Modifier) {
    Canvas(modifier) {
        val l = size.width
        val h = size.height
        val y = { x: Float -> h - 8.dp.toPx() - hauteur(x, debutApogee, finApogee) * (h - 20.dp.toPx()) }
        // Zone d'apogée
        drawRect(
            Brush.verticalGradient(listOf(Or.copy(alpha = 0.35f), Or.copy(alpha = 0.05f))),
            topLeft = Offset(debutApogee * l, 0f),
            size = androidx.compose.ui.geometry.Size((finApogee - debutApogee) * l, h),
        )
        val chemin = Path()
        val remplissage = Path().apply { moveTo(0f, h) }
        for (i in 0..100) {
            val x = i / 100f
            if (i == 0) chemin.moveTo(0f, y(0f)) else chemin.lineTo(x * l, y(x))
            remplissage.lineTo(x * l, y(x))
        }
        remplissage.lineTo(l, h); remplissage.close()
        drawPath(remplissage, Brush.verticalGradient(listOf(Encre.copy(alpha = 0.18f), Color.Transparent)))
        drawPath(chemin, Courbe, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        position?.let { p ->
            val px = p.coerceIn(0f, 1f) * l
            val py = y(p.coerceIn(0f, 1f))
            drawLine(couleurPoint.copy(alpha = 0.6f), Offset(px, py), Offset(px, h),
                strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
            drawCircle(Color.White, 10.dp.toPx(), Offset(px, py))
            drawCircle(couleurPoint, 7.dp.toPx(), Offset(px, py))
        }
    }
}

@Composable
private fun LegendePhases(active: Phase?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Phase.entries.forEach { p ->
            Text(
                p.libelle, style = MaterialTheme.typography.labelSmall,
                fontWeight = if (p == active) FontWeight.ExtraBold else FontWeight.Normal,
                color = if (p == active) Encre else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Courbe de vie d'une bouteille, avec les années clés écrites sur le graphique. */
@Composable
fun CourbeApogee(conseil: ConseilGarde, millesime: Int, anneeCourante: Int) {
    val apogee = conseil.apogee ?: return
    val fin = conseil.boireAvant ?: return
    val pret = conseil.boireAPartirDe ?: millesime
    val origine = minOf(millesime, pret, anneeCourante)
    // L'axe va du millésime à un peu après la fin de garde (et inclut toujours l'année en cours).
    val finAxe = maxOf(fin + maxOf(2, (fin - apogee.last) / 2), anneeCourante + 1)
    val duree = (finAxe - origine).coerceAtLeast(1).toFloat()
    fun pos(annee: Int) = ((annee - origine) / duree).coerceIn(0f, 1f)
    val phase = phaseDe(conseil.statut)
    val mesureur = rememberTextMeasurer()
    val styleAnnee = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val styleAujourdhui = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
    val couleurPoint = phase?.couleur ?: Encre
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("La vie de ce vin", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(conseil.statut.libelle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Canvas(Modifier.fillMaxWidth().height(190.dp)) {
                val l = size.width
                val hautCourbe = 34.dp.toPx()          // place pour l'étiquette « 2026 »
                val basCourbe = size.height - 40.dp.toPx() // place pour les années sous l'axe
                val hCourbe = basCourbe - hautCourbe
                fun x(annee: Int) = pos(annee) * l
                fun y(p: Float) = basCourbe - hauteur(p, pos(apogee.first), pos(apogee.last).coerceAtLeast(pos(apogee.first) + 0.01f)) * hCourbe
                // Bandes de couleur des 4 étapes
                val bandes = listOf(
                    origine to pret to Phase.JEUNESSE.couleur,
                    pret to apogee.first to Phase.MATURITE.couleur,
                    apogee.first to apogee.last to Phase.APOGEE.couleur,
                    apogee.last to fin to Phase.DECLIN.couleur,
                    fin to finAxe to Color(0xFFB3261E),
                )
                bandes.forEach { (de, coul) ->
                    val (d, f) = de
                    if (f > d) drawRect(coul.copy(alpha = 0.13f), Offset(x(d), hautCourbe), androidx.compose.ui.geometry.Size(x(f) - x(d), hCourbe))
                }
                // Courbe
                val chemin = Path()
                for (i in 0..120) {
                    val p = i / 120f
                    if (i == 0) chemin.moveTo(0f, y(p)) else chemin.lineTo(p * l, y(p))
                }
                drawPath(chemin, Courbe, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                // Axe
                drawLine(Color(0xFFD9CFCB), Offset(0f, basCourbe), Offset(l, basCourbe), strokeWidth = 1.dp.toPx())
                // Années clés : trait pointillé + année sous l'axe (sur 2 rangs si elles sont proches)
                val cles = listOf(millesime, pret, apogee.first, apogee.last, fin).distinct().sorted()
                var dernierX = -1000f
                var rang = 0
                cles.forEach { a ->
                    val px = x(a)
                    drawLine(Color(0xFFBBAEB0), Offset(px, hautCourbe), Offset(px, basCourbe), strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                    val texte = mesureur.measure(a.toString(), styleAnnee)
                    rang = if (px - dernierX < texte.size.width + 4.dp.toPx()) 1 - rang else 0
                    dernierX = px
                    val tx = (px - texte.size.width / 2).coerceIn(0f, l - texte.size.width)
                    drawText(texte, topLeft = Offset(tx, basCourbe + 4.dp.toPx() + rang * (texte.size.height + 2.dp.toPx())))
                }
                // Aujourd'hui : point sur la courbe + bulle avec l'année
                val pa = pos(anneeCourante)
                val px = pa * l
                val py = y(pa)
                drawLine(couleurPoint.copy(alpha = 0.7f), Offset(px, py), Offset(px, basCourbe), strokeWidth = 2.dp.toPx())
                drawCircle(Color.White, 9.dp.toPx(), Offset(px, py))
                drawCircle(couleurPoint, 6.dp.toPx(), Offset(px, py))
                val bulle = mesureur.measure("Aujourd'hui $anneeCourante", styleAujourdhui)
                val bx = (px - bulle.size.width / 2 - 6.dp.toPx()).coerceIn(0f, l - bulle.size.width - 12.dp.toPx())
                val by = (py - bulle.size.height - 16.dp.toPx()).coerceAtLeast(0f)
                drawRoundRect(couleurPoint, Offset(bx, by),
                    androidx.compose.ui.geometry.Size(bulle.size.width + 12.dp.toPx(), bulle.size.height + 4.dp.toPx()),
                    androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()))
                drawText(bulle, topLeft = Offset(bx + 6.dp.toPx(), by + 2.dp.toPx()))
            }
            // Légende : chaque étape avec ses années
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LigneEtape(Phase.JEUNESSE, if (pret > millesime) "jusqu'en $pret" else "—", phase)
                LigneEtape(Phase.MATURITE, "de $pret à ${apogee.first}", phase)
                LigneEtape(Phase.APOGEE, "de ${apogee.first} à ${apogee.last}", phase)
                LigneEtape(Phase.DECLIN, "de ${apogee.last} à $fin", phase)
            }
        }
    }
}

@Composable
private fun LigneEtape(p: Phase, annees: String, active: Phase?) {
    val actif = p == active
    // L'étape en cours est surlignée (fond teinté), sans texte en plus qui serait tassé.
    Row(
        Modifier.fillMaxWidth()
            .background(if (actif) p.couleur.copy(alpha = 0.15f) else Color.Transparent, MaterialTheme.shapes.small)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(p.couleur, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(p.libelle, Modifier.width(120.dp), style = MaterialTheme.typography.bodySmall,
            fontWeight = if (actif) FontWeight.ExtraBold else FontWeight.Normal)
        Text(annees, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
            fontWeight = if (actif) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (actif) Encre else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------------------------------------------------------------- Écran Statistiques

@Composable
fun EcranStats(vm: VinViewModel, cave: List<BouteilleCave>) {
    val annee = vm.anneeCourante
    val enCave = remember(cave) { cave.filter { it.quantite > 0 } }
    val parPhase = remember(enCave) {
        Phase.entries.associateWith { p -> enCave.filter { phaseDe(it.conseil(annee)?.statut) == p }.sumOf { it.quantite } }
    }
    // Bulles sans année : « Prêt à boire », sans tuile dans la composition, on les compte à part.
    val pretesSansAnnee = remember(enCave) { enCave.filter { it.conseil(annee)?.statut == StatutGarde.BUVABLE }.sumOf { it.quantite } }
    val sansDate = remember(enCave) { enCave.filter { phaseDe(it.conseil(annee)?.statut) == null }.sumOf { it.quantite } }
    val total = enCave.sumOf { it.quantite }
    val parCouleur = remember(enCave) {
        enCave.groupBy { it.couleur }.mapValues { (_, l) -> l.sumOf { it.quantite } }.toList().sortedByDescending { it.second }
    }
    val parRegion = remember(enCave) {
        enCave.groupBy { it.appellation?.region ?: "Inconnue" }.mapValues { (_, l) -> l.sumOf { it.quantite } }
            .toList().sortedByDescending { it.second }.take(6)
    }
    val priorites = remember(enCave) {
        enCave.mapNotNull { b -> b.conseil(annee)?.let { c -> b to c } }
            .filter { (_, c) -> c.statut in setOf(StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE) }
            .sortedBy { (_, c) -> c.boireAvant ?: Int.MAX_VALUE }
            .take(6)
    }

    val contexte = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            // Les chiffres clés de la cave (retirés de l'écran principal, plus épuré).
            val pretes = (parPhase[Phase.APOGEE] ?: 0) + (parPhase[Phase.DECLIN] ?: 0) + (parPhase[Phase.MATURITE] ?: 0)
            val aGarder = parPhase[Phase.JEUNESSE] ?: 0
            Row(Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.large).padding(vertical = 14.dp)) {
                val pretesStatuts = setOf(StatutGarde.BUVABLE, StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE)
                listOf(
                    Triple("$total", "bouteilles") { vm.voirDansLaCave("Toute la cave", null) },
                    Triple("$pretes", "à boire") { vm.voirDansLaCave("À boire") { it.conseil(annee)?.statut in pretesStatuts } },
                    Triple("$aGarder", "à garder") { vm.voirDansLaCave("À garder") { it.conseil(annee)?.statut == StatutGarde.TROP_JEUNE } },
                ).forEach { (v, l, clic) ->
                    Column(Modifier.weight(1f).clickable(onClick = clic), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(v, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Encre)
                        Text(l, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            // Partage de la liste de la cave (message, mail…) : utile pour faire vérifier les gardes.
            OutlinedButton(
                onClick = { partagerCave(contexte, cave, annee) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Partager la liste de ma cave") }
        }
        item { CarteSauvegarde(vm) }
        item { CarteHistorique(vm, cave) }
        item {
            // Carte vedette : combien de bouteilles sont à leur apogée.
            Column(
                Modifier.fillMaxWidth().background(DegradeVin, MaterialTheme.shapes.large).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val n = parPhase[Phase.APOGEE] ?: 0
                Text("$n bouteille${if (n > 1) "s" else ""} à leur apogée", color = Color.White.copy(alpha = 0.85f))
                Text(if (n > 0) "À boire maintenant" else "Rien d'urgent pour l'instant",
                    style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                val positionPhase = when (Phase.entries.maxByOrNull { parPhase[it] ?: 0 }) {
                    Phase.JEUNESSE -> 0.18f; Phase.MATURITE -> 0.38f; Phase.APOGEE -> 0.55f; Phase.DECLIN -> 0.82f; null -> null
                }
                Box(Modifier.fillMaxWidth().background(Color.White, MaterialTheme.shapes.medium).padding(12.dp)) {
                    Column {
                        DessinCourbe(0.45f, 0.65f, if (total > 0) positionPhase else null, Encre,
                            Modifier.fillMaxWidth().height(90.dp))
                        LegendePhases(Phase.APOGEE)
                    }
                }
            }
        }
        item {
            Text("Composition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // « À garder » regroupe tout ce qui n'a pas encore atteint son apogée.
                Phase.entries.filter { it != Phase.MATURITE }.chunked(2).forEach { ligne ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ligne.forEach { p ->
                            TuilePhase(p, parPhase[p] ?: 0, Modifier.weight(1f)) {
                                vm.voirDansLaCave(p.libelle) { phaseDe(it.conseil(annee)?.statut) == p }
                            }
                        }
                    }
                }
            }
            if (pretesSansAnnee > 0) {
                Text("+ $pretesSansAnnee bouteille${if (pretesSansAnnee > 1) "s" else ""} prête${if (pretesSansAnnee > 1) "s" else ""} à boire (bulles sans année)",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp))
            }
            if (sansDate > 0) {
                Text("+ $sansDate bouteille${if (sansDate > 1) "s" else ""} sans millésime ou sans appellation",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }
        if (priorites.isNotEmpty()) {
            item { Text("À ouvrir en priorité", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre) }
            items(priorites, key = { it.first.id }) { (b, c) ->
                Card(
                    Modifier.fillMaxWidth().clickable { vm.ouvrirDepuisStats(b) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(5.dp).fillMaxHeight().background(couleurForteVin(b.couleur)))
                    Row(Modifier.padding(12.dp).weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).background(phaseDe(c.statut)?.couleur ?: Color.Gray, CircleShape))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(b.titre, fontWeight = FontWeight.Bold)
                            Text(listOfNotNull(b.appellation?.libelle, b.millesime?.toString()).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text(c.boireAvant?.let { "avant $it" } ?: "", style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold, color = Encre)
                    }
                    }
                }
            }
        }
        if (total > 0) {
            item {
                Text("Couleurs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    parCouleur.forEach { (c, n) ->
                        Barre(c?.libelle ?: "Inconnue", n, total, couleurForteVin(c)) {
                            vm.voirDansLaCave(c?.libelle ?: "Couleur inconnue") { it.couleur == c }
                        }
                    }
                }
            }
            item {
                Text("Régions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, fontFamily = PoliceTitre)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    parRegion.forEach { (r, n) ->
                        Barre(r, n, total, Encre) { vm.voirDansLaCave(r) { (it.appellation?.region ?: "Inconnue") == r } }
                    }
                }
            }
        } else {
            item { Text("Ajoute des bouteilles pour voir tes statistiques.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun TuilePhase(p: Phase, n: Int, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(p.couleur, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(p.libelle, style = MaterialTheme.typography.labelLarge)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$n", style = MaterialTheme.typography.headlineMedium, color = p.couleur)
                Text(" bouteille${if (n > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

@Composable
private fun Barre(libelle: String, n: Int, total: Int, couleur: Color, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(vertical = 2.dp)) {
        Row {
            Text(libelle, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text("$n · ${n * 100 / total.coerceAtLeast(1)} %  ›", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
            Box(Modifier.fillMaxWidth(n / total.coerceAtLeast(1).toFloat()).fillMaxHeight().background(couleur, CircleShape))
        }
    }
}

/** Envoie la liste texte de la cave (message, mail…). */
fun partagerCave(contexte: android.content.Context, cave: List<BouteilleCave>, annee: Int) {
    val envoi = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_SUBJECT, "Ma cave")
        putExtra(android.content.Intent.EXTRA_TEXT, fr.fredo.vin.core.Cave.exporter(cave, annee))
    }
    contexte.startActivity(android.content.Intent.createChooser(envoi, "Partager ma cave"))
}
