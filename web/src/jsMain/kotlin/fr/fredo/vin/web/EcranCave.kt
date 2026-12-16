package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.StatutGarde
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

fun ecranCave(contenu: HTMLElement) {
    val cave = App.cave
    val annee = App.annee
    if (cave.isNotEmpty()) {
        // Ligne compacte : recherche (toujours visible) + bouton Trier, puis les chiffres clés.
        val ligne = contenu.add("div", "ligne-recherche")
        val boite = ligne.add("label", "recherche")
        boite.add("span", "recherche-icone") { innerHTML = Icones.LOUPE }
        val input = document.createElement("input") as HTMLInputElement
        input.type = "search"
        input.placeholder = "Chercher un vin, un domaine…"
        input.value = App.recherche
        boite.appendChild(input)
        val filtreActif = App.classement != Cave.Classement.URGENCE || App.couleurFiltre != null
        ligne.add("button", if (App.afficherTri || filtreActif) "trier actif" else "trier") {
            setAttribute("type", "button")
            innerHTML = Icones.REGLAGE
            add("span", null, if (filtreActif) " Trier •" else " Trier")
            clic { App.afficherTri = !App.afficherTri; App.rafraichir() }
        }

        val total = Cave.totalBouteilles(cave)
        val pretes = cave.sumOf { b ->
            when (b.conseil(annee)?.statut) {
                StatutGarde.BUVABLE, StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE -> b.quantite
                else -> 0
            }
        }
        val aGarder = cave.sumOf { b -> if (b.conseil(annee)?.statut == StatutGarde.TROP_JEUNE) b.quantite else 0 }
        contenu.add("div", "chiffres") {
            listOf("$total" to "btl", "$pretes" to "à boire", "$aGarder" to "à garder").forEach { (v, l) ->
                add("button", "chiffre") {
                    setAttribute("type", "button")
                    add("b", null, v); add("span", null, " $l")
                    clic { App.aller(Ecran.Stats) }
                }
            }
        }
        if (App.sauvegardeAncienne()) {
            contenu.add("button", "rappel", if (fr.fredo.vin.web.Reglages.derniereSauvegarde == null)
                "💾 Ta cave n'est sauvegardée nulle part. Touche ici pour la sauvegarder."
            else "💾 Dernière sauvegarde il y a plus d'un mois. Touche ici pour en refaire une.") {
                setAttribute("type", "button"); clic { App.sauvegarder() }
            }
        }
        val zone = contenu.add("div")
        fun remplir() {
            zone.vider()
            listeCave(zone)
        }
        input.addEventListener("input", { App.recherche = input.value; remplir() })
        remplir()
    } else {
        contenu.add("div", "vide") {
            add("div", "vide-emoji", "🍇")
            add("p", null, "Ta cave est vide. Scanne une première étiquette !")
            bouton("Restaurer une sauvegarde", "btn") { App.restaurer() }
        }
    }
    // Bouton flottant, toujours visible en bas à droite.
    contenu.add("button", "fab") {
        setAttribute("type", "button")
        innerHTML = Icones.PLUS
        add("span", null, "Ajouter")
        clic { App.menuAjout() }
    }
}

