package fr.fredo.vin.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Alsaces de plusieurs cépages, grands bordeaux 2018, 2019 et 2023, prix de sortie en primeur. */
class DegustationsRvf703Test {
    private val extrait = """
        Domaine Ostertag	Fronholz Riesling	B	Alsace	Riesling	13
        Château Canon		R	Saint-Émilion Grand Cru	Merlot, Cabernet franc	14
        Château Grand Corbin		R	Saint-Émilion Grand Cru	Merlot	13,8
    """.trimIndent()

    @AfterTest fun decharger() = VinsConnus.charger("")

    private fun bouteille(producteur: String, appellation: String, couleur: Couleur, millesime: Int? = null, texteLu: String = "", secondVin: Boolean = false) =
        BouteilleCave("x", 0, null, producteur,
            BaseAppellations.toutes.first { it.nom == appellation && it.couleur == couleur }.id, millesime, 1, texteLu = texteLu, secondVin = secondVin)
    private fun rouge(producteur: String, appellation: String, millesime: Int?, texteLu: String = "") =
        bouteille(producteur, appellation, Couleur.ROUGE, millesime, texteLu)
    private fun lue(vararg l: String): BouteilleCave {
        val id = Reconnaissance.identifier(l.toList(), 2026)
        return BouteilleCave("x", 0, null, id.nomAvecCuvee(), id.appellation?.id, id.millesime, 1, texteLu = id.texteLu)
    }
    private fun garde(b: BouteilleCave) = DegustationsRvf.conseils(b)?.garde.orEmpty()

    // ------------------------------------------------ Alsace

    // En deux moitiés : la version web limite chaque test à deux secondes.
    @Test fun `chaque assemblage d'Alsace est reconnu sur son etiquette, premiere moitie`() = assemblagesReconnus(0)
    @Test fun `chaque assemblage d'Alsace est reconnu sur son etiquette, seconde moitie`() = assemblagesReconnus(1)

    private fun assemblagesReconnus(moitie: Int) {
        VinsConnus.charger(extrait)
        val n703 = DegustationsRvf.toutes.filter { it.source == DegustationsRvf.N703 }
        assertEquals(71, n703.size)
        n703.filterIndexed { i, _ -> i % 2 == moitie }.forEach { d ->
            val ap = if (d.appellation == "Alsace Grand Cru") listOf("ALSACE GRAND CRU", d.cru.uppercase()) else listOf(d.appellation.uppercase())
            val lignes = listOf(d.domaine.uppercase(), d.cuvee.uppercase()) + ap + (d.millesimes.firstOrNull() ?: 2022).toString()
            val b = lue(*lignes.filter { it.isNotBlank() }.toTypedArray())
            assertEquals(d.appellation, b.appellation?.nom, "$lignes")
            assertEquals(listOf(d), DegustationsRvf.pour(b), "$lignes : ${b.producteur}")
            assertTrue(Domaines.memeDomaine(d.domaine, b.producteur), "$lignes : ${b.producteur}")
        }
    }

    @Test
    fun `un alsace de cepage n'est pas pris pour l'assemblage du domaine`() {
        VinsConnus.charger(extrait)
        assertEquals("Riesling d'Alsace", lue("MARCEL DEISS", "RIESLING", "ALSACE", "2020").appellation?.nom)
        assertEquals("Pinot Gris d'Alsace", lue("DOMAINE OSTERTAG", "PINOT GRIS", "ALSACE", "2022").appellation?.nom)
        assertNull(DegustationsRvf.conseils(lue("DOMAINE OSTERTAG", "PINOT GRIS", "ALSACE", "2022")))
        assertEquals(null, lue("DOMAINE TRAPET", "2019").appellation?.nom)
    }

    @Test
    fun `le style de la cuvee change les accords et la garde`() {
        val orange = bouteille("Domaine Trapet – Ambre", "Alsace", Couleur.BLANC, 2023)
        assertEquals(Styles.BLANC_MACERATION, orange.style)
        val simple = bouteille("Domaine Inconnu", "Alsace", Couleur.BLANC, 2023)
        assertEquals(simple.appellation?.style, simple.style)
        val rotenberg = bouteille("Marcel Deiss – Rotenberg", "Alsace", Couleur.BLANC, 2023)
        assertTrue(rotenberg.conseil(2026)!!.boireAvant!! > simple.conseil(2026)!!.boireAvant!!)
    }

