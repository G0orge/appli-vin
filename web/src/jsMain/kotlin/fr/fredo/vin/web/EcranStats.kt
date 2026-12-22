package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.ConseilGarde
import fr.fredo.vin.core.StatutGarde
import org.w3c.dom.HTMLElement
import kotlin.js.Date
import kotlin.math.roundToInt

/** Les 4 grandes étapes de la vie d'un vin (mêmes mots que les pastilles). */
enum class Phase(val libelle: String, val couleur: String) {
    JEUNESSE("À garder", "#5B7DB1"),
    MATURITE("Buvable, à garder", "#4E8B4E"),
    APOGEE("À son apogée", "#C9A44C"),
    DECLIN("À boire vite", "#D0731E"),
}

fun phaseDe(s: StatutGarde?): Phase? = when (s) {
    StatutGarde.TROP_JEUNE -> Phase.JEUNESSE
    StatutGarde.BUVABLE -> Phase.MATURITE
    StatutGarde.APOGEE -> Phase.APOGEE
    StatutGarde.DECLIN, StatutGarde.PASSE -> Phase.DECLIN
    else -> null
}

private const val COURBE = "#C08A5B"

/** Hauteur (0 à 1) de la courbe de vie à la position x (0 à 1) : montée, plateau d'apogée, descente. */
private fun hauteur(x: Double, debutApogee: Double, finApogee: Double): Double {
    fun lisse(t: Double) = t.coerceIn(0.0, 1.0).let { it * it * (3 - 2 * it) }
    return when {
        x < debutApogee -> 0.08 + 0.92 * lisse(x / debutApogee)
        x <= finApogee -> 1.0
        else -> 1.0 - 0.85 * lisse((x - finApogee) / (1.0 - finApogee))
    }
}

private fun f(x: Double) = ((x * 10).roundToInt() / 10.0).toString()

