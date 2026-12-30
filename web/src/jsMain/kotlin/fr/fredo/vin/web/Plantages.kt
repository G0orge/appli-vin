package fr.fredo.vin.web

@JsModule("@sentry/browser")
@JsNonModule
private external object Sentry {
    fun init(options: dynamic)
    fun captureMessage(message: String)
}

/**
 * Rapports de plantage envoyés à Sentry (offre gratuite) : le message d'erreur, la page et le navigateur.
 * Aucune donnée de la cave ni photo, pas d'adresse IP conservée, pas d'enregistrement de l'écran.
 */
object Plantages {
    private const val DSN = "https://ec2bef9b9fab9853df0d8939e7a6520f@o4512628874280960.ingest.de.sentry.io/4512628912947280"

    fun demarrer() {
        runCatching {
            val o: dynamic = js("({})")
            o.dsn = DSN
            o.sendDefaultPii = false
            o.environment = if (kotlinx.browser.window.location.hostname == "g0orge.github.io") "production" else "essai"
            Sentry.init(o)
            // Adresse ouverte avec « ?test-rapport » : envoie un message d'essai, pour vérifier que les rapports arrivent.
            if (kotlinx.browser.window.location.search == "?test-rapport") Sentry.captureMessage("Essai d'envoi depuis le téléphone")
        }
    }

    /** Un incident sans plantage, à connaître quand même. Aucun texte lu ni photo dans [message]. */
    fun signaler(message: String) { runCatching { Sentry.captureMessage(message) } }
}
