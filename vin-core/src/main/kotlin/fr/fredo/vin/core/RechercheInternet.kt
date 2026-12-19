package fr.fredo.vin.core

/**
 * Liens de recherche sur Internet, gratuits et sans clé : l'appli ne lit aucun site,
 * elle ouvre seulement la page de résultats dans le navigateur du téléphone.
 * Écrit en Kotlin pur (sans java.net) pour servir aussi à l'appli web.
 */
object RechercheInternet {

    data class Lien(val libelle: String, val url: String)

    /** Texte cherché pour une bouteille : domaine, appellation et millésime, sans doublon. */
    fun texteBouteille(producteur: String, appellation: String?, millesime: String?): String {
        val morceaux = mutableListOf<String>()
        listOf(producteur, appellation.orEmpty(), millesime.orEmpty()).map { it.trim() }.forEach { m ->
            if (m.isNotEmpty() && morceaux.none { it.contains(m, ignoreCase = true) }) morceaux += m
        }
        return morceaux.joinToString(" ")
    }

    /** Recherche libre (barre de Ma cave) : on ajoute « vin » si le mot n'y est pas, pour des résultats utiles. */
    fun libre(texte: String): Lien? {
        val t = texte.trim()
        if (t.isEmpty()) return null
        val q = if (Regex("\\b(vin|vins|wine)\\b", RegexOption.IGNORE_CASE).containsMatchIn(t)) t else "$t vin"
        return Lien("Google", google(q))
    }

    /** Les raccourcis proposés sur la fiche d'une bouteille : avis, notes, cote et prix (tous gratuits). */
    fun pourBouteille(texte: String): List<Lien> {
        val t = texte.trim()
        if (t.isEmpty()) return emptyList()
        return listOf(
            Lien("Google", google("$t vin")),
            Lien("Vivino", "https://www.vivino.com/search/wines?q=" + encoder(t)),
            Lien("Wine-Searcher", "https://www.wine-searcher.com/find/" + encoder(t).replace("%20", "+")),
            Lien("Cote iDealwine", google("site:idealwine.com cote $t")),
            Lien("Prix en boutique", "https://www.google.com/search?tbm=shop&q=" + encoder("vin $t")),
            Lien("RVF", google("site:larvf.com $t")),
        )
    }

    fun google(q: String) = "https://www.google.com/search?q=" + encoder(q)

    /** Encodage d'URL (UTF-8, espaces en %20), identique sur Android et en JavaScript. */
    fun encoder(texte: String): String {
        val sb = StringBuilder()
        for (octet in texte.encodeToByteArray()) {
            val c = octet.toInt() and 0xFF
            val ch = c.toChar()
            if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch == '-' || ch == '_' || ch == '.' || ch == '~') sb.append(ch)
            else {
                sb.append('%')
                sb.append("0123456789ABCDEF"[c shr 4])
                sb.append("0123456789ABCDEF"[c and 0xF])
            }
        }
        return sb.toString()
    }
}
