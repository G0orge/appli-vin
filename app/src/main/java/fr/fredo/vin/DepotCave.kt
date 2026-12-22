package fr.fredo.vin

import android.content.Context
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.CopieCave
import fr.fredo.vin.core.MotifCopie
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.VersionsCave
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.ZoneId
import java.text.DateFormat
import java.util.Date

/** « 21 décembre 2026 à 10:12 », dans la langue du téléphone. */
fun dateEtHeure(ms: Long): String {
    val d = Date(ms)
    return "${DateFormat.getDateInstance(DateFormat.LONG).format(d)} à ${DateFormat.getTimeInstance(DateFormat.SHORT).format(d)}"
}

/** Enregistre la cave dans un fichier JSON privé de l'appli. */
class DepotCave(context: Context) {
    private val fichier = File(context.filesDir, "cave.json")

    /** [copie] : copie remise en place parce que la cave était illisible ; [perdue] : illisible, et aucune copie à remettre. */
    class Chargement(val cave: List<BouteilleCave>, val copie: CopieCave? = null, val remise: Boolean = false, val perdue: Boolean = false)

    /** Une version précédente que l'on peut remettre, avec le nombre de vins qu'elle contient. */
    class Version(val copie: CopieCave, val vins: Int)

    /**
     * Lit la cave. Si le fichier est abîmé, il est mis de côté (cave-illisible-….json) et la copie automatique
     * la plus récente prend sa place. Une erreur d'accès au fichier est renvoyée telle quelle : rien n'est touché.
     */
    @Synchronized
    fun charger(): Chargement {
        if (!fichier.exists()) return Chargement(emptyList())
        val json = fichier.readText()
        runCatching { depuisJson(json) }.onSuccess { return Chargement(it) }
        fichier.copyTo(dans(VersionsCave.nom(MotifCopie.ILLISIBLE, System.currentTimeMillis())), overwrite = true)
        for (nom in VersionsCave.aEssayer(noms())) {
            val cave = runCatching { depuisJson(dans(nom).readText()) }.getOrNull() ?: continue
            ecrire(versJson(cave))
            effacerCopiesEnTrop()
            return Chargement(cave, VersionsCave.lire(nom), remise = true)
        }
        ecrire("[]")
        effacerCopiesEnTrop()
        return Chargement(emptyList(), perdue = true)
    }

    /** Pour la vérification en arrière-plan : lit la cave sans jamais rien réparer ni écrire (null si elle est illisible). */
    fun lireSansReparer(): List<BouteilleCave>? =
        runCatching { if (fichier.exists()) depuisJson(fichier.readText()) else emptyList() }.getOrNull()

    /** Versions précédentes lisibles, de la plus récente à la plus ancienne. */
    @Synchronized
    fun versions(): List<Version> = VersionsCave.proposables(noms()).mapNotNull { c ->
        runCatching { Version(c, depuisJson(dans(c.nom).readText()).size) }.getOrNull()
    }

    fun lireVersion(copie: CopieCave): List<BouteilleCave> = depuisJson(dans(copie.nom).readText())

    private fun dans(nom: String) = File(fichier.parentFile, nom)

    private fun noms(): List<String> = fichier.parentFile?.list()?.toList().orEmpty()

    private fun effacerCopiesEnTrop() = VersionsCave.aEffacer(noms()).forEach { dans(it).delete() }

    /** Cave lue depuis son texte JSON (fichier de l'appli ou sauvegarde). */
    fun depuisJson(json: String): List<BouteilleCave> {
        val tableau = JSONArray(json)
        return (0 until tableau.length()).map { i ->
            val o = tableau.getJSONObject(i)
            BouteilleCave(
                id = o.getString("id"),
                ajouteeLe = o.optLong("ajouteeLe"),
                photo = o.optString("photo").ifBlank { null },
                producteur = o.optString("producteur"),
                appellationId = o.optString("appellationId").ifBlank { null },
                millesime = if (o.has("millesime")) o.getInt("millesime") else null,
                quantite = o.optInt("quantite", 1),
                note = o.optString("note"),
                texteLu = o.optString("texteLu"),
                cepagesPerso = o.optString("cepagesPerso"),
                vinification = o.optString("vinification"),
                recompenses = o.optString("recompenses"),
                degre = o.optString("degre"),
                contenance = o.optString("contenance", "75 cl"),
                notesDomaine = o.optString("notesDomaine"),
                couleurPerso = o.optString("couleurPerso").ifBlank { null }
                    ?.let { n -> Couleur.entries.firstOrNull { it.name == n } },
                boireDes = if (o.has("boireDes")) o.getInt("boireDes") else null,
                boireAvant = if (o.has("boireAvant")) o.getInt("boireAvant") else null,
                // Anciennes fiches : on repère les seconds vins connus d'après leur nom.
                secondVin = if (o.has("secondVin")) o.getBoolean("secondVin")
                    else Garde.estSecondVin(o.optString("producteur")),
                noteSur100 = if (o.has("noteSur100")) o.getInt("noteSur100") else null,
                sorties = o.optJSONArray("sorties")?.let { t ->
                    (0 until t.length()).map { j ->
                        val s = t.getJSONObject(j)
                        SortieCave(
                            date = s.getString("date"),
                            motif = MotifSortie.entries.firstOrNull { it.name == s.optString("motif") } ?: MotifSortie.BUE,
                            commentaire = s.optString("commentaire"),
                            noteSur100 = if (s.has("noteSur100")) s.getInt("noteSur100") else null,
                        )
                    }
                }.orEmpty(),
                emplacement = o.optString("emplacement"),
                places = o.optJSONArray("places")?.let { t -> (0 until t.length()).mapNotNull { Place.lire(t.optString(it)) } }.orEmpty(),
            )
        }
    }

