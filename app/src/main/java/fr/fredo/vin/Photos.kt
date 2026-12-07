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
    /** Côté le plus long envoyé à l'IA : suffisant pour lire une étiquette, sans gaspiller. */
    private const val COTE_MAX = 1568

    fun nouvelleUri(context: Context): Uri {
        val dossier = File(context.cacheDir, "photos").apply { mkdirs() }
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
}
