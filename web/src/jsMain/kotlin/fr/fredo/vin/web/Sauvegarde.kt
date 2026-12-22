package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.w3c.dom.HTMLScriptElement
import org.w3c.files.Blob
import kotlin.js.Date
import kotlin.js.Promise

/**
 * Sauvegarde complète dans un seul fichier .zip, au MÊME format que l'appli Android (cave.json + dossier etiquettes/) :
 * une sauvegarde faite sur Android se restaure sur l'iPhone, et inversement.
 */
object Sauvegarde {
    private const val CAVE = "cave.json"
    private const val PHOTOS = "etiquettes/"

    private suspend fun jszip(): dynamic {
        if (window.asDynamic().JSZip == null) {
            Promise<Unit> { ok, ko ->
                val s = document.createElement("script") as HTMLScriptElement
                s.src = "vendor/jszip.min.js"
                s.onload = { ok(Unit) }
                s.onerror = { _, _, _, _, _ -> ko(Error("module zip introuvable")) }
                document.head!!.appendChild(s)
            }.await()
        }
        return window.asDynamic().JSZip
    }

    fun nomFichier(): String = "cave-a-vin-${Date().toISOString().take(10)}.zip"

    /** Contenu d'une sauvegarde ; [casiers] est nul si elle date d'avant la cave en 3D. */
    class Contenu(val cave: List<BouteilleCave>, val photos: Map<String, Blob>, val casiers: List<Casier>?)

    suspend fun exporter(cave: List<BouteilleCave>, casiers: List<Casier>): Blob {
        jszip()
        val zip = js("new JSZip()")
        zip.file(CAVE, Stockage.versJson(cave))
        zip.file(Casiers.FICHIER, Casiers.ecrire(casiers))
        cave.mapNotNull { it.photo }.distinct().forEach { nom ->
            Stockage.photo(nom)?.let { zip.file(PHOTOS + nom, it) }
        }
        val options: dynamic = js("({ type: 'blob', mimeType: 'application/zip' })")
        return zip.generateAsync(options).unsafeCast<Promise<Blob>>().await()
    }

    /** Lit une sauvegarde et la vérifie entièrement avant de renvoyer la cave : un fichier abîmé ne touche à rien. */
    suspend fun importer(fichier: Blob): Contenu {
        val JSZip = jszip()
        val zip = JSZip.loadAsync(fichier).unsafeCast<Promise<dynamic>>().await()
        val entreeCave = zip.file(CAVE) ?: error("ce fichier n'est pas une sauvegarde de cave")
        val json = entreeCave.async("string").unsafeCast<Promise<String>>().await()
        val cave = Stockage.depuisJson(json)
        val photos = mutableMapOf<String, Blob>()
        val noms = js("Object.keys")(zip.files).unsafeCast<Array<String>>()
        for (chemin in noms) {
            if (!chemin.startsWith(PHOTOS)) continue
            val nom = chemin.removePrefix(PHOTOS)
            if (nom.isEmpty() || '/' in nom || '\\' in nom || nom == "..") continue
            val octets = zip.file(chemin).async("uint8array").unsafeCast<Promise<dynamic>>().await()
            photos[nom] = Blob(arrayOf(octets), js("({ type: 'image/jpeg' })"))
        }
        val plan = zip.file(Casiers.FICHIER)
        val casiers = if (plan == null) null else Casiers.lire(plan.async("string").unsafeCast<Promise<String>>().await())
        return Contenu(cave, photos, casiers)
    }
}
