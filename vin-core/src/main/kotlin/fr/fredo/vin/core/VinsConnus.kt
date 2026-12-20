package fr.fredo.vin.core

/**
 * Un vin français de la base X-Wines (licence CC0, données collectées en 2022) :
 * domaine, cuvée, couleur, appellation (ou région), cépages et degré.
 * [cuvee] est vide pour le « grand vin » du domaine, dont le nom n'est que l'appellation.
 */
class VinConnu(
    val domaine: String,
    val cuvee: String,
    val couleur: Couleur?,
    val appellation: String,
    val cepages: List<String>,
    val degre: String,
) {
    internal val motsDomaine: Set<String> = Domaines.mots(domaine)
    /** Mots qui distinguent la cuvée sur l'étiquette (« CHEMIN », « MOSCOU »). */
    internal val motsCuvee: List<String> = Texte.normaliser(cuvee).split(' ')
        .filter { it.length >= 3 && it !in VinsConnus.motsSansValeur && it !in motsDomaine }
    internal val appellationNormalisee: String = Texte.normaliser(appellation)

    override fun toString() = "$domaine${if (cuvee.isNotEmpty()) " — $cuvee" else ""} ($appellation)"
}

/**
 * Les ~23 000 vins français de X-Wines (~9 000 domaines) : leurs noms corrigent la lecture de l'étiquette,
 * et la cuvée reconnue préremplit la fiche (cépages, degré).
 * Le fichier (vin-core/donnees/vins-connus.tsv) est chargé par chaque appli au démarrage avec [charger].
 */
object VinsConnus {
    internal val motsSansValeur = setOf(
        "ROUGE", "BLANC", "BLANCS", "ROSE", "RED", "WHITE", "BRUT", "EXTRA", "NATURE", "SEC", "DEMI", "DOUX",
        "GRAND", "GRANDS", "CRU", "CRUS", "CLASSE", "PREMIER", "VIN", "VINS", "CHATEAU", "DOMAINE", "DES", "AOC",
        "AOP", "IGP", "CHAMPAGNE", "CREMANT", "VILLAGES", "SUPERIEUR", "CUVEE", "AND", "THE",
    )

    var vins: List<VinConnu> = emptyList()
        private set
    /** Noms des domaines, sans doublon. */
    var domaines: List<String> = emptyList()
        private set
    val charge: Boolean get() = vins.isNotEmpty()

    private fun couleur(code: String) = when (code) {
        "R" -> Couleur.ROUGE; "B" -> Couleur.BLANC; "O" -> Couleur.ROSE
        "E" -> Couleur.EFFERVESCENT; "L" -> Couleur.LIQUOREUX; else -> null
    }

    /** Charge le contenu du fichier vins-connus.tsv (un texte vide décharge la base). */
    fun charger(texte: String) {
        vins = texte.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { l ->
            val c = l.split('\t')
            if (c.size < 6 || c[0].isBlank()) null
            else VinConnu(c[0].trim(), c[1].trim(), couleur(c[2].trim()), c[3].trim(),
                c[4].split(',').map { it.trim() }.filter { it.isNotEmpty() }, c[5].trim())
        }.toList()
        domaines = vins.map { it.domaine }.distinct()
    }

