package fr.fredo.vin.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Aspect d'une bouteille dans la cave en 3D : la couleur du vin, pâle (en retrait), ou verte (celle qu'on cherche). */
enum class Teinte(val verre: Int, val capsule: Int, val etiquette: Int, val filet: Int) {
    ROUGE(0x9B1B3F, 0x3A1420, 0xF6EFE2, 0x9B1B3F),
    BLANC(0xE3C24A, 0x8A6A1C, 0xFDF9EE, 0xB08A2A),
    ROSE(0xF0869F, 0xB04A68, 0xFFF6F2, 0xD0607F),
    EFFERVESCENT(0x4AA3C4, 0xD4A84B, 0xF7F3E8, 0xD4A84B),
    LIQUOREUX(0xE08A1E, 0x7A4510, 0xFBF3E2, 0xB06A14),
    INCONNU(0xA48A90, 0x5E4C51, 0xF4EEE8, 0x7C666C),
    PALE(0xDCD6D1, 0xBDB5B0, 0xEFEBE7, 0xD0C8C3),
    VISEE(0x1FA463, 0x0E5F38, 0xF2FBF5, 0x1FA463);

    companion object {
        fun de(c: Couleur?): Teinte = when (c) {
            Couleur.ROUGE -> ROUGE
            Couleur.BLANC -> BLANC
            Couleur.ROSE -> ROSE
            Couleur.EFFERVESCENT -> EFFERVESCENT
            Couleur.LIQUOREUX -> LIQUOREUX
            null -> INCONNU
        }
    }
}

/** Une facette à remplir : ses sommets à l'écran et sa couleur (0xRRVVBB). */
class Facette(val x: FloatArray, val y: FloatArray, val couleur: Int)

/** Ce que chaque téléphone sait dessiner ; tout le reste (perspective, animation, ordre) est calculé ici. */
interface Peintre {
    fun forme(f: Facette, alpha: Float)
    /** L'image de la bouteille ([SceneCave.facettes]), son point d'origine posé en ([x], [y]). */
    fun bouteille(teinte: Teinte, x: Float, y: Float, alpha: Float)
    /** Nom d'une rangée, aligné à gauche en [x] et centré en hauteur sur [y]. */
    fun texte(texte: String, x: Float, y: Float, alpha: Float)
}

/**
 * La cave en 3D, sans bibliothèque : vue de dessus en perspective parallèle, que l'on fait tourner du doigt.
 * Toutes les bouteilles y ont la même forme à l'écran : on en dessine une par teinte, puis on la recopie à chaque place.
 *
 * Repère : x vers la droite, y vers le haut, z vers celui qui regarde ; une bouteille a un rayon de 1.
 * [densite] : pixels par point (1 sur le web, densité de l'écran sur Android).
 */
class SceneCave(private val densite: Float = 1f) {
    private class EtatPlace(var teinte: Teinte) {
        var presence = 0f
        var visee = 0f
        var pale = 0f
        var sortie = 0f
        var vide = 0f
    }

    var casier = Casier("", "", 1, 1)
        private set
    private var teintes: Map<Place, Teinte> = emptyMap()
    private var visees: Set<Place>? = null
    private var choisie: Place? = null
    private var placement = false
    private val etats = LinkedHashMap<Place, EtatPlace>()
    private var temps = 0f

    var angle = ANGLE_DEPART
        private set
    var largeur = 0f
        private set
    var hauteur = 0f
        private set
    private var echelle = 1f
    private var origineX = 0f
    private var origineY = 0f

    /** Change dès que l'image des bouteilles doit être refaite (rotation, taille). */
    var version = 0
        private set

    // ------------------------------------------------ Contenu

