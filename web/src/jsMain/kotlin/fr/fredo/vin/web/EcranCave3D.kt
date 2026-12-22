package fr.fredo.vin.web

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
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import kotlin.math.abs
import kotlin.math.ceil

/** Dessine une [SceneCave] dans la page, la fait tourner du doigt et l'anime tant que quelque chose bouge. */
private class ToileCave(val scene: SceneCave) : Peintre {
    val element = document.createElement("canvas") as HTMLCanvasElement
    var surPlace: ((Place?) -> Unit)? = null
    private val ctx = element.getContext("2d") as CanvasRenderingContext2D
    private val densite = window.devicePixelRatio.coerceIn(1.0, 3.0)
    private val images = mutableMapOf<Pair<Teinte, Boolean>, HTMLCanvasElement>()
    private var versionImages = -1
    private var enRoute = false
    private var avant = 0.0
    private val sansAnimation = window.matchMedia("(prefers-reduced-motion: reduce)").matches

    init {
        element.className = "toile-cave"
        element.setAttribute("role", "img")
        var departX = 0.0
        var dernierX = 0.0
        var glisse = false
        var appuye = false
        element.addEventListener("pointerdown", { ev ->
            departX = ev.asDynamic().clientX as Double; dernierX = departX; glisse = false; appuye = true
        })
        element.addEventListener("pointermove", { ev ->
            val x = ev.asDynamic().clientX as Double
            if (appuye && !glisse && abs(x - departX) > 8) {
                glisse = true
                dernierX = x
                runCatching { element.asDynamic().setPointerCapture(ev.asDynamic().pointerId) }
            }
            if (appuye && glisse) { scene.tourner(((x - dernierX) * 0.35).toFloat()); dernierX = x; animer() }
        })
        // Le navigateur a pris la main pour faire défiler la page.
        element.addEventListener("pointercancel", { appuye = false; glisse = true })
        element.addEventListener("pointerup", { appuye = false })
        element.addEventListener("click", { ev ->
            if (!glisse) {
                val cadre = element.getBoundingClientRect()
                surPlace?.invoke(scene.toucher(((ev.asDynamic().clientX as Double) - cadre.left).toFloat(), ((ev.asDynamic().clientY as Double) - cadre.top).toFloat()))
            }
        })
    }

    fun ajuster(largeur: Double) {
        if (largeur <= 0) return
        if (abs(scene.largeur - largeur) > 0.5) scene.dimensionner(largeur.toFloat())
        animer()
    }

    fun animer() {
        if (sansAnimation) scene.terminer()
        if (enRoute) return
        enRoute = true
        avant = 0.0
        window.requestAnimationFrame(::image)
    }

    private fun image(t: Double) {
        if (!document.body!!.contains(element)) { enRoute = false; return }
        val bouge = scene.avancer(if (avant == 0.0) 16f else (t - avant).toFloat().coerceIn(1f, 60f))
        avant = t
        peindre()
        if (bouge) window.requestAnimationFrame(::image) else enRoute = false
    }

    private fun peindre() {
        if (scene.largeur <= 0f) return
        val l = ceil(scene.largeur * densite).toInt()
        val h = ceil(scene.hauteur * densite).toInt()
        if (element.width != l || element.height != h) {
            element.width = l; element.height = h
            element.style.height = "${scene.hauteur}px"
        }
        if (versionImages != scene.version) { images.clear(); versionImages = scene.version }
        ctx.setTransform(densite, 0.0, 0.0, densite, 0.0, 0.0)
        ctx.clearRect(0.0, 0.0, scene.largeur.toDouble(), scene.hauteur.toDouble())
        scene.dessiner(this)
        ctx.globalAlpha = 1.0
    }

