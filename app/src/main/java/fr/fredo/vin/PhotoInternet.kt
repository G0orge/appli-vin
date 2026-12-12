package fr.fredo.vin

import fr.fredo.vin.core.Texte
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PhotoTrouvee(val url: String, val nomProduit: String, val source: String)

/** Résultat d'une recherche : une photo, ou la raison précise pour laquelle il n'y en a pas. */
sealed interface RecherchePhoto {
    data class Trouvee(val photo: PhotoTrouvee) : RecherchePhoto
    data class Rien(val raison: String) : RecherchePhoto
}

/**
 * Cherche une photo de la bouteille sur Open Food Facts : base collaborative gratuite, sans clé ni compte.
 * Elle connaît surtout les vins vendus en grande surface ; les photos sont sous licence CC BY-SA.
 */
object PhotoInternet {
    private const val SITE = "https://world.openfoodfacts.org"
    private val motsTropCommuns = setOf(
        "CHATEAU", "DOMAINE", "CLOS", "MAISON", "CAVE", "CAVES", "VIGNOBLES", "LES", "LA", "LE", "DES", "DU", "DE",
        "SAINT", "GRAND", "VIN", "VINS", "CUVEE",
    )

    fun chercher(codeBarres: String?, producteur: String, appellation: String?): RecherchePhoto {
        val raisons = mutableListOf<String>()
        try {
            if (!codeBarres.isNullOrBlank()) {
                parCodeBarres(codeBarres)?.let { return RecherchePhoto.Trouvee(it) }
                raisons += "le code-barres $codeBarres n'est pas connu d'Open Food Facts"
            } else {
                raisons += "aucun code-barres n'a été lu (photographie la contre-étiquette pour l'avoir)"
            }
            val motsCles = Texte.normaliser(producteur).split(' ').filter { it.length >= 4 && it !in motsTropCommuns }
            if (motsCles.isEmpty()) {
                raisons += "le nom du domaine est vide ou trop général pour chercher"
            } else {
                parNom(producteur, appellation, motsCles)?.let { return RecherchePhoto.Trouvee(it) }
                raisons += "aucun vin « $producteur » avec photo dans Open Food Facts"
            }
        } catch (e: Exception) {
            return RecherchePhoto.Rien("Impossible de joindre Open Food Facts (${e.message ?: e.javaClass.simpleName}). Vérifie ta connexion Internet.")
        }
        return RecherchePhoto.Rien(
            "Pas de photo trouvée : " + raisons.joinToString(", et ") +
                ". Open Food Facts connaît surtout les vins de grande surface.",
        )
    }

    /** Nom du vin (marque + nom du produit) connu d'Open Food Facts pour ce code-barres, s'il existe. */
    fun nomParCodeBarres(code: String): List<String> = runCatching {
        val json = JSONObject(lire("$SITE/api/v2/product/$code.json?fields=product_name,brands,generic_name", delai = 3_000))
        if (json.optInt("status") != 1) return emptyList()
        val p = json.getJSONObject("product")
        listOf(p.optString("brands"), p.optString("product_name"), p.optString("generic_name")).filter { it.isNotBlank() }
    }.getOrDefault(emptyList())

    private fun parCodeBarres(code: String): PhotoTrouvee? {
        val json = JSONObject(lire("$SITE/api/v2/product/$code.json?fields=product_name,brands,image_front_url"))
        if (json.optInt("status") != 1) return null
        val p = json.getJSONObject("product")
        val image = p.optString("image_front_url").ifBlank { return null }
        return PhotoTrouvee(image, nomDe(p).ifBlank { "Produit $code" }, "Open Food Facts, par code-barres")
    }

    private fun parNom(producteur: String, appellation: String?, motsCles: List<String>): PhotoTrouvee? {
        val requete = URLEncoder.encode(listOfNotNull(producteur, appellation).joinToString(" "), "UTF-8")
        val json = JSONObject(lire(
            "$SITE/cgi/search.pl?search_terms=$requete&search_simple=1&action=process&json=1&page_size=20" +
                "&fields=product_name,brands,image_front_url,categories_tags",
        ))
        val produits = json.optJSONArray("products") ?: return null
        val candidats = (0 until produits.length()).map { produits.getJSONObject(it) }
            .filter { it.optString("image_front_url").isNotBlank() }
            .filter { p -> p.optJSONArray("categories_tags")?.toString().orEmpty().let { "wine" in it || "vin" in it } }
            .map { p -> p to motsCles.count { Texte.normaliser(nomDe(p)).contains(it) } }
            .filter { it.second > 0 } // au moins un mot du nom du domaine, pour éviter une photo sans rapport
            .sortedByDescending { it.second }
        val p = candidats.firstOrNull()?.first ?: return null
        return PhotoTrouvee(p.getString("image_front_url"), nomDe(p), "Open Food Facts, par nom")
    }

    private fun nomDe(p: JSONObject) =
        listOf(p.optString("brands"), p.optString("product_name")).filter { it.isNotBlank() }.joinToString(" · ")

    fun telecharger(url: String): ByteArray = (URL(url).openConnection() as HttpURLConnection).run {
        setRequestProperty("User-Agent", AGENT)
        connectTimeout = 15_000; readTimeout = 30_000
        inputStream.use { it.readBytes() }
    }

    private fun lire(adresse: String, delai: Int = 15_000): String = (URL(adresse).openConnection() as HttpURLConnection).run {
        setRequestProperty("User-Agent", AGENT) // demandé par Open Food Facts
        connectTimeout = delai; readTimeout = delai * 2
        if (responseCode == 404) return "{}"
        if (responseCode !in 200..299) error("réponse $responseCode")
        inputStream.use { it.readBytes().decodeToString() }
    }

    private val AGENT = "AppliVin/${BuildConfig.VERSION_NAME} (Android; github.com/G0orge/appli-vin)"
}
