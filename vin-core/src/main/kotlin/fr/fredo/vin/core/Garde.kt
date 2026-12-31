package fr.fredo.vin.core

object Garde {

    /** Contenances proposées (en cl) ; la taille de la bouteille change la vitesse de vieillissement. */
    val contenances = listOf("37,5 cl", "50 cl", "75 cl", "150 cl", "300 cl")

    fun nomContenance(c: String): String = when (c) {
        "37,5 cl" -> "Demi-bouteille"
        "50 cl" -> "Clavelin / 50 cl"
        "150 cl" -> "Magnum"
        "300 cl" -> "Jéroboam"
        else -> "Bouteille"
    }

    /** Pour le service : nombre de verres (12,5 cl) et de convives à table (environ 4 par bouteille de 75 cl). */
    fun service(c: String): Pair<Int, Int>? {
        val cl = c.replace(",", ".").filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: return null
        val verres = maxOf(1, Math.round(cl / 12.5).toInt())
        val personnes = maxOf(1, Math.round(cl / 75.0 * 4).toInt())
        return verres to personnes
    }

    /** Un second vin (Sirène de Giscours, Fugue de Nénin…) est fait pour être bu plus tôt que le grand vin. */
    const val FACTEUR_SECOND_VIN = 0.7

    private val secondsVinsConnus = listOf(
        "SIRENE DE GISCOURS", "HAUTS DU TERTRE", "ABEILLE DE FIEUZAL", "FUGUE DE NENIN", "PAGODES DE COS", "PETIT MOUTON",
        "CARRUADES", "PAVILLON ROUGE", "CLOS DU MARQUIS", "RESERVE DE LA COMTESSE", "LACOSTE BORIE", "ECHO DE LYNCH BAGES",
        "ALTER EGO", "SEGLA", "CROIX DE BEAUCAILLOU", "PETIT LION", "FIEFS DE LAGRANGE", "DAME DE MONTROSE",
        "MARQUIS DE CALON", "CHAPELLE D AUSONE", "PETIT CHEVAL", "CARILLON D ANGELUS", "PETIT FIGEAC", "LE SECRET",
        "CLARENCE DE HAUT BRION", "CHAPELLE DE LA MISSION", "LA PARDE", "PETIT HAUT LAFITTE", "DOMAINE DE CHEVALIER ESPRIT",
        "BLASON D ISSAN", "BARON DE BRANE", "PAVILLON DE BEYCHEVELLE", "AMIRAL DE BEYCHEVELLE", "CONNETABLE TALBOT",
        "RESERVE DE LEOVILLE BARTON", "CHATEAU MOULINET", "SARGET DE GRUAUD LAROSE", "SECOND VIN",
        "VIRGINIE DE VALANDRAUD", "PETITE EGLISE", "MANOIR DE GAY", "BENJAMIN DE BEAUREGARD",
    )

    /** Repère les seconds vins connus d'après le nom lu ou saisi. */
    fun estSecondVin(nom: String): Boolean {
        val n = " " + Texte.normaliser(nom) + " "
        return secondsVinsConnus.any { " $it " in n }
    }

    /** Une demi-bouteille évolue plus vite, un magnum plus lentement (moins d'air par litre de vin). */
    fun facteurContenance(c: String): Double {
        val cl = c.replace(",", ".").filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: return 1.0
        return when {
            cl < 60 -> 0.8
            cl >= 250 -> 1.35
            cl >= 120 -> 1.2
            else -> 1.0
        }
    }

    fun conseil(appellation: Appellation, millesime: Int?, anneeCourante: Int, facteur: Double = 1.0): ConseilGarde {
        val ap = if (facteur == 1.0) appellation else appellation.copy(
            debut = Math.round(appellation.debut * facteur).toInt(),
            apogeeDebut = Math.round(appellation.apogeeDebut * facteur).toInt(),
            apogeeFin = Math.round(appellation.apogeeFin * facteur).toInt(),
            fin = Math.round(appellation.fin * facteur).toInt(),
        )
        if (millesime == null && ap.couleur == Couleur.EFFERVESCENT) {
            // Champagne et crémants sans année (brut sans année) : vendus prêts à boire.
            return ConseilGarde(
                StatutGarde.BUVABLE, null, null, null, 0,
                "Un ${ap.nom} sans année est vendu prêt à boire. Il se garde 2 à 4 ans après l'achat, couché, au frais.",
            )
        }
        if (millesime == null && ap.sansAnnee) {
            // Fino, tawny, madère, marsala… : assemblages de plusieurs années, vendus prêts à boire.
            return ConseilGarde(
                StatutGarde.BUVABLE, null, null, null, 0,
                "Un ${ap.nom} sans année est un assemblage de plusieurs récoltes, vendu prêt à boire.",
            )
        }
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
            // Règle de la cave : tant qu'un vin n'est pas à son apogée, on le garde.
            anneeCourante < debut -> StatutGarde.TROP_JEUNE to
                "À $age an${s(age)}, ce vin est encore fermé. Garde-le : il sera au mieux de ${apogee.first} à ${apogee.last}."
            anneeCourante < apogee.first -> StatutGarde.TROP_JEUNE to
                "Il est déjà buvable (en le carafant), mais il n'atteindra son apogée qu'en ${apogee.first} : garde-le encore."
            anneeCourante <= apogee.last -> StatutGarde.APOGEE to
                "C'est le bon moment : il est dans sa meilleure période, jusqu'en ${apogee.last} environ."
            anneeCourante <= fin -> StatutGarde.DECLIN to
                "Il a passé son apogée. Il reste agréable mais ne s'améliorera plus : à boire avant $fin."
            else -> StatutGarde.PASSE to
                "Au-delà de la garde habituelle ($fin). Il peut encore surprendre s'il a été bien conservé, mais ouvre-le sans attendre."
        }
        return ConseilGarde(statut, debut, apogee, fin, maxOf(0, apogee.first - anneeCourante), explication)
    }

    /**
     * Fenêtre de garde saisie par l'utilisateur pour SA bouteille (guide, caviste, RVF…) :
     * prête à partir de [debut], à boire avant [fin]. L'apogée est placée au cœur de la fenêtre.
     */
    fun conseilFenetre(debut: Int, fin: Int, anneeCourante: Int): ConseilGarde {
        val f = maxOf(fin, debut)
        val duree = f - debut
        val apogee = (debut + duree / 4)..(f - duree / 5).coerceAtLeast(debut + duree / 4)
        val (statut, explication) = when {
            anneeCourante < debut -> StatutGarde.TROP_JEUNE to "D'après ta fenêtre de garde, garde-le : apogée de ${apogee.first} à ${apogee.last}."
            anneeCourante < apogee.first -> StatutGarde.TROP_JEUNE to "Déjà buvable, mais garde-le jusqu'à son apogée en ${apogee.first}."
            anneeCourante <= apogee.last -> StatutGarde.APOGEE to "C'est le bon moment, jusqu'en ${apogee.last} environ."
            anneeCourante <= f -> StatutGarde.DECLIN to "Encore bon, mais à boire avant $f."
            else -> StatutGarde.PASSE to "Au-delà de ta fenêtre de garde ($f) : ouvre-le sans attendre."
        }
        return ConseilGarde(statut, debut, apogee, f, maxOf(0, apogee.first - anneeCourante), "$explication (fenêtre saisie par toi)")
    }

    private fun s(n: Int) = if (n > 1) "s" else ""
    private fun ans(n: Int) = if (n == 0) "l'année même" else "$n an${s(n)}"
}
