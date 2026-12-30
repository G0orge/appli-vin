package fr.fredo.vin.web

import fr.fredo.vin.core.LigneLue
import fr.fredo.vin.core.Reconnaissance
import fr.fredo.vin.core.Texte
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLScriptElement
import org.w3c.dom.Worker
import kotlin.js.Promise

/**
 * Lecture du texte de l'étiquette directement sur l'iPhone, sans Internet et gratuitement : modèles libres PP-OCRv6
 * (lecteur-worker.js), fournis avec l'appli. Si le téléphone ne sait pas les faire tourner, [Secours] prend la suite.
 */
object Lecteur {
    private const val ESSAIS = "lecteurEssais"
    private val fichiers = listOf("ort.wasm.min.js", "ort-wasm-simd-threaded.js", "ort-wasm-simd-threaded.wasm",
        "detection.onnx", "lecture.onnx", "caracteres.txt")
    private var travailleur: Worker? = null
    private var repos = 0

    suspend fun lire(photo: HTMLCanvasElement, progres: (String) -> Unit = {}): List<String> {
        // Si la page a été fermée deux fois de suite en pleine lecture, c'est sans doute la mémoire : on n'insiste pas.
        val essais = window.localStorage.getItem(ESSAIS)?.toIntOrNull() ?: 0
        if (essais < 2) {
            window.localStorage.setItem(ESSAIS, "${essais + 1}")
            val lu = runCatching { lireAvecModeles(photo, progres) }
            window.localStorage.removeItem(ESSAIS)
            lu.onSuccess { return it }.onFailure { arreter(); Plantages.signaler("Lecteur de secours utilisé : ${it.message}") }
        }
        return Secours.lire(photo, progres).also {
            // La prochaine photo redonne sa chance au bon lecteur : la page a pu être fermée pour une autre raison.
            if (essais >= 2) window.localStorage.setItem(ESSAIS, "1")
        }
    }

    /** Télécharge le lecteur dès l'ouverture de l'appli, pour pouvoir scanner dans une cave sans réseau. */
    fun precharger() {
        window.setTimeout({
            // Sans « service worker », rien ne serait gardé.
            if (window.navigator.asDynamic().serviceWorker?.controller != null) fichiers.map { "vendor/lecture/$it" }.forEach { f ->
                window.asDynamic().caches.match(f).then { garde: dynamic -> if (garde == null) window.fetch(f) else null }.catch { _: dynamic -> null }
            }
        }, 5000)
    }

    private suspend fun lireAvecModeles(photo: HTMLCanvasElement, progres: (String) -> Unit): List<String> {
        window.clearTimeout(repos)
        val w = travailleur ?: run {
            progres("Préparation du lecteur d'étiquettes…")
            Worker("lecteur-worker.js").also { travailleur = it; demander(it, "charger") }
        }
        progres("Lecture de l'étiquette…")
        val image = window.asDynamic().createImageBitmap(photo).unsafeCast<Promise<dynamic>>().await()
        val lues = demander(w, "lire", image).lignes.unsafeCast<Array<dynamic>>().map { l ->
            fun n(v: dynamic) = (v as Number).toInt()
            LigneLue(l.texte as String, n(l.g), n(l.h), n(l.d), n(l.b))
        }
        // La mémoire est rendue au téléphone une minute après la dernière lecture.
        repos = window.setTimeout(::arreter, 60_000)
        return Reconnaissance.recollerLignes(lues, photo.width)
    }

    private fun arreter() {
        travailleur?.terminate()
        travailleur = null
    }

    private suspend fun demander(w: Worker, type: String, image: dynamic = null): dynamic = Promise<dynamic> { ok, ko ->
        w.onerror = { e -> ko(Error("" + (e.asDynamic().message ?: "lecteur introuvable"))) }
        w.onmessage = { e ->
            val d = e.data.asDynamic()
            if (d.type == "erreur") ko(Error(d.message as String)) else ok(d)
        }
        val message: dynamic = js("({})")
        message.type = type
        message.image = image
        w.postMessage(message, if (image == null) emptyArray() else arrayOf(image))
    }.await()
}

/** Lecteur de secours, moins précis mais plus léger : Tesseract (moteur libre), avec le dictionnaire français. */
private object Secours {
    private var moteur: dynamic = null

