package fr.fredo.vin.core

/** Ce que l'appli a compris d'une étiquette à partir du texte lu par l'OCR. */
data class Identification(
    val producteur: String,
    val appellation: Appellation?,
    val millesime: Int?,
    val texteLu: String,
    /** Autres noms plausibles lus sur l'étiquette, pour corriger le domaine en un clic. */
    val autresNoms: List<String> = emptyList(),
    /** Degré lu sur l'étiquette (« 13,5 % »), s'il y en a un. */
    val degre: String? = null,
    /** Contenant lu sur l'étiquette (« 75 cl », « 150 cl »…), s'il y en a un. */
    val contenance: String? = null,
    /** Vin de la base X-Wines reconnu (domaine + cuvée), pour préremplir la cuvée, les cépages et le degré. */
    val vin: VinConnu? = null,
    /** L'appellation existe en plusieurs couleurs et rien sur l'étiquette ne dit laquelle : c'est une supposition. */
    val couleurSupposee: Boolean = false,
    /** Appellation non lue, reprise du vin de la base. */
    val appellationDeduite: Boolean = false,
)

/** Une ligne lue par l'appareil photo, avec sa position dans l'image (pour recoller les morceaux d'un nom). */
data class LigneLue(val texte: String, val gauche: Int, val haut: Int, val droite: Int, val bas: Int) {
    val hauteur get() = (bas - haut).coerceAtLeast(1)
}

object Reconnaissance {

    /** Appellations régionales très larges : on les retient seulement si rien de plus précis n'est trouvé. */
    private val generiques = setOf(
        "BORDEAUX", "BORDEAUX SUPERIEUR", "COTES DE BORDEAUX", "BOURGOGNE", "LANGUEDOC", "PAYS D OC",
        "COTES DU RHONE", "CHAMPAGNE", "RIESLING", "PINOT GRIS", "PINOT BLANC", "GEWURZTRAMINER", "SYLVANER",
        "SAVOIE", "CORSE", "MOSEL", "PORT", "RIOJA",
        // IGP et vins sans appellation : choisis seulement si rien de plus précis n'est lu.
        "VIN DE FRANCE", "VIN DE TABLE", "VAR", "AUDE", "ATLANTIQUE", "MEDITERRANEE", "ARDECHE", "PERIGORD", "CEVENNES",
        // Noms de départements, villes ou mots courants : aussi présents dans les adresses et mentions des étiquettes.
        "GARD", "HERAULT", "GERS", "LANDES", "DROME", "ISERE", "YONNE", "AVEYRON", "ARIEGE", "AGENAIS", "CHARENTAIS",
        "CALVADOS", "CALVADOS GRISY", "MAURES", "URFE", "HAUTE MARNE", "HAUTE VIENNE", "HAUTES ALPES", "PUY DE DOME",
        "SAONE ET LOIRE", "FRANCHE COMTE", "ILE DE FRANCE", "BOUCHES DU RHONE", "ALPES MARITIMES", "ALPES DE HAUTE PROVENCE",
        "MOSELLE", "CORREZE", "ORLEANS", "ESTAING", "LIMOUX", "BUGEY", "BEARN", "CLAIRET", "GENTIL", "PINEAU", "FLOC", "MACVIN",
        "CERDON", "BOUZY", "FRONTIGNAN", "BOUTENAC", "ALLOBROGES", "BOURGEAIS", "ROUSSETTE", "GRIS DE GRIS", "KLEVENER",
        "SGN", "VIN DE PAILLE", "CASSIS", "ALSACE", "VIN D ALSACE", "LADOIX", "VALENCAY", "CHEVERNY", "SEYSSEL", "LAUDUN",
        // Europe : régions larges, mentions de qualité et noms de cépages ou de villes, retenus en dernier recours.
        "TOSCANA", "SICILIA", "TERRE SICILIANE", "PUGLIA", "SALENTO", "LANGHE", "FRIULI", "DELLE VENEZIE", "PINOT GRIGIO",
        "DOURO", "LISBOA", "TEJO", "ALENTEJO", "ALENTEJANO", "CASTILLA", "CATALUNYA", "VALENCIA", "ALICANTE", "MALLORCA",
        "VALAIS", "NEUCHATEL", "TESSIN", "TICINO", "BADEN", "FRANKEN", "PFALZ", "EGER", "SUSSEX", "STEIERMARK", "STYRIE",
        "KABINETT", "SPATLESE", "AUSLESE", "SEKT", "FINO", "GRILLO", "FIANO", "VERDICCHIO", "ARNEIS", "GODELLO", "ALVARINHO",
        "SAPERAVI", "CORNALIN", "JOHANNISBERG", "BOAL", "BUAL", "NERO D AVOLA", "SASSELLA", "MAREMMA",
        // États-Unis : États et comtés très larges.
        "CALIFORNIA", "CALIFORNIE", "OREGON", "WASHINGTON", "VIRGINIA", "VIRGINIE", "SONOMA", "ZINFANDEL", "CENTRAL COAST",
    )

