package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Domaines
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.Identification
import fr.fredo.vin.core.MotifCopie
import fr.fredo.vin.core.Producteurs
import fr.fredo.vin.core.Reconnaissance
import fr.fredo.vin.core.VinsConnus
import fr.fredo.vin.core.aVerifier
import fr.fredo.vin.core.cepagesReconnus
import fr.fredo.vin.core.degreOuBase
import fr.fredo.vin.core.nomAvecCuvee
import kotlinx.coroutines.await
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import org.w3c.files.File
import org.w3c.files.get
import kotlin.js.Date

sealed class Ecran {
    object Cave : Ecran()
    object Accords : Ecran()
    object Stats : Ecran()
    object Cave3D : Ecran()
    class Lecture(val apercu: String, var message: String) : Ecran()
    /** Après la 1re photo : 2 = autre côté de l'étiquette, 3 = contre-étiquette. */
    class PhotoSuivante(
        val apercu: String, val jpeg: Blob, val lignes: List<String>, val numero: Int, val parPhoto: List<List<String>>,
    ) : Ecran()
    class Fiche(val etat: EtatFiche) : Ecran()
    class Erreur(val message: String) : Ecran()

    val estOnglet get() = this is Cave || this is Accords || this is Stats || this is Cave3D
}

object App {
    val annee: Int = Date().getFullYear()
    var cave: List<BouteilleCave> = emptyList()
    /** Casiers construits par l'utilisateur, pour la cave en 3D. */
    var casiers: List<Casier> = emptyList()
        private set
    var ecran: Ecran = Ecran.Cave
    private var origine: Ecran? = null
    var majDisponible: (() -> Unit)? = null

    // État de l'écran Ma cave
    var classement = Cave.Classement.URGENCE
    var couleurFiltre: Couleur? = null
    /** 0 = En cave, 1 = Consommées (chaque bouteille sortie, datée), 2 = Épuisées. */
    var onglet = 0
    var recherche = ""
    var afficherTri = false
    /** Filtre posé depuis les Statistiques (« À boire », une couleur, une région…) et affiché dans Ma cave. */
    class FiltreCave(val libelle: String, val garder: (BouteilleCave) -> Boolean)
    var filtre: FiltreCave? = null

    /** Ouvre Ma cave (onglet En cave) avec seulement les bouteilles choisies ([garder] null : toute la cave). */
    fun voirDansLaCave(libelle: String, garder: ((BouteilleCave) -> Boolean)?) {
        filtre = garder?.let { FiltreCave(libelle, it) }
        onglet = 0
        allerALaCave()
    }

    // État de Mets & vins
    var plat = ""

    private lateinit var racine: HTMLElement

    fun demarrer() {
        racine = document.getElementById("app") as HTMLElement
        afficher()
        // Domaines et cuvées connus (X-Wines) : chargés en arrière-plan, utilisés dès le premier scan.
        portee.launch {
            runCatching {
                val rep = window.fetch("vins-connus.tsv").await()
                if (rep.ok) VinsConnus.charger(rep.text().await())
            }
        }
        portee.launch {
            try {
                casiers = Stockage.chargerCasiers()
                val lu = Stockage.chargerCave()
                cave = lu.cave
                caveChargee = true
                afficher()
                if (lu.remise) dialogue("Ta cave a été réparée",
                    "Elle était abîmée. J'ai remis la dernière copie automatique" +
                        lu.copie?.let { " (${dateEtHeure(it.date)})" }.orEmpty() +
                        ", avec ${cave.size} ${pluriel(cave.size, "vin")}. Vérifie tes derniers ajouts.") { fermer ->
                    bouton("OK", "btn plein") { fermer() }
                }
                if (lu.perdue) dialogue("Ta cave n'a pas pu être lue",
                    "Aucune copie n'est disponible dans l'appli. Le contenu abîmé est gardé de côté. " +
                        "Si tu as une sauvegarde, tu peux la restaurer.") { fermer ->
                    bouton("Restaurer une sauvegarde", "btn plein large") { fermer(); restaurer() }
                    bouton("Plus tard", "btn texte") { fermer() }
                }
            } catch (e: Throwable) {
                dialogue("Ta cave n'a pas pu être lue",
                    "Ferme l'appli puis rouvre-la : rien n'a été effacé. (${e.message})") { fermer ->
                    bouton("OK", "btn plein") { fermer() }
                }
            }
        }
    }

