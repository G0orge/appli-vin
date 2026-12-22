package fr.fredo.vin

import android.content.Context
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Clayette
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.VersionsCave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

/** La cave ne doit jamais se perdre : lecture, écriture, fichier abîmé, retour en arrière. */
@RunWith(RobolectricTestRunner::class)
class DepotCaveTest {
    private val contexte: Context = RuntimeEnvironment.getApplication()
    private val dossier: File = contexte.filesDir
    private val fichier = File(dossier, "cave.json")
    private val depot = DepotCave(contexte)

    private val complete = BouteilleCave(
        id = "a1", ajouteeLe = 1_797_000_000_000, photo = "photos/a1.jpg", producteur = "Château d'Estoublon « Mogador »",
        appellationId = "LES-BAUX-DE-PROVENCE-ROUGE", millesime = 2019, quantite = 3, note = "Rangée du bas\nà gauche",
        texteLu = "MIS EN BOUTEILLE", cepagesPerso = "Grenache, syrah", vinification = "12 mois en fût", recompenses = "Médaille d'or",
        degre = "13,5 %", contenance = "150 cl", notesDomaine = "Moulin à huile", couleurPerso = Couleur.ROSE,
        boireDes = 2024, boireAvant = 2031, secondVin = true, noteSur100 = 92,
        sorties = listOf(SortieCave("2026-12-01", MotifSortie.entries.last(), "Avec Paul", 90), SortieCave("2026-12-05", MotifSortie.BUE, "", null)),
        emplacement = "Casier B, étagère 3", places = listOf(Place("k", 0, 3), Place("k", 1, 0, 1), Place("l", 1, 2, 1, 3)),
    )
    private val minimale = BouteilleCave(id = "b2", ajouteeLe = 0, photo = null, producteur = "Vin inconnu", appellationId = null, millesime = null, quantite = 1)

    @Test fun `tout ce qui est saisi se retrouve à la relecture`() {
        depot.sauver(listOf(complete, minimale))
        assertEquals(listOf(complete, minimale), DepotCave(contexte).charger().cave)
    }

    @Test fun `les casiers se retrouvent à la relecture`() {
        assertTrue(depot.casiers().isEmpty())
        val casiers = listOf(Casier("k", "Cave du salon", 6, 4, 2), Casier("l", "Cellier", listOf(Clayette(6), Clayette(5, 4, 2)), culots = true))
        depot.sauverCasiers(casiers)
        assertEquals(casiers, DepotCave(contexte).casiers())
        // Ce n'est pas une version de la cave : jamais proposé pour revenir en arrière.
        assertTrue(depot.versions().isEmpty())
    }

    @Test fun `première ouverture, cave vide et rien d'abîmé`() {
        val lu = depot.charger()
        assertTrue(lu.cave.isEmpty())
        assertFalse(lu.remise || lu.perdue)
    }

    @Test fun `une ancienne cave, sans les champs récents, se lit toujours`() {
        fichier.writeText("""[{"id":"x","producteur":"Domaine Tempier","quantite":2,"champInconnu":true}]""")
        val b = depot.charger().cave.single()
        assertEquals("Domaine Tempier", b.producteur)
        assertEquals("75 cl", b.contenance)
        assertTrue(b.sorties.isEmpty())
    }

    @Test fun `un fichier abîmé est mis de côté et la dernière copie prend sa place`() {
        depot.sauver(listOf(complete))
        depot.sauver(listOf(complete, minimale))
        fichier.writeText("""[{"id":"a1", CASSE""")
        val lu = depot.charger()
        assertTrue(lu.remise)
        assertEquals(listOf(complete), lu.cave)
        assertEquals(listOf(complete), DepotCave(contexte).charger().cave)
        assertTrue(dossier.list()!!.any { "illisible" in it && File(dossier, it).readText().contains("CASSE") })
    }

    @Test fun `un fichier abîmé sans copie est signalé et gardé`() {
        fichier.writeText("CASSE")
        assertTrue(depot.charger().perdue)
        assertTrue(dossier.list()!!.any { "illisible" in it })
        assertTrue(DepotCave(contexte).charger().cave.isEmpty())
    }

    @Test fun `on peut revenir à la version précédente`() {
        depot.sauver(listOf(complete, minimale))
        depot.sauver(listOf(minimale))
        val version = depot.versions().first { it.vins == 2 }
        depot.copieDeSecours()
        assertEquals(listOf(complete, minimale), depot.lireVersion(version.copie))
        // Celle qu'on quitte reste proposée.
        assertTrue(depot.versions().any { it.vins == 1 })
    }

    @Test fun `un enregistrement ne laisse pas de fichier temporaire`() {
        depot.sauver(listOf(complete))
        assertFalse(File(dossier, "cave.json.tmp").exists())
        assertFalse(File(dossier, VersionsCave.PRECEDENTE).exists())
    }
}
