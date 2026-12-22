package fr.fredo.vin.core

/** Une place dans un casier. Tout se compte à partir de 0 : rangée du haut, colonne de gauche, bouteille de devant. */
data class Place(val casier: String, val rangee: Int, val colonne: Int, val fond: Int = 0) {
    /** Forme courte enregistrée avec la bouteille : « casier:rangée:colonne:fond ». */
    val texte: String get() = "$casier:$rangee:$colonne:$fond"

    companion object {
        fun lire(texte: String): Place? {
            val p = texte.split(':')
            if (p.size != 4 || p[0].isEmpty()) return null
            val n = p.drop(1).map { it.toIntOrNull()?.takeIf { v -> v >= 0 } ?: return null }
            return Place(p[0], n[0], n[1], n[2])
        }
    }
}

/** Un casier (ou une armoire à vin) construit par l'utilisateur. [profondeur] : 2 si des bouteilles sont rangées derrière d'autres. */
data class Casier(val id: String, val nom: String, val rangees: Int, val colonnes: Int, val profondeur: Int = 1) {
    val capacite: Int get() = rangees * colonnes * profondeur

    fun contient(p: Place): Boolean =
        p.casier == id && p.rangee in 0 until rangees && p.colonne in 0 until colonnes && p.fond in 0 until profondeur

    fun places(): List<Place> = (0 until rangees).flatMap { r ->
        (0 until profondeur).flatMap { f -> (0 until colonnes).map { c -> Place(id, r, c, f) } }
    }

    companion object {
        const val RANGEES_MAX = 15
        const val COLONNES_MAX = 10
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

    /** Une ligne par casier : identifiant, rangées, colonnes, profondeur, nom, séparés par des tabulations. */
    fun ecrire(casiers: List<Casier>): String = casiers.joinToString("\n") { c ->
        listOf(c.id, c.rangees, c.colonnes, c.profondeur, c.nom.replace(Regex("\\s+"), " ")).joinToString("\t")
    }

    fun lire(texte: String): List<Casier> = texte.lines().filter { it.isNotBlank() }.mapNotNull { ligne ->
        val p = ligne.split('\t')
        if (p.size != 5 || p[0].isEmpty() || ':' in p[0]) return@mapNotNull null
        Casier(
            p[0], p[4],
            (p[1].toIntOrNull() ?: return@mapNotNull null).coerceIn(1, Casier.RANGEES_MAX),
            (p[2].toIntOrNull() ?: return@mapNotNull null).coerceIn(1, Casier.COLONNES_MAX),
            (p[3].toIntOrNull() ?: return@mapNotNull null).coerceIn(1, Casier.PROFONDEUR_MAX),
        )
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

    /** Change une bouteille de place ; rien ne change si la nouvelle place est prise. */
    fun deplacer(cave: List<BouteilleCave>, casiers: List<Casier>, de: Place, vers: Place): List<BouteilleCave> {
        val casier = casiers.firstOrNull { it.contient(vers) } ?: return cave
        if (vers in occupants(cave, casier)) return cave
        return cave.map { b -> if (de in b.places) avecPlaces(b, b.places.map { if (it == de) vers else it }, casiers) else b }
    }

    /** Libère une place : la bouteille reste en cave, à ranger. */
    fun liberer(cave: List<BouteilleCave>, casiers: List<Casier>, place: Place): List<BouteilleCave> =
        cave.map { b -> if (place in b.places) avecPlaces(b, b.places - place, casiers) else b }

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
