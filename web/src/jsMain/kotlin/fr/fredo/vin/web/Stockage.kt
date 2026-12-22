package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import fr.fredo.vin.core.CopieCave
import fr.fredo.vin.core.MotifCopie
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.VersionsCave
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.w3c.files.Blob
import kotlin.js.Date
import kotlin.js.Promise

/**
 * Tout reste sur l'iPhone, dans la base du navigateur (IndexedDB) : la cave (même format JSON que l'appli Android)
 * et les photos des étiquettes. Rien n'est envoyé sur Internet.
 */
object Stockage {
    private const val CAVE = "cave"
    private const val ACTUELLE = "cave.json"
    private const val PHOTOS = "photos"
    private var base: dynamic = null

    private suspend fun ouvrir(): dynamic {
        if (base != null) return base
        base = Promise<dynamic> { ok, ko ->
            val req = window.asDynamic().indexedDB.open("appli-vin", 1)
            req.onupgradeneeded = {
                val db = req.result
                db.createObjectStore(CAVE)
                db.createObjectStore(PHOTOS)
            }
            req.onsuccess = { ok(req.result) }
            req.onerror = { ko(Error("base de données inaccessible")) }
        }.await()
        // Demande au navigateur de ne jamais effacer ces données pour faire de la place.
        runCatching { window.navigator.asDynamic().storage?.persist() }
        return base
    }

    private suspend fun requete(magasin: String, ecriture: Boolean, action: (dynamic) -> dynamic): dynamic {
        val db = ouvrir()
        return Promise<dynamic> { ok, ko ->
            val tx = db.transaction(magasin, if (ecriture) "readwrite" else "readonly")
            val req = action(tx.objectStore(magasin))
            var resultat: dynamic = null
            // Et non « onsuccess » : l'action a pu poser le sien pour enchaîner d'autres écritures (voir sauverCave).
            req.addEventListener("success", { resultat = req.result })
            tx.oncomplete = { ok(resultat) }
            tx.onerror = { ko(Error("écriture impossible : " + (tx.error?.message ?: ""))) }
            tx.onabort = { ko(Error("écriture annulée : " + (tx.error?.message ?: ""))) }
        }.await()
    }

    /** [copie] : copie remise en place parce que la cave était illisible ; [perdue] : illisible, et aucune copie à remettre. */
    class Chargement(val cave: List<BouteilleCave>, val copie: CopieCave? = null, val remise: Boolean = false, val perdue: Boolean = false)

    /** Une version précédente que l'on peut remettre, avec le nombre de vins qu'elle contient. */
    class Version(val copie: CopieCave, val vins: Int)

    /**
     * Lit la cave. Si son contenu est abîmé, il est mis de côté (cave-illisible-…) et la copie automatique
     * la plus récente prend sa place. Une base inaccessible renvoie l'erreur telle quelle : rien n'est touché.
     */
    suspend fun chargerCave(): Chargement {
        val json = texteDe(ACTUELLE) ?: return Chargement(emptyList())
        runCatching { depuisJson(json) }.onSuccess { return Chargement(it) }
        ecrire(VersionsCave.nom(MotifCopie.ILLISIBLE, maintenant()), json)
        for (nom in VersionsCave.aEssayer(noms())) {
            val cave = runCatching { depuisJson(texteDe(nom)!!) }.getOrNull() ?: continue
            ecrire(ACTUELLE, versJson(cave))
            effacerCopiesEnTrop()
            return Chargement(cave, VersionsCave.lire(nom), remise = true)
        }
        ecrire(ACTUELLE, "[]")
        effacerCopiesEnTrop()
        return Chargement(emptyList(), perdue = true)
    }