    /** Même logique que [Domaines.memeDomaine], avec les mots déjà calculés. */
    private fun memeDomaine(a: Set<String>, b: Set<String>): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        val (court, long) = if (a.size <= b.size) a to b else b to a
        return court.sumOf { it.length } >= 4 && long.containsAll(court)
    }

    /**
     * Le vin de la base qui correspond au domaine [producteur] et au texte lu sur l'étiquette :
     * d'abord une cuvée dont tous les mots distinctifs sont lus, sinon le grand vin du domaine
     * dans l'appellation et la couleur reconnues. Null si rien ne colle.
     */
    fun trouver(producteur: String, appellation: Appellation?, texteNormalise: String): VinConnu? {
        val mp = Domaines.mots(producteur)
        val candidats = vins.filter { memeDomaine(it.motsDomaine, mp) }
        if (candidats.isEmpty()) return null
        val texte = " " + texteNormalise.trim() + " " + Texte.normaliser(producteur) + " "
        val motsTexte = texte.trim().split(' ').filter { it.isNotEmpty() }
        fun lu(m: String) = " $m " in texte ||
            (m.length >= 6 && motsTexte.any { kotlin.math.abs(it.length - m.length) <= 1 && Texte.distance(m, it, 1) <= 1 })

        val cuvee = candidats.filter { it.motsCuvee.isNotEmpty() && it.motsCuvee.all(::lu) }
            .maxWithOrNull(compareBy<VinConnu> { it.motsCuvee.sumOf { m -> m.length } }
                .thenBy { if (appellation != null && it.couleur == appellation.couleur) 1 else 0 }
                .thenBy { if (appellation != null && correspond(it, appellation)) 1 else 0 })
        if (cuvee != null) return cuvee
        if (appellation == null) return null
        return candidats.firstOrNull { it.motsCuvee.isEmpty() && it.couleur == appellation.couleur && correspond(it, appellation) }
    }

    private fun correspond(vin: VinConnu, ap: Appellation) =
        (listOf(ap.nom) + ap.alias).any { Texte.normaliser(it) == vin.appellationNormalisee }

    /** L'appellation de la base de l'appli qui porte le nom de l'appellation du vin, dans sa couleur. */
    fun appellationDe(vin: VinConnu): Appellation? = BaseAppellations.toutes.firstOrNull {
        (vin.couleur == null || it.couleur == vin.couleur) && correspond(vin, it)
    }

    /**
     * Cépages du vin à reporter dans la fiche, seulement s'ils sont plausibles pour l'appellation
     * (les données de X-Wines sont parfois approximatives : un seul cépage pour un assemblage bordelais…).
     */
    fun cepagesPourFiche(vin: VinConnu, appellation: Appellation?): String? {
        if (vin.cepages.isEmpty()) return null
        val liste = vin.cepages.joinToString(", ")
        if (appellation == null) return null
        val typique = " " + Texte.normaliser(appellation.cepages.joinToString(" ")) + " "
        if (" VARIES " in typique) return liste
        fun autorise(c: String): Boolean {
            val n = Texte.normaliser(c)
            return " $n " in typique || (n.endsWith(" NOIR") && " ${n.removeSuffix(" NOIR")} " in typique)
        }
        if (!vin.cepages.all(::autorise)) return null
        // Un seul cépage pour une appellation d'assemblage : seulement si le nom de la cuvée le cite.
        val assemblage = appellation.cepages.size > 1 || appellation.cepages.any { ',' in it || '%' in it }
        if (vin.cepages.size == 1 && assemblage && Texte.normaliser(vin.cepages[0]) !in Texte.normaliser(vin.cuvee)) return null
        return liste
    }
}

/** Nom à mettre dans la fiche : le domaine suivi de la cuvée reconnue (« Gayda – Chemin de Moscou »). */
fun Identification.nomAvecCuvee(): String {
    val cuvee = vin?.cuvee.orEmpty()
    if (cuvee.isBlank() || producteur.isBlank()) return producteur
    val np = Texte.normaliser(producteur)
    if (vin!!.motsCuvee.all { " $it " in " $np " }) return producteur // la cuvée est déjà dans le nom lu
    return "$producteur – $cuvee"
}

/** Cépages de la cuvée reconnue, s'ils sont plausibles pour l'appellation (sinon vide). */
fun Identification.cepagesReconnus(): String = vin?.let { VinsConnus.cepagesPourFiche(it, appellation) }.orEmpty()

/** Degré lu sur l'étiquette, sinon celui de la cuvée reconnue. */
fun Identification.degreOuBase(): String = degre ?: vin?.degre?.takeIf { it.isNotBlank() }?.let { "$it %" }.orEmpty()
