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
    fun contraste(source: HTMLCanvasElement): HTMLCanvasElement {
        val toile = document.createElement("canvas") as HTMLCanvasElement
        toile.width = source.width
        toile.height = source.height
        val ctx = toile.getContext("2d") as CanvasRenderingContext2D
        ctx.drawImage(source, 0.0, 0.0)
        val image = ctx.getImageData(0.0, 0.0, toile.width.toDouble(), toile.height.toDouble())
        val d = image.data.asDynamic()
        val n = toile.width * toile.height * 4
        val c = 1.8
        var i = 0
        while (i < n) {
            val gris = 0.299 * (d[i] as Int) + 0.587 * (d[i + 1] as Int) + 0.114 * (d[i + 2] as Int)
            val v = (c * (gris - 128) + 128).coerceIn(0.0, 255.0)
            d[i] = v; d[i + 1] = v; d[i + 2] = v
            i += 4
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
