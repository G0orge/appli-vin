package fr.fredo.vin.core

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DegustationsRvf706Test {
    private val annee = 2026
    private val extrait = """
        Domaine Weinbach	Clos des Capucins Gewürztraminer Alsace Grand Cru Furstentum	B	Alsace Grand Cru	Gewürztraminer	13,5
        André Brunel	Les Cailloux Châteauneuf-du-Pape Blanc	B	Châteauneuf-du-Pape	Clairette, Roussanne, Grenache blanc	13,5
        Château Sixtine	Cuvée du Vatican	R	Châteauneuf-du-Pape	Grenache, Mourvèdre, Syrah	14,5
    """.trimIndent()

    @AfterTest fun decharger() = VinsConnus.charger("")

    private fun lu(vararg l: String) = Reconnaissance.identifier(l.toList(), annee)
    private fun bouteille(producteur: String, appellation: String, couleur: Couleur, millesime: Int? = null, texteLu: String = "") =
        BouteilleCave("x", 0, null, producteur,
            BaseAppellations.toutes.first { it.nom == appellation && it.couleur == couleur }.id, millesime, 1, texteLu = texteLu)
    private fun riesling(producteur: String, millesime: Int? = null, texteLu: String = "") =
        bouteille(producteur, "Alsace Grand Cru Riesling", Couleur.BLANC, millesime, texteLu)
    private fun rouge(producteur: String, millesime: Int? = null) = bouteille(producteur, "Châteauneuf-du-Pape", Couleur.ROUGE, millesime)
    private fun blanc(producteur: String, millesime: Int? = null) = bouteille(producteur, "Châteauneuf-du-Pape", Couleur.BLANC, millesime)
    private fun garde(b: BouteilleCave) = DegustationsRvf.conseils(b)?.garde

    @Test
    fun `les donnees se tiennent`() {
        assertEquals(51, GrandsCrusAlsace.tous.size)
        assertEquals(51, GrandsCrusAlsace.tous.map { it.nom }.toSet().size)
        val n706 = DegustationsRvf.toutes.filter { it.source == DegustationsRvf.N706 }
        n706.forEach { d ->
            assertTrue(d.cru.isEmpty() || GrandsCrusAlsace.tous.any { it.nom == d.cru && it.sol.isNotEmpty() }, d.cru)
            assertTrue(d.gardeParMillesime.keys.all { it in d.millesimes }, d.vin.toString())
        }
        // Chaque vin se retrouve lui-même, et lui seul, à partir du nom que l'appli lui donne.
        n706.forEach { d ->
            val nom = d.domaine + if (d.vin.cuvee.isEmpty()) "" else " – ${d.vin.cuvee}"
            val trouve = DegustationsRvf.pour(bouteille(nom, d.appellation, d.couleur, d.millesimes.first()))
            assertTrue(trouve.isNotEmpty() && trouve.all { it.domaine == d.domaine && it.cuvee == d.cuvee && it.cru == d.cru }, "$nom : ${trouve.map { it.vin }}")
        }
    }

    @Test
    fun `le riesling d'un grand cru a sa fiche`() {
        assertEquals("Alsace Grand Cru Riesling", lu("ALBERT MANN", "ALSACE GRAND CRU", "SCHLOSSBERG", "RIESLING", "2024").appellation?.nom)
        assertEquals("Alsace Grand Cru Riesling", lu("TRIMBACH", "RIESLING", "GRAND CRU BRAND", "ALSACE", "2022").appellation?.nom)
        assertEquals("Alsace Grand Cru", lu("JOSMEYER", "GEWURZTRAMINER", "GRAND CRU HENGST", "ALSACE", "2019").appellation?.nom)
        assertEquals("Alsace Grand Cru", lu("SCHLUMBERGER", "KESSLER", "PINOT GRIS", "ALSACE GRAND CRU", "2019").appellation?.nom)
        // Le cru n'est cité que dans une phrase, ou pas du tout.
        assertEquals("Riesling d'Alsace", lu("DOMAINE PFISTER", "RIESLING", "ALSACE",
            "Nos vignes voisines du Grand Cru Engelberg, en coteau ensoleillé au sud", "2022").appellation?.nom)
        assertEquals("Riesling d'Alsace", lu("TRIMBACH", "RIESLING", "ALSACE", "2022").appellation?.nom)
        assertEquals("Vendanges Tardives", lu("AGATHE BURSIN", "ZINNKOEPFLÉ", "RIESLING", "VENDANGES TARDIVES", "ALSACE GRAND CRU", "2025").appellation?.nom)
    }

    @Test
    fun `chaque bouteille a son cru`() {
        assertEquals("Wineck-Schlossberg", GrandsCrusAlsace.de(riesling("Meyer-Fonné – Riesling Wineck-Schlossberg"))?.nom)
        assertEquals("Schlossberg", GrandsCrusAlsace.de(riesling("Trimbach", texteLu = "RIESLING\nSCHLOSSBERG"))?.nom)
        assertEquals("Muenchberg", GrandsCrusAlsace.de(riesling("Ostertag", texteLu = "MÜNCHBERG"))?.nom)
        assertEquals("Moenchberg", GrandsCrusAlsace.de(riesling("Rémy Gresser", texteLu = "MOENCHBERG"))?.nom)
        // Trois Altenberg : sans le village, on ne devine pas. Deux crus cités : non plus.
        assertNull(GrandsCrusAlsace.de(riesling("Loew", texteLu = "ALTENBERG")))
        assertNull(GrandsCrusAlsace.de(riesling("Albert Mann", texteLu = "Furstentum, Schlossberg")))
        // « Brand » et « Kessler » sont aussi des noms de famille.
        assertNull(GrandsCrusAlsace.de(bouteille("Domaine Brand", "Riesling d'Alsace", Couleur.BLANC)))
    }

    @Test
    fun `le style et la garde du riesling ne valent pas pour les autres cepages`() {
        val gewurz = bouteille("Domaine Weinbach – Gewurztraminer Furstentum", "Alsace Grand Cru", Couleur.BLANC, 2024)
        val texte = assertNotNull(GrandsCrusAlsace.presentation(gewurz))
        assertTrue("30,50 ha" in texte && "Ses rieslings" !in texte)
        assertNull(DegustationsRvf.conseils(gewurz))
        assertTrue("Ses rieslings" in GrandsCrusAlsace.presentation(riesling("Domaine Weinbach – Riesling Furstentum"))!!)
        assertNull(GrandsCrusAlsace.presentation(riesling("X – Sporen")))
    }

    @Test
    fun `le conseil suit le cru et le millesime`() {
        assertEquals("Mérite de la patience. Millésime goûté en 2026 : 2022.", garde(riesling("Trimbach – Riesling Grand Cru Brand", 2022)))
        assertEquals("A besoin de temps. Millésime goûté en 2026 : 2022.", garde(riesling("Trimbach – Riesling Grand Cru Schlossberg", 2022)))
        assertNull(garde(riesling("Trimbach – Riesling Grand Cru Brand", 2015)))
        assertNull(garde(riesling("Trimbach", 2022)))
        assertEquals("Encore très jeune. Millésime goûté en 2026 : 2019.", garde(riesling("Josmeyer – Samain Hengst", 2019)))
        assertEquals(DegustationsRvf.N706, DegustationsRvf.conseils(riesling("Sipp Mack – Rosacker", 2022))?.source)
    }

    @Test
    fun `chateauneuf, la couleur et le millesime comptent`() {
        assertTrue(garde(rouge("Domaine Santa Duc – Habemus Papam", 2024))!!.startsWith("Déjà ouvert."))
        assertTrue(garde(blanc("Domaine Santa Duc – Habemus Papam", 2025))!!.startsWith("Les blancs de 2025"))
        assertTrue(garde(rouge("Domaine Charvin", 2024))!!.startsWith("Les rouges de 2024"))
        assertNull(garde(rouge("Domaine Charvin", 2015)))
        assertNull(garde(blanc("Domaine Santa Duc – Habemus Papam", 2024)))
        // La cuvée principale, avec ou sans « Tradition » ; pas une cuvée que la revue n'a pas goûtée.
        assertNotNull(garde(rouge("Domaine de la Janasse", 2024)))
        assertNotNull(garde(rouge("Domaine de la Janasse – Tradition", 2024)))
        assertNull(garde(rouge("Château Mont-Redon – Vignoble Abeille", 2024)))
    }

    @Test
    fun `domaines aux noms voisins`() {
        fun domaine(b: BouteilleCave) = DegustationsRvf.pour(b).map { it.domaine }.distinct()
        assertEquals(listOf("Clos des Papes"), domaine(rouge("Clos des Papes", 2024)))
        assertEquals(listOf("Clos de l'Oratoire des Papes"), domaine(rouge("Ogier – Clos de l'Oratoire des Papes", 2024)))
        assertEquals(emptyList(), domaine(rouge("Domaine Saint Préfert – Collection Charles Giraud", 2024)))
        assertEquals(listOf("Domaine Mittnacht Frères"), domaine(riesling("Mittnacht Frères – Rosacker", 2023)))
        VinsConnus.charger(extrait)
        assertEquals("Château Sixtine", lu("CHÂTEAU SIXTINE", "CUVÉE DU VATICAN", "CHÂTEAUNEUF-DU-PAPE", "2010").producteur)
        // La cuvée déjà connue n'est pas ajoutée une seconde fois.
        assertEquals(1, VinsConnus.vins.count { it.domaine == "André Brunel" && it.couleur == Couleur.BLANC })
    }
}