private fun listeCave(zone: HTMLElement) {
    val annee = App.annee
    val trouves = Cave.rechercher(App.cave, App.recherche)
    val enCave = trouves.filter { it.quantite > 0 }
    val bus = trouves.filter { it.quantite == 0 }
    val affiches = if (App.ongletBus) bus else enCave
    if (App.recherche.isNotBlank() && trouves.isEmpty()) {
        zone.add("p", "discret", "Aucun vin ne correspond à « ${App.recherche} ».")
    }
    zone.add("div", "tabs") {
        add("button", if (!App.ongletBus) "tab actif" else "tab", "En cave (${enCave.size})") {
            setAttribute("type", "button"); clic { App.ongletBus = false; App.rafraichir() }
        }
        add("button", if (App.ongletBus) "tab actif" else "tab", "Bus / épuisés (${bus.size})") {
            setAttribute("type", "button"); clic { App.ongletBus = true; App.rafraichir() }
        }
    }
    if (App.ongletBus && bus.isEmpty()) {
        zone.add("p", "discret", "Aucune bouteille bue pour l'instant. Quand une quantité passe à 0, le vin arrive ici : " +
            "tu gardes sa fiche et tes notes, et tu peux le racheter avec +.")
    }
    if (App.afficherTri) {
        zone.add("p", "etiquette", "Classer par · ${affiches.size} ${pluriel(affiches.size, "vin")}")
        zone.add("div", "puces") {
            Cave.Classement.entries.forEach { c ->
                puce(c.libelle, App.classement == c) { App.classement = c; App.rafraichir() }
            }
        }
        zone.add("div", "puces") {
            puce("Toutes", App.couleurFiltre == null) { App.couleurFiltre = null; App.rafraichir() }
            Couleur.entries.forEach { c ->
                puce("${emojiVin(c)} ${c.libelle}", App.couleurFiltre == c, fondCouleurVin(c), couleurForteVin(c)) {
                    App.couleurFiltre = if (App.couleurFiltre == c) null else c; App.rafraichir()
                }
            }
        }
    }
    Cave.grouper(affiches, App.classement, annee, App.couleurFiltre).forEach { (titre, bouteilles) ->
        zone.add("h2", "groupe", titre.uppercase())
        bouteilles.forEach { ligneCave(zone, it) }
    }
}

private fun ligneCave(parent: HTMLElement, b: BouteilleCave) {
    val conseil = b.conseil(App.annee)
    val type = b.couleur
    val carte = parent.add("article", if (b.quantite == 0) "vin epuise" else "vin") { style.background = fondCouleurVin(type) }
    carte.clic { App.ouvrir(b) }
    carte.add("div", "vin-bandeau") { style.background = couleurForteVin(type) }
    val corps = carte.add("div", "vin-corps")
    // Photo, avec le millésime au-dessus et le contenant dessous.
    corps.add("div", "vin-photo") {
        b.millesime?.let { add("span", "millesime", "$it") }
        miniature(b.photo, emojiVin(type))
        b.contenance.takeIf { it.isNotBlank() }?.let { c ->
            add("span", "contenant", if (c == "75 cl") c else "${Garde.nomContenance(c)}\n$c")
        }
    }
    corps.add("div", "vin-texte") {
        val ap = b.appellation
        if (b.producteur.isNotBlank()) add("div", "vin-domaine", b.producteur)
        add("div", "vin-titre", ap?.let { "${it.nom} ${b.couleur?.libelle?.lowercase().orEmpty()}".trim() } ?: b.titre)
        add("div", "vin-region",
            listOfNotNull(ap?.let { "${it.region}, ${it.pays}" }, if (b.millesime == null) "sans millésime" else null).joinToString(" · "))
        conseil?.let { c ->
            val apo = c.apogee
            val avant = c.boireAvant
            if (apo != null && avant != null) {
                // « À boire avant » seulement quand l'apogée est passée.
                val passee = c.statut == StatutGarde.DECLIN || c.statut == StatutGarde.PASSE
                add("div", "vin-apogee", if (passee) "📅 Apogée ${apo.first}–${apo.last} · à boire avant $avant" else "📅 Apogée ${apo.first}–${apo.last}")
            }
        }
        add("div", "vin-pastilles") {
            conseil?.let { pastille(it.statut, it.anneesAAttendre) }
            b.noteSur100?.let { noteSur100(it) }
        }
    }
    // Compteur en colonne étroite (+ / nombre / −).
    corps.add("div", "compteur") {
        bouton("+", "compteur-btn") { App.changerQuantite(b.id, +1) }
        add("b", null, "${b.quantite}")
        add("button", "compteur-btn", "−") {
            setAttribute("type", "button")
            if (b.quantite == 0) setAttribute("disabled", "")
            // « − » : on sort une bouteille (bue, offerte…) ; une simple correction du nombre reste possible.
            clic { dialogueSortie(b, corriger = { App.changerQuantite(b.id, -1) }) }
        }
    }
}