    /** Copie de la cave actuelle, avant de la remplacer par une sauvegarde ou une version précédente. */
    @Synchronized
    fun copieDeSecours() {
        if (!fichier.exists() || VersionsCave.estVide(fichier.readText())) return
        fichier.copyTo(dans(VersionsCave.nom(MotifCopie.AVANT_RETOUR, System.currentTimeMillis())), overwrite = true)
        effacerCopiesEnTrop()
    }

    /** Enregistre la cave, après avoir gardé son contenu précédent (et une copie par jour). */
    @Synchronized
    fun sauver(cave: List<BouteilleCave>) {
        val actuel = if (fichier.exists()) fichier.readText() else null
        if (VersionsCave.copieDuJourAFaire(noms(), debutDuJour(), actuel)) {
            fichier.copyTo(dans(VersionsCave.nom(MotifCopie.JOUR, System.currentTimeMillis())), overwrite = true)
            effacerCopiesEnTrop()
        }
        if (actuel != null && !VersionsCave.estVide(actuel)) fichier.copyTo(dans(VersionsCave.PRECEDENTE), overwrite = true)
        ecrire(versJson(cave))
    }

    /** Casiers construits pour la cave en 3D (aucun tant que l'utilisateur n'en a pas fait). */
    @Synchronized
    fun casiers(): List<Casier> = dans(Casiers.FICHIER).let { if (it.exists()) Casiers.lire(it.readText()) else emptyList() }

    @Synchronized
    fun sauverCasiers(casiers: List<Casier>) = ecrire(Casiers.ecrire(casiers), dans(Casiers.FICHIER))

    /** Écrit d'abord un fichier temporaire puis le renomme : un arrêt brutal ne laisse jamais une cave à moitié écrite. */
    private fun ecrire(contenu: String, cible: File = fichier) {
        val temp = dans(cible.name + ".tmp")
        FileOutputStream(temp).use { it.write(contenu.toByteArray()); it.fd.sync() }
        check(temp.renameTo(cible)) { "Impossible d'enregistrer la cave" }
    }

    private fun debutDuJour(): Long =
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun versJson(cave: List<BouteilleCave>): String {
        val tableau = JSONArray()
        cave.forEach { b ->
            tableau.put(JSONObject().apply {
                put("id", b.id)
                put("ajouteeLe", b.ajouteeLe)
                b.photo?.let { put("photo", it) }
                put("producteur", b.producteur)
                b.appellationId?.let { put("appellationId", it) }
                b.millesime?.let { put("millesime", it) }
                put("quantite", b.quantite)
                put("note", b.note)
                put("texteLu", b.texteLu)
                put("cepagesPerso", b.cepagesPerso)
                put("vinification", b.vinification)
                put("recompenses", b.recompenses)
                put("degre", b.degre)
                put("contenance", b.contenance)
                put("notesDomaine", b.notesDomaine)
                put("emplacement", b.emplacement)
                if (b.places.isNotEmpty()) put("places", JSONArray(b.places.map { it.texte }))
                b.couleurPerso?.let { put("couleurPerso", it.name) }
                b.boireDes?.let { put("boireDes", it) }
                b.boireAvant?.let { put("boireAvant", it) }
                put("secondVin", b.secondVin)
                b.noteSur100?.let { put("noteSur100", it) }
                if (b.sorties.isNotEmpty()) put("sorties", JSONArray().apply {
                    b.sorties.forEach { s ->
                        put(JSONObject().apply {
                            put("date", s.date)
                            put("motif", s.motif.name)
                            if (s.commentaire.isNotBlank()) put("commentaire", s.commentaire)
                            s.noteSur100?.let { put("noteSur100", it) }
                        })
                    }
                })
            })
        }
        return tableau.toString(1)
    }
}
