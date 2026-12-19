package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DomainesTest {
    private fun b(id: String, p: String, notes: String = "", ajoutee: Long = 0) =
        BouteilleCave(id, ajoutee, null, p, null, 2020, 1, notesDomaine = notes)

    @Test
    fun `reconnait les vins du meme domaine`() {
        assertTrue(Domaines.memeDomaine("Domaine Gayda", "Gayda Chemin de Moscou"))
        assertTrue(Domaines.memeDomaine("Château Latour", "Les Forts de Latour"))
        assertTrue(Domaines.memeDomaine("Chateau Lynch-Bages", "Château Lynch Bagès"))
        assertTrue(Domaines.memeDomaine("Domaine de la Janasse", "Janasse Vieilles Vignes"))
        assertFalse(Domaines.memeDomaine("Château Margaux", "Château Palmer"))
        assertFalse(Domaines.memeDomaine("Château Pichon Baron", "Château Pichon Comtesse"))
        assertFalse(Domaines.memeDomaine("Domaine", "Domaine"))
        assertFalse(Domaines.memeDomaine("Mas", "Mas Jullien"))
        assertFalse(Domaines.memeDomaine("", "Gayda"))
    }

    @Test
    fun `reprend et recopie les infos du domaine`() {
        val a = b("a", "Domaine Gayda", "Vignoble près de Limoux, en altitude", ajoutee = 1)
        val c = b("c", "Gayda Chemin de Moscou")
        val d = b("d", "Château Palmer", "Margaux, 3e cru")
        val e = b("e", "Gayda Flying Solo", "Court")
        val cave = listOf(a, c, d, e)

        assertEquals(a, Domaines.infosConnues(cave, c))
        assertEquals(null, Domaines.infosConnues(cave, b("x", "Château Margaux")))
        assertEquals(listOf("a", "e"), Domaines.autresVins(cave, c).map { it.id })

        assertEquals(listOf("c", "e"), Domaines.aRecopier(cave, a).map { it.id })
        assertEquals(emptyList(), Domaines.aRecopier(cave, c))

        val apres = Domaines.recopier(cave, a, setOf("c"))
        assertEquals(a.notesDomaine, apres.first { it.id == "c" }.notesDomaine)
        assertEquals("Court", apres.first { it.id == "e" }.notesDomaine)
        assertEquals(d, apres.first { it.id == "d" })
    }
}
