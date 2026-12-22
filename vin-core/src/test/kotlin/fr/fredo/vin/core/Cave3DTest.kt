package fr.fredo.vin.core

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Cave3DTest {
    private val casier = Casier("s", "Salon", rangees = 4, colonnes = 6)
    /** L'armoire de Fredo : rangées simples en haut, piles en bas, deux bouteilles en profondeur. */
    private val armoire = Casier("s", "Armoire", listOf(Clayette(6, 2, 2), Clayette(5, 1, 2), Clayette(6, 1, 2), Clayette(6, 3, 2), Clayette(6, 4, 2), Clayette(5, 5, 2)), culots = true)
    private val a = Place("s", 0, 0)
    private val b = Place("s", 3, 5)

    /** Note ce qui est dessiné, pour vérifier les couleurs et les positions. */
    private class Carnet : Peintre {
        class Dessin(val teinte: Teinte, val culot: Boolean, val x: Float, val y: Float, val alpha: Float)
        val bouteilles = mutableListOf<Dessin>()
        val formes = mutableListOf<Facette>()
        val textes = mutableListOf<String>()
        override fun forme(f: Facette, alpha: Float) { formes += f }
        override fun bouteille(teinte: Teinte, culot: Boolean, x: Float, y: Float, alpha: Float) { bouteilles += Dessin(teinte, culot, x, y, alpha) }
        override fun texte(texte: String, x: Float, y: Float, alpha: Float) { textes += texte }
    }

    private fun scene(casier: Casier = this.casier, teintes: Map<Place, Teinte> = mapOf(a to Teinte.ROUGE, b to Teinte.BLANC)) =
        SceneCave().apply { montrer(casier, teintes, null, null, false); dimensionner(360f); terminer() }

    private fun SceneCave.carnet() = Carnet().also(::dessiner)

    @Test
    fun `chaque bouteille a sa couleur et chaque rangee son nom`() {
        val c = scene().carnet()
        assertEquals(listOf(Teinte.BLANC, Teinte.ROUGE), c.bouteilles.map { it.teinte })
        assertEquals(listOf("R4", "R3", "R2", "R1"), c.textes)
    }

    @Test
    fun `les bouteilles cherchees passent au vert et les autres palissent peu a peu`() {
        val s = scene()
        s.montrer(casier, mapOf(a to Teinte.ROUGE, b to Teinte.BLANC), setOf(a), null, false)
        assertTrue(s.avancer(60f))
        // En cours de route : la couleur du vin est encore là, sous le vert.
        assertTrue(s.carnet().bouteilles.map { it.teinte }.containsAll(listOf(Teinte.ROUGE, Teinte.VISEE, Teinte.BLANC, Teinte.PALE)))
        s.terminer()
        assertFalse(s.avancer(16f))
        assertEquals(listOf(Teinte.PALE, Teinte.VISEE), s.carnet().bouteilles.map { it.teinte })
        s.montrer(casier, mapOf(a to Teinte.ROUGE, b to Teinte.BLANC), null, null, false)
        s.terminer()
        assertEquals(listOf(Teinte.BLANC, Teinte.ROUGE), s.carnet().bouteilles.map { it.teinte })
    }

    @Test
    fun `une bouteille retiree disparait en gardant sa couleur`() {
        val s = scene()
        s.montrer(casier, mapOf(b to Teinte.BLANC), null, null, false)
        s.avancer(60f)
        assertTrue(s.carnet().bouteilles.any { it.teinte == Teinte.ROUGE && it.alpha < 1f })
        s.terminer()
        assertEquals(listOf(Teinte.BLANC), s.carnet().bouteilles.map { it.teinte })
    }

    @Test
    fun `on touche la bouteille que l on voit sous tous les angles`() {
        for (profondeur in 1..2) for (angle in listOf(-45f, -20f, 0f, 28f, 45f)) {
            val c = casier.regler(null) { it.copy(profondeur = profondeur) }
            c.places().filter { it.fond == 0 }.forEach { p ->
                val s = scene(c, mapOf(p to Teinte.ROUGE))
                s.tourner(angle - s.angle)
                val d = s.carnet().bouteilles.single()
                // Le milieu du goulot, dessiné devant : il n'est caché par aucune autre bouteille.
                val f = s.facettes(Teinte.ROUGE).last()
                assertEquals(p, s.toucher(d.x + f.x.average().toFloat(), d.y + f.y.average().toFloat()), "$p à $angle°")
            }
        }
        assertNull(scene().toucher(1f, 1f))
    }

    @Test
    fun `dans une pile chaque bouteille de devant se touche par son bout`() {
        for (c in listOf(armoire, armoire.copy(culots = false))) for (angle in listOf(-45f, 0f, 28f, 45f)) {
            val s = scene(c, c.places().associateWith { Teinte.ROUGE })
            s.tourner(angle - s.angle)
            c.places().filter { it.fond == 0 }.forEach { p ->
                val seule = scene(c, mapOf(p to Teinte.ROUGE)).also { it.tourner(angle - it.angle) }
                val d = seule.carnet().bouteilles.last { it.alpha == 1f }
                assertEquals(c.culots, d.culot)
                // Le bout tourné vers soi : rien ne passe devant lui.
                val f = seule.facettes(Teinte.ROUGE, d.culot).last()
                assertEquals(p, s.toucher(d.x + f.x.average().toFloat(), d.y + f.y.average().toFloat()), "$p à $angle°, culots ${c.culots}")
            }
        }
    }

    @Test
    fun `une bouteille cherchee derriere se voit et se touche a travers celles de devant`() {
        val s = scene(armoire, armoire.places().associateWith { Teinte.ROUGE })
        val derriere = Place("s", 4, 2, 1, 1)
        s.montrer(armoire, armoire.places().associateWith { Teinte.ROUGE }, setOf(derriere), null, false)
        s.terminer()
        val c = s.carnet()
        assertEquals(1, c.bouteilles.count { it.teinte == Teinte.VISEE && it.alpha == 1f })
        // Seules celles de devant, sur cette rangée, deviennent transparentes.
        assertEquals(24, c.bouteilles.count { it.teinte == Teinte.PALE && it.alpha < 0.5f })
        val d = c.bouteilles.single { it.teinte == Teinte.VISEE }
        val f = s.facettes(Teinte.VISEE).last()
        assertEquals(derriere, s.toucher(d.x + f.x.average().toFloat(), d.y + f.y.average().toFloat()))
    }

    @Test
    fun `on ne propose une place en hauteur que sur une bouteille`() {
        val c = Casier("s", "", listOf(Clayette(4, 3)))
        val s = SceneCave().apply { montrer(c, mapOf(Place("s", 0, 1) to Teinte.ROUGE), null, null, true); dimensionner(360f); terminer() }
        val fantomes = s.carnet().bouteilles.filter { it.teinte == Teinte.VISEE }
        assertEquals(2, fantomes.size)
        // La place libre passe avant la bouteille qui la porte.
        val f = s.facettes(Teinte.VISEE).last()
        val touchees = fantomes.map { s.toucher(it.x + f.x.average().toFloat(), it.y + f.y.average().toFloat()) }
        assertTrue(touchees.all { it?.couche == 1 }, "$touchees")
    }

    @Test
    fun `tout tient dans la largeur et la hauteur annoncees`() {
        val tailles = listOf(casier, Casier("s", "", 1, 1), Casier("s", "", 15, 10, 2), Casier("s", "", 2, 10), armoire, armoire.copy(culots = false))
        for (c in tailles) for (angle in listOf(-45f, 0f, 45f)) {
            val s = scene(c, c.places().associateWith { Teinte.ROUGE })
            s.tourner(angle - s.angle)
            val dessin = s.carnet()
            val f = s.facettes(Teinte.ROUGE) + s.facettes(Teinte.ROUGE, culot = true)
            f.forEach { assertTrue(it.x.indices.all { i -> hypot(it.x[i], it.y[i]) <= s.rayonImage }) }
            val xs = dessin.formes.flatMap { it.x.toList() } + dessin.bouteilles.flatMap { b -> listOf(b.x + f.minOf { it.x.min() }, b.x + f.maxOf { it.x.max() }) }
            val ys = dessin.formes.flatMap { it.y.toList() } + dessin.bouteilles.flatMap { b -> listOf(b.y + f.minOf { it.y.min() }, b.y + f.maxOf { it.y.max() }) }
            assertTrue(xs.min() >= 0f && xs.max() <= 360f, "$c $angle : ${xs.min()}..${xs.max()}")
            assertTrue(ys.min() >= 0f && ys.max() <= s.hauteur, "$c $angle : ${ys.min()}..${ys.max()} / ${s.hauteur}")
        }
    }

    @Test
    fun `la rotation s arrete aux bords`() {
        val s = scene()
        s.tourner(500f)
        assertTrue(abs(s.angle - SceneCave.ANGLE_MAX) < 0.01f)
        val v = s.version
        s.tourner(10f)
        assertEquals(v, s.version)
    }
}
