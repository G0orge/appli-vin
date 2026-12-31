package fr.fredo.vin.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals

class LignesDeTexteTest {
    /** Carte de 200 sur 200 avec un rectangle de texte penché. */
    private fun carte(cx: Double, cy: Double, l: Double, h: Double, t: Double, note: Float = 0.9f) = FloatArray(200 * 200) { i ->
        val x = i % 200 - cx
        val y = i / 200 - cy
        if (abs(x * cos(t) + y * sin(t)) <= l / 2 && abs(y * cos(t) - x * sin(t)) <= h / 2) note else 0f
    }

    @Test
    fun `une ligne droite ou penchee est entouree avec une marge`() {
        for (angle in listOf(0.0, 0.3, -0.5)) {
            val z = LignesDeTexte.trouver(carte(100.0, 90.0, 120.0, 20.0, angle), 200, 200).single()
            assertEquals(100.0, z.x, 1.5)
            assertEquals(90.0, z.y, 1.5)
            assertEquals(angle, z.angle, 0.04)
            // Marge : 120 × 20 × 1,5 / 280, soit environ 13 de chaque côté.
            assertEquals(146.0, z.longueur, 4.0)
            assertEquals(46.0, z.hauteur, 4.0)
        }
    }

    @Test
    fun `une ligne debout est plus haute que longue`() {
        val z = LignesDeTexte.trouver(carte(100.0, 100.0, 120.0, 20.0, PI / 2), 200, 200).single()
        assertEquals(true, z.hauteur > 2 * z.longueur)
    }

    @Test
    fun `les taches minuscules ou incertaines sont ecartees`() {
        assertEquals(0, LignesDeTexte.trouver(carte(100.0, 100.0, 2.0, 2.0, 0.0), 200, 200).size)
        assertEquals(0, LignesDeTexte.trouver(carte(100.0, 100.0, 120.0, 20.0, 0.0, 0.4f), 200, 200).size)
    }

    @Test
    fun `les lettres repetees ne comptent qu'une fois sauf si un blanc les separe`() {
        val lettres = LignesDeTexte.lettres("A\nL\n")
        assertEquals(listOf("", "A", "L", " "), lettres)
        fun notes(vararg choix: Int) = FloatArray(choix.size * 4) { if (it % 4 == choix[it / 4]) 0.8f else 0.05f }
        val (texte, sur) = LignesDeTexte.dechiffrer(notes(1, 1, 0, 2, 2, 0, 2, 3, 1, 3), lettres)
        assertEquals("ALL A", texte)
        assertEquals(0.8, sur, 0.001)
        assertEquals("" to 0.0, LignesDeTexte.dechiffrer(notes(0, 0), lettres))
    }
}