/** Courbe de vie d'une bouteille, avec les années clés écrites sur le graphique. */
fun courbeApogee(parent: HTMLElement, c: ConseilGarde, millesime: Int, anneeCourante: Int) {
    val apogee = c.apogee ?: return
    val fin = c.boireAvant ?: return
    val pret = c.boireAPartirDe ?: millesime
    val origine = minOf(millesime, pret, anneeCourante)
    val finAxe = maxOf(fin + maxOf(2, (fin - apogee.last) / 2), anneeCourante + 1)
    val duree = (finAxe - origine).coerceAtLeast(1).toDouble()
    fun pos(a: Int) = ((a - origine) / duree).coerceIn(0.0, 1.0)
    val phase = phaseDe(c.statut)
    val couleurPoint = phase?.couleur ?: ENCRE

    val l = 340.0
    val hTotal = 190.0
    val haut = 34.0
    val bas = hTotal - 40.0
    val hC = bas - haut
    fun x(a: Int) = pos(a) * l
    val dA = pos(apogee.first)
    val fA = pos(apogee.last).coerceAtLeast(dA + 0.01)
    fun y(p: Double) = bas - hauteur(p, dA, fA) * hC
    val svg = StringBuilder("<svg viewBox=\"0 0 $l $hTotal\" class=\"courbe\" role=\"img\" aria-label=\"Courbe de vie du vin\">")
    listOf(
        Triple(origine, pret, Phase.JEUNESSE.couleur), Triple(pret, apogee.first, Phase.MATURITE.couleur),
        Triple(apogee.first, apogee.last, Phase.APOGEE.couleur), Triple(apogee.last, fin, Phase.DECLIN.couleur),
        Triple(fin, finAxe, "#B3261E"),
    ).forEach { (d, fi, coul) ->
        if (fi > d) svg.append("<rect x=\"${f(x(d))}\" y=\"$haut\" width=\"${f(x(fi) - x(d))}\" height=\"$hC\" fill=\"$coul\" fill-opacity=\"0.13\"/>")
    }
    val chemin = (0..120).joinToString(" ") { i -> val p = i / 120.0; (if (i == 0) "M" else "L") + f(p * l) + "," + f(y(p)) }
    svg.append("<path d=\"$chemin\" fill=\"none\" stroke=\"$COURBE\" stroke-width=\"3\" stroke-linecap=\"round\"/>")
    svg.append("<line x1=\"0\" y1=\"$bas\" x2=\"$l\" y2=\"$bas\" stroke=\"#D9CFCB\"/>")
    // Années clés : pointillé + année sous l'axe (sur 2 rangs si elles sont proches).
    var dernierX = -1000.0
    var rang = 0
    listOf(millesime, pret, apogee.first, apogee.last, fin).distinct().sorted().forEach { a ->
        val px = x(a)
        svg.append("<line x1=\"${f(px)}\" y1=\"$haut\" x2=\"${f(px)}\" y2=\"$bas\" stroke=\"#BBAEB0\" stroke-dasharray=\"4 4\"/>")
        val largeur = 26.0
        rang = if (px - dernierX < largeur + 4) 1 - rang else 0
        dernierX = px
        val tx = (px - largeur / 2).coerceIn(0.0, l - largeur)
        svg.append("<text x=\"${f(tx)}\" y=\"${f(bas + 15 + rang * 14)}\" class=\"courbe-annee\">$a</text>")
    }
    val pa = pos(anneeCourante)
    val px = pa * l
    val py = y(pa)
    svg.append("<line x1=\"${f(px)}\" y1=\"${f(py)}\" x2=\"${f(px)}\" y2=\"$bas\" stroke=\"$couleurPoint\" stroke-opacity=\"0.7\" stroke-width=\"2\"/>")
    svg.append("<circle cx=\"${f(px)}\" cy=\"${f(py)}\" r=\"9\" fill=\"#fff\"/><circle cx=\"${f(px)}\" cy=\"${f(py)}\" r=\"6\" fill=\"$couleurPoint\"/>")
    val texte = "Aujourd'hui $anneeCourante"
    val lb = texte.length * 6.6 + 12
    val bx = (px - lb / 2).coerceIn(0.0, l - lb)
    val by = (py - 36).coerceAtLeast(0.0)
    svg.append("<rect x=\"${f(bx)}\" y=\"${f(by)}\" width=\"${f(lb)}\" height=\"20\" rx=\"8\" fill=\"$couleurPoint\"/>")
    svg.append("<text x=\"${f(bx + 6)}\" y=\"${f(by + 14)}\" class=\"courbe-bulle\">${echapper(texte)}</text>")
    svg.append("</svg>")

    parent.add("section", "carte") {
        add("p", "etiquette", "La vie de ce vin")
        add("h3", "grand-titre", c.statut.libelle)
        add("div") { innerHTML = svg.toString() }
        fun etape(p: Phase, annees: String) = add("div", if (p == phase) "etape active" else "etape") {
            if (p == phase) style.background = p.couleur + "26"
            add("span", "point") { style.background = p.couleur }
            add("span", "etape-libelle", p.libelle)
            add("span", null, annees)
        }
        etape(Phase.JEUNESSE, if (pret > millesime) "jusqu'en $pret" else "—")
        etape(Phase.MATURITE, "de $pret à ${apogee.first}")
        etape(Phase.APOGEE, "de ${apogee.first} à ${apogee.last}")
        etape(Phase.DECLIN, "de ${apogee.last} à $fin")
    }
}

/** Petite courbe de la carte vedette des statistiques. */
private fun petiteCourbe(position: Double?): String {
    val l = 300.0
    val h = 90.0
    fun y(x: Double) = h - 8 - hauteur(x, 0.45, 0.65) * (h - 20)
    val s = StringBuilder("<svg viewBox=\"0 0 $l $h\" class=\"courbe\" aria-hidden=\"true\">")
    s.append("<rect x=\"${f(0.45 * l)}\" y=\"0\" width=\"${f(0.2 * l)}\" height=\"$h\" fill=\"$OR\" fill-opacity=\"0.25\"/>")
    val chemin = (0..100).joinToString(" ") { i -> val x = i / 100.0; (if (i == 0) "M" else "L") + f(x * l) + "," + f(y(x)) }
    s.append("<path d=\"$chemin L$l,$h L0,$h Z\" fill=\"$ENCRE\" fill-opacity=\"0.08\"/>")
    s.append("<path d=\"$chemin\" fill=\"none\" stroke=\"$COURBE\" stroke-width=\"3\" stroke-linecap=\"round\"/>")
    position?.let { p ->
        val px = p * l
        val py = y(p)
        s.append("<line x1=\"${f(px)}\" y1=\"${f(py)}\" x2=\"${f(px)}\" y2=\"$h\" stroke=\"$ENCRE\" stroke-opacity=\"0.6\" stroke-width=\"2\" stroke-dasharray=\"4 4\"/>")
        s.append("<circle cx=\"${f(px)}\" cy=\"${f(py)}\" r=\"10\" fill=\"#fff\"/><circle cx=\"${f(px)}\" cy=\"${f(py)}\" r=\"7\" fill=\"$ENCRE\"/>")
    }
    return s.append("</svg>").toString()
}

