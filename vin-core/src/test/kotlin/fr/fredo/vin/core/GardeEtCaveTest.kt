package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GardeEtCaveTest {
    private val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" } // 8, 12, 25, 35

    @Test
    fun `pauillac jeune a garder`() {
        val c = Garde.conseil(pauillac, 2022, 2026)
        assertEquals(StatutGarde.TROP_JEUNE, c.statut)
        assertEquals(6, c.anneesAAttendre) // jusqu'à l'apogée (2032)
        assertEquals(2028, c.boireAPartirDe)
        assertEquals(2032..2047, c.apogee)
    }

    @Test
    fun `les etapes de la vie du vin`() {
        assertEquals(StatutGarde.TROP_JEUNE, Garde.conseil(pauillac, 2018, 2026).statut) // buvable mais avant l'apogée : à garder
        assertEquals(StatutGarde.APOGEE, Garde.conseil(pauillac, 2010, 2026).statut)
        assertEquals(StatutGarde.DECLIN, Garde.conseil(pauillac, 1998, 2026).statut)
        assertEquals(StatutGarde.PASSE, Garde.conseil(pauillac, 1985, 2026).statut)
    }

    @Test
    fun `sans millesime`() {
        val c = Garde.conseil(pauillac, null, 2026)
        assertEquals(StatutGarde.INCONNU, c.statut)
        assertNull(c.boireAPartirDe)
    }

    @Test
    fun `la cave met en tete ce qu il faut boire`() {
        fun b(id: String, millesime: Int, q: Int = 1) = BouteilleCave(id, 0, null, id, pauillac.id, millesime, q)
        val triee = Cave.trier(listOf(b("jeune", 2022), b("vide", 1998, 0), b("apogee", 2010), b("declin", 1998)), 2026)
        assertEquals(listOf("declin", "apogee", "jeune", "vide"), triee.map { it.id })
        assertEquals(3, Cave.totalBouteilles(triee))
    }

    @Test
    fun `classer la cave par couleur millesime et appellation`() {
        val chablis = BaseAppellations.toutes.first { it.nom == "Chablis" }
        val cave = listOf(
            BouteilleCave("p1", 0, null, "A", pauillac.id, 2010, 2),
            BouteilleCave("p2", 0, null, "B", pauillac.id, 2018, 1),
            BouteilleCave("c1", 0, null, "C", chablis.id, 2018, 3),
            BouteilleCave("x", 0, null, "D", null, null, 1),
        )
        val parCouleur = Cave.grouper(cave, Cave.Classement.COULEUR, 2026)
        assertEquals(listOf("Rouge · 3 bouteilles", "Blanc · 3 bouteilles", "Couleur inconnue · 1 bouteille"), parCouleur.map { it.first })
        val parAnnee = Cave.grouper(cave, Cave.Classement.MILLESIME, 2026)
        assertEquals(listOf("2018", "2010", "Sans millésime"), parAnnee.map { it.first.substringBefore(" ·") })
        val blancs = Cave.grouper(cave, Cave.Classement.APPELLATION, 2026, Couleur.BLANC)
        assertEquals(listOf("Chablis · 3 bouteilles"), blancs.map { it.first })
    }

    @Test
    fun `une bouteille scannee deux fois est reperee`() {
        val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" }
        val margaux = BaseAppellations.toutes.first { it.nom == "Margaux" }
        val existante = BouteilleCave("a", 0, null, "Château Lynch-Bages", pauillac.id, 2016, 3)
        val cave = listOf(existante)
        fun nouvelle(p: String, ap: String = pauillac.id, m: Int? = 2016) = BouteilleCave("b", 1, null, p, ap, m, 1)
        kotlin.test.assertEquals(existante, Cave.doublon(cave, nouvelle("Chateau Lynch Bages")))
        kotlin.test.assertEquals(existante, Cave.doublon(cave, nouvelle("Château Lynch-Bagès")))
        kotlin.test.assertEquals(existante, Cave.doublon(cave, nouvelle("Lynch-Bages")))
        kotlin.test.assertEquals(existante, Cave.doublon(cave, nouvelle("")))
        kotlin.test.assertEquals(null, Cave.doublon(cave, nouvelle("Château Lynch-Bages", m = 2018)))
        kotlin.test.assertEquals(null, Cave.doublon(cave, nouvelle("Château Pichon Baron")))
        kotlin.test.assertEquals(null, Cave.doublon(cave, nouvelle("Château Lynch-Bages", ap = margaux.id)))
    }

    @Test
    fun `les durees de garde sont coherentes`() {
        val incoherentes = BaseAppellations.toutes.filterNot { a ->
            a.debut >= 0 && a.debut <= a.apogeeDebut && a.apogeeDebut <= a.apogeeFin && a.apogeeFin <= a.fin && a.fin <= 80
        }
        kotlin.test.assertTrue(incoherentes.isEmpty(), incoherentes.joinToString { "${a(it)}" })
    }
    private fun a(x: Appellation) = "${x.nom} ${x.couleur} ${x.debut}/${x.apogeeDebut}/${x.apogeeFin}/${x.fin}"

    @Test
    fun `fenetre de garde perso prioritaire`() {
        val oc = BaseAppellations.toutes.first { it.nom == "Pays d'Oc" && it.couleur == Couleur.ROUGE }
        val b = BouteilleCave("g", 0, null, "Domaine Gayda", oc.id, 2022, 1)
        // Chemin de Moscou 2022 : à boire maintenant, jusqu'en 2027-2028
        kotlin.test.assertEquals(StatutGarde.APOGEE, b.conseil(2026)!!.statut)
        val perso = b.copy(boireDes = 2024, boireAvant = 2031)
        kotlin.test.assertEquals(2031, perso.conseil(2026)!!.boireAvant)
        kotlin.test.assertEquals(StatutGarde.APOGEE, perso.conseil(2026)!!.statut)
        kotlin.test.assertEquals(StatutGarde.TROP_JEUNE, perso.conseil(2023)!!.statut)
    }

    @Test
    fun `second vin et champagne sans annee`() {
        val margaux = BaseAppellations.toutes.first { it.nom == "Margaux" }
        kotlin.test.assertTrue(Garde.estSecondVin("Sirenne de Giscours".replace("Sirenne", "Sirène")))
        val grand = BouteilleCave("m", 0, null, "Château Giscours", margaux.id, 2021, 1)
        val second = grand.copy(producteur = "Sirène de Giscours", secondVin = true)
        kotlin.test.assertTrue(second.conseil(2026)!!.boireAvant!! < grand.conseil(2026)!!.boireAvant!!)
        val champ = BaseAppellations.toutes.first { it.nom == "Champagne" }
        kotlin.test.assertEquals(StatutGarde.BUVABLE, Garde.conseil(champ, null, 2026).statut)
    }

    @Test
    fun `recherche dans la cave`() {
        fun ap(nom: String) = BaseAppellations.toutes.first { it.nom == nom }
        val cave = listOf(
            BouteilleCave("cdp", 0, null, "Domaine du Vieux Télégraphe", ap("Châteauneuf-du-Pape").id, 2016, 2),
            BouteilleCave("gis", 0, null, "Château Giscours", ap("Margaux").id, 2015, 1, note = "casier 3"),
            BouteilleCave("cha", 0, null, "William Fèvre", ap("Chablis").id, 2020, 3),
        )
        fun ids(q: String) = Cave.rechercher(cave, q).map { it.id }
        assertEquals(listOf("cdp"), ids("telegraphe"))
        assertEquals(listOf("cdp"), ids("chateauneuf 2016"))
        assertEquals(listOf("gis"), ids("giscour"))      // faute de frappe
        assertEquals(listOf("gis"), ids("casier"))       // note perso
        assertEquals(listOf("cha"), ids("Bourgogne"))   // région
        assertEquals(3, ids("").size)
        assertEquals(0, ids("riesling").size)
    }

    private fun range(id: String, lieu: String, millesime: Int = 2012, quantite: Int = 1, nom: String = "Château $id") =
        BouteilleCave(id, 0, null, nom, pauillac.id, millesime, quantite, emplacement = lieu)

    @Test
    fun chercherParEmplacement() {
        val cave = listOf(
            range("a", "Casier 1, étagère du haut"), range("b", "casier 2", 2015), range("c", "Casier 10"),
            range("d", "Casier 1, étagère du bas", nom = "Clos du Haut"), range("e", "", 2022), range("f", "Casier 2", quantite = 0),
            range("g", "Frigo B"), range("h", "Côtes du Rhône"),
            BouteilleCave("i", 0, null, "Guigal", BaseAppellations.toutes.first { it.nom == "Côtes du Rhône" }.id, 2021, 1),
        )
        fun ids(q: String) = Cave.rechercher(cave, q).joinToString("") { it.id }
        assertEquals("abcd", ids("CASIER"))
        assertEquals("b", ids("casier 2"))              // ni les millésimes en 2, ni la bouteille épuisée
        assertEquals("ad", ids("casier 1"))             // pas le casier 10
        assertEquals("a", ids("etagere du haut"))       // pas le « Clos du Haut » rangé en bas
        assertEquals("b", ids("casier 2 pauillac"))
        assertEquals("b", ids("2015 casier 2"))
        assertEquals("", ids("casier 7"))
        assertEquals("g", ids("frigo"))
        assertEquals("c", Cave.rechercher(cave.drop(2).take(1), "casier 1").joinToString("") { it.id }) // en cours de frappe
        assertEquals("hi", ids("cotes du rhone"))       // un casier porte le nom d'une appellation
    }

    @Test
    fun classerParEmplacement() {
        val cave = listOf(range("a", "Casier 10"), range("b", "Casier 2"), range("c", ""), range("d", "casier  2", quantite = 3))
        assertEquals(listOf("Casier 2 · 4 bouteilles", "Casier 10 · 1 bouteille", "Sans emplacement · 1 bouteille"),
            Cave.grouper(cave, Cave.Classement.EMPLACEMENT, 2026).map { it.first })
        assertEquals(listOf("Casier 2", "Casier 10"), Cave.emplacements(cave))
        assertEquals(listOf("Sans emplacement · 0 bouteille"),
            Cave.grouper(listOf(range("f", "Casier 2", quantite = 0)), Cave.Classement.EMPLACEMENT, 2026).map { it.first })
    }

    @Test
    fun doublonRangeAilleurs() {
        fun apres(avant: String, nouveau: String, reste: Int = 1) = Cave.ajouterADoublon(range("a", avant, quantite = reste), 2, nouveau)
        assertEquals("Casier 1 + Casier 2", apres("Casier 1", " Casier 2 ").emplacement)
        assertEquals(3, apres("Casier 1", "Casier 2").quantite)
        assertEquals("Casier 1", apres("Casier 1", "casier 1").emplacement)
        assertEquals("Casier 10 + Casier 1", apres("Casier 10", "Casier 1").emplacement)
        assertEquals("Casier 1", apres("Casier 1", "").emplacement)
        assertEquals("Casier 2", apres("", "Casier 2").emplacement)
        assertEquals("Casier 2", apres("Casier 1", "Casier 2", reste = 0).emplacement)
    }

    @Test
    fun sortirUneBouteilleGardeLeVinEnCaveTantQuIlEnReste() {
        val b = BouteilleCave("x", 0, null, "Château X", pauillac.id, 2015, 2, noteSur100 = 90)
        val une = Cave.sortir(b, SortieCave("2026-12-16", MotifSortie.BUE, " Superbe ", 94))
        assertEquals(1, une.quantite)
        assertEquals(94, une.noteSur100)               // la note de dégustation devient la note du vin
        assertEquals("Superbe", une.sorties.single().commentaire)
        val deux = Cave.sortir(une, SortieCave("2026-12-20", MotifSortie.OFFERTE))
        assertEquals(0, deux.quantite)                  // dernière bouteille : passe dans « Épuisées »
        assertEquals(94, deux.noteSur100)               // pas de note : on garde l'ancienne
        assertEquals(deux, Cave.sortir(deux, SortieCave("2026-12-21")))  // rien à sortir
        assertEquals(listOf("2026-12-20", "2026-12-16"), Cave.historique(listOf(deux)).map { it.second.date })
        assertEquals(1, Cave.buesEn(listOf(deux), 2026))
        val annule = Cave.annulerDerniereSortie(deux)
        assertEquals(1, annule.quantite)
        assertEquals(1, annule.sorties.size)
    }

    @Test
    fun `une seule annee saisie suffit pour la fenetre de garde`() {
        val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" }
        val b = BouteilleCave("a", 0, null, "A", pauillac.id, 2015, 1)
        val base = b.conseil(2026)!!
        val avant = b.copy(boireAvant = 2030).conseil(2026)!!
        assertEquals(2030, avant.boireAvant)
        assertEquals(base.boireAPartirDe, avant.boireAPartirDe)
        val des = b.copy(boireDes = 2028).conseil(2026)!!
        assertEquals(2028, des.boireAPartirDe)
        assertEquals(base.boireAvant, des.boireAvant)
        assertEquals(2018, b.copy(boireAvant = 2018).conseil(2026)!!.boireAvant)
    }
}
