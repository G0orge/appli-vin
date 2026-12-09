package fr.fredo.vin.core

/** Ce que l'appli a compris d'une étiquette à partir du texte lu par l'OCR. */
data class Identification(
    val producteur: String,
    val appellation: Appellation?,
    val millesime: Int?,
    val texteLu: String,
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
        return Identification(trouverProducteur(lignes, appellation), appellation, millesime, texte)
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
            else -> null
        }
        return memeNom.firstOrNull { it.couleur == couleurLue }
            ?: memeNom.firstOrNull { it.couleur == Couleur.ROUGE }
            ?: trouvee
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

    private fun trouverProducteur(lignes: List<String>, appellation: Appellation?): String {
        val propres = lignes.map { it.trim() }.filter { it.length >= 3 }
        val avecMot = propres.firstOrNull { motsProducteur.containsMatchIn(it) && it.length <= 60 }
        if (avecMot != null) return enTitre(avecMot)
        val nomsAppellation = appellation?.let { (listOf(it.nom) + it.alias).map(Texte::normaliser) }.orEmpty()
        return propres.firstOrNull { l ->
            val n = Texte.normaliser(l)
            n.length >= 4 && !annee.matches(n) && nomsAppellation.none { n.contains(it) } &&
                !n.contains("APPELLATION") && !n.contains("GRAND VIN")
        }?.let(::enTitre).orEmpty()
    }

    private fun enTitre(s: String): String =
        if (s == s.uppercase()) {
            s.lowercase().replace(Regex("(^|[\\s'-])(\\p{L})")) { it.groupValues[1] + it.groupValues[2].uppercase() }
        } else s
}