    private val motsProducteur = Regex(
        "(?iu)(?<![\\p{L}])(CH[AÂ]TEAU|CH\\.|DOMAINE|DOM\\.|CLOS|MAISON|MAS|CAVE|CAVES|COMTE|VIGNOBLES|TENUTA|BODEGAS?|QUINTA|WEINGUT|ESTATE|FAMILLE|CASTELLO|CANTINA|FATTORIA|PODERE|SCHLOSS|HERDADE|MASSERIA|CELLER|KTIMA)(?![\\p{L}])",
    )
    private val annee = Regex("\\b(19[4-9]\\d|20\\d\\d)\\b")
    private val avantAnneeAIgnorer = Regex("(DEPUIS|SINCE|FONDE|FONDEE|CREE|CREEE|ESTABLISHED|EST|ANNO)\\s*$")
    private val mentionAppellation = Regex("APPELLATION (.+?) (CONTROLEE|PROTEGEE|D ORIGINE)")

    private data class Nom(val normalise: String, val appellation: Appellation)

    private val noms: List<Nom> = BaseAppellations.toutes.flatMap { ap ->
        (listOf(ap.nom) + ap.alias).map { Nom(Texte.normaliser(it), ap) }
    }

    fun identifier(lignes: List<String>, anneeCourante: Int, connus: List<String> = Producteurs.connus): Identification {
        val texte = lignes.joinToString("\n")
        val norm = " " + Texte.normaliser(lignes.joinToString(" ")) + " "
        val millesime = trouverMillesime(lignes, anneeCourante)
        var appellation = trouverAppellation(norm)
        if (appellation?.nom == "Champagne" && millesime != null) {
            appellation = BaseAppellations.toutes.first { it.nom == "Champagne millésimé" }
        }
        if (appellation?.nom == "Porto") appellation = typeDePorto(norm) ?: appellation
        val noms = corrigerAvecConnus(lignes, candidatsProducteur(lignes, appellation), connus, VinsConnus.domaines)
        var vin = noms.take(2).firstNotNullOfOrNull { VinsConnus.trouver(it, appellation, norm) }
        val memeNom = BaseAppellations.toutes.filter { it.nom == appellation?.nom }
        val couleurSupposee = memeNom.size > 1 && couleurLue(norm) == null
        if (couleurSupposee) {
            // Couleur non écrite : celle du vin de la base (« Meursault » rouge de tel domaine) vaut mieux qu'une supposition.
            if (vin == null) vin = noms.take(2).firstNotNullOfOrNull { n ->
                memeNom.firstNotNullOfOrNull { VinsConnus.trouver(n, it, norm) }
            }
            memeNom.firstOrNull { it.couleur == vin?.couleur }?.let { appellation = it }
        }
        // Appellation illisible mais cuvée reconnue : on reprend l'appellation de la cuvée.
        val appellationDeduite = appellation == null && vin != null
        if (appellationDeduite) appellation = VinsConnus.appellationDe(vin!!)
        return Identification(noms.firstOrNull().orEmpty(), appellation, millesime, texte, noms.drop(1).take(5),
            degre = trouverDegre(lignes), contenance = trouverContenance(lignes), vin = vin,
            couleurSupposee = couleurSupposee, appellationDeduite = appellationDeduite)
    }

