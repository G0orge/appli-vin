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
    /** La base ne donne que la région du domaine : l'appellation en est la plus courante, à vérifier. */
    val appellationSupposee: Boolean = false,
    /** Cépages relevés cuvée par cuvée : repris tels quels, sans contrôle de vraisemblance. */
    val cepagesSurs: Boolean = false,
    /** Alsace de plusieurs cépages : ceux que cite l'étiquette ne font pas son appellation. */
    val assemblage: Boolean = false,
    /** Un vin parmi d'autres du domaine, relevé dans une revue : il ne dit rien de l'appellation des autres. */
    val nePasDeduire: Boolean = false,
) {
    internal val motsDomaine: Set<String> = Domaines.mots(domaine)
    /** Avec les mots courants : « Clos du Cellier aux Moines », du Domaine du Cellier aux Moines, ne se distingue que par « Clos ». */
    private val nomComplet: Set<String> = Texte.normaliser(domaine).split(' ').toSet()
    /** Mots qui distinguent la cuvée sur l'étiquette (« CHEMIN », « MOSCOU »). */
    internal val motsCuvee: List<String> = Texte.normaliser(cuvee).split(' ')
        .filter { it.length >= 3 && it !in VinsConnus.motsSansValeur && it !in nomComplet }
    internal val appellationNormalisee: String = Texte.normaliser(appellation)

    override fun toString() = "$domaine${if (cuvee.isNotEmpty()) " — $cuvee" else ""} ($appellation)"
}

