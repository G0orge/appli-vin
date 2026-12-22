package fr.fredo.vin

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.fredo.vin.core.AVerifier
import fr.fredo.vin.core.Alerte
import fr.fredo.vin.core.Alertes
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Casier
import fr.fredo.vin.core.Casiers
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.Domaines
import fr.fredo.vin.core.FiltreGarde
import fr.fredo.vin.core.MotifSortie
import fr.fredo.vin.core.Place
import fr.fredo.vin.core.SortieCave
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.Identification
import fr.fredo.vin.core.Producteurs
import fr.fredo.vin.core.Reconnaissance
import fr.fredo.vin.core.VinsConnus
import fr.fredo.vin.core.aVerifier
import fr.fredo.vin.core.cepagesReconnus
import fr.fredo.vin.core.degreOuBase
import fr.fredo.vin.core.nomAvecCuvee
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
    data class DeuxiemePhoto(
        val photo: Bitmap, val jpeg: ByteArray, val lecture: TexteEtiquette,
        /** Numéro de la prochaine photo : 2 = autre côté de l'étiquette, 3 = contre-étiquette. */
        val numero: Int = 2,
        /** Lignes lues sur chaque photo, pour recoller un nom coupé en deux sur une bouteille ronde. */
        val parPhoto: List<List<String>> = emptyList(),
    ) : Ecran
    /** Fiche d'une bouteille : nouvelle (après un scan) ou déjà en cave. */
    data class Fiche(
        val bouteille: BouteilleCave,
        val nouvelle: Boolean,
        val jpeg: ByteArray? = null,
        val autresNoms: List<String> = emptyList(),
        val codeBarres: String? = null,
        val aVerifier: AVerifier = AVerifier(),
    ) : Ecran
    data class Erreur(val message: String) : Ecran
    /** Recherche inversée : quel vin avec mon plat ? */
    data object Accords : Ecran
    /** Statistiques de la cave : jeunesse, maturité, apogée, déclin. */
    data object Stats : Ecran
    /** Les casiers en 3D, chaque bouteille à sa place. */
    data object Cave3D : Ecran
}

/** Ce que l'on regarde ou range dans l'écran « Cave en 3D ». */
class EtatCave3D {
    var casier by mutableStateOf<String?>(null)
    var recherche by mutableStateOf("")
    var filtre by mutableStateOf<FiltreGarde?>(null)
    /** Bouteille touchée : elle sort de son rang, et tout son vin passe au vert. */
    var choisie by mutableStateOf<Place?>(null)
    /** Vin dont on range les bouteilles : toutes à la fois à partir de la place touchée, ou une par une. */
    var aPlacer by mutableStateOf<String?>(null)
    var uneParUne by mutableStateOf(false)
    /** Bouteilles que l'on vient de ranger d'un coup, tant qu'on peut encore annuler ; [lotVin] : leur vin, s'il est seul. */
    var lot by mutableStateOf<Set<Place>>(emptySet())
    var lotVin by mutableStateOf<String?>(null)
    var deplacement by mutableStateOf(false)
    /** Casier en construction ou en modification. */
    var brouillon by mutableStateOf<Casier?>(null)

    fun reposer() { choisie = null; aPlacer = null; uneParUne = false; lot = emptySet(); lotVin = null; deplacement = false }
}

class VinViewModel(app: Application) : AndroidViewModel(app) {
    private val depot = DepotCave(app)
    /** Une seule écriture à la fois, dans l'ordre des modifications : la dernière version de la cave gagne toujours. */
    private val ecriture = Dispatchers.IO.limitedParallelism(1)
    val anneeCourante: Int = Year.now().value

    private val _cave = MutableStateFlow<List<BouteilleCave>>(emptyList())
    val cave: StateFlow<List<BouteilleCave>> = _cave

    /** Casiers construits par l'utilisateur, pour la cave en 3D. */
    private val _casiers = MutableStateFlow<List<Casier>>(emptyList())
    val casiers: StateFlow<List<Casier>> = _casiers

    /** Action du bouton 💾 de la barre du haut (fiche en mode édition), null s'il n'y a rien à enregistrer. */
    var actionEnregistrer by mutableStateOf<(() -> Unit)?>(null)