    /** Tant que la cave du téléphone n'a pas été lue, rien n'est enregistré : on risquerait de l'écraser. */
    private var caveChargee = false

    fun caveLue(): Boolean {
        if (!caveChargee) annoncer("Ta cave n'a pas encore pu être lue : ferme l'appli puis rouvre-la.")
        return caveChargee
    }

    // ------------------------------------------------ Navigation

    fun aller(e: Ecran, garderDefilement: Boolean = false) {
        val memeEcran = e::class == ecran::class
        ecran = e
        val y = window.scrollY
        afficher()
        window.scrollTo(0.0, if (garderDefilement && memeEcran) y else 0.0)
    }

    fun rafraichir() = aller(ecran, garderDefilement = true)

    fun allerALaCave() { origine = null; aller(Ecran.Cave) }
    fun ouvrir(b: BouteilleCave, depuis: Ecran? = null) {
        origine = depuis
        aller(Ecran.Fiche(EtatFiche(b, nouvelle = false)))
    }

    /** « ‹ Retour » : ne quitte jamais une saisie en cours sans prévenir. */
    fun retourOuDemander() {
        val fiche = (ecran as? Ecran.Fiche)?.etat
        if (fiche == null || !fiche.saisieNonEnregistree) { retour(); return }
        dialogue(
            if (fiche.nouvelle) "Enregistrer cette bouteille\u00A0?" else "Enregistrer tes modifications\u00A0?",
            if (fiche.nouvelle) "Elle n'est pas encore dans ta cave." else "Elles seront perdues si tu quittes la fiche maintenant.",
        ) { fermer ->
            bouton("Enregistrer", "btn plein large") { fermer(); fiche.enregistrer() }
            bouton("Quitter sans enregistrer", "btn danger large") { fermer(); retour() }
            bouton("Continuer la saisie", "btn texte") { fermer() }
        }
    }

    fun retour() {
        val o = origine
        origine = null
        if (ecran is Ecran.Fiche && o != null) aller(o) else allerALaCave()
    }

    fun afficher() {
        racine.vider()
        val e = ecran
        val barre = racine.add("header", "barre")
        if (!e.estOnglet) barre.bouton("‹ Retour", "lien-retour") { retourOuDemander() }
        barre.add("h1", null, when (e) {
            is Ecran.Fiche -> if (e.etat.nouvelle) "Nouvelle bouteille" else "Ma bouteille"
            Ecran.Accords -> "Mets & vins"
            Ecran.Stats -> "Statistiques"
            Ecran.Cave3D -> "Cave en 3D"
            is Ecran.Lecture, is Ecran.PhotoSuivante -> "Scanner une étiquette"
            else -> Cave.totalBouteilles(cave).let { n -> if (n > 0) "Ma cave ($n)" else "Ma cave" }
        })
        val actions = barre.add("div", "actions")
        // Nouvelle version : un bouton doré bien visible, en un seul geste.
        if (e.estOnglet) majDisponible?.let { installer ->
            actions.add("button", "btn-maj") {
                setAttribute("type", "button")
                innerHTML = Icones.MAJ
                add("span", null, " Mettre à jour")
                clic { textContent = "Mise à jour…"; installer() }
            }
        }
        if (e.estOnglet) menuPrincipal(actions)
        if (e is Ecran.Fiche) {
            if (e.etat.edition) actions.bouton("Enregistrer", "btn plein petit") { e.etat.enregistrer() }
            else actions.bouton("Modifier", "btn plein petit") { e.etat.edition = true; rafraichir() }
        }
        val contenu = racine.add("main", if (e.estOnglet) "contenu avec-onglets" else "contenu")
        when (e) {
            Ecran.Cave -> ecranCave(contenu)
            Ecran.Accords -> ecranAccords(contenu)
            Ecran.Stats -> ecranStats(contenu)
            Ecran.Cave3D -> ecranCave3D(contenu)
            is Ecran.Lecture -> ecranLecture(contenu, e)
            is Ecran.PhotoSuivante -> ecranPhotoSuivante(contenu, e)
            is Ecran.Fiche -> ecranFiche(contenu, e.etat)
            is Ecran.Erreur -> contenu.add("div", "centre") {
                add("p", null, e.message)
                bouton("Retour à la cave", "btn plein") { allerALaCave() }
            }
        }
        if (e.estOnglet) barreOnglets(racine, e)
    }

