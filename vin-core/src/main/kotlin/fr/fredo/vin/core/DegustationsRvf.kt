package fr.fredo.vin.core

/**
 * Cuvées dégustées par La Revue du vin de France : n° 705 (vieux vins doux naturels et rancios secs du Roussillon, blancs secs
 * des crus classés de 1855) et n° 706 (rieslings des Grands crus d'Alsace, Châteauneuf-du-Pape ; voir [DegustationsRvf706]),
 * n° 704 (Côte chalonnaise ; voir [DegustationsRvf704]), n° 703 (alsaces de plusieurs cépages ; voir [DegustationsRvf703]). Les grands bordeaux des n° 653 et 703 sont dans [GrandsBordeaux].
 * On n'en reprend que des faits (cuvée, cépages, millésimes goûtés, plat conseillé, aptitude à la garde), dits avec nos mots :
 * ni les commentaires de dégustation, ni les notes, ni les prix.
 */
object DegustationsRvf {
    const val N653 = "La Revue du vin de France n° 653 (septembre 2021)"
    const val N703 = "La Revue du vin de France n° 703 (septembre 2026)"
    const val N704 = "La Revue du vin de France n° 704 (octobre 2026)"
    const val N705 = "La Revue du vin de France n° 705 (novembre 2026)"
    const val N706 = "La Revue du vin de France n° 706 (décembre 2026 / janvier 2027)"

    class Degustation(
        val domaine: String, val cuvee: String, val couleur: Couleur, val appellation: String,
        /** Millésimes goûtés, du plus récent au plus ancien ; vide pour un vin sans année. */
        val millesimes: List<Int>,
        val cepages: List<String>,
        /** Plats conseillés, avec le millésime auquel le conseil s'applique s'il y en a un. */
        val accords: List<Pair<Int?, String>>,
        val garde: String,
        val source: String = N705,
        /** Grand cru d'Alsace dont vient le vin. */
        val cru: String = "",
        /** Conseils de garde qui ne valent que pour un millésime goûté. */
        val gardeParMillesime: Map<Int, String> = emptyMap(),
        val type: TypeAlsace? = null,
        /** Vieillit mieux que son appellation (un simple alsace, un bouzeron). */
        val deGarde: Boolean = false,
    ) {
        /** Vin d'Alsace de plusieurs cépages (n° 703). */
        internal val assemblage get() = source == N703
        /** Vin de la Côte chalonnaise (n° 704) : sa cuvée est souvent un climat, partagé par plusieurs domaines. */
        internal val climat get() = source == N704
        /** « Tradition » est le nom que la revue donne à la cuvée principale ; il est rarement sur l'étiquette. */
        internal val principale get() = cuvee.isEmpty() || cuvee == "Tradition"
        internal val vin = VinConnu(domaine, listOf(if (cru.isEmpty()) "" else if (assemblage) "Grand Cru $cru" else "Riesling Grand Cru $cru", cuvee.takeUnless { principale }.orEmpty())
            .filter { it.isNotEmpty() }.joinToString(" "), couleur, appellation, cepages, degre = "", cepagesSurs = true,
            assemblage = assemblage, nePasDeduire = assemblage || climat || cru.isNotEmpty())
        /** « Pinot », « Blanc » : un nom trop courant pour reconnaître la cuvée au scan. */
        internal val nomCourant get() = !principale && (vin.motsCuvee.isEmpty() || cuvee == "Pinot" || cuvee.startsWith("Assemblage"))
        /** Mots de la cuvée, sans l'article. Une cuvée d'une ou deux lettres (« K », « HW ») se cherche telle quelle. */
        internal val motsCuvee: List<String> = if (principale) emptyList() else
            VinConnu(domaine, cuvee, couleur, "", emptyList(), "").motsCuvee.filter { it != "LES" }.ifEmpty { listOf(Texte.normaliser(cuvee)) }
    }

    /** Les climats s'écrivent de plusieurs façons : Velley, Velleys, Veleys ou Vellées ; Champs Martin ou Martins. */
    private fun ecritureDeClimat(texteNormalise: String) = texteNormalise.replace(VELLEYS, "VELLEY").replace(PLURIEL, "")
    private val VELLEYS = "\\bVELL?E(YS?|ES?)\\b".toRegex()
    private val PLURIEL = "S\\b".toRegex()