/**
 * Les ~23 000 vins français de X-Wines (~9 000 domaines) : leurs noms corrigent la lecture de l'étiquette,
 * et la cuvée reconnue préremplit la fiche (cépages, degré). S'y ajoutent les cuvées de [DegustationsRvf].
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
    internal var nomsDesDomaines: Set<String> = emptySet()
        private set
    val charge: Boolean get() = vins.isNotEmpty()

    private fun couleur(code: String) = when (code) {
        "R" -> Couleur.ROUGE; "B" -> Couleur.BLANC; "O" -> Couleur.ROSE
        "E" -> Couleur.EFFERVESCENT; "L" -> Couleur.LIQUOREUX; else -> null
    }

    /** Charge le contenu du fichier vins-connus.tsv (un texte vide décharge la base). */
    fun charger(texte: String) {
        val xwines = texte.lineSequence().filter { it.isNotBlank() && !it.startsWith("#") }.mapNotNull { l ->
            val c = l.split('\t')
            if (c.size < 6 || c[0].isBlank()) null
            else VinConnu(c[0].trim(), c[1].trim(), couleur(c[2].trim()), c[3].trim().removePrefix("~"),
                c[4].split(',').map { it.trim() }.filter { it.isNotEmpty() }, c[5].trim(),
                appellationSupposee = c[3].trim().startsWith("~"))
        }.toList()
        vins = if (xwines.isEmpty()) xwines else completer(xwines)
        // « Cave L'Étoile » (Banyuls) prendrait la place du domaine sur les étiquettes de L'Étoile, dans le Jura.
        // « Clos Saint-Jacques » est un cru de Gevrey et de Rully avant d'être un domaine.
        domaines = vins.map { it.domaine }.distinct() - setOf("Cave L'Étoile", "Domaine Saint-Jacques")
        nomsDesDomaines = domaines.toSet()
    }

    /** Ajoute les cuvées de [DegustationsRvf] ; celles déjà connues sont précisées (cépages) et gardent leur degré. */
    private fun completer(xwines: List<VinConnu>): List<VinConnu> {
        // X-Wines répète souvent l'appellation dans la cuvée (« Les Cailloux Châteauneuf-du-Pape Blanc »).
        fun cle(v: VinConnu) = listOf(v.domaine, v.couleur, v.appellationNormalisee,
            v.motsCuvee.toSet() - v.appellationNormalisee.split(' ').toSet() - "TRADITION")
        val ajouts = DegustationsRvf.toutes.filter { !it.nomCourant }.associateTo(LinkedHashMap()) { cle(it.vin) to it.vin }
        val noms = ajouts.values.map { it.domaine }.toSet()
        val precises = xwines.map { v ->
            val plus = (if (v.domaine in noms) ajouts.remove(cle(v)) else null) ?: return@map v
            VinConnu(v.domaine, v.cuvee, v.couleur, plus.appellation, plus.cepages.ifEmpty { v.cepages }, v.degre,
                cepagesSurs = plus.cepages.isNotEmpty(), assemblage = plus.assemblage)
        }
        val tous = precises + ajouts.values
        return tous + GrandsBordeaux.nouveaux(tous.mapTo(HashSet()) { it.domaine })
    }

    /** Même logique que [Domaines.memeDomaine], avec les mots déjà calculés. */
    private fun memeDomaine(a: Set<String>, b: Set<String>): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        if (a == b) return true // « Domaine Mia » : court, mais complet.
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
        val lu = lecteur(texte)
        val cuvee = candidats.filter { it.motsCuvee.isNotEmpty() && it.motsCuvee.all(lu) && compatible(it, appellation) }
            .maxWithOrNull(compareBy<VinConnu> { it.assemblage } // « Mosaïque » l'emporte sur les cépages cités avec elle.
                .thenBy { it.motsCuvee.sumOf { m -> m.length } }
                .thenBy { if (appellation != null && it.couleur == appellation.couleur) 1 else 0 }
                .thenBy { if (appellation != null && correspond(it, appellation)) 1 else 0 })
        if (cuvee != null) return cuvee
        if (appellation == null) return null
        return candidats.firstOrNull { it.motsCuvee.isEmpty() && it.couleur == appellation.couleur && correspond(it, appellation) }
    }

    /**
     * L'appellation du domaine [nom] quand l'étiquette [texteNormalise] ne la donne pas : celle qui a fait son nom
     * ([Producteurs.appellations]), sinon la seule ou presque de ses vins de la base. Null s'il en fait plusieurs, ou si le
     * nom n'est pas sûr : on ne devine pas.
     */
    fun appellationDuDomaine(nom: String, texteNormalise: String): Appellation? {
        val lu = Domaines.mots(nom).all { " $it " in texteNormalise }
        val vraiNom = Texte.normaliser(nom).substringBefore(' ').takeIf { it in setOf("CHATEAU", "DOMAINE", "CLOS", "MAS") }
        // « La Perrière » n'est pas Château Ferrière : un nom mal lu demande au moins le mot « Château ».
        if (!lu && (vraiNom == null || " $vraiNom " !in texteNormalise)) return null
        val siens = vins.filter { it.domaine == nom && !it.nePasDeduire }
        val emblematique = Producteurs.appellations[nom]
        val trouvee = emblematique ?: run {
            // « La Perle », « Horizon » : trop courants. Hors des domaines les plus connus, il faut un vrai nom, lu sans faute.
            if (nom !in Producteurs.connus && (vraiNom == null || !lu)) return null
            val parNom = siens.groupBy { v -> if (v.appellationSupposee) null else appellationDe(v)?.nom }
            val (ap, vinsDuNom) = parNom.maxByOrNull { it.value.size } ?: return null
            // Le vin qui porte le seul nom du domaine doit en être, comme au moins les trois quarts des autres.
            if (ap == null || vinsDuNom.size * 4 < siens.size * 3 || siens.any { it.motsCuvee.isEmpty() && it !in vinsDuNom }) return null
            ap
        }
        val parDefaut = Reconnaissance.choisirCouleur(BaseAppellations.toutes.first { it.nom == trouvee }, texteNormalise)
        if (Reconnaissance.couleurLue(texteNormalise) != null) return parDefaut
        // Couleur non lue : celle de la plupart de ses vins dans cette appellation, sinon la plus courante pour elle.
        val couleurs = siens.filter { appellationDe(it)?.nom == trouvee }.groupBy { it.couleur }
        val (couleur, vinsDeCetteCouleur) = couleurs.maxByOrNull { it.value.size } ?: return parDefaut
        if (vinsDeCetteCouleur.size * 3 < couleurs.values.sumOf { it.size } * 2) return parDefaut
        return BaseAppellations.toutes.firstOrNull { it.nom == trouvee && it.couleur == couleur } ?: parDefaut
    }

    /** Un mot est-il lu dans [texte] (entouré d'espaces), à une lettre près s'il est assez long ? */
    private fun lecteur(texte: String): (String) -> Boolean {
        val mots = texte.trim().split(' ').filter { it.isNotEmpty() }
        return { m -> " $m " in texte ||
            (m.length >= 6 && mots.any { kotlin.math.abs(it.length - m.length) <= 1 && Texte.distance(m, it, 1) <= 1 }) }
    }

    /** Une cuvée d'une autre appellation que celle lue n'est pas la bonne (sauf si l'une des deux est inconnue). */
    private fun compatible(vin: VinConnu, ap: Appellation?): Boolean {
        if (ap == null || vin.appellationSupposee) return true
        val siennes = appellationsDe(vin)
        return siennes.isEmpty() || siennes.any { it.nom == ap.nom || it.region == ap.region && (it.nom in ap.nom || ap.nom in it.nom) }
    }

    /** Le vin dont la cuvée, au nom assez long, est lue en entier et n'existe que dans un seul domaine. */
    internal fun parCuvee(texteNormalise: String, appellation: Appellation?): VinConnu? {
        val lu = lecteur(" " + texteNormalise.trim() + " ")
        val trouves = vins.filter { v -> (!v.nePasDeduire || v.assemblage) && v.motsCuvee.size >= 2 && v.motsCuvee.sumOf { it.length } >= 12 &&
            v.motsCuvee.none(Reconnaissance::motDEtiquette) && v.motsCuvee.all(lu) && compatible(v, appellation) }
        return trouves.firstOrNull()?.takeIf { v -> trouves.all { it.domaine == v.domaine } }
    }

    internal fun faitUn(domaine: String, ap: Appellation) = vins.any { it.domaine == domaine && correspond(it, ap) }

    private fun correspond(vin: VinConnu, ap: Appellation) = appellationsDe(vin).any { it.nom == ap.nom }

    /** L'appellation de la base de l'appli qui correspond à celle du vin, dans sa couleur. */
    fun appellationDe(vin: VinConnu): Appellation? =
        appellationsDe(vin).firstOrNull { vin.couleur == null || it.couleur == vin.couleur }

    /** Fiches de l'appli par nom et autres noms normalisés. */
    private val fichesParNom: Map<String, List<Appellation>> by lazy {
        val index = HashMap<String, MutableList<Appellation>>()
        BaseAppellations.toutes.filter { it.pays == "France" }.forEach { ap ->
            (listOf(ap.nom) + ap.alias).map(Texte::normaliser).distinct().forEach { index.getOrPut(it) { mutableListOf() } += ap }
        }
        index
    }

    /**
     * Les fiches (toutes couleurs) de l'appellation du vin. X-Wines ajoute souvent un climat ou un village :
     * « Chablis 1er Cru 'Montmains' », « Saint-Chinian Roquebrun ». On cherche donc le nom complet, puis on retire
     * les derniers mots un à un, jusqu'à la fiche la plus précise.
     */
    private fun appellationsDe(vin: VinConnu): List<Appellation> {
        if (vin.appellationNormalisee in regionsVagues) return emptyList()
        autresNoms[vin.appellationNormalisee to vin.couleur]?.let { return fichesParNom[it].orEmpty() }
        val avantClimat = Texte.normaliser(vin.appellation.replace(climat, " "))
        for (nom in listOf(vin.appellationNormalisee, avantClimat).distinct()) {
            var n = nom
            while (n.isNotEmpty()) {
                val fiches = fichesParNom[n]
                // Un nom raccourci doit exister dans la couleur du vin.
                if (fiches != null && (n == nom || fiches.any { vin.couleur == null || it.couleur == vin.couleur })) return fiches
                n = n.substringBeforeLast(' ', "")
            }
        }
        return emptyList()
    }

    private val climat = "'[^']*'?|\"[^\"]*\"?".toRegex()

    /** Grandes régions de X-Wines qui ne disent rien de l'appellation (souvent des IGP). */
    private val regionsVagues = setOf("LANGUEDOC ROUSSILLON")

    /** Noms de X-Wines qui désignent, selon la couleur, une appellation d'un autre nom. */
    private val autresNoms = mapOf(
        ("ALSACE" to Couleur.ROUGE) to "PINOT NOIR D ALSACE",
        ("ALSACE" to Couleur.LIQUOREUX) to "VENDANGES TARDIVES",
        ("ALSACE" to Couleur.EFFERVESCENT) to "CREMANT D ALSACE",
        ("BOURGOGNE" to Couleur.EFFERVESCENT) to "CREMANT DE BOURGOGNE",
        ("BORDEAUX" to Couleur.EFFERVESCENT) to "CREMANT DE BORDEAUX",
        ("JURA" to Couleur.EFFERVESCENT) to "CREMANT DU JURA",
        ("COTES DU JURA" to Couleur.EFFERVESCENT) to "CREMANT DU JURA",
        ("COTES DU JURA" to Couleur.LIQUOREUX) to "VIN DE PAILLE DU JURA",
        ("ANJOU" to Couleur.ROSE) to "ROSE D ANJOU",
        ("PREMIERES COTES DE BLAYE" to Couleur.ROUGE) to "BLAYE COTES DE BORDEAUX",
        ("PREMIERES COTES DE BLAYE" to Couleur.BLANC) to "BLAYE COTES DE BORDEAUX",
        ("PREMIERES COTES DE BORDEAUX" to Couleur.ROUGE) to "CADILLAC COTES DE BORDEAUX",
        ("MONTPEYROUX" to Couleur.ROUGE) to "LANGUEDOC",
    )

    /**
     * Cépages du vin à reporter dans la fiche, seulement s'ils sont plausibles pour l'appellation
     * (les données de X-Wines sont parfois approximatives : un seul cépage pour un assemblage bordelais…).
     */
    fun cepagesPourFiche(vin: VinConnu, appellation: Appellation?): String? {
        if (vin.cepages.isEmpty()) return null
        val liste = vin.cepages.joinToString(", ")
        if (appellation == null) return null
        if (vin.cepagesSurs) return liste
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

/**
 * Nom à garder quand on relance l'identification d'une fiche nommée [actuel], dont l'étiquette avait donné [ancienTexte].
 * Un nom corrigé à la main ne cède la place qu'à un domaine reconnu, jamais à une lecture brute (« Buis-Flrd »).
 */
fun Identification.nomApresRelecture(actuel: String, ancienTexte: String, connus: List<String> = Producteurs.connus): String {
    if (producteur.isBlank()) return actuel
    val lu = " " + Texte.normaliser(ancienTexte) + " "
    val saisi = Domaines.mots(actuel).any { " $it " !in lu }
    return if (saisi && producteur !in connus && producteur !in VinsConnus.nomsDesDomaines) actuel else nomAvecCuvee()
}

/** Cépages de la cuvée reconnue, s'ils sont plausibles pour l'appellation (sinon vide). */
fun Identification.cepagesReconnus(): String = vin?.let { VinsConnus.cepagesPourFiche(it, appellation) }.orEmpty()

/**
 * Degré lu sur l'étiquette, sinon celui de la cuvée reconnue, précédé de « env. » :
 * la base n'en donne qu'un pour tous les millésimes, alors qu'il change d'une année à l'autre.
 */
fun Identification.degreOuBase(): String = degre ?: vin?.degre?.takeIf { it.isNotBlank() }?.let { "env. $it %" }.orEmpty()

/** Ce que l'appli a rempli sans l'avoir lu sur la bouteille (vide : rien de tel). */
data class AVerifier(
    val couleur: Couleur? = null, val degre: String = "", val cepages: String = "",
    /** Appellation reprise du vin connu, faute d'avoir pu la lire. */
    val appellation: Appellation? = null, val appellationSupposee: Boolean = false,
) {
    /** La phrase à afficher tant que ces valeurs sont encore celles de la fiche ; null s'il n'y a rien à vérifier. */
    fun phrase(couleurActuelle: Couleur?, degreActuel: String, cepagesActuels: String, appellationActuelle: Appellation? = null): String? {
        val couleurSupposee = couleur != null && couleur == couleurActuelle
        val repris = listOfNotNull(
            "les cépages".takeIf { cepages.isNotBlank() && cepages == cepagesActuels },
            "le degré".takeIf { degre.isNotBlank() && degre == degreActuel },
        )
        val phrases = listOfNotNull(
            appellation?.takeIf { it.id == appellationActuelle?.id }?.let {
                if (appellationSupposee) "je n'ai pas lu l'appellation, j'ai supposé ${it.nom} d'après la région du domaine"
                else "je n'ai pas lu l'appellation, ${it.nom} vient de ma base"
            },
            "la couleur n'est pas écrite sur l'étiquette, j'ai supposé ${couleur?.libelle?.lowercase()}".takeIf { couleurSupposee },
            repris.takeIf { it.isNotEmpty() }?.let {
                "${it.joinToString(" et ")} ${if (it.size > 1 || cepagesSeuls(it)) "viennent" else "vient"} de ma base, pas de l'étiquette"
            },
        )
        return if (phrases.isEmpty()) null else "À vérifier : ${phrases.joinToString(" ; ")}."
    }

    private fun cepagesSeuls(repris: List<String>) = repris.singleOrNull() == "les cépages"
}

fun Identification.aVerifier() = AVerifier(
    couleur = appellation?.couleur?.takeIf { couleurSupposee },
    degre = if (degre == null) degreOuBase() else "",
    cepages = cepagesReconnus(),
    appellation = appellation.takeIf { appellationDeduite },
    appellationSupposee = vin?.appellationSupposee == true,
)
