package fr.fredo.vin

import android.content.Context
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
import io.sentry.Sentry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class TexteEtiquette(val lignes: List<String>, val codesBarres: List<String>)

/** Lit le texte et le code-barres de l'étiquette directement sur le téléphone, sans Internet et gratuitement. */
object LecteurEtiquette {
    private val lecteur by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    private val scanner by lazy {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A)
                .build(),
        )
    }

    suspend fun lire(contexte: Context, photo: Bitmap): TexteEtiquette {
        val image = InputImage.fromBitmap(photo, 0)
        val lignes = lireAvecModeles(contexte, photo).toMutableList()
        val deja = lignes.map { Texte.normaliser(it) }.toMutableSet()
        fun completer(autres: List<String>) = autres.forEach { l ->
            val n = Texte.normaliser(l)
            if (n.length >= 3 && deja.add(n)) lignes += l
        }
        // ML Kit complète, avec ses seules lignes nouvelles : il lit parfois un millésime ou un petit texte que l'autre rate.
        if (lignes.isEmpty()) completer(lignesDe(image)) else runCatching { completer(lignesDe(image)) }
        // Puis une version noir et blanc très contrastée : fait ressortir les lettres dorées, fines ou sur fond texturé.
        runCatching { completer(lignesDe(InputImage.fromBitmap(contraste(photo), 0))) }
        val codes = runCatching { scanner.process(image).await().mapNotNull { it.rawValue } }.getOrDefault(emptyList())
        return TexteEtiquette(lignes, codes)
    }

    /** Lecture par [LecteurModeles] ; vide si ce téléphone ne sait pas le faire tourner : ML Kit lit alors seul. */
    private suspend fun lireAvecModeles(contexte: Context, photo: Bitmap): List<String> = withContext(Dispatchers.Default) {
        un.withLock {
            // Si l'appli s'est arrêtée deux fois de suite en pleine lecture, c'est sans doute la mémoire : on n'insiste pas.
            val suivi = contexte.getSharedPreferences("lecteur", Context.MODE_PRIVATE)
            val essais = suivi.getInt(ESSAIS, 0)
            if (essais >= 2) {
                // La prochaine photo lui redonne sa chance : l'arrêt a pu venir d'autre chose.
                suivi.edit().putInt(ESSAIS, 1).commit()
                return@withLock emptyList()
            }
            suivi.edit().putInt(ESSAIS, essais + 1).commit()
            try {
                val modeles = LecteurModeles(contexte)
                modeles.use { Reconnaissance.recollerLignes(it.lire(photo), photo.width) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) { // y compris une bibliothèque absente (téléphone 32 bits) ou le manque de mémoire
                if (e !is LinkageError) Sentry.captureException(e)
                emptyList()
            } finally {
                suivi.edit().putInt(ESSAIS, 0).commit()
            }
        }
    }

    private const val ESSAIS = "essais"
    /** Une seule lecture à la fois : les modèles prennent de la mémoire. */
    private val un = Mutex()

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