fun ecranStats(contenu: HTMLElement) {
    val annee = App.annee
    val cave = App.cave
    val enCave = cave.filter { it.quantite > 0 }
    val parPhase = Phase.entries.associateWith { p -> enCave.filter { phaseDe(it.conseil(annee)?.statut) == p }.sumOf { it.quantite } }
    val pretesSansAnnee = enCave.filter { it.conseil(annee)?.statut == StatutGarde.BUVABLE }.sumOf { it.quantite }
    val sansDate = enCave.filter { phaseDe(it.conseil(annee)?.statut) == null }.sumOf { it.quantite }
    val total = enCave.sumOf { it.quantite }
    val parCouleur = enCave.groupBy { it.couleur }.mapValues { (_, l) -> l.sumOf { it.quantite } }.toList().sortedByDescending { it.second }
    val parRegion = enCave.groupBy { it.appellation?.region ?: "Inconnue" }.mapValues { (_, l) -> l.sumOf { it.quantite } }
        .toList().sortedByDescending { it.second }.take(6)
    val priorites = enCave.mapNotNull { b -> b.conseil(annee)?.let { c -> b to c } }
        .filter { (_, c) -> c.statut in setOf(StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE) }
        .sortedBy { (_, c) -> c.boireAvant ?: Int.MAX_VALUE }
        .take(6)

    // Les chiffres clés de la cave (retirés de l'écran principal, plus épuré).
    val pretes = (parPhase[Phase.APOGEE] ?: 0) + (parPhase[Phase.DECLIN] ?: 0) + (parPhase[Phase.MATURITE] ?: 0)
    val aGarder = parPhase[Phase.JEUNESSE] ?: 0
    contenu.add("div", "chiffres-cles") {
        val pretesStatuts = setOf(StatutGarde.BUVABLE, StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE)
        listOf(
            Triple("$total", "bouteilles") { App.voirDansLaCave("Toute la cave", null) },
            Triple("$pretes", "à boire") { App.voirDansLaCave("À boire") { it.conseil(annee)?.statut in pretesStatuts } },
            Triple("$aGarder", "à garder") { App.voirDansLaCave("À garder") { it.conseil(annee)?.statut == StatutGarde.TROP_JEUNE } },
        ).forEach { (v, l, action) ->
            add("button") { setAttribute("type", "button"); add("b", null, v); add("span", null, l); clic(action) }
        }
    }
    contenu.bouton("Partager la liste de ma cave", "btn large") { App.partagerListe() }
    carteSauvegarde(contenu)
    carteHistorique(contenu)

    contenu.add("div", "vedette") {
        val n = parPhase[Phase.APOGEE] ?: 0
        add("p", "vedette-sous", "$n ${pluriel(n, "bouteille")} à leur apogée")
        add("p", "vedette-titre", if (n > 0) "À boire maintenant" else "Rien d'urgent pour l'instant")
        val position = when (Phase.entries.maxByOrNull { parPhase[it] ?: 0 }) {
            Phase.JEUNESSE -> 0.18; Phase.MATURITE -> 0.38; Phase.APOGEE -> 0.55; Phase.DECLIN -> 0.82; null -> null
        }
        add("div", "vedette-courbe") {
            add("div") { innerHTML = petiteCourbe(if (total > 0) position else null) }
            add("div", "legende") {
                Phase.entries.forEach { p -> add("span", if (p == Phase.APOGEE) "gras" else null, p.libelle) }
            }
        }
    }

    contenu.add("h3", "section", "Composition")
    contenu.add("div", "grille") {
        // « À garder » regroupe tout ce qui n'a pas encore atteint son apogée.
        Phase.entries.filter { it != Phase.MATURITE }.forEach { p ->
            val n = parPhase[p] ?: 0
            add("button", "tuile-phase") {
                setAttribute("type", "button")
                clic { App.voirDansLaCave(p.libelle) { phaseDe(it.conseil(annee)?.statut) == p } }
                add("div", "petit") {
                    add("span", "point") { style.background = p.couleur }
                    add("span", null, " ${p.libelle}")
                }
                add("div") {
                    add("span", "chiffre-phase", "$n") { style.color = p.couleur }
                    add("span", "petit", " ${pluriel(n, "bouteille")}")
                }
            }
        }
    }
    if (pretesSansAnnee > 0) contenu.add("p", "petit discret",
        "+ $pretesSansAnnee ${pluriel(pretesSansAnnee, "bouteille")} ${pluriel(pretesSansAnnee, "prête")} à boire (bulles sans année)")
    if (sansDate > 0) contenu.add("p", "petit discret", "+ $sansDate ${pluriel(sansDate, "bouteille")} sans millésime ou sans appellation")

    if (priorites.isNotEmpty()) {
        contenu.add("h3", "section", "À ouvrir en priorité")
        priorites.forEach { (b, c) -> ligneStat(contenu, b, c) }
    }
    if (total > 0) {
        contenu.add("h3", "section", "Couleurs")
        parCouleur.forEach { (c, n) -> barre(contenu, c?.libelle ?: "Inconnue", n, total, couleurForteVin(c)) {
            App.voirDansLaCave(c?.libelle ?: "Couleur inconnue") { it.couleur == c }
        } }
        contenu.add("h3", "section", "Régions")
        parRegion.forEach { (r, n) -> barre(contenu, r, n, total, ENCRE) { App.voirDansLaCave(r) { (it.appellation?.region ?: "Inconnue") == r } } }
    } else {
        contenu.add("p", "centre-texte", "Ajoute des bouteilles pour voir tes statistiques.")
    }
}

