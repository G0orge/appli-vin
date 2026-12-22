package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppellationsEuropeTest {
    private val annee = 2026

    private fun lire(vararg lignes: String) = Reconnaissance.identifier(lignes.toList(), annee).appellation

    @Test
    fun `chaque appellation europeenne est retrouvee par son nom`() {
        val ratees = (AppellationsEurope.toutes + AppellationsEtatsUnis.toutes).filter { ap ->
            Reconnaissance.trouverAppellation(Texte.normaliser(ap.nom))?.nom != ap.nom
        }.map { it.libelle }
        assertTrue(ratees.isEmpty(), "Non retrouvées : $ratees")
    }

    @Test
    fun `les appellations francaises ne sont pas prises pour des etrangeres`() {
        val volees = BaseAppellations.toutes.filter { it.pays == "France" && it !in AppellationsEurope.toutes }
            .filter { ap -> Reconnaissance.trouverAppellation(Texte.normaliser(ap.nom))?.pays != "France" }
            .map { it.libelle }
        assertTrue(volees.isEmpty(), "Prises pour des vins étrangers : $volees")
    }

    @Test
    fun `chaque style a son gout et sa place dans les accords`() {
        Styles.tous.forEach { st ->
            assertTrue(st.gout != null, "Goût manquant : ${st.nom}")
            assertTrue(RechercheParPlat.familles.any { st in it.styles }, "Aucun plat pour : ${st.nom}")
        }
    }

    @Test
    fun `etiquettes italiennes`() {
        assertEquals("Barbera d'Asti", lire("Braida", "BARBERA D'ASTI", "Denominazione di Origine Controllata e Garantita", "2021")?.nom)
        val etna = lire("Tenuta delle Terre Nere", "ETNA BIANCO", "DOC", "2022")
        assertEquals("Etna", etna?.nom)
        assertEquals(Couleur.BLANC, etna?.couleur)
        assertEquals(Couleur.ROUGE, lire("Benanti", "ETNA", "Rosso", "2019")?.couleur)
        assertEquals("Chianti Classico Riserva", lire("Castello di Ama", "CHIANTI CLASSICO", "RISERVA", "2018")?.nom)
        assertEquals("Primitivo di Manduria", lire("Masseria Exemple", "PRIMITIVO DI MANDURIA", "2020")?.nom)
    }

    @Test
    fun `etiquettes espagnoles portugaises et allemandes`() {
        val rioja = lire("Bodegas Muga", "RIOJA", "Blanco", "Denominación de Origen Calificada", "2022")
        assertEquals("Rioja", rioja?.nom)
        assertEquals(Couleur.BLANC, rioja?.couleur)
        assertEquals("Manzanilla", lire("La Gitana", "MANZANILLA", "Sanlúcar de Barrameda")?.nom)
        assertEquals("Porto Tawny", lire("Taylor's", "10 YEAR OLD TAWNY", "PORTO")?.nom)
        assertEquals("Porto", lire("Taylor's", "VINTAGE PORT", "2017")?.nom)
        assertEquals("Douro", lire("Quinta do Crasto", "DOURO", "Denominação de Origem Controlada", "2019")?.nom)
        assertEquals("Rheingau", lire("Weingut Robert Weil", "RHEINGAU", "Riesling trocken", "2021")?.nom)
        assertEquals("Wachau", lire("Domäne Wachau", "Grüner Veltliner Federspiel", "WACHAU DAC", "2023")?.nom)
    }

    @Test
    fun `les noms de lieux francais restent francais`() {
        // Porto-Vecchio ne doit pas devenir du Porto, ni Dole (Jura) une Dôle du Valais.
        assertEquals("Vin de Corse Porto-Vecchio", lire("Domaine de Torraccia", "VIN DE CORSE PORTO-VECCHIO", "Rouge", "2021")?.nom)
        assertEquals("Vin de Corse Sartène", lire("Domaine Exemple", "Corse Sartène", "Appellation Vin de Corse Sartène Contrôlée", "Rosé", "2024")?.nom)
        assertEquals("Arbois", lire("Domaine Exemple", "ARBOIS", "Appellation Arbois Contrôlée", "39100 Dole", "2020")?.nom)
    }

    @Test
    fun `etiquettes americaines`() {
        assertEquals("Napa Valley Chardonnay", lire("Chateau Montelena", "NAPA VALLEY", "CHARDONNAY", "2021")?.nom)
        assertEquals("Napa Valley Cabernet Sauvignon", lire("Ridge", "NAPA VALLEY", "CABERNET SAUVIGNON", "2018")?.nom)
        val willamette = lire("Domaine Drouhin", "WILLAMETTE VALLEY", "Pinot Gris", "2022")
        assertEquals("Willamette Valley", willamette?.nom)
        assertEquals(Couleur.BLANC, willamette?.couleur)
        assertEquals("Dundee Hills", lire("Domaine Serene", "DUNDEE HILLS", "Pinot Noir", "2019")?.nom)
        assertEquals("États-Unis", lire("Ridge", "LYTTON SPRINGS", "Dry Creek Valley", "Zinfandel", "2020")?.pays)
    }

    @Test
    fun `fino et tawny sans annee sont prets a boire`() {
        val fino = BaseAppellations.toutes.first { it.nom == "Jerez" }
        assertEquals(StatutGarde.BUVABLE, Garde.conseil(fino, null, annee).statut)
        val tawny = BaseAppellations.toutes.first { it.nom == "Porto Tawny" }
        assertEquals(StatutGarde.BUVABLE, Garde.conseil(tawny, null, annee).statut)
        val barolo = BaseAppellations.toutes.first { it.nom == "Barolo" }
        assertEquals(StatutGarde.INCONNU, Garde.conseil(barolo, null, annee).statut)
    }

    @Test
    fun `quel vin avec une pizza ou des tapas`() {
        val pizza = RechercheParPlat.chercher("pizza", emptyList(), annee)
        assertTrue(pizza.styles.any { it.style == Styles.ROUGE_MEDITERRANEE }, pizza.styles.map { it.style.nom }.toString())
        val tapas = RechercheParPlat.chercher("tapas", emptyList(), annee)
        assertTrue(tapas.styles.any { it.style == Styles.VIN_SOUS_VOILE }, tapas.styles.map { it.style.nom }.toString())
    }
}