    private fun barreOnglets(parent: HTMLElement, e: Ecran) {
        val nav = parent.add("nav", "onglets")
        fun onglet(libelle: String, icone: String, cible: Ecran) {
            nav.add("button", if (e == cible) "onglet actif" else "onglet") {
                setAttribute("type", "button")
                innerHTML = icone
                add("span", null, libelle)
                clic { if (e != cible) { origine = null; aller(cible) } }
            }
        }
        onglet("Ma cave", Icones.VERRE, Ecran.Cave)
        onglet("Cave 3D", Icones.CASIER, Ecran.Cave3D)
        onglet("Mets & vins", Icones.COUVERTS, Ecran.Accords)
        onglet("Statistiques", Icones.STATS, Ecran.Stats)
    }

    private fun menuPrincipal(parent: HTMLElement) {
        val ancre = parent.add("div", "menu-ancre")
        ancre.add("button", "icone-btn") {
            setAttribute("type", "button"); setAttribute("aria-label", "Menu")
            innerHTML = Icones.MENU
            clic {
                document.querySelector(".menu")?.let { it.remove(); return@clic }
                val menu = ancre.add("div", "menu")
                fun ligne(texte: String, action: () -> Unit) = menu.add("button", "menu-ligne", texte) {
                    setAttribute("type", "button"); clic { menu.remove(); action() }
                }
                ligne("Sauvegarder ma cave") { sauvegarder() }
                ligne("Restaurer une sauvegarde") { restaurer() }
                ligne("Versions précédentes") { choisirVersion() }
                ligne("Partager la liste de ma cave") { partagerListe() }
                ligne("Installer sur l'iPhone") { aideInstallation() }
                document.addEventListener("click", { menu.remove() }, js("({ once: true })"))
            }
        }
    }

    // ------------------------------------------------ Cave : modifications

    fun mettreAJour(nouvelle: List<BouteilleCave>) {
        if (!caveLue()) return
        val accordee = Casiers.accorder(nouvelle, casiers)
        cave = accordee
        portee.launch {
            runCatching { Stockage.sauverCave(accordee) }.onFailure { annoncer("Enregistrement impossible : ${it.message}") }
        }
    }

    /** Casiers construits, modifiés ou supprimés : les bouteilles qui perdent leur place sont à ranger. */
    fun changerCasiers(nouveaux: List<Casier>) {
        if (!caveLue()) return
        val avant = casiers
        casiers = nouveaux
        portee.launch {
            runCatching { Stockage.sauverCasiers(nouveaux) }.onFailure { annoncer("Enregistrement impossible : ${it.message}") }
        }
        mettreAJour(Casiers.changer(cave, avant, nouveaux))
    }

    fun changerQuantite(id: String, delta: Int) {
        mettreAJour(cave.map { if (it.id == id) it.copy(quantite = maxOf(0, it.quantite + delta)) else it })
        rafraichir()
    }

