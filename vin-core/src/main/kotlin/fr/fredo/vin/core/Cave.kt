package fr.fredo.vin.core

/** Une ligne de la cave : une référence de vin et combien il en reste. */
data class BouteilleCave(
    val id: String,
    val ajouteeLe: Long,
    val photo: String?,
    val producteur: String,
    val appellationId: String?,
    val millesime: Int?,
    val quantite: Int,
    val note: String = "",
    val texteLu: String = "",
    /** Cépages de cette bouteille, si l'utilisateur les connaît (sinon on affiche la composition typique). */
    val cepagesPerso: String = "",
    // Informations saisies à la main (souvent sur la contre-étiquette ou dans un guide).
    val vinification: String = "",
    val recompenses: String = "",
    val degre: String = "",
    val contenance: String = "75 cl",
    val notesDomaine: String = "",
    /** Couleur corrigée à la main quand l'appellation n'existe pas dans la bonne couleur. */
    val couleurPerso: Couleur? = null,
    /** Fenêtre de garde perso (années) : remplace la garde type de l'appellation si elle est remplie. */
    val boireDes: Int? = null,
    val boireAvant: Int? = null,
    /** Second vin d'un château : garde plus courte que celle du grand vin. */
    val secondVin: Boolean = false,
    /** Ma note de dégustation, sur 100 (null : pas encore noté). Les vins bien notés sont proposés en premier. */
    val noteSur100: Int? = null,
    /** Bouteilles sorties de la cave (bues, offertes, cassées), de la plus ancienne à la plus récente. */
    val sorties: List<SortieCave> = emptyList(),
) {
    val appellation: Appellation? get() = appellationId?.let(BaseAppellations::parId)

    /** Couleur affichée : celle corrigée à la main, sinon celle de l'appellation. */
    val couleur: Couleur? get() = couleurPerso ?: appellation?.couleur

    /**
     * Garde de la bouteille : la fenêtre saisie par l'utilisateur passe avant celle de l'appellation.
     * S'il n'a saisi qu'une des deux années, l'autre vient de l'appellation.
     */
    fun conseil(anneeCourante: Int): ConseilGarde? {
        val base = appellation?.let {
            Garde.conseil(it, millesime, anneeCourante,
                Garde.facteurContenance(contenance) * (if (secondVin) Garde.FACTEUR_SECOND_VIN else 1.0) *
                    Millesimes.facteur(it, millesime))
        }
        if (boireDes == null && boireAvant == null) return base
        val des = boireDes ?: base?.boireAPartirDe ?: millesime ?: return base
        val avant = boireAvant ?: base?.boireAvant?.let { fin ->
            // Prête plus tard que prévu : on garde la même durée de vie.
            if (fin > des) fin else des + (fin - (base.boireAPartirDe ?: fin))
        } ?: return base
        return Garde.conseilFenetre(minOf(des, avant), avant, anneeCourante)
    }

    /** Qualité de l'année dans la région (grande année, année difficile…), si on la connaît. */
    val infoMillesime: Millesimes.Info? get() = appellation?.let { Millesimes.info(it, millesime) }

    val titre: String
        get() = producteur.ifBlank { appellation?.nom ?: "Vin sans nom" }
}

/** Pourquoi une bouteille a quitté la cave. */
enum class MotifSortie(val libelle: String, val passe: String) {
    BUE("Bue", "bue"),
    OFFERTE("Offerte", "offerte"),
    ABIMEE("Bouchonnée ou cassée", "bouchonnée ou cassée"),
}

/** Une bouteille sortie de la cave. [date] au format AAAA-MM-JJ. */
data class SortieCave(
    val date: String,
    val motif: MotifSortie = MotifSortie.BUE,
    val commentaire: String = "",
    val noteSur100: Int? = null,
)

object Cave {
    /**
     * Sort une bouteille de la cave : une de moins en stock, et la sortie est notée dans l'historique.
     * Le vin passe dans « Épuisées » seulement quand la dernière bouteille est sortie.
     * Une note donnée à la dégustation devient la note du vin.
     */
    fun sortir(b: BouteilleCave, sortie: SortieCave): BouteilleCave {
        if (b.quantite <= 0) return b
        val note = sortie.noteSur100?.coerceIn(0, 100)
        return b.copy(
            quantite = b.quantite - 1,
            sorties = b.sorties + sortie.copy(commentaire = sortie.commentaire.trim(), noteSur100 = note),
            noteSur100 = note ?: b.noteSur100,
        )
    }

