package fr.fredo.vin

import android.graphics.Bitmap
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import fr.fredo.vin.core.LigneLue
import fr.fredo.vin.core.Reconnaissance
import fr.fredo.vin.core.Texte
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
        val lignes = lignesDe(image).toMutableList()
        // 2e lecture sur une version noir et blanc très contrastée : fait ressortir les lettres dorées,
        // fines ou sur fond texturé que la 1re lecture rate souvent. On ajoute seulement les lignes nouvelles.
        runCatching {
            val deja = lignes.map { Texte.normaliser(it) }.toMutableSet()
            lignesDe(InputImage.fromBitmap(contraste(photo), 0)).forEach { l ->
                val n = Texte.normaliser(l)
                if (n.length >= 3 && deja.add(n)) lignes += l
            }
        }
        val codes = runCatching { scanner.process(image).await().mapNotNull { it.rawValue } }.getOrDefault(emptyList())
        return TexteEtiquette(lignes, codes)
    }

    /**
     * Les plus gros textes (nom du château, appellation) d'abord : ils sont en général plus importants.
     * « CHÂTEAU » seul sur sa ligne est recollé au nom écrit juste en dessous.
     */
    private suspend fun lignesDe(image: InputImage): List<String> =
        Reconnaissance.recollerLignes(
            lecteur.process(image).await().textBlocks.flatMap { bloc -> bloc.lines }.map { l ->
                val b = l.boundingBox
                LigneLue(l.text, b?.left ?: 0, b?.top ?: 0, b?.right ?: 0, b?.bottom ?: 0)
            },
            image.width,
        )

    private fun contraste(source: Bitmap): Bitmap {
        val sortie = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val c = 1.8f
        val decalage = (1 - c) * 128
        val gris = android.graphics.ColorMatrix().apply { setSaturation(0f) }
        gris.postConcat(android.graphics.ColorMatrix(floatArrayOf(
            c, 0f, 0f, 0f, decalage,
            0f, c, 0f, 0f, decalage,
            0f, 0f, c, 0f, decalage,
            0f, 0f, 0f, 1f, 0f,
        )))
        val pinceau = android.graphics.Paint().apply { colorFilter = android.graphics.ColorMatrixColorFilter(gris) }
        android.graphics.Canvas(sortie).drawBitmap(source, 0f, 0f, pinceau)
        return sortie
    }
}
