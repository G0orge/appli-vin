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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.ConseilGarde
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.StatutGarde

/** Les 4 grandes étapes de la vie d'un vin. */
enum class Phase(val libelle: String, val emoji: String, val couleur: Color) {
    // Mêmes mots que les pastilles de la cave et de la fiche.
    JEUNESSE("À garder", "🌱", Color(0xFF5B7DB1)),
    MATURITE("Prêt à boire", "🍇", Color(0xFF4E8B4E)),
    APOGEE("À son apogée", "⭐", Color(0xFFC9A44C)),
    DECLIN("À boire vite", "🍂", Color(0xFFD0731E)),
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

/** Courbe de vie d'une bouteille : où en est-elle aujourd'hui ? */
@Composable
fun CourbeApogee(conseil: ConseilGarde, millesime: Int, anneeCourante: Int) {
    val apogee = conseil.apogee ?: return
    val fin = conseil.boireAvant ?: return
    // L'axe va du millésime à un peu après la fin de garde.
    val finAxe = fin + maxOf(2, (fin - apogee.last) / 2)
    val duree = (finAxe - millesime).coerceAtLeast(1).toFloat()
    fun pos(annee: Int) = (annee - millesime) / duree
    val phase = phaseDe(conseil.statut)
    Card(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("La vie de ce vin", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                conseil.statut.libelle,
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
            )
            DessinCourbe(pos(apogee.first), pos(apogee.last), pos(anneeCourante), phase?.couleur ?: Encre,
                Modifier.fillMaxWidth().height(110.dp))
            LegendePhases(phase)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$millesime", style = MaterialTheme.typography.labelSmall)
                Text("Apogée ${apogee.first}–${apogee.last}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                    color = Color(0xFF8A6A1E))
                Text("avant $fin", style = MaterialTheme.typography.labelSmall)
            }
        }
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
            // Partage de la liste de la cave (message, mail…) : utile pour faire vérifier les gardes.
            OutlinedButton(
                onClick = {
                    val envoi = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Ma cave")
                        putExtra(android.content.Intent.EXTRA_TEXT, fr.fredo.vin.core.Cave.exporter(cave, annee))
                    }
                    contexte.startActivity(android.content.Intent.createChooser(envoi, "Partager ma cave"))
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("📤  Partager la liste de ma cave") }
        }
        item {
            // Carte vedette : combien de bouteilles sont à leur apogée.
            Column(
                Modifier.fillMaxWidth().background(DegradeVin, MaterialTheme.shapes.large).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val n = parPhase[Phase.APOGEE] ?: 0
                Text("$n bouteille${if (n > 1) "s" else ""} à leur apogée", color = Color.White.copy(alpha = 0.85f))
                Text(if (n > 0) "À boire maintenant 🥂" else "Rien d'urgent pour l'instant",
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
            Text("Composition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Phase.entries.chunked(2).forEach { ligne ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ligne.forEach { p -> TuilePhase(p, parPhase[p] ?: 0, Modifier.weight(1f)) }
                    }
                }
            }
            if (sansDate > 0) {
                Text("+ $sansDate bouteille${if (sansDate > 1) "s" else ""} sans millésime ou sans appellation",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp))
            }
        }
        if (priorites.isNotEmpty()) {
            item { Text("À ouvrir en priorité", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) }
            items(priorites, key = { it.first.id }) { (b, c) ->
                Card(
                    Modifier.fillMaxWidth().clickable { vm.ouvrirDepuisStats(b) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = fondCouleurVin(b.couleur)),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(phaseDe(c.statut)?.emoji ?: "🍷", style = MaterialTheme.typography.titleLarge)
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
        if (total > 0) {
            item {
                Text("Couleurs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    parCouleur.forEach { (c, n) ->
                        Barre("${emojiVin(c)} ${c?.libelle ?: "Inconnue"}", n, total, couleurForteVin(c))
                    }
                }
            }
            item {
                Text("Régions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    parRegion.forEach { (r, n) -> Barre(r, n, total, Encre) }
                }
            }
        } else {
            item { Text("Ajoute des bouteilles pour voir tes statistiques.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun TuilePhase(p: Phase, n: Int, modifier: Modifier) {
    Card(
        modifier, shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(p.couleur, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text("${p.libelle} ${p.emoji}", style = MaterialTheme.typography.labelLarge)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$n", style = MaterialTheme.typography.headlineMedium, color = p.couleur)
                Text(" btlle${if (n > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

@Composable
private fun Barre(libelle: String, n: Int, total: Int, couleur: Color) {
    Column {
        Row {
            Text(libelle, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text("$n · ${n * 100 / total.coerceAtLeast(1)} %", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
            Box(Modifier.fillMaxWidth(n / total.coerceAtLeast(1).toFloat()).fillMaxHeight().background(couleur, CircleShape))
        }
    }
}

@Suppress("unused")
private val toutesCouleurs = Couleur.entries