    /**
     * Enregistre la cave, après avoir gardé son contenu précédent (et une copie par jour). Tout se fait dans une seule
     * transaction : soit tout est écrit, soit rien, même si deux enregistrements se suivent de très près.
     */
    suspend fun sauverCave(cave: List<BouteilleCave>) {
        val json = versJson(cave)
        requete(CAVE, true) { magasin ->
            val lecture = magasin.getAllKeys()
            lecture.onsuccess = {
                val noms = (lecture.result as Array<dynamic>).map { it.toString() }
                val avant = magasin.get(ACTUELLE)
                avant.onsuccess = {
                    val actuel = avant.result as String?
                    if (VersionsCave.copieDuJourAFaire(noms, debutDuJour(), actuel)) {
                        val copie = VersionsCave.nom(MotifCopie.JOUR, maintenant())
                        magasin.put(actuel, copie)
                        VersionsCave.aEffacer(noms + copie).forEach { magasin.delete(it) }
                    }
                    if (actuel != null && !VersionsCave.estVide(actuel)) magasin.put(actuel, VersionsCave.PRECEDENTE)
                    magasin.put(json, ACTUELLE)
                }
            }
            lecture
        }
    }

    /** Versions précédentes lisibles, de la plus récente à la plus ancienne. */
    suspend fun versions(): List<Version> = VersionsCave.proposables(noms()).mapNotNull { c ->
        val json = texteDe(c.nom) ?: return@mapNotNull null
        runCatching { Version(c, depuisJson(json).size) }.getOrNull()
    }

    suspend fun lireVersion(copie: CopieCave): List<BouteilleCave> =
        depuisJson(texteDe(copie.nom) ?: error("version introuvable"))

    /** Copie de la cave actuelle, avant de la remplacer par une sauvegarde ou une version précédente. */
    suspend fun copieDeSecours() {
        val actuel = texteDe(ACTUELLE) ?: return
        if (VersionsCave.estVide(actuel)) return
        ecrire(VersionsCave.nom(MotifCopie.AVANT_RETOUR, maintenant()), actuel)
        effacerCopiesEnTrop()
    }

    suspend fun chargerCasiers(): List<Casier> = Casiers.lire(texteDe(Casiers.FICHIER).orEmpty())

    suspend fun sauverCasiers(casiers: List<Casier>) = ecrire(Casiers.FICHIER, Casiers.ecrire(casiers))

    private suspend fun noms(): List<String> =
        (requete(CAVE, false) { it.getAllKeys() } as Array<dynamic>).map { it.toString() }

    private suspend fun texteDe(nom: String): String? = requete(CAVE, false) { it.get(nom) } as String?

    private suspend fun ecrire(nom: String, json: String) { requete(CAVE, true) { it.put(json, nom) } }

    private suspend fun effacerCopiesEnTrop() =
        VersionsCave.aEffacer(noms()).forEach { nom -> requete(CAVE, true) { it.delete(nom) } }

    private fun maintenant(): Long = Date.now().toLong()

    private fun debutDuJour(): Long = Date().let { Date(it.getFullYear(), it.getMonth(), it.getDate()).getTime().toLong() }

    suspend fun photo(nom: String): Blob? = requete(PHOTOS, false) { it.get(nom) } as Blob?

    suspend fun enregistrerPhoto(nom: String, jpeg: Blob) { requete(PHOTOS, true) { it.put(jpeg, nom) } }

    suspend fun supprimerPhoto(nom: String?) { if (nom != null) requete(PHOTOS, true) { it.delete(nom) } }

    // ------------------------------------------------ JSON : mêmes clés que DepotCave.kt (Android)

