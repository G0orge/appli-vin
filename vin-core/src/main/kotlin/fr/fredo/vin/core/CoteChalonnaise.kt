package fr.fredo.vin.core

/** Les cinq appellations communales de la Côte chalonnaise en une phrase, d'après le n° 704 de La Revue du vin de France. */
object CoteChalonnaise {
    private val villages = mapOf(
        "Bouzeron" to "Appellation depuis 1998, 64 hectares sur Bouzeron et Chassey-le-Camp, réservée à l'aligoté. " +
            "Sa variété locale, l'aligoté « doré », a la peau plus fine et garde son acidité.",
        "Givry" to "309 hectares sur Givry, Jambles et Dracy-le-Fort, dont 58 de chardonnay ; le pinot noir y est réputé pour sa finesse. " +
            "38 premiers crus, parmi lesquels se distinguent Clos Jus, Crausot, La Grande Berge, Servoisine, Petit Marole et Clos du Cellier aux Moines.",
        "Rully" to "Appellation depuis 1939, 366 hectares sur Rully et Chagny, dont 118 en rouge. " +
            "23 premiers crus, parmi lesquels se distinguent Les Cloux, Grésigny, Margotés, Le Meix Cadot, La Pucelle et Marissou.",
        "Mercurey" to "Appellation depuis 1936, 645 hectares sur Mercurey et Saint-Martin-sous-Montaigu, dont 115 en blanc. " +
            "32 premiers crus, parmi lesquels se distinguent Champs Martin, Clos l'Évêque, Les Vasées, Les Naugues et Clos des Barraults.",
        "Montagny" to "Appellation depuis 1936, la plus au sud de la Côte chalonnaise : 362 hectares sur Montagny, Buxy, Saint-Vallerin et Jully-lès-Buxy. " +
            "Uniquement des blancs de chardonnay ; 49 climats en premier cru, soit les deux tiers de l'appellation.",
    )

    /** Présentation de l'appellation de la bouteille, avec sa source ; null hors de la Côte chalonnaise. */
    fun presentation(b: BouteilleCave): String? = villages[b.appellation?.nom]?.let { "$it D'après ${DegustationsRvf.N704}." }
}
