package fr.fredo.vin.core

import java.text.Normalizer

object Texte {
    private val accents = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    private val nonAlnum = "[^A-Z0-9]+".toRegex()

    /** « Saint-Émilion » -> « SAINT EMILION » ; « St-Émilion » -> « SAINT EMILION ». */
    fun normaliser(s: String): String {
        val sansAccents = Normalizer.normalize(s, Normalizer.Form.NFD).replace(accents, "")
        val propre = sansAccents.uppercase().replace("Œ", "OE").replace(nonAlnum, " ").trim()
        return propre.split(' ').joinToString(" ") { mot ->
            when (mot) { "ST" -> "SAINT"; "STE" -> "SAINTE"; "1ER" -> "PREMIER"; else -> mot }
        }
    }

    /** Distance d'édition (Levenshtein) ; s'arrête dès que [max] est dépassé. */
    fun distance(a: String, b: String, max: Int = Int.MAX_VALUE): Int {
        var prec = IntArray(b.length + 1) { it }
        var cour = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cour[0] = i
            var minLigne = cour[0]
            for (j in 1..b.length) {
                val cout = if (a[i - 1] == b[j - 1]) 0 else 1
                cour[j] = minOf(prec[j] + 1, cour[j - 1] + 1, prec[j - 1] + cout)
                if (cour[j] < minLigne) minLigne = cour[j]
            }
            if (minLigne > max) return max + 1
            val t = prec; prec = cour; cour = t
        }
        return prec[b.length]
    }
}
