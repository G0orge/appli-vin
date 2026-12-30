package fr.fredo.vin.web

import kotlinx.browser.window

fun main() {
    Plantages.demarrer()
    App.demarrer()
    enregistrerServiceWorker()
    Lecteur.precharger()
}

/**
 * Le « service worker » garde l'appli et le lecteur d'étiquettes dans le téléphone : elle s'ouvre sans Internet.
 * Quand une nouvelle version est publiée, le bouton doré « Mettre à jour » apparaît en haut.
 */
private fun enregistrerServiceWorker() {
    val sw = window.navigator.asDynamic().serviceWorker ?: return
    // On recharge seulement quand l'utilisateur a touché « Installer » (pas lors de la toute première installation).
    var accepte = false
    sw.register("sw.js").then({ reg: dynamic ->
        fun proposer(travailleur: dynamic) {
            App.majDisponible = {
                accepte = true
                travailleur.postMessage("activer")
            }
            App.rafraichir()
        }
        if (reg.waiting != null && sw.controller != null) proposer(reg.waiting)
        reg.addEventListener("updatefound", {
            val nouveau = reg.installing
            nouveau?.addEventListener("statechange", {
                if (nouveau.state == "installed" && sw.controller != null) proposer(nouveau)
            })
        })
        // Vérifie s'il y a du nouveau à chaque retour dans l'appli, au plus toutes les 10 minutes.
        var derniere = kotlin.js.Date.now()
        window.document.addEventListener("visibilitychange", {
            val maintenant = kotlin.js.Date.now()
            if (window.document.asDynamic().visibilityState == "visible" && App.majDisponible == null && maintenant - derniere >= 10 * 60 * 1000) {
                derniere = maintenant
                reg.update()
            }
        })
    }, { _: dynamic -> })
    var recharge = false
    sw.addEventListener("controllerchange", {
        if (accepte && !recharge) { recharge = true; window.location.reload() }
    })
}
