package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReconnaissanceTest {
    private val annee = 2026

    @Test
    fun `les identifiants de la base sont uniques`() {
        val doublons = BaseAppellations.toutes.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue(doublons.isEmpty(), "Doublons : $doublons")
    }

    @Test
    fun `les fenetres de garde sont coherentes`() {
        BaseAppellations.toutes.forEach {
            assertTrue(it.debut <= it.apogeeDebut && it.apogeeDebut <= it.apogeeFin && it.apogeeFin <= it.fin, it.libelle)
        }
    }

    @Test
    fun `etiquette de Pauillac avec mention Grand vin de Bordeaux`() {
        val id = Reconnaissance.identifier(
            listOf("GRAND VIN DE BORDEAUX", "CHÂTEAU LYNCH-BAGES", "2016", "PAUILLAC", "APPELLATION PAUILLAC CONTRÔLÉE",
                "Mis en bouteille au château"),
            annee,
        )
        assertEquals("Pauillac", id.appellation?.nom)
        assertEquals(2016, id.millesime)
        assertEquals("Château Lynch-Bages", id.producteur)
    }

    @Test
    fun `saint emilion grand cru abrege et couleur par defaut`() {
        val id = Reconnaissance.identifier(listOf("Château Figeac", "ST-ÉMILION GRAND CRU", "Millésime 2019"), annee)
        assertEquals("Saint-Émilion Grand Cru", id.appellation?.nom)
        assertEquals(2019, id.millesime)
    }

    @Test
    fun `couleur lue sur l etiquette`() {
        val id = Reconnaissance.identifier(listOf("Domaine Gramenon", "Côtes du Rhône", "blanc", "2023"), annee)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
        val rouge = Reconnaissance.identifier(listOf("Domaine X", "Côtes du Rhône", "2023"), annee)
        assertEquals(Couleur.ROUGE, rouge.appellation?.couleur)
    }

    @Test
    fun `la date de fondation n est pas le millesime`() {
        assertEquals(2020, Reconnaissance.trouverMillesime(listOf("Maison fondée en 1998", "2020"), annee))
        assertNull(Reconnaissance.trouverMillesime(listOf("Depuis 1985", "Brut"), annee))
    }

    @Test
    fun `champagne avec millesime devient millesime`() {
        val id = Reconnaissance.identifier(listOf("CHAMPAGNE", "Pol Roger", "Brut", "2015"), annee)
        assertEquals("Champagne millésimé", id.appellation?.nom)
    }

    @Test
    fun `l appellation la plus precise gagne`() {
        val id = Reconnaissance.identifier(listOf("Domaine Trapet", "GEVREY-CHAMBERTIN", "2018"), annee)
        assertEquals("Gevrey-Chambertin", id.appellation?.nom)
        val bs = Reconnaissance.identifier(listOf("Château Penin", "Bordeaux Supérieur", "2021"), annee)
        assertEquals("Bordeaux Supérieur", bs.appellation?.nom)
    }

    @Test
    fun `texte illisible`() {
        val id = Reconnaissance.identifier(listOf("xx", "Lorem ipsum"), annee)
        assertNull(id.appellation)
        assertNull(id.millesime)
    }
}
