package fr.fredo.vin.core

/**
 * Qualité des millésimes par grande région : une grande année se garde plus longtemps, une année difficile se boit plus tôt.
 *
 * Notes sur 20 compilées par nous en recoupant plusieurs tableaux publics (Vins & Millésimes, iDealwine,
 * Wine Spectator), arrondies ; 2024 d'après les comptes rendus de vendanges. Ce sont des moyennes régionales :
 * un très bon domaine réussit souvent mieux une année difficile.
 */
object Millesimes {

    enum class Qualite(val libelle: String, val facteur: Double) {
        EXCEPTIONNEL("Année exceptionnelle", 1.25),
        GRANDE("Grande année", 1.1),
        BONNE("Bonne année", 1.0),
        MOYENNE("Année moyenne", 0.9),
        DIFFICILE("Année difficile", 0.8),
    }

    /** Résultat affichable : la qualité, la région de référence et la note sur 20. */
    data class Info(val qualite: Qualite, val region: String, val note: Int) {
        val phrase: String
            get() = "${qualite.libelle} en $region ($note/20)" + when {
                qualite.facteur > 1 -> " : garde allongée."
                qualite.facteur < 1 -> " : garde raccourcie."
                else -> "."
            }
    }

    private const val PREMIERE_ANNEE = 2000

    // Une note par année, de 2000 à 2024.
    private val notes: Map<String, List<Int>> = mapOf(
        "Bordeaux (rouges)" to "18 16 14 17 15 19 16 14 15 19 20 15 15 13 15 19 19 16 18 18 18 15 18 16 15",
        "Bordeaux (blancs et liquoreux)" to "16 19 15 17 15 18 16 19 17 18 19 15 15 14 16 17 18 17 19 18 18 17 19 17 15",
        "Bourgogne (rouges)" to "15 15 17 16 15 18 15 14 15 19 18 14 14 13 16 19 18 16 17 18 18 16 18 16 15",
        "Bourgogne (blancs)" to "15 16 19 14 15 18 15 16 16 17 16 14 15 14 19 17 17 16 18 17 18 17 17 16 16",
        "Rhône nord" to "17 16 15 18 15 17 17 15 15 18 19 16 16 13 17 19 18 17 17 19 19 16 18 18 15",
        "Rhône sud" to "17 16 14 18 15 17 16 15 14 19 20 16 15 14 15 19 17 17 18 19 19 15 19 17 16",
        "Champagne" to "15 16 18 15 16 17 16 16 18 18 17 16 17 15 18 17 18 15 16 17 17 14 18 17 14",
        "Loire" to "16 16 16 16 15 17 15 15 16 17 18 14 15 13 17 18 18 15 17 18 17 15 17 16 14",
        "Alsace" to "16 17 16 18 15 18 16 16 16 17 18 15 16 14 17 18 17 16 17 18 18 16 18 17 15",
    ).mapValues { (_, v) -> v.split(' ').map(String::toInt) }

    private val rhoneNord = setOf(
        "COTE ROTIE", "CONDRIEU", "HERMITAGE", "CROZES HERMITAGE", "SAINT JOSEPH", "CORNAS",
        "SAINT PERAY", "CHATEAU GRILLET", "COLLINES RHODANIENNES",
    )

    /** Région de référence pour les millésimes, ou null si on n'a pas de tableau fiable pour ce vin. */
    fun regionDe(ap: Appellation): String? = when (ap.region) {
        "Bordeaux" -> when (ap.couleur) {
            Couleur.ROUGE -> "Bordeaux (rouges)"
            Couleur.BLANC, Couleur.LIQUOREUX -> "Bordeaux (blancs et liquoreux)"
            else -> null
        }
        "Bourgogne" -> when (ap.couleur) {
            Couleur.ROUGE -> "Bourgogne (rouges)"
            Couleur.BLANC -> "Bourgogne (blancs)"
            else -> null
        }
        "Vallée du Rhône" -> when (ap.couleur) {
            Couleur.ROUGE, Couleur.BLANC, Couleur.LIQUOREUX ->
                if (Texte.normaliser(ap.nom) in rhoneNord) "Rhône nord" else "Rhône sud"
            else -> null
        }
        "Champagne" -> if (ap.couleur == Couleur.EFFERVESCENT) "Champagne" else null
        "Loire" -> if (ap.couleur == Couleur.ROUGE || ap.couleur == Couleur.BLANC || ap.couleur == Couleur.LIQUOREUX) "Loire" else null
        "Alsace" -> if (ap.couleur == Couleur.BLANC || ap.couleur == Couleur.LIQUOREUX) "Alsace" else null
        else -> null
    }

    fun info(ap: Appellation, millesime: Int?): Info? {
        if (millesime == null) return null
        val region = regionDe(ap) ?: return null
        val note = notes[region]?.getOrNull(millesime - PREMIERE_ANNEE) ?: return null
        val qualite = when {
            note >= 19 -> Qualite.EXCEPTIONNEL
            note == 18 -> Qualite.GRANDE
            note >= 16 -> Qualite.BONNE
            note == 15 -> Qualite.MOYENNE
            else -> Qualite.DIFFICILE
        }
        return Info(qualite, region, note)
    }

    /** Facteur à appliquer à la garde (1.0 si l'année n'est pas connue). */
    fun facteur(ap: Appellation, millesime: Int?): Double = info(ap, millesime)?.qualite?.facteur ?: 1.0
}
