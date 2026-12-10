package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RechercheParPlatTest {
    private fun ap(nom: String) = BaseAppellations.toutes.first { it.nom == nom }

    @Test
    fun `chaque style a des appellations`() {
        Styles.tous.forEach { st -> assertTrue(BaseAppellations.toutes.any { it.style == st }, st.nom) }
    }

    @Test
    fun `gigot d agneau donne du rouge charpente et propose la cave prete d abord`() {
        val cave = listOf(
            BouteilleCave("jeune", 0, null, "Jeune", ap("Pauillac").id, 2023, 2),
            BouteilleCave("pret", 0, null, "Prêt", ap("Pauillac").id, 2012, 1),
            BouteilleCave("blanc", 0, null, "Blanc", ap("Chablis").id, 2022, 3),
            BouteilleCave("vide", 0, null, "Vide", ap("Gigondas").id, 2015, 0),
        )
        val r = RechercheParPlat.chercher("Gigot d'agneau aux flageolets", cave, 2026)
        assertEquals("Agneau", r.familles.first().nom)
        assertEquals(Styles.ROUGE_BORDEAUX_GARDE, r.styles.first().style)
        assertEquals(listOf("pret", "jeune"), r.dansLaCave.map { it.id })
        assertTrue(r.styles.first().appellations.any { it.nom == "Pauillac" })
    }

    @Test
    fun `pluriels et accents`() {
        assertEquals("Fruits de mer", RechercheParPlat.familles("Huîtres").first().nom)
        assertEquals("Chocolat", RechercheParPlat.familles("fondant au chocolat").last().nom)
        assertEquals(Styles.LIQUOREUX, RechercheParPlat.chercher("Roquefort", emptyList(), 2026).styles.first().style)
    }

    @Test
    fun `repli sur les accords decrits`() {
        val r = RechercheParPlat.chercher("gougères", emptyList(), 2026)
        assertTrue(r.styles.isNotEmpty())
    }

    @Test
    fun `plat inconnu`() {
        val r = RechercheParPlat.chercher("zzzz", emptyList(), 2026)
        assertTrue(r.styles.isEmpty() && r.familles.isEmpty())
    }

    @Test
    fun `chaque style a un gout et la composition s affiche`() {
        Styles.tous.forEach { assertTrue(it.gout != null, it.nom) }
        assertEquals("Pinot noir (100 %)", ap("Volnay").composition)
        assertTrue(ap("Pauillac").composition.startsWith("Cabernet sauvignon 50-75 %"))
    }
}
