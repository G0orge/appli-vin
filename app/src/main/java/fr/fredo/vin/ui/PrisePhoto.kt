package fr.fredo.vin.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import fr.fredo.vin.Photos

/** Deux façons d'obtenir une photo : l'appareil photo ou la galerie. */
class PrisePhoto(val appareil: () -> Unit, val galerie: () -> Unit)

/**
 * Prépare l'appareil photo et la galerie ; [onPhoto] reçoit la photo choisie.
 * L'adresse de la photo en cours est sauvegardée : si Android ferme l'appli pendant la prise de vue
 * (fréquent sur les téléphones qui manquent de mémoire), la photo n'est pas perdue au retour.
 */
@Composable
fun rememberPrisePhoto(onPhoto: (Uri) -> Unit): PrisePhoto {
    val context = LocalContext.current
    val action by rememberUpdatedState(onPhoto)
    var uriEnCours by rememberSaveable { mutableStateOf<Uri?>(null) }
    val appareil = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) uriEnCours?.let { action(it) }
    }
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { action(it) }
    }
    return PrisePhoto(
        appareil = { Photos.nouvelleUri(context).also { uriEnCours = it; appareil.launch(it) } },
        galerie = { galerie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    )
}