    private fun CanvasRenderingContext2D.remplir(f: Facette, joint: Boolean) {
        beginPath()
        f.x.indices.forEach { if (it == 0) moveTo(f.x[0].toDouble(), f.y[0].toDouble()) else lineTo(f.x[it].toDouble(), f.y[it].toDouble()) }
        closePath()
        val couleur = "#" + f.couleur.toString(16).padStart(6, '0')
        fillStyle = couleur
        fill()
        // Un trait de la même couleur cache la jointure entre deux facettes voisines.
        if (joint) { strokeStyle = couleur; lineWidth = 0.7; stroke() }
    }

    private fun imageDe(teinte: Teinte, culot: Boolean): HTMLCanvasElement = images.getOrPut(teinte to culot) {
        val r = ceil(scene.rayonImage).toDouble()
        val c = document.createElement("canvas") as HTMLCanvasElement
        c.width = ceil(2 * r * densite).toInt(); c.height = c.width
        val g = c.getContext("2d") as CanvasRenderingContext2D
        g.setTransform(densite, 0.0, 0.0, densite, r * densite, r * densite)
        scene.facettes(teinte, culot).forEach { g.remplir(it, joint = true) }
        c
    }

    override fun forme(f: Facette, alpha: Float) { ctx.globalAlpha = alpha.toDouble(); ctx.remplir(f, joint = false) }

    override fun bouteille(teinte: Teinte, culot: Boolean, x: Float, y: Float, alpha: Float) {
        val c = imageDe(teinte, culot)
        val cote = c.width / densite
        val r = ceil(scene.rayonImage).toDouble()
        ctx.globalAlpha = alpha.toDouble()
        ctx.drawImage(c, x - r, y - r, cote, cote)
    }

    override fun texte(texte: String, x: Float, y: Float, alpha: Float) {
        ctx.globalAlpha = alpha.toDouble()
        ctx.fillStyle = "#6B5359"
        ctx.font = "700 13px -apple-system, BlinkMacSystemFont, Roboto, sans-serif"
        ctx.asDynamic().textBaseline = "middle"
        ctx.fillText(texte, x.toDouble(), y.toDouble())
    }
}

/** État de l'écran « Cave en 3D », gardé quand on passe par une fiche ou un autre onglet. */
object EtatCave3D {
    var casier: String? = null
    var recherche = ""
    var filtre: FiltreGarde? = null
    /** Bouteille touchée : elle sort de son rang, et tout son vin passe au vert. */
    var choisie: Place? = null
    /** Vin dont on range les bouteilles : toutes à la fois à partir de la place touchée, ou une par une. */
    var aPlacer: String? = null
    var uneParUne = false
    /** Bouteilles que l'on vient de ranger d'un coup, tant qu'on peut encore annuler ; [lotVin] : leur vin, s'il est seul. */
    var lot: Set<Place> = emptySet()
    var lotVin: String? = null
    var deplacement = false
    /** Casier en construction ou en modification. */
    var brouillon: Casier? = null

    fun reposer() { choisie = null; aPlacer = null; uneParUne = false; lot = emptySet(); lotVin = null; deplacement = false }
}

private var toile: ToileCave? = null

private fun nouvelleToile() = ToileCave(SceneCave()).also { toile = it }

/** Sur la fiche d'un vin : le retrouver dans la cave en 3D, ou lui donner une place. */
fun lienCave3D(parent: HTMLElement, b: BouteilleCave) {
    if (App.casiers.isEmpty()) return
    val place = App.casiers.firstNotNullOfOrNull { c -> Casiers.occupants(App.cave, c).entries.firstOrNull { it.value.id == b.id }?.key }
    parent.add("button", "btn large") {
        setAttribute("type", "button")
        innerHTML = Icones.CASIER
        add("span", null, if (place != null) "Voir dans la cave 3D" else "Ranger dans la cave 3D")
        clic {
            val e = EtatCave3D
            e.reposer(); e.recherche = ""; e.filtre = null; e.brouillon = null
            if (place != null) { e.casier = place.casier; e.choisie = place } else e.aPlacer = b.id
            toile = null
            App.aller(Ecran.Cave3D)
        }
    }
}

