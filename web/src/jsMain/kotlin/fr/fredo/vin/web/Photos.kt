package fr.fredo.vin.web

import kotlinx.browser.document
import kotlinx.coroutines.await
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLImageElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import kotlin.js.Promise

/** Photos d'étiquettes : réduites à 1600 px (comme sur Android), enregistrées en JPEG. */
object Photos {
    private const val COTE_MAX = 1600

    /** Image décodée (l'orientation de l'appareil photo est appliquée par le navigateur). */
    suspend fun decoder(fichier: Blob): HTMLImageElement {
        val url = URL.createObjectURL(fichier)
        try {
            val img = document.createElement("img") as HTMLImageElement
            img.src = url
            img.asDynamic().decode().unsafeCast<Promise<Any?>>().await()
            return img
        } finally {
            URL.revokeObjectURL(url)
        }
    }

    /** Toile à la bonne taille, prête pour la lecture et pour l'enregistrement. */
    suspend fun preparer(fichier: Blob): HTMLCanvasElement {
        val img = decoder(fichier)
        val l = img.naturalWidth
        val h = img.naturalHeight
        val echelle = minOf(1.0, COTE_MAX.toDouble() / maxOf(l, h))
        val toile = document.createElement("canvas") as HTMLCanvasElement
        toile.width = (l * echelle).toInt().coerceAtLeast(1)
        toile.height = (h * echelle).toInt().coerceAtLeast(1)
        val ctx = toile.getContext("2d") as CanvasRenderingContext2D
        ctx.drawImage(img, 0.0, 0.0, toile.width.toDouble(), toile.height.toDouble())
        return toile
    }

    suspend fun jpeg(toile: HTMLCanvasElement, qualite: Double = 0.85): Blob =
        Promise<Blob> { ok, ko ->
            toile.toBlob({ b -> if (b != null) ok(b) else ko(Error("photo illisible")) }, "image/jpeg", qualite)
        }.await()

    /** Version noir et blanc très contrastée : fait ressortir les lettres dorées ou fines (2e lecture). */
    fun contraste(source: HTMLCanvasElement): HTMLCanvasElement = enGris(source) { gris, _, _ ->
        for (i in gris.indices) gris[i] = (1.8 * (gris[i] - 128) + 128).toInt()
    }

    /** Chaque point comparé à la moyenne de ce qui l'entoure : le texte ressort aussi sous un reflet ou dans l'ombre (3e lecture). */
    fun contrasteLocal(source: HTMLCanvasElement): HTMLCanvasElement = enGris(source) { gris, l, h ->
        val rayon = maxOf(12, maxOf(l, h) / 40)
        // Sommes cumulées : la moyenne d'un carré se lit en quatre valeurs, quelle que soit sa taille.
        val sommes = IntArray((l + 1) * (h + 1))
        for (y in 0 until h) {
            var ligne = 0
            for (x in 0 until l) {
                ligne += gris[y * l + x]
                sommes[(y + 1) * (l + 1) + x + 1] = sommes[y * (l + 1) + x + 1] + ligne
            }
        }
        for (y in 0 until h) {
            val y0 = maxOf(0, y - rayon)
            val y1 = minOf(h, y + rayon + 1)
            val haut = y0 * (l + 1)
            val bas = y1 * (l + 1)
            for (x in 0 until l) {
                val g = maxOf(0, x - rayon)
                val d = minOf(l, x + rayon + 1)
                val moyenne = (sommes[bas + d] - sommes[haut + d] - sommes[bas + g] + sommes[haut + g]).toDouble() / ((d - g) * (y1 - y0))
                gris[y * l + x] = (2.2 * (gris[y * l + x] - moyenne) + 168).toInt()
            }
        }
    }

    /** Copie en noir et blanc, retouchée par [retouche] (niveaux de gris, largeur, hauteur). */
    private fun enGris(source: HTMLCanvasElement, retouche: (IntArray, Int, Int) -> Unit): HTMLCanvasElement {
        val toile = document.createElement("canvas") as HTMLCanvasElement
        toile.width = source.width
        toile.height = source.height
        val ctx = toile.getContext("2d") as CanvasRenderingContext2D
        ctx.drawImage(source, 0.0, 0.0)
        val image = ctx.getImageData(0.0, 0.0, toile.width.toDouble(), toile.height.toDouble())
        val d = image.data.asDynamic()
        val gris = IntArray(toile.width * toile.height) { p ->
            val i = p * 4
            (0.299 * (d[i] as Int) + 0.587 * (d[i + 1] as Int) + 0.114 * (d[i + 2] as Int)).toInt()
        }
        retouche(gris, toile.width, toile.height)
        for (p in gris.indices) {
            val v = gris[p].coerceIn(0, 255)
            val i = p * 4
            d[i] = v; d[i + 1] = v; d[i + 2] = v
        }
        ctx.putImageData(image, 0.0, 0.0)
        return toile
    }

    // Adresses d'affichage des photos enregistrées, gardées en mémoire pour ne pas relire la base à chaque écran.
    private val urls = mutableMapOf<String, String>()

    suspend fun url(nom: String?): String? {
        if (nom == null) return null
        urls[nom]?.let { return it }
        val blob = Stockage.photo(nom) ?: return null
        return URL.createObjectURL(blob).also { urls[nom] = it }
    }

    fun oublier(nom: String?) { nom?.let { urls.remove(it)?.let(URL::revokeObjectURL) } }
}