    /** Sort une bouteille (bue, offerte, abîmée) : stock −1 et ligne d'historique ; la fiche ouverte est mise à jour. */
    fun sortir(id: String, motif: fr.fredo.vin.core.MotifSortie, commentaire: String, note: Int?, place: fr.fredo.vin.core.Place? = null) {
        val sortie = fr.fredo.vin.core.SortieCave(dateLocale(), motif, commentaire, note)
        // Sortie depuis la cave en 3D : c'est cette place-là qui se libère (la dernière bouteille perd la sienne toute seule).
        if (place != null && cave.any { it.id == id && it.quantite > 1 }) cave = Casiers.liberer(cave, casiers, place)
        remplacer(id) { Cave.sortir(it, sortie) }
    }

    /** Note où le vin est rangé, sans passer par la modification de la fiche. */
    fun ranger(id: String, emplacement: String) = remplacer(id) { Cave.ranger(it, emplacement) }

    fun annulerDerniereSortie(id: String) = remplacer(id, Cave::annulerDerniereSortie)

    private fun remplacer(id: String, changement: (BouteilleCave) -> BouteilleCave) {
        mettreAJour(cave.map { if (it.id == id) changement(it) else it })
        val e = ecran
        if (e is Ecran.Fiche && e.etat.bouteille.id == id && !e.etat.nouvelle) {
            cave.firstOrNull { it.id == id }?.let { ecran = Ecran.Fiche(EtatFiche(it, nouvelle = false)) }
        }
        rafraichir()
    }

    /** Date du jour (heure du téléphone) au format AAAA-MM-JJ. */
    private fun dateLocale(): String {
        val d = Date()
        fun deux(n: Int) = n.toString().padStart(2, '0')
        return "${d.getFullYear()}-${deux(d.getMonth() + 1)}-${deux(d.getDate())}"
    }

    fun supprimer(b: BouteilleCave) {
        portee.launch {
            Stockage.supprimerPhoto(b.photo)
            Photos.oublier(b.photo)
            mettreAJour(cave.filterNot { it.id == b.id })
            allerALaCave()
        }
    }

    /** Domaines connus + noms déjà saisis dans la cave : servent à corriger les fautes de lecture. */
    fun nomsConnus(): List<String> = Producteurs.connus + cave.map { it.producteur }

    fun nouvelleBouteille() = BouteilleCave(
        id = nouvelId(), ajouteeLe = Date.now().toLong(), photo = null,
        producteur = "", appellationId = null, millesime = null, quantite = 1,
    )

    fun nouvelId(): String =
        runCatching { window.asDynamic().crypto.randomUUID() as String }.getOrNull()
            ?: (Date.now().toLong().toString(36) + kotlin.random.Random.nextLong().toString(36))

    // ------------------------------------------------ Photos

    /** Ouvre l'appareil photo (ou la photothèque) de l'iPhone. */
    fun choisirPhoto(appareil: Boolean, suite: (File) -> Unit) {
        val input = document.createElement("input") as HTMLInputElement
        input.type = "file"
        input.accept = "image/*"
        if (appareil) input.setAttribute("capture", "environment")
        input.style.display = "none"
        input.addEventListener("change", {
            input.files?.get(0)?.let(suite)
            input.remove()
        })
        document.body!!.appendChild(input)
        input.click()
    }

    fun menuAjout() {
        dialogue("Ajouter une bouteille") { fermer ->
            bouton("Scanner une étiquette", "btn plein large") { fermer(); choisirPhoto(true) { analyser(it) } }
            bouton("Depuis une photo", "btn large") { fermer(); choisirPhoto(false) { analyser(it) } }
            bouton("Saisir à la main", "btn large") { fermer(); aller(Ecran.Fiche(EtatFiche(nouvelleBouteille(), nouvelle = true))) }
            bouton("Annuler", "btn texte") { fermer() }
        }
    }