fun ecranCave3D(contenu: HTMLElement) {
    val e = EtatCave3D
    e.brouillon?.let { construction(contenu, it); return }
    if (App.casiers.isEmpty()) {
        contenu.add("div", "vide") {
            add("div", "vide-emoji").innerHTML = Icones.CASIER
            add("p", null, "Construis ta cave, puis range chaque bouteille à sa place.")
            bouton("Construire ma cave", "btn plein") {
                e.brouillon = Casier(App.nouvelId(), "Ma cave", rangees = 5, colonnes = 6); toile = null; App.rafraichir()
            }
        }
        return
    }

    val ligne = contenu.add("div", "ligne-recherche")
    val boite = ligne.add("label", "recherche")
    boite.add("span", "recherche-icone") { innerHTML = Icones.LOUPE }
    val champ = document.createElement("input") as HTMLInputElement
    champ.type = "search"
    champ.placeholder = "Où est mon vin ?"
    champ.setAttribute("aria-label", "Chercher un vin dans la cave en 3D")
    champ.value = e.recherche
    boite.appendChild(champ)
    val filtres = contenu.add("div", "puces")
    val puces = contenu.add("div", "puces")
    val message = contenu.add("div")
    val t = toile ?: nouvelleToile()
    contenu.appendChild(t.element)
    contenu.add("p", "petit discret centre-texte", "Glisse le doigt pour tourner la cave.")
    val gestion = contenu.add("div", "boutons-cave")
    val panneau = contenu.add("div", "panneau-cave")

    var montree: Place? = null

    /** Remet l'écran à jour sans refaire la toile : l'animation continue. */
    fun remplir() {
        val cave = App.cave
        val casier = App.casiers.firstOrNull { it.id == e.casier } ?: App.casiers.first().also { e.casier = it.id }
        val occupants = Casiers.occupants(cave, casier)
        if (e.choisie?.let { it !in occupants } == true) { e.choisie = null; e.deplacement = false }
        val choisi = e.choisie?.let { occupants[it] }
        val aPlacer = cave.firstOrNull { it.id == e.aPlacer && Casiers.aRanger(it, App.casiers) > 0 }
        if (aPlacer == null) e.aPlacer = null
        val lot = e.lot
        val cherches = Casiers.cherches(cave, e.recherche, e.filtre, App.annee)
        val ids = when {
            aPlacer != null -> setOf(aPlacer.id)
            choisi != null -> setOf(choisi.id)
            else -> cherches?.map { it.id }?.toSet()
        }
        fun trouvees(c: Casier) = if (lot.isNotEmpty()) lot.filter(c::contient).toSet() else Casiers.occupants(cave, c).filterValues { ids != null && it.id in ids }.keys
        val visees = if (ids == null && lot.isEmpty()) null else trouvees(casier)

        filtres.vider()
        FiltreGarde.entries.forEach { f ->
            filtres.puce(f.libelle, e.filtre == f) { e.filtre = if (e.filtre == f) null else f; e.reposer(); allerAuPremier(); remplir() }
        }
        puces.vider()
        puces.style.display = if (App.casiers.size > 1) "" else "none"
        App.casiers.forEach { c ->
            val n = if (ids == null && lot.isEmpty()) 0 else trouvees(c).size
            puces.puce(if (n > 0) "${c.nom} ($n)" else c.nom, c.id == casier.id) {
                if (e.casier != c.id) { e.casier = c.id; if (e.aPlacer == null && e.lot.isEmpty()) e.reposer(); remplir() }
            }
        }
        gestion.vider()
        gestion.bouton("Modifier ce casier", "btn petit") { e.reposer(); e.brouillon = casier; toile = null; App.rafraichir() }
        gestion.bouton("Ajouter un casier", "btn petit") {
            e.reposer(); toile = null
            e.brouillon = Casier(App.nouvelId(), "Casier ${App.casiers.size + 1}", rangees = 5, colonnes = 6)
            App.rafraichir()
        }

        message.vider()
        val reste = cave.sumOf { Casiers.aRanger(it, App.casiers) }
        if (cherches != null && choisi == null && aPlacer == null && lot.isEmpty()) {
            val rangees = App.casiers.sumOf { trouvees(it).size }
            val sansPlace = cherches.sumOf { Casiers.aRanger(it, App.casiers) }
            message.add("p", "resultat-cave", when {
                cherches.isEmpty() -> "Aucun vin ne correspond."
                rangees == 0 -> "$sansPlace ${pluriel(sansPlace, "bouteille trouvée", "bouteilles trouvées")}, sans place dans la cave 3D."
                else -> "$rangees ${pluriel(rangees, "bouteille")} en vert" + if (sansPlace > 0) ", $sansPlace sans place." else "."
            }) { setAttribute("role", "status") }
        } else if (reste > 0 && aPlacer == null && choisi == null && lot.isEmpty()) {
            message.bouton("$reste ${pluriel(reste, "bouteille")} à ranger", "btn large") { choisirVin(null, ::remplir) }
        }

        t.element.setAttribute("aria-label", "${casier.nom} en 3D : ${occupants.size} ${pluriel(occupants.size, "bouteille")} sur ${casier.capacite} places" +
            if (visees != null) ", ${visees.size} en vert" else "")
        t.scene.montrer(casier, occupants.mapValues { Teinte.de(it.value.couleur) }, visees, e.choisie, aPlacer != null || e.deplacement)
        t.surPlace = { p -> toucher(p, occupants, ::remplir) }
        t.ajuster(t.element.parentElement?.let { it.clientWidth - 32.0 } ?: 0.0)

        panneau.vider()
        when {
            aPlacer != null -> panneau.add("div", "carte") {
                val n = Casiers.aRanger(aPlacer, App.casiers)
                add("div", "gras", aPlacer.titre)
                val libres = Casiers.libres(cave, App.casiers)
                add("p", "petit", when {
                    libres == 0 -> "Ta cave est pleine. Ajoute un casier, ou des couches à une rangée."
                    n > 1 && !e.uneParUne -> "$n bouteilles à ranger. Touche une place verte : elles se rangent toutes à partir de là."
                    else -> "Touche une place verte. Encore $n ${pluriel(n, "bouteille")} à ranger."
                })
                add("div", "boutons-cave") {
                    if (libres > 0) bouton("Choisir pour moi", "btn petit plein") { rangerLot(aPlacer.id, null); remplir() }
                    if (libres > 0 && n > 1) bouton(if (e.uneParUne) "Toutes ensemble" else "Une par une", "btn petit") { e.uneParUne = !e.uneParUne; remplir() }
                    bouton("Terminé", "btn petit") { e.reposer(); remplir() }
                }
            }
            lot.isNotEmpty() -> panneau.add("div", "carte") {
                add("div", "gras", "${lot.size} ${pluriel(lot.size, "bouteille rangée", "bouteilles rangées")}") { setAttribute("role", "status") }
                cave.firstOrNull { it.id == e.lotVin }?.let { add("p", "petit", "${it.titre} : ${Casiers.description(lot.toList(), App.casiers)}.") }
                val sansPlace = cave.filter { e.lotVin == null || it.id == e.lotVin }.sumOf { Casiers.aRanger(it, App.casiers) }
                if (sansPlace > 0) add("p", "petit", "$sansPlace ${pluriel(sansPlace, "bouteille reste", "bouteilles restent")} à ranger, faute de place ici.")
                add("div", "boutons-cave") {
                    bouton("OK", "btn petit plein") { e.reposer(); remplir() }
                    bouton("Annuler", "btn petit") {
                        val vin = e.lotVin
                        App.mettreAJour(Casiers.liberer(App.cave, App.casiers, lot))
                        e.reposer(); e.aPlacer = vin; remplir()
                    }
                }
            }
            choisi != null -> panneau.add("div", "carte") { bouteilleChoisie(this, choisi, visees.orEmpty().size, ::remplir) }
        }
        if (choisi != null && e.choisie != montree) e.choisie?.let { p ->
            // La fiche courte ne doit pas cacher la bouteille que l'on vient de toucher.
            val y = t.element.getBoundingClientRect().top + t.scene.positionY(p)
            val bas = panneau.getBoundingClientRect().top - 60
            val decalage = if (y > bas) y - bas else if (y < 110) y - 110 else 0.0
            if (decalage != 0.0) window.asDynamic().scrollBy(0, decalage)
        }
        montree = e.choisie
    }
    champ.addEventListener("input", { e.recherche = champ.value; e.reposer(); allerAuPremier(); remplir() })
    remplir()
    // La largeur n'est connue qu'une fois la page affichée ; elle change si le téléphone tourne.
    lateinit var taille: (org.w3c.dom.events.Event) -> Unit
    taille = { if (document.body!!.contains(t.element)) t.ajuster(contenu.clientWidth - 32.0) else window.removeEventListener("resize", taille) }
    window.addEventListener("resize", taille)
}