    /** Action du bouton ✏️ Modifier de la barre du haut (fiche verrouillée). */
    var actionModifier by mutableStateOf<(() -> Unit)?>(null)

    private val _ecran = MutableStateFlow<Ecran>(Ecran.Cave)
    val ecran: StateFlow<Ecran> = _ecran

    /** Nouvelle version trouvée sur GitHub (null si l'appli est à jour). */
    private val _maj = MutableStateFlow<NouvelleVersion?>(null)
    val maj: StateFlow<NouvelleVersion?> = _maj

    /** Message court sur la mise à jour (vérification, téléchargement, erreur). */
    private val _infoMaj = MutableStateFlow<String?>(null)
    val infoMaj: StateFlow<String?> = _infoMaj

    /** Téléchargement de la nouvelle version en cours (le bouton « Mettre à jour » affiche l'attente). */
    private val _telechargementMaj = MutableStateFlow(false)
    val telechargementMaj: StateFlow<Boolean> = _telechargementMaj
    private var derniereVerification = 0L

    /** À chaque retour dans l'appli : nouvelle vérification, au plus toutes les 10 minutes. */
    fun verifierAuRetour() {
        val maintenant = System.currentTimeMillis()
        if (_maj.value != null || maintenant - derniereVerification < 10 * 60 * 1000) return
        verifierMiseAJour(manuel = false)
    }

    fun verifierMiseAJour(manuel: Boolean) {
        derniereVerification = System.currentTimeMillis()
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
        if (_telechargementMaj.value) return
        viewModelScope.launch {
            _telechargementMaj.value = true
            annoncer("Téléchargement de la version ${v.numero}…")
            try {
                val apk = withContext(Dispatchers.IO) { MiseAJour.telecharger(getApplication(), v) }
                _infoMaj.value = null
                MiseAJour.installer(getApplication(), apk)
            } catch (e: Exception) {
                _infoMaj.value = "Téléchargement impossible : ${e.message}"
                annoncer(_infoMaj.value)
            } finally {
                _telechargementMaj.value = false
            }
        }
    }

    fun effacerInfoMaj() { _infoMaj.value = null }

    /** Message bref à l'écran, visible quel que soit l'onglet ouvert (sauvegarde lancée depuis le menu ⋮). */
    private fun annoncer(texte: String?) {
        texte?.let { android.widget.Toast.makeText(getApplication(), it, android.widget.Toast.LENGTH_LONG).show() }
    }

    // ------------------------------------------------ Sauvegarde de la cave (fichier .zip choisi par l'utilisateur)

    private val preferences = app.getSharedPreferences("reglages", android.content.Context.MODE_PRIVATE)

    /** Ma cave sur une ligne par vin, au choix ; retenu d'une ouverture à l'autre. */
    var vueCompacte by mutableStateOf(preferences.getBoolean("vueCompacte", false))
        private set

    fun choisirVueCompacte(compacte: Boolean) {
        vueCompacte = compacte
        preferences.edit().putBoolean("vueCompacte", compacte).apply()
    }

    // ------------------------------------------------ Vins à boire bientôt ou qui arrivent à leur apogée

    /** Alertes que l'utilisateur a fermées : elles ne reviennent que l'année suivante. */
    private var alertesFermees by mutableStateOf(preferences.getStringSet("alertesFermees", null).orEmpty())

    fun alertes(cave: List<BouteilleCave>): List<Alerte> = Alertes.nouvelles(cave, anneeCourante, alertesFermees)

    fun fermerAlertes(alertes: List<Alerte>) {
        alertesFermees = Alertes.retenir(alertesFermees, alertes, anneeCourante)
        preferences.edit().putStringSet("alertesFermees", alertesFermees).apply()
    }

    /** Vues à l'écran : pas besoin d'envoyer en plus une notification. */
    fun alertesAffichees(alertes: List<Alerte>) = Rappels.retenir(getApplication(), alertes, anneeCourante)

    /** Notifications tout juste acceptées : la première montre à quoi elles ressemblent. */
    fun notificationsAcceptees() {
        Rappels.notifier(getApplication(), Alertes.pour(_cave.value, anneeCourante))
        annoncer("C'est noté : je te préviendrai quand un vin sera à boire.")
    }