    /** « Porto » seul désigne le vintage ; tawny, LBV, ruby et blanc ont leur propre fiche. */
    private fun typeDePorto(norm: String): Appellation? {
        val nom = when {
            " TAWNY " in norm || " COLHEITA " in norm -> "Porto Tawny"
            " LBV " in norm || " LATE BOTTLED " in norm -> "Porto LBV"
            " RUBY " in norm -> "Porto Ruby"
            " WHITE " in norm || " BRANCO " in norm || " BLANC " in norm -> "Porto blanc"
            else -> return null
        }
        return BaseAppellations.toutes.firstOrNull { it.nom == nom }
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
        return memeNom.firstOrNull { it.couleur == couleurLue(norm) }
            ?: memeNom.firstOrNull { it.couleur == couleurHabituelle[it.nom] }
            ?: memeNom.firstOrNull { it.couleur == Couleur.ROUGE }
            ?: trouvee
    }

    /** La couleur écrite sur l'étiquette, ou celle des cépages cités ; null si rien ne la donne. */
    private fun couleurLue(norm: String): Couleur? = when {
        motsRose.any { it in norm } -> Couleur.ROSE
        motsBlanc.any { it in norm } -> Couleur.BLANC
        motsRouge.any { it in norm } -> Couleur.ROUGE
        else -> couleurParCepages(norm)
    }

    /** Appellations de plusieurs couleurs où le rouge n'est pas le cas le plus courant. */
    private val couleurHabituelle = mapOf(
        "Meursault" to Couleur.BLANC, "Chassagne-Montrachet" to Couleur.BLANC, "Saint-Aubin" to Couleur.BLANC,
        "Puligny-Montrachet" to Couleur.BLANC, "Vin de Savoie" to Couleur.BLANC, "Côtes de Thau" to Couleur.BLANC,
        "Franche-Comté" to Couleur.BLANC, "Côtes de Provence" to Couleur.ROSE,
    )

    // La couleur écrite sur l'étiquette, en français et dans les langues des vins européens.
    private val motsRose = listOf(" ROSE ", " ROSADO ", " ROSATO ", " CHIARETTO ", " RAMATO ", " OEIL DE PERDRIX ")
    private val motsBlanc = listOf(" BLANC ", " BLANCS ", " WHITE ", " BLANCO ", " BIANCO ", " BRANCO ", " WEISS ", " WEISSWEIN ")
    private val motsRouge = listOf(" ROUGE ", " RED ", " TINTO ", " ROSSO ", " ROTWEIN ")