    /** Le style d'un alsace de plusieurs cépages, quand la revue le donne. */
    enum class TypeAlsace(val code: String, val phrase: String, val style: Style) {
        SEC("S", "Vin sec.", Styles.BLANC_ALSACE_SEC),
        LEGEREMENT_DOUX("R", "Garde quelques sucres.", Styles.BLANC_AROMATIQUE),
        DEMI_SEC("D", "Vin demi-sec.", Styles.BLANC_AROMATIQUE),
        MOELLEUX("M", "Vin moelleux.", Styles.BLANC_AROMATIQUE),
        MACERATION("O", "Vin de macération (« vin orange »).", Styles.BLANC_MACERATION),
    }

    /** Ce que la revue dit de la bouteille : lignes prêtes à afficher. */
    data class Conseils(val accords: List<String>, val garde: String?, val source: String,
        /** Ce dont parle [garde] : la cuvée, ou tout le millésime quand la revue ne dit rien de la garde du vin lui-même. */
        val sujet: String = "Cette cuvée")

    // domaine | cuvée | couleur | appellation | millésimes goûtés | cépages | accords (« année: plat » ; séparés par « ; ») | garde
    private const val DONNEES = """
Domaine Lafage||L|Maury tuilé|1974||1974: Lièvre à la royale|
Domaine Pouderoux|Hors d'Âge|L|Maury tuilé||| Canard laqué|
Les Vignerons de Maury|Vieille Réserve|L|Maury tuilé|1986||1986: Pithiviers de viande, jus corsé|
Les Vignerons de Maury||L|Maury ambré|2016|||
Clos des Vins d'Amour|Alcôve|L|Maury grenat|2015,2014,2013,2006||2015: Agneau de sept heures, confit de pruneaux; 2014: Viande grillée, confit de tomate; 2013: Cuisine relevée du Sichuan; 2006: Rôti de porc aux pruneaux|
Domaine des Soulanes|Hors d'Âge|L|Maury tuilé|||Sauté de veau aux olives|
Mas Amiel||L|Maury tuilé|1988||1988: Opéra (gâteau au chocolat et au café)|
Mas de Lavail|Hors d'Âge|L|Maury ambré|1999||1999: Agneau aux cinq épices|
Domaine de Rancy||L|Rivesaltes ambré|1976|Macabeu|1976: Foie gras, confit d'échalotes au vinaigre|
Parcé Frères||L|Rivesaltes tuilé|1982||1982: Foie gras, chutney de mangue|
Dom Brial||L|Rivesaltes ambré|1983,1969||1983: Orangettes; 1969: Anchois à l'apéritif, puis lièvre à la royale, fromage ou dessert|
Dom Brial|Grande Réserve|L|Rivesaltes ambré|1959|||
Dom Brial|Château Les Pins|L|Rivesaltes ambré|2016||2016: Pithiviers salé, financiers ou tiramisu|
Dom Brial|Hors d'Âge 10 ans|L|Rivesaltes|||Gambas flambées au whisky|
Domaine des Schistes|Hors d'Âge Solera|L|Rivesaltes ambré||Grenache blanc, Grenache gris, Macabeu||
Domaine la Casenove||L|Rivesaltes tuilé|1995|Grenache|1995: Porc à la catalane|
Domaine Vaquer|Hors d'Âge Solera|L|Rivesaltes ambré||Macabeu, Grenache blanc, Grenache gris|Poulet aux épices et citrons confits|
Cazes||L|Rivesaltes ambré|2017,1990||2017: Salade d'oranges à la cannelle; 1990: Porc aux épices|
Cazes||L|Rivesaltes tuilé|2013||2013: Saltimbocca de veau|
Cazes|Cuvée Aimé Cazes|L|Rivesaltes ambré|1980|Grenache blanc, Grenache|1980: Foie gras|
Domaine des Chênes||L|Rivesaltes tuilé|2014||Apéritif|
Château de l'Ou||L|Rivesaltes ambré|2008||2008: Cuisine indienne|
Mas Baux|Grains de Beauté|L|Rivesaltes tuilé|1999||1999: Tajine de poulet au citron confit ou canard à l'orange|
Domaine Boucabeille||L|Rivesaltes ambré|2012,1999||2012: Cake aux fruits confits|
Mas Crémat|Hors d'Âge|L|Rivesaltes ambré|||Foie gras et pain d'épices|
Château Cap de Fouste|Hors d'Âge 15 ans|L|Rivesaltes tuilé||||
Domaine Deprade Jorda||L|Rivesaltes tuilé|2015||2015: Tarte Tatin ou tarte aux abricots|
Domaine Odyssée|Les Larmes du Soleil|L|Rivesaltes ambré|||Tajine aux abricots|Encore jeune : peut attendre.
Dom Brial|Château Les Pins|L|Muscat de Rivesaltes|1993|||A très bien vieilli.
Domaine des Schistes|Joia|L|Muscat de Rivesaltes|2015||2015: Homard rôti, beurre au basilic|
Domaine des Schistes||L|Muscat de Rivesaltes|2011||2011: Lotte à l'armoricaine|A très bien vieilli.
Cazes||L|Muscat de Rivesaltes|2001,2000||2001: Gratin de légumes à la crème de gorgonzola; 2000: Tajine de poulet au citron confit|
Cazes|Collection|L|Muscat de Rivesaltes|2007||2007: Taboulé aux agrumes et à la menthe|
Cave L'Étoile|Cuvée du Centenaire|L|Banyuls Grand Cru|2000||2000: Civet de lièvre|
Cave L'Étoile|Cuvée Réservée|L|Banyuls Grand Cru|1999||1999: Fin de repas, avec un cigare|
Cave L'Étoile|Cuvée Sisyphe|L|Banyuls Grand Cru|1999||1999: Volaille à la crème|
Cave L'Étoile|Macéré tuilé|L|Banyuls Grand Cru|2015||2015: Gibier ou daube de sanglier|
Cave L'Étoile|Destavel|L|Banyuls Grand Cru|2001|||
Domaine de la Rectorie|L'Oublée|L|Banyuls|||Risotto à l'encre de seiche|
Domaine La Tour Vieille|Vin de Méditation|L|Banyuls|||Riz noir aux langoustes|
Domaine du Traginer|Hors d'Âge|L|Banyuls|1996||1996: Seul, ou tartare de veau aux pickles de fruits rouges|
Domaine du Traginer||L|Banyuls Grand Cru|2016||2016: Porc laqué|
Terres des Templiers|Carat|L|Banyuls Grand Cru|2011||2011: Magret de canard aux figues|
Terres des Templiers|Président Henry Vidal|L|Banyuls Grand Cru|2008||2008: Porc au caramel|
Terres des Templiers|Soliste|L|Banyuls Grand Cru|2008||2008: Dessert aux agrumes|
Domaine Vial Magnères||L|Banyuls ambré|1990||1990: Magret de canard aux cerises|
Domaine Augustin Parcé|Rancio Céleste|L|Banyuls|||Carré de cochon braisé, marinade thaïe|
Cellier Dominicain|Camille Descossy|L|Banyuls Grand Cru|2011||2011: Fourme d'Ambert|
Domaine de Rancy||B|Rancio sec|2011,1977|Macabeu|2011: Vitello tonnato; 1977: Seul, pour lui-même|
Domaine des Demoiselles|Hama|B|Rancio sec|||Anchois confits|
Cave L'Étoile|Al Padri|B|Rancio sec|||Boudin aux pommes|
Les Vignerons de Maury||B|Rancio sec|||Pan con tomate et anchois|
Gilles Troullier||B|Rancio sec|||Jambon espagnol|
Domaine des Schistes|Algo|B|Rancio sec|||Fricassée de volaille Gaston Gérard|
Domaine Vaquer|L'Étourdie|B|Rancio sec||||
Château Haut-Brion||B|Pessac-Léognan|2024,2017|Sémillon, Sauvignon blanc, Sauvignon gris|2017: Cuisine bourgeoise|Grande garde ; le 2017 est déjà parfait.
Château Margaux|Pavillon Blanc du Château|B|Bordeaux|2024,2017,1997|Sauvignon blanc||Au moins vingt ans.
Château d'Yquem||B|Bordeaux|2024,2022,2016,2000,1985|Sémillon, Sauvignon blanc||Vieillit très bien, jusqu'à quarante ans pour le 1985.
Château Cantenac Brown|Alto|B|Bordeaux|2025,2021|Sauvignon blanc, Sémillon|Apéritif|À boire dans les cinq ans.
Château Coutet|Opalie|B|Bordeaux|2025|Sémillon, Sauvignon blanc||Devrait très bien évoluer.
Château Doisy-Daëne||B|Bordeaux|2024,2019|Sauvignon blanc||À attendre deux ou trois ans ; excellente garde.
Cos d'Estournel||B|Bordeaux|2023,2020|Sauvignon blanc, Sémillon||Bon potentiel de garde.
Château Guiraud|Le G|B|Bordeaux|2025,2024|Sémillon, Sauvignon blanc|Apéritif ou repas|À boire jeune, ou à garder quelques années.
Château Guiraud|Grand Vin Blanc Sec|B|Bordeaux|2024|Sémillon, Sauvignon blanc||À garder quelques années.
Château Lafaurie-Peyraguey||B|Bordeaux|2025,2014|Sauvignon blanc, Sémillon||
Château Lagrange|Les Arums|B|Bordeaux|2024|Sauvignon blanc, Sauvignon gris, Sémillon||Vite prêt à boire.
Château Lamothe Guignard|Clos du Hez|B|Bordeaux|2023|Sémillon, Muscadelle, Sauvignon blanc|Apéritif|À boire jeune.
Château Lynch-Bages||B|Bordeaux|2025,2024|Sauvignon blanc, Sauvignon gris, Muscadelle, Sémillon||A du potentiel.
Château La Tour Blanche|Les Jardins|B|Bordeaux|2025|Sauvignon blanc|Apéritif|À boire jeune, dès la mise en bouteille.
Château La Tour Blanche|Léonie|B|Bordeaux|2024|Sémillon, Sauvignon blanc||Fait pour la garde ; à aérer longuement s'il est jeune.
Château Mouton Rothschild|Aile d'Argent|B|Bordeaux|2024,2021,2013|Sauvignon blanc, Sauvignon gris, Sémillon||Les derniers millésimes sont faits pour une plus longue garde.
Château Prieuré-Lichine||B|Bordeaux|2025,2024|Sauvignon blanc, Sémillon|Apéritif|Vite prêt ; peut attendre quelques années.
Château Rieussec|R de Rieussec|B|Bordeaux|2025,2021|Sauvignon blanc, Sémillon||Le 2025 a un bel avenir.
Château Sigalas Rabaud|La Sémillante|B|Bordeaux|2025,2018|Sémillon||Bon jeune ; se garde quelques années.
Château Sigalas Rabaud|Sémillon|B|Bordeaux|2022|Sémillon||Grand potentiel de garde.
Château Suduiraut|Lions de Suduiraut|B|Bordeaux|2025,2024|Sémillon, Sauvignon blanc, Sauvignon gris|Apéritif|À boire jeune, inutile de le garder.
Château Suduiraut|Vieilles Vignes|B|Bordeaux|2025,2020|Sémillon, Sauvignon blanc||Ne craint pas la garde.
Château Suduiraut|Pur Sémillon|B|Bordeaux|2025,2020|Sémillon||Vin de garde.
Château Talbot|Caillou Blanc|B|Bordeaux|2024,2020|Sauvignon blanc, Sémillon||Potentiel de garde étonnant.
Château d'Arche||B|Bordeaux|2025|Sémillon, Sauvignon blanc||Peut se garder.
Château Brane-Cantenac||B|Médoc blanc|2025,2020|Sauvignon blanc, Sémillon||Évolue bien : le 2020 est encore vif.
Château Climens|Asphodèle|B|Bordeaux|2019|Sémillon||Garde moyenne.
Château Climens|Fenouil & Camomille|B|Bordeaux|2024|Sémillon||Déjà bon ; à suivre quelques années.
Château Climens|Lilium|B|Bordeaux|2025|Sémillon||Fait pour la garde.
Château Climens|Petite Lily|B|Bordeaux|2025|||
Château Doisy-Daëne|Sémillon sur Calcaire|B|Bordeaux|2024|Sémillon||Fait pour la garde.
Château Doisy-Vedrines|Chevalier de Védrines|B|Bordeaux|2024|Sémillon, Sauvignon blanc|Apéritif|À boire jeune.
Château Duhart-Milon||B|Bordeaux|2024|Sémillon, Sauvignon blanc, Sauvignon gris||Très beau potentiel.
Château La Lagune||B|Médoc blanc|2025|Sauvignon blanc, Sémillon||À suivre sur quelques années.
Château Nairac|Metamorphosis|B|Bordeaux|2025|Sauvignon blanc, Sémillon||À attendre un peu, le temps que le bois se fonde.
Château Pichon Baron|Les Griffons|B|Médoc blanc|2025,2023|Sémillon||À attendre un peu.
Château de Rayne Vigneau||B|Bordeaux|2025,2015|Sauvignon blanc||À boire assez vite ; peut attendre quelques années.
Château Durfort-Vivens|Blanc de Noir|B|Atlantique|2025|Cabernet franc, Muscadelle||Sans doute apte à la garde.
Château d'Issan||B|Vin de France|2025|Roussanne, Viognier, Marsanne, Vermentino||Devrait bien évoluer.
Château Kirwan||B|Vin de France|2024|Chardonnay||
Château Marquis d'Alesme|Saam Long|B|Vin de France|2023|Chardonnay, Petit manseng, Albariño||
Château Palmer||B|Vin de France|2024|Muscadelle, Sauvignon gris, Lauzet||
Château du Tertre||B|Atlantique|2025,2014|Chardonnay, Sauvignon blanc, Gros manseng, Viognier||Excellent jeune ; se garde quelques années.
"""