    /**
     * Ce que montre la scène. [visees] : bouteilles à faire ressortir en vert, les autres pâlissent (null : aucune recherche).
     * [choisie] : bouteille touchée, qui sort de son rang. [placement] : les places libres sont proposées en vert.
     */
    fun montrer(casier: Casier, teintes: Map<Place, Teinte>, visees: Set<Place>?, choisie: Place?, placement: Boolean) {
        val autreCasier = casier.id != this.casier.id
        val autreTaille = casier.copy(nom = "") != this.casier.copy(nom = "")
        this.casier = casier
        this.teintes = teintes
        this.visees = visees
        this.choisie = choisie
        this.placement = placement
        if (autreCasier) { etats.clear(); temps = 0f }
        // Une rangée ajoutée pendant la construction arrive seule, en glissant ; les autres ne bougent pas.
        etats.keys.filterNot(casier::contient).forEach(etats::remove)
        casier.places().forEach { p ->
            val e = etats.getOrPut(p) { EtatPlace(teintes[p] ?: Teinte.PALE) }
            // Une bouteille retirée garde sa couleur le temps de disparaître.
            teintes[p]?.let { e.teinte = it }
        }
        if (autreTaille && largeur > 0f) dimensionner(largeur)
    }

    /** Adapte le dessin à la largeur disponible ; [hauteur] en découle. */
    fun dimensionner(largeur: Float) {
        this.largeur = largeur
        val demiL = casier.colonnes * PAS / 2 + BORD
        val demiP = casier.profondeur * PROFONDEUR / 2 + BORD
        var etendueX = 0f
        var etendueZ = 0f
        for (d in 0..ANGLE_MAX.toInt() step 5) {
            val a = d * RAD
            etendueX = max(etendueX, demiL * cos(a) + demiP * sin(a))
            etendueZ = max(etendueZ, demiL * sin(a) + demiP * cos(a))
        }
        val marge = MARGE_TEXTE * densite
        echelle = min((largeur - marge - 6 * densite) / (2 * etendueX + SORTIE * 0.7f), ECHELLE_MAX * densite)
        origineX = marge + (largeur - marge) / 2
        val haut = ((casier.rangees - 1) * pasRangee + 3.4f) * COS_E + etendueZ * SIN_E
        val bas = EPAISSEUR * COS_E + (etendueZ + SORTIE) * SIN_E
        origineY = haut * echelle + 4 * densite
        hauteur = origineY + bas * echelle + 4 * densite
        version++
    }

    fun tourner(degres: Float) {
        val a = (angle + degres).coerceIn(-ANGLE_MAX, ANGLE_MAX)
        if (a != angle) { angle = a; version++ }
    }

    // ------------------------------------------------ Animation

    /** Fait avancer l'animation ; renvoie faux quand plus rien ne bouge (inutile de redessiner). */
    fun avancer(millisecondes: Float): Boolean {
        temps = min(temps + millisecondes, FIN_ARRIVEE)
        val k = 1 - exp(-millisecondes / 110f)
        var bouge = temps < FIN_ARRIVEE
        fun vers(v: Float, cible: Float): Float {
            if (v == cible) return v
            bouge = true
            val n = v + (cible - v) * k
            return if (abs(cible - n) < 0.004f) cible else n
        }
        val v = visees
        etats.forEach { (p, e) ->
            val occupee = p in teintes
            val visee = occupee && (p == choisie || (v != null && p in v))
            e.presence = vers(e.presence, if (occupee) 1f else 0f)
            e.visee = vers(e.visee, if (visee) 1f else 0f)
            e.pale = vers(e.pale, if (v != null && !visee) 1f else 0f)
            e.sortie = vers(e.sortie, if (p == choisie) 1f else if (visee) 0.35f else 0f)
            e.vide = vers(e.vide, if (occupee) 0f else if (placement) 1f else 0.45f)
        }
        return bouge
    }

    /** Va tout de suite à la fin de l'animation (réglage « réduire les animations » du téléphone). */
    fun terminer() { avancer(1e6f); avancer(1e6f) }

    private fun arrivee(rangee: Int): Float {
        val t = ((temps - (casier.rangees - 1 - rangee) * 60f) / 380f).coerceIn(0f, 1f)
        return 1 - (1 - t).pow(3)
    }

    // ------------------------------------------------ Projection

    private val pasRangee: Float get() = if (casier.profondeur > 1) 7f else 4.7f

    private fun hauteurRangee(r: Int) = (casier.rangees - 1 - r) * pasRangee

    private fun ecranX(x: Float, z: Float): Float { val a = angle * RAD; return origineX + (x * cos(a) + z * sin(a)) * echelle }

    private fun versSoi(x: Float, z: Float): Float { val a = angle * RAD; return -x * sin(a) + z * cos(a) }