    /** Annule la dernière sortie (erreur de manipulation) : la bouteille revient en cave. */
    fun annulerDerniereSortie(b: BouteilleCave): BouteilleCave =
        if (b.sorties.isEmpty()) b else b.copy(quantite = b.quantite + 1, sorties = b.sorties.dropLast(1))

    /** Toutes les sorties de la cave, les plus récentes d'abord. */
    fun historique(cave: List<BouteilleCave>): List<Pair<BouteilleCave, SortieCave>> =
        cave.flatMap { b -> b.sorties.map { b to it } }.sortedByDescending { it.second.date }

    /** Nombre de bouteilles bues pendant l'année donnée. */
    fun buesEn(cave: List<BouteilleCave>, annee: Int): Int =
        cave.sumOf { b -> b.sorties.count { it.motif == MotifSortie.BUE && it.date.startsWith("$annee-") } }

    private val ordre = listOf(
        StatutGarde.PASSE, StatutGarde.DECLIN, StatutGarde.APOGEE, StatutGarde.BUVABLE,
        StatutGarde.INCONNU, StatutGarde.TROP_JEUNE,
    )

    /** Les bouteilles à boire en premier d'abord ; les bouteilles épuisées en dernier. */
    fun trier(cave: List<BouteilleCave>, anneeCourante: Int): List<BouteilleCave> =
        cave.sortedWith(
            compareBy<BouteilleCave> { it.quantite == 0 }
                .thenBy { ordre.indexOf(it.conseil(anneeCourante)?.statut ?: StatutGarde.INCONNU) }
                .thenBy { it.conseil(anneeCourante)?.boireAvant ?: Int.MAX_VALUE }
                .thenBy { it.titre },
        )

    enum class Classement(val libelle: String) {
        URGENCE("À boire d'abord"), NOTE("Mieux notés"), APPELLATION("Appellation"), COULEUR("Couleur"), MILLESIME("Millésime"),
    }

    /** Groupes (titre, bouteilles) pour l'affichage ; dans chaque groupe, les plus urgentes d'abord. */
    fun grouper(
        cave: List<BouteilleCave>,
        classement: Classement,
        anneeCourante: Int,
        couleur: Couleur? = null,
    ): List<Pair<String, List<BouteilleCave>>> {
        val filtree = cave.filter { couleur == null || it.couleur == couleur }
        fun <K : Comparable<K>> par(cle: (BouteilleCave) -> K?, titre: (K) -> String, sans: String, decroissant: Boolean = false) =
            filtree.groupBy(cle).entries
                .sortedWith(compareBy<Map.Entry<K?, List<BouteilleCave>>> { it.key == null }.let { c ->
                    if (decroissant) c.thenByDescending { it.key } else c.thenBy { it.key }
                })
                .map { (k, l) -> (k?.let(titre) ?: sans) to trier(l, anneeCourante) }

        val groupes = when (classement) {
            Classement.URGENCE -> trier(filtree, anneeCourante)
                .groupBy { it.conseil(anneeCourante)?.statut ?: StatutGarde.INCONNU }
                .entries.sortedBy { ordre.indexOf(it.key) }
                .map { (st, l) -> st.libelle to l }
            Classement.NOTE -> filtree
                .sortedWith(compareByDescending<BouteilleCave> { it.noteSur100 ?: -1 }.thenBy { it.titre })
                .groupBy { trancheNote(it.noteSur100) }.entries
                .map { (t, l) -> t to l }
            Classement.APPELLATION -> par({ it.appellation?.nom }, { it }, "Appellation inconnue")
            Classement.COULEUR -> par({ it.couleur }, { it.libelle }, "Couleur inconnue")
            Classement.MILLESIME -> par({ it.millesime }, { it.toString() }, "Sans millésime", decroissant = true)
        }
        return groupes.map { (titre, l) ->
            val n = totalBouteilles(l)
            "$titre · $n bouteille${if (n > 1) "s" else ""}" to l
        }
    }

