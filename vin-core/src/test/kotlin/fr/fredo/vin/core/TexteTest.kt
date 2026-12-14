package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TexteTest {
    @Test
    fun `œ s'écrit OE comme au clavier`() {
        assertEquals(Texte.normaliser("boeuf"), Texte.normaliser("bœuf"))
        assertEquals("CHATEAU TERTRE ROTEBOEUF", Texte.normaliser("Château Tertre Rôtebœuf"))
    }

    @Test
    fun `boeuf tape sans œ trouve les accords au bœuf`() {
        val r = RechercheParPlat.chercher("côte de boeuf", emptyList(), 2026)
        assertTrue(r.styles.isNotEmpty())
    }
}
