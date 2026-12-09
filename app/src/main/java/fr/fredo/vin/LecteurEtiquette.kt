package fr.fredo.vin

import android.graphics.Bitmap
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

data class TexteEtiquette(val lignes: List<String>, val codesBarres: List<String>)

/** Lit le texte et le code-barres de l'étiquette directement sur le téléphone (ML Kit, sans Internet, gratuit). */
object LecteurEtiquette {
    private val lecteur by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val scanner by lazy {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
                .build(),
        )
    }

    suspend fun lire(photo: Bitmap): TexteEtiquette {
        val image = InputImage.fromBitmap(photo, 0)
        val texte = lecteur.process(image).await()
        // Les plus gros textes (nom du château, appellation) d'abord : ils sont en général plus importants.
        val lignes = texte.textBlocks
            .flatMap { bloc -> bloc.lines }
            .sortedByDescending { it.boundingBox?.height() ?: 0 }
            .map { it.text }
        val codes = runCatching { scanner.process(image).await().mapNotNull { it.rawValue } }.getOrDefault(emptyList())
        return TexteEtiquette(lignes, codes)
    }
}
