package fr.fredo.vin.core

/**
 * Les grands bordeaux 2018, 2019 et 2023 dégustés par La Revue du vin de France ([DegustationsRvfBordeaux]) et la façon de les
 * reconnaître : le nom du château doit être exactement le bon (« Pavie » n'est pas « Pavie Decesse »), comme l'appellation, la
 * couleur et le millésime. Un second vin n'hérite jamais de ce qui est dit du grand vin.
 */
object GrandsBordeaux {
    internal data class Cru(val chateau: String, val cuvee: String, val couleur: Couleur, val appellation: String) {
        internal val cles: Set<String> by lazy { setOf(cle(chateau)) + AUTRES_NOMS[cle(chateau)].orEmpty() }
        /** Nom de la cuvée tel qu'on le cherche sur l'étiquette, sans l'article (« DEMOISELLE » vaut pour « Les Demoiselles »). */
        internal val nomCuvee: String by lazy {
            when {
                cuvee == "Le Petit" -> "LE PETIT"
                "Demoiselle" in cuvee -> "DEMOISELLE"
                else -> Texte.normaliser(cuvee).replace("^(LES|LE|LA|L) ".toRegex(), "")
            }
        }
    }

    internal class Avis(val cru: Cru, val millesime: Int, val conseil: String, val duMillesime: String, val source: String)

    /** « Château Trotte Vieille » et « Trottevieille » : TROTTEVIEILLE. */
    private fun cle(nom: String): String = Texte.normaliser(nom).split(' ').filter { it.length >= 2 && Domaines.mots(it).isNotEmpty() }.joinToString("")

    /** Autres façons d'écrire le nom du château. */
    private val AUTRES_NOMS: Map<String, Set<String>> = mapOf(
        "Château Pichon Baron" to listOf("Pichon Longueville Baron", "Pichon Longueville Baron de Longueville", "Baron de Pichon Longueville"),
        "Château Pichon Longueville Comtesse de Lalande" to listOf("Pichon Comtesse de Lalande", "Pichon Lalande", "Pichon Comtesse",
            "Pichon Longueville Comtesse", "Pichon Longueville Lalande"),
        "Château Beauséjour Duffau-Lagarrosse" to listOf("Beauséjour", "Beauséjour Héritiers Duffau-Lagarrosse"),
        "Château Beau-Séjour Bécot" to listOf("Beauséjour-Bécot"),
        "Château Duhart-Milon" to listOf("Duhart-Milon-Rothschild"),
        "Château Léoville Las Cases" to listOf("Léoville du Marquis de Las Cases", "Grand Vin de Léoville du Marquis de Las Cases"),
        "Château Lafite Rothschild" to listOf("Lafite"),
        "Château Bourgneuf" to listOf("Bourgneuf (Vieux Château Bourgneuf)", "Bourgneuf-Vayron"),
        "Clos Saint-Martin" to listOf("Château Clos Saint-Martin"),
        "Petrus" to listOf("Château Petrus"),
        "Château Malescot St-Exupéry" to listOf("Malescot"),
        "Château de Fieuzal" to listOf("Fieuzal"),
        "Château Siran" to listOf("Siran"),
    ).map { (nom, autres) -> cle(nom) to autres.map(::cle).toSet() }.toMap()

    private fun avis(donnees: String, appellation: String, couleur: Couleur, millesime: Int, duMillesime: String) = donnees.trim().lines().map { l ->
        val c = l.split('|').map { it.trim() }
        require(c.size == 3) { l }
        Avis(Cru(c[0], c[1], couleur, appellation), millesime, c[2], duMillesime, if (millesime == 2023) DegustationsRvf.N703 else DegustationsRvf.N653)
    }