    // ------------------------------------------------ Grands bordeaux

    @Test
    fun `chaque grand bordeaux se retrouve lui-meme`() {
        assertEquals(GrandsBordeaux.avis.size, GrandsBordeaux.avis.map { it.cru to it.millesime }.toSet().size)
        GrandsBordeaux.avis.forEach { a ->
            val nom = a.cru.chateau + if (a.cru.cuvee.isEmpty()) "" else " – ${a.cru.cuvee}"
            val b = bouteille(nom, a.cru.appellation, a.cru.couleur, a.millesime)
            assertEquals(a.cru, GrandsBordeaux.trouver(GrandsBordeaux.avis.filter { it.millesime == a.millesime }.map { it.cru }, b), nom)
            assertEquals(a.source, DegustationsRvf.conseils(b)?.source, nom)
        }
    }

    @Test
    fun `chaque avis reste sur son millesime et garde la date de la revue`() {
        val soutard = DegustationsRvf.conseils(rouge("Château Soutard", "Saint-Émilion Grand Cru", 2018))!!
        assertEquals(DegustationsRvf.N653, soutard.source)
        assertTrue("2021" in soutard.garde!!)
        assertEquals(DegustationsRvf.N703, DegustationsRvf.conseils(rouge("Château Soutard", "Saint-Émilion Grand Cru", 2023))!!.source)
        assertNull(DegustationsRvf.conseils(rouge("Château Soutard", "Saint-Émilion Grand Cru", 2020)))
        assertNull(DegustationsRvf.conseils(rouge("Château Soutard", "Saint-Émilion Grand Cru", null)))
        assertEquals("Ce millésime", DegustationsRvf.conseils(rouge("Château Lynch-Bages", "Pauillac", 2023))?.sujet)
        assertEquals("Cette cuvée", DegustationsRvf.conseils(rouge("Château Batailley", "Pauillac", 2023))?.sujet)
        assertTrue("2036" in garde(rouge("Château La Mission Haut-Brion", "Pessac-Léognan", 2018)))
    }

    @Test
    fun `la couleur compte a Pessac-Leognan`() {
        assertTrue("sauvignon" in garde(bouteille("Château Haut-Brion", "Pessac-Léognan", Couleur.BLANC, 2019)))
        assertTrue("attendre" in garde(rouge("Château Haut-Brion", "Pessac-Léognan", 2018)))
        // En 2018, seuls les rouges ont été goûtés dans ce numéro ; le blanc garde les conseils du n° 705.
        assertEquals(DegustationsRvf.N705, DegustationsRvf.conseils(bouteille("Château Haut-Brion", "Pessac-Léognan", Couleur.BLANC, 2017))?.source)
        assertNull(DegustationsRvf.conseils(bouteille("Château Olivier", "Pessac-Léognan", Couleur.BLANC, 2018)))
    }

    @Test
    fun `les homonymes et les noms qui s'emboitent ne se melangent pas`() {
        assertTrue("merlot" in garde(rouge("Château Coutet – Cuvée Demoiselle", "Saint-Émilion Grand Cru", 2018)).lowercase())
        assertNull(DegustationsRvf.conseils(rouge("Château Coutet", "Saint-Émilion Grand Cru", 2018)))
        assertTrue("sauternes" in garde(bouteille("Château Coutet", "Barsac", Couleur.LIQUOREUX, 2018)))
        assertTrue("avenir" in garde(rouge("Château Saint-Pierre", "Pomerol", 2019)))
        assertTrue("médocs" in garde(rouge("Château Saint-Pierre", "Saint-Julien", 2023)))
        assertNull(DegustationsRvf.conseils(rouge("Château Pavie Decesse", "Saint-Émilion Grand Cru", 2018)))
        // Barsac vendu sous le nom de Sauternes, orthographe collée, nom complet de l'étiquette.
        assertNotNull(DegustationsRvf.conseils(bouteille("Château Climens", "Sauternes", Couleur.LIQUOREUX, 2023)))
        assertNotNull(DegustationsRvf.conseils(rouge("Château Trottevieille", "Saint-Émilion Grand Cru", 2019)))
        assertNotNull(DegustationsRvf.conseils(rouge("Château Pichon-Longueville Baron", "Pauillac", 2023)))
    }

