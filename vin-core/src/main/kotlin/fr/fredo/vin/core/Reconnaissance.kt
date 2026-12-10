package fr.fredo.vin.core

/** Ce que l'appli a compris d'une étiquette à partir du texte lu par l'OCR. */
data class Identification(
    val producteur: String,
    val appellation: Appellation?,
    val millesime: Int?,
    val texteLu: String,
    /** Autres noms plausibles lus sur l'étiquette, pour corriger le domaine en un clic. */
    val autresNoms: List<String> = emptyList(),
)

object Reconnaissance {

    /** Appellations régionales très larges : on les retient seulement si rien de plus précis n'est trouvé. */
    private val generiques = setOf(
        "BORDEAUX", "BORDEAUX SUPERIEUR", "COTES DE BORDEAUX", "BOURGOGNE", "LANGUEDOC", "PAYS D OC",
        "COTES DU RHONE", "CHAMPAGNE", "RIESLING", "PINOT GRIS", "PINOT BLANC", "GEWURZTRAMINER", "SYLVANER",
        "SAVOIE", "CORSE", "MOSEL", "PORT", "RIOJA",
    )

    private val motsProducteur = Regex(
        "\\b(CHATEAU|CH\\.|DOMAINE|DOM\\.|CLOS|MAISON|MAS|CAVE|CAVES|COMTE|VIGNOBLES|TENUTA|BODEGAS?|QUINTA|WEINGUT|ESTATE)\\b",
        RegexOption.IGNORE_CASE,
    )
    private val annee = Regex("\\b(19[4-9]\\d|20\\d\\d)\\b")
    private val avantAnneeAIgnorer = Regex("(DEPUIS|SINCE|FONDE|FONDEE|CREE|CREEE|ESTABLISHED|EST|ANNO)\\s*$")
    private val mentionAppellation = Regex("APPELLATION (.+?) (CONTROLEE|PROTEGEE|D ORIGINE)")

    private data class Nom(val normalise: String, val appellation: Appellation)

    private val noms: List<Nom> = BaseAppellations.toutes.flatMap { ap ->
        (listOf(ap.nom) + ap.alias).map { Nom(Texte.normaliser(it), ap) }
    }

    fun identifier(lignes: List<String>, anneeCourante: Int): Identification {
        val texte = lignes.joinToString("\n")
        val norm = " " + Texte.normaliser(lignes.joinToString(" ")) + " "
        val millesime = trouverMillesime(lignes, anneeCourante)
        var appellation = trouverAppellation(norm)
        if (appellation?.nom == "Champagne" && millesime != null) {
            appellation = BaseAppellations.toutes.first { it.nom == "Champagne millésimé" }
        }
        val noms = candidatsProducteur(lignes, appellation)
        return Identification(noms.firstOrNull().orEmpty(), appellation, millesime, texte, noms.drop(1).take(5))
    }

    fun trouverAppellation(texteNormalise: String): Appellation? {
        val norm = " " + texteNormalise.trim() + " "
        val mots = norm.trim().split(' ').filter { it.isNotEmpty() }
        val mention = mentionAppellation.findAll(norm).map { " ${it.groupValues[1]} " }.toList()

        var meilleur: Nom? = null
        var meilleurScore = Int.MIN_VALUE
        for (n in noms) {
            val (distance, passage) = (if (norm.contains(" ${n.normalise} ")) 0 to n.normalise else plusProche(n.normalise, mots))
                ?: continue
            if (distance > tolerance(n.normalise.length)) continue
            var score = n.normalise.length - 30 * distance
            if (mention.any { it.contains(" $passage ") }) score += 1000
            if (n.normalise in generiques) score -= 100
            if (score > meilleurScore) { meilleurScore = score; meilleur = n }
        }
        return meilleur?.let { choisirCouleur(it.appellation, norm) }
    }

    /** Fautes de lecture tolérées : aucune pour les noms courts, 1 ou 2 lettres pour les longs. */
    private fun tolerance(longueur: Int) = when {
        longueur < 6 -> 0
        longueur < 10 -> 1
        else -> 2
    }