/** Si le casier affiché n'a aucune bouteille cherchée, montre le premier qui en a une. */
private fun allerAuPremier() {
    val e = EtatCave3D
    val ids = Casiers.cherches(App.cave, e.recherche, e.filtre, App.annee)?.map { it.id }?.toSet() ?: return
    fun contient(c: Casier) = Casiers.occupants(App.cave, c).values.any { it.id in ids }
    if (App.casiers.any { it.id == e.casier && contient(it) }) return
    App.casiers.firstOrNull(::contient)?.let { e.casier = it.id }
}

/** Enregistre un rangement fait d'un coup, et montre où sont les bouteilles. */
private fun garderLot(nouvelle: List<BouteilleCave>, vin: String?) {
    val e = EtatCave3D
    val lot = Casiers.nouvelles(App.cave, nouvelle)
    if (lot.isEmpty()) return
    App.mettreAJour(nouvelle)
    e.reposer()
    e.lot = lot; e.lotVin = vin
    if (lot.none { it.casier == e.casier }) e.casier = lot.first().casier
}

private fun rangerLot(vin: String, depart: Place?) = garderLot(Casiers.rangerLot(App.cave, App.casiers, vin, depart), vin)

/** Range à partir de [place] : une bouteille s'il n'y en a qu'une ou si on les pose une par une, sinon toutes. */
private fun poser(vin: String, place: Place) {
    val n = App.cave.firstOrNull { it.id == vin }?.let { Casiers.aRanger(it, App.casiers) } ?: 0
    if (n > 1 && !EtatCave3D.uneParUne) rangerLot(vin, place) else App.mettreAJour(Casiers.ranger(App.cave, App.casiers, vin, place))
}

