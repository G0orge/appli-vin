package fr.fredo.vin

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import fr.fredo.vin.core.Alerte
import fr.fredo.vin.core.Alertes
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Prévient quand des vins arrivent à leur apogée ou sont à boire bientôt, même si l'appli reste fermée.
 * Tout se passe sur le téléphone. Chaque vin est signalé au plus une fois par an, dans une seule notification groupée.
 */
object Rappels {
    private const val CANAL = "garde"
    private const val NOTIFICATION = 1
    private const val TACHE = 1
    private const val SIGNALEES = "alertesSignalees"

    private fun preferences(c: Context) = c.getSharedPreferences("reglages", Context.MODE_PRIVATE)

    /** Vérification régulière, conservée au redémarrage du téléphone. Sans effet si elle est déjà en place. */
    fun programmer(c: Context) {
        val planificateur = c.getSystemService(JobScheduler::class.java) ?: return
        if (planificateur.getPendingJob(TACHE) != null) return
        planificateur.schedule(
            JobInfo.Builder(TACHE, ComponentName(c, VerificationCave::class.java))
                .setPeriodic(TimeUnit.HOURS.toMillis(6))
                .setPersisted(true)
                .build(),
        )
    }

    fun autorises(c: Context): Boolean {
        val gestion = NotificationManagerCompat.from(c)
        return gestion.areNotificationsEnabled() &&
            gestion.getNotificationChannel(CANAL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    /** Ce que l'utilisateur vient de voir dans l'appli n'a plus besoin de notification. */
    fun retenir(c: Context, alertes: List<Alerte>, annee: Int) {
        val avant = preferences(c).getStringSet(SIGNALEES, null).orEmpty()
        val apres = Alertes.retenir(avant, alertes, annee)
        if (apres != avant) preferences(c).edit().putStringSet(SIGNALEES, apres).apply()
    }

    /** Appelée par le téléphone plusieurs fois par jour : ne dit rien la nuit, ni s'il n'y a rien de nouveau. */
    fun verifier(c: Context, maintenant: LocalDateTime = LocalDateTime.now()) {
        if (maintenant.hour !in 9..20 || !autorises(c)) return
        val cave = DepotCave(c).lireSansReparer() ?: return
        val nouvelles = Alertes.nouvelles(cave, maintenant.year, preferences(c).getStringSet(SIGNALEES, null).orEmpty())
        if (nouvelles.isEmpty()) return
        notifier(c, nouvelles)
        retenir(c, nouvelles, maintenant.year)
    }

    @SuppressLint("MissingPermission") // Vérifié par autorises().
    fun notifier(c: Context, alertes: List<Alerte>) {
        if (alertes.isEmpty()) return
        val gestion = NotificationManagerCompat.from(c)
        gestion.createNotificationChannel(
            NotificationChannel(CANAL, "Vins à boire", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Vins qui arrivent à leur apogée ou qu'il faut boire bientôt" },
        )
        if (!autorises(c)) return
        val ouvrir = PendingIntent.getActivity(
            c, 0, c.packageManager.getLaunchIntentForPackage(c.packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        gestion.notify(
            NOTIFICATION,
            NotificationCompat.Builder(c, CANAL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Dans ta cave")
                .setContentText(Alertes.resume(alertes))
                .setStyle(NotificationCompat.BigTextStyle().bigText(Alertes.detail(alertes)))
                .setContentIntent(ouvrir)
                .setAutoCancel(true)
                .build(),
        )
    }
}

/** Réveillée par Android, même quand l'appli est fermée. */
class VerificationCave : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        thread {
            try { Rappels.verifier(applicationContext) } finally { jobFinished(params, false) }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = false
}