private fun ligneStat(parent: HTMLElement, b: BouteilleCave, c: ConseilGarde) {
    parent.add("article", "vin-court") {
        style.borderLeftColor = couleurForteVin(b.couleur)
        add("span", "point-phase") { style.background = phaseDe(c.statut)?.couleur ?: "#888888" }
        add("div", "vin-texte") {
            add("div", "gras", b.titre)
            add("div", "petit", listOfNotNull(b.appellation?.libelle, b.millesime?.toString()).joinToString(" · "))
        }
        add("b", "petit", c.boireAvant?.let { "avant $it" } ?: "")
        clic { App.ouvrir(b, depuis = Ecran.Stats) }
    }
}

private fun barre(parent: HTMLElement, libelle: String, n: Int, total: Int, couleur: String, action: () -> Unit) {
    parent.add("button", "barre-stat") {
        setAttribute("type", "button")
        clic(action)
        add("div", "barre-ligne") {
            add("span", null, libelle)
            add("b", null, "$n · ${n * 100 / total.coerceAtLeast(1)} %  ›")
        }
        add("div", "barre-fond") {
            add("div", "barre-plein") { style.width = "${n * 100.0 / total.coerceAtLeast(1)}%"; style.background = couleur }
        }
    }
}

private fun carteSauvegarde(parent: HTMLElement) {
    val d = Reglages.derniereSauvegarde
    parent.carte("Sauvegarde de la cave") {
        add("p", "petit", if (d == null) "Ta cave n'est sauvegardée nulle part. Si tu changes de téléphone ou effaces Safari, elle serait perdue."
            else "Dernière sauvegarde le ${Date(d).toLocaleDateString("fr-FR")}.")
        add("p", "petit discret", "Un seul fichier .zip (vins + photos), au même format que l'appli Android : tu peux passer de l'un à l'autre.")
        add("div", "deux-boutons") {
            bouton("Sauvegarder", "btn plein") { App.sauvegarder() }
            bouton("Restaurer", "btn") { App.restaurer() }
        }
        bouton("Versions précédentes", "btn texte large") { App.choisirVersion() }
    }
}