    private val cepagesBlancs = listOf(
        "CHARDONNAY", "SEMILLON", "CHENIN", "RIESLING", "VIOGNIER", "MARSANNE", "ROUSSANNE", "ALIGOTE",
        "GEWURZTRAMINER", "MELON DE BOURGOGNE", "PETIT MANSENG", "GROS MANSENG", "VERMENTINO", "ROLLE", "MUSCADELLE",
        "SAUVIGNON BLANC", "PINOT GRIS", "SYLVANER", "JACQUERE", "SAVAGNIN", "CLAIRETTE", "PICPOUL",
        "ALBARINO", "ALVARINHO", "VERDEJO", "GODELLO", "GRUNER VELTLINER", "FURMINT", "ASSYRTIKO", "GARGANEGA",
        "PINOT GRIGIO", "FIANO", "GRECO", "CORTESE", "ARNEIS", "VERDICCHIO", "FALANGHINA", "VERMENTINU", "CHASSELAS",
        "SILVANER", "GRAUBURGUNDER", "WEISSBURGUNDER", "XAREL LO", "ENCRUZADO", "ARINTO", "CARRICANTE", "GRILLO",
    )
    private val cepagesRouges = listOf(
        "CABERNET", "MERLOT", "PINOT NOIR", "SYRAH", "GRENACHE NOIR", "MOURVEDRE", "MALBEC", "TANNAT", "GAMAY", "CARIGNAN", "CINSAULT",
        "TEMPRANILLO", "GARNACHA", "MENCIA", "MONASTRELL", "SANGIOVESE", "NEBBIOLO", "BARBERA", "DOLCETTO", "CORVINA",
        "PRIMITIVO", "NEGROAMARO", "NERO D AVOLA", "AGLIANICO", "TOURIGA NACIONAL", "BAGA", "BLAUFRANKISCH", "ZWEIGELT",
        "SPATBURGUNDER", "XINOMAVRO", "AGIORGITIKO", "SAPERAVI", "NIELLUCCIU", "NIELLUCCIO", "SCIACCARELLU", "LAGREIN", "ZINFANDEL", "PETITE SIRAH",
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
        var precedente = ""
        for (ligne in lignes) {
            val norm = Texte.normaliser(ligne)
            for (m in annee.findAll(norm)) {
                val a = m.value.toInt()
                if (a > anneeCourante) continue
                val avant = norm.substring(0, m.range.first)
                if (avantAnneeAIgnorer.containsMatchIn(avant)) continue
                if (annonceDateDeMise(avant)) continue
                // Phrase coupée par la lecture : « Mis en bouteille en juin » puis « 2021 » à la ligne.
                if (debutDeDate.matches(avant) && finDeDate.containsMatchIn("$precedente $avant") && annonceDateDeMise("$precedente $avant")) continue
                candidats += a
            }
            precedente = norm
        }
        if (candidats.isEmpty()) return null
        // Le millésime est en général l'année la plus récente (les dates de fondation sont plus anciennes).
        return candidats.max()
    }

    // Année de mise en bouteille ou de dégorgement : plus récente que le millésime, ce n'est pas lui.
    // « Mis en bouteille au château 2018 » garde 2018 : il faut « en », « le », un mois ou un jour juste avant l'année.
    private const val MOIS = "JANVIER|FEVRIER|MARS|AVRIL|MAI|JUIN|JUILLET|AOUT|SEPTEMBRE|OCTOBRE|NOVEMBRE|DECEMBRE"
    // La lecture coupe souvent les mots (« boutei lle ») : la mention est cherchée sans tenir compte des espaces.
    private val mention = Regex("(MISE?ENB[O0]UTE[I1L]{2,4}ES?|EMBOUTEILLEE?S?|DEGORGEE?S?|DEGORGEMENT)")
    private val finDeDate = Regex("(^|\\s)(EN|LE|$MOIS|\\d{1,2})\\s*$")
    private val finDeMois = Regex("($MOIS)$")
    private val debutDeDate = Regex("(EN|LE|$MOIS|\\d{1,2}|\\s)*")

