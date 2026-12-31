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
        "BORDEAUX", "BORDEAUX SUPERIEUR", "COTES DE BORDEAUX", "BOURGOGNE", "BOURGOGNE COTE CHALONNAISE", "BOURGOGNE COTES DU COUCHOIS", "LANGUEDOC", "PAYS D OC",
        "COTES DU RHONE", "CHAMPAGNE", "RIESLING", "PINOT GRIS", "PINOT BLANC", "GEWURZTRAMINER", "SYLVANER",
        "SAVOIE", "CORSE", "MOSEL", "PORT", "RIOJA",
        // IGP et vins sans appellation : choisis seulement si rien de plus précis n'est lu.
        "VIN DE FRANCE", "VIN DE TABLE", "VAL DE LOIRE", "VAR", "AUDE", "ATLANTIQUE", "MEDITERRANEE", "ARDECHE", "PERIGORD", "CEVENNES",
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
        "(?iu)(?<![\\p{L}])(CH\\p{L}TEAU|CH\\.|DOMAINE|DOM\\.|CLOS|MAISON|MAS|CAVE|CAVES|COMTE|VIGNOBLES|TENUTA|BODEGAS?|QUINTA|WEINGUT|ESTATE|FAMILLE|CASTELLO|CANTINA|FATTORIA|PODERE|SCHLOSS|HERDADE|MASSERIA|CELLER|KTIMA)(?![\\p{L}])",
    )
    private val annee = Regex("\\b(19[4-9]\\d|20\\d\\d)\\b")
    private val avantAnneeAIgnorer = Regex("(^| )(DEPUIS|SINCE|FONDEE?|CREEE?|ESTABLISHED|EST|ANNO|LOT|BP)( EN| IN)?\\s*$")
    /** « Médaille d'or 2018 », « Concours … 2018 » : l'année du concours, toujours après le millésime. */
    private val avantAnneeDeConcours = Regex("(^| )(OR|ARGENT|BRONZE|GOLD|SILVER|MEDAILLE|MEDAL|CONCOURS|NATIONALES?|INTERNATIONALE?S?|DECANTER|PRIX)\\s*$")
    private val ligneDeConcours = Regex("(^| )(MEDAILLES?|MEDAL|CONCOURS|CHALLENGE|COMPETITION|AWARDS?)( |$)")
    /** « 26/06/2021 », « 2021.06.26 » : une date d'emballage ou de péremption. */
    private val dateEnChiffres = Regex("\\d{1,2}[/.-]\\d{1,2}[/.-]\\d{4}|\\d{4}[/.-]\\d{1,2}[/.-]\\d{1,2}|(?<![\\d/.-])\\d{1,2}/\\d{4}")
    private val mentionAppellation = Regex("APPELLATION (.+?) (CONTROLEE|PROTEGEE|D ORIGINE)")

    private data class Nom(val normalise: String, val appellation: Appellation)

    private val noms: List<Nom> = BaseAppellations.toutes.flatMap { ap ->
        (listOf(ap.nom) + ap.alias).map { Nom(Texte.normaliser(it), ap) }
    }

    fun identifier(lues: List<String>, anneeCourante: Int, connus: List<String> = Producteurs.connus): Identification {
        val texte = lues.joinToString("\n")
        val lignes = lues.map(::lettresFrancaises)
        val norm = " " + Texte.normaliser(lignes.joinToString(" ")) + " "
        val millesime = trouverMillesime(lignes, anneeCourante)
        var appellation = trouverAppellation(norm, lignes)
        appellation = appellation?.let { preciser(it, norm, millesime) }
        appellation = appellation?.let { typeDeVinDoux(it, norm) ?: blancDuMedoc(it, norm, millesime) ?: grandCruAlsace(it, norm, lignes) ?: it }
        var noms = corrigerAvecConnus(lignes, candidatsProducteur(lignes, appellation), connus, VinsConnus.domaines) { nom ->
            appellation?.let { VinsConnus.faitUn(nom, it) } == true
        }
        var vin = noms.take(2).firstNotNullOfOrNull { VinsConnus.trouver(it, appellation, norm) }
        val memeNom = BaseAppellations.toutes.filter { it.nom == appellation?.nom }
        val couleurSupposee = memeNom.size > 1 && couleurLue(norm) == null && appellation?.couleur != Couleur.LIQUOREUX
        if (couleurSupposee) {
            // Couleur non écrite : celle du vin de la base (« Meursault » rouge de tel domaine) vaut mieux qu'une supposition.
            if (vin == null) vin = noms.take(2).firstNotNullOfOrNull { n ->
                memeNom.firstNotNullOfOrNull { VinsConnus.trouver(n, it, norm) }
            }
            memeNom.firstOrNull { it.couleur == vin?.couleur }?.let { appellation = it }
        }
        // Le nom du domaine n'est pas lu, mais celui de la cuvée ne se trouve que chez lui.
        if (vin == null && noms.none { it in VinsConnus.nomsDesDomaines || it in connus }) {
            VinsConnus.parCuvee(norm, appellation)?.let { vin = it; noms = listOf(it.domaine) + noms }
        }
        // « Canon » de Sylvie Spielmann n'est pas Château Canon : le domaine est celui de la cuvée reconnue.
        vin?.takeIf { it.assemblage && it.domaine in noms }?.let { noms = listOf(it.domaine) + (noms - it.domaine) }
        // Un assemblage alsacien n'a pas l'appellation du premier cépage cité.
        vin?.takeIf { it.assemblage && appellation?.region == "Alsace" && appellation?.couleur == Couleur.BLANC }
            ?.let(VinsConnus::appellationDe)?.takeIf { it.nom.startsWith("Alsace Grand Cru") == appellation!!.nom.startsWith("Alsace Grand Cru") }
            ?.let { appellation = it }
        // Appellation illisible mais cuvée reconnue : on reprend l'appellation de la cuvée.
        val nonLue = appellation == null
        if (nonLue && vin != null) appellation = VinsConnus.appellationDe(vin!!)
        // Ni appellation ni cuvée lisibles (« Château Simone » n'écrit que son nom devant) : l'appellation du domaine.
        var couleurDuDomaine = false
        if (appellation == null) noms.firstOrNull()?.let { nom ->
            appellation = VinsConnus.appellationDuDomaine(nom, norm)?.let { preciser(it, norm, millesime) }
            couleurDuDomaine = couleurLue(norm) == null && BaseAppellations.toutes.count { it.nom == appellation?.nom } > 1
            vin = VinsConnus.trouver(nom, appellation, norm)
        }
        return Identification(noms.firstOrNull().orEmpty(), appellation, millesime, texte, noms.drop(1).take(5),
            degre = trouverDegre(lignes), contenance = trouverContenance(lignes), vin = vin,
            couleurSupposee = couleurSupposee || couleurDuDomaine, appellationDeduite = nonLue && appellation != null)
    }

    /** Champagne d'une année, porto tawny… : la fiche du type exact. */
    private fun preciser(ap: Appellation, norm: String, millesime: Int?): Appellation = when {
        ap.nom == "Champagne" && millesime != null -> BaseAppellations.toutes.first { it.nom == "Champagne millésimé" }
        ap.nom == "Porto" -> typeDePorto(norm) ?: ap
        else -> ap
    }

    /** Le lecteur du téléphone voit parfois des accents vietnamiens (« CHẤTEAU », « Rộsé ») : on rend l'accent français. */
    private fun lettresFrancaises(s: String): String = if (s.all { it.code < 0x1E00 && it != 'đ' && it != 'İ' }) s else buildString {
        for (c in s) append(
            when (c) {
                in "ấầẩẫậ" -> 'â'; in "ẤẦẨẪẬ" -> 'Â'; in "ảạắằẳẵặ" -> 'a'; in "ẢẠẮẰẲẴẶ" -> 'A'
                in "ếềểễệ" -> 'ê'; in "ẾỀỂỄỆ" -> 'Ê'; in "ẻẽẹ" -> 'e'; in "ẺẼẸ" -> 'E'
                in "ốồổỗộ" -> 'ô'; in "ỐỒỔỖỘ" -> 'Ô'; in "ỏọớờởỡợ" -> 'o'; in "ỎỌỚỜỞỠỢ" -> 'O'
                in "ỉị" -> 'i'; in "ỈỊİ" -> 'I'; in "ủụứừửữự" -> 'u'; in "ỦỤỨỪỬỮỰ" -> 'U'; 'đ' -> 'd'
                else -> c
            },
        )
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

    /**
     * Ambré, tuilé, grenat… : le type d'un vin doux du Roussillon, souvent écrit loin du nom, change la garde et les accords.
     * « Maury » seul désigne le rouge sec ; un type ou « vin doux naturel » en fait un vin doux.
     */
    private fun typeDeVinDoux(ap: Appellation, norm: String): Appellation? {
        fun lu(vararg mots: String) = mots.any { " $it " in norm }
        fun fiche(nom: String, couleur: Couleur = Couleur.LIQUOREUX) = BaseAppellations.toutes.first { it.nom == nom && it.couleur == couleur }
        if (ap.nom == "Côtes Catalanes" || ap.nom == "Côte Vermeille") return if (lu("RANCIO")) fiche("Rancio sec", Couleur.BLANC) else null
        if (ap.nom !in setOf("Rivesaltes", "Maury", "Banyuls") || (ap.nom == "Maury" && lu("MAURY SEC"))) return null
        val banyuls = ap.nom == "Banyuls"
        return when {
            lu("AMBRE") -> fiche("${ap.nom} ambré")
            lu("TUILE") || (banyuls && lu("TRADITIONNEL")) -> fiche(if (banyuls) "Banyuls traditionnel" else "${ap.nom} tuilé")
            lu("GRENAT", "RIMAGE") -> fiche(if (banyuls) "Banyuls rimage" else "${ap.nom} grenat")
            lu("VIN DOUX NATUREL", "HORS D AGE") -> fiche(ap.nom)
            else -> null
        }
    }

    /** Le Médoc n'a droit au blanc que depuis le millésime 2025. */
    private fun blancDuMedoc(ap: Appellation, norm: String, millesime: Int?): Appellation? =
        if (ap.nom == "Médoc" && (millesime ?: 0) >= 2025 && couleurLue(norm) == Couleur.BLANC)
            BaseAppellations.toutes.first { it.nom == "Médoc blanc" } else null

    /**
     * Le riesling d'un Grand cru d'Alsace a sa fiche (garde plus longue). L'étiquette écrit « Grand Cru », le cépage et le lieu-dit
     * séparément : « Alsace Grand Cru » avec riesling pour seul cépage, ou « Riesling » avec « Grand Cru Brand » sur une ligne courte.
     */
    private fun grandCruAlsace(ap: Appellation, norm: String, lignes: List<String>): Appellation? {
        fun fiche(nom: String) = BaseAppellations.toutes.first { it.nom == nom }
        val riesling = " RIESLING " in norm && AUTRES_CEPAGES_ALSACE.none { " $it " in norm }
        if (ap.nom == "Alsace Grand Cru") return if (riesling) fiche("Alsace Grand Cru Riesling") else null
        if (ap.region != "Alsace" || ap.couleur != Couleur.BLANC || ap.nom == "Alsace Grand Cru Riesling") return null
        // Une phrase (« nos parcelles voisines du Grand Cru Brand ») ne dit rien du vin lui-même.
        val courtes = lignes.map { Texte.normaliser(it) }.filter { it.count { c -> c == ' ' } < 7 }.joinToString(" ", " ", " ")
        if (!GrandsCrusAlsace.annonce(courtes)) return null
        return if (riesling) fiche("Alsace Grand Cru Riesling") else fiche("Alsace Grand Cru").takeIf { " RIESLING " !in norm }
    }
    private val AUTRES_CEPAGES_ALSACE = listOf("GEWURZTRAMINER", "GEWURZ", "PINOT", "MUSCAT", "SYLVANER")

    /** [lignes] : les mêmes textes ligne par ligne, pour préférer un nom seul sur sa ligne à un mot d'une phrase. */
    fun trouverAppellation(texteNormalise: String, lignes: List<String> = listOf(texteNormalise)): Appellation? {
        val norm = " " + texteNormalise.trim() + " "
        val mots = norm.trim().split(' ').filter { it.isNotEmpty() }
        val mention = mentionAppellation.findAll(norm).map { " ${it.groupValues[1]} " }.toList()

        val lignesNorm = lignes.map { Texte.normaliser(it) }
        val seules = lignesNorm.filter { it in nomsAppellations }.toSet()
        // « … négociant à 21700 Nuits-Saint-Georges » : l'adresse de celui qui met en bouteille, pas l'appellation.
        val horsAdresses = lignesNorm.zip(lignes).filterNot { (n, brut) -> estAdresse(n, brut) }
            .joinToString("  ", " ", " ") { it.first }

        // « Château Canon » n'est pas « Château-Chalon », ni « Vega Sicilia » un vin de Sicile.
        val domainesLus = domainesConnus.filter { it in norm }

        var meilleur: Nom? = null
        var meilleurScore = Int.MIN_VALUE
        for (n in noms) {
            val (distance, passage) = (if (norm.contains(" ${n.normalise} ")) 0 to n.normalise else plusProche(n.normalise, mots))
                ?: continue
            if (distance > tolerance(n.normalise.length)) continue
            if (domainesLus.any { " $passage " in it && (distance > 0 || it in domainesAuNomDeLieu) }) continue
            var score = n.normalise.length - 30 * distance
            if (n.normalise != "ALSACE" && mention.any { it.contains(" $passage ") }) score += 1000
            if (n.normalise in generiques) score -= 100
            // « Appellation Cabernet d'Anjou Cont… », fin de ligne illisible. « Appellation Alsace » laisse la place au cépage.
            if (n.normalise != "ALSACE" && " APPELLATION $passage " in norm) score += 60
            if (distance == 0 && seules.any { " $it " in " ${n.normalise} " }) score += 50
            if (distance == 0 && " ${n.normalise} " !in horsAdresses && " ${n.normalise} " in " " + lignesNorm.joinToString("  ") + " ") score -= 150
            // Un seul mot mal lu (« Bellot » pour « Bellet ») : seulement s'il est seul sur sa ligne, pas au milieu d'une phrase.
            if (distance > 0 && ' ' !in n.normalise && (passage in motsOrdinaires ||
                    (n.normalise.length < 9 && passage !in lignesNorm && mention.none { " $passage " in it }))) continue
            // Et « les arômes » (Les Abymes) dans une description : le nom doit occuper au moins la moitié de sa ligne.
            if (distance > 1 && n.normalise.length < 12 && lignesNorm.none { passage in it && passage.length * 2 >= it.length }) continue
            if (score > meilleurScore) { meilleurScore = score; meilleur = n }
        }
        // Lettres collées, espacées ou mal lues (« SAN CERRE », « CLAIRETTE DEDIE ») : on compare sans les espaces.
        val sur = meilleur?.takeIf { meilleurScore >= 0 && it.normalise !in generiques }
        espacesIgnores(lignesNorm.zip(lignes).filterNot { (n, brut) -> estAdresse(n, brut) || domainesLus.any { it in " $n " } }.map { it.first }, sur, meilleur != null)?.let { meilleur = it }
        // « Vin jaune » est écrit en plus de l'appellation du Jura, qui ne dit pas de quel vin il s'agit.
        if ("VIN JAUNE" in lignesNorm && meilleur?.appellation?.nom in setOf("Côtes du Jura", "Arbois", "L'Étoile")) {
            BaseAppellations.toutes.firstOrNull { it.nom == "Vin Jaune" }?.let { return it }
        }
        return meilleur?.let { choisirCouleur(it.appellation, norm) }
    }

    /** Le nom du domaine contient celui d'une appellation, qui n'est pas la sienne. */
    private val domainesAuNomDeLieu = setOf(" VEGA SICILIA ", " ALINE BEAUNE ")

    private val domainesConnus: List<String> by lazy { Producteurs.connus.map { " ${Texte.normaliser(it)} " } }

    private val nomsColles: List<Pair<String, Nom>> by lazy { noms.map { it.normalise.replace(" ", "") to it }.filter { it.first.length >= 7 } }

    /**
     * L'appellation lue sans tenir compte des espaces. [deja] : celle trouvée normalement ; on ne la remplace que par un nom
     * long écrit sans faute. Sans elle, une lettre sur cinq peut être fausse, si le nom occupe l'essentiel de sa ligne ; aucune si une appellation générale ([vague], « Bordeaux ») est déjà lue.
     */
    private fun espacesIgnores(lignes: List<String>, deja: Nom?, vague: Boolean): Nom? {
        val collees = lignes.map { it to it.replace(" ", "") }
        nomsColles.filter { (c, n) -> n.normalise !in generiques && c.length >= 12 && collees.any { (l, colle) -> c in colle && n.normalise !in l } }
            .maxByOrNull { it.first.length }?.let { (c, n) -> if (deja == null || c.length > deja.normalise.length) return n }
        if (deja != null) return null
        var meilleur: Nom? = null
        var note = 0.0
        for (l in lignes) {
            val mots = l.split(' ').filter { it.isNotEmpty() }
            val total = mots.sumOf { it.length }
            if (mots.size > 8 || total < 6) continue
            for (i in mots.indices) for (j in i + 1..mots.size) {
                val passage = mots.subList(i, j).joinToString("")
                if (passage.length < 6 || passage.length * 2 < total || passage in motsOrdinaires || passage in vocabulaire) continue
                for ((c, n) in nomsColles) {
                    val tol = if (c.length >= 10) c.length / 5 else if (passage.length == total) 1 else 0
                    if (kotlin.math.abs(c.length - passage.length) > tol || (tol > 0 && passage[0] != c[0] && passage.last() != c.last())) continue
                    val d = Texte.distance(c, passage, tol)
                    if (d > tol || (vague && d > 0)) continue
                    val v = c.length * (1 - 3.0 * d / c.length) - if (n.normalise in generiques) 5 else 0
                    if (v > note) { note = v; meilleur = n }
                }
            }
        }
        return meilleur
    }

    private fun estAdresse(normalise: String, brut: String) = adresse.containsMatchIn(normalise) || codePostal.containsMatchIn(brut)

    private val adresse = Regex("(^| )(NEGOCIANTS?|ELEVEURS?|PROPRIETAIRES?|RECOLTANTS?|VIGNERONS? A|VITICULTEURS?|SCEA|EARL|GAEC|SARL|S C E A|E A R L) ")
    private val codePostal = Regex("(^|[^\\d])\\d{5}([^\\d]|$)|(^|[^\\p{L}])F[- ]?\\d{4,5}([^\\d]|$)")

    /** Mots courants à une lettre d'une appellation (« carton » / Corton, « montagne » / Montagny, « belle » / Bellet). */
    private val motsOrdinaires = setOf(
        "CARTON", "CORDON", "GRAVE", "GRAVEE", "MONTAGNE", "MONTAGNES", "BELLE", "BELLES", "HERITAGE", "CARIGNAN", "CHARENTES",
        "VILLAGE", "FLEURI", "MARGOT", "POMMIER", "ROMAINE", "SAVOIR", "CHARMES", "LOUPIOT", "PALETTES", "COLLINE", "COLLINES",
    )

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
    internal fun choisirCouleur(trouvee: Appellation, norm: String): Appellation {
        val memeNom = BaseAppellations.toutes.filter { it.nom == trouvee.nom }
        if (memeNom.size == 1) return trouvee
        return memeNom.firstOrNull { it.couleur == couleurLue(norm) }
            ?: memeNom.firstOrNull { it.couleur == couleurHabituelle[it.nom] }
            ?: memeNom.firstOrNull { it.couleur == Couleur.ROUGE }
            ?: trouvee
    }

    /** La couleur écrite sur l'étiquette, ou celle des cépages cités ; null si rien ne la donne. */
    internal fun couleurLue(norm: String): Couleur? = when {
        motsRose.any { it in norm } -> Couleur.ROSE
        motsBlanc.any { it in norm } -> Couleur.BLANC
        motsRouge.any { it in norm } -> Couleur.ROUGE
        else -> couleurParCepages(norm)
    }

    /** Appellations de plusieurs couleurs où le rouge n'est pas le cas le plus courant. */
    private val couleurHabituelle = mapOf(
        "Meursault" to Couleur.BLANC, "Chassagne-Montrachet" to Couleur.BLANC, "Saint-Aubin" to Couleur.BLANC,
        "Puligny-Montrachet" to Couleur.BLANC, "Vin de Savoie" to Couleur.BLANC, "Côtes de Thau" to Couleur.BLANC,
        "Franche-Comté" to Couleur.BLANC, "Palette" to Couleur.BLANC, "Côtes de Provence" to Couleur.ROSE,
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
            val norm = Texte.normaliser(chiffres(ligne.replace(dateEnChiffres, " ")))
            for (m in annee.findAll(norm)) {
                val a = m.value.toInt()
                if (a > anneeCourante) continue
                val avant = norm.substring(0, m.range.first)
                if (avantAnneeAIgnorer.containsMatchIn(avant)) continue
                if (avantAnneeDeConcours.containsMatchIn(avant) || ligneDeConcours.containsMatchIn(norm)) continue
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

    private val anneeMalLue = Regex("(?<![\\p{L}\\d])2 ?[0Oo] ?[012OoIl] ?[\\dOoIl](?![\\p{L}\\d])")

    /** « 2O18 », « 2 O I 7 » : une année dont les zéros et les uns sont lus comme des lettres. */
    private fun chiffres(ligne: String) = anneeMalLue.replace(ligne) { m ->
        m.value.replace(" ", "").map { when (it) { 'O', 'o' -> '0'; 'I', 'l' -> '1'; else -> it } }.joinToString("")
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
        val propres = lignes.map { debutCoupe(it.trim()) }.filter { it.length >= 3 }
        val colles = appellation?.let { (listOf(it.nom) + it.alias).map { a -> Texte.normaliser(a).replace(" ", "") } }.orEmpty()
        // « Sanserre » (Sancerre) : l'appellation mal lue n'est pas le nom du domaine.
        fun appellationMalLue(n: String): Boolean {
            val c = n.replace(" ", "")
            return colles.any { it.length >= 7 && kotlin.math.abs(it.length - c.length) <= it.length / 3 && Texte.distance(it, c, it.length / 3) <= it.length / 3 }
        }
        val nomsAppellation = appellation?.let { (listOf(it.nom) + it.alias).map(Texte::normaliser) }.orEmpty()
        val resultat = LinkedHashMap<String, String>() // clé normalisée -> texte affiché

        fun ajouter(brut: String) {
            val t = brut.trim().trim(',', '.', '-', ' ')
            val n = Texte.normaliser(t)
            if (n.length < 4 || n in resultat || seulMotCle.matches(n) || " BOUTEILLE" in " $n") return
            // « Château Grand Marchand » est un nom ; « Moelleux », « Vin Biologique » ou « Château de 2017 » n'en sont pas.
            val mots = n.split(' ')
            if (mots.all { it in motsCle || it.all(Char::isDigit) || (it in vocabulaire && !motsProducteur.containsMatchIn(t)) }) return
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
            .forEach { ajouter(it.substring(motsProducteur.find(it)!!.range.first).split(lieu)[0]) }
        propres.filter { ressembleAUnNom(it, nomsAppellation) && !appellationMalLue(Texte.normaliser(it)) }.take(4).forEach(::ajouter)
        return resultat.values.toList()
    }

    /** « Domaine Exemple à Beaune » : le nom s'arrête avant le lieu. */
    private val lieu = Regex("\\s+à\\s*:?\\s+(?=\\p{Lu})")
    private val grandVin = Regex("^(MIS|MISE) |^\\w{0,5}RAND VIN( |$)")
    private val initiale = Regex("^(\\p{Lu}{1,2})\\. ?(?=\\p{Lu})")
    private val chateauCoupe = Regex("^(h[aâ]teau|[aâ]teau)(?= )", RegexOption.IGNORE_CASE)
    private val domaineCoupe = Regex("^o?maine(?= )", RegexOption.IGNORE_CASE)

    /** Bord de l'étiquette ou arrondi de la bouteille : « hâteau Galan » pour « Château Galan ». */
    private fun debutCoupe(ligne: String) = ligne.replace(chateauCoupe, "Château").replace(domaineCoupe, "Domaine")

    private val motsGeneriques = setOf(
        "GRAND", "VIN", "VINS", "APPELLATION", "CONTROLEE", "PROTEGEE", "MIS", "BOUTEILLE", "PRODUCT", "PRODUIT",
        "FRANCE", "WINE", "RED", "WHITE", "ROUGE", "BLANC", "ROSE", "CONTIENT", "SULFITES", "ALC", "VOL", "CL", "ML",
        "BRUT", "SEC", "DEMI", "CRU", "CLASSE", "RECOLTE", "MILLESIME", "PREMIER", "CUVEE", "RESERVE", "OF",
    )

    /** Mots de l'étiquette qui, seuls, ne désignent jamais un domaine : « Produit de France » n'est pas « Château de France ». */
    private val vocabulaire: Set<String> by lazy {
        motsGeneriques + (cepagesBlancs + cepagesRouges).flatMap { it.split(' ') } - "NOIR" - "PETIT" - "PETITE" - "GROS" + setOf(
            "FRANCE", "FRENCH", "FRANCAIS", "FRANCAISE", "PRODUCE", "PRODUCED", "PRODUITE", "ESPAGNE", "ITALIE", "EUROPE", "EUROPEENNE",
            "COMMUNAUTE", "UNION", "VIGNERON", "VIGNERONS", "VIGNE", "VIGNES", "VIEILLE", "VIEILLES", "PERE", "FILS", "ET", "EN", "AU", "BY", "IN",
            "SAUVIGNON", "GRENACHE", "PINOT", "MUSCAT", "CREMANT", "LOIRE", "BORDEAUX", "BOURGOGNE", "PROVENCE", "LANGUEDOC", "ALSACE", "CHAMPAGNE",
            "RHONE", "GASCOGNE", "BEAUJOLAIS", "SUD", "PAYS", "COTES", "COTE", "COTEAUX", "TERRE", "TERRES", "TERROIR", "TERROIRS", "COLLINE",
            "GRANDE", "PREMIUM", "EXCELLENCE", "QUALITE", "DOUX", "SAVEUR", "SAVEURS", "INTENSE", "ROND", "ELEGANT", "EQUILIBRE", "FRUIT", "LEGER",
            "INGREDIENTS", "VOLUME", "NET", "AGRICOLE", "NOIRS", "NOUVEAU", "PRIMEUR", "VENDANGE", "VENDANGES", "CEPAGE", "CEPAGES", "SELECTION", "TRADITION", "PRESTIGE", "EXPRESSION", "COLLECTION",
            "AGRICULTURE", "BIOLOGIQUE", "BIO", "ORGANIQUE", "ORGANIC", "NATUREL", "VEGAN", "CERTIFIE", "FRAIS", "FRUITE", "FRUITEE", "MOELLEUX", "EXTRA",
            "SUPERIEUR", "VILLAGES", "ORIGINE", "MAIN", "MARQUE", "DEPOSEE", "MOUSSEUX",
        )
    }

    internal fun motDEtiquette(mot: String) = mot in vocabulaire || mot in motsDePhrase || mot in motsDAppellation

    private val motsDAppellation: Set<String> by lazy { nomsAppellations.flatMap { it.split(' ') }.toSet() }
    /** « D'ORIGINE PRoTÉG », « ellation … Contrôlé » : la mention légale, même abîmée. */
    private val mentionAbimee = Regex("(^| )(ORIGI|ORIG |PROTEG|PROT |CONTROL|[A-Z]{0,4}ELLATI?ON|DORIGINE)")

    /** Mots des phrases et des mentions légales : la ligne n'est pas un nom. */
    private val motsDePhrase = setOf(
        "EST", "SONT", "NOUS", "VOUS", "POUR", "AVEC", "DANS", "PAR", "VOTRE", "NOTRE", "CETTE", "CE", "SES", "QUI", "QUE", "UNE",
        "SELECTIONNE", "SELECTIONNEE", "RECOMMANDE", "RECOMMANDEE", "INDICATION", "GEOGRAPHIQUE", "METHODE", "TRADITIONNELLE", "TRADITIONNELL",
        "CONCOURS", "MEDAILLE", "NATIONAL", "PROPRIETE", "PROPRIETAIRE", "PROPRIETAIRES", "RECOLTANT", "SERVIR", "CONSOMMER", "BOUTEILLE", "BOUTEILLES",
        "DEPUIS", "ELEVE", "ELABORE", "VINIFIE", "PRODUIT", "PRODUITE", "AROMES", "ROBE", "NEZ", "BOUCHE", "SULFITE", "SULPHITES", "SULFITER", "SULFIET", "SULFITI",
        "SOLFITI", "SULFIITTEJA", "SULFIETEN", "ENTHALT", "CONTAINS", "CONTIENE", "BEVAT", "PRODUCT", "MINISTERE", "GARANTIE", "CERTIFIE", "AROMATISEE",
        "BOISSON", "CONSEIL", "CONSEILS", "DEGUSTATION", "OUVERTURE", "CONDITIONNE", "EXPLOITATION", "PROTEGEE", "CONTROLEE", "ENTRE", "ALCOOL", "GRAPPES", "INDEPENDANT",
    )

    private val motsDeLiaison = setOf("DE", "DU", "DES", "D", "L", "LA", "LE", "LES", "ET", "AU", "AUX", "EN", "A")

    /** Écarte les bribes illisibles (« Dew.a »), les mentions légales et le nom de l'appellation. */
    private fun ressembleAUnNom(ligne: String, nomsAppellation: List<String>): Boolean {
        if (ligne.length > 40 || ligne.any { it.isDigit() }) return false
        // « D. Dupont » : le point d'une initiale est permis.
        if (Regex("[.:;/|_()\\[\\]{}<>@#%*+=?!]").containsMatchIn(ligne.replace(initiale, "$1 "))) return false
        val lettres = ligne.count { it.isLetter() }
        if (lettres < 6 || lettres < ligne.count { it != ' ' } * 0.85) return false
        val n = Texte.normaliser(ligne)
        // « hâäteau » : le mot château mal lu, sans le nom.
        if (Texte.distance("CHATEAU", n, 2) <= 2) return false
        val mots = n.split(' ')
        // Une lettre isolée au plus : une initiale, ou une lettre répétée par la lecture (« MICHEL L DUPONT »).
        if (mots.size !in 1..5 || mots.count { it.length < 2 } > 1 || (mots.any { it.length < 2 } && lettres < 8 && !initiale.containsMatchIn(ligne))) return false
        if (grandVin.containsMatchIn(n) || mentionAbimee.containsMatchIn(n)) return false
        if (mots.size == 1 && n.length < 6) return false
        if (mots.any { it in motsDePhrase } || mots.last() in motsDeLiaison) return false
        // « ment et des », « fin et fruité » : un bout de phrase commence par une minuscule, un nom par « les », « de la »… au plus.
        if (ligne.trim().first().isLowerCase() && (',' in ligne || (mots.size > 2 && mots.first() !in motsDeLiaison))) return false
        if (mots.all { it in motsCle || it in vocabulaire } || n in cepagesRouges) return false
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
    private class Connu(val nom: String, val n: String, val coeur: String, ambigu: Boolean, val etendu: Boolean = false) {
        val colle = coeur.replace(" ", "")
        val lettres = colle.length
        val ambigu = ambigu || coeur in prenoms
        val type = typeDeNom(nom)
        /** Fait seulement de mots d'étiquette (« Château de France », « Maison Père & Fils ») : il faut le lire en entier. */
        val generique = coeur.split(' ').all { it in vocabulaire }
    }

    /** Prénoms et mots courants qui sont aussi des châteaux connus (« Château des Jacques », « Château Olivier »). */
    private val prenoms = setOf("JACQUES", "OLIVIER", "CHEVALIER", "SALES", "GUILLAUME", "PIERRE", "SAINT PIERRE", "MILLE", "ORMES", "TOUR", "CROIX", "CHENE", "CLOCHER")

    /** « Maison Chanson » et « Domaine Chanson » : la même famille. */
    private val typesVoisins = setOf(setOf("MAISON", "DOMAINE"), setOf("MAISON", "CAVE"))

    /** CHATEAU, DOMAINE, CLOS, MAS, MAISON ou CAVE selon le premier de ces mots ; null s'il n'y en a pas. */
    private fun typeDeNom(texte: String): String? = Texte.normaliser(texte).split(' ').firstNotNullOfOrNull {
        when (it) { "CHATEAU", "CH" -> "CHATEAU"; "DOMAINE", "DOM" -> "DOMAINE"; "CLOS" -> "CLOS"; "MAS" -> "MAS"; "MAISON" -> "MAISON"; "CAVE", "CAVES" -> "CAVE"; else -> null }
    }

    /** Cherche un nom connu dans le texte lu, malgré les fautes de lecture (une lettre sur six environ). */
    private fun reconnaitre(texte: String, connus: List<Connu>, texteEntier: String, confirme: (String) -> Boolean = { false }): Connu? {
        val n = Texte.normaliser(texte)
        val c = coeur(n)
        if (c.replace(" ", "").length < 4) return null
        val colle = c.replace(" ", "")
        val type = typeDeNom(texte)
        val aMotCle = motsProducteur.containsMatchIn(texte) || " CHATEAU " in " $n "
        return connus.mapNotNull { k ->
            if (k.lettres < 4) return@mapNotNull null
            // « Château Margaux » ne doit pas sortir d'une ligne « MARGAUX » qui est l'appellation.
            if (k.ambigu && !aMotCle) return@mapNotNull null
            if (k.generique) return@mapNotNull if (n == k.n) k to 0 else null
            // « Clos des Patris » n'est pas « Château Patris », ni « Mas Olivier » « Château Olivier ».
            if (type != null && k.type != null && type != k.type && setOf(type, k.type) !in typesVoisins) return@mapNotNull null
            if (k.etendu) {
                // Domaine de la grande liste : la ligne entière est le nom, ou un nom assez long lu presque sans faute.
                // Sans « Château » nulle part sur l'étiquette, « Les Ormes » n'est pas « Château les Ormes ».
                if (type == null && !(c == k.coeur && k.lettres >= 9) && (k.type == "CHATEAU" && "ATEAU" !in texteEntier || k.type == "DOMAINE" && "DOMAIN" !in texteEntier)) return@mapNotNull null
                if (c == k.coeur) return@mapNotNull k to 0
                if (k.lettres < 6 || (!aMotCle && k.lettres < 9)) return@mapNotNull null
                val tol = k.coeur.length / 7
                // « Château Bois-Fleurd » (lettres anglaises) : une faute de plus si l'appellation lue est bien la sienne.
                val large = if (type != null && type == k.type && k.lettres >= 9) tol + 1 else tol
                if (kotlin.math.abs(c.length - k.coeur.length) > large) return@mapNotNull null
                val d = Texte.distance(c, k.coeur, large)
                return@mapNotNull if (d <= tol || d <= large && confirme(k.nom)) k to d else null
            }
            val tolerance = maxOf(1, k.coeur.length / 6)
            val d = if (kotlin.math.abs(colle.length - k.colle.length) > tolerance) tolerance + 1 else minOf(Texte.distance(c, k.coeur, tolerance), Texte.distance(colle, k.colle, tolerance))
            when {
                d > 0 && !aMotCle && k.lettres < 7 && !(k.type == "CHATEAU" && "ATEAU" in texteEntier) -> null // « Terres » n'est pas « Torres »
                d <= tolerance -> k to d
                k.coeur.length >= 7 && " $c ".contains(" ${k.coeur} ") -> k to tolerance + 1
                else -> null
            }
        }.minWithOrNull(compareBy<Pair<Connu, Int>> { it.second }.thenBy { if (it.first.etendu) 1 else 0 })?.first
    }

    /** Remplace les noms mal lus par leur orthographe connue, et met en tête les noms connus trouvés sur l'étiquette. */
    fun corrigerAvecConnus(
        lignes: List<String>, candidats: List<String>, connus: List<String>, etendus: List<String> = emptyList(),
        /** Ce domaine de la grande liste fait-il l'appellation lue ? */
        confirme: (String) -> Boolean = { false },
    ): List<String> {
        val liste = connus.filter { it.isNotBlank() }.distinct().map {
            val n = Texte.normaliser(it)
            val c = coeur(n)
            Connu(it, n, c, c in nomsAppellations)
        }
        val trouves = LinkedHashSet<String>()
        val texteEntier = Texte.normaliser(lignes.joinToString(" "))
        // « Château Rouget », lu en entier sur sa ligne, n'est pas Château Pouget, si connu soit-il.
        val grandeListe = if (etendus.isEmpty()) emptyList() else listeEtendue(etendus)
        val exactes = lignes.filter { l ->
            val n = Texte.normaliser(l)
            if (n.substringBefore(' ') !in setOf("CHATEAU", "DOMAINE", "CLOS")) return@filter false
            (liste.firstOrNull { it.n == n } ?: grandeListe.firstOrNull { it.n == n })?.let { trouves += it.nom } != null
        }.toSet()
        (lignes + candidats).filter { it !in exactes }.forEach { l -> reconnaitre(l, liste, texteEntier)?.let { trouves += it.nom } }
        // Puis les ~9 000 domaines de X-Wines, seulement là où aucun nom de la liste courte ou de la cave n'a été trouvé.
        if (etendus.isNotEmpty()) {
            val grande = listeEtendue(etendus)
            (lignes + candidats).forEach { l ->
                if (reconnaitre(l, liste, texteEntier) == null) reconnaitre(l, grande, texteEntier, confirme)?.let { k ->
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
    fun recollerLignes(toutes: List<LigneLue>, largeur: Int? = null): List<String> {
        val lignes = sansVoisines(toutes, largeur)
        val recollees = lignes.filter { seulMotCle.matches(Texte.normaliser(it.texte)) }.mapNotNull { mc ->
            lignes.filter { it !== mc && it.haut >= mc.haut + mc.hauteur / 2 && it.haut - mc.bas < mc.hauteur * 3 }
                .filter { chevauche(it, mc) && peutSuivreChateau(Texte.normaliser(it.texte)) }
                .minByOrNull { it.haut }
                ?.let { "${mc.texte.trim()} ${it.texte.trim()}" }
        }
        return recollees + lignes.sortedByDescending { it.hauteur }.map { avecMedaille(it, lignes) } + appellationsCoupees(lignes)
    }

    /**
     * Dans une cave, les étiquettes voisines entrent souvent par les bords de la photo. On écarte les lignes centrées tout au
     * bord et coupées par lui (ou un second millésime), et seulement s'il reste de quoi lire au milieu.
     */
    private fun sansVoisines(lignes: List<LigneLue>, largeur: Int?): List<LigneLue> {
        if (largeur == null) return lignes
        fun centre(l: LigneLue) = (l.gauche + l.droite) / 2.0 / largeur
        fun auBord(l: LigneLue) = centre(l) !in 0.14..0.86
        fun millesime(l: LigneLue) = annee.containsMatchIn(l.texte)
        val milieuDate = lignes.any { !auBord(it) && millesime(it) }
        val gardees = lignes.filterNot { l ->
            auBord(l) && if (millesime(l)) milieuDate else (l.gauche < largeur * 0.02 || l.droite > largeur * 0.98) &&
                trouverDegre(listOf(l.texte)) == null && trouverContenance(listOf(l.texte)) == null
        }
        return if (gardees.count { it.texte.count(Char::isLetter) >= 5 } >= 3) gardees else lignes
    }

    /** Sous « CHÂTEAU » : le nom, pas « 2017 », « Vin biologique », « Bordeaux Supérieur » ni « Cuvée La Croix ». */
    private fun peutSuivreChateau(n: String): Boolean {
        val mots = n.split(' ')
        return n.any(Char::isLetter) && n !in generiques && mots.first() !in setOf("CUVEE", "CRU", "APPELLATION", "MIS", "PRODUIT", "VIN", "VINS") && mots.none { it in motsDePhrase } &&
            !(n in nomsAppellations && mots.size > 2) &&
            !mots.all { it in vocabulaire || it in motsCle || it.all(Char::isDigit) }
    }

    /** L'une au-dessus de l'autre, au moins en partie. */
    private fun chevauche(a: LigneLue, b: LigneLue) = minOf(a.droite, b.droite) - maxOf(a.gauche, b.gauche) > 0

    /** « OR » puis « 2018 » en dessous, dans le rond d'une médaille : réunis, pour ne pas prendre 2018 pour le millésime. */
    private fun avecMedaille(ligne: LigneLue, lignes: List<LigneLue>): String {
        if (!anneeSeule.matches(ligne.texte.trim())) return ligne.texte
        val dessus = lignes.filter { it !== ligne && it.bas <= ligne.haut + ligne.hauteur / 2 && ligne.haut - it.bas < ligne.hauteur * 3 / 2 && chevauche(it, ligne) }
            .maxByOrNull { it.bas } ?: return ligne.texte
        return if (avantAnneeDeConcours.containsMatchIn(Texte.normaliser(dessus.texte))) "${dessus.texte.trim()} ${ligne.texte.trim()}" else ligne.texte
    }

    private val anneeSeule = Regex("(19|20)\\d\\d")

    /**
     * « CÔTES DU » / « RHÔNE », « Clairette » / « de Die » : une appellation écrite sur deux ou trois lignes, ou en deux
     * morceaux côte à côte. Renvoie les appellations entières qu'aucune ligne ne contient seule.
     */
    private fun appellationsCoupees(lignes: List<LigneLue>): List<String> {
        val norm = lignes.associateWith { Texte.normaliser(it.texte) }.filterValues { it.isNotEmpty() && it.length <= 40 }
        val deja = lignes.joinToString("  ", " ", " ") { Texte.normaliser(it.texte) }
        fun suivantes(l: LigneLue): List<LigneLue> {
            val dessous = norm.keys.filter { it !== l && it.haut >= l.haut + l.hauteur / 2 && it.haut - l.bas < maxOf(l.hauteur, it.hauteur) * 3 / 2 && chevauche(it, l) }
                .minByOrNull { it.haut }
            val aCote = norm.keys.filter { it !== l && it.gauche >= l.droite - l.hauteur / 2 && it.gauche - l.droite < l.hauteur * 2 &&
                minOf(it.bas, l.bas) - maxOf(it.haut, l.haut) > minOf(it.hauteur, l.hauteur) / 2 }.minByOrNull { it.gauche }
            return listOfNotNull(aCote, dessous)
        }
        val trouvees = LinkedHashSet<String>()
        fun chercher(texte: String) {
            val mots = texte.split(' ')
            for (i in mots.indices) for (j in i + 2..mots.size) {
                val nom = mots.subList(i, j).joinToString(" ")
                if (nom in nomsAppellations && " $nom " !in deja) trouvees += nom
            }
        }
        for ((l, n) in norm) for (l2 in suivantes(l)) {
            val deux = n + " " + norm.getValue(l2)
            chercher(deux)
            for (l3 in suivantes(l2)) if (l3 !== l) chercher(deux + " " + norm.getValue(l3))
        }
        // « HAUTES CÔTES DE NUITS » plutôt que « CÔTES DE NUITS », lu dans les mêmes lignes.
        return trouvees.filter { t -> trouvees.none { it != t && " $t " in " $it " } }
    }

    // ------------------------------------------------ Degré et contenant

    private val regexDegre = Regex("(?<!\\d)(?<!\\d[,.])(\\d{1,2})\\s*(?:[,.]\\s*(\\d))?\\s*(?:%\\s*(?:VOL|ALC|$)|[S°]?\\s*(?:ALC\\s*/?\\s*)?VOL)", RegexOption.IGNORE_CASE)
    /** « 312,5% VOL. » : un chiffre voisin collé au degré par la lecture. */
    private val degreColle = Regex("(1\\d)[,.](\\d)\\s*%\\s*VOL", RegexOption.IGNORE_CASE)
    /** « Servir à 16° » : la température, pas le degré d'alcool. */
    private val temperature = Regex("SERVI|TEMPERATURE|DEGUST|ENTRE|BOIRE|CONSERV|FRAIS")

    fun trouverDegre(lignes: List<String>): String? = lignes.firstNotNullOfOrNull { l ->
        // « 12 % » seul est un degré ; « élevé en fûts pour 10 % » n'en est pas un.
        val sansMention = "VOL" !in l.uppercase() && "ALC" !in l.uppercase()
        if (sansMention && l.trim().length > 12) null
        else if ('°' in l && "VOL" !in l.uppercase() && temperature.containsMatchIn(Texte.normaliser(l))) null
        else (regexDegre.find(l.replace("°", "%")) ?: degreColle.find(l))?.let { m ->
            val entier = m.groupValues[1].toInt()
            if (entier !in 8..22) null
            else if (m.groupValues[2].isNotEmpty()) "$entier,${m.groupValues[2]} %" else "$entier %"
        }
    }

    private val regexVolume = Regex("(\\d{1,4}(?:[,.]\\d{1,2})?)\\s*(CL|ML|L|LITRES?)(?![\\p{L}])", RegexOption.IGNORE_CASE)
    /** « 75d », « 75c1 » : « 75 cl » mal lu. */
    private val clMalLu = Regex("(?<!\\d)(37,5|50|75|150)\\s?(?:d|c[1I|])(?![\\p{L}\\d])")

    fun trouverContenance(lignes: List<String>): String? = lignes.firstNotNullOfOrNull { l ->
        regexVolume.findAll(l.replace(clMalLu, "$1 cl")).firstNotNullOfOrNull { m ->
            val v = m.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return@firstNotNullOfOrNull null
            val cl = when (m.groupValues[2].uppercase()) { "CL" -> v; "ML" -> v / 10; else -> v * 100 }
            when (Math.round(cl * 10).toInt()) {
                375 -> "37,5 cl"; 500 -> "50 cl"; 750 -> "75 cl"; 1500 -> "150 cl"; 3000 -> "300 cl"; else -> null
            }
        }
    }
}
