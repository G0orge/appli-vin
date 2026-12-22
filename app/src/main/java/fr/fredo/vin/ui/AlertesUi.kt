package fr.fredo.vin.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import fr.fredo.vin.Rappels
import fr.fredo.vin.VinViewModel
import fr.fredo.vin.core.Alertes
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.TypeAlerte

/** État des notifications, et de quoi les demander. */
class Notifications(val autorisees: Boolean, val demander: () -> Unit)

/** Android 13 et plus : l'utilisateur doit accepter. S'il a déjà refusé, seuls les réglages du téléphone permettent de changer d'avis. */
@Composable
fun rememberNotifications(vm: VinViewModel): Notifications {
    val contexte = LocalContext.current
    var autorisees by remember { mutableStateOf(Rappels.autorises(contexte)) }
    // Au retour des réglages du téléphone.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { autorisees = Rappels.autorises(contexte) }
    val demande = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { oui ->
        autorisees = Rappels.autorises(contexte)
        if (autorisees) vm.notificationsAcceptees()
        // Refus définitif : Android n'affiche plus la question, on ouvre les réglages.
        else if (!oui && contexte.activite()?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == false) reglages(contexte)
    }
    return Notifications(autorisees) {
        if (Build.VERSION.SDK_INT >= 33) demande.launch(Manifest.permission.POST_NOTIFICATIONS) else reglages(contexte)
    }
}

private fun reglages(c: Context) = c.startActivity(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, c.packageName),
)

private tailrec fun Context.activite(): Activity? = this as? Activity ?: (this as? ContextWrapper)?.baseContext?.activite()

/** Vins à boire bientôt ou qui arrivent à leur apogée : une ligne par sujet, à toucher pour voir lesquels. */
@Composable
fun BandeauAlertes(vm: VinViewModel, cave: List<BouteilleCave>) {
    val alertes = vm.alertes(cave)
    if (alertes.isEmpty()) return
    LaunchedEffect(alertes) { vm.alertesAffichees(alertes) }
    val notifications = rememberNotifications(vm)
    Surface(
        shape = MaterialTheme.shapes.small, color = Color.White, contentColor = Encre,
        border = BorderStroke(1.dp, Color(0xFFE2D9D2)), modifier = Modifier.fillMaxWidth(),
    ) {
        Row {
            Column(Modifier.weight(1f)) {
                alertes.groupBy { it.type }.forEach { (type, l) ->
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) {
                            vm.voirDansLaCave(type.libelle) { Alertes.type(it, vm.anneeCourante) == type }
                        }.heightIn(min = 48.dp).padding(start = 14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val phase = if (type == TypeAlerte.A_BOIRE) Phase.DECLIN else Phase.APOGEE
                        Box(Modifier.size(10.dp).background(phase.couleur, CircleShape))
                        Text("${type.phrase(l.size)}  ›", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (!notifications.autorisees) TextButton(
                    onClick = notifications.demander, contentPadding = PaddingValues(horizontal = 14.dp),
                ) { Text("Me prévenir par une notification", color = Encre, fontWeight = FontWeight.Bold) }
            }
            IconButton(onClick = { vm.fermerAlertes(alertes) }) {
                Icon(Icons.Outlined.Close, contentDescription = "Fermer jusqu'à l'an prochain", modifier = Modifier.size(18.dp))
            }
        }
    }
}