    private suspend fun lirePhoto(fichier: Blob, apercu: String?): Triple<HTMLCanvasElement, Blob, List<String>> {
        val toile = Photos.preparer(fichier)
        val jpeg = Photos.jpeg(toile)
        val lecture = Ecran.Lecture(apercu ?: URL.createObjectURL(jpeg), "Lecture de l'étiquette…")
        aller(lecture)
        val lignes = Lecteur.lire(toile) { m ->
            lecture.message = m
            document.querySelector(".lecture-message")?.textContent = m
        }
        return Triple(toile, jpeg, lignes)
    }

    /** 1re photo (étiquette) : on la lit, puis on propose l'autre côté et la contre-étiquette. */
    fun analyser(fichier: File) {
        portee.launch {
            try {
                val (_, jpeg, lignes) = lirePhoto(fichier, null)
                aller(Ecran.PhotoSuivante(URL.createObjectURL(jpeg), jpeg, lignes, 2, listOf(lignes)))
            } catch (e: Throwable) {
                erreurLecture(e)
            }
        }
    }

    /** Photo suivante ; fichier nul = continuer sans elle. */
    fun completer(etape: Ecran.PhotoSuivante, fichier: File?) {
        portee.launch {
            try {
                var e = etape
                if (fichier != null) {
                    val (_, _, l2) = lirePhoto(fichier, etape.apercu)
                    e = Ecran.PhotoSuivante(etape.apercu, etape.jpeg, etape.lignes + l2, etape.numero + 1, etape.parPhoto + listOf(l2))
                    if (etape.numero == 2) { aller(e); return@launch }
                }
                // Nom coupé en deux sur une bouteille ronde : on recolle les deux côtés, en tête de lecture.
                val recolles = if (e.parPhoto.size >= 2) Reconnaissance.recollerPhotos(e.parPhoto[0], e.parPhoto[1]) else emptyList()
                val id = Reconnaissance.identifier(recolles + e.lignes, annee, nomsConnus())
                val brouillon = nouvelleBouteille().copy(
                    producteur = id.nomAvecCuvee(),
                    appellationId = id.appellation?.id,
                    millesime = id.millesime,
                    texteLu = id.texteLu,
                    degre = id.degreOuBase(),
                    cepagesPerso = id.cepagesReconnus(),
                    secondVin = Garde.estSecondVin(id.nomAvecCuvee() + " " + id.texteLu),
                    contenance = id.contenance ?: "75 cl",
                ).let { b ->
                    // Domaine déjà dans la cave : on reprend ce qui a été noté sur lui.
                    b.copy(notesDomaine = Domaines.infosConnues(cave, b)?.notesDomaine.orEmpty())
                }
                aller(Ecran.Fiche(EtatFiche(brouillon, nouvelle = true, jpeg = e.jpeg, autresNoms = id.autresNoms, aVerifier = id.aVerifier())))
            } catch (ex: Throwable) {
                erreurLecture(ex)
            }
        }
    }

    /** Relit une photo (nouvelle) ou le texte déjà lu, pour la fiche en cours d'édition. */
    suspend fun reidentifier(texteLu: String, fichier: File?, nouvellePhoto: (Blob) -> Unit): Identification? {
        val lignes = if (fichier != null) {
            val toile = Photos.preparer(fichier)
            nouvellePhoto(Photos.jpeg(toile))
            Lecteur.lire(toile)
        } else texteLu.lines().filter { it.isNotBlank() }
        if (lignes.isEmpty()) return null
        return Reconnaissance.identifier(lignes, annee, nomsConnus())
    }

    private fun erreurLecture(e: Throwable) {
        aller(Ecran.Erreur("Je n'ai pas réussi à lire la photo (${e.message ?: "erreur inconnue"}). " +
            "Réessaie avec l'étiquette bien à plat et éclairée."))
    }

