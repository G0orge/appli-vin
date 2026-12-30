package fr.fredo.vin

import android.os.Looper
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.robolectric.Shadows.shadowOf

/**
 * Attend une condition, 60 s au plus : le tout premier écran, à froid, prend près de 10 s sur une machine chargée.
 *
 * Sous Robolectric, `waitUntil` ne traite pas les messages du fil principal. Une cave lue en arrière-plan un peu trop tard
 * n'arrivait alors jamais à l'écran, et le test échouait au hasard : on traite donc ces messages à chaque essai.
 */
fun ComposeContentTestRule.attendre(condition: () -> Boolean) = waitUntil(60_000) {
    shadowOf(Looper.getMainLooper()).idle()
    condition()
}
