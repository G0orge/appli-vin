package fr.fredo.vin.core

/**
 * Cuvées dégustées par La Revue du vin de France, n° 705 (novembre 2026) : vieux vins doux naturels et rancios secs
 * du Roussillon, blancs secs des crus classés de 1855.
 * On n'en reprend que des faits (cuvée, cépages, millésimes goûtés, plat conseillé, aptitude à la garde), dits avec nos mots :
 * ni les commentaires de dégustation, ni les notes, ni les prix.
 */
object DegustationsRvf {
    const val SOURCE = "La Revue du vin de France n° 705 (novembre 2026)"

    class Degustation(
        val domaine: String, val cuvee: String, val couleur: Couleur, val appellation: String,
        /** Millésimes goûtés, du plus récent au plus ancien ; vide pour un vin sans année. */
        val millesimes: List<Int>,
        val cepages: List<String>,
        /** Plats conseillés, avec le millésime auquel le conseil s'applique s'il y en a un. */
        val accords: List<Pair<Int?, String>>,
        val garde: String,
    ) {
        internal val vin = VinConnu(domaine, cuvee, couleur, appellation, cepages, degre = "", cepagesSurs = true)
    }

    /** Ce que la revue dit de la bouteille : lignes prêtes à afficher. */
    data class Conseils(val accords: List<String>, val garde: String?)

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

    val toutes: List<Degustation> by lazy {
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
    }

    /** « Rivesaltes » vaut pour « Rivesaltes ambré » ; un médoc blanc d'avant 2025 est un bordeaux blanc. */
    private fun appellationVoisine(a: String, ap: Appellation) =
        a == ap.nom || a.startsWith(ap.nom + " ") || ap.nom.startsWith("$a ") || (a == "Médoc blanc" && ap.nom == "Bordeaux")

    /** Les dégustations qui concernent ce vin : sa cuvée si elle est nommée, sinon le vin du domaine sans nom de cuvée. */
    fun pour(b: BouteilleCave): List<Degustation> {
        val ap = b.appellation ?: return emptyList()
        val duDomaine = toutes.filter {
            it.couleur == b.couleur && appellationVoisine(it.appellation, ap) && Domaines.memeDomaine(it.domaine, b.producteur)
        }
        if (duDomaine.isEmpty()) return emptyList()
        val nom = " " + Texte.normaliser(b.producteur + " " + b.texteLu) + " "
        val nommees = duDomaine.filter { d -> d.vin.motsCuvee.isNotEmpty() && d.vin.motsCuvee.all { " $it " in nom } }
        // La cuvée au nom le plus précis : « La Sémillante » plutôt que « Sémillon ».
        val precision = nommees.maxOfOrNull { d -> d.vin.motsCuvee.sumOf { it.length } }
        return if (precision != null) nommees.filter { d -> d.vin.motsCuvee.sumOf { it.length } == precision }
        else duDomaine.filter { it.vin.motsCuvee.isEmpty() }
    }

    fun conseils(b: BouteilleCave): Conseils? {
        val trouvees = pour(b)
        if (trouvees.isEmpty()) return null
        // Plusieurs vins possibles (Rivesaltes ambré et tuilé, G et Grand Vin de Guiraud) : chaque ligne dit duquel elle parle.
        // De même quand la fiche ne dit pas le type (« Maury ») alors que le conseil vaut pour un seul (« Maury tuilé »).
        val nomFiche = b.appellation?.nom.orEmpty()
        fun lequel(d: Degustation) = when {
            d.appellation.startsWith("$nomFiche ") -> listOf(d.appellation, d.cuvee).filter { it.isNotEmpty() }.joinToString(", ") + " : "
            trouvees.size == 1 -> ""
            else -> d.cuvee.ifEmpty { d.appellation } + " : "
        }
        val accords = trouvees.flatMap { d -> d.accords.map { (annee, plat) -> Triple(d, annee, plat) } }
            .sortedBy { (_, annee, _) -> if (annee != null && annee == b.millesime) 0 else 1 }
            .map { (d, annee, plat) -> lequel(d) + plat + if (annee != null) " (pour le $annee)" else "" }
        val garde = trouvees.filter { it.garde.isNotEmpty() || it.millesimes.isNotEmpty() }.joinToString(" ") { d ->
            val goutes = d.millesimes.takeIf { it.isNotEmpty() }
                ?.let { (if (it.size > 1) "Millésimes goûtés en 2026 : " else "Millésime goûté en 2026 : ") + it.joinToString(", ") + "." }
            lequel(d) + listOfNotNull(d.garde.ifEmpty { null }, goutes).joinToString(" ")
        }
        return Conseils(accords, garde.ifEmpty { null })
    }
}
