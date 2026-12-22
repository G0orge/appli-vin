package fr.fredo.vin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class NouvelleVersion(val numero: Int, val nom: String, val notes: String, val urlApk: String, val taille: Long)

/** Vérifie sur GitHub s'il existe une version plus récente de l'appli, la télécharge et lance l'installation. */
object MiseAJour {
    private const val DEPOT = "G0orge/appli-vin"

    fun verifier(): NouvelleVersion? {
        val json = JSONObject(lire("https://api.github.com/repos/$DEPOT/releases/latest", "application/vnd.github+json").decodeToString())
        val numero = json.optString("tag_name").removePrefix("v").toIntOrNull() ?: return null
        if (numero <= BuildConfig.VERSION_CODE) return null
        val assets = json.getJSONArray("assets")
        val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
            .firstOrNull { it.getString("name").endsWith(".apk") } ?: return null
        return NouvelleVersion(numero, json.optString("name"), json.optString("body"), apk.getString("browser_download_url"),
            taille = apk.optLong("size"))
    }

    fun telecharger(context: Context, version: NouvelleVersion): File {
        val dossier = File(context.cacheDir, "maj").apply { mkdirs() }
        val fichier = File(dossier, "appli-vin-${version.numero}.apk")
        // Déjà téléchargé en entier (l'installation demande parfois une autorisation avant) : inutile de recommencer.
        if (version.taille > 0 && fichier.length() == version.taille) return fichier
        dossier.listFiles()?.forEach { it.delete() }
        // Écrit au fur et à mesure, sans jamais garder tout l'APK en mémoire.
        val partiel = File(dossier, "telechargement.tmp")
        ouvrir(version.urlApk, "application/octet-stream") { entree -> partiel.outputStream().use { entree.copyTo(it) } }
        check(version.taille <= 0 || partiel.length() == version.taille) { "fichier incomplet, réessaie" }
        check(partiel.renameTo(fichier)) { "enregistrement impossible" }
        return fichier
    }

    /** Android demande d'autoriser une fois l'installation depuis l'appli, puis affiche « Mettre à jour ». */
    fun installer(context: Context, apk: File) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fichiers", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun lire(adresse: String, accept: String): ByteArray = ouvrir(adresse, accept) { it.readBytes() }

    private fun <T> ouvrir(adresse: String, accept: String, action: (InputStream) -> T): T {
        var url = URL(adresse)
        repeat(5) {
            val c = url.openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.setRequestProperty("Accept", accept)
            c.connectTimeout = 15_000
            c.readTimeout = 60_000
            when (c.responseCode) {
                in 200..299 -> return c.inputStream.use(action)
                301, 302, 303, 307, 308 -> url = URL(url, c.getHeaderField("Location"))
                404 -> error("Aucune version publiée sur GitHub pour l'instant.")
                else -> error("GitHub a répondu ${c.responseCode}")
            }
        }
        error("Trop de redirections")
    }
}
