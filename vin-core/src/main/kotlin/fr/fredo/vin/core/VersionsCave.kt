package fr.fredo.vin.core

/** Pourquoi une copie de la cave a été gardée ; [prefixe] est le début du nom sous lequel elle est rangée. */
enum class MotifCopie(val prefixe: String, val gardees: Int) {
    /** La cave telle qu'elle était avant la première modification de la journée. */
    JOUR("cave-version-", 10),
    /** La cave remplacée par une sauvegarde ou par une version précédente. */
    AVANT_RETOUR("cave-avant-restauration-", 5),
    /** Un fichier que l'appli n'a pas réussi à lire : gardé tel quel, jamais proposé. */
    ILLISIBLE("cave-illisible-", 3),
}

/** Une copie de la cave, reconnue à son nom ; [date] en millisecondes. */
data class CopieCave(val nom: String, val motif: MotifCopie, val date: Long)

/**
 * Règles des copies automatiques de la cave, communes à Android (fichiers) et au web (base du navigateur) :
 * comment elles s'appellent, lesquelles proposer, lesquelles effacer.
 */
object VersionsCave {
    /** Contenu de la cave juste avant le dernier enregistrement : la première copie à essayer si la cave est abîmée. */
    const val PRECEDENTE = "cave-precedente.json"

    private const val FIN = ".json"

    fun nom(motif: MotifCopie, date: Long): String = motif.prefixe + date + FIN

    fun lire(nom: String): CopieCave? {
        val motif = MotifCopie.entries.firstOrNull { nom.startsWith(it.prefixe) } ?: return null
        if (!nom.endsWith(FIN)) return null
        val date = nom.removePrefix(motif.prefixe).removeSuffix(FIN).toLongOrNull() ?: return null
        return CopieCave(nom, motif, date)
    }

    /** Faut-il garder une copie avant d'enregistrer ? Une seule par jour ; une cave vide n'en vaut pas la peine. */
    fun copieDuJourAFaire(noms: Collection<String>, debutDuJour: Long, contenuActuel: String?): Boolean =
        contenuActuel != null && !estVide(contenuActuel) &&
            noms.mapNotNull(::lire).none { it.motif == MotifCopie.JOUR && it.date >= debutDuJour }

    fun estVide(json: String): Boolean = json.filterNot { it.isWhitespace() }.let { it.isEmpty() || it == "[]" }

    /** Copies que l'on peut proposer pour revenir en arrière, de la plus récente à la plus ancienne. */
    fun proposables(noms: Collection<String>): List<CopieCave> =
        noms.mapNotNull(::lire).filter { it.motif != MotifCopie.ILLISIBLE }.sortedByDescending { it.date }

    /** Noms à essayer, dans l'ordre, quand la cave ne peut pas être lue. */
    fun aEssayer(noms: Collection<String>): List<String> =
        listOf(PRECEDENTE).filter { it in noms } + proposables(noms).map { it.nom }

    /** Copies en trop : on ne garde que les plus récentes de chaque sorte. */
    fun aEffacer(noms: Collection<String>): List<String> =
        noms.mapNotNull(::lire).groupBy { it.motif }
            .flatMap { (motif, copies) -> copies.sortedByDescending { it.date }.drop(motif.gardees) }
            .map { it.nom }
}
