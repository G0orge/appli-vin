package fr.fredo.vin

import android.content.Context
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.Garde
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Enregistre la cave dans un fichier JSON privé de l'appli. */
class DepotCave(context: Context) {
    private val fichier = File(context.filesDir, "cave.json")

    /**
     * Lit la cave. Si le fichier est abîmé, on en garde une copie (cave-illisible-….json) avant de renvoyer
     * l'erreur : la prochaine sauvegarde ne pourra plus effacer les données pour de bon.
     */
    fun charger(): List<BouteilleCave> {
        if (!fichier.exists()) return emptyList()
        return try {
            depuisJson(fichier.readText())
        } catch (e: Exception) {
            runCatching { fichier.copyTo(File(fichier.parentFile, "cave-illisible-${System.currentTimeMillis()}.json")) }
            throw e
        }
    }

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
            )
        }
    }

    /** Copie de la cave actuelle (avant une restauration), au cas où on voudrait revenir en arrière. */
    fun copieDeSecours() {
        if (fichier.exists()) fichier.copyTo(File(fichier.parentFile, "cave-avant-restauration-${System.currentTimeMillis()}.json"))
    }

    /** Écrit d'abord un fichier temporaire puis le renomme : un arrêt brutal ne laisse jamais une cave à moitié écrite. */
    @Synchronized
    fun sauver(cave: List<BouteilleCave>) {
        val temp = File(fichier.parentFile, "cave.json.tmp")
        temp.writeText(versJson(cave))
        check(temp.renameTo(fichier)) { "Impossible d'enregistrer la cave" }
    }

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