    private fun numero705() =
        DONNEES.trim().lines().map { l ->
            val c = l.split('|').map { it.trim() }
            require(c.size == 8) { l }
            Degustation(c[0], c[1], if (c[2] == "L") Couleur.LIQUOREUX else Couleur.BLANC, c[3],
                c[4].split(',').mapNotNull { it.trim().toIntOrNull() },
                c[5].split(',').map { it.trim() }.filter { it.isNotEmpty() },
                c[6].split(';').map { it.trim() }.filter { it.isNotEmpty() }.map { a ->
                    val annee = a.take(4).toIntOrNull()?.takeIf { a.getOrNull(4) == ':' }
                    annee to if (annee == null) a else a.drop(5).trim()
                },
                c[7])
        }

    private fun cepages(s: String) = s.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    private fun rieslings() = DegustationsRvf706.RIESLINGS.trim().lines().map { l ->
        val c = l.split('|').map { it.trim() }
        require(c.size == 5) { l }
        val (parAnnee, general) = c[4].split(';').map { it.trim() }.filter { it.isNotEmpty() }.partition { it.getOrNull(4) == ':' }
        Degustation(c[1], c[2], Couleur.BLANC, "Alsace Grand Cru Riesling", c[3].split(',').map { it.toInt() }, listOf("Riesling"),
            emptyList(), general.joinToString(" "), N706, cru = c[0],
            gardeParMillesime = parAnnee.associate { it.take(4).toInt() to it.drop(5).trim() })
    }

