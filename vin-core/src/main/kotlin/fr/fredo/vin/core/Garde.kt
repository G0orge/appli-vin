package fr.fredo.vin.core

object Garde {

    fun conseil(appellation: Appellation, millesime: Int?, anneeCourante: Int): ConseilGarde {
        val ap = appellation
        if (millesime == null) {
            return ConseilGarde(
                StatutGarde.INCONNU, null, null, null, 0,
                "Sans millésime, je ne peux pas dater la bouteille. Un ${ap.nom} " +
                    "${ap.couleur.libelle.lowercase()} se boit en général entre ${ans(ap.debut)} et ${ans(ap.fin)} " +
                    "après sa récolte, et il est au mieux entre ${ans(ap.apogeeDebut)} et ${ans(ap.apogeeFin)}. " +
                    "Ajoute le millésime pour un conseil précis.",
            )
        }
        val debut = millesime + ap.debut
        val apogee = (millesime + ap.apogeeDebut)..(millesime + ap.apogeeFin)
        val fin = millesime + ap.fin
        val age = anneeCourante - millesime

        val (statut, explication) = when {
            anneeCourante < debut -> StatutGarde.TROP_JEUNE to
                "À $age an${s(age)}, ce vin est encore fermé. Patiente jusqu'en $debut ; il sera au mieux de ${apogee.first} à ${apogee.last}."
            anneeCourante < apogee.first -> StatutGarde.BUVABLE to
                "Tu peux l'ouvrir dès maintenant (carafe-le pour l'aérer), mais il gagnera encore en complexité jusqu'en ${apogee.first}."
            anneeCourante <= apogee.last -> StatutGarde.APOGEE to
                "C'est le bon moment : il est dans sa meilleure période, jusqu'en ${apogee.last} environ."
            anneeCourante <= fin -> StatutGarde.DECLIN to
                "Il a passé son apogée. Il reste agréable mais ne s'améliorera plus : à boire avant $fin."
            else -> StatutGarde.PASSE to
                "Au-delà de la garde habituelle ($fin). Il peut encore surprendre s'il a été bien conservé, mais ouvre-le sans attendre."
        }
        return ConseilGarde(statut, debut, apogee, fin, maxOf(0, debut - anneeCourante), explication)
    }

    private fun s(n: Int) = if (n > 1) "s" else ""
    private fun ans(n: Int) = if (n == 0) "l'année même" else "$n an${s(n)}"
}
