package fr.fredo.vin.core

/** Une ligne de la cave : une référence de vin et combien il en reste. */
data class BouteilleCave(
    val id: String,
    val ajouteeLe: Long,
    val photo: String?,
    val producteur: String,
    val appellationId: String?,
    val millesime: Int?,
    val quantite: Int,
    val note: String = "",
    val texteLu: String = "",
) {
    val appellation: Appellation? get() = appellationId?.let(BaseAppellations::parId)

    fun conseil(anneeCourante: Int): ConseilGarde? = appellation?.let { Garde.conseil(it, millesime, anneeCourante) }

    val titre: String
        get() = producteur.ifBlank { appellation?.nom ?: "Vin sans nom" }
}

object Cave {
    private val ordre = listOf(
        StatutGarde.PASSE, StatutGarde.DECLIN, StatutGarde.APOGEE, StatutGarde.BUVABLE,
        StatutGarde.INCONNU, StatutGarde.TROP_JEUNE,
    )

    /** Les bouteilles à boire en premier d'abord ; les bouteilles épuisées en dernier. */
    fun trier(cave: List<BouteilleCave>, anneeCourante: Int): List<BouteilleCave> =
        cave.sortedWith(
            compareBy<BouteilleCave> { it.quantite == 0 }
                .thenBy { ordre.indexOf(it.conseil(anneeCourante)?.statut ?: StatutGarde.INCONNU) }
                .thenBy { it.conseil(anneeCourante)?.boireAvant ?: Int.MAX_VALUE }
                .thenBy { it.titre },
        )

    fun totalBouteilles(cave: List<BouteilleCave>): Int = cave.sumOf { it.quantite }
}
