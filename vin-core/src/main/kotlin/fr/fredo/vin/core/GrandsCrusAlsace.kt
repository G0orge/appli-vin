package fr.fredo.vin.core

/**
 * Les 51 Grands crus d'Alsace et ce qu'en dit La Revue du vin de France n° 706 (décembre 2026 / janvier 2027) dans sa
 * dégustation de rieslings : superficie, sol, exposition, part du riesling. Le style, dit avec nos mots, ne vaut que pour
 * le riesling : un gewurztraminer ou un pinot gris du même cru n'y ressemble pas.
 */
object GrandsCrusAlsace {
    class GrandCru(
        val nom: String, val hectares: String, val sol: String, val exposition: String, val partRiesling: String,
        val rieslings: String,
    ) {
        internal val noms = listOf(nom) + autresNoms[nom].orEmpty()
        /** Le cru en une phrase ; null pour ceux que la revue ne fait que citer. */
        fun description(riesling: Boolean): String? = if (sol.isEmpty()) null else
            "Grand cru $nom : $hectares ha, sol $sol, exposition $exposition, planté à $partRiesling % en riesling." +
                if (riesling) " Ses rieslings : $rieslings." else ""
    }

    // Autres écritures lues sur les étiquettes.
    private val autresNoms = mapOf(
        "Altenberg de Bergbieten" to listOf("Altenberg Bergbieten"), "Altenberg de Bergheim" to listOf("Altenberg Bergheim"),
        "Altenberg de Wolxheim" to listOf("Altenberg Wolxheim"), "Kirchberg de Barr" to listOf("Kirchberg Barr"),
        "Kirchberg de Ribeauvillé" to listOf("Kirchberg Ribeauvillé"), "Hatschbourg" to listOf("Hatschburg"),
        "Kaefferkopf" to listOf("Käfferkopf"), "Moenchberg" to listOf("Mönchberg"), "Muenchberg" to listOf("Münchberg"),
        "Pfersigberg" to listOf("Pfersichberg"), "Praelatenberg" to listOf("Prälatenberg"),
        "Schoenenbourg" to listOf("Schönenbourg", "Schoenenburg"), "Vorbourg" to listOf("Vorburg"),
        "Zinnkoepflé" to listOf("Zinnköpflé"),
    )

    // nom | hectares | sol | exposition | % de riesling | style des rieslings
    private const val DONNEES = """
Altenberg de Bergbieten|29,07|marno-calcaire et gypseux|sud et sud-est|75|charnus et puissants, mais fins et salins
Altenberg de Bergheim|35,06|marno-calcaire et gréseux|sud|60|denses et vigoureux, avec de beaux amers
Altenberg de Wolxheim|31,20|marno-calcaire|sud-est, sud et sud-ouest|55|complexes et intenses, avec des notes d'infusion
Brand|57,95|granitique|sud|41|droits et frais, sur un cru solaire et précoce, à son avantage dans les années fraîches
Bruderthal|18,40|marno-calcaire|sud-est|38|droits et salins, nerveux dans leur jeunesse
Eichberg|57,62|marno-calcaire riche en argile|sud-est|15|profonds et structurés, très fermes jeunes, d'une longévité remarquable
Engelberg|14,80|marno-calcaire et gréseux|sud|54|légers et aériens, à l'acidité fine
Florimont|21|marno-calcaire riche en argile|sud et sud-est|34|amples, généreux et raffinés
Frankstein|56,20|granitique|est et sud-est|27|floraux et fruités, à l'acidité droite et intense
Froehn|14,60|argilo-marneux|est, sud-est et sud|10|ronds et élégants, plutôt précoces
Furstentum|30,50|marno-calcaire et gréseux|sud et sud-ouest|18|distingués, très expressifs jeunes, parfois exotiques
Geisberg|8,53|calcaire et gréseux, avec un peu de marnes|sud|100|puissants, d'un éclat cristallin
Gloeckelberg|||||
Goldert|45,35|marno-calcaire riche en argile|est et sud-est|19|secs et nerveux
Hatschbourg|||||
Hengst|53,02|marno-calcaire et gréseux|sud et sud-est|17|vifs et énergiques, de grande garde
Kaefferkopf|71,65|granitique et calcaire|est|30|tendus et bien bâtis, frais dès l'attaque
Kanzlerberg|||||
Kastelberg|5,82|schisteux|sud-est|100|tranchants et racés, de grande garde
Kessler|28,53|de sable, d'argile et de grès|sud-est|13|francs, d'une droiture minérale, parfois longs à s'ouvrir
Kirchberg de Barr|40,63|marno-calcaire|sud et sud-est|30|vigoureux, lents à évoluer, plus charnus avec l'âge
Kirchberg de Ribeauvillé|11,40|marno-calcaire et gréseux|sud et sud-ouest|71|élancés, racés et fins, de grande garde
Kitterlé|25,79|de grès et de roche volcanique, riche en sable|sud-est, sud et sud-ouest|44|fins, élégants et profonds, à l'acidité tranchante
Mambourg|61,85|marno-calcaire riche en argile|sud|15|tendres, peu vifs
Mandelberg|20|argilo-calcaire|sud et sud-est|39|larges, harmonieux et fruités
Marckrain|||||
Moenchberg|11,83|marno-calcaire et gréseux, avec des colluvions|sud et sud-est|62|sur les agrumes, à l'acidité large, plus fins avec l'âge
Muenchberg|17,70|volcanique et sédimentaire|sud|80|floraux et épicés
Ollwiller|35,86|de marnes et de grès|sud et sud-est|64|profonds, délicats et fins
Osterberg|24,60|marno-calcaire et gréseux|est et sud-est|46|amples et vifs, parfois austères dans leur jeunesse
Pfersigberg|74,55|marno-calcaire et gréseux|est et sud-est|15|structurés, floraux et nerveux, vite accessibles et capables de bien vieillir
Pfingstberg|28,15|marno-calcaire et gréseux|sud et sud-est|51|concentrés et tendus, bien faits pour la garde
Praelatenberg|18,70|de granite et de gneiss|est et sud-est|43|frais, élégants et élancés
Rangen|22,13|volcanique|sud|32|concentrés, minéraux et salins, fumés avec l'âge, de grande garde
Rosacker|26,18|calcaire et dolomitique|est et sud-est|65|très fins, à l'acidité mûre, lents à évoluer : certains tiennent trente ans ou plus
Saering|26,75|marno-calcaire|est et sud-est|84|réservés, iodés, à l'acidité enrobée
Schlossberg|80|granitique|sud|76|vigoureux, sveltes, fins et aromatiques, moins à l'aise dans les années chaudes et sèches
Schoenenbourg|53,40|argilo-marneux, avec du calcaire, du grès et du gypse|sud et sud-est|80|généreux et denses, sur la pierre à fusil, à attendre au moins cinq à sept ans
Sommerberg|||||
Sonnenglanz|||||
Spiegel|18,26|de marnes et de grès|est|35|fins, nuancés et persistants
Sporen|||||
Steinert|38,90|calcaire|est et sud-est|6|subtils, salins et éclatants
Steingrubler|22,94|marno-calcaire et gréseux|sud et sud-est|26|généreux, à l'acidité fine
Steinklotz|||||
Vorbourg|73,61|calcaire et gréseux|sud et sud-est|24|amples, structurés et nerveux, sur les agrumes
Wiebelsberg|12,52|de sable et de grès|sud et sud-est|96|élancés, fins et salins, vieillissant bien
Wineck-Schlossberg|27,49|granitique|sud et sud-est|70|frais, floraux et cristallins, à l'acidité élevée
Winzenberg|||||
Zinnkoepflé|71|calcaire et gréseux|sud et sud-est|15|très mûrs, parfois issus de raisins surmûris, capables de vieillir
Zotzenberg|36,45|marno-calcaire et gréseux|sud et sud-est|35|frais, gourmands et mentholés
"""

