package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GardeEtCaveTest {
    private val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" } // 8, 12, 25, 35

    @Test
    fun `pauillac jeune a garder`() {
        val c = Garde.conseil(pauillac, 2022, 2026)
        assertEquals(StatutGarde.TROP_JEUNE, c.statut)
        assertEquals(4, c.anneesAAttendre)
        assertEquals(2030, c.boireAPartirDe)
        assertEquals(2034..2047, c.apogee)
    }

    @Test
    fun `les etapes de la vie du vin`() {
        assertEquals(StatutGarde.BUVABLE, Garde.conseil(pauillac, 2016, 2026).statut)
        assertEquals(StatutGarde.APOGEE, Garde.conseil(pauillac, 2010, 2026).statut)
        assertEquals(StatutGarde.DECLIN, Garde.conseil(pauillac, 1998, 2026).statut)
        assertEquals(StatutGarde.PASSE, Garde.conseil(pauillac, 1985, 2026).statut)
    }

    @Test
    fun `sans millesime`() {
        val c = Garde.conseil(pauillac, null, 2026)
        assertEquals(StatutGarde.INCONNU, c.statut)
        assertNull(c.boireAPartirDe)
    }

    @Test
    fun `la cave met en tete ce qu il faut boire`() {
        fun b(id: String, millesime: Int, q: Int = 1) = BouteilleCave(id, 0, null, id, pauillac.id, millesime, q)
        val triee = Cave.trier(listOf(b("jeune", 2022), b("vide", 1998, 0), b("apogee", 2010), b("declin", 1998)), 2026)
        assertEquals(listOf("declin", "apogee", "jeune", "vide"), triee.map { it.id })
        assertEquals(3, Cave.totalBouteilles(triee))
    }
}
