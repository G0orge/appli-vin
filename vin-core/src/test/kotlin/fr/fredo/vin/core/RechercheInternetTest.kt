package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RechercheInternetTest {
    @Test
    fun encodageAccentsEtEspaces() {
        assertEquals("Ch%C3%A2teau%20Gayda%202022", RechercheInternet.encoder("Château Gayda 2022"))
    }

    @Test
    fun texteBouteilleSansDoublon() {
        assertEquals("Château Pauillac 2015",
            RechercheInternet.texteBouteille("Château Pauillac", "Pauillac", "2015"))
        assertEquals("Gayda Pays d'Oc", RechercheInternet.texteBouteille(" Gayda ", "Pays d'Oc", ""))
    }

    @Test
    fun rechercheLibre() {
        assertNull(RechercheInternet.libre("  "))
        assertTrue(RechercheInternet.libre("Côte-Rôtie")!!.url.endsWith("%20vin"))
        assertTrue(!RechercheInternet.libre("vin jaune")!!.url.endsWith("%20vin"))
    }

    @Test
    fun sixRaccourcis() {
        val liens = RechercheInternet.pourBouteille("Gayda 2022")
        assertEquals(listOf("Google", "Vivino", "Wine-Searcher", "Cote iDealwine", "Prix en boutique", "RVF"), liens.map { it.libelle })
        assertTrue(liens[2].url.endsWith("Gayda+2022"))
    }
}
