package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.SortieCave
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.w3c.files.Blob
import kotlin.js.Promise

/**
 * Tout reste sur l'iPhone, dans la base du navigateur (IndexedDB) : la cave (même format JSON que l'appli Android)
 * et les photos des étiquettes. Rien n'est envoyé sur Internet.
 */
object Stockage {
    private const val CAVE = "cave"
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
            req.onsuccess = { resultat = req.result }
            tx.oncomplete = { ok(resultat) }
            tx.onerror = { ko(Error("écriture impossible : " + (tx.error?.message ?: ""))) }
            tx.onabort = { ko(Error("écriture annulée : " + (tx.error?.message ?: ""))) }
        }.await()
    }

    suspend fun chargerCave(): List<BouteilleCave> {
        val json = requete(CAVE, false) { it.get("cave.json") } as String? ?: return emptyList()
        return depuisJson(json)
    }

    suspend fun sauverCave(cave: List<BouteilleCave>) {
        val json = versJson(cave)
        requete(CAVE, true) { it.put(json, "cave.json") }
    }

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
    var derniereSauvegarde: Double?
        get() = window.localStorage.getItem("derniereSauvegarde")?.toDoubleOrNull()
        set(v) { if (v == null) window.localStorage.removeItem("derniereSauvegarde") else window.localStorage.setItem("derniereSauvegarde", v.toString()) }
}