    /** Cherche dans le texte le passage le plus proche d'un nom (même nombre de mots). */
    private fun plusProche(nom: String, mots: List<String>): Pair<Int, String>? {
        val k = nom.count { it == ' ' } + 1
        val tol = tolerance(nom.length)
        if (tol == 0 || mots.size < k) return null
        var meilleur: Pair<Int, String>? = null
        for (i in 0..mots.size - k) {
            val passage = mots.subList(i, i + k).joinToString(" ")
            if (kotlin.math.abs(passage.length - nom.length) > tol) continue
            val d = Texte.distance(nom, passage, tol)
            if (d <= tol && (meilleur == null || d < meilleur.first)) meilleur = d to passage
        }
        return meilleur
    }

    /** Parmi les fiches de même nom (rouge, blanc, rosé), prend la couleur indiquée sur l'étiquette. */
    private fun choisirCouleur(trouvee: Appellation, norm: String): Appellation {
        val memeNom = BaseAppellations.toutes.filter { it.nom == trouvee.nom }
        if (memeNom.size == 1) return trouvee
        val couleurLue = when {
            " ROSE " in norm -> Couleur.ROSE
            " BLANC " in norm || " BLANCS " in norm || " WHITE " in norm -> Couleur.BLANC
            " ROUGE " in norm || " RED " in norm -> Couleur.ROUGE
            else -> couleurParCepages(norm)
        }
        return memeNom.firstOrNull { it.couleur == couleurLue }
            ?: memeNom.firstOrNull { it.couleur == Couleur.ROUGE }
            ?: trouvee
    }

    private val cepagesBlancs = listOf(
        "CHARDONNAY", "SEMILLON", "CHENIN", "RIESLING", "VIOGNIER", "MARSANNE", "ROUSSANNE", "ALIGOTE",
        "GEWURZTRAMINER", "MELON DE BOURGOGNE", "PETIT MANSENG", "GROS MANSENG", "VERMENTINO", "ROLLE", "MUSCADELLE",
        "SAUVIGNON BLANC", "PINOT GRIS", "SYLVANER", "JACQUERE", "SAVAGNIN", "CLAIRETTE", "PICPOUL",
    )
    private val cepagesRouges = listOf(
        "CABERNET", "MERLOT", "PINOT NOIR", "SYRAH", "GRENACHE NOIR", "MOURVEDRE", "MALBEC", "TANNAT", "GAMAY", "CARIGNAN", "CINSAULT",
    )

    /** Sans le mot « blanc » ou « rouge » sur l'étiquette, les cépages cités donnent souvent la couleur. */
    private fun couleurParCepages(norm: String): Couleur? {
        val sansCabernet = norm.replace("CABERNET SAUVIGNON", "CABERNET")
        val blancs = cepagesBlancs.count { " $it " in sansCabernet } +
            (if (" SAUVIGNON " in sansCabernet) 1 else 0)
        val rouges = cepagesRouges.count { " $it " in sansCabernet }
        return when {
            blancs > rouges -> Couleur.BLANC
            rouges > blancs -> Couleur.ROUGE
            else -> null
        }
    }

    fun trouverMillesime(lignes: List<String>, anneeCourante: Int): Int? {
        val candidats = mutableListOf<Int>()
        for (ligne in lignes) {
            val norm = Texte.normaliser(ligne)
            for (m in annee.findAll(norm)) {
                val a = m.value.toInt()
                if (a > anneeCourante) continue
                if (avantAnneeAIgnorer.containsMatchIn(norm.substring(0, m.range.first))) continue
                candidats += a
            }
        }
        if (candidats.isEmpty()) return null
        // Le millésime est en général l'année la plus récente (les dates de fondation sont plus anciennes).
        return candidats.max()
    }

    private val misEnBouteille = Regex(
        "MIS(E)? EN BOUTEILLES? (AU|A LA|AUX|PAR( LE| LA)?|DANS NOS CAVES PAR) (.+)",
    )
    private val finAdresse = Regex(" (A|F|FR|SCEA|SARL|SAS|EARL|GFA|SA) | \\d{5}")