    private fun assemblages() = DegustationsRvf703.DONNEES.trim().lines().map { l ->
        val c = l.split('|').map { it.trim() }
        require(c.size == 8) { l }
        val cru = c[2].takeIf { it.length > 1 }.orEmpty()
        val conseil = c[7].removePrefix("+")
        val annee = conseil.take(4).toIntOrNull()?.takeIf { conseil.getOrNull(4) == ':' }
        Degustation(c[0], c[1], Couleur.BLANC, if (cru.isNotEmpty()) "Alsace Grand Cru" else if (c[2] == "V") "Vin de France" else "Alsace",
            c[3].split(',').mapNotNull { it.toIntOrNull() }, cepages(c[4]), c[6].ifEmpty { null }?.let { listOf(null to it) }.orEmpty(),
            if (annee == null) conseil else "", N703, cru,
            if (annee == null) emptyMap() else mapOf(annee to conseil.drop(5).trim()),
            TypeAlsace.entries.firstOrNull { it.code == c[5] }, deGarde = c[7].startsWith("+"))
    }

    private fun coteChalonnaise(): List<Degustation> {
        var appellation = ""
        return DegustationsRvf704.DONNEES.trim().lines().mapNotNull { l ->
            val c = l.split('|').map { it.trim() }
            if (c.size == 1) { appellation = l.trim(); return@mapNotNull null }
            require(c.size == 5) { l }
            val cepages = when (appellation) { "Bouzeron", "Bourgogne Aligoté" -> listOf("Aligoté"); "Montagny" -> listOf("Chardonnay"); else -> emptyList() }
            Degustation(c[1], c[2], if (c[0] == "R") Couleur.ROUGE else Couleur.BLANC, appellation, listOf(c[3].toInt()), cepages, emptyList(), "", N704,
                gardeParMillesime = if (c[4].isEmpty()) emptyMap() else mapOf(c[3].toInt() to c[4].removePrefix("+")), deGarde = c[4].startsWith("+"))
        }
    }