    internal val avis: List<Avis> by lazy {
        val d = DegustationsRvfBordeaux
        val r = Couleur.ROUGE; val b = Couleur.BLANC; val l = Couleur.LIQUOREUX
        val medoc23 = "Les médocs 2023 sont juteux et agréables dès maintenant ; ils devraient le rester."
        val medoc19 = "Les médocs 2019 ont l'équilibre qu'il faut pour aller loin."
        val medoc18 = "Les médocs 2018 sont puissants et massifs."
        val sauternes23 = "Avant tout, 2023 est à Sauternes un millésime de garde."
        val sauternes19 = "Les sauternes 2019 se boivent jeunes et se gardent sans souci."
        val sauternes18 = "Les sauternes 2018 sont bons jeunes et aptes à la garde."
        avis(d.SAINT_EMILION_2023, "Saint-Émilion Grand Cru", r, 2023, "Les saint-émilion 2023 sont mesurés, frais et marqués par leur sol.") +
            avis(d.POMEROL_2023, "Pomerol", r, 2023, "Les pomerols 2023 sont moins opulents que les 2022, et plus précis.") +
            avis(d.HAUT_MEDOC_2023, "Haut-Médoc", r, 2023, medoc23) +
            avis(d.MARGAUX_2023, "Margaux", r, 2023, medoc23) +
            avis(d.PAUILLAC_2023, "Pauillac", r, 2023, medoc23) +
            avis(d.SAINT_ESTEPHE_2023, "Saint-Estèphe", r, 2023, medoc23) +
            avis(d.SAINT_JULIEN_2023, "Saint-Julien", r, 2023, medoc23) +
            avis(d.PESSAC_ROUGES_2023, "Pessac-Léognan", r, 2023, "Les pessac-léognan 2023 sont frais, déjà délicieux, et peuvent aller en cave.") +
            avis(d.PESSAC_BLANCS_2023, "Pessac-Léognan", b, 2023, "Les pessac-léognan blancs de 2023 sont très réussis, précis et tendus.") +
            avis(d.GRAVES_BLANCS_2023, "Graves", b, 2023, "") +
            avis(d.SAUTERNES_2023, "Sauternes", l, 2023, sauternes23) +
            avis(d.BARSAC_2023, "Barsac", l, 2023, sauternes23) +
            avis(d.SAINT_EMILION_2019, "Saint-Émilion Grand Cru", r, 2019, "Les saint-émilion 2019 sont promis à une grande garde.") +
            avis(d.POMEROL_2019, "Pomerol", r, 2019, "Les pomerols 2019 sont prêts plus tôt que les 2018 ; les plus grands se gardent longtemps.") +
            avis(d.HAUT_MEDOC_2019, "Haut-Médoc", r, 2019, medoc19) +
            avis(d.MARGAUX_2019, "Margaux", r, 2019, medoc19) +
            avis(d.SAINT_JULIEN_2019, "Saint-Julien", r, 2019, medoc19) +
            avis(d.PAUILLAC_2019, "Pauillac", r, 2019, medoc19) +
            avis(d.SAINT_ESTEPHE_2019, "Saint-Estèphe", r, 2019, medoc19) +
            avis(d.PESSAC_BLANCS_2019, "Pessac-Léognan", b, 2019, "Les pessac-léognan blancs de 2019 devraient bien évoluer.") +
            avis(d.SAUTERNES_2019, "Sauternes", l, 2019, sauternes19) +
            avis(d.BARSAC_2019, "Barsac", l, 2019, sauternes19) +
            avis(d.SAINT_EMILION_2018, "Saint-Émilion Grand Cru", r, 2018, "Les saint-émilion 2018 sont partis pour une vingtaine d'années.") +
            avis(d.POMEROL_2018, "Pomerol", r, 2018, "Les meilleurs pomerols 2018 sont de grande garde.") +
            avis(d.HAUT_MEDOC_2018, "Haut-Médoc", r, 2018, medoc18) +
            avis(d.MARGAUX_2018, "Margaux", r, 2018, medoc18) +
            avis(d.SAINT_JULIEN_2018, "Saint-Julien", r, 2018, medoc18) +
            avis(d.PAUILLAC_2018, "Pauillac", r, 2018, medoc18) +
            avis(d.SAINT_ESTEPHE_2018, "Saint-Estèphe", r, 2018, medoc18) +
            avis(d.PESSAC_ROUGES_2018, "Pessac-Léognan", r, 2018, "Les pessac-léognan rouges de 2018 demandent du temps ; les meilleurs sont de longue garde.") +
            avis(d.SAUTERNES_2018, "Sauternes", l, 2018, sauternes18) +
            avis(d.BARSAC_2018, "Barsac", l, 2018, sauternes18)
    }

