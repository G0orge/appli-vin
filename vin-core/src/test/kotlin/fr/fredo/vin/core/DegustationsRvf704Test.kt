package fr.fredo.vin.core

import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** La Côte chalonnaise (n° 704). */
class DegustationsRvf704Test {
    private val base = listOf("donnees/vins-connus.tsv", "vin-core/donnees/vins-connus.tsv")
        .map(::File).first { it.exists() }
    private val vins = DegustationsRvf.toutes.filter { it.source == DegustationsRvf.N704 }

    @BeforeTest fun charger() = VinsConnus.charger(base.readText())
    @AfterTest fun decharger() = VinsConnus.charger("")

    private fun bouteille(producteur: String, appellation: String, couleur: Couleur, millesime: Int? = 2024) =
        BouteilleCave("x", 0, null, producteur, BaseAppellations.toutes.first { it.nom == appellation && it.couleur == couleur }.id, millesime, 1)
    private fun lue(vararg l: String): BouteilleCave {
        val id = Reconnaissance.identifier(l.toList(), 2026)
        return BouteilleCave("x", 0, null, id.nomAvecCuvee(), id.appellation?.id, id.millesime, 1, texteLu = id.texteLu)
    }
    private fun garde(b: BouteilleCave) = DegustationsRvf.conseils(b)?.garde.orEmpty()

    @Test
    fun `chaque vin se retrouve lui-meme, dans sa couleur`() {
        assertEquals(vins.size, vins.map { listOf(it.domaine, it.cuvee, it.couleur, it.appellation) }.toSet().size)
        vins.forEach { d ->
            val nom = d.domaine + if (d.cuvee.isEmpty()) "" else " – ${d.cuvee}"
            assertEquals(listOf(d), DegustationsRvf.pour(bouteille(nom, d.appellation, d.couleur)), nom)
        }
    }

    @Test
    fun `chaque vin est reconnu sur son etiquette`() {
        val rates = vins.mapNotNull { d ->
            val lignes = listOf(d.domaine.uppercase(), d.appellation.uppercase(), d.cuvee.uppercase(), if (d.couleur == Couleur.ROUGE) "VIN ROUGE" else "VIN BLANC", "${d.millesimes[0]}").filter { it.isNotEmpty() }
            val b = lue(*lignes.toTypedArray())
            if (b.appellation?.nom == d.appellation && b.couleur == d.couleur && DegustationsRvf.pour(b) == listOf(d)) null
            else "$lignes -> ${b.producteur} / ${b.appellation?.nom} ${b.couleur} / ${DegustationsRvf.pour(b).map { it.vin }}"
        }
        assertEquals("", rates.joinToString("\n"))
    }

    @Test
    fun `les climats s'ecrivent de plusieurs facons`() {
        listOf("Les Velley", "Les Velleys", "Les Veleys", "Les Vellées").forEach {
            assertTrue("mérite de vieillir" in garde(bouteille("Domaine Ninot – $it", "Mercurey", Couleur.ROUGE)), it)
        }
        assertTrue("belle évolution" in garde(bouteille("Domaine David Lefort – 1er Cru Champs Martins", "Mercurey", Couleur.ROUGE)))
    }

    @Test
    fun `la garde ne vaut que pour le millesime et la couleur goutes`() {
        assertTrue("2036" in garde(bouteille("Domaine A. et P. de Villaine", "Bouzeron", Couleur.BLANC)))
        assertTrue(bouteille("Domaine de Villaine", "Bouzeron", Couleur.BLANC).conseil(2026)!!.boireAvant!! >= 2036)
        assertTrue(bouteille("Domaine Inconnu", "Bouzeron", Couleur.BLANC).conseil(2026)!!.boireAvant!! < 2032)
        assertNull(DegustationsRvf.conseils(bouteille("Domaine A. et P. de Villaine", "Bouzeron", Couleur.BLANC, 2018)))
        assertTrue("2028" in garde(bouteille("Domaine Ninot – Chaponnière", "Rully", Couleur.ROUGE)))
        assertTrue("2028" !in garde(bouteille("Domaine Ninot – Chaponnière", "Rully", Couleur.BLANC)))
    }

    @Test
    fun `Saint-Jacques est un domaine et un climat`() {
        val folie = DegustationsRvf.pour(bouteille("Domaine de la Folie – Clos Saint-Jacques", "Rully", Couleur.BLANC))
        assertEquals(listOf("Domaine de la Folie"), folie.map { it.domaine })
        val gevrey = lue("GEVREY-CHAMBERTIN 1ER CRU", "CLOS SAINT-JACQUES", "DOMAINE ARMAND ROUSSEAU", "2019")
        assertEquals("Gevrey-Chambertin", gevrey.appellation?.nom)
        assertTrue("Rousseau" in gevrey.producteur, gevrey.producteur)
        assertNull(DegustationsRvf.conseils(gevrey))
    }

    @Test
    fun `un climat ne designe pas le domaine et un domaine n'impose pas son appellation`() {
        assertTrue("Lumpp" !in lue("GIVRY", "TEPPES DES CHENEVES", "2022").producteur)
        listOf("DOMAINE NINOT", "DOMAINE BELLEVILLE", "LA GRANGE AUX SOURCES").forEach { assertNull(lue(it, "2024").appellation, it) }
        assertNotEquals("Bouzeron", lue("DOMAINE DE VILLAINE", "RULLY", "2024").appellation?.nom)
    }

    @Test
    fun `Bourgogne Cote chalonnaise est une appellation, plus large qu'un village`() {
        assertEquals("Bourgogne Côte Chalonnaise", lue("BOURGOGNE CÔTE CHALONNAISE", "DOMAINE X", "2024").appellation?.nom)
        assertEquals("Rully", lue("RULLY", "GRAND VIN DE BOURGOGNE COTE CHALONNAISE", "2024").appellation?.nom)
        assertEquals(1, DegustationsRvf.pour(bouteille("Aline Beauné", "Bourgogne Aligoté", Couleur.BLANC)).size)
        assertTrue("366 hectares" in CoteChalonnaise.presentation(bouteille("X", "Rully", Couleur.ROUGE))!!)
        assertNull(CoteChalonnaise.presentation(bouteille("X", "Meursault", Couleur.BLANC)))
    }
}
