package fr.fredo.vin.core

import kotlin.math.abs

/**
 * Une place dans un casier. Tout se compte à partir de 0 : rangée du haut, colonne de gauche, bouteille de devant,
 * et couche posée sur la planche.
 */
data class Place(val casier: String, val rangee: Int, val colonne: Int, val fond: Int = 0, val couche: Int = 0) {
    /** Forme courte enregistrée avec la bouteille : « casier:rangée:colonne:fond », plus « :couche » si elle est empilée. */
    val texte: String get() = "$casier:$rangee:$colonne:$fond" + if (couche > 0) ":$couche" else ""

    companion object {
        fun lire(texte: String): Place? {
            val p = texte.split(':')
            if (p.size !in 4..5 || p[0].isEmpty()) return null
            val n = p.drop(1).map { it.toIntOrNull()?.takeIf { v -> v >= 0 } ?: return null }
            return Place(p[0], n[0], n[1], n[2], n.getOrElse(3) { 0 })
        }
    }
}

/** Une rangée du casier : bouteilles côte à côte, couches empilées en quinconce, une ou deux bouteilles en profondeur. */
data class Clayette(val colonnes: Int, val couches: Int = 1, val profondeur: Int = 1) {
    val capacite: Int get() = colonnes * couches * profondeur

    /** Réglages ramenés dans les limites. */
    fun bornee() = Clayette(colonnes.coerceIn(1, Casier.COLONNES_MAX), couches.coerceIn(1, Casier.COUCHES_MAX), profondeur.coerceIn(1, Casier.PROFONDEUR_MAX))
}

/**
 * Un casier (ou une armoire à vin) construit par l'utilisateur, rangée par rangée, de haut en bas.
 * [culots] : devant, on voit le fond des bouteilles ; celles de derrière sont alors tête-bêche, goulot vers soi.
 */
data class Casier(val id: String, val nom: String, val clayettes: List<Clayette>, val culots: Boolean = false) {
    /** Casier dont toutes les rangées sont pareilles. */
    constructor(id: String, nom: String, rangees: Int, colonnes: Int, profondeur: Int = 1) :
        this(id, nom, List(rangees) { Clayette(colonnes, 1, profondeur) })

    val rangees: Int get() = clayettes.size
    val capacite: Int get() = clayettes.sumOf { it.capacite }

    fun contient(p: Place): Boolean {
        val c = clayettes.getOrNull(p.rangee) ?: return false
        return p.casier == id && p.colonne in 0 until c.colonnes && p.fond in 0 until c.profondeur && p.couche in 0 until c.couches
    }

    fun places(rangee: Int): List<Place> = clayettes[rangee].let { c ->
        (0 until c.profondeur).flatMap { f -> (0 until c.couches).flatMap { k -> (0 until c.colonnes).map { Place(id, rangee, it, f, k) } } }
    }

    fun places(): List<Place> = clayettes.indices.flatMap(::places)

    /** Une rangée empilée, ou tête-bêche, alterne d'un quart de bouteille à gauche puis à droite : ici, à droite. */
    fun versLaDroite(p: Place): Boolean = (p.couche + if (culots) p.fond else 0) % 2 == 1

    /** Les places juste en dessous : il faut une bouteille sur l'une d'elles pour en poser une ici. Aucune sur la planche. */
    fun soutiens(p: Place): List<Place> = if (p.couche == 0) emptyList() else
        listOf(p.colonne, p.colonne + if (versLaDroite(p)) 1 else -1).map { p.copy(colonne = it, couche = p.couche - 1) }.filter(::contient)

    /** Vrai si une bouteille posée là tiendrait : sur la planche, ou sur une bouteille déjà en place. */
    fun tient(p: Place, occupees: Set<Place>): Boolean = p.couche == 0 || soutiens(p).any { it in occupees }

    /** Rangées ajoutées en bas, pareilles à la dernière, ou retirées par le bas. */
    fun avecRangees(n: Int): Casier = copy(clayettes = List(n.coerceIn(1, RANGEES_MAX)) { clayettes.getOrElse(it) { clayettes.last() } })

    /** Change une rangée, ou toutes si [rangee] est nul. */
    fun regler(rangee: Int?, change: (Clayette) -> Clayette): Casier =
        copy(clayettes = clayettes.mapIndexed { i, c -> if (rangee == null || rangee == i) change(c).bornee() else c })

