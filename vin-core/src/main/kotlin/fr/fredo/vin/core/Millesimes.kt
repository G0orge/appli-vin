package fr.fredo.vin.core

/**
 * Qualité des millésimes par grande région : une grande année se garde plus longtemps, une année difficile se boit plus tôt.
 *
 * Notes sur 20 compilées par nous en recoupant plusieurs tableaux publics (Vins & Millésimes, iDealwine,
 * Wine Enthusiast, Wine Spectator, vin-vigne.com, Jancis Robinson), arrondies ; 2024 et 2025 d'après les comptes
 * rendus de vendanges et les premières dégustations. Ce sont des moyennes régionales : un très bon domaine réussit
 * souvent mieux une année difficile. La Corse n'a pas de tableau : les sources ne distinguent pas ses années.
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
    data class Info(val qualite: Qualite, val region: String, val note: Int, val provisoire: Boolean = false) {
        val phrase: String
            get() = "${qualite.libelle} ${dans(region)} ($note/20${if (provisoire) ", note provisoire" else ""})" + when {
                qualite.facteur > 1 -> " : garde allongée."
                qualite.facteur < 1 -> " : garde raccourcie."
                else -> "."
            }
    }

    /** « en Bourgogne », « dans le Sud-Ouest ». */
    private fun dans(region: String) = when (region) {
        "Sud-Ouest", "Jura", "Piémont" -> "dans le $region"
        "Rioja", "Ribera del Duero", "Napa Valley" -> "dans la $region"
        "État de Washington" -> "dans l'$region"
        else -> "en $region"
    }

    private const val PREMIERE_ANNEE = 2000

    /** Récoltes trop récentes pour une note définitive : les vins ne sont pas tous en bouteille. */
    private const val PREMIERE_ANNEE_PROVISOIRE = 2025

    // Une note par année à partir de 2000 (« - » : pas de source fiable cette année-là).
    private val notes: Map<String, List<Int?>> = mapOf(
        "Bordeaux (rouges)" to "18 16 14 17 15 19 16 14 15 19 20 15 15 13 15 19 19 16 18 18 18 15 18 16 15 18",
        "Bordeaux (blancs et liquoreux)" to "16 19 15 17 15 18 16 19 17 18 19 15 15 14 16 17 18 17 19 18 18 17 19 17 15 17",
        "Bourgogne (rouges)" to "15 15 17 16 15 18 15 14 15 19 18 14 14 13 16 19 18 16 17 18 18 16 18 16 15 17",
        "Bourgogne (blancs)" to "15 16 19 14 15 18 15 16 16 17 16 14 15 14 19 17 17 16 18 17 18 17 17 16 16 17",
        "Rhône nord" to "17 16 15 18 15 17 17 15 15 18 19 16 16 13 17 19 18 17 17 19 19 16 18 18 15 17",
        "Rhône sud" to "17 16 14 18 15 17 16 15 14 19 20 16 15 14 15 19 17 17 18 19 19 15 19 17 16 17",
        "Champagne" to "15 16 18 15 16 17 16 16 18 18 17 16 17 15 18 17 18 15 16 17 17 14 18 17 14 16",
        "Loire" to "16 16 16 16 15 17 15 15 16 17 18 14 15 13 17 18 18 15 17 18 17 15 17 16 14 17",
        "Alsace" to "16 17 16 18 15 18 16 16 16 17 18 15 16 14 17 18 17 16 17 18 18 16 18 17 15 16",
        "Beaujolais" to "15 14 14 16 15 18 15 14 14 18 17 17 14 15 17 18 15 17 17 17 18 15 17 16 14 17",
        "Languedoc-Roussillon" to "16 18 13 15 17 16 16 16 16 18 17 16 15 16 15 17 18 17 16 17 17 15 17 16 16 16",
        "Provence" to "17 18 12 16 17 16 17 18 15 18 17 17 16 15 16 17 18 17 16 17 17 16 17 16 16 16",
        "Sud-Ouest" to "18 17 15 16 16 19 16 14 16 18 17 16 15 14 16 18 18 15 17 18 17 15 17 16 15 15",
        "Jura" to "- - - - - - - - - 17 17 16 15 15 16 18 16 16 17 18 17 15 17 16 15 16",
        "Savoie" to "- - - - - - - - - - 16 16 16 15 16 16 17 16 16 18 17 15 17 16 15 16",
        "Piémont" to "17 19 14 15 19 17 18 18 18 17 19 17 17 18 16 18 19 16 16 19 17 19 17 16 17",
        "Toscane" to "16 18 14 15 18 16 19 18 17 17 19 17 17 17 14 18 19 16 16 19 17 18 17 16 17",
        "Rioja" to "15 19 14 14 18 18 16 15 15 17 18 17 17 14 14 17 18 15 15 18 17 18 17 - 17",
        "Ribera del Duero" to "16 18 15 14 18 18 16 14 14 17 18 17 17 14 14 18 18 15 16 18 16 18 17 17 17",
        "Napa Valley" to "14 19 18 16 16 18 16 19 17 16 17 15 18 19 18 18 19 16 19 18 15 18 15 18 17",
        "Oregon" to "17 17 17 15 17 16 17 15 18 17 16 16 18 16 18 18 17 17 18 17 14 18 17 18 18",
        "État de Washington" to "16 17 17 17 16 18 17 18 17 17 17 15 18 17 18 16 17 17 18 17 17 17 17 17 18",
    ).mapValues { (_, v) -> v.split(' ').map(String::toIntOrNull) }

    private val rhoneNord = setOf(
        "COTE ROTIE", "CONDRIEU", "HERMITAGE", "CROZES HERMITAGE", "SAINT JOSEPH", "CORNAS",
        "SAINT PERAY", "CHATEAU GRILLET", "COLLINES RHODANIENNES",
    )

    private val napa = setOf(
        "NAPA VALLEY", "OAKVILLE", "RUTHERFORD", "STAGS LEAP", "HOWELL MOUNTAIN", "SAINT HELENA", "MOUNT VEEDER",
        "SPRING MOUNTAIN", "CALISTOGA", "DIAMOND MOUNTAIN", "COOMBSVILLE", "YOUNTVILLE", "ATLAS PEAK",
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
        "Beaujolais", "Jura", "Savoie" -> if (ap.couleur == Couleur.ROUGE || ap.couleur == Couleur.BLANC) ap.region else null
        "Languedoc", "Roussillon" -> if (ap.couleur == Couleur.ROUGE || ap.couleur == Couleur.BLANC) "Languedoc-Roussillon" else null
        // Tableaux établis sur les rouges seulement.
        "Provence", "Sud-Ouest", "Piémont", "Toscane", "Rioja" -> if (ap.couleur == Couleur.ROUGE) ap.region else null
        "Oregon" -> if (ap.couleur == Couleur.ROUGE) "Oregon" else null
        "Washington" -> if (ap.couleur == Couleur.ROUGE) "État de Washington" else null
        "Californie" -> if (ap.couleur == Couleur.ROUGE && Texte.normaliser(ap.nom).let { n -> napa.any { n.startsWith(it) } }) "Napa Valley" else null
        else -> if (ap.couleur == Couleur.ROUGE && ap.nom.startsWith("Ribera del Duero")) "Ribera del Duero" else null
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
        return Info(qualite, region, note, provisoire = millesime >= PREMIERE_ANNEE_PROVISOIRE)
    }

    /** Facteur à appliquer à la garde (1.0 si l'année n'est pas connue). */
    fun facteur(ap: Appellation, millesime: Int?): Double = info(ap, millesime)?.qualite?.facteur ?: 1.0
}
