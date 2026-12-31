package fr.fredo.vin

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import fr.fredo.vin.core.LigneLue
import fr.fredo.vin.core.LignesDeTexte
import fr.fredo.vin.core.ZoneDeTexte
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Lecteur d'étiquettes PP-OCRv6, le même que sur iPhone : un premier modèle trouve les lignes de texte, un second les lit.
 * Il lit bien mieux que ML Kit les noms en lettres anglaises ou dorées. Tout se fait sur le téléphone, sans Internet.
 */
class LecteurModeles(contexte: Context) : AutoCloseable {
    private val moteur = OrtEnvironment.getEnvironment()
    private val options = OrtSession.SessionOptions().apply {
        setIntraOpNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(1, 4))
    }
    private val detection = moteur.createSession(contexte.assets.open("detection.onnx").use { it.readBytes() }, options)
    private val lecture = moteur.createSession(contexte.assets.open("lecture.onnx").use { it.readBytes() }, options)
    private val lettres = LignesDeTexte.lettres(contexte.assets.open("caracteres.txt").use { it.readBytes().decodeToString() })
    private val pinceau = Paint(Paint.FILTER_BITMAP_FLAG)

    private class Lu(val texte: String, val sur: Double)

    fun lire(photo: Bitmap): List<LigneLue> {
        val echelle = min(1f, COTE / max(photo.width, photo.height))
        fun cote(n: Int) = max(32, (n * echelle / 32).roundToInt() * 32)
        val l = cote(photo.width)
        val h = cote(photo.height)
        val reduite = dessiner(l, h, photo, Matrix().apply { setScale(l / photo.width.toFloat(), h / photo.height.toFloat()) })
        val zones = LignesDeTexte.trouver(calculer(detection, reduite, floatArrayOf(0.485f, 0.456f, 0.406f), floatArrayOf(0.229f, 0.224f, 0.225f)), l, h)
        // Les gros titres sont lus sur une copie réduite de moitié ou plus : les réduire d'un coup les abîmerait.
        val copies = generateSequence(photo) { Bitmap.createScaledBitmap(it, max(1, it.width / 2), max(1, it.height / 2), true) }.take(4).toList()
        return zones.mapNotNull { lireZone(copies, it, photo.width / l.toDouble(), photo.height / h.toDouble()) }
    }

    /** Une ligne debout (collerette, bord d'étiquette) est lue dans les deux sens ; on garde le plus sûr. */
    private fun lireZone(copies: List<Bitmap>, z: ZoneDeTexte, ex: Double, ey: Double): LigneLue? {
        val x = (z.x + 0.5) * ex
        val y = (z.y + 0.5) * ey
        val l = z.longueur * ex
        val h = z.hauteur * ey
        val lu = if (h > 1.5 * l) listOf(-PI / 2, PI / 2).map { lireBande(copies, x, y, h, l, z.angle + it) }.maxBy { it.sur }
        else lireBande(copies, x, y, l, h, z.angle)
        if (lu.texte.isEmpty() || lu.sur < LignesDeTexte.CONFIANCE) return null
        val c = abs(cos(z.angle))
        val s = abs(sin(z.angle))
        val dx = (l * c + h * s) / 2
        val dy = (l * s + h * c) / 2
        return LigneLue(lu.texte, (x - dx).toInt(), (y - dy).toInt(), (x + dx).toInt(), (y + dy).toInt())
    }

    /** Redresse la ligne sur 48 points de haut, puis la lit. */
    private fun lireBande(copies: List<Bitmap>, x: Double, y: Double, l: Double, h: Double, angle: Double): Lu {
        val largeur = (ceil(l * HAUTEUR / h / 8) * 8).toInt().coerceIn(HAUTEUR, 2400)
        val copie = copies.last { it === copies[0] || h * it.height / copies[0].height >= HAUTEUR }
        val bande = dessiner(largeur, HAUTEUR, copie, Matrix().apply {
            setScale(copies[0].width / copie.width.toFloat(), copies[0].height / copie.height.toFloat())
            postTranslate(-x.toFloat(), -y.toFloat())
            postRotate((-angle * 180 / PI).toFloat())
            postScale((largeur / l).toFloat(), (HAUTEUR / h).toFloat())
            postTranslate(largeur / 2f, HAUTEUR / 2f)
        })
        val demi = floatArrayOf(0.5f, 0.5f, 0.5f)
        val (texte, sur) = LignesDeTexte.dechiffrer(calculer(lecture, bande, demi, demi), lettres)
        return Lu(texte, sur)
    }

    private fun dessiner(l: Int, h: Int, source: Bitmap, matrice: Matrix): Bitmap =
        Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888).also { Canvas(it).drawBitmap(source, matrice, pinceau) }

    /** Donne l'image au modèle, couleurs dans l'ordre bleu, vert, rouge qu'il attend, et renvoie son résultat à plat. */
    private fun calculer(modele: OrtSession, image: Bitmap, moyenne: FloatArray, ecart: FloatArray): FloatArray {
        val n = image.width * image.height
        val points = IntArray(n).also { image.getPixels(it, 0, image.width, 0, 0, image.width, image.height) }
        image.recycle()
        val valeurs = FloatArray(3 * n)
        for (c in 0..2) for (i in 0 until n) valeurs[c * n + i] = ((points[i] shr (8 * c) and 0xFF) / 255f - moyenne[c]) / ecart[c]
        val forme = longArrayOf(1, 3, (n / image.width).toLong(), image.width.toLong())
        return OnnxTensor.createTensor(moteur, FloatBuffer.wrap(valeurs), forme).use { entree ->
            modele.run(mapOf(modele.inputNames.first() to entree)).use { sortie ->
                val resultat = (sortie[0] as OnnxTensor).floatBuffer
                FloatArray(resultat.remaining()).also { resultat.get(it) }
            }
        }
    }

    override fun close() {
        detection.close()
        lecture.close()
        options.close()
    }

    private companion object {
        /** Côté le plus long de l'image donnée au premier modèle. */
        const val COTE = 960f
        /** Hauteur des lignes données au second modèle. */
        const val HAUTEUR = 48
    }
}