    /** « Rangée 4, couche 2, place 3, au fond » ; la couche n'est dite que si la rangée en a plusieurs. */
    fun nomPlace(p: Place): String = "Rangée ${p.rangee + 1}" +
        (if ((clayettes.getOrNull(p.rangee)?.couches ?: 1) > 1) ", couche ${p.couche + 1}" else "") +
        ", place ${p.colonne + 1}" + if (p.fond > 0) ", au fond" else ""

    companion object {
        const val RANGEES_MAX = 15
        const val COLONNES_MAX = 10
        const val COUCHES_MAX = 8
        const val PROFONDEUR_MAX = 2
    }
}

/** Vins à faire ressortir dans la cave en 3D selon leur garde. */
enum class FiltreGarde(val libelle: String, private vararg val statuts: StatutGarde) {
    A_BOIRE("À boire vite", StatutGarde.DECLIN, StatutGarde.PASSE),
    APOGEE("À leur apogée", StatutGarde.APOGEE),
    A_GARDER("À garder", StatutGarde.TROP_JEUNE);

    fun garder(b: BouteilleCave, annee: Int): Boolean = b.conseil(annee)?.statut in statuts
}

/**
 * Règles du rangement dans les casiers. L'emplacement écrit de la fiche (« Ma cave, rangée 3 ») suit les places,
 * sauf si l'utilisateur y a écrit autre chose lui-même.
 */
object Casiers {
    /** Nom du fichier des casiers, le même dans l'appli, dans le navigateur et dans les sauvegardes. */
    const val FICHIER = "casiers.txt"

    /**
     * Une ligne par casier : identifiant, rangées, colonnes, profondeur, nom, puis chaque rangée
     * (« 6x3x2 » : colonnes, couches, profondeur) et le côté visible, séparés par des tabulations.
     */
    fun ecrire(casiers: List<Casier>): String = casiers.joinToString("\n") { c ->
        listOf(
            c.id, c.rangees, c.clayettes.maxOf { it.colonnes }, c.clayettes.maxOf { it.profondeur }, c.nom.replace(Regex("\\s+"), " "),
            c.clayettes.joinToString(",") { "${it.colonnes}x${it.couches}x${it.profondeur}" }, if (c.culots) "culots" else "goulots",
        ).joinToString("\t")
    }

    fun lire(texte: String): List<Casier> = texte.lines().filter { it.isNotBlank() }.mapNotNull { ligne ->
        val p = ligne.split('\t')
        if (p.size < 5 || p[0].isEmpty() || ':' in p[0]) return@mapNotNull null
        val clayettes = p.getOrNull(5)?.split(',')?.map { r ->
            val n = r.split('x').mapNotNull { it.toIntOrNull() }
            if (n.size == 3) Clayette(n[0], n[1], n[2]) else return@mapNotNull null
        } ?: run {
            // Casier de la première version de la cave en 3D : toutes les rangées pareilles, une seule couche.
            val n = p.subList(1, 4).map { it.toIntOrNull() ?: return@mapNotNull null }
            List(n[0].coerceIn(1, Casier.RANGEES_MAX)) { Clayette(n[1], 1, n[2]) }
        }
        Casier(p[0], p[4], clayettes.take(Casier.RANGEES_MAX).map { it.bornee() }, culots = p.getOrNull(6) == "culots")
    }.distinctBy { it.id }

    private fun valides(b: BouteilleCave, casiers: List<Casier>): List<Place> =
        b.places.filter { p -> casiers.any { it.contient(p) } }.take(b.quantite)

    /** Quel vin occupe chaque place du casier. */
    fun occupants(cave: List<BouteilleCave>, casier: Casier): Map<Place, BouteilleCave> {
        val m = LinkedHashMap<Place, BouteilleCave>()
        cave.forEach { b -> valides(b, listOf(casier)).forEach { if (it !in m) m[it] = b } }
        return m
    }

    /** Bouteilles de ce vin qui n'ont pas encore de place. */
    fun aRanger(b: BouteilleCave, casiers: List<Casier>): Int = b.quantite - valides(b, casiers).size

