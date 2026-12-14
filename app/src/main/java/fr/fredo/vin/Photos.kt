package fr.fredo.vin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import java.io.File

object Photos {
    /** Côté le plus long conservé : assez pour lire l'étiquette, sans remplir le téléphone. */
    private const val COTE_MAX = 1600

    private fun dossierPrises(context: Context) = File(context.cacheDir, "photos").apply { mkdirs() }

    fun nouvelleUri(context: Context): Uri {
        val dossier = dossierPrises(context)
        val fichier = File(dossier, "etiquette_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fichiers", fichier)
    }

    /** Lit la photo, la redresse, la réduit et la renvoie en JPEG. */
    fun preparer(context: Context, uri: Uri): Pair<Bitmap, ByteArray> {
        val resolver = context.contentResolver
        val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bornes) }

        var echantillon = 1
        while (maxOf(bornes.outWidth, bornes.outHeight) / (echantillon * 2) >= COTE_MAX) echantillon *= 2
        val brut = resolver.openInputStream(uri).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = echantillon })
        } ?: error("Impossible de lire la photo")

        val rotation = resolver.openInputStream(uri).use { flux ->
            when (flux?.let { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1) }) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }
        val echelle = minOf(1f, COTE_MAX.toFloat() / maxOf(brut.width, brut.height))
        val matrice = Matrix().apply { postRotate(rotation); postScale(echelle, echelle) }
        val image = Bitmap.createBitmap(brut, 0, 0, brut.width, brut.height, matrice, true)

        val jpeg = ByteArrayOutputStream().use { sortie ->
            image.compress(Bitmap.CompressFormat.JPEG, 85, sortie)
            sortie.toByteArray()
        }
        return image to jpeg
    }

    /**
     * Les photos prises à l'appareil (pleine résolution, plusieurs Mo chacune) ne servent que le temps de la lecture :
     * une copie réduite est gardée avec la bouteille. On efface celles de plus d'un jour.
     */
    fun nettoyerPrises(context: Context) {
        val limite = System.currentTimeMillis() - 24 * 3600 * 1000L
        dossierPrises(context).listFiles()?.filter { it.lastModified() < limite }?.forEach { it.delete() }
    }

    /** Décode une photo en mémoire (octets JPEG) ou sur le disque, réduite à [cote] pixels de côté au plus. */
    fun charger(jpeg: ByteArray?, chemin: String?, cote: Int): Bitmap? =
        jpeg?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } ?: chemin?.let { miniature(it, cote) }

    private fun dossierEtiquettes(context: Context) = File(context.filesDir, "etiquettes").apply { mkdirs() }

    fun enregistrer(context: Context, id: String, jpeg: ByteArray): String {
        // Nom unique à chaque enregistrement, pour que l'affichage se mette à jour si la photo change.
        val fichier = File(dossierEtiquettes(context), "${id}_${System.currentTimeMillis()}.jpg")
        fichier.writeBytes(jpeg)
        return fichier.absolutePath
    }

    fun supprimer(chemin: String?) {
        chemin?.let { File(it).delete() }
    }

    /** Miniature pour la liste de la cave. */
    fun miniature(chemin: String, cote: Int = 256): Bitmap? {
        val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(chemin, bornes)
        var echantillon = 1
        while (maxOf(bornes.outWidth, bornes.outHeight) / (echantillon * 2) >= cote) echantillon *= 2
        return BitmapFactory.decodeFile(chemin, BitmapFactory.Options().apply { inSampleSize = echantillon })
    }
}