    /** [avant] : texte normalisé qui précède une année. Vrai s'il annonce une date de mise en bouteille. */
    private fun annonceDateDeMise(avant: String): Boolean {
        val colle = avant.replace(" ", "")
        val m = mention.findAll(colle).lastOrNull() ?: return false
        return m.range.last == colle.lastIndex || finDeDate.containsMatchIn(avant) || finDeMois.containsMatchIn(colle)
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
            if (n.length < 4 || n in resultat || seulMotCle.matches(n)) return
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

    // ------------------------------------------------ Noms connus (dictionnaire + cave)

    private val motsCle = setOf(
        "CHATEAU", "CH", "DOMAINE", "DOM", "CLOS", "MAISON", "MAS", "CAVE", "CAVES", "VIGNOBLES", "BODEGAS", "BODEGA",
        "TENUTA", "QUINTA", "WEINGUT", "ESTATE", "FAMILLE", "GRAND", "VIN", "DE", "DU", "DES", "LA", "LE", "LES", "D", "L",
    )
    private val nomsAppellations: Set<String> by lazy { noms.map { it.normalise }.toSet() }

    private fun coeur(n: String) = n.split(' ').filter { it.isNotBlank() && it !in motsCle }.joinToString(" ")

    /** [etendu] : domaine de la base X-Wines, reconnu avec des règles plus strictes (la liste est très longue). */
    private class Connu(val nom: String, val n: String, val coeur: String, val ambigu: Boolean, val etendu: Boolean = false) {
        val lettres = coeur.replace(" ", "").length
    }

    /** Cherche un nom connu dans le texte lu, malgré les fautes de lecture (une lettre sur six environ). */
    private fun reconnaitre(texte: String, connus: List<Connu>): Connu? {
        val n = Texte.normaliser(texte)
        val c = coeur(n)
        if (c.replace(" ", "").length < 4) return null
        val aMotCle = motsProducteur.containsMatchIn(texte) || " CHATEAU " in " $n "
        return connus.mapNotNull { k ->
            if (k.lettres < 4) return@mapNotNull null
            // « Château Margaux » ne doit pas sortir d'une ligne « MARGAUX » qui est l'appellation.
            if (k.ambigu && !aMotCle) return@mapNotNull null
            if (k.etendu) {
                // Domaine de la grande liste : la ligne entière est le nom, ou un nom assez long lu presque sans faute.
                if (c == k.coeur) return@mapNotNull k to 0
                if (k.lettres < 6 || (!aMotCle && k.lettres < 9)) return@mapNotNull null
                val tol = k.coeur.length / 7
                if (kotlin.math.abs(c.length - k.coeur.length) > tol) return@mapNotNull null
                val d = Texte.distance(c, k.coeur, tol)
                return@mapNotNull if (d <= tol) k to d else null
            }
            val tolerance = maxOf(1, k.coeur.length / 6)
            val d = if (kotlin.math.abs(c.length - k.coeur.length) > tolerance) tolerance + 1 else Texte.distance(c, k.coeur, tolerance)
            when {
                d <= tolerance -> k to d
                k.coeur.length >= 7 && " $c ".contains(" ${k.coeur} ") -> k to tolerance + 1
                else -> null
            }
        }.minWithOrNull(compareBy<Pair<Connu, Int>> { it.second }.thenBy { if (it.first.etendu) 1 else 0 })?.first
    }

    /** Remplace les noms mal lus par leur orthographe connue, et met en tête les noms connus trouvés sur l'étiquette. */
    fun corrigerAvecConnus(
        lignes: List<String>, candidats: List<String>, connus: List<String>, etendus: List<String> = emptyList(),
    ): List<String> {
        val liste = connus.filter { it.isNotBlank() }.distinct().map {
            val n = Texte.normaliser(it)
            val c = coeur(n)
            Connu(it, n, c, c in nomsAppellations)
        }
        val trouves = LinkedHashSet<String>()
        (lignes + candidats).forEach { l -> reconnaitre(l, liste)?.let { trouves += it.nom } }
        // Puis les ~9 000 domaines de X-Wines, seulement là où aucun nom de la liste courte ou de la cave n'a été trouvé.
        if (etendus.isNotEmpty()) {
            val grande = listeEtendue(etendus)
            (lignes + candidats).forEach { l ->
                if (reconnaitre(l, liste) == null) reconnaitre(l, grande)?.let { k ->
                    if (trouves.none { Domaines.memeDomaine(it, k.nom) }) trouves += k.nom
                }
            }
        }
        val resultat = LinkedHashSet<String>(trouves)
        candidats.forEach { c ->
            val nc = coeur(Texte.normaliser(c))
            if (trouves.none { t -> val ct = coeur(Texte.normaliser(t)); ct.contains(nc) || nc.contains(ct) }) resultat += c
        }
        return resultat.toList()
    }

    private val motsDEtiquette = setOf("TERROIR", "GRAND TERROIR", "ESPRIT", "GRAND ESPRIT", "ESPRIT VIN", "TRADITION", "PRESTIGE", "SELECTION")

    private var cacheEtendus: Pair<List<String>, List<Connu>>? = null

    /** La grande liste ne change pas d'un scan à l'autre : on la prépare une seule fois. */
    private fun listeEtendue(noms: List<String>): List<Connu> {
        cacheEtendus?.let { (source, liste) -> if (source === noms) return liste }
        val liste = noms.map {
            val n = Texte.normaliser(it)
            val c = coeur(n)
            Connu(it, n, c, c in nomsAppellations, etendu = true)
        }.filter { it.coeur !in motsGeneriques && it.coeur !in motsDEtiquette } // « Château Blanc » ≠ une ligne « BLANC »
        cacheEtendus = noms to liste
        return liste
    }

    // ------------------------------------------------ Morceaux de nom à recoller

    private val seulMotCle = Regex("^(CHATEAU|DOMAINE|CLOS|MAS|MAISON|CAVE|VIGNOBLES|BODEGAS?|QUINTA|TENUTA)( (DE|DU|DES|LA|LE|LES|D|L))*$")

    /**
     * Sur beaucoup d'étiquettes, « CHÂTEAU » est écrit sur une ligne et le nom juste en dessous :
     * on les recolle (« Château » + « Lynch-Bages »). Renvoie les lignes recollées en premier, puis toutes les lignes.
     */
    fun recollerLignes(lignes: List<LigneLue>): List<String> {
        val recollees = lignes.filter { seulMotCle.matches(Texte.normaliser(it.texte)) }.mapNotNull { mc ->
            lignes.filter { it !== mc && it.haut >= mc.haut + mc.hauteur / 2 && it.haut - mc.bas < mc.hauteur * 3 }
                .filter { minOf(it.droite, mc.droite) - maxOf(it.gauche, mc.gauche) > 0 } // l'une au-dessus de l'autre
                .minByOrNull { it.haut }
                ?.let { "${mc.texte.trim()} ${it.texte.trim()}" }
        }
        return recollees + lignes.sortedByDescending { it.hauteur }.map { it.texte }
    }

    /**
     * Deux photos d'une étiquette ronde, prises de chaque côté : le début du nom est sur l'une, la fin sur l'autre.
     * Quand la fin d'une ligne de la 1re photo est le début d'une ligne de la 2e, on reconstitue la ligne entière.
     */
    fun recollerPhotos(gauche: List<String>, droite: List<String>): List<String> {
        val resultat = mutableListOf<String>()
        for (a in gauche) {
            val na = Texte.normaliser(a)
            if (na.length < 5) continue
            for (b in droite) {
                val nb = Texte.normaliser(b)
                if (nb.length < 5 || na.contains(nb) || nb.contains(na)) continue
                val k = (minOf(na.length, nb.length) - 1 downTo 4).firstOrNull { na.endsWith(nb.substring(0, it)) } ?: continue
                resultat += enTitre(na + nb.substring(k))
            }
        }
        return resultat.distinct()
    }

    // ------------------------------------------------ Degré et contenant

    private val regexDegre = Regex("(\\d{1,2})\\s*(?:[,.]\\s*(\\d))?\\s*%\\s*(?:VOL|ALC|$)", RegexOption.IGNORE_CASE)

    fun trouverDegre(lignes: List<String>): String? = lignes.firstNotNullOfOrNull { l ->
        regexDegre.find(l.replace("°", "%"))?.let { m ->
            val entier = m.groupValues[1].toInt()
            if (entier !in 8..22) null
            else if (m.groupValues[2].isNotEmpty()) "$entier,${m.groupValues[2]} %" else "$entier %"
        }
    }

    private val regexVolume = Regex("(\\d{1,4}(?:[,.]\\d{1,2})?)\\s*(CL|ML|L|LITRES?)(?![\\p{L}])", RegexOption.IGNORE_CASE)

    fun trouverContenance(lignes: List<String>): String? = lignes.firstNotNullOfOrNull { l ->
        regexVolume.findAll(l).firstNotNullOfOrNull { m ->
            val v = m.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return@firstNotNullOfOrNull null
            val cl = when (m.groupValues[2].uppercase()) { "CL" -> v; "ML" -> v / 10; else -> v * 100 }
            when (Math.round(cl * 10).toInt()) {
                375 -> "37,5 cl"; 500 -> "50 cl"; 750 -> "75 cl"; 1500 -> "150 cl"; 3000 -> "300 cl"; else -> null
            }
        }
    }
}
