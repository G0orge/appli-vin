package fr.fredo.vin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class NouvelleVersion(val numero: Int, val nom: String, val notes: String, val urlApk: String)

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
        return NouvelleVersion(numero, json.optString("name"), json.optString("body"), apk.getString("browser_download_url"))
    }

    fun telecharger(context: Context, version: NouvelleVersion): File {
        val dossier = File(context.cacheDir, "maj").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val fichier = File(dossier, "appli-vin-${version.numero}.apk")
        fichier.writeBytes(lire(version.urlApk, "application/octet-stream"))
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

    private fun lire(adresse: String, accept: String): ByteArray {
        var url = URL(adresse)
        repeat(5) {
            val c = url.openConnection() as HttpURLConnection
            c.instanceFollowRedirects = false
            c.setRequestProperty("Accept", accept)
            c.connectTimeout = 15_000
            c.readTimeout = 60_000
            when (c.responseCode) {
                in 200..299 -> return c.inputStream.use { it.readBytes() }
                301, 302, 303, 307, 308 -> url = URL(url, c.getHeaderField("Location"))
                404 -> error("Aucune version publiée sur GitHub pour l'instant.")
                else -> error("GitHub a répondu ${c.responseCode}")
            }
        }
        error("Trop de redirections")
    }
}
