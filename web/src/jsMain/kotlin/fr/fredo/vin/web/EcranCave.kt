package fr.fredo.vin.web

import fr.fredo.vin.core.Alertes
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.RechercheInternet
import fr.fredo.vin.core.StatutGarde
import fr.fredo.vin.core.TypeAlerte
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

fun ecranCave(contenu: HTMLElement) {
    val cave = App.cave
    if (cave.isNotEmpty()) {
        // Ligne compacte : recherche (toujours visible) + bouton Trier. Les chiffres sont dans Statistiques (écran épuré).
        val ligne = contenu.add("div", "ligne-recherche")
        val boite = ligne.add("label", "recherche")
        boite.add("span", "recherche-icone") { innerHTML = Icones.LOUPE }
        val input = document.createElement("input") as HTMLInputElement
        input.type = "search"
        input.placeholder = "Chercher dans ma cave"
        input.value = App.recherche
        boite.appendChild(input)
        val filtreActif = App.classement != Cave.Classement.URGENCE || App.couleurFiltre != null
        ligne.add("button", if (App.afficherTri || filtreActif) "trier actif" else "trier") {
            setAttribute("type", "button")
            innerHTML = Icones.REGLAGE
            add("span", null, if (filtreActif) " Trier •" else " Trier")
            clic { App.afficherTri = !App.afficherTri; App.rafraichir() }
        }

        if (App.sauvegardeAncienne()) {
            contenu.add("button", "rappel", if (fr.fredo.vin.web.Reglages.derniereSauvegarde == null)
                "Ta cave n'est sauvegardée nulle part. Touche ici pour la sauvegarder."
            else "Dernière sauvegarde il y a plus d'un mois. Touche ici pour en refaire une.") {
                setAttribute("type", "button"); clic { App.sauvegarder() }
            }
        }
        // Filtre venu des Statistiques : pastille sombre, la toucher l'enlève.
        App.filtre?.let { f ->
            contenu.add("button", "pastille-filtre", "${f.libelle}  ✕") {
                setAttribute("type", "button"); clic { App.filtre = null; App.rafraichir() }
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
            add("div", "vide-emoji").innerHTML = emojiVin(Couleur.ROUGE, 72)
            add("p", null, "Ta cave est vide. Scanne une première étiquette !")
            bouton("Restaurer une sauvegarde", "btn") { App.restaurer() }
        }
    }
    // Bouton flottant en bas à droite. Il s'efface quand on descend dans la liste, pour ne pas couvrir + et −.
    contenu.add("button", "fab") {
        val bouton = this
        var avant = window.scrollY
        lateinit var defilement: (org.w3c.dom.events.Event) -> Unit
        defilement = {
            val y = window.scrollY
            when {
                !document.body!!.contains(bouton) -> window.removeEventListener("scroll", defilement)
                y < 40 || y < avant - 6 -> { bouton.classList.remove("efface"); avant = y }
                y > avant + 6 -> { bouton.classList.add("efface"); avant = y }
            }
        }
        window.addEventListener("scroll", defilement)
        setAttribute("type", "button")
        innerHTML = Icones.PLUS
        add("span", null, "Ajouter")
        clic { App.menuAjout() }
    }
}

private fun listeCave(zone: HTMLElement) {
    val annee = App.annee
    val trouves = Cave.rechercher(App.cave, App.recherche).filter { App.filtre?.garder?.invoke(it) ?: true }
    val enCave = trouves.filter { it.quantite > 0 }
    val epuises = trouves.filter { it.quantite == 0 }
    val bues = Cave.historique(trouves)
    val ongletBus = App.onglet == 1
    val affiches = if (App.onglet == 2) epuises else enCave
    if (App.recherche.isNotBlank()) {
        if (trouves.isEmpty()) zone.add("p", "discret", "Aucun vin ne correspond à « ${App.recherche} » dans ta cave.")
        // Recherche libre sur Internet avec le texte tapé (nouvel onglet, gratuit, sans clé).
        RechercheInternet.libre(App.recherche)?.let { lien ->
            zone.add("a", "lien-internet") {
                setAttribute("href", lien.url); setAttribute("target", "_blank"); setAttribute("rel", "noopener")
                add("span", "lien-internet-icone") { innerHTML = Icones.MONDE }
                add("span", null, "Chercher « ${App.recherche.trim()} » sur Internet")
            }
        }
    }
    // Seulement sur la liste complète : ni pendant une recherche, ni sur les autres onglets.
    if (App.onglet == 0 && App.filtre == null && App.recherche.isBlank()) bandeauAlertes(zone)
    // Onglets : les vins en stock, chaque bouteille bue (avec sa date), et les vins épuisés (quantité 0).
    zone.add("div", "tabs") {
        listOf("En cave (${enCave.size})", "Consommées (${bues.size})", "Épuisées (${epuises.size})").forEachIndexed { i, t ->
            add("button", if (App.onglet == i) "tab actif" else "tab", t) {
                setAttribute("type", "button"); clic { App.onglet = i; App.rafraichir() }
            }
        }
    }
    if (ongletBus && bues.isEmpty()) {
        zone.add("p", "discret", "Aucune bouteille sortie pour l'instant. Touche « − » sur un vin quand tu en bois une : " +
            "elle arrive ici avec sa date, même s'il t'en reste d'autres en cave.")
    }
    if (App.onglet == 2 && epuises.isEmpty()) {
        zone.add("p", "discret", "Aucune bouteille épuisée. Quand tu sors la dernière bouteille d'un vin, elle arrive ici : " +
            "tu gardes sa fiche et tes notes, et tu peux le racheter avec +.")
    }
    if (ongletBus) {
        bues.groupBy { moisLisible(it.second.date) }.forEach { (mois, lignes) ->
            zone.add("h2", "groupe", mois.uppercase())
            lignes.forEach { (b, sortie) -> ligneBue(zone, b, sortie) }
        }
        return
    }
    if (App.afficherTri) {
        zone.add("p", "etiquette", "Classer par · ${affiches.size} ${pluriel(affiches.size, "vin")}")
        zone.add("div", "puces") {
            Cave.Classement.entries.forEach { c ->
                puce(c.libelle, App.classement == c) { App.classement = c; App.rafraichir() }
            }
        }
        zone.add("div", "puces") {
            puce("Grandes cartes", !Reglages.vueCompacte) { Reglages.vueCompacte = false; App.rafraichir() }
            puce("Vue compacte", Reglages.vueCompacte) { Reglages.vueCompacte = true; App.rafraichir() }
        }
        zone.add("div", "puces") {
            puce("Toutes", App.couleurFiltre == null) { App.couleurFiltre = null; App.rafraichir() }
            Couleur.entries.forEach { c ->
                puce(c.libelle, App.couleurFiltre == c, fondCouleurVin(c), couleurForteVin(c)) {
                    App.couleurFiltre = if (App.couleurFiltre == c) null else c; App.rafraichir()
                }
            }
        }
    }
    Cave.grouper(affiches, App.classement, annee, App.couleurFiltre).forEach { (titre, bouteilles) ->
        zone.add("h2", "groupe", titre.uppercase())
        bouteilles.forEach { if (Reglages.vueCompacte) ligneCompacte(zone, it) else ligneCave(zone, it) }
    }
}

/** Vins à boire bientôt ou qui arrivent à leur apogée : une ligne par sujet, à toucher pour voir lesquels. */
private fun bandeauAlertes(parent: HTMLElement) {
    val annee = App.annee
    val alertes = Alertes.nouvelles(App.cave, annee, Reglages.alertesFermees)
    if (alertes.isEmpty()) return
    parent.add("div", "alertes") {
        add("div", "alertes-lignes") {
            alertes.groupBy { it.type }.forEach { (type, l) ->
                add("button", "alerte") {
                    setAttribute("type", "button")
                    add("span", "point") { style.background = (if (type == TypeAlerte.A_BOIRE) Phase.DECLIN else Phase.APOGEE).couleur }
                    add("span", "alerte-texte", type.phrase(l.size))
                    add("span", null, "›") { setAttribute("aria-hidden", "true") }
                    clic { App.voirDansLaCave(type.libelle) { Alertes.type(it, annee) == type } }
                }
            }
        }
        bouton("✕", "alertes-fermer") {
            Reglages.alertesFermees = Alertes.retenir(Reglages.alertesFermees, alertes, annee)
            App.rafraichir()
        }.setAttribute("aria-label", "Fermer jusqu'à l'an prochain")
    }
}

/** Une ligne par vin, pour parcourir une grande cave ; tout le reste est dans la fiche. */
private fun ligneCompacte(parent: HTMLElement, b: BouteilleCave) {
    parent.add("article", if (b.quantite == 0) "vin-court compact epuise" else "vin-court compact") {
        style.borderLeftColor = couleurForteVin(b.couleur)
        add("div", "vin-texte") {
            add("div", "gras une-ligne", b.titre)
            add("div", "petit discret une-ligne", listOfNotNull(b.appellation?.nom, b.millesime?.toString()).joinToString(" · "))
            emplacement(b.rangement)
        }
        b.conseil(App.annee)?.let { pastille(it.statut, it.anneesAAttendre) }
        add("b", "quantite-court", "× ${b.quantite}")
        ouvrable(b.titre) { App.ouvrir(b) }
    }
}

private fun ligneCave(parent: HTMLElement, b: BouteilleCave) {
    val conseil = b.conseil(App.annee)
    val type = b.couleur
    val carte = parent.add("article", if (b.quantite == 0) "vin epuise" else "vin") { }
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
        ouvrable(listOfNotNull(b.titre, b.appellation?.libelle, b.millesime?.toString()).joinToString(", ")) { App.ouvrir(b) }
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
                add("div", "vin-apogee", if (passee) "Apogée ${apo.first}–${apo.last} · à boire avant $avant" else "Apogée ${apo.first}–${apo.last}")
            }
        }
        emplacement(b.rangement)
        add("div", "vin-pastilles") {
            conseil?.let { pastille(it.statut, it.anneesAAttendre) }
            b.noteSur100?.let { noteSur100(it) }
        }
    }
    // Compteur en colonne étroite (+ / nombre / −).
    corps.add("div", "compteur") {
        boutonCompteur("+", "Ajouter une bouteille") { App.changerQuantite(b.id, +1) }
        add("b", null, "${b.quantite}")
        // « − » : on sort une bouteille (bue, offerte…) ; une simple correction du nombre reste possible.
        boutonCompteur("−", "Sortir une bouteille", actif = b.quantite > 0) {
            dialogueSortie(b, corriger = { App.changerQuantite(b.id, -1) })
        }
    }
}
