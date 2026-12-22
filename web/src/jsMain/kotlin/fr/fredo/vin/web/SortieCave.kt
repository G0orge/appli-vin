package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.SortieCave
import org.w3c.dom.HTMLElement

/** « 2026-12-16 » → « 16/12/2026 ». */
fun dateLisible(iso: String): String = iso.split("-").takeIf { it.size == 3 }?.reversed()?.joinToString("/") ?: iso

/**
 * Fenêtre « Sortir une bouteille » : bue, offerte ou abîmée, avec un mot et une note facultatifs.
 * [corriger] (facultatif) retire une bouteille sans rien noter dans l'historique (erreur de stock).
 * [place] : la bouteille sortie est précisément celle-ci, dans la cave en 3D.
 */
fun dialogueSortie(b: BouteilleCave, corriger: (() -> Unit)? = null, place: Place? = null) {
    var motif = MotifSortie.BUE
    var commentaire = ""
    var note = ""
    dialogue("Sortir une bouteille") { fermer ->
        val zone = add("div", "sortie")
        fun remplir() {
            zone.vider()
            zone.add("p", "gras", listOfNotNull(b.titre, b.millesime?.toString()).joinToString(" · "))
            zone.add("div", "puces") {
                MotifSortie.entries.forEach { m -> puce(m.libelle, motif == m) { motif = m; remplir() } }
            }
            zone.champ(null, commentaire,
                if (motif == MotifSortie.OFFERTE) "À qui ? (facultatif)" else "Avec quel plat, quelle occasion ? (facultatif)") { commentaire = it }
            if (motif == MotifSortie.BUE) {
                val n = zone.champ(null, note, "Ma note sur 100 (facultatif)", numerique = true) { }
                n.addEventListener("input", {
                    note = n.value.filter(Char::isDigit).take(3).let { t -> if ((t.toIntOrNull() ?: 0) > 100) "100" else t }
                    if (n.value != note) n.value = note
                })
                zone.add("p", "petit discret", "Elle remplace la note du vin.")
            }
            val reste = b.quantite - 1
            zone.add("p", "petit discret", if (reste > 0) "Il en restera $reste en cave." else "C'était la dernière : la bouteille passera dans « Épuisées ».")
        }
        remplir()
        bouton("Sortir de la cave", "btn plein large") {
            fermer()
            App.sortir(b.id, motif, commentaire, if (motif == MotifSortie.BUE) note.toIntOrNull() else null, place)
        }
        corriger?.let { c -> bouton("Juste corriger le nombre (sans historique)", "btn texte petit-lien") { fermer(); c() } }
        bouton("Annuler", "btn texte") { fermer() }
    }
}

private fun HTMLElement.ligneSortie(s: SortieCave, titre: String? = null, action: (() -> Unit)? = null) {
    add("div", if (action != null) "ligne-sortie cliquable" else "ligne-sortie") {
        add("div", "ligne-sortie-texte") {
            titre?.let { add("div", "gras", it) }
            add("div", "petit discret", "${dateLisible(s.date)} · ${s.motif.libelle}")
            if (s.commentaire.isNotBlank()) add("div", "petit", s.commentaire)
        }
        s.noteSur100?.let { add("b", null, "$it/100") }
        action?.let { a -> clic(a) }
    }
}

/** Historique d'une bouteille, dans sa fiche. */
fun carteDegustations(parent: HTMLElement, b: BouteilleCave) {
    if (b.sorties.isEmpty()) return
    parent.carte("Mes dégustations") {
        b.sorties.asReversed().forEach { ligneSortie(it) }
        bouton("Annuler la dernière sortie", "btn texte petit-lien") {
            dialogue("Annuler la dernière sortie ?",
                "La bouteille revient en cave et la ligne du ${dateLisible(b.sorties.last().date)} est effacée.") { fermer ->
                bouton("Oui, annuler", "btn plein large") { fermer(); App.annulerDerniereSortie(b.id) }
                bouton("Non", "btn texte") { fermer() }
            }
        }
    }
}

/** Dernières bouteilles sorties de toute la cave, dans les statistiques. */
private var toutVoir = false

fun carteHistorique(parent: HTMLElement) {
    val historique = Cave.historique(App.cave)
    if (historique.isEmpty()) return
    val bues = Cave.buesEn(App.cave, App.annee)
    parent.carte("Mes dernières bouteilles") {
        add("p", "petit discret", "$bues ${pluriel(bues, "bouteille")} ${pluriel(bues, "bue")} en ${App.annee}")
        (if (toutVoir) historique else historique.take(5)).forEach { (b, s) ->
            ligneSortie(s, listOfNotNull(b.titre, b.millesime?.toString()).joinToString(" · ")) { App.ouvrir(b, depuis = Ecran.Stats) }
        }
        if (historique.size > 5) bouton(if (toutVoir) "Voir moins" else "Tout voir (${historique.size})", "btn texte petit-lien") {
            toutVoir = !toutVoir; App.rafraichir()
        }
    }
}

private val mois = listOf("janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août",
    "septembre", "octobre", "novembre", "décembre")

/** « 2026-12-16 » → « décembre 2026 ». */
fun moisLisible(iso: String): String {
    val p = iso.split("-")
    val m = p.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..12 } ?: return iso
    return "${mois[m - 1]} ${p[0]}"
}

/** Une bouteille sortie de la cave, dans l'onglet « Consommées ». */
fun ligneBue(parent: HTMLElement, b: BouteilleCave, sortie: SortieCave) {
    val carte = parent.add("article", "vin")
    carte.clic { App.ouvrir(b) }
    carte.add("div", "vin-bandeau") { style.background = couleurForteVin(b.couleur) }
    val corps = carte.add("div", "vin-corps centre-v")
    corps.miniature(b.photo, emojiVin(b.couleur))
    corps.add("div", "vin-texte") {
        if (b.producteur.isNotBlank()) add("div", "vin-domaine", b.producteur)
        add("div", "vin-titre", listOfNotNull(
            b.appellation?.let { "${it.nom} ${b.couleur?.libelle?.lowercase().orEmpty()}".trim() } ?: b.titre,
            b.millesime?.toString()).joinToString(" · "))
        add("div", "vin-apogee", "${sortie.motif.libelle} le ${dateLisible(sortie.date)}")
        if (sortie.commentaire.isNotBlank()) add("div", "petit", sortie.commentaire)
        add("div", "vin-region", if (b.quantite > 0) "Encore ${b.quantite} en cave" else "Plus aucune en cave")
    }
    sortie.noteSur100?.let { corps.noteSur100(it) }
}