    /** Un barsac peut s'appeler sauternes ; un grand cru de Saint-Émilion peut être rangé sous « Saint-Émilion ». */
    private fun memeAppellation(a: String, b: String) = a == b ||
        setOf(a, b).let { it == setOf("Barsac", "Sauternes") || it == setOf("Saint-Émilion", "Saint-Émilion Grand Cru") }

    /** Le cru de la bouteille parmi [crus] : la cuvée si elle est nommée, sinon le grand vin. */
    internal fun trouver(crus: List<Cru>, b: BouteilleCave): Cru? {
        val ap = b.appellation?.takeIf { it.region == "Bordeaux" } ?: return null
        val possibles = crus.filter { it.couleur == b.couleur && memeAppellation(it.appellation, ap.nom) }
        if (possibles.isEmpty()) return null
        val nom = cle(b.producteur.substringBefore(" – "))
        val fiche = " " + Texte.normaliser(b.producteur) + " "
        val etiquette = Texte.normaliser(b.texteLu)
        val lignes = b.texteLu.lines().map(Texte::normaliser)
        val cuvee = possibles.filter { c ->
            // « Carillon d'Angélus », « Clos du Marquis » : l'étiquette ne nomme pas toujours le château.
            c.cuvee.isNotEmpty() && (" " + c.nomCuvee in fiche && (nom in c.cles || cle(c.nomCuvee) in nom) ||
                nom in c.cles && (c.nomCuvee.length > 8 && c.nomCuvee in etiquette || c.nomCuvee in lignes))
        }
        if (cuvee.isNotEmpty()) return cuvee.maxByOrNull { it.nomCuvee.length }
        val grand = possibles.singleOrNull { it.cuvee.isEmpty() && nom in it.cles } ?: return null
        return grand.takeUnless { autreVin(b, it) }
    }

    /** Un second vin, ou une cuvée nommée après le tiret : pas le grand vin. */
    private fun autreVin(b: BouteilleCave, grand: Cru): Boolean {
        if ((b.secondVin || Garde.estSecondVin(b.producteur)) && !Garde.estSecondVin(grand.chateau)) return true
        val connus = Texte.normaliser(grand.chateau + " " + grand.appellation + " Barsac Sauternes Bordeaux").split(' ').toSet()
        return VinConnu("", b.producteur.substringAfter(" – ", ""), null, "", emptyList(), "").motsCuvee.any { it !in connus }
    }

    /** Ce que la revue dit de cette bouteille, si elle a goûté ce millésime. */
    fun conseils(b: BouteilleCave): DegustationsRvf.Conseils? {
        val duMillesime = avis.filter { it.millesime == b.millesime }
        val cru = trouver(duMillesime.map { it.cru }, b) ?: return null
        val a = duMillesime.first { it.cru == cru }
        val annee = if (a.source == DegustationsRvf.N653) 2021 else 2026
        val garde = a.conseil.ifEmpty { a.duMillesime.takeIf { cru.cuvee.isEmpty() } }.orEmpty()
        return DegustationsRvf.Conseils(
            if (a.millesime == 2019 && cru.couleur == Couleur.LIQUOREUX) listOf("Volaille, fromage ou crustacé (pour tous les sauternes de 2019)") else emptyList(),
            listOf(garde, "Le ${a.millesime} a été goûté en $annee.").filter { it.isNotEmpty() }.joinToString(" "), a.source,
            if (a.conseil.isEmpty() && garde.isNotEmpty()) "Ce millésime" else "Cette cuvée")
    }

    /** Noms trop courants pour être cherchés sur une étiquette. */
    private val NOMS_COURANTS = setOf("Château Le Chemin", "Sacré Cœur", "Château La Cure", "La Clarté de Haut-Brion")

    /** Châteaux absents de [connus] : leur nom aide à lire l'étiquette. */
    internal fun nouveaux(connus: Set<String>): List<VinConnu> {
        val cles = connus.map(::cle).toSet()
        return avis.map { it.cru }.distinctBy { it.chateau }.filter { c -> c.chateau !in NOMS_COURANTS && c.cles.none { it in cles } }
            .map { VinConnu(it.chateau, "", it.couleur, it.appellation, emptyList(), "") }
    }
}