private fun toucher(p: Place?, occupants: Map<Place, BouteilleCave>, remplir: () -> Unit) {
    val e = EtatCave3D
    if (p != null && e.lot.isNotEmpty()) e.reposer()
    val vin = e.aPlacer
    val de = e.choisie
    when {
        p == null -> if (vin == null && !e.deplacement) e.choisie = null
        vin != null -> if (p !in occupants) poser(vin, p)
        e.deplacement && de != null -> if (p !in occupants) {
            App.mettreAJour(Casiers.deplacer(App.cave, App.casiers, de, p))
            e.choisie = p; e.deplacement = false
        }
        p in occupants -> e.choisie = if (e.choisie == p) null else p
        else -> { e.choisie = null; choisirVin(p, remplir) }
    }
    remplir()
}

/** Liste des vins à ranger ; les bouteilles du vin choisi se rangent tout de suite à partir de [place]. */
private fun choisirVin(place: Place?, remplir: () -> Unit) {
    val vins = App.cave.filter { Casiers.aRanger(it, App.casiers) > 0 }.sortedBy { it.titre }
    dialogue("Quel vin ranger${if (place != null) " ici" else ""} ?",
        if (vins.isEmpty()) "Toutes tes bouteilles ont déjà une place." else null) { fermer ->
        if (place == null && vins.size > 1 && Casiers.libres(App.cave, App.casiers) > 0) bouton("Tout ranger pour moi", "btn large plein") {
            fermer(); garderLot(Casiers.rangerTout(App.cave, App.casiers), null); remplir()
        }
        vins.forEach { b ->
            bouton("", "btn large version") {
                fermer()
                EtatCave3D.reposer()
                EtatCave3D.aPlacer = b.id
                if (place != null) poser(b.id, place)
                remplir()
            }.apply {
                add("span", "gras", b.titre)
                add("span", "petit discret", listOfNotNull(b.appellation?.nom, b.millesime?.toString(), "${Casiers.aRanger(b, App.casiers)} à ranger").joinToString(" · "))
            }
        }
        bouton(if (vins.isEmpty()) "OK" else "Annuler", "btn texte") { fermer() }
    }
}

