package fr.fredo.vin.core

enum class Couleur(val libelle: String) {
    ROUGE("Rouge"), BLANC("Blanc"), ROSE("Rosé"), EFFERVESCENT("Effervescent"), LIQUOREUX("Liquoreux / doux");
}

data class Accord(val plat: String, val pourquoi: String)

/** Famille de goût : partagée par plusieurs appellations, elle porte les accords et le service. */
data class Style(
    val nom: String,
    val accords: List<Accord>,
    val aEviter: List<String>,
    val temperature: String,
    val carafage: String,
)

/**
 * Une appellation dans une couleur donnée.
 * Les durées sont en années après le millésime : on peut l'ouvrir à partir de [debut],
 * il est au mieux entre [apogeeDebut] et [apogeeFin], et il vaut mieux l'avoir bu avant [fin].
 */
data class Appellation(
    val id: String,
    val nom: String,
    val region: String,
    val pays: String,
    val couleur: Couleur,
    val cepages: List<String>,
    val debut: Int,
    val apogeeDebut: Int,
    val apogeeFin: Int,
    val fin: Int,
    val style: Style,
    /** Autres façons dont le nom peut apparaître sur une étiquette. */
    val alias: List<String> = emptyList(),
    /** Assemblage de plusieurs récoltes vendu prêt à boire, d'ordinaire sans millésime (fino, tawny, madère…). */
    val sansAnnee: Boolean = false,
) {
    val libelle: String get() = "$nom (${couleur.libelle.lowercase()})"

    /** « Pinot noir (100 %) » pour un seul cépage, sinon la composition typique de l'assemblage. */
    val composition: String
        get() = if (cepages.size == 1 && '%' !in cepages[0]) "${cepages[0]} (100 %)" else cepages.joinToString(", ")
}

enum class StatutGarde(val libelle: String) {
    // Mêmes mots partout dans l'appli : cave, fiche, statistiques, courbe.
    TROP_JEUNE("À garder"),
    BUVABLE("Prêt à boire"),
    APOGEE("À son apogée"),
    DECLIN("À boire vite"),
    PASSE("Garde dépassée"),
    INCONNU("Millésime inconnu"),
}

data class ConseilGarde(
    val statut: StatutGarde,
    val boireAPartirDe: Int?,
    val apogee: IntRange?,
    val boireAvant: Int?,
    val anneesAAttendre: Int,
    val explication: String,
)
