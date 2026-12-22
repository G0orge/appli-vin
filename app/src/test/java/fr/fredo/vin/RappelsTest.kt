package fr.fredo.vin

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.app.job.JobScheduler
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.fredo.vin.core.Alertes
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.ui.EcranPrincipal
import fr.fredo.vin.ui.ThemeVin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.LocalDateTime
import java.time.Year

/** Prévenir quand un vin est à boire : la notification, et le bandeau de Ma cave. */
@RunWith(RobolectricTestRunner::class)
class RappelsTest {
    @get:Rule val regle = createComposeRule()

    private val app: Application = RuntimeEnvironment.getApplication()
    private val gestion = app.getSystemService(NotificationManager::class.java)
    private val annee = Year.now().value

    private fun vin(id: String, des: Int, avant: Int) = BouteilleCave(id = id, ajouteeLe = 1, photo = null,
        producteur = "Domaine $id", appellationId = null, millesime = annee - 8, quantite = 1, boireDes = des, boireAvant = avant)
    private val aBoire = vin("Pressé", annee - 5, annee + 1)
    private val apogee = vin("Prêt", annee, annee + 3)
    private val aGarder = vin("Jeune", annee + 5, annee + 20)

    @Before fun preparer() {
        DepotCave(app).sauver(listOf(aBoire, apogee, aGarder))
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun a(annee: Int, heure: Int) = LocalDateTime.of(annee, 1, 2, heure, 0)
    private fun textes() = shadowOf(gestion).allNotifications.map { it.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString() }

    @Test fun `une seule notification par an, jamais la nuit`() {
        Rappels.verifier(app, a(annee, 3))
        assertEquals(0, textes().size)
        Rappels.verifier(app, a(annee, 10))
        assertEquals(listOf("1 vin à boire bientôt : Domaine Pressé ${annee - 8}\n1 vin arrive à son apogée cette année : Domaine Prêt ${annee - 8}"), textes())
        gestion.cancelAll()
        Rappels.verifier(app, a(annee, 16))
        assertEquals(0, textes().size)
        Rappels.verifier(app, a(annee + 1, 10))
        assertEquals(listOf("1 vin à boire bientôt : Domaine Pressé ${annee - 8}"), textes())
    }

    @Test fun `sans autorisation rien n'est envoyé ni oublié`() {
        shadowOf(gestion).setNotificationsEnabled(false)
        Rappels.verifier(app, a(annee, 10))
        assertEquals(0, textes().size)
        shadowOf(gestion).setNotificationsEnabled(true)
        Rappels.verifier(app, a(annee, 10))
        assertEquals(1, textes().size)
    }

    @Test fun `une cave illisible n'est ni signalée ni modifiée`() {
        val fichier = File(app.filesDir, "cave.json").apply { writeText("[{CASSE") }
        Rappels.verifier(app, a(annee, 10))
        assertEquals(0, textes().size)
        assertEquals("[{CASSE", fichier.readText())
    }

    @Test fun `la vérification est programmée une seule fois`() {
        Rappels.programmer(app)
        Rappels.programmer(app)
        val taches = app.getSystemService(JobScheduler::class.java).allPendingJobs
        assertEquals(1, taches.size)
        assertEquals(true, taches.single().isPersisted)
    }

    @Test fun `le bandeau filtre la cave, se ferme, et évite la notification en double`() {
        val vm = VinViewModel(app)
        regle.setContent { ThemeVin { EcranPrincipal(vm) } }
        regle.waitUntil(10_000) { vm.cave.value.size == 3 }
        regle.onNodeWithText("1 vin arrive à son apogée cette année", substring = true).assertExists()
        regle.onNodeWithText("1 vin à boire bientôt", substring = true).performClick()
        regle.waitUntil(10_000) { regle.onAllNodesWithText("Domaine Prêt").fetchSemanticsNodes().isEmpty() }
        assertNotNull(vm.filtre.value)
        vm.effacerFiltre()
        regle.waitForIdle()
        regle.onNode(hasContentDescription("Fermer jusqu'à l'an prochain")).performClick()
        regle.onNodeWithText("1 vin à boire bientôt", substring = true).assertDoesNotExist()
        assertEquals(0, VinViewModel(app).alertes(listOf(aBoire, apogee)).size)
        assertEquals(2, Alertes.pour(vm.cave.value, annee).size)
        Rappels.verifier(app, a(annee, 10))
        assertEquals(0, textes().size)
    }
}
