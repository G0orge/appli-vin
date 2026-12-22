package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AlertesTest {
    private fun vin(id: String, des: Int?, avant: Int?, quantite: Int = 1, millesime: Int? = 2015) = BouteilleCave(
        id = id, ajouteeLe = 0, photo = null, producteur = "Vin $id", appellationId = null, millesime = millesime,
        quantite = quantite, boireDes = des, boireAvant = avant,
    )

    @Test
    fun `un vin est signale l'annee ou il entre dans son apogee`() {
        val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" }
        val b = vin("p", null, null, millesime = 2022).copy(appellationId = pauillac.id)
        val debut = b.conseil(2026)!!.apogee!!.first
        assertNull(Alertes.type(b, debut - 1))
        assertEquals(TypeAlerte.APOGEE, Alertes.type(b, debut))
        assertNull(Alertes.type(b, debut + 1))
    }

    @Test
    fun `un vin est a boire des l'annee qui precede sa fin de garde, et reste signale apres`() {
        val b = vin("a", 2018, 2028)
        assertNull(Alertes.type(b, 2026))
        assertEquals(listOf(TypeAlerte.A_BOIRE, TypeAlerte.A_BOIRE, TypeAlerte.A_BOIRE), listOf(2027, 2028, 2029).map { Alertes.type(b, it) })
    }

    @Test
    fun `l'urgence passe avant l'apogee pour un vin de garde courte`() {
        assertEquals(TypeAlerte.A_BOIRE, Alertes.type(vin("r", 2026, 2027), 2026))
    }

    @Test
    fun `ni les vins epuises ni les vins sans date ne sont signales`() {
        assertEquals(emptyList(), Alertes.pour(listOf(vin("e", 2018, 2026, quantite = 0), vin("s", null, null, millesime = null)), 2026))
    }

    @Test
    fun `un vin deja signale ne l'est plus avant l'annee suivante`() {
        val cave = listOf(vin("a", 2018, 2027), vin("b", 2026, 2036), vin("c", 2027, 2040))
        val premieres = Alertes.pour(cave, 2026)
        // b : apogée au quart de sa fenêtre, donc pas encore cette année.
        assertEquals(listOf("a"), premieres.map { it.bouteille.id })
        val vues = Alertes.retenir(emptySet(), premieres, 2026)
        assertEquals(emptyList(), Alertes.nouvelles(cave, 2026, vues))
        assertEquals(listOf("a"), Alertes.nouvelles(cave, 2027, vues).map { it.bouteille.id })
        // Les repères de l'an passé ne s'accumulent pas.
        assertEquals(setOf("2027:A_BOIRE:a"), Alertes.retenir(vues, Alertes.pour(cave, 2027), 2027))
    }

    @Test
    fun `le texte cite les vins et compte les autres`() {
        val cave = (1..6).map { vin("$it", 2018, 2026) } + vin("z", 2026, 2028)
        val alertes = Alertes.pour(cave, 2026)
        assertEquals("6 vins à boire bientôt, 1 vin arrive à son apogée cette année", Alertes.resume(alertes))
        assertEquals(
            "6 vins à boire bientôt : Vin 1 2015, Vin 2 2015, Vin 3 2015, Vin 4 2015 et 2 autres\n" +
                "1 vin arrive à son apogée cette année : Vin z 2015",
            Alertes.detail(alertes),
        )
    }
}
