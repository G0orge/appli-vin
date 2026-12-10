package fr.fredo.vin

import android.content.Context
import fr.fredo.vin.core.BouteilleCave
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Enregistre la cave dans un fichier JSON privé de l'appli. */
class DepotCave(context: Context) {
    private val fichier = File(context.filesDir, "cave.json")

    fun charger(): List<BouteilleCave> {
        if (!fichier.exists()) return emptyList()
        val tableau = JSONArray(fichier.readText())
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
            )
        }
    }

    fun sauver(cave: List<BouteilleCave>) {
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
            })
        }
        val temp = File(fichier.parentFile, "cave.json.tmp")
        temp.writeText(tableau.toString())
        temp.renameTo(fichier)
    }
}