    /** [conseil] : ce que la revue dit du millésime entier, quand elle ne dit rien du vin lui-même. */
    private fun chateauneuf(donnees: String, couleur: Couleur, millesime: Int, conseil: String) = donnees.trim().lines().map { l ->
        val c = l.split('|').map { it.trim() }
        require(c.size == 4) { l }
        Degustation(c[0], c[1], couleur, "Châteauneuf-du-Pape", listOf(millesime), cepages(c[2]), emptyList(), "", N706,
            gardeParMillesime = mapOf(millesime to c[3].ifEmpty { conseil }))
    }

    val toutes: List<Degustation> by lazy {
        numero705() + rieslings() + assemblages() + coteChalonnaise() +
            chateauneuf(DegustationsRvf706.CHATEAUNEUF_ROUGES_2024, Couleur.ROUGE, 2024, "Les rouges de 2024 gagnent à attendre une bonne année en bouteille.") +
            chateauneuf(DegustationsRvf706.CHATEAUNEUF_BLANCS_2025, Couleur.BLANC, 2025, "Les blancs de 2025 se boivent dès maintenant ou se gardent.") +
            chateauneuf(DegustationsRvf706.CHATEAUNEUF_BLANCS_2024, Couleur.BLANC, 2024, "Les blancs de 2024 ont un bel avenir.")
    }