    // ------------------------------------------------ Sauvegarde, restauration, partage

    fun sauvegardeAncienne(): Boolean {
        val d = Reglages.derniereSauvegarde ?: return true
        return Date.now() - d > 30.0 * 24 * 3600 * 1000
    }

    fun sauvegarder() {
        if (cave.isEmpty()) { annoncer("La cave est vide : rien à sauvegarder."); return }
        annoncer("Préparation de la sauvegarde…")
        portee.launch {
            try {
                val zip = Sauvegarde.exporter(cave, casiers)
                val nom = Sauvegarde.nomFichier()
                val fichier = File(arrayOf(zip), nom, js("({ type: 'application/zip' })"))
                val donnees: dynamic = js("({})")
                donnees.files = arrayOf(fichier)
                val partageFichiers = window.navigator.asDynamic().canShare?.let { window.navigator.asDynamic().canShare(donnees) as Boolean } ?: false
                dialogue("Sauvegarde prête",
                    "${cave.size} ${pluriel(cave.size, "vin")} avec leurs photos. Choisis « Enregistrer dans Fichiers », " +
                        "Google Drive ou iCloud Drive. Ce fichier se restaure aussi dans l'appli Android.") { fermer ->
                    if (partageFichiers) bouton("Enregistrer le fichier…", "btn plein large") {
                        // Le partage doit partir directement du toucher : le fichier est donc préparé avant.
                        window.navigator.asDynamic().share(donnees).then({ _: dynamic ->
                            Reglages.derniereSauvegarde = Date.now(); fermer(); annoncer("Cave sauvegardée."); rafraichir()
                        }, { _: dynamic -> })
                    }
                    bouton(if (partageFichiers) "Télécharger" else "Télécharger le fichier", if (partageFichiers) "btn large" else "btn plein large") {
                        val a = document.createElement("a") as HTMLElement
                        val url = URL.createObjectURL(zip)
                        a.setAttribute("href", url)
                        a.setAttribute("download", nom)
                        document.body!!.appendChild(a)
                        a.click()
                        a.remove()
                        window.setTimeout({ URL.revokeObjectURL(url) }, 60000)
                        Reglages.derniereSauvegarde = Date.now()
                        fermer(); rafraichir()
                    }
                    bouton("Annuler", "btn texte") { fermer() }
                }
            } catch (e: Throwable) {
                annoncer("Sauvegarde impossible : ${e.message}")
            }
        }
    }

    /** Versions gardées automatiquement : on touche une date, on confirme, la cave d'alors revient. */
    fun choisirVersion() {
        if (!caveLue()) return
        portee.launch {
            val versions = runCatching { Stockage.versions() }.getOrElse { annoncer("Versions illisibles : ${it.message}"); return@launch }
            dialogue("Versions précédentes",
                if (versions.isEmpty()) "Aucune version pour l'instant : la première sera gardée à ta prochaine modification."
                else "L'appli garde une copie de ta cave chaque jour où tu la modifies, avant le premier changement.") { fermer ->
                versions.forEach { v ->
                    bouton("", "btn large version") {
                        fermer()
                        confirmerVersion(v)
                    }.apply {
                        add("span", "gras", dateEtHeure(v.copie.date))
                        add("span", "petit discret", "${v.vins} ${pluriel(v.vins, "vin")}" +
                            if (v.copie.motif == MotifCopie.AVANT_RETOUR) " · avant une restauration" else "")
                    }
                }
                bouton("Fermer", "btn texte") { fermer() }
            }
        }
    }

