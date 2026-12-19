package fr.fredo.vin.core

/**
 * Infos d'un domaine partagées entre ses vins : ce qu'on a noté sur le domaine (terroir, vigneron…)
 * pour un vin peut être repris ou recopié sur les autres vins du même domaine dans la cave.
 *
 * Deux vins sont du même domaine quand les mots qui comptent de l'un se retrouvent tous dans l'autre,
 * sans accents ni majuscules et sans les mots génériques (« Château », « Domaine », « de », « la »…) :
 * « Château Latour » et « Les Forts de Latour », « Domaine Gayda » et « Gayda Chemin de Moscou ».
 */
object Domaines {
    private val generiques = setOf(
        "DOMAINE", "DOMAINES", "DOM", "CHATEAU", "CHATEAUX", "CH", "MAISON", "VIGNOBLE", "VIGNOBLES",
        "FAMILLE", "CAVE", "CAVES", "CELLIER", "EARL", "GAEC", "SCEA", "SCA", "SARL", "SAS",
        "DE", "DU", "DES", "LA", "LE", "LES", "L", "D", "ET", "FILS", "FILLES", "PERE", "PERES", "AU", "AUX",
    )

    /** Mots qui distinguent le domaine (sans accents, en majuscules). */
    fun mots(producteur: String): Set<String> =
        Texte.normaliser(producteur).split(' ').filter { it.length >= 2 && it !in generiques }.toSet()

    fun memeDomaine(a: String, b: String): Boolean {
        val ma = mots(a)
        val mb = mots(b)
        if (ma.isEmpty() || mb.isEmpty()) return false
        val (court, long) = if (ma.size <= mb.size) ma to mb else mb to ma
        // Un nom trop court (« Mas », « Clos ») ne suffit pas à reconnaître un domaine.
        return court.sumOf { it.length } >= 4 && long.containsAll(court)
    }

    /** Les autres vins de la cave qui viennent du même domaine que [b]. */
    fun autresVins(cave: List<BouteilleCave>, b: BouteilleCave): List<BouteilleCave> {
        val directs = cave.filter { it.id != b.id && memeDomaine(it.producteur, b.producteur) }
        // Deux cuvées (« Gayda Chemin de Moscou », « Gayda Flying Solo ») se rejoignent par le nom seul
        // du domaine (« Domaine Gayda ») quand il est aussi dans la cave.
        val motsB = mots(b.producteur)
        val noms = directs.map { it.producteur }.filter { motsB.containsAll(mots(it)) && mots(it).size < motsB.size }
        if (noms.isEmpty()) return directs
        return cave.filter { it.id != b.id && (it in directs || noms.any { n -> memeDomaine(it.producteur, n) }) }
    }

    /**
     * Ce qui a déjà été noté sur le domaine de [b] pour un autre de ses vins (la saisie la plus longue,
     * souvent la plus complète), ou null s'il n'y a rien.
     */
    fun infosConnues(cave: List<BouteilleCave>, b: BouteilleCave): BouteilleCave? =
        autresVins(cave, b).filter { it.notesDomaine.isNotBlank() }
            .maxWithOrNull(compareBy<BouteilleCave> { it.notesDomaine.length }.thenBy { it.ajouteeLe })

    /** Vins du même domaine dont les infos de domaine diffèrent de celles de [b] (à proposer de mettre à jour). */
    fun aRecopier(cave: List<BouteilleCave>, b: BouteilleCave): List<BouteilleCave> =
        if (b.notesDomaine.isBlank()) emptyList()
        else autresVins(cave, b).filter { it.notesDomaine.trim() != b.notesDomaine.trim() }

    /** Recopie les infos de domaine de [source] sur les vins de la cave dont l'identifiant est dans [ids]. */
    fun recopier(cave: List<BouteilleCave>, source: BouteilleCave, ids: Set<String>): List<BouteilleCave> =
        cave.map { if (it.id in ids && it.id != source.id) it.copy(notesDomaine = source.notesDomaine) else it }
}