    /** Met une bouteille du vin [id] à cette place. Rien ne change si la place est prise ou si tout le vin est déjà rangé. */
    fun ranger(cave: List<BouteilleCave>, casiers: List<Casier>, id: String, place: Place): List<BouteilleCave> {
        val casier = casiers.firstOrNull { it.contient(place) } ?: return cave
        if (place in occupants(cave, casier)) return cave
        return cave.map { b ->
            if (b.id != id || aRanger(b, casiers) <= 0) b else avecPlaces(b, valides(b, casiers) + place, casiers)
        }
    }

    /** Combien de places sont encore libres, tous casiers confondus. */
    fun libres(cave: List<BouteilleCave>, casiers: List<Casier>): Int = casiers.sumOf { it.capacite - occupants(cave, it).size }

    /**
     * Range d'un coup toutes les bouteilles du vin [id] qui n'ont pas de place, côte à côte autant que possible.
     * Avec [depart], elles partent de cette place et restent dans ce casier. Sinon l'appli choisit : près des bouteilles
     * du même vin, sinon dans la rangée la plus juste où elles tiennent toutes, sinon dans la plus vide et ses voisines.
     * Celles pour qui il n'y a plus de place restent à ranger.
     */
    fun rangerLot(cave: List<BouteilleCave>, casiers: List<Casier>, id: String, depart: Place? = null): List<BouteilleCave> {
        val vin = cave.firstOrNull { it.id == id } ?: return cave
        val aPoser = aRanger(vin, casiers)
        if (aPoser <= 0) return cave
        val prises = casiers.associate { it.id to occupants(cave, it).keys.toMutableSet() }
        val anciennes = valides(vin, casiers)
        val nouvelles = mutableListOf<Place>()
        var debut = depart ?: meilleurDepart(casiers, prises, anciennes, aPoser)
        while (debut != null) {
            val casier = casiers.firstOrNull { it.contient(debut!!) } ?: break
            val lot = suite(casier, prises.getValue(casier.id), debut, aPoser - nouvelles.size)
            nouvelles += lot
            if (lot.isEmpty() || depart != null || nouvelles.size == aPoser) break
            // Ce casier est plein : la suite va dans un autre.
            debut = meilleurDepart(casiers, prises, emptyList(), aPoser - nouvelles.size)
        }
        if (nouvelles.isEmpty()) return cave
        return cave.map { if (it.id == id) avecPlaces(it, anciennes + nouvelles, casiers) else it }
    }

    /** Range toutes les bouteilles sans place : couleur par couleur, les vins les plus nombreux d'abord. */
    fun rangerTout(cave: List<BouteilleCave>, casiers: List<Casier>): List<BouteilleCave> =
        cave.filter { aRanger(it, casiers) > 0 }
            .sortedWith(compareBy<BouteilleCave> { it.couleur?.ordinal ?: Couleur.entries.size }.thenByDescending { aRanger(it, casiers) }.thenBy { it.titre })
            .fold(cave) { c, b -> rangerLot(c, casiers, b.id) }

    /** Places remplies entre deux états de la cave. */
    fun nouvelles(avant: List<BouteilleCave>, apres: List<BouteilleCave>): Set<Place> =
        apres.flatMap { it.places }.toSet() - avant.flatMap { it.places }.toSet()

    private fun meilleurDepart(casiers: List<Casier>, prises: Map<String, Set<Place>>, memeVin: List<Place>, nombre: Int): Place? {
        class Rangee(val libres: List<Place>, val voisines: List<Place>)
        val rangees = casiers.flatMap { c ->
            c.clayettes.indices.map { r -> Rangee(c.places(r) - prises.getValue(c.id), memeVin.filter { it.casier == c.id && it.rangee == r }) }
        }.filter { it.libres.isNotEmpty() }
        val choix = rangees.filter { it.voisines.isNotEmpty() }.maxByOrNull { it.libres.size }
            ?: rangees.filter { it.libres.size >= nombre }.minByOrNull { it.libres.size }
            ?: rangees.maxByOrNull { it.libres.size }
            ?: return null
        val casier = casiers.first { it.contient(choix.libres.first()) }
        return choix.libres.filter { casier.tient(it, prises.getValue(casier.id)) }.minWithOrNull(
            compareBy<Place>({ p -> choix.voisines.minOfOrNull { abs(it.colonne - p.colonne) + abs(it.couche - p.couche) + abs(it.fond - p.fond) } ?: 0 },
                { it.couche }, { it.fond }, { it.colonne }),
        )
    }

