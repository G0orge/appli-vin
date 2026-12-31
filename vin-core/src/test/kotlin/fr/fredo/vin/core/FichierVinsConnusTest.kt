package fr.fredo.vin.core

import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Contrôle du fichier vins-connus.tsv livré avec les applis (lu sur le disque : pas de version web de ce test). */
class FichierVinsConnusTest {
    @AfterTest fun decharger() = VinsConnus.charger("")

    @Test
    fun `presque tous les vins du fichier livre ont une fiche`() {
        val fichier = listOf("donnees/vins-connus.tsv", "vin-core/donnees/vins-connus.tsv").map(::File).first { it.exists() }
        VinsConnus.charger(fichier.readText())
        val sansFiche = VinsConnus.vins.filter { VinsConnus.appellationDe(it) == null }
        assertTrue(sansFiche.size <= 20, "${sansFiche.size} vins sans fiche : ${sansFiche.take(20)}")
        // La région du domaine ne l'emporte pas sur l'appellation écrite dans le nom du vin.
        fun fiche(domaine: String, cuvee: String) =
            VinsConnus.vins.filter { it.domaine == domaine && it.cuvee.startsWith(cuvee) }.mapNotNull { VinsConnus.appellationDe(it)?.nom }.toSet()
        assertTrue("Bâtard-Montrachet" in fiche("Jean-Claude Ramonet", ""))
        assertEquals(setOf("Hermitage"), fiche("M. Chapoutier", "Ermitage Le Pavillon"))
        assertEquals(setOf("Coteaux du Layon"), fiche("Domaine Cady", "Les Varennes"))
    }

    @Test
    fun `chaque vin de Cote chalonnaise est reconnu parmi tous ceux du fichier`() {
        val fichier = listOf("donnees/vins-connus.tsv", "vin-core/donnees/vins-connus.tsv").map(::File).first { it.exists() }
        VinsConnus.charger(fichier.readText())
        val rates = DegustationsRvf.toutes.filter { it.source == DegustationsRvf.N704 }.filter { d ->
            val lignes = listOf(d.domaine.uppercase(), d.appellation.uppercase(), d.cuvee.uppercase(),
                if (d.couleur == Couleur.ROUGE) "VIN ROUGE" else "VIN BLANC", "${d.millesimes[0]}").filter { it.isNotEmpty() }
            val id = Reconnaissance.identifier(lignes, 2026)
            val b = BouteilleCave("x", 0, null, id.nomAvecCuvee(), id.appellation?.id, id.millesime, 1, texteLu = id.texteLu)
            DegustationsRvf.pour(b) != listOf(d)
        }
        assertEquals(emptyList(), rates.map { "${it.vin}" })
    }
}