private fun bouteilleChoisie(carte: HTMLElement, b: BouteilleCave, enVert: Int, remplir: () -> Unit) {
    val e = EtatCave3D
    val place = e.choisie ?: return
    carte.add("div", "tete-choisie") {
        add("div") {
            add("div", "gras", b.titre)
            add("div", "petit discret", listOfNotNull(b.appellation?.nom, b.millesime?.toString()).joinToString(" · "))
            add("div", "petit", App.casiers.first { it.id == place.casier }.nomPlace(place) +
                if (enVert > 1) " · $enVert bouteilles de ce vin ici" else "")
        }
        b.conseil(App.annee)?.let { pastille(it.statut, it.anneesAAttendre) }
    }
    if (e.deplacement) {
        carte.add("p", "petit", "Touche la nouvelle place, en vert.")
        carte.add("div", "boutons-cave") {
            bouton("Enlever de sa place", "btn petit") {
                App.mettreAJour(Casiers.liberer(App.cave, App.casiers, place)); e.reposer(); remplir()
            }
            bouton("Annuler", "btn petit") { e.deplacement = false; remplir() }
        }
        return
    }
    carte.add("div", "boutons-cave") {
        bouton("Voir la fiche", "btn petit plein") { App.ouvrir(b, depuis = Ecran.Cave3D) }
        bouton("Déplacer", "btn petit") { e.deplacement = true; remplir() }
        bouton("Sortir", "btn petit") { dialogueSortie(b, place = place) }
    }
}

// ---------------------------------------------------------------- Construction d'un casier