    /** « Rivesaltes » vaut pour « Rivesaltes ambré » ; un médoc blanc d'avant 2025 est un bordeaux blanc. */
    private fun appellationVoisine(a: String, ap: Appellation) =
        a == ap.nom || a.startsWith(ap.nom + " ") || ap.nom.startsWith("$a ") || (a == "Médoc blanc" && ap.nom == "Bordeaux")

    /** Un assemblage a pu être rangé sous le cépage lu en premier (« Riesling d'Alsace ») : sa cuvée suffit à le reconnaître. */
    private fun appellationPossible(d: Degustation, ap: Appellation, b: BouteilleCave) = when {
        // Le bourgogne d'un domaine n'est pas son aligoté ; mais un « Côte chalonnaise » a pu être rangé en simple bourgogne.
        d.climat -> d.appellation == ap.nom || (d.appellation == "Bourgogne Côte Chalonnaise" && ap.nom == "Bourgogne")
        !d.assemblage -> appellationVoisine(d.appellation, ap)
        d.cru.isNotEmpty() -> ap.nom.startsWith("Alsace Grand Cru") && (d.cuvee.isNotEmpty() || !monocepage(b))
        d.appellation == "Alsace" -> ap.region == "Alsace" && !ap.nom.startsWith("Alsace Grand Cru")
        else -> d.appellation == ap.nom
    }

