package fr.fredo.vin

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Reconnaissance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Year
import java.util.UUID

sealed interface Ecran {
    data object Cave : Ecran
    data class Lecture(val photo: Bitmap) : Ecran
    /** Après la 1re photo : on propose la contre-étiquette pour fiabiliser la lecture. */
    data class DeuxiemePhoto(val photo: Bitmap, val jpeg: ByteArray, val lignes: List<String>) : Ecran
    /** Fiche d'une bouteille : nouvelle (après un scan) ou déjà en cave. */
    data class Fiche(val bouteille: BouteilleCave, val nouvelle: Boolean, val jpeg: ByteArray? = null) : Ecran
    data class Erreur(val message: String) : Ecran
}

class VinViewModel(app: Application) : AndroidViewModel(app) {
    private val depot = DepotCave(app)
    val anneeCourante: Int = Year.now().value

    private val _cave = MutableStateFlow<List<BouteilleCave>>(emptyList())
    val cave: StateFlow<List<BouteilleCave>> = _cave

    private val _ecran = MutableStateFlow<Ecran>(Ecran.Cave)
    val ecran: StateFlow<Ecran> = _ecran

    /** Nouvelle version trouvée sur GitHub (null si l'appli est à jour). */
    private val _maj = MutableStateFlow<NouvelleVersion?>(null)
    val maj: StateFlow<NouvelleVersion?> = _maj

    /** Message court sur la mise à jour (vérification, téléchargement, erreur). */
    private val _infoMaj = MutableStateFlow<String?>(null)
    val infoMaj: StateFlow<String?> = _infoMaj

    fun verifierMiseAJour(manuel: Boolean) {
        viewModelScope.launch {
            if (manuel) _infoMaj.value = "Recherche d'une mise à jour…"
            try {
                val v = withContext(Dispatchers.IO) { MiseAJour.verifier() }
                _maj.value = v
                _infoMaj.value = if (v == null && manuel) "L'appli est à jour (version ${BuildConfig.VERSION_NAME})." else null
            } catch (e: Exception) {
                _infoMaj.value = if (manuel) "Vérification impossible : ${e.message}" else null
            }
        }
    }

    fun installerMiseAJour() {
        val v = _maj.value ?: return
        viewModelScope.launch {
            _infoMaj.value = "Téléchargement de la version ${v.numero}…"
            try {
                val apk = withContext(Dispatchers.IO) { MiseAJour.telecharger(getApplication(), v) }
                _infoMaj.value = null
                MiseAJour.installer(getApplication(), apk)
            } catch (e: Exception) {
                _infoMaj.value = "Téléchargement impossible : ${e.message}"
            }
        }
    }

    fun effacerInfoMaj() { _infoMaj.value = null }

    init {
        verifierMiseAJour(manuel = false)
        viewModelScope.launch {
            _cave.value = withContext(Dispatchers.IO) { runCatching { depot.charger() }.getOrDefault(emptyList()) }
        }
    }

    fun allerALaCave() { _ecran.value = Ecran.Cave }

    fun ouvrir(b: BouteilleCave) { _ecran.value = Ecran.Fiche(b, nouvelle = false) }

    fun ficheManuelle() {
        _ecran.value = Ecran.Fiche(nouvelleBouteille(), nouvelle = true)
    }

    /** 1re photo (étiquette) : on la lit, puis on demande la contre-étiquette. */
    fun analyser(uri: Uri) {
        viewModelScope.launch {
            try {
                val (photo, jpeg) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                _ecran.value = Ecran.Lecture(photo)
                val lignes = LecteurEtiquette.lire(photo)
                _ecran.value = Ecran.DeuxiemePhoto(photo, jpeg, lignes)
            } catch (e: Exception) {
                erreurLecture(e)
            }
        }
    }

    /** 2e photo (contre-étiquette ou autre angle) ; uri nul = continuer avec une seule photo. */
    fun completer(premiere: Ecran.DeuxiemePhoto, uri: Uri?) {
        viewModelScope.launch {
            try {
                var lignes = premiere.lignes
                if (uri != null) {
                    _ecran.value = Ecran.Lecture(premiere.photo)
                    val (photo2, _) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                    lignes = lignes + LecteurEtiquette.lire(photo2)
                }
                val id = Reconnaissance.identifier(lignes, anneeCourante)
                val brouillon = nouvelleBouteille().copy(
                    producteur = id.producteur,
                    appellationId = id.appellation?.id,
                    millesime = id.millesime,
                    texteLu = id.texteLu,
                )
                _ecran.value = Ecran.Fiche(brouillon, nouvelle = true, jpeg = premiere.jpeg)
            } catch (e: Exception) {
                erreurLecture(e)
            }
        }
    }

    private fun erreurLecture(e: Exception) {
        _ecran.value = Ecran.Erreur("Je n'ai pas réussi à lire la photo (${e.message ?: e.javaClass.simpleName}). Réessaie avec l'étiquette bien à plat et éclairée.")
    }

    /** Ajoute une nouvelle bouteille ou enregistre les modifications d'une bouteille existante. */
    fun enregistrer(fiche: Ecran.Fiche, modifiee: BouteilleCave) {
        viewModelScope.launch {
            var b = modifiee
            if (fiche.nouvelle && fiche.jpeg != null) {
                b = b.copy(photo = withContext(Dispatchers.IO) { Photos.enregistrer(getApplication(), b.id, fiche.jpeg) })
            }
            val existe = _cave.value.any { it.id == b.id }
            mettreAJour(if (existe) _cave.value.map { if (it.id == b.id) b else it } else _cave.value + b)
            _ecran.value = Ecran.Cave
        }
    }

    fun changerQuantite(id: String, delta: Int) {
        mettreAJour(_cave.value.map { if (it.id == id) it.copy(quantite = maxOf(0, it.quantite + delta)) else it })
    }

    fun supprimer(b: BouteilleCave) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { Photos.supprimer(b.photo) }
            mettreAJour(_cave.value.filterNot { it.id == b.id })
            _ecran.value = Ecran.Cave
        }
    }

    private fun mettreAJour(nouvelle: List<BouteilleCave>) {
        _cave.value = nouvelle
        viewModelScope.launch(Dispatchers.IO) { depot.sauver(nouvelle) }
    }

    private fun nouvelleBouteille() = BouteilleCave(
        id = UUID.randomUUID().toString(), ajouteeLe = System.currentTimeMillis(), photo = null,
        producteur = "", appellationId = null, millesime = null, quantite = 1,
    )
}
