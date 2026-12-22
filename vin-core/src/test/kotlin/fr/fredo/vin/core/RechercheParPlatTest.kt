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
        assertEquals("Huîtres et coquillages", RechercheParPlat.familles("Huîtres").first().nom)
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

    @Test
    fun `chaque categorie de la grille trouve des vins`() {
        RechercheParPlat.categories.forEach { c ->
            val r = RechercheParPlat.chercher(c.terme, emptyList(), 2026)
            assertTrue(r.familles.isNotEmpty(), "aucune famille pour ${c.libelle} (${c.terme})")
        }
    }

    @Test
    fun `un magnum vieillit plus lentement`() {
        val ap = BaseAppellations.toutes.first { it.nom == "Pauillac" }
        val normal = Garde.conseil(ap, 2015, 2026)
        val magnum = Garde.conseil(ap, 2015, 2026, Garde.facteurContenance("150 cl"))
        assertTrue(magnum.boireAvant!! > normal.boireAvant!!)
    }

    @Test
    fun `a maturite egale le vin le mieux note est propose en premier`() {
        val cave = listOf(
            BouteilleCave("sans-note", 0, null, "A", ap("Pauillac").id, 2012, 1),
            BouteilleCave("moyen", 0, null, "B", ap("Pauillac").id, 2012, 1, noteSur100 = 84),
            BouteilleCave("top", 0, null, "C", ap("Pauillac").id, 2012, 1, noteSur100 = 95),
            BouteilleCave("jeune-top", 0, null, "D", ap("Pauillac").id, 2023, 1, noteSur100 = 99),
        )
        val r = RechercheParPlat.chercher("gigot d'agneau", cave, 2026)
        assertEquals(listOf("top", "moyen", "sans-note", "jeune-top"), r.dansLaCave.map { it.id })
    }

    @Test
    fun `classement par note`() {
        val cave = listOf(
            BouteilleCave("a", 0, null, "A", ap("Pauillac").id, 2012, 1, noteSur100 = 91),
            BouteilleCave("b", 0, null, "B", ap("Pauillac").id, 2012, 1),
            BouteilleCave("c", 0, null, "C", ap("Pauillac").id, 2012, 1, noteSur100 = 96),
        )
        val g = Cave.grouper(cave, Cave.Classement.NOTE, 2026)
        assertEquals(listOf("c", "a", "b"), g.flatMap { it.second }.map { it.id })
        assertTrue(g.first().first.startsWith("Exceptionnel"))
    }

    @Test
    fun `les expressions l emportent sur les mots seuls`() {
        fun noms(plat: String) = RechercheParPlat.familles(plat).map { it.nom }
        assertEquals(listOf("Desserts crémeux et pâtisseries"), noms("crème brûlée"))
        assertEquals(listOf("Desserts aux agrumes"), noms("tarte au citron"))
        assertEquals(listOf("Soupe de poisson"), noms("soupe de poisson"))
        assertEquals(listOf("Poisson fumé et caviar"), noms("saumon fumé"))
        assertTrue("Plats à la crème" in noms("poulet à la crème"))
    }

    @Test
    fun `nouveaux plats reconnus avec un conseil`() {
        listOf("rognons", "sushi", "curry", "tiramisu", "asperges", "omelette", "lapin", "tapas", "fraises", "risotto", "escargots").forEach { p ->
            val f = RechercheParPlat.familles(p)
            assertTrue(f.isNotEmpty(), p)
            assertTrue(f.all { it.conseil.isNotBlank() }, p)
        }
    }

    @Test
    fun `chaque style a au moins 8 accords`() {
        Styles.tous.forEach { assertTrue(it.accords.size >= 8, it.nom) }
    }

    @Test
    fun sushisEtBurgersOntLeurFamille() {
        assertEquals(listOf("Sushis et cuisine japonaise"), RechercheParPlat.familles("Sushis").map { it.nom })
        assertEquals(listOf("Burgers"), RechercheParPlat.familles("hamburger").map { it.nom })
        // Un côtes-du-rhône rouge de la cave est proposé pour un burger.
        val cdr = BaseAppellations.toutes.first { it.nom == "Côtes du Rhône" && it.couleur == Couleur.ROUGE }
        val cave = listOf(BouteilleCave("c", 0, null, "X", cdr.id, 2021, 2))
        assertEquals(listOf("c"), RechercheParPlat.chercher("burger", cave, 2026).dansLaCave.map { it.id })
    }

    @Test
    fun cuisinesAsiatiquesDistinctes() {
        assertEquals(listOf("Cuisine chinoise"), RechercheParPlat.familles("canard laqué").map { it.nom })
        assertEquals(listOf("Cuisine thaïe et vietnamienne"), RechercheParPlat.familles("pad thaï").map { it.nom })
        assertEquals(listOf("Cuisine coréenne"), RechercheParPlat.familles("bibimbap").map { it.nom })
        assertEquals(listOf("Ramen et soupes de nouilles"), RechercheParPlat.familles("ramen").map { it.nom })
        RechercheParPlat.categories.forEach { assertTrue(RechercheParPlat.familles(it.terme).isNotEmpty(), it.terme) }
    }

    @Test
    fun caveSansVinIdealProposeLePlusProche() {
        // Cave de rouges seulement : pour des sushis, le rouge le plus léger est proposé à défaut, jamais le plus puissant.
        val ap = { nom: String -> BaseAppellations.toutes.first { it.nom == nom && it.couleur == Couleur.ROUGE }.id }
        val cave = listOf(
            BouteilleCave("pauillac", 0, null, "A", ap("Pauillac"), 2005, 1),
            BouteilleCave("cdr", 0, null, "B", ap("Côtes du Rhône"), 2022, 1),
        )
        val r = RechercheParPlat.chercher("sushis", cave, 2026)
        assertTrue(r.dansLaCave.isEmpty())
        assertEquals(listOf("cdr"), r.aDefaut.map { it.id })
        assertTrue(r.aDefaut.none { it.id == "pauillac" })
    }

    @Test
    fun `plats courants reconnus`() {
        listOf("rosbif", "aligot", "hot dog", "croque-monsieur", "galette bretonne", "truffade", "flamiche", "endives", "oursins",
            "tielle", "poutine", "pain perdu", "soja", "welsh", "waterzooi", "bouchée à la reine", "rougail saucisse", "carbonnade flamande")
            .forEach { assertTrue(RechercheParPlat.familles(it).isNotEmpty(), it) }
    }

    @Test
    fun `plats qui ne se confondent plus`() {
        fun noms(p: String) = RechercheParPlat.familles(p).map { it.nom }
        assertEquals(listOf("Veau"), noms("cordon bleu"))
        assertEquals(listOf("Cuisine italienne"), noms("pâtes au pesto"))
        assertEquals(listOf("Charcuterie"), noms("pâtés"))
        assertEquals(listOf("Canard"), noms("canard à l'orange"))
        assertEquals(listOf("Volaille rôtie"), noms("poulet au citron"))
        assertEquals(listOf("Salades et cuisine d'été"), noms("tarte aux poireaux"))
        assertEquals(listOf("Plats familiaux"), noms("pommes de terre"))
        assertEquals(listOf("Desserts aux fruits"), noms("tarte aux pommes"))
        assertEquals(listOf("Fromages bleus"), noms("bleu"))
    }
}