    /** La fiche ou l'étiquette ne nomme qu'un cépage : ce n'est pas l'assemblage du domaine. */
    private fun monocepage(b: BouteilleCave): Boolean {
        val texte = " " + Texte.normaliser(b.producteur + " " + b.texteLu) + " "
        return b.appellation?.nom == "Alsace Grand Cru Riesling" ||
            listOf("RIESLING", "GEWURZTRAMINER", "PINOT GRIS", "MUSCAT", "SYLVANER").count { " $it " in texte } == 1
    }

    /**
     * Parmi des domaines dont les noms s'emboîtent (« Clos des Papes », « Clos de l'Oratoire des Papes »), celui de la bouteille :
     * le nom le plus long qu'elle porte en entier. Un nom incomplet (« Mann ») n'est retenu que s'il ne désigne qu'un domaine.
     */
    private fun duMemeDomaine(candidates: List<Degustation>, producteur: String): List<Degustation> {
        val mots = Domaines.mots(producteur)
        val parDomaine = candidates.filter { Domaines.memeDomaine(it.domaine, producteur) || Domaines.mots(it.domaine) == mots }.groupBy { Domaines.mots(it.domaine) }
        val entiers = parDomaine.filterKeys { mots.containsAll(it) }
        if (entiers.isEmpty()) return parDomaine.values.singleOrNull().orEmpty()
        val taille = entiers.keys.maxOf { it.size }
        return entiers.filterKeys { it.size == taille }.values.singleOrNull().orEmpty()
    }

    /** La fiche nomme-t-elle, après le tiret, une cuvée que la revue n'a pas goûtée ? */
    private fun autreCuvee(b: BouteilleCave, d: Degustation): Boolean {
        val cuvee = b.producteur.substringAfter(" – ", "")
        if (cuvee.isEmpty()) return false
        val connus = (Texte.normaliser(d.domaine + " " + d.appellation + " " + d.cru) + " " + SANS_CUVEE).split(' ').toSet()
        return VinConnu("", cuvee, null, "", emptyList(), "").motsCuvee.any { it !in connus }
    }
    private val PINOTS = " PINOTS? (GRIS|NOIR|BLANC) ".toRegex()
    private const val SANS_CUVEE = "TRADITION RIESLING ALSACE THANN LES"

    /** Les dégustations qui concernent ce vin : sa cuvée si elle est nommée, sinon le vin du domaine sans nom de cuvée. */
    fun pour(b: BouteilleCave): List<Degustation> {
        val ap = b.appellation ?: return emptyList()
        val cruLu = GrandsCrusAlsace.de(b)?.nom
        val cru = cruLu.takeIf { GrandsCrusAlsace.estRiesling(b) }
        val possibles = toutes.filter {
            it.couleur == b.couleur && appellationPossible(it, ap, b) &&
                (it.cru.isEmpty() || it.cru == if (it.assemblage) cruLu else cru)
        }
        // Le domaine d'abord : « Domaine de la Folie – Clos Saint-Jacques » n'est pas du Domaine Saint-Jacques.
        val duDomaine = duMemeDomaine(possibles, b.producteur.substringBefore(" – ")).ifEmpty { duMemeDomaine(possibles, b.producteur) }
        if (duDomaine.isEmpty()) return emptyList()
        val nom = " " + Texte.normaliser(b.producteur + " " + b.texteLu) + " "
        // « Pinot » d'Ostertag n'est pas son « Pinot Gris ».
        val sansCepage = nom.replace(PINOTS, " ")
        val climats = ecritureDeClimat(nom)
        val nommees = duDomaine.filter { d ->
            if (d.climat) d.motsCuvee.isNotEmpty() && d.motsCuvee.all { " ${ecritureDeClimat(it)} " in climats }
            else d.motsCuvee.isNotEmpty() && d.motsCuvee.all { " $it " in if (d.cuvee in setOf("Pinot", "Blanc")) sansCepage else nom }
        }
        // La cuvée au nom le plus précis : « La Sémillante » plutôt que « Sémillon ».
        val precision = nommees.maxOfOrNull { d -> d.motsCuvee.sumOf { it.length } }
        return if (precision != null) nommees.filter { d -> d.motsCuvee.sumOf { it.length } == precision }
        else duDomaine.filter { it.principale && !autreCuvee(b, it) }
    }