    private suspend fun chargerScript(src: String) {
        Promise<Unit> { ok, ko ->
            val s = document.createElement("script") as HTMLScriptElement
            s.src = src
            s.onload = { ok(Unit) }
            s.onerror = { _, _, _, _, _ -> ko(Error("lecteur d'étiquettes introuvable")) }
            document.head!!.appendChild(s)
        }.await()
    }

    private suspend fun moteur(progres: (String) -> Unit): dynamic {
        if (moteur != null) return moteur
        progres("Préparation du lecteur d'étiquettes (première fois seulement)…")
        if (window.asDynamic().Tesseract == null) chargerScript("vendor/tesseract.min.js")
        val base = window.location.href.substringBefore('#').substringBefore('?').substringBeforeLast('/') + "/vendor"
        val options: dynamic = js("({})")
        options.workerPath = "$base/worker.min.js"
        options.corePath = base
        options.langPath = base
        options.workerBlobURL = false
        options.gzip = true
        // Une erreur dans le lecteur (fichier manquant…) doit s'afficher, pas laisser l'écran tourner sans fin.
        var echec: ((Throwable) -> Unit)? = null
        options.errorHandler = { e: dynamic -> echec?.invoke(Error("lecteur d'étiquettes : " + (e?.message ?: e))) }
        // 1 = moteur LSTM seul (le plus précis, celui des fichiers fournis).
        moteur = Promise<dynamic> { ok, ko ->
            echec = ko
            window.asDynamic().Tesseract.createWorker("fra", 1, options).unsafeCast<Promise<dynamic>>().then({ m: dynamic -> ok(m) }, { e: dynamic -> ko(Error("" + (e?.message ?: e))) })
        }.await()
        return moteur
    }

    /**
     * Lit une photo : 1re lecture normale, 2e en noir et blanc très contrasté, 3e avec un contraste calculé zone par zone
     * (reflets, ombre, lettres dorées). Des deux dernières, on ajoute seulement les lignes nouvelles.
     */
    suspend fun lire(photo: HTMLCanvasElement, progres: (String) -> Unit = {}): List<String> {
        val m = moteur(progres)
        progres("Lecture de l'étiquette…")
        val lignes = lignesDe(m, photo, "3").toMutableList()
        val deja = lignes.map { Texte.normaliser(it) }.toMutableSet()
        suspend fun relire(message: String, version: (HTMLCanvasElement) -> HTMLCanvasElement) = runCatching {
            progres(message)
            lignesDe(m, version(photo), "11").forEach { l ->
                val n = Texte.normaliser(l)
                if (n.length >= 3 && deja.add(n)) lignes += l
            }
        }
        relire("Deuxième lecture, plus contrastée…", Photos::contraste)
        relire("Troisième lecture, dans les reflets…", Photos::contrasteLocal)
        return lignes
    }

    private suspend fun lignesDe(m: dynamic, image: HTMLCanvasElement, modePage: String): List<String> {
        val params: dynamic = js("({})")
        params.tessedit_pageseg_mode = modePage
        m.setParameters(params).unsafeCast<Promise<Any?>>().await()
        val sortie: dynamic = js("({ blocks: true, text: false })")
        val resultat = m.recognize(image, js("({})"), sortie).unsafeCast<Promise<dynamic>>().await()
        val lues = mutableListOf<LigneLue>()
        val blocs = resultat.data.blocks.unsafeCast<Array<dynamic>?>() ?: emptyArray()
        for (bloc in blocs) for (par in bloc.paragraphs.unsafeCast<Array<dynamic>>()) for (l in par.lines.unsafeCast<Array<dynamic>>()) {
            val texte = (l.text as String).trim()
            val confiance = (l.confidence as Number).toDouble()
            // Tesseract invente parfois des lettres dans les dessins ou le papier texturé : on écarte ces lignes douteuses.
            if (texte.length < 2 || confiance < 35) continue
            val b = l.bbox
            lues += LigneLue(texte, (b.x0 as Number).toInt(), (b.y0 as Number).toInt(), (b.x1 as Number).toInt(), (b.y1 as Number).toInt())
        }
        return Reconnaissance.recollerLignes(lues, image.width)
    }
}