    @Test
    fun `un second vin n'herite pas du grand vin`() {
        assertFalse("médocs" in garde(rouge("Château Palmer – Alter Ego", "Margaux", 2019)))
        assertTrue("potentiel" in garde(rouge("Château Palmer", "Margaux", 2019)))
        assertNull(DegustationsRvf.conseils(rouge("Alter Ego de Palmer", "Margaux", 2018)))
        assertNull(DegustationsRvf.conseils(rouge("Château Giscours – La Sirène", "Margaux", 2019)))
        assertNull(DegustationsRvf.conseils(bouteille("Château Lascombes", "Margaux", Couleur.ROUGE, 2018, secondVin = true)))
    }

    // ------------------------------------------------ Prix de sortie en primeur

    @Test
    fun `le tableau des prix se tient`() {
        assertEquals(73, PrixPrimeurs.lignes.size)
        // Moyennes imprimées au bas du tableau ; 2019 n'y est pas : huit prix sont illisibles sur la page.
        val moyennes = mapOf(0 to 14752, 2 to 14411, 3 to 14254, 4 to 17686, 5 to 12839, 6 to 9990, 7 to 11046)
        moyennes.forEach { (rang, attendue) ->
            val centimes = PrixPrimeurs.lignes.mapNotNull { l ->
                l.prix[rang].ifEmpty { null }?.split(',')?.let { it[0].toInt() * 100 + (it.getOrNull(1)?.toInt() ?: 0) }
            }
            val moyenne = (centimes.sum().toDouble() / centimes.size).let { Math.round(it).toInt() }
            assertTrue(moyenne in attendue - 1..attendue + 1, "${2018 + rang} : $moyenne")
        }
        assertEquals(8, PrixPrimeurs.lignes.count { it.prix[1].isEmpty() })
        PrixPrimeurs.lignes.forEach { l ->
            val nom = l.cru.chateau + if (l.cru.cuvee.isEmpty()) "" else " – ${l.cru.cuvee}"
            assertEquals(l.prix[4], PrixPrimeurs.prix(bouteille(nom, l.cru.appellation, l.cru.couleur, 2022)), nom)
        }
    }

    @Test
    fun `le prix de sortie ne s'affiche que pour le bon vin et le bon millesime`() {
        assertEquals("100,80", PrixPrimeurs.prix(rouge("Château Lynch-Bages", "Pauillac", 2023)))
        assertTrue("Ce n'est pas sa valeur actuelle" in PrixPrimeurs.phrase(rouge("Château Lynch-Bages", "Pauillac", 2023))!!)
        assertNull(PrixPrimeurs.prix(rouge("Château Lynch-Bages", "Pauillac", 2016)))
        assertNull(PrixPrimeurs.prix(rouge("Château Lynch-Bages", "Pauillac", null)))
        assertNull(PrixPrimeurs.prix(rouge("Château Lynch-Bages – Echo de Lynch-Bages", "Pauillac", 2023)))
        assertNull(PrixPrimeurs.prix(rouge("Château Figeac", "Saint-Émilion Grand Cru", 2019)), "illisible sur la page")
        assertNull(PrixPrimeurs.prix(rouge("Château Petit-Village", "Pomerol", 2024)), "non sorti")
        assertEquals("47,40", PrixPrimeurs.prix(rouge("Clos du Marquis", "Saint-Julien", 2025)))
        assertEquals("168", PrixPrimeurs.prix(rouge("Pavillon Rouge du Château Margaux", "Margaux", 2023)))
        assertEquals("504", PrixPrimeurs.prix(rouge("Château Margaux", "Margaux", 2023)))
        assertEquals("37,20", PrixPrimeurs.prix(rouge("Les Pagodes de Cos", "Saint-Estèphe", 2025)))
        assertNull(PrixPrimeurs.prix(rouge("Château Saint-Pierre", "Pomerol", 2023)))
        assertEquals("151,20", PrixPrimeurs.prix(bouteille("Château Smith Haut-Lafitte", "Pessac-Léognan", Couleur.BLANC, 2023)))
    }

    @Test
    fun `un nom lu en entier l'emporte sur un nom plus connu`() {
        VinsConnus.charger(extrait)
        assertEquals("Château Grand Corbin", Reconnaissance.identifier(listOf("CHÂTEAU GRAND CORBIN", "SAINT-ÉMILION GRAND CRU", "2018"), 2026).producteur)
    }
}