    private val _derniereSauvegarde = MutableStateFlow(preferences.getLong("derniereSauvegarde", 0L).takeIf { it > 0 })
    /** Date (en millisecondes) de la dernière sauvegarde réussie, null s'il n'y en a jamais eu. */
    val derniereSauvegarde: StateFlow<Long?> = _derniereSauvegarde

    fun sauvegarder(destination: Uri) {
        viewModelScope.launch {
            _infoMaj.value = "Sauvegarde en cours…"
            try {
                val n = withContext(Dispatchers.IO) { Sauvegarde.exporter(getApplication(), depot, _cave.value, _casiers.value, destination) }
                val maintenant = System.currentTimeMillis()
                preferences.edit().putLong("derniereSauvegarde", maintenant).apply()
                _derniereSauvegarde.value = maintenant
                _infoMaj.value = "Cave sauvegardée : $n vin${if (n > 1) "s" else ""} avec leurs photos."
                annoncer(_infoMaj.value)
            } catch (e: Exception) {
                _infoMaj.value = "Sauvegarde impossible : ${e.message ?: e.javaClass.simpleName}"
                annoncer(_infoMaj.value)
            }
        }
    }

    /** Remplace la cave par celle de la sauvegarde ; la cave actuelle est d'abord copiée (cave-avant-restauration). */
    fun restaurer(source: Uri) {
        if (!caveLue()) return
        viewModelScope.launch {
            _infoMaj.value = "Restauration en cours…"
            try {
                val lue = withContext(Dispatchers.IO) {
                    val lue = Sauvegarde.importer(getApplication(), depot, source)
                    depot.copieDeSecours()
                    lue.casiers?.let(depot::sauverCasiers)
                    lue
                }
                val cave = lue.cave
                lue.casiers?.let { _casiers.value = it }
                mettreAJour(cave)
                _infoMaj.value = "Cave restaurée : ${cave.size} vin${if (cave.size > 1) "s" else ""}."
                annoncer(_infoMaj.value)
            } catch (e: Exception) {
                _infoMaj.value = "Restauration impossible : ${e.message ?: e.javaClass.simpleName}. Ta cave n'a pas été modifiée."
                annoncer(_infoMaj.value)
            }
        }
    }

    /** Versions précédentes de la cave, gardées automatiquement dans l'appli. */
    suspend fun versions(): List<DepotCave.Version> = withContext(ecriture) { depot.versions() }

    /** Remet une version précédente ; la cave actuelle est d'abord copiée, on peut donc y revenir. */
    fun revenirA(version: DepotCave.Version) {
        if (!caveLue()) return
        viewModelScope.launch {
            try {
                val cave = withContext(ecriture) {
                    val lue = depot.lireVersion(version.copie)
                    depot.copieDeSecours()
                    lue
                }
                mettreAJour(cave)
                _infoMaj.value = "Cave remise à la version du ${dateEtHeure(version.copie.date)}."
            } catch (e: Exception) {
                _infoMaj.value = "Retour impossible : ${e.message ?: e.javaClass.simpleName}. Ta cave n'a pas été modifiée."
            }
            annoncer(_infoMaj.value)
        }
    }

    /** Tant que la cave du téléphone n'a pas été lue, rien n'est enregistré : on risquerait de l'écraser. */
    private var caveChargee = false

    /** Problème de lecture de la cave au démarrage : une fenêtre à part, qui reste jusqu'à ce qu'on la ferme. */
    private val _messageCave = MutableStateFlow<String?>(null)
    val messageCave: StateFlow<String?> = _messageCave

    fun effacerMessageCave() { _messageCave.value = null }

    private fun caveLue(): Boolean {
        if (!caveChargee) annoncer("Ta cave n'a pas encore pu être lue : ferme l'appli puis rouvre-la.")
        return caveChargee
    }

