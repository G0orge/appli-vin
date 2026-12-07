package fr.fredo.vin

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.UnauthorizedException
import fr.fredo.vin.core.AnalyseImpossible
import fr.fredo.vin.core.AnalyseVin
import fr.fredo.vin.core.AnalyseurEtiquette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Etat {
    data object Accueil : Etat
    data class EnCours(val photo: Bitmap) : Etat
    data class Resultat(val photo: Bitmap, val analyse: AnalyseVin) : Etat
    data class Erreur(val message: String) : Etat
}

class VinViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("reglages", Context.MODE_PRIVATE)

    private val _etat = MutableStateFlow<Etat>(Etat.Accueil)
    val etat: StateFlow<Etat> = _etat

    private val _cleApi = MutableStateFlow(prefs.getString("cle_api", "").orEmpty())
    val cleApi: StateFlow<String> = _cleApi

    fun enregistrerCle(cle: String) {
        prefs.edit().putString("cle_api", cle.trim()).apply()
        _cleApi.value = cle.trim()
    }

    fun recommencer() { _etat.value = Etat.Accueil }

    fun analyser(uri: Uri) {
        val cle = _cleApi.value
        if (cle.isBlank()) {
            _etat.value = Etat.Erreur("Ajoute d'abord ta clé API Anthropic dans les réglages.")
            return
        }
        viewModelScope.launch {
            try {
                val (photo, jpeg) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                _etat.value = Etat.EnCours(photo)
                val analyse = withContext(Dispatchers.IO) { AnalyseurEtiquette(cle).analyser(jpeg) }
                _etat.value = Etat.Resultat(photo, analyse)
            } catch (e: UnauthorizedException) {
                _etat.value = Etat.Erreur("Clé API refusée. Vérifie-la dans les réglages.")
            } catch (e: AnalyseImpossible) {
                _etat.value = Etat.Erreur(e.message ?: "Analyse impossible.")
            } catch (e: AnthropicServiceException) {
                _etat.value = Etat.Erreur("Le service d'analyse a répondu une erreur (${e.statusCode()}). Réessaie dans un instant.")
            } catch (e: Exception) {
                _etat.value = Etat.Erreur("Problème : ${e.message ?: e.javaClass.simpleName}. Vérifie ta connexion.")
            }
        }
    }
}
