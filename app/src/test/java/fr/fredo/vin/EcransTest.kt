package fr.fredo.vin

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.SceneCave
import fr.fredo.vin.ui.EcranPrincipal
import fr.fredo.vin.ui.ThemeVin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Les gestes de tous les jours, de l'écran jusqu'au fichier de la cave. */
@RunWith(RobolectricTestRunner::class)
class EcransTest {
    @get:Rule val regle = createComposeRule()

    private val app: Application = RuntimeEnvironment.getApplication()
    private val depot = DepotCave(app)
    private lateinit var vm: VinViewModel

    private val pauillac = BouteilleCave(id = "p", ajouteeLe = 1, photo = null, producteur = "Château Lynch-Bages",
        appellationId = "PAUILLAC-ROUGE", millesime = 2015, quantite = 2, notesDomaine = "Cinquième cru classé")
    private val chablis = BouteilleCave(id = "c", ajouteeLe = 2, photo = null, producteur = "William Fèvre",
        appellationId = "CHABLIS-BLANC", millesime = 2020, quantite = 5)

    @Before fun ouvrir() {
        depot.sauver(listOf(pauillac, chablis))
        vm = VinViewModel(app)
        regle.setContent { ThemeVin { EcranPrincipal(vm) } }
        attendre { vm.cave.value.size == 2 }
    }

    /** Large : le tout premier écran, à froid, prend près de 10 s sur une machine chargée. */
    private fun attendre(condition: () -> Boolean) = regle.waitUntil(60_000) { condition() }
    private fun toucher(texte: String) = regle.onNodeWithText(texte).performClick()
    private fun champ(libelle: String) = regle.onNode(hasSetTextAction() and hasText(libelle))
    private fun surLeTelephone() = DepotCave(app).charger().cave

    @Test fun `modifier une fiche l'enregistre sur le téléphone`() {
        toucher("Château Lynch-Bages")
        toucher("Modifier")
        champ("Domaine / château / cuvée").performScrollTo().performTextReplacement("Château Lynch-Moussas")
        champ("Note perso").performScrollTo().performTextInput("Rangée du bas")
        toucher("Enregistrer")
        attendre { surLeTelephone().any { it.producteur == "Château Lynch-Moussas" } }
        val b = surLeTelephone().first { it.id == "p" }
        assertEquals("Rangée du bas", b.note)
        // Ce qui n'a pas été touché ne bouge pas, même dans la partie repliée.
        assertEquals(pauillac.copy(producteur = b.producteur, note = b.note), b)
    }

    @Test fun `ranger une bouteille puis la retrouver par son emplacement`() {
        toucher("Château Lynch-Bages")
        regle.onNodeWithText("Noter l'emplacement").assertIsDisplayed()
        // La fenêtre « Où est cette bouteille ? » n'est pas ouverte ici : Robolectric se bloque sur un champ de texte dans une AlertDialog.
        toucher("Modifier")
        champ("Emplacement").performScrollTo().performTextInput("Casier 2")
        toucher("Enregistrer")
        attendre { surLeTelephone().first { it.id == "p" }.emplacement == "Casier 2" }
        assertEquals(pauillac.copy(emplacement = "Casier 2"), surLeTelephone().first { it.id == "p" })
        regle.runOnIdle { vm.ranger("p", " Casier 2 ") }
        regle.onNodeWithText("Changer").assertIsDisplayed()
        toucher("‹ Retour")
        regle.onNode(hasSetTextAction()).performTextInput("casier 2")
        regle.onNodeWithText("Château Lynch-Bages").assertIsDisplayed()
        regle.onNodeWithText("William Fèvre").assertDoesNotExist()
        // L'emplacement déjà utilisé est proposé pour les autres vins.
        regle.onNode(hasSetTextAction()).performTextReplacement("")
        toucher("William Fèvre")
        toucher("Modifier")
        regle.onNodeWithText("Casier 2").performScrollTo().performClick()
        toucher("Enregistrer")
        attendre { surLeTelephone().all { it.emplacement == "Casier 2" } }
    }

    @Test fun `quitter une saisie sans l'enregistrer demande confirmation`() {
        toucher("Château Lynch-Bages")
        toucher("Modifier")
        champ("Domaine / château / cuvée").performScrollTo().performTextReplacement("Brouillon")
        toucher("‹ Retour")
        regle.onNodeWithText("Quitter sans enregistrer").performClick()
        attendre { vm.ecran.value == Ecran.Cave }
        assertEquals(listOf(pauillac, chablis), surLeTelephone())
    }

