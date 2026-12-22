package fr.fredo.vin.core

/** Ce que l'appli signale : une année suffit, la garde d'un vin se compte en années, pas en jours. */
enum class TypeAlerte(val libelle: String) {
    A_BOIRE("À boire bientôt"),
    APOGEE("Arrivent à leur apogée");

    /** « 3 vins à boire bientôt », « 1 vin arrive à son apogée cette année ». */
    fun phrase(n: Int): String = when (this) {
        A_BOIRE -> "$n vin${if (n > 1) "s" else ""} à boire bientôt"
        APOGEE -> if (n > 1) "$n vins arrivent à leur apogée cette année" else "$n vin arrive à son apogée cette année"
    }
}

data class Alerte(val bouteille: BouteilleCave, val type: TypeAlerte, val annee: Int) {
    /** Repère de ce qui a déjà été signalé : chaque vin l'est au plus une fois par an et par type. */
    val cle: String get() = "$annee:${type.name}:${bouteille.id}"
}

/** Les vins en cave à signaler : ceux qu'il faut boire bientôt, et ceux qui entrent dans leur apogée cette année. */
object Alertes {

    /** Dernière année conseillée cette année ou l'an prochain (ou déjà dépassée) : à boire. L'urgence passe avant l'apogée. */
    fun type(b: BouteilleCave, annee: Int): TypeAlerte? {
        if (b.quantite <= 0) return null
        val c = b.conseil(annee) ?: return null
        val fin = c.boireAvant ?: return null
        return when {
            fin <= annee + 1 -> TypeAlerte.A_BOIRE
            c.apogee?.first == annee -> TypeAlerte.APOGEE
            else -> null
        }
    }

    /** Les plus urgents d'abord. */
    fun pour(cave: List<BouteilleCave>, annee: Int): List<Alerte> =
        Cave.trier(cave, annee).mapNotNull { b -> type(b, annee)?.let { Alerte(b, it, annee) } }.sortedBy { it.type }

    fun nouvelles(cave: List<BouteilleCave>, annee: Int, dejaSignalees: Set<String>): List<Alerte> =
        pour(cave, annee).filter { it.cle !in dejaSignalees }

    /** Ajoute [alertes] à ce qui a déjà été signalé, en oubliant les années passées. */
    fun retenir(dejaSignalees: Set<String>, alertes: List<Alerte>, annee: Int): Set<String> =
        dejaSignalees.filter { it.startsWith("$annee:") }.toSet() + alertes.map { it.cle }

    /** Texte de la notification : une ligne par type, avec les premiers vins nommés. */
    fun detail(alertes: List<Alerte>, noms: Int = 4): String =
        alertes.groupBy { it.type }.entries.sortedBy { it.key }.joinToString("\n") { (type, l) ->
            val cites = l.take(noms).joinToString(", ") { a -> listOfNotNull(a.bouteille.titre, a.bouteille.millesime?.toString()).joinToString(" ") }
            val reste = l.size - noms
            "${type.phrase(l.size)} : $cites" + if (reste > 0) " et $reste autre${if (reste > 1) "s" else ""}" else ""
        }

    /** « 2 vins à boire bientôt, 1 vin arrive à son apogée cette année ». */
    fun resume(alertes: List<Alerte>): String =
        alertes.groupBy { it.type }.entries.sortedBy { it.key }.joinToString(", ") { (type, l) -> type.phrase(l.size) }
}
