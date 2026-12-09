package fr.fredo.vin

import fr.fredo.vin.core.Texte
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PhotoTrouvee(val url: String, val nomProduit: String, val source: String)

/**
 * Cherche une photo de la bouteille sur Open Food Facts : base collaborative gratuite, sans clé ni compte.
 * Elle connaît surtout les vins vendus en grande surface ; les photos sont sous licence CC BY-SA.
 */
object PhotoInternet {
    private const val SITE = "https://world.openfoodfacts.org"
    private val motsTropCommuns = setOf(
        "CHATEAU", "DOMAINE", "CLOS", "MAISON", "CAVE", "CAVES", "VIGNOBLES", "LES", "LA", "LE", "DES", "DU", "DE",
        "SAINT", "GRAND", "VIN", "VINS",
    )

    fun chercher(codeBarres: String?, producteur: String, appellation: String?): PhotoTrouvee? {
        if (!codeBarres.isNullOrBlank()) parCodeBarres(codeBarres)?.let { return it }
        if (producteur.isBlank()) return null
        return parNom(producteur, appellation)
    }

    private fun parCodeBarres(code: String): PhotoTrouvee? {
        val json = JSONObject(lire("$SITE/api/v2/product/$code.json?fields=product_name,brands,image_front_url"))
        if (json.optInt("status") != 1) return null
        val p = json.getJSONObject("product")
        val image = p.optString("image_front_url").ifBlank { return null }
        return PhotoTrouvee(image, listOf(p.optString("brands"), p.optString("product_name")).filter { it.isNotBlank() }.joinToString(" · "), "Open Food Facts (code-barres)")
    }

    private fun parNom(producteur: String, appellation: String?): PhotoTrouvee? {
        val motsCles = Texte.normaliser(producteur).split(' ').filter { it.length >= 4 && it !in motsTropCommuns }
        if (motsCles.isEmpty()) return null
        val requete = URLEncoder.encode(listOfNotNull(producteur, appellation).joinToString(" "), "UTF-8")
        val json = JSONObject(lire(
            "$SITE/cgi/search.pl?search_terms=$requete&search_simple=1&action=process&json=1&page_size=10" +
                "&fields=product_name,brands,image_front_url,categories_tags",
        ))
        val produits = json.optJSONArray("products") ?: return null
        for (i in 0 until produits.length()) {
            val p = produits.getJSONObject(i)
            val image = p.optString("image_front_url")
            if (image.isBlank()) continue
            val categories = p.optJSONArray("categories_tags")?.toString().orEmpty()
            if (!categories.contains("wine") && !categories.contains("vin")) continue
            // On n'accepte que les produits qui reprennent vraiment le nom du domaine, pour éviter une mauvaise photo.
            val nom = Texte.normaliser(p.optString("product_name") + " " + p.optString("brands"))
            if (motsCles.all { nom.contains(it) }) {
                return PhotoTrouvee(image, listOf(p.optString("brands"), p.optString("product_name")).filter { it.isNotBlank() }.joinToString(" · "), "Open Food Facts")
            }
        }
        return null
    }

    fun telecharger(url: String): ByteArray = (URL(url).openConnection() as HttpURLConnection).run {
        setRequestProperty("User-Agent", AGENT)
        connectTimeout = 15_000; readTimeout = 30_000
        inputStream.use { it.readBytes() }
    }

    private fun lire(adresse: String): String = (URL(adresse).openConnection() as HttpURLConnection).run {
        setRequestProperty("User-Agent", AGENT) // demandé par Open Food Facts
        connectTimeout = 15_000; readTimeout = 30_000
        if (responseCode !in 200..299) error("Open Food Facts a répondu $responseCode")
        inputStream.use { it.readBytes().decodeToString() }
    }

    private val AGENT = "AppliVin/${BuildConfig.VERSION_NAME} (Android; github.com/G0orge/appli-vin)"
}