    /** Tranches de notes pour le classement « Mieux notés ». */
    fun trancheNote(note: Int?): String = when {
        note == null -> "Pas encore noté"
        note >= 95 -> "Exceptionnel · 95 et plus"
        note >= 90 -> "Excellent · 90 à 94"
        note >= 85 -> "Très bon · 85 à 89"
        note >= 80 -> "Bon · 80 à 84"
        else -> "Moins de 80"
    }

    /**
     * Recherche dans la cave : chaque mot tapé doit se retrouver dans la fiche (domaine, appellation, région,
     * pays, couleur, millésime, cépages, notes…). Sans accents ni majuscules, avec une faute de frappe tolérée
     * sur les mots de 5 lettres ou plus (« chateauneuf » trouve « Châteauneuf-du-Pape », « giscour » trouve « Giscours »).
     */
    fun rechercher(cave: List<BouteilleCave>, saisie: String): List<BouteilleCave> {
        val mots = Texte.normaliser(saisie).split(' ').filter { it.isNotEmpty() }
        if (mots.isEmpty()) return cave
        return cave.filter { b ->
            val texte = Texte.normaliser(listOfNotNull(
                b.producteur, b.appellation?.nom, b.appellation?.region, b.appellation?.pays, b.couleur?.libelle,
                b.millesime?.toString(), b.cepagesPerso, b.appellation?.cepages?.joinToString(" "),
                b.note, b.notesDomaine, b.recompenses, b.vinification,
            ).joinToString(" "))
            val motsFiche = texte.split(' ')
            mots.all { m ->
                m in texte || (m.length >= 5 && motsFiche.any { kotlin.math.abs(it.length - m.length) <= 1 && Texte.distance(it, m, 1) <= 1 })
            }
        }
    }

    fun totalBouteilles(cave: List<BouteilleCave>): Int = cave.sumOf { it.quantite }

    /** Liste texte de la cave (à partager par message ou mail), avec la garde calculée pour chaque vin. */
    fun exporter(cave: List<BouteilleCave>, anneeCourante: Int): String =
        trier(cave.filter { it.quantite > 0 }, anneeCourante).joinToString("\n", prefix = "Ma cave ($anneeCourante)\n") { b ->
            val c = b.conseil(anneeCourante)
            val garde = c?.let { k ->
                if (k.boireAPartirDe != null && k.boireAvant != null)
                    "${k.statut.libelle} (de ${k.boireAPartirDe} à ${k.boireAvant}, apogée ${k.apogee?.first}–${k.apogee?.last})"
                else k.statut.libelle
            } ?: "garde inconnue"
            listOf(b.titre, listOfNotNull(b.appellation?.nom, b.couleur?.libelle?.lowercase()).joinToString(" "),
                b.millesime?.toString() ?: "sans millésime", "${b.quantite} × ${b.contenance}", garde)
                .plus(listOfNotNull(b.noteSur100?.let { "ma note $it/100" }))
                .joinToString(" | ")
        }

    /**
     * Bouteille déjà présente dans la cave qui ressemble à [nouvelle] : même appellation, même millésime
     * et nom de domaine identique ou presque (fautes de lecture tolérées), ou nom illisible.
     */
    fun doublon(cave: List<BouteilleCave>, nouvelle: BouteilleCave): BouteilleCave? {
        if (nouvelle.appellationId == null && nouvelle.producteur.isBlank()) return null
        val n = Texte.normaliser(nouvelle.producteur)
        return cave.filter { it.id != nouvelle.id }
            .filter { it.millesime == nouvelle.millesime }
            .filter { nouvelle.appellationId == null || it.appellation?.nom == nouvelle.appellation?.nom }
            .firstOrNull { b ->
                val e = Texte.normaliser(b.producteur)
                when {
                    n.isBlank() || e.isBlank() -> nouvelle.appellationId != null
                    n == e || n in e || e in n -> true
                    else -> Texte.distance(n, e, 3) <= maxOf(1, minOf(n.length, e.length) / 6)
                }
            }
    }
}