    /**
     * Remplit [occupees] à partir de [depart] et donne les places prises : la couche du bas d'abord, devant puis derrière,
     * en s'éloignant peu à peu, puis les couches du dessus, puis les rangées voisines.
     */
    private fun suite(casier: Casier, occupees: MutableSet<Place>, depart: Place, nombre: Int): List<Place> {
        if (nombre <= 0 || depart in occupees || !casier.tient(depart, occupees)) return emptyList()
        occupees += depart
        val ordre = casier.places().filter { it !in occupees }.sortedWith(compareBy(
            { abs(it.rangee - depart.rangee) }, { -it.rangee }, { it.couche }, { abs(it.fond - depart.fond) }, { abs(it.colonne - depart.colonne) }, { it.colonne },
        )).toMutableList()
        val lot = mutableListOf(depart)
        while (lot.size < nombre) {
            val p = ordre.firstOrNull { casier.tient(it, occupees) } ?: break
            ordre -= p
            occupees += p
            lot += p
        }
        return lot
    }

    /** Change une bouteille de place ; rien ne change si la nouvelle place est prise. */
    fun deplacer(cave: List<BouteilleCave>, casiers: List<Casier>, de: Place, vers: Place): List<BouteilleCave> {
        val casier = casiers.firstOrNull { it.contient(vers) } ?: return cave
        if (vers in occupants(cave, casier)) return cave
        return cave.map { b -> if (de in b.places) avecPlaces(b, b.places.map { if (it == de) vers else it }, casiers) else b }
    }

    /** Libère une place : la bouteille reste en cave, à ranger. */
    fun liberer(cave: List<BouteilleCave>, casiers: List<Casier>, place: Place): List<BouteilleCave> = liberer(cave, casiers, setOf(place))

    fun liberer(cave: List<BouteilleCave>, casiers: List<Casier>, places: Set<Place>): List<BouteilleCave> =
        cave.map { b -> if (b.places.any { it in places }) avecPlaces(b, b.places.filter { it !in places }, casiers) else b }

    /** Après un changement de quantité : jamais plus de places que de bouteilles. */
    fun accorder(cave: List<BouteilleCave>, casiers: List<Casier>): List<BouteilleCave> =
        cave.map { b -> if (b.places.size <= maxOf(0, b.quantite)) b else avecPlaces(b, b.places.take(maxOf(0, b.quantite)), casiers) }

    /** Casiers renommés, agrandis, rétrécis ou supprimés : les bouteilles qui n'ont plus de place sont à ranger. */
    fun changer(cave: List<BouteilleCave>, avant: List<Casier>, apres: List<Casier>): List<BouteilleCave> =
        cave.map { b -> if (b.places.isEmpty()) b else avecPlaces(b, valides(b, apres), avant, apres) }

    private fun avecPlaces(b: BouteilleCave, places: List<Place>, avant: List<Casier>, apres: List<Casier> = avant): BouteilleCave {
        val ecritParLAppli = b.emplacement.isBlank() || b.emplacement == description(b.places, avant)
        // Vin épuisé : l'ancien emplacement est gardé pour un rachat.
        val texte = if (ecritParLAppli && b.quantite > 0) description(places, apres) else b.emplacement
        return b.copy(places = places, emplacement = texte)
    }

    /** « Ma cave, rangées 2 et 3 + Cellier, rangée 1 ». */
    fun description(places: List<Place>, casiers: List<Casier>): String = casiers.mapNotNull { c ->
        val r = places.filter(c::contient).map { it.rangee + 1 }.distinct().sorted()
        when (r.size) {
            0 -> null
            1 -> "${c.nom}, rangée ${r[0]}"
            else -> "${c.nom}, rangées ${r.dropLast(1).joinToString(", ")} et ${r.last()}"
        }
    }.joinToString(" + ")

    /** Vins en stock qui répondent à la recherche et au filtre ; null si rien n'est cherché. */
    fun cherches(cave: List<BouteilleCave>, recherche: String, filtre: FiltreGarde?, annee: Int): List<BouteilleCave>? {
        if (recherche.isBlank() && filtre == null) return null
        return Cave.rechercher(cave.filter { it.quantite > 0 }, recherche).filter { filtre == null || filtre.garder(it, annee) }
    }
}
