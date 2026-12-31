package fr.fredo.vin.core

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** La Côte chalonnaise (n° 704). */
class DegustationsRvf704Test {
    private val base = """
        Domaine A. et P. de Villaine		B	Bouzéron	Aligoté	12,5
        Domaine A. et P. de Villaine	La Digoine Bourgogne Côte Chalonnaise	R	Bourgogne	Pinot noir	12,5
        Domaine A. et P. de Villaine	La Fortune Bourgogne Côte Chalonnaise	R	Bourgogne	Pinot noir	12,5
        Domaine A. et P. de Villaine	Les Montots	R	Mercurey	Pinot noir	12,5
        Domaine A. et P. de Villaine	Les Saint Jacques	B	Rully	Chardonnay	12,5
        Domaine A. et P. de Villaine	1er Cru Les Margotés	B	Rully	Chardonnay	13
        Domaine Armand Rousseau		R	Chambertin	Pinot noir	13
        Domaine Armand Rousseau		R	Chambertin-Clos de Bèze	Pinot noir	13,5
        Domaine Armand Rousseau		R	Charmes-Chambertin	Pinot noir	13,5
        Domaine Armand Rousseau		R	Clos de la Roche	Pinot noir	13
        Domaine Armand Rousseau		R	Gevrey-Chambertin	Pinot noir	13,5
        Domaine Armand Rousseau	Grand Cru Clos des Ruchottes	R	Ruchottes-Chambertin	Pinot noir	13
        Domaine Armand Rousseau	Mazy-Chambertin Grand Cru	R	Mazis-Chambertin	Pinot noir	13
        Domaine Armand Rousseau	1er Cru 'Clos St Jacques	R	Gevrey-Chambertin	Pinot noir	13
        Domaine Armand Rousseau	1er Cru Lavaux St. Jacques	R	Gevrey-Chambertin	Pinot noir	13
        Domaine Armand Rousseau	1er Cru Les Cazetiers	R	Gevrey-Chambertin	Pinot noir	13,5
        Domaine Belleville		B	Rully	Chardonnay	13,5
        Domaine Belleville	Close de La Commaraine Monopole	R	Pommard 1er Cru 'Clos de la Commaraine'	Pinot noir	13
        Domaine Belleville	Les Boudrières	B	Puligny-Montrachet	Chardonnay	13
        Domaine du Cellier aux Moines		B	Puligny-Montrachet	Chardonnay	13
        Domaine du Cellier aux Moines	Premier Cru Clos du 'Cellier aux Moines	R	Givry	Pinot noir	13
        Domaine du Cellier aux Moines	Premier Cru "Les Combes"	B	Montagny	Chardonnay	13,2
        Domaine François Raquillet	Pinot Noir	R	Bourgogne	Pinot noir	13
        Domaine François Raquillet	1er Cru 'Les Veleys' Blanc	B	Mercurey	Chardonnay	13
        Domaine François Raquillet	1er Cru 'Les Veleys' Rouge	R	Mercurey	Pinot noir	13
        Domaine François Raquillet	Vieilles Vignes Mercurey Rouge	R	Mercurey	Pinot noir	13
        Domaine Jacqueson		B	Rully	Chardonnay	13
        Domaine Jacqueson		R	Rully	Pinot noir	13
        Domaine Jacqueson	Cuvée Sélection Bourgogne Blanc	B	Bourgogne	Chardonnay	12,5
        Domaine Jacqueson	1er Cru 'La Pucelle	B	Rully	Chardonnay	13
        Domaine Jacqueson	1er Cru 'Raclots	B	Rully	Chardonnay	13
        Domaine Ragot		R	Givry	Pinot noir	13
        Domaine Ragot	Champ Pourot	B	Givry	Chardonnay	13
        Domaine Ragot	Clos Jus Givry 1er Cru	R	Givry	Pinot noir	13
        Domaine Ragot	Crausot Givry 1er Cru	B	Givry	Chardonnay	13
        Domaine Ragot	La Grande Berge Givry 1er Cru	R	Givry	Pinot noir	13
        Lorenzon	Pièce 13	R	Mercurey	Pinot noir	14,3
        Lorenzon	Piece 15 Blanc	B	Mercurey	Chardonnay	13
        Lorenzon	1er Cru 'Champs Martin' Blanc	B	Mercurey	Chardonnay	13
        Lorenzon	1er Cru 'Champs Martin' Rouge	R	Mercurey	Pinot noir	12,5
        Lorenzon	1er Cru 'Clos des Barraults	B	Mercurey	Chardonnay	13
        Lorenzon	1er Cru 'Les Truffières	B	Montagny	Chardonnay	13
    """.trimIndent()
    private val vins = DegustationsRvf.toutes.filter { it.source == DegustationsRvf.N704 }

    @BeforeTest fun charger() = VinsConnus.charger(base)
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
    fun `un vin sur quatre est reconnu sur son etiquette`() {
        // Tous le sont dans FichierVinsConnusTest ; ici un échantillon, car la version web limite chaque test à deux secondes.
        val rates = vins.filterIndexed { i, _ -> i % 4 == 0 }.mapNotNull { d ->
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
