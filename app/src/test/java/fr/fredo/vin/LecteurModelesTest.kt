package fr.fredo.vin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Le lecteur d'étiquettes lit une vraie image, avec ses vrais modèles. */
@RunWith(RobolectricTestRunner::class)
class LecteurModelesTest {
    private fun etiquette(angle: Float = 0f) = Bitmap.createBitmap(1200, 1600, Bitmap.Config.ARGB_8888).also { image ->
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.SERIF }
        Canvas(image).run {
            drawColor(Color.rgb(245, 240, 228))
            rotate(angle, 600f, 800f)
            pinceau.color = Color.rgb(40, 30, 30)
            fun ligne(texte: String, y: Float, taille: Float) { pinceau.textSize = taille; drawText(texte, 600f, y, pinceau) }
            ligne("CHÂTEAU", 500f, 70f)
            ligne("Bois-Fleuret", 660f, 150f)
            ligne("APPELLATION MÉDOC CONTRÔLÉE", 860f, 40f)
            ligne("2019", 1000f, 60f)
        }
    }

    @Test fun `une étiquette droite ou penchée est lue, chaque ligne à sa place`() {
        LecteurModeles(RuntimeEnvironment.getApplication()).use { lecteur ->
            for (angle in listOf(0f, 12f)) {
                val lignes = lecteur.lire(etiquette(angle)).sortedBy { it.haut }
                assertEquals(listOf("CHÂTEAU", "Bois-Fleuret", "APPELLATION MÉDOC CONTRÔLÉE", "2019"), lignes.map { it.texte })
                assertTrue(lignes.all { 600 in it.gauche - 100..it.droite + 100 })
            }
        }
    }

    @Test fun `une photo sans texte ne donne rien`() {
        val vide = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.DKGRAY) }
        assertTrue(LecteurModeles(RuntimeEnvironment.getApplication()).use { it.lire(vide) }.isEmpty())
    }
}
