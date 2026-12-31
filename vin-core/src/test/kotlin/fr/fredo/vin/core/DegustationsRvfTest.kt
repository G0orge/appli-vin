package fr.fredo.vin.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DegustationsRvfTest {
    private val annee = 2026
    private val extrait = """
        Cazes	Cuvée Aimé	L	Rivesaltes	Grenache blanc	15
        Château Talbot		R	Saint-Julien	Cabernet sauvignon, Merlot	13,5
        Château Talbot	Caillou Blanc	B	Bordeaux	Sauvignon blanc, Sémillon, Muscadelle	13,7
    """.trimIndent()

    @AfterTest fun decharger() = VinsConnus.charger("")

    private fun lu(vararg l: String) = Reconnaissance.identifier(l.toList(), annee)
    private fun bouteille(producteur: String, appellation: String, couleur: Couleur, millesime: Int? = null) = BouteilleCave("x", 0, null, producteur,
        BaseAppellations.toutes.first { it.nom == appellation && it.couleur == couleur }.id, millesime, 1)

    @Test
    fun `chaque cuvee a une fiche dans sa couleur`() {
        assertTrue(DegustationsRvf.toutes.size > 90)
        DegustationsRvf.toutes.forEach { d ->
            assertEquals(d.appellation, VinsConnus.appellationDe(d.vin)?.nom, d.vin.toString())
            // Un conseil lié à une année porte sur un millésime goûté.
            d.accords.forEach { (a, plat) -> assertTrue(a == null || a in d.millesimes, "${d.vin} : $a $plat") }
        }
    }

    @Test
    fun `le type du vin doux est lu loin du nom`() {
        assertEquals("Rivesaltes ambré", lu("DOMAINE CAZES", "RIVESALTES", "Appellation d'origine protégée", "AMBRÉ", "1990").appellation?.nom)
        assertEquals("Maury tuilé", lu("MAS AMIEL", "MAURY", "Vin doux naturel", "TUILÉ", "1988").appellation?.nom)
        assertEquals("Maury grenat", lu("CLOS DES VINS D'AMOUR", "MAURY GRENAT", "ALCÔVE", "2014").appellation?.nom)
        assertEquals("Banyuls rimage", lu("DOMAINE DU MAS BLANC", "BANYULS", "RIMAGE", "2019").appellation?.nom)
        val doux = lu("MAS AMIEL", "MAURY", "Vin doux naturel", "2015")
        assertEquals(Couleur.LIQUOREUX, doux.appellation?.couleur)
        assertEquals(false, doux.couleurSupposee)
        assertEquals("Rancio sec", lu("DOMAINE VAQUER", "CÔTES CATALANES", "RANCIO").appellation?.nom)
    }

    @Test
    fun `les autres vins ne changent pas de fiche`() {
        assertEquals(Couleur.ROUGE, lu("MAS AMIEL", "MAURY SEC", "2020").appellation?.couleur)
        assertEquals("Muscat de Rivesaltes", lu("DOMAINE CAZES", "MUSCAT DE RIVESALTES", "Vin doux naturel", "2007").appellation?.nom)
        assertEquals("Médoc", lu("CHÂTEAU POTENSAC", "MÉDOC", "2016").appellation?.nom)
        VinsConnus.charger(extrait)
        assertEquals("L'Étoile", lu("DOMAINE DE MONTBOURGEAU", "L'ÉTOILE", "2018").appellation?.nom)
        assertEquals("Domaine de Montbourgeau", lu("DOMAINE DE MONTBOURGEAU", "L'ÉTOILE", "2018").producteur.replace(" De ", " de "))
    }

    @Test
    fun `le blanc de Margaux n'est pas un margaux`() {
        val id = lu("PAVILLON BLANC DU CHÂTEAU MARGAUX", "BORDEAUX", "2017")
        assertEquals("Bordeaux", id.appellation?.nom)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
        assertEquals("Margaux", lu("PAVILLON ROUGE DU CHÂTEAU MARGAUX", "MARGAUX", "2017").appellation?.nom)
        assertEquals("Margaux", lu("CHÂTEAU MARGAUX", "MARGAUX", "2010").appellation?.nom)
    }

    @Test
    fun `medoc blanc a partir de 2025`() {
        assertEquals("Médoc blanc", lu("CHÂTEAU LA LAGUNE", "MÉDOC", "BLANC", "2025").appellation?.nom)
        // Avant, un médoc est rouge, même si « blanc » figure ailleurs sur l'étiquette.
        assertEquals("Médoc", lu("CHÂTEAU POTENSAC", "MÉDOC", "2019", "Famille Blanc").appellation?.nom)
        assertEquals("Cave L'Étoile", lu("CAVE L'ÉTOILE", "BANYULS GRAND CRU", "CUVÉE DU CENTENAIRE", "2000").producteur)
    }

    @Test
    fun `un vieux vin doux n'est pas passe`() {
        fun statut(ap: String, m: Int?) = bouteille("X", ap, Couleur.LIQUOREUX, m).conseil(annee)?.statut
        assertEquals(StatutGarde.APOGEE, statut("Rivesaltes ambré", 1976))
        assertEquals(StatutGarde.APOGEE, statut("Maury tuilé", 1988))
        assertEquals(StatutGarde.BUVABLE, statut("Rivesaltes ambré", null))
    }

    @Test
    fun `la cuvee connue est precisee et garde son degre`() {
        VinsConnus.charger(extrait)
        val caillou = VinsConnus.vins.single { it.cuvee == "Caillou Blanc" }
        assertEquals("Sauvignon blanc, Sémillon", VinsConnus.cepagesPourFiche(caillou, VinsConnus.appellationDe(caillou)))
        assertEquals("13,7", caillou.degre)
        val id = lu("CHÂTEAU SUDUIRAUT", "PUR SÉMILLON", "BORDEAUX", "Blanc sec", "2020")
        assertEquals("Pur Sémillon", id.vin?.cuvee)
        assertEquals("Sémillon", id.cepagesReconnus())
    }

    @Test
    fun `accords de la cuvee, le millesime de la bouteille d'abord`() {
        val c = assertNotNull(DegustationsRvf.conseils(bouteille("Domaine Cazes", "Rivesaltes ambré", Couleur.LIQUOREUX, 1990)))
        assertEquals(listOf("Porc aux épices (pour le 1990)", "Salade d'oranges à la cannelle (pour le 2017)"), c.accords)
        // La cuvée nommée l'emporte sur le vin de base du domaine.
        assertEquals(listOf("Foie gras (pour le 1980)"),
            DegustationsRvf.conseils(bouteille("Cazes – Cuvée Aimé Cazes", "Rivesaltes ambré", Couleur.LIQUOREUX, 1980))?.accords)
        // Fiche enregistrée avant l'ajout des types : on dit de quel vin il s'agit.
        assertTrue(DegustationsRvf.conseils(bouteille("Domaine Cazes", "Rivesaltes", Couleur.LIQUOREUX))!!.accords
            .any { it.startsWith("Rivesaltes tuilé : ") })
    }

    @Test
    fun `rien pour un autre vin du domaine ou une cuvee inconnue`() {
        assertNull(DegustationsRvf.conseils(bouteille("Château Talbot", "Saint-Julien", Couleur.ROUGE, 2015)))
        assertNull(DegustationsRvf.conseils(bouteille("Château Climens", "Bordeaux", Couleur.BLANC, 2023)))
        assertNull(DegustationsRvf.conseils(bouteille("Domaine Gauby", "Rivesaltes ambré", Couleur.LIQUOREUX)))
    }
}