    fun depuisJson(json: String): List<BouteilleCave> {
        val tableau = JSON.parse<Array<dynamic>>(json)
        return tableau.map { o ->
            fun texte(cle: String, defaut: String = ""): String = (o[cle] as Any?)?.toString() ?: defaut
            fun entier(cle: String): Int? = (o[cle] as Any?)?.let { (it as Number).toInt() }
            BouteilleCave(
                id = texte("id"),
                ajouteeLe = ((o["ajouteeLe"] as Number?) ?: 0).toLong(),
                photo = texte("photo").ifBlank { null }?.substringAfterLast('/'),
                producteur = texte("producteur"),
                appellationId = texte("appellationId").ifBlank { null },
                millesime = entier("millesime"),
                quantite = entier("quantite") ?: 1,
                note = texte("note"),
                texteLu = texte("texteLu"),
                cepagesPerso = texte("cepagesPerso"),
                vinification = texte("vinification"),
                recompenses = texte("recompenses"),
                degre = texte("degre"),
                contenance = texte("contenance", "75 cl"),
                notesDomaine = texte("notesDomaine"),
                couleurPerso = texte("couleurPerso").ifBlank { null }?.let { n -> Couleur.entries.firstOrNull { it.name == n } },
                boireDes = entier("boireDes"),
                boireAvant = entier("boireAvant"),
                secondVin = (o["secondVin"] as Boolean?) ?: Garde.estSecondVin(texte("producteur")),
                noteSur100 = entier("noteSur100"),
                sorties = (o["sorties"] as Array<dynamic>?)?.map { x ->
                    SortieCave(
                        date = x.date as String,
                        motif = MotifSortie.entries.firstOrNull { it.name == (x.motif as String?) } ?: MotifSortie.BUE,
                        commentaire = (x.commentaire as String?) ?: "",
                        noteSur100 = (x.noteSur100 as Number?)?.toInt(),
                    )
                }.orEmpty(),
                emplacement = texte("emplacement"),
                places = (o["places"] as Array<dynamic>?)?.mapNotNull { Place.lire(it.toString()) }.orEmpty(),
            )
        }
    }

    fun versJson(cave: List<BouteilleCave>): String {
        val tableau = cave.map { b ->
            val o: dynamic = js("({})")
            o.id = b.id
            o.ajouteeLe = b.ajouteeLe.toDouble()
            b.photo?.let { o.photo = it }
            o.producteur = b.producteur
            b.appellationId?.let { o.appellationId = it }
            b.millesime?.let { o.millesime = it }
            o.quantite = b.quantite
            o.note = b.note
            o.texteLu = b.texteLu
            o.cepagesPerso = b.cepagesPerso
            o.vinification = b.vinification
            o.recompenses = b.recompenses
            o.degre = b.degre
            o.contenance = b.contenance
            o.notesDomaine = b.notesDomaine
            o.emplacement = b.emplacement
            if (b.places.isNotEmpty()) o.places = b.places.map { it.texte }.toTypedArray()
            b.couleurPerso?.let { o.couleurPerso = it.name }
            b.boireDes?.let { o.boireDes = it }
            b.boireAvant?.let { o.boireAvant = it }
            o.secondVin = b.secondVin
            b.noteSur100?.let { o.noteSur100 = it }
            if (b.sorties.isNotEmpty()) o.sorties = b.sorties.map { x ->
                val j: dynamic = js("({})")
                j.date = x.date
                j.motif = x.motif.name
                if (x.commentaire.isNotBlank()) j.commentaire = x.commentaire
                x.noteSur100?.let { j.noteSur100 = it }
                j
            }.toTypedArray()
            o
        }.toTypedArray()
        return js("JSON.stringify")(tableau, null, 1) as String
    }
}

/** Petits réglages (date de la dernière sauvegarde…). */
object Reglages {
    /** Ma cave en lignes courtes plutôt qu'en grandes cartes. */
    var vueCompacte: Boolean
        get() = window.localStorage.getItem("vueCompacte") == "oui"
        set(v) = window.localStorage.setItem("vueCompacte", if (v) "oui" else "non")

    /** Alertes de garde que l'utilisateur a fermées : elles ne reviennent que l'année suivante. */
    var alertesFermees: Set<String>
        get() = window.localStorage.getItem("alertesFermees")?.split('\n')?.toSet().orEmpty()
        set(v) = window.localStorage.setItem("alertesFermees", v.joinToString("\n"))

    var derniereSauvegarde: Double?
        get() = window.localStorage.getItem("derniereSauvegarde")?.toDoubleOrNull()
        set(v) { if (v == null) window.localStorage.removeItem("derniereSauvegarde") else window.localStorage.setItem("derniereSauvegarde", v.toString()) }
}