private fun construction(contenu: HTMLElement, depart: Casier) {
    val e = EtatCave3D
    val existant = App.casiers.firstOrNull { it.id == depart.id }
    var casier = depart
    val t = toile ?: nouvelleToile()
    contenu.champ("Nom", casier.nom, "Cave du salon") { casier = casier.copy(nom = it); e.brouillon = casier }
    val reglages = contenu.add("div", "carte")
    contenu.appendChild(t.element)
    val pied = contenu.add("div", "dialogue-boutons")

    /** Rangée que l'on règle ; null : toutes à la fois. */
    var rangee: Int? = null

    fun remplir() {
        reglages.vider()
        if (rangee?.let { it >= casier.rangees } == true) rangee = null
        fun compteur(nom: String, valeur: Int, maximum: Int, affichage: String = "$valeur", change: (Int) -> Unit) = reglages.add("div", "reglage-casier") {
            add("span", "gras", nom)
            fun choisir(v: Int) { change(v); e.brouillon = casier; remplir() }
            boutonCompteur("−", "$nom : une de moins", actif = valeur > 1) { choisir(valeur - 1) }
            add("b", null, affichage)
            boutonCompteur("+", "$nom : une de plus", actif = valeur < maximum) { choisir(valeur + 1) }
        }
        compteur("Rangées", casier.rangees, Casier.RANGEES_MAX) { casier = casier.avecRangees(it) }
        reglages.add("p", "etiquette", "Devant, on voit")
        reglages.add("div", "puces") {
            listOf("Les goulots" to false, "Les fonds de bouteille" to true).forEach { (nom, culots) ->
                puce(nom, casier.culots == culots) { casier = casier.copy(culots = culots); e.brouillon = casier; remplir() }
            }
        }
        reglages.add("p", "etiquette", "Rangée à régler")
        reglages.add("div", "puces") {
            puce("Toutes", rangee == null) { rangee = null; remplir() }
            casier.clayettes.indices.forEach { r ->
                val puce = puce("R${r + 1}", rangee == r) { rangee = r; remplir() }
                // La rangée choisie sur le dessin peut être hors de l'écran.
                if (rangee == r) window.requestAnimationFrame { scrollLeft = (puce.offsetLeft - clientWidth / 2).toDouble() }
            }
        }
        val reglees = casier.clayettes.filterIndexed { i, _ -> rangee == null || rangee == i }
        /** Un réglage de la rangée choisie ; « 5 à 6 » quand toutes ne sont pas pareilles. */
        fun reglage(nom: String, maximum: Int, lire: (Clayette) -> Int, change: (Clayette, Int) -> Clayette) {
            val petit = reglees.minOf(lire)
            val grand = reglees.maxOf(lire)
            compteur(nom, grand, maximum, if (petit == grand) "$grand" else "$petit à $grand") { v -> casier = casier.regler(rangee) { change(it, v) } }
        }
        reglage("Bouteilles côte à côte", Casier.COLONNES_MAX, { it.colonnes }) { c, v -> c.copy(colonnes = v) }
        reglage("Couches empilées", Casier.COUCHES_MAX, { it.couches }) { c, v -> c.copy(couches = v) }
        reglage("Bouteilles en profondeur", Casier.PROFONDEUR_MAX, { it.profondeur }) { c, v -> c.copy(profondeur = v) }
        reglages.add("p", "petit discret", "${casier.capacite} ${pluriel(casier.capacite, "place")}. La rangée 1 est en haut. Touche une rangée du dessin pour la régler.")
        val occupants = Casiers.occupants(App.cave, casier)
        val perdues = (existant?.let { Casiers.occupants(App.cave, it).size } ?: 0) - occupants.size
        if (perdues > 0) reglages.add("p", "erreur", "$perdues ${pluriel(perdues, "bouteille n'aura plus de place", "bouteilles n'auront plus de place")} : à ranger de nouveau.")
        // Le casier se montre plein : bouteilles déjà rangées en couleur, les autres en pâle.
        t.scene.montrer(casier, casier.places().associateWith { p -> occupants[p]?.let { Teinte.de(it.couleur) } ?: Teinte.PALE }, rangee?.let { casier.places(it).toSet() }, null, false)
        // Toucher une rangée du dessin la choisit.
        t.surPlace = { p -> rangee = p?.rangee; remplir() }
        t.element.setAttribute("aria-label", "Aperçu du casier : ${casier.rangees} rangées, ${casier.capacite} places")
        t.ajuster(contenu.clientWidth - 32.0)
    }
    fun quitter() { e.brouillon = null; toile = null; App.aller(Ecran.Cave3D) }
    pied.bouton(if (existant == null) "Construire" else "Enregistrer", "btn plein large") {
        val fini = casier.copy(nom = casier.nom.trim().ifEmpty { "Ma cave" })
        App.changerCasiers(if (existant == null) App.casiers + fini else App.casiers.map { if (it.id == fini.id) fini else it })
        e.casier = fini.id
        quitter()
    }
    if (existant != null) pied.bouton("Supprimer ce casier", "btn danger large") {
        dialogue("Supprimer « ${existant.nom} » ?", "Tes bouteilles restent dans ta cave ; elles seront à ranger ailleurs.") { fermer ->
            bouton("Supprimer le casier", "btn plein danger large") { fermer(); App.changerCasiers(App.casiers.filter { it.id != existant.id }); e.casier = null; quitter() }
            bouton("Annuler", "btn texte") { fermer() }
        }
    }
    pied.bouton("Annuler", "btn texte") { quitter() }
    remplir()
}
