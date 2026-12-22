package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CasiersTest {
    private val salon = Casier("s", "Cave du salon", rangees = 3, colonnes = 4)
    private val cellier = Casier("c", "Cellier", rangees = 2, colonnes = 2, profondeur = 2)
    private val casiers = listOf(salon, cellier)

    private fun b(id: String, quantite: Int, emplacement: String = "", places: List<Place> = emptyList()) =
        BouteilleCave(id, 0, null, "Domaine $id", null, 2020, quantite, emplacement = emplacement, places = places)

    @Test
    fun `une place et un casier se relisent tels qu ils ont ete ecrits`() {
        val p = Place("a1-b2", 2, 0, 1)
        assertEquals(p, Place.lire(p.texte))
        listOf("", "a:1:2", "a:x:2:0", ":1:2:0", "a:-1:2:0").forEach { assertNull(Place.lire(it), it) }
        assertEquals(casiers, Casiers.lire(Casiers.ecrire(casiers)))
        assertEquals("Mon casier", Casiers.lire(Casiers.ecrire(listOf(salon.copy(nom = "Mon\tcasier")))).single().nom)
        assertEquals(emptyList(), Casiers.lire("abîmé\n\nx\ty\tz\t1\tnom"))
    }

    @Test
    fun `chaque rangee a ses reglages`() {
        val armoire = Casier("m", "Armoire", listOf(Clayette(6), Clayette(5, 4, 2)), culots = true)
        assertEquals(46, armoire.capacite)
        assertEquals(armoire.capacite, armoire.places().toSet().size)
        assertTrue(armoire.places().all(armoire::contient))
        assertTrue(!armoire.contient(Place("m", 0, 0, couche = 1)) && !armoire.contient(Place("m", 1, 5)))
        assertEquals(listOf(armoire), Casiers.lire(Casiers.ecrire(listOf(armoire))))
        val haute = Place("m", 1, 2, 1, 3)
        assertEquals(haute, Place.lire(haute.texte))
        assertEquals("Rangée 2, couche 4, place 3, au fond", armoire.nomPlace(haute))
        assertEquals("Rangée 1, place 1", armoire.nomPlace(Place("m", 0, 0)))
        assertEquals(listOf(Clayette(6), Clayette(5, 5, 2)), armoire.regler(1) { it.copy(couches = 5) }.clayettes)
        assertEquals(listOf(8, 8), armoire.regler(null) { it.copy(couches = 99) }.clayettes.map { it.couches })
        assertEquals(Clayette(5, 4, 2), armoire.avecRangees(3).clayettes.last())
    }

    @Test
    fun `une cave construite avec la premiere version se relit a l identique`() {
        // Texte et place tels que la version 125 les a enregistrés.
        val ancien = Casiers.lire("s\t3\t4\t2\tCave du salon").single()
        assertEquals(Casier("s", "Cave du salon", 3, 4, 2), ancien)
        val p = Place.lire("s:2:3:1")!!
        assertTrue(ancien.contient(p))
        assertEquals("s:2:3:1", p.texte)
    }

    @Test
    fun `ranger une bouteille note aussi son emplacement`() {
        var cave = listOf(b("a", 2), b("z", 1))
        cave = Casiers.ranger(cave, casiers, "a", Place("s", 0, 0))
        assertEquals("Cave du salon, rangée 1", cave[0].emplacement)
        assertEquals(1, Casiers.aRanger(cave[0], casiers))
        // Place déjà prise, ou hors du casier : rien ne change.
        assertEquals(cave, Casiers.ranger(cave, casiers, "z", Place("s", 0, 0)))
        assertEquals(cave, Casiers.ranger(cave, casiers, "z", Place("s", 3, 0)))
        cave = Casiers.ranger(cave, casiers, "a", Place("c", 1, 1, 1))
        assertEquals("Cave du salon, rangée 1 + Cellier, rangée 2", cave[0].emplacement)
        // Tout le vin est rangé : une troisième place est refusée.
        assertEquals(cave, Casiers.ranger(cave, casiers, "a", Place("s", 2, 2)))
        assertEquals("Domaine a", Casiers.occupants(cave, cellier)[Place("c", 1, 1, 1)]?.producteur)
        assertEquals(listOf("a"), Cave.rechercher(cave, "cave du salon").map { it.id })
    }

    @Test
    fun `douze bouteilles se rangent d un coup a partir de la place touchee`() {
        val large = Casier("s", "Cave", rangees = 4, colonnes = 6)
        val cave = listOf(b("a", 12), b("z", 1, places = listOf(Place("s", 1, 0))))
        val apres = Casiers.rangerLot(cave, listOf(large), "a", Place("s", 1, 3))
        val places = apres[0].places
        assertEquals(12, places.toSet().size)
        assertEquals(Place("s", 1, 3), places.first())
        // La rangée touchée est remplie, puis celle du dessous, puis celle du dessus.
        assertEquals(mapOf(1 to 5, 2 to 6, 0 to 1), places.groupingBy { it.rangee }.eachCount())
        assertEquals("Cave, rangées 1, 2 et 3", apres[0].emplacement)
        assertEquals(cave[1], apres[1])
        assertEquals(places.toSet(), Casiers.nouvelles(cave, apres))
        assertEquals(cave, Casiers.liberer(apres, listOf(large), Casiers.nouvelles(cave, apres)))
        // Place prise : rien ne change.
        assertEquals(cave, Casiers.rangerLot(cave, listOf(large), "a", Place("s", 1, 0)))
    }

    @Test
    fun `l appli choisit les places en gardant un vin groupe`() {
        val armoire = Casier("m", "Armoire", listOf(Clayette(6, 2), Clayette(5, 1, 2), Clayette(6, 3, 2)), culots = true)
        fun rangees(cave: List<BouteilleCave>, i: Int = 0) = cave[i].places.map { it.rangee }.distinct()
        // La rangée la plus juste où tout tient.
        assertEquals(listOf(1), rangees(Casiers.rangerLot(listOf(b("a", 9)), listOf(armoire), "a")))
        assertEquals(listOf(0), rangees(Casiers.rangerLot(listOf(b("a", 12)), listOf(armoire), "a")))
        assertEquals(listOf(2), rangees(Casiers.rangerLot(listOf(b("a", 18)), listOf(armoire), "a")))
        // À côté des bouteilles du même vin, même si une autre rangée serait plus juste.
        val suite = Casiers.rangerLot(listOf(b("a", 3, places = listOf(Place("m", 2, 2)))), listOf(armoire), "a")
        assertEquals(setOf(Place("m", 2, 2), Place("m", 2, 1), Place("m", 2, 0)), suite[0].places.toSet())
    }

    @Test
    fun `tout ranger remplit la cave sans bouteille en l air`() {
        val armoire = Casier("m", "Armoire", listOf(Clayette(3, 3, 2), Clayette(4)), culots = true)
        val tous = listOf(salon, armoire)
        val cave = listOf(b("a", 14), b("z", 7, places = listOf(Place("s", 0, 1))), b("vide", 0), b("t", 20))
        val apres = Casiers.rangerTout(cave, tous)
        val places = apres.flatMap { it.places }
        assertEquals(34, places.size)
        assertEquals(34, places.toSet().size)
        assertEquals(0, Casiers.libres(apres, tous))
        assertEquals(41 - 34, apres.sumOf { Casiers.aRanger(it, tous) })
        assertEquals(cave.map { it.quantite }, apres.map { it.quantite })
        // Cave encore à moitié vide : chaque bouteille empilée repose sur une autre.
        val moitie = Casiers.rangerTout(listOf(b("a", 5), b("z", 6)), listOf(armoire)).flatMap { it.places }.toSet()
        assertEquals(11, moitie.size)
        assertTrue(moitie.all { armoire.tient(it, moitie) })
        assertEquals(apres, Casiers.rangerTout(apres, tous))
    }

    @Test
    fun `un emplacement ecrit a la main n est jamais remplace`() {
        val cave = Casiers.ranger(listOf(b("a", 1, "Sous l'escalier")), casiers, "a", Place("s", 0, 0))
        assertEquals("Sous l'escalier", cave[0].emplacement)
        assertEquals(1, cave[0].places.size)
    }

    @Test
    fun `deplacer et liberer`() {
        val p = Place("s", 0, 0)
        var cave = Casiers.ranger(listOf(b("a", 1), b("z", 1)), casiers, "a", p)
        cave = Casiers.ranger(cave, casiers, "z", Place("s", 1, 1))
        assertEquals(cave, Casiers.deplacer(cave, casiers, p, Place("s", 1, 1)))
        cave = Casiers.deplacer(cave, casiers, p, Place("s", 2, 3))
        assertEquals("Cave du salon, rangée 3", cave[0].emplacement)
        cave = Casiers.liberer(cave, casiers, Place("s", 2, 3))
        assertEquals("", cave[0].emplacement)
        assertEquals(1, cave[0].quantite)
    }

    @Test
    fun `une bouteille sortie libere une place`() {
        val places = listOf(Place("s", 0, 0), Place("s", 1, 0))
        val rangee = b("a", 2, "Cave du salon, rangées 1 et 2", places)
        val une = Casiers.accorder(listOf(rangee.copy(quantite = 1)), casiers).single()
        assertEquals(places.take(1), une.places)
        assertEquals("Cave du salon, rangée 1", une.emplacement)
        // Épuisée : plus de place, mais l'emplacement reste écrit pour un rachat.
        val zero = Casiers.accorder(listOf(une.copy(quantite = 0)), casiers).single()
        assertTrue(zero.places.isEmpty())
        assertEquals("Cave du salon, rangée 1", zero.emplacement)
        // Casiers pas encore lus : l'emplacement écrit n'est pas perdu.
        assertEquals(rangee.emplacement, Casiers.accorder(listOf(rangee.copy(quantite = 1)), emptyList()).single().emplacement)
    }

    @Test
    fun `renommer retrecir ou supprimer un casier`() {
        val places = listOf(Place("s", 0, 0), Place("s", 2, 0))
        val cave = listOf(b("a", 2, "Cave du salon, rangées 1 et 3", places))
        assertEquals("Bureau, rangées 1 et 3", Casiers.changer(cave, casiers, listOf(salon.copy(nom = "Bureau"))).single().emplacement)
        val reduit = Casiers.changer(cave, casiers, listOf(salon.avecRangees(1))).single()
        assertEquals(places.take(1), reduit.places)
        assertEquals(2, reduit.quantite)
        val supprime = Casiers.changer(cave, casiers, emptyList()).single()
        assertTrue(supprime.places.isEmpty() && supprime.emplacement.isEmpty())
    }

    @Test
    fun `chercher sans rien demander ne fait rien ressortir`() {
        val cave = listOf(b("a", 1), b("vide", 0), b("z", 1).copy(boireDes = 2020, boireAvant = 2024))
        assertNull(Casiers.cherches(cave, "  ", null, 2026))
        assertEquals(listOf("z"), Casiers.cherches(cave, "domaine z", null, 2026)?.map { it.id })
        assertEquals(listOf("z"), Casiers.cherches(cave, "", FiltreGarde.A_BOIRE, 2026)?.map { it.id })
        assertEquals(emptyList(), Casiers.cherches(cave, "vide", null, 2026))
    }
}
