package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MillesimesTest {
    private fun ap(nom: String, couleur: Couleur = Couleur.ROUGE) =
        BaseAppellations.toutes.first { it.nom == nom && it.couleur == couleur }

    @Test
    fun `grandes et petites annees de bordeaux`() {
        val pauillac = ap("Pauillac")
        assertEquals(Millesimes.Qualite.EXCEPTIONNEL, Millesimes.info(pauillac, 2010)?.qualite)
        assertEquals(Millesimes.Qualite.DIFFICILE, Millesimes.info(pauillac, 2013)?.qualite)
        assertEquals("Bordeaux (rouges)", Millesimes.info(pauillac, 2010)?.region)
    }

    @Test
    fun `rhone nord et sud`() {
        assertEquals("Rhône nord", Millesimes.regionDe(ap("Côte-Rôtie")))
        assertEquals("Rhône sud", Millesimes.regionDe(ap("Châteauneuf-du-Pape")))
    }

    @Test
    fun `annee ou region inconnue sans effet`() {
        val pauillac = ap("Pauillac")
        assertNull(Millesimes.info(pauillac, null))
        assertNull(Millesimes.info(pauillac, 1990))
        assertNull(Millesimes.info(pauillac, 2025))
        assertEquals(1.0, Millesimes.facteur(ap("Bandol"), 2010))
    }

    @Test
    fun `chaque region a une note par annee`() {
        listOf(2000, 2024).forEach { assertTrue(Millesimes.info(ap("Chablis", Couleur.BLANC), it) != null) }
    }

    @Test
    fun `la cave allonge la garde d une grande annee`() {
        val pauillac = ap("Pauillac")
        val grande = BouteilleCave("a", 0, null, "A", pauillac.id, 2010, 1).conseil(2026)!!
        val normale = Garde.conseil(pauillac, 2010, 2026)
        assertTrue(grande.boireAvant!! > normale.boireAvant!!)
        val petite = BouteilleCave("b", 0, null, "B", pauillac.id, 2013, 1).conseil(2026)!!
        assertTrue(petite.boireAvant!! < Garde.conseil(pauillac, 2013, 2026).boireAvant!!)
    }
}