    /** L'assemblage alsacien qui correspond à cette bouteille ; null pour tout autre vin. Appelé pour toute la cave : on filtre d'abord. */
    private fun assemblage(b: BouteilleCave): Degustation? {
        val ap = b.appellation ?: return null
        if (b.couleur != Couleur.BLANC || (ap.region != "Alsace" && ap.nom != "Vin de France")) return null
        return pour(b).singleOrNull()?.takeIf { it.assemblage }
    }

    /** Style de la bouteille quand il diffère de celui de son appellation (moelleux, macération…). */
    internal fun style(b: BouteilleCave): Style? = assemblage(b)?.let { it.type?.style ?: Styles.BLANC_ALSACE_SEC.takeIf { _ -> it.cru.isEmpty() } }

    /** Appellation avec la garde de la cuvée, plus longue que celle d'un simple alsace. */
    internal fun avecGarde(b: BouteilleCave, ap: Appellation): Appellation =
        // Un bouzeron se boit d'ordinaire dans les cinq ans ; la revue voit celui-ci à son sommet au bout de douze.
        if (ap.nom == "Bouzeron" && pour(b).any { it.deGarde && b.millesime in it.millesimes }) ap.copy(debut = 2, apogeeDebut = 8, apogeeFin = 13, fin = 16)
        else if (assemblage(b)?.deGarde != true) ap else ap.copy(debut = 1, apogeeDebut = 3, apogeeFin = 8, fin = 12)

    fun conseils(b: BouteilleCave): Conseils? {
        GrandsBordeaux.conseils(b)?.let { return it }
        val trouvees = pour(b)
        if (trouvees.isEmpty()) return null
        // Plusieurs vins possibles (Rivesaltes ambré et tuilé, G et Grand Vin de Guiraud) : chaque ligne dit duquel elle parle.
        // De même quand la fiche ne dit pas le type (« Maury ») alors que le conseil vaut pour un seul (« Maury tuilé »).
        val nomFiche = b.appellation?.nom.orEmpty()
        fun lequel(d: Degustation) = when {
            d.cru.isNotEmpty() -> ""
            d.appellation.startsWith("$nomFiche ") -> listOf(d.appellation, d.cuvee).filter { it.isNotEmpty() }.joinToString(", ") + " : "
            trouvees.size == 1 -> ""
            else -> d.cuvee.ifEmpty { d.appellation } + " : "
        }
        val accords = trouvees.flatMap { d -> d.accords.map { (annee, plat) -> Triple(d, annee, plat) } }
            .sortedBy { (_, annee, _) -> if (annee != null && annee == b.millesime) 0 else 1 }
            .map { (d, annee, plat) -> lequel(d) + plat + if (annee != null) " (pour le $annee)" else "" }
        val garde = trouvees.mapNotNull { d ->
            // Rien à dire d'une bouteille de 2015 quand la revue n'a goûté que le 2024 et n'en parle qu'au présent.
            val annees = d.gardeParMillesime.filterKeys { b.millesime == null || it == b.millesime }
                .map { (a, conseil) -> if (b.millesime != null || "de $a" in conseil) conseil else "Le $a : ${conseil.replaceFirstChar { it.lowercase() }}" }
            if (d.garde.isEmpty() && d.type == null && annees.isEmpty() && (d.millesimes.isEmpty() || d.source != N705 && b.millesime != null && b.millesime !in d.millesimes)) return@mapNotNull null
            val goutes = d.millesimes.takeIf { it.isNotEmpty() }
                ?.let { (if (it.size > 1) "Millésimes goûtés en 2026 : " else "Millésime goûté en 2026 : ") + it.joinToString(", ") + "." }
            lequel(d) + (listOfNotNull(d.type?.phrase, d.garde.ifEmpty { null }) + annees + listOfNotNull(goutes)).joinToString(" ")
        }.joinToString(" ")
        if (accords.isEmpty() && garde.isEmpty()) return null
        return Conseils(accords, garde.ifEmpty { null }, trouvees.first().source)
    }
}
