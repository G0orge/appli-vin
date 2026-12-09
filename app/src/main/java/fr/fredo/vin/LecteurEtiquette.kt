package fr.fredo.vin

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/** Lit le texte de l'étiquette directement sur le téléphone (ML Kit, sans Internet, gratuit). */
object LecteurEtiquette {
    private val lecteur by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    suspend fun lire(photo: Bitmap): List<String> {
        val resultat = lecteur.process(InputImage.fromBitmap(photo, 0)).await()
        // Les plus gros textes (nom du château, appellation) d'abord : ils sont en général plus importants.
        return resultat.textBlocks
            .flatMap { bloc -> bloc.lines }
            .sortedByDescending { it.boundingBox?.height() ?: 0 }
            .map { it.text }
    }
}