    @Test fun `ajouter une bouteille à la main`() {
        regle.onNode(hasContentDescription("Ajouter un vin")).performClick()
        toucher("Saisir à la main")
        champ("Domaine / château / cuvée").performScrollTo().performTextInput("Domaine Tempier")
        champ("Millésime").performScrollTo().performTextInput("2018")
        toucher("Enregistrer")
        attendre { surLeTelephone().size == 3 }
        assertEquals(2018, surLeTelephone().first { it.producteur == "Domaine Tempier" }.millesime)
    }

    @Test fun `le bouton plus ajoute une bouteille`() {
        regle.onAllNodes(hasContentDescription("Ajouter une bouteille")).onFirst().performClick()
        attendre { surLeTelephone().sumOf { it.quantite } == 8 }
    }

    @Test fun `la vue compacte est retenue`() {
        toucher(" Trier")
        toucher("Vue compacte")
        regle.onNodeWithText("Vue compacte").assertIsSelected()
        regle.onNodeWithText("× 5").assertIsDisplayed()
        assertTrue(VinViewModel(app).vueCompacte)
        regle.onNodeWithText("William Fèvre").performClick()
        attendre { (vm.ecran.value as? Ecran.Fiche)?.bouteille?.id == "c" }
    }

    /** Touche le milieu d'une bouteille ou d'une place de la cave en 3D, calculé par la scène elle-même. */
    private fun toucherPlace(casier: Casier, place: Place) {
        val noeud = regle.onNode(hasContentDescription(casier.nom + " en 3D", substring = true))
        noeud.performScrollTo()
        noeud.performTouchInput {
            val scene = SceneCave(density).apply { montrer(casier, emptyMap(), null, null, false); dimensionner(width.toFloat()); terminer() }
            val y = scene.positionY(place)
            // À cette hauteur, un point qui tombe bien sur la place voulue.
            click(Offset((0 until width step 4).map { it.toFloat() }.first { scene.toucher(it, y) == place }, y))
        }
    }

    // Écran de la taille d'un vrai téléphone : la place touchée doit être visible.
    @Config(qualifiers = "w393dp-h800dp")
    @Test fun `construire sa cave, ranger une bouteille, la retrouver en vert et la sortir`() {
        toucher("Cave 3D")
        toucher("Construire ma cave")
        champ("Nom").performTextReplacement("Cave du salon")
        regle.onNode(hasContentDescription("Rangées : une de moins")).performClick()
        regle.onNodeWithText("Construire").performScrollTo().performClick()
        attendre { DepotCave(app).casiers().size == 1 }
        val casier = DepotCave(app).casiers().single()
        assertEquals(Casier(casier.id, "Cave du salon", 4, 6), casier)

        toucher("7 bouteilles à ranger")
        toucher("Château Lynch-Bages")
        toucher("Choisir pour moi")
        attendre { surLeTelephone().first { it.id == "p" }.places.size == 2 }
        regle.onNodeWithText("2 bouteilles rangées").assertIsDisplayed()
        toucher("Annuler")
        attendre { surLeTelephone().first { it.id == "p" }.places.isEmpty() }
        toucher("Une par une")
        toucherPlace(casier, Place(casier.id, 1, 2))
        attendre { surLeTelephone().first { it.id == "p" }.places == listOf(Place(casier.id, 1, 2)) }
        assertEquals("Cave du salon, rangée 2", surLeTelephone().first { it.id == "p" }.emplacement)
        toucher("Terminé")
        regle.onNode(hasSetTextAction()).performTextInput("lynch")
        regle.onNodeWithText("1 bouteille en vert, 1 sans place.").assertIsDisplayed()

        regle.runOnIdle { vm.sortir("p", fr.fredo.vin.core.MotifSortie.BUE, "", null, Place(casier.id, 1, 2)) }
        attendre { surLeTelephone().first { it.id == "p" }.quantite == 1 }
        assertTrue(surLeTelephone().first { it.id == "p" }.places.isEmpty())
        assertEquals(chablis, surLeTelephone().first { it.id == "c" })
    }

    @Test fun `les quatre onglets s'ouvrent`() {
        toucher("Statistiques")
        regle.onNodeWithText("bouteilles").assertIsDisplayed()
        toucher("Cave 3D")
        regle.onNodeWithText("Construire ma cave").assertIsDisplayed()
        toucher("Mets & vins")
        regle.onNodeWithText("Quel vin pour ton plat ?").assertIsDisplayed()
        regle.onNode(hasSetTextAction()).performTextInput("gigot")
        attendre { regle.onAllNodesWithText("Dans ta cave").fetchSemanticsNodes().isNotEmpty() }
        toucher("Ma cave")
        regle.onNodeWithText("Château Lynch-Bages").assertIsDisplayed()
    }
}