    val tous: List<GrandCru> by lazy {
        DONNEES.trim().lines().map { l ->
            val c = l.split('|')
            require(c.size == 6) { l }
            GrandCru(c[0], c[1], c[2], c[3], c[4], c[5])
        }
    }

    private val parNom: List<Pair<String, GrandCru>> by lazy {
        tous.flatMap { c -> c.noms.map { Texte.normaliser(it) to c } }
    }

    /** Les crus nommés dans un texte normalisé (« Wineck-Schlossberg » n'est pas aussi « Schlossberg »). */
    private fun nommes(texte: String): Set<GrandCru> {
        val t = " $texte "
        val lus = parNom.filter { (n, _) -> " $n " in t }
        return lus.filter { (n, _) -> lus.none { (m, _) -> m != n && " $n " in " $m " && " $n " !in t.replace(" $m ", "  ") } }
            .map { it.second }.toSet()
    }

    /** « Grand Cru Brand » ou « Brand Grand Cru » dans un texte normalisé. */
    internal fun annonce(texte: String): Boolean =
        parNom.any { (n, _) -> " GRAND CRU $n " in texte || " $n GRAND CRU " in texte }

    /**
     * Le Grand cru de la bouteille : celui du nom de la fiche, sinon celui de l'étiquette s'il est seul à y être nommé.
     * Des noms comme Brand ou Kessler sont aussi des patronymes : on ne les cherche que sur un vin d'Alsace Grand Cru.
     */
    fun de(b: BouteilleCave): GrandCru? {
        val nom = b.appellation?.nom ?: return null
        val nomFiche = Texte.normaliser(b.producteur)
        val texte = Texte.normaliser(b.texteLu)
        val grandCru = nom.startsWith("Alsace Grand Cru") ||
            (nom in DOUX && (" GRAND CRU " in " $nomFiche " || " GRAND CRU " in " $texte "))
        if (!grandCru) return null
        return nommes(nomFiche).singleOrNull() ?: nommes(texte).singleOrNull()
    }

    private val DOUX = setOf("Vendanges Tardives", "Sélection de Grains Nobles")

    /** Le riesling sec du cru : ni un autre cépage, ni une vendange tardive. */
    internal fun estRiesling(b: BouteilleCave): Boolean = when (b.appellation?.nom) {
        "Alsace Grand Cru Riesling" -> true
        "Alsace Grand Cru" -> " RIESLING " in " " + Texte.normaliser(b.producteur + " " + b.cepagesPerso) + " "
        else -> false
    }

    /** Présentation du cru de la bouteille, avec sa source ; null si on ne le connaît pas. */
    fun presentation(b: BouteilleCave): String? =
        de(b)?.description(estRiesling(b))?.let { "$it D'après ${DegustationsRvf.N706}." }
}