    init {
        // Domaines et cuvées connus (X-Wines) : chargés en arrière-plan, utilisés dès le premier scan.
        viewModelScope.launch(Dispatchers.IO) {
            if (!VinsConnus.charge) runCatching {
                VinsConnus.charger(app.assets.open("vins-connus.tsv").bufferedReader().use { it.readText() })
            }
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) { Photos.nettoyerPrises(getApplication()) }
            try {
                _casiers.value = withContext(ecriture) { depot.casiers() }
                val lu = withContext(ecriture) { depot.charger() }
                _cave.value = lu.cave
                caveChargee = true
                val n = lu.cave.size
                if (lu.remise) _messageCave.value = "Ta cave était abîmée : j'ai remis la dernière copie automatique" +
                    lu.copie?.let { " (${dateEtHeure(it.date)})" }.orEmpty() + ", avec $n vin${if (n > 1) "s" else ""}. Vérifie tes derniers ajouts."
                if (lu.perdue) _messageCave.value = "Ta cave n'a pas pu être lue et aucune copie n'est disponible. " +
                    "Le fichier est gardé de côté. Tu peux restaurer une sauvegarde depuis le menu."
            } catch (e: Exception) {
                _messageCave.value = "Ta cave n'a pas pu être lue (${e.message ?: e.javaClass.simpleName}). Ferme l'appli puis rouvre-la : rien n'a été effacé."
            }
        }
    }

    fun allerALaCave() { oublierPhotos(); _ecran.value = Ecran.Cave }

    fun ouvrir(b: BouteilleCave) { oublierPhotos(); _ecran.value = Ecran.Fiche(b, nouvelle = false) }

    fun ouvrirAccords() { _ecran.value = Ecran.Accords }

    /** Retour de la fiche : vers l'écran d'où on vient (recherche par plat, statistiques), sinon vers la cave. */
    private var origine: Ecran? = null

    fun ouvrirDepuisAccords(b: BouteilleCave) { ouvrir(b); origine = Ecran.Accords }

    fun ouvrirDepuisStats(b: BouteilleCave) { ouvrir(b); origine = Ecran.Stats }

    fun ouvrirStats() { _ecran.value = Ecran.Stats }

    fun ouvrirCave3D() { _ecran.value = Ecran.Cave3D }

    fun ouvrirDepuisCave3D(b: BouteilleCave) { ouvrir(b); origine = Ecran.Cave3D }

    /** État de l'écran « Cave en 3D », gardé quand on passe par une fiche ou un autre onglet. */
    val vue3D = EtatCave3D()

    /** Depuis une fiche : retrouver ce vin dans la cave en 3D, ou lui donner une place. */
    fun montrerDansCave3D(b: BouteilleCave) {
        val place = _casiers.value.firstNotNullOfOrNull { c -> Casiers.occupants(_cave.value, c).entries.firstOrNull { it.value.id == b.id }?.key }
        vue3D.reposer()
        vue3D.recherche = ""
        vue3D.filtre = null
        vue3D.brouillon = null
        if (place != null) { vue3D.casier = place.casier; vue3D.choisie = place } else vue3D.aPlacer = b.id
        origine = null
        oublierPhotos()
        ouvrirCave3D()
    }

    /** Filtre posé depuis les Statistiques (« À boire », une couleur, une région…) et affiché dans Ma cave. */
    class FiltreCave(val libelle: String, val garder: (BouteilleCave) -> Boolean)
    private val _filtre = MutableStateFlow<FiltreCave?>(null)
    val filtre: StateFlow<FiltreCave?> = _filtre

    /** Ouvre Ma cave avec seulement les bouteilles choisies ([garder] null : toute la cave). */
    fun voirDansLaCave(libelle: String, garder: ((BouteilleCave) -> Boolean)?) {
        _filtre.value = garder?.let { FiltreCave(libelle, it) }
        allerALaCave()
    }

    fun effacerFiltre() { _filtre.value = null }

    /** Posée par la fiche quand elle contient une saisie non enregistrée : demande quoi en faire avant de quitter. */
    var demanderAvantDeQuitter by mutableStateOf<(() -> Unit)?>(null)

    /** « ‹ Retour » et geste de retour du téléphone : ne quitte jamais une saisie en cours sans prévenir. */
    fun retourOuDemander() { demanderAvantDeQuitter?.invoke() ?: retour() }

    fun retour() {
        val o = origine
        origine = null
        if (_ecran.value is Ecran.Fiche && o != null) { oublierPhotos(); _ecran.value = o }
        else allerALaCave()
    }

    fun ficheManuelle() {
        oublierPhotos()
        _ecran.value = Ecran.Fiche(nouvelleBouteille(), nouvelle = true)
    }

    /** 1re photo (étiquette) : on la lit, puis on demande la contre-étiquette. */
    fun analyser(uri: Uri) {
        oublierPhotos()
        viewModelScope.launch {
            try {
                val (photo, jpeg) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                _ecran.value = Ecran.Lecture(photo)
                val lecture = LecteurEtiquette.lire(photo)
                _ecran.value = Ecran.DeuxiemePhoto(photo, jpeg, lecture, numero = 2, parPhoto = listOf(lecture.lignes))
            } catch (e: Exception) {
                erreurLecture(e)
            }
        }
    }

    /** 2e photo (contre-étiquette ou autre angle) ; uri nul = continuer avec une seule photo. */
    fun completer(premiere: Ecran.DeuxiemePhoto, uri: Uri?) {
        viewModelScope.launch {
            try {
                var etape = premiere
                if (uri != null) {
                    _ecran.value = Ecran.Lecture(premiere.photo)
                    val (photo2, _) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                    val l2 = LecteurEtiquette.lire(photo2)
                    etape = premiere.copy(
                        lecture = TexteEtiquette(premiere.lecture.lignes + l2.lignes, premiere.lecture.codesBarres + l2.codesBarres),
                        numero = premiere.numero + 1,
                        parPhoto = premiere.parPhoto + listOf(l2.lignes),
                    )
                    // Après l'autre côté de l'étiquette, on propose encore la contre-étiquette.
                    if (premiere.numero == 2) { _ecran.value = etape; return@launch }
                }
                // Nom coupé en deux sur une bouteille ronde : on recolle les deux côtés, en tête de lecture.
                val recolles = if (etape.parPhoto.size >= 2) Reconnaissance.recollerPhotos(etape.parPhoto[0], etape.parPhoto[1]) else emptyList()
                var lignes = recolles + etape.lecture.lignes
                val codes = etape.lecture.codesBarres
                // Code-barres connu d'Open Food Facts (gratuit, sans clé) : son nom passe en tête de la lecture.
                codes.firstOrNull()?.let { code ->
                    val connus = withContext(Dispatchers.IO) { PhotoInternet.nomParCodeBarres(code) }
                    if (connus.isNotEmpty()) lignes = connus + lignes
                }
                val id = Reconnaissance.identifier(lignes, anneeCourante, nomsConnus())
                val brouillon = nouvelleBouteille().copy(
                    producteur = id.nomAvecCuvee(),
                    appellationId = id.appellation?.id,
                    millesime = id.millesime,
                    texteLu = id.texteLu,
                    degre = id.degreOuBase(),
                    cepagesPerso = id.cepagesReconnus(),
                    secondVin = Garde.estSecondVin(id.nomAvecCuvee() + " " + id.texteLu),
                    contenance = id.contenance ?: "75 cl",
                ).let { b ->
                    // Domaine déjà dans la cave : on reprend ce qui a été noté sur lui.
                    b.copy(notesDomaine = Domaines.infosConnues(_cave.value, b)?.notesDomaine.orEmpty())
                }
                val fiche = Ecran.Fiche(brouillon, nouvelle = true, jpeg = premiere.jpeg,
                    autresNoms = id.autresNoms, codeBarres = codes.firstOrNull(), aVerifier = id.aVerifier())
                _ecran.value = fiche
                chercherPhoto(fiche.codeBarres, brouillon.producteur, id.appellation?.nom, automatique = true)
            } catch (e: Exception) {
                erreurLecture(e)
            }
        }
    }

    // ------------------------------------------------ Relancer l'identification depuis la fiche

    private val _reidentification = MutableStateFlow<Identification?>(null)
    /** Résultat d'une nouvelle identification, à reporter dans la fiche en cours d'édition. */
    val reidentification: StateFlow<Identification?> = _reidentification
    private val _reidentificationEnCours = MutableStateFlow(false)
    val reidentificationEnCours: StateFlow<Boolean> = _reidentificationEnCours

    /**
     * Relance la reconnaissance : avec une nouvelle photo (qui remplacera l'ancienne à l'enregistrement),
     * ou, sans photo, en relisant le texte déjà lu sur l'étiquette et la contre-étiquette.
     */
    fun reidentifier(fiche: Ecran.Fiche, uri: Uri?) {
        viewModelScope.launch {
            _reidentificationEnCours.value = true
            _infoPhoto.value = null
            try {
                val lignes = if (uri != null) {
                    val (photo, jpeg) = withContext(Dispatchers.IO) { Photos.preparer(getApplication(), uri) }
                    _photoChoisie.value = jpeg
                    LecteurEtiquette.lire(photo).lignes
                } else {
                    fiche.bouteille.texteLu.lines().filter { it.isNotBlank() }.ifEmpty {
                        val octets = _photoChoisie.value ?: fiche.jpeg
                        val image = withContext(Dispatchers.IO) { Photos.charger(octets, fiche.bouteille.photo, 1600) }
                        image?.let { LecteurEtiquette.lire(it).lignes } ?: emptyList()
                    }
                }
                if (lignes.isEmpty()) {
                    _infoPhoto.value = "Aucun texte à relire : reprends une photo de l'étiquette."
                } else {
                    val id = Reconnaissance.identifier(lignes, anneeCourante, nomsConnus())
                    _reidentification.value = id
                    if (id.appellation == null) _infoPhoto.value = "Appellation toujours pas reconnue : choisis-la dans la liste."
                }
            } catch (e: Exception) {
                _infoPhoto.value = "Lecture impossible (${e.message ?: e.javaClass.simpleName})."
            } finally {
                _reidentificationEnCours.value = false
            }
        }
    }

    fun reidentificationAppliquee() { _reidentification.value = null }

    /** Domaines connus + noms déjà saisis dans la cave : servent à corriger les fautes de lecture. */
    private fun nomsConnus(): List<String> = Producteurs.connus + _cave.value.map { it.producteur }

    private fun erreurLecture(e: Exception) {
        _ecran.value = Ecran.Erreur("Je n'ai pas réussi à lire la photo (${e.message ?: e.javaClass.simpleName}). Réessaie avec l'étiquette bien à plat et éclairée.")
    }

    // ------------------------------------------------ Photo trouvée sur Internet (Open Food Facts)

    private val _photoInternet = MutableStateFlow<PhotoTrouvee?>(null)
    val photoInternet: StateFlow<PhotoTrouvee?> = _photoInternet

    /** Photo choisie pour remplacer celle de l'utilisateur (octets JPEG), en attente d'enregistrement. */
    private val _photoChoisie = MutableStateFlow<ByteArray?>(null)
    val photoChoisie: StateFlow<ByteArray?> = _photoChoisie

    private val _infoPhoto = MutableStateFlow<String?>(null)
    val infoPhoto: StateFlow<String?> = _infoPhoto

    private val _rechercheEnCours = MutableStateFlow(false)
    val rechercheEnCours: StateFlow<Boolean> = _rechercheEnCours

    fun chercherPhoto(codeBarres: String?, producteur: String, appellation: String?, automatique: Boolean = false) {
        _photoInternet.value = null
        _infoPhoto.value = null
        viewModelScope.launch {
            _rechercheEnCours.value = true
            val r = withContext(Dispatchers.IO) { PhotoInternet.chercher(codeBarres, producteur, appellation) }
            _rechercheEnCours.value = false
            when (r) {
                is RecherchePhoto.Trouvee -> _photoInternet.value = r.photo
                // Après un scan, on reste discret si rien n'est trouvé ; sur demande, on explique pourquoi.
                is RecherchePhoto.Rien -> if (!automatique) _infoPhoto.value = r.raison
            }
        }
    }

    fun utiliserPhotoInternet() {
        val p = _photoInternet.value ?: return
        viewModelScope.launch {
            _infoPhoto.value = "Téléchargement de la photo…"
            _photoChoisie.value = withContext(Dispatchers.IO) { runCatching { PhotoInternet.telecharger(p.url) }.getOrNull() }
            _infoPhoto.value = if (_photoChoisie.value == null) "Téléchargement impossible." else null
            _photoInternet.value = null
        }
    }

    fun ignorerPhotoInternet() { _photoInternet.value = null }

    fun remettreMaPhoto() { _photoChoisie.value = null }

    /** En mode édition : remplace la photo par une nouvelle (appareil ou galerie). Enregistrée seulement avec « Enregistrer ». */
    fun remplacerPhoto(uri: Uri) {
        viewModelScope.launch {
            _infoPhoto.value = null
            _photoChoisie.value = withContext(Dispatchers.IO) {
                runCatching { Photos.preparer(getApplication(), uri).second }.getOrNull()
            }
            if (_photoChoisie.value == null) _infoPhoto.value = "Impossible de lire cette photo."
        }
    }

    /** Quitte l'édition sans rien enregistrer. */
    fun annulerEdition(fiche: Ecran.Fiche) {
        if (fiche.nouvelle) allerALaCave() else { oublierPhotos(); _ecran.value = Ecran.Fiche(fiche.bouteille, nouvelle = false) }
    }

    private fun oublierPhotos() {
        _photoInternet.value = null; _photoChoisie.value = null; _infoPhoto.value = null
        _reidentification.value = null
    }

    /**
     * Ajoute une nouvelle bouteille ou enregistre les modifications d'une bouteille existante.
     * [recopierDomaineSur] : autres vins du domaine qui reçoivent aussi les infos de domaine de cette bouteille.
     */
    fun enregistrer(fiche: Ecran.Fiche, modifiee: BouteilleCave, recopierDomaineSur: Set<String> = emptySet()) {
        if (!caveLue()) return
        viewModelScope.launch {
            var b = modifiee
            val jpeg = _photoChoisie.value ?: fiche.jpeg.takeIf { fiche.nouvelle }
            if (jpeg != null) {
                withContext(Dispatchers.IO) { Photos.supprimer(fiche.bouteille.photo) }
                b = b.copy(photo = withContext(Dispatchers.IO) { Photos.enregistrer(getApplication(), b.id, jpeg) })
            }
            oublierPhotos()
            val existe = _cave.value.any { it.id == b.id }
            val avecCeVin = if (existe) _cave.value.map { if (it.id == b.id) b else it } else _cave.value + b
            mettreAJour(Domaines.recopier(avecCeVin, b, recopierDomaineSur))
            // Bouteille modifiée : on revient à sa fiche, verrouillée. Nouvelle bouteille : retour à la cave.
            _ecran.value = if (existe) Ecran.Fiche(_cave.value.first { it.id == b.id }, nouvelle = false) else Ecran.Cave
        }
    }

    /** Bouteille scannée en double : on ajoute sa quantité à celle déjà en cave, sans créer de nouvelle fiche. */
    fun ajouterADoublon(existante: BouteilleCave, quantite: Int, emplacement: String) {
        mettreAJour(_cave.value.map { if (it.id == existante.id) Cave.ajouterADoublon(it, quantite, emplacement) else it })
        oublierPhotos()
        _ecran.value = Ecran.Fiche(_cave.value.first { it.id == existante.id }, nouvelle = false)
    }

    fun changerQuantite(id: String, delta: Int) {
        mettreAJour(_cave.value.map { if (it.id == id) it.copy(quantite = maxOf(0, it.quantite + delta)) else it })
    }

    /** Sort une bouteille (bue, offerte, abîmée) : stock −1 et ligne d'historique. Reste sur la fiche si elle est ouverte. */
    fun sortir(id: String, motif: MotifSortie, commentaire: String, note: Int?, place: Place? = null) {
        val sortie = SortieCave(java.time.LocalDate.now().toString(), motif, commentaire, note)
        // Sortie depuis la cave en 3D : c'est cette place-là qui se libère (la dernière bouteille perd la sienne toute seule).
        if (place != null && _cave.value.any { it.id == id && it.quantite > 1 }) _cave.value = Casiers.liberer(_cave.value, _casiers.value, place)
        remplacer(id) { Cave.sortir(it, sortie) }
    }

    /** Note où le vin est rangé, sans passer par la modification de la fiche. */
    fun ranger(id: String, emplacement: String) = remplacer(id) { Cave.ranger(it, emplacement) }

    fun annulerDerniereSortie(id: String) = remplacer(id, Cave::annulerDerniereSortie)

    private fun remplacer(id: String, changement: (BouteilleCave) -> BouteilleCave) {
        val nouvelle = _cave.value.map { if (it.id == id) changement(it) else it }
        mettreAJour(nouvelle)
        val e = _ecran.value
        if (e is Ecran.Fiche && e.bouteille.id == id && !e.nouvelle) {
            _cave.value.firstOrNull { it.id == id }?.let { _ecran.value = e.copy(bouteille = it) }
        }
    }

    fun supprimer(b: BouteilleCave) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { Photos.supprimer(b.photo) }
            mettreAJour(_cave.value.filterNot { it.id == b.id })
            _ecran.value = Ecran.Cave
        }
    }

    /** Range à partir de [place] : une bouteille s'il n'y en a qu'une ou si on les pose une par une, sinon toutes. */
    fun placer(id: String, place: Place) {
        val n = _cave.value.firstOrNull { it.id == id }?.let { Casiers.aRanger(it, _casiers.value) } ?: 0
        if (n > 1 && !vue3D.uneParUne) rangerLot(id, place) else mettreAJour(Casiers.ranger(_cave.value, _casiers.value, id, place))
    }

    /** Range d'un coup les bouteilles du vin [id], à partir de [depart] ou là où l'appli le juge le mieux. */
    fun rangerLot(id: String, depart: Place? = null) = garderLot(Casiers.rangerLot(_cave.value, _casiers.value, id, depart), id)

    fun rangerTout() = garderLot(Casiers.rangerTout(_cave.value, _casiers.value), null)

    /** Enregistre un rangement fait d'un coup, et montre où sont les bouteilles. */
    private fun garderLot(nouvelle: List<BouteilleCave>, vin: String?) {
        val lot = Casiers.nouvelles(_cave.value, nouvelle)
        if (lot.isEmpty()) return
        mettreAJour(nouvelle)
        vue3D.reposer()
        vue3D.lot = lot
        vue3D.lotVin = vin
        if (lot.none { it.casier == vue3D.casier }) vue3D.casier = lot.first().casier
    }

    fun annulerLot() {
        val vin = vue3D.lotVin
        mettreAJour(Casiers.liberer(_cave.value, _casiers.value, vue3D.lot))
        vue3D.reposer()
        vue3D.aPlacer = vin
    }

    fun deplacer(de: Place, vers: Place) = mettreAJour(Casiers.deplacer(_cave.value, _casiers.value, de, vers))

    fun liberer(place: Place) = mettreAJour(Casiers.liberer(_cave.value, _casiers.value, place))

    /** Casiers construits, modifiés ou supprimés : les bouteilles qui perdent leur place sont à ranger. */
    fun changerCasiers(nouveaux: List<Casier>) {
        if (!caveLue()) return
        val avant = _casiers.value
        _casiers.value = nouveaux
        viewModelScope.launch(ecriture) {
            runCatching { depot.sauverCasiers(nouveaux) }.onFailure { _infoMaj.value = "Enregistrement impossible : ${it.message}" }
        }
        mettreAJour(Casiers.changer(_cave.value, avant, nouveaux))
    }

    fun nouveauCasier(nom: String) = Casier(UUID.randomUUID().toString(), nom, rangees = 5, colonnes = 6)

    private fun mettreAJour(nouvelle: List<BouteilleCave>) {
        if (!caveLue()) return
        val accordee = Casiers.accorder(nouvelle, _casiers.value)
        _cave.value = accordee
        viewModelScope.launch(ecriture) {
            runCatching { depot.sauver(accordee) }.onFailure { _infoMaj.value = "Enregistrement impossible : ${it.message}" }
        }
    }

    private fun nouvelleBouteille() = BouteilleCave(
        id = UUID.randomUUID().toString(), ajouteeLe = System.currentTimeMillis(), photo = null,
        producteur = "", appellationId = null, millesime = null, quantite = 1,
    )
}