    private fun confirmerVersion(v: Stockage.Version) {
        dialogue("Revenir à cette version\u00A0?",
            "Ta cave redeviendra celle du ${dateEtHeure(v.copie.date)}, avec ${v.vins} ${pluriel(v.vins, "vin")}. " +
                "La cave actuelle est gardée dans la liste. Les photos supprimées depuis ne reviennent pas.") { fermer ->
            bouton("Revenir à cette version", "btn plein large") {
                fermer()
                portee.launch {
                    try {
                        val ancienne = Stockage.lireVersion(v.copie)
                        Stockage.copieDeSecours()
                        mettreAJour(ancienne)
                        annoncer("Cave remise à la version du ${dateEtHeure(v.copie.date)}.")
                        allerALaCave()
                    } catch (e: Throwable) {
                        annoncer("Retour impossible : ${e.message}. Ta cave n'a pas été modifiée.")
                    }
                }
            }
            bouton("Annuler", "btn texte") { fermer() }
        }
    }

    /** « 21 décembre 2026 à 10:12 » */
    private fun dateEtHeure(ms: Long): String {
        val d = Date(ms.toDouble())
        val jour = d.asDynamic().toLocaleDateString("fr-FR", js("({ day: 'numeric', month: 'long', year: 'numeric' })"))
        val heure = d.asDynamic().toLocaleTimeString("fr-FR", js("({ hour: '2-digit', minute: '2-digit' })"))
        return "$jour à $heure"
    }

    fun restaurer() {
        if (!caveLue()) return
        val input = document.createElement("input") as HTMLInputElement
        input.type = "file"
        input.accept = ".zip,application/zip"
        input.style.display = "none"
        input.addEventListener("change", {
            val f = input.files?.get(0)
            input.remove()
            if (f != null) portee.launch {
                try {
                    val lue = Sauvegarde.importer(f)
                    val nouvelle = lue.cave
                    val photos = lue.photos
                    dialogue("Remplacer ta cave ?",
                        "La sauvegarde contient ${nouvelle.size} ${pluriel(nouvelle.size, "vin")}. Elle remplacera ta cave actuelle (${cave.size} ${pluriel(cave.size, "vin")}), dont une copie est gardée dans l'appli.") { fermer ->
                        bouton("Restaurer", "btn plein large") {
                            fermer()
                            portee.launch restauration@{
                                runCatching { Stockage.copieDeSecours() }.onFailure {
                                    annoncer("Restauration impossible : ${it.message}. Ta cave n'a pas été modifiée.")
                                    return@restauration
                                }
                                photos.forEach { (nom, blob) -> Stockage.enregistrerPhoto(nom, blob); Photos.oublier(nom) }
                                lue.casiers?.let { casiers = it; Stockage.sauverCasiers(it) }
                                mettreAJour(nouvelle.map { b -> if (b.photo != null && b.photo !in photos) b.copy(photo = null) else b })
                                annoncer("Cave restaurée : ${nouvelle.size} ${pluriel(nouvelle.size, "vin")}.")
                                allerALaCave()
                            }
                        }
                        bouton("Annuler", "btn texte") { fermer() }
                    }
                } catch (e: Throwable) {
                    annoncer("Restauration impossible : ${e.message}. Ta cave n'a pas été modifiée.")
                }
            }
        })
        document.body!!.appendChild(input)
        input.click()
    }

    fun partagerListe() {
        val texte = Cave.exporter(cave, annee)
        val nav = window.navigator.asDynamic()
        if (nav.share != null) {
            val d: dynamic = js("({})")
            d.title = "Ma cave"; d.text = texte
            nav.share(d).catch { _: dynamic -> }
        } else {
            nav.clipboard?.writeText(texte)
            annoncer("Liste copiée : colle-la dans un message.")
        }
    }

    fun aideInstallation() {
        dialogue("Installer l'appli sur l'iPhone",
            "Dans Safari, touche le bouton Partager (carré avec une flèche), puis « Sur l'écran d'accueil ». " +
                "L'appli s'ouvre ensuite en plein écran, fonctionne sans Internet et garde ta cave sur le téléphone.") { fermer ->
            bouton("OK", "btn plein") { fermer() }
        }
    }
}
