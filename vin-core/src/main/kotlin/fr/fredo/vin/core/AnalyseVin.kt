package fr.fredo.vin.core

import com.fasterxml.jackson.annotation.JsonPropertyDescription

/** Résultat complet de l'analyse d'une étiquette. */
data class AnalyseVin(
    @get:JsonPropertyDescription("Identification de la bouteille lue sur l'étiquette")
    val bouteille: Bouteille,
    @get:JsonPropertyDescription("Fenêtre de dégustation et conseil de garde")
    val garde: Garde,
    @get:JsonPropertyDescription("Accords mets-vins recommandés, du meilleur au moins bon (3 à 6)")
    val accords: List<Accord>,
    @get:JsonPropertyDescription("Plats ou aliments à éviter avec ce vin (0 à 4)")
    val aEviter: List<String>,
    @get:JsonPropertyDescription("Conseils de service : température, carafage, verre")
    val service: Service,
)

data class Bouteille(
    @get:JsonPropertyDescription("Nom du domaine, château ou producteur ; chaîne vide si illisible")
    val producteur: String,
    @get:JsonPropertyDescription("Nom de la cuvée ; chaîne vide s'il n'y en a pas")
    val cuvee: String,
    @get:JsonPropertyDescription("Appellation (AOC/AOP, IGP, DOC...) ; chaîne vide si inconnue")
    val appellation: String,
    val region: String,
    val pays: String,
    @get:JsonPropertyDescription("Millésime sur 4 chiffres, ou 0 s'il n'est pas visible")
    val millesime: Int,
    @get:JsonPropertyDescription("rouge, blanc, rosé, effervescent, liquoreux ou autre")
    val couleur: String,
    @get:JsonPropertyDescription("Cépages probables")
    val cepages: List<String>,
    @get:JsonPropertyDescription("Confiance dans l'identification, de 0 (illisible) à 100 (certaine)")
    val confiance: Int,
)

data class Garde(
    @get:JsonPropertyDescription("Un de : TROP_JEUNE, BUVABLE, APOGEE, DECLIN, PASSE, INCONNU")
    val statut: String,
    @get:JsonPropertyDescription("Première année conseillée pour l'ouvrir, 0 si inconnu")
    val boireAPartirDe: Int,
    @get:JsonPropertyDescription("Dernière année conseillée, 0 si inconnu")
    val boireAvant: Int,
    @get:JsonPropertyDescription("Nombre d'années à attendre à partir de l'année en cours, 0 si déjà prêt")
    val anneesAAttendre: Int,
    @get:JsonPropertyDescription("Explication courte (2-3 phrases) du conseil de garde")
    val explication: String,
)

data class Accord(
    val plat: String,
    @get:JsonPropertyDescription("Pourquoi l'accord fonctionne, une phrase")
    val pourquoi: String,
)

data class Service(
    @get:JsonPropertyDescription("Température de service conseillée, en °C, ex. 16-17")
    val temperature: String,
    @get:JsonPropertyDescription("Faut-il carafer, et combien de temps")
    val carafage: String,
)

enum class StatutGarde { TROP_JEUNE, BUVABLE, APOGEE, DECLIN, PASSE, INCONNU;
    companion object {
        fun depuis(valeur: String): StatutGarde =
            entries.firstOrNull { it.name == valeur.trim().uppercase() } ?: INCONNU
    }
}