    /**
     * Noms de domaine plausibles, du plus probable au moins probable.
     * 1. « Mis en bouteille au Château X » (contre-étiquette), 2. lignes avec Château / Domaine / Clos…,
     * 3. grandes lignes qui ressemblent à un nom (lettres, mots de 3 lettres ou plus, pas de ponctuation bizarre).
     */
    fun candidatsProducteur(lignes: List<String>, appellation: Appellation?): List<String> {
        val propres = lignes.map { it.trim() }.filter { it.length >= 3 }
        val nomsAppellation = appellation?.let { (listOf(it.nom) + it.alias).map(Texte::normaliser) }.orEmpty()
        val resultat = LinkedHashMap<String, String>() // clé normalisée -> texte affiché

        fun ajouter(brut: String) {
            val t = brut.trim().trim(',', '.', '-', ' ')
            val n = Texte.normaliser(t)
            if (n.length < 4 || n in resultat) return
            if (resultat.keys.any { it.contains(n) || n.contains(it) }) return
            resultat[n] = enTitre(t)
        }

        for (l in propres) {
            val m = misEnBouteille.find(Texte.normaliser(l)) ?: continue
            val suite = m.groupValues.last()
            val coupe = finAdresse.find(" $suite ")?.let { suite.substring(0, maxOf(0, it.range.first - 1)) } ?: suite
            if (motsProducteur.containsMatchIn(coupe) && coupe.split(' ').size in 2..6) {
                // On retrouve la forme d'origine (avec accents) dans la ligne si possible.
                val debut = motsProducteur.find(l)?.range?.first
                ajouter(if (debut != null) l.substring(debut).split(',')[0].take(coupe.length + 5) else coupe)
            }
        }
        propres.filter { motsProducteur.containsMatchIn(it) && it.length <= 50 && !misEnBouteille.containsMatchIn(Texte.normaliser(it)) }
            .sortedBy { motsProducteur.find(it)!!.range.first } // « Château X » avant « … du Château »
            .forEach { ajouter(it.substring(motsProducteur.find(it)!!.range.first)) }
        propres.filter { ressembleAUnNom(it, nomsAppellation) }.take(4).forEach(::ajouter)
        return resultat.values.toList()
    }

    private val motsGeneriques = setOf(
        "GRAND", "VIN", "VINS", "APPELLATION", "CONTROLEE", "PROTEGEE", "MIS", "BOUTEILLE", "PRODUCT", "PRODUIT",
        "FRANCE", "WINE", "RED", "WHITE", "ROUGE", "BLANC", "ROSE", "CONTIENT", "SULFITES", "ALC", "VOL", "CL", "ML",
        "BRUT", "SEC", "DEMI", "CRU", "CLASSE", "RECOLTE", "MILLESIME", "PREMIER", "CUVEE", "RESERVE", "OF",
    )

    /** Écarte les bribes illisibles (« Dew.a »), les mentions légales et le nom de l'appellation. */
    private fun ressembleAUnNom(ligne: String, nomsAppellation: List<String>): Boolean {
        if (ligne.length > 40 || ligne.any { it.isDigit() }) return false
        if (Regex("[.:;/|_()\\[\\]{}<>@#%*+=?!]").containsMatchIn(ligne)) return false
        val lettres = ligne.count { it.isLetter() }
        if (lettres < 6 || lettres < ligne.length * 0.85) return false
        val n = Texte.normaliser(ligne)
        val mots = n.split(' ')
        if (mots.size !in 1..5 || mots.any { it.length < 2 }) return false
        if (mots.size == 1 && n.length < 6) return false
        if (mots.count { it in motsGeneriques } * 2 >= mots.size) return false
        if (nomsAppellation.any { n.contains(it) || it.contains(n) }) return false
        if (BaseAppellations.toutes.any { Texte.normaliser(it.nom) == n }) return false
        return true
    }

    private fun enTitre(s: String): String =
        if (s == s.uppercase()) {
            s.lowercase().replace(Regex("(^|[\\s'-])(\\p{L})")) { it.groupValues[1] + it.groupValues[2].uppercase() }
        } else s
}
