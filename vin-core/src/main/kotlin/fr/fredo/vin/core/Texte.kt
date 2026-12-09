package fr.fredo.vin.core

import java.text.Normalizer

object Texte {
    private val accents = "\\p{InCombiningDiacriticalMarks}+".toRegex()
    private val nonAlnum = "[^A-Z0-9]+".toRegex()

    /** « Saint-Émilion » -> « SAINT EMILION » ; « St-Émilion » -> « SAINT EMILION ». */
    fun normaliser(s: String): String {
        val sansAccents = Normalizer.normalize(s, Normalizer.Form.NFD).replace(accents, "")
        val propre = sansAccents.uppercase().replace('Œ', 'O').replace(nonAlnum, " ").trim()
        return propre.split(' ').joinToString(" ") { mot ->
            when (mot) { "ST" -> "SAINT"; "STE" -> "SAINTE"; "1ER" -> "PREMIER"; else -> mot }
        }
    }
}