    private fun ecranY(x: Float, y: Float, z: Float): Float = origineY + (versSoi(x, z) * SIN_E - y * COS_E) * echelle

    private fun placeX(p: Place) = (p.colonne - (casier.colonnes - 1) / 2f) * PAS

    /** z du fond de la bouteille ; le goulot est [LONGUEUR] plus près de soi. */
    private fun placeZ(p: Place) = -casier.profondeur * PROFONDEUR / 2 + (casier.profondeur - 1 - p.fond) * PROFONDEUR + 0.15f

    /** Hauteur à l'écran du milieu de la bouteille posée à cette place, pour faire défiler jusqu'à elle. */
    fun positionY(p: Place): Float = ecranY(placeX(p), hauteurRangee(p.rangee) + 1f, placeZ(p) + LONGUEUR / 2)

    /** De la plus éloignée à la plus proche : c'est l'ordre dans lequel on peint. */
    private fun ordreRangee(r: Int): List<Place> =
        (0 until casier.profondeur).flatMap { f -> (0 until casier.colonnes).map { c -> Place(casier.id, r, c, f) } }
            .sortedBy { versSoi(placeX(it), placeZ(it)) }

    // ------------------------------------------------ Dessin

    fun dessiner(peintre: Peintre) {
        for (r in casier.rangees - 1 downTo 0) {
            val q = arrivee(r)
            if (q <= 0f) continue
            val y = hauteurRangee(r) + (1 - q) * 1.3f
            planche(y).forEach { peintre.forme(it, q) }
            val places = ordreRangee(r)
            places.forEach { p ->
                val e = etats[p] ?: return@forEach
                val x = placeX(p)
                val z = placeZ(p)
                if (e.vide > 0.01f) {
                    // Au-delà de 0,45, on passe au vert des places proposées.
                    val propose = ((e.vide - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    if (propose < 1f) peintre.forme(empreinte(x, y, z, 0x7A5C3A), q * min(e.vide, 0.45f) * 0.62f * (1 - propose))
                    if (propose > 0f) peintre.forme(empreinte(x, y, z, Teinte.VISEE.verre), q * propose * 0.6f)
                }
                if (e.presence > 0.01f) peintre.forme(empreinte(x + 0.25f, y, z + e.sortie * SORTIE, 0x3A2A1C), q * e.presence * 0.28f)
            }
            places.forEach { p ->
                val e = etats[p] ?: return@forEach
                if (e.presence <= 0.01f) return@forEach
                val x = placeX(p)
                val z = placeZ(p) + e.sortie * SORTIE
                val yb = y + 1f + (1 - e.presence) * 1.4f
                val sx = ecranX(x, z)
                val sy = ecranY(x, yb, z)
                val a = q * e.presence
                // Fondu entre la couleur du vin, le pâle et le vert.
                if (e.visee < 1f && e.pale < 1f) peintre.bouteille(e.teinte, sx, sy, a)
                if (e.pale > 0f && e.visee < 1f) peintre.bouteille(Teinte.PALE, sx, sy, a * e.pale)
                if (e.visee > 0f) peintre.bouteille(Teinte.VISEE, sx, sy, a * e.visee)
            }
            val bord = -casier.colonnes * PAS / 2 - BORD
            peintre.texte("R${r + 1}", 4 * densite, ecranY(bord, y + 0.6f, 0f), q)
        }
    }

    private fun facette(couleur: Int, vararg points: Float): Facette {
        val n = points.size / 3
        return Facette(
            FloatArray(n) { ecranX(points[3 * it], points[3 * it + 2]) },
            FloatArray(n) { ecranY(points[3 * it], points[3 * it + 1], points[3 * it + 2]) },
            couleur,
        )
    }

    private fun planche(y: Float): List<Facette> {
        val x = casier.colonnes * PAS / 2 + BORD
        val z = casier.profondeur * PROFONDEUR / 2 + BORD
        val b = y - EPAISSEUR
        // Seul le côté tourné vers soi se voit.
        val cote = if (angle >= 0) -x else x
        return listOf(
            facette(if (angle >= 0) 0xB08D62 else 0xBE9A6E, cote, y, -z, cote, y, z, cote, b, z, cote, b, -z),
            facette(0xCDAA7D, -x, y, z, x, y, z, x, b, z, -x, b, z),
            facette(0xEBD5B3, -x, y, -z, x, y, -z, x, y, z, -x, y, z),
        )
    }

    /** Trace d'une bouteille posée sur la planche : place vide ou ombre. */
    private fun empreinte(x: Float, y: Float, z: Float, couleur: Int): Facette {
        val pts = ArrayList<Float>()
        fun point(dx: Float, dz: Float) { pts.add(x + dx); pts.add(y + 0.01f); pts.add(z + dz) }
        for (i in 0..6) { val a = PI.toFloat() * (1 + i / 6f); point(cos(a) * 0.8f, 0.9f + sin(a) * 0.8f) }
        point(0.8f, 4.2f); point(0.34f, 5.4f); point(0.34f, LONGUEUR); point(-0.34f, LONGUEUR); point(-0.34f, 5.4f); point(-0.8f, 4.2f)
        return facette(couleur, *pts.toFloatArray())
    }

    /** Rayon du plus petit cercle, autour du point d'origine, qui contient l'image d'une bouteille. */
    val rayonImage: Float get() = (LONGUEUR + 1.2f) * echelle

    /** La bouteille couchée, goulot vers soi, vue sous l'angle actuel : facettes visibles, à peindre dans l'ordre. */
    fun facettes(teinte: Teinte): List<Facette> {
        val a = angle * RAD
        val ca = cos(a)
        val sa = sin(a)
        fun sx(x: Float, z: Float) = (x * ca + z * sa) * echelle
        fun sy(x: Float, y: Float, z: Float) = ((-x * sa + z * ca) * SIN_E - y * COS_E) * echelle
        val liste = ArrayList<Pair<Float, Facette>>()
        fun ajouter(x: FloatArray, y: FloatArray, z: FloatArray, nx: Float, ny: Float, nz: Float, couleur: Int, brillance: Float) {
            // Normale dans le repère de celui qui regarde (la lumière ne tourne pas avec la cave).
            val vx = nx * ca + nz * sa
            val vz = -nx * sa + nz * ca
            val face = ny * SIN_E + vz * COS_E
            if (face <= 0f) return
            val lumiere = max(0f, vx * LUMIERE[0] + ny * LUMIERE[1] + vz * LUMIERE[2])
            val reflet = max(0f, vx * REFLET[0] + ny * REFLET[1] + vz * REFLET[2]).pow(26) * brillance
            val profondeur = (0 until 4).map { y[it] * SIN_E + (-x[it] * sa + z[it] * ca) * COS_E }.average().toFloat()
            liste.add(profondeur to Facette(
                FloatArray(4) { sx(x[it], z[it]) }, FloatArray(4) { sy(x[it], y[it], z[it]) },
                eclairer(couleur, 0.5f + 0.56f * lumiere, reflet),
            ))
        }
        for (i in 0 until PROFIL.size - 1) {
            val (z0, r0) = PROFIL[i]
            val (z1, r1) = PROFIL[i + 1]
            val pente = (r0 - r1) / (z1 - z0)
            val norme = sqrt(1 + pente * pente)
            for (s in 0 until TRANCHES) {
                val t0 = 2 * PI.toFloat() * s / TRANCHES
                val t1 = 2 * PI.toFloat() * (s + 1) / TRANCHES
                val tm = (t0 + t1) / 2
                val milieu = (z0 + z1) / 2
                // L'étiquette couvre le dessus de la bouteille, avec un filet de couleur.
                val surEtiquette = milieu in 0.9f..3.3f && sin(tm) > 0.1f
                val couleur = when {
                    milieu > 5.6f -> teinte.capsule
                    surEtiquette && milieu in 2.6f..2.85f -> teinte.filet
                    surEtiquette -> teinte.etiquette
                    else -> teinte.verre
                }
                ajouter(
                    floatArrayOf(r0 * cos(t0), r0 * cos(t1), r1 * cos(t1), r1 * cos(t0)),
                    floatArrayOf(r0 * sin(t0), r0 * sin(t1), r1 * sin(t1), r1 * sin(t0)),
                    floatArrayOf(z0, z0, z1, z1),
                    cos(tm) / norme, sin(tm) / norme, pente / norme, couleur, if (surEtiquette) 0.1f else 0.6f,
                )
            }
        }
        // Le bout du goulot, face à soi.
        val r = PROFIL.last().second
        for (s in 0 until 6) {
            val t = FloatArray(3) { 2 * PI.toFloat() * (s + it / 2f) / 6 }
            ajouter(floatArrayOf(0f, r * cos(t[0]), r * cos(t[1]), r * cos(t[2])), floatArrayOf(0f, r * sin(t[0]), r * sin(t[1]), r * sin(t[2])),
                FloatArray(4) { LONGUEUR }, 0f, 0f, 1f, teinte.capsule, 0f)
        }
        return liste.sortedBy { it.first }.map { it.second }
    }

    private fun eclairer(c: Int, k: Float, reflet: Float): Int {
        fun canal(d: Int): Int = (((c shr d) and 0xFF) * k * (1 - reflet) + 255 * reflet).toInt().coerceIn(0, 255)
        return (canal(16) shl 16) or (canal(8) shl 8) or canal(0)
    }

    // ------------------------------------------------ Toucher

    /** Place sous le doigt, de la plus proche à la plus éloignée ; null à côté des bouteilles. */
    fun toucher(px: Float, py: Float): Place? {
        for (r in 0 until casier.rangees) {
            val y = hauteurRangee(r)
            val places = ordreRangee(r).asReversed()
            // Une bouteille passe avant la place vide qu'elle cache.
            for (occupee in listOf(true, false)) places.forEach { p ->
                if ((p in teintes) != occupee) return@forEach
                val x = placeX(p)
                val z = placeZ(p) + if (p == choisie) SORTIE else 0f
                val h = if (occupee) y + 1f else y
                val ax = ecranX(x, z + 0.8f)
                val ay = ecranY(x, h, z + 0.8f)
                val bx = ecranX(x, z + LONGUEUR) - ax
                val by = ecranY(x, h, z + LONGUEUR) - ay
                val t = (((px - ax) * bx + (py - ay) * by) / (bx * bx + by * by)).coerceIn(0f, 1f)
                val rayon = if (t < 0.62f) 1f else 0.6f
                if (hypot(px - ax - t * bx, py - ay - t * by) <= rayon * echelle) return p
            }
        }
        return null
    }

    companion object {
        const val ANGLE_DEPART = 28f
        const val ANGLE_MAX = 45f
        private const val RAD = (PI / 180).toFloat()
        /** Hauteur du regard : 30 degrés au-dessus de l'horizontale. */
        private const val SIN_E = 0.5f
        private const val COS_E = 0.8660254f
        private const val LONGUEUR = 6.8f
        private const val PROFONDEUR = 7.1f
        private const val PAS = 2.3f
        private const val BORD = 0.2f
        private const val EPAISSEUR = 0.32f
        private const val SORTIE = 2.6f
        private const val MARGE_TEXTE = 30f
        private const val ECHELLE_MAX = 22f
        private const val TRANCHES = 44
        private const val FIN_ARRIVEE = 1400f
        /** Silhouette d'une bordelaise : distance au fond, rayon. */
        private val PROFIL = listOf(
            0f to 0.82f, 0.12f to 0.95f, 0.3f to 1f, 0.9f to 1f, 1.75f to 1f, 2.6f to 1f, 2.85f to 1f, 3.3f to 1f, 4.1f to 1f,
            4.4f to 0.96f, 4.7f to 0.86f, 4.95f to 0.7f, 5.2f to 0.52f, 5.45f to 0.41f, 5.6f to 0.38f, 6.3f to 0.37f, LONGUEUR to 0.37f,
        )
        private val LUMIERE = unitaire(-0.45f, 0.8f, 0.4f)
        /** Entre la lumière et le regard : là où le verre brille. */
        private val REFLET = unitaire(LUMIERE[0], LUMIERE[1] + SIN_E, LUMIERE[2] + COS_E)

        private fun unitaire(x: Float, y: Float, z: Float): FloatArray {
            val n = sqrt(x * x + y * y + z * z)
            return floatArrayOf(x / n, y / n, z / n)
        }
    }
}
