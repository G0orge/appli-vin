package fr.fredo.vin

import android.content.Context
import android.net.Uri
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Sauvegarde complète de la cave dans un seul fichier .zip : la liste des vins (cave.json) et les photos
 * des étiquettes. L'utilisateur choisit où l'enregistrer (Google Drive, Téléchargements…) ; tout reste gratuit,
 * l'appli n'envoie rien elle-même sur Internet.
 */
object Sauvegarde {
    private const val CAVE = "cave.json"
    private const val PHOTOS = "etiquettes/"

    fun nomFichier(): String = "cave-a-vin-${java.time.LocalDate.now()}.zip"

    /** Écrit la cave et ses photos dans le fichier choisi. Renvoie le nombre de vins sauvegardés. */
    fun exporter(context: Context, depot: DepotCave, cave: List<BouteilleCave>, casiers: List<Casier>, destination: Uri): Int {
        val sortie = context.contentResolver.openOutputStream(destination, "wt") ?: error("fichier inaccessible")
        ZipOutputStream(sortie.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(CAVE))
            zip.write(depot.versJson(cave).toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry(Casiers.FICHIER))
            zip.write(Casiers.ecrire(casiers).toByteArray())
            zip.closeEntry()
            cave.mapNotNull { it.photo?.let(::File) }.filter { it.exists() }.distinctBy { it.name }.forEach { photo ->
                zip.putNextEntry(ZipEntry(PHOTOS + photo.name))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        return cave.size
    }

    /** Contenu d'une sauvegarde ; [casiers] est nul si elle date d'avant la cave en 3D. */
    class Contenu(val cave: List<BouteilleCave>, val casiers: List<Casier>?)

    /**
     * Lit une sauvegarde. Les photos sont recopiées dans l'appli et chaque vin pointe vers sa photo recopiée.
     * Le fichier est entièrement vérifié avant de renvoyer la cave : une sauvegarde abîmée ne touche à rien.
     */
    fun importer(context: Context, depot: DepotCave, source: Uri): Contenu {
        var json: String? = null
        var casiers: List<Casier>? = null
        val photos = mutableMapOf<String, ByteArray>()
        val entree = context.contentResolver.openInputStream(source) ?: error("fichier inaccessible")
        ZipInputStream(entree.buffered()).use { zip ->
            generateSequence { zip.nextEntry }.forEach { e ->
                when {
                    e.name == CAVE -> json = zip.readBytes().decodeToString()
                    e.name == Casiers.FICHIER -> casiers = Casiers.lire(zip.readBytes().decodeToString())
                    // Seulement des noms simples, jamais de chemins (« ../ ») qui sortiraient du dossier des photos.
                    e.name.startsWith(PHOTOS) && !e.isDirectory -> {
                        val nom = e.name.removePrefix(PHOTOS)
                        if (nom.isNotEmpty() && '/' !in nom && '\\' !in nom && nom != "..") photos[nom] = zip.readBytes()
                    }
                }
            }
        }
        val cave = depot.depuisJson(json ?: error("ce fichier n'est pas une sauvegarde de cave"))
        val dossier = Photos.dossierEtiquettes(context)
        val avecPhotos = cave.map { b ->
            val nom = b.photo?.let { File(it).name }
            val octets = nom?.let { photos[it] }
            if (octets == null) b.copy(photo = b.photo?.takeIf { File(it).exists() })
            else b.copy(photo = File(dossier, nom).apply { writeBytes(octets) }.absolutePath)
        }
        return Contenu(avecPhotos, casiers)
    }
}
