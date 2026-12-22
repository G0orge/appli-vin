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
    /** L'image de la bouteille ([SceneCave.facettes]), son point d'origine posé en ([x], [y]) ; [culot] : son fond est vers soi. */
    fun bouteille(teinte: Teinte, culot: Boolean, x: Float, y: Float, alpha: Float)
    /** Nom d'une rangée, aligné à gauche en [x] et centré en hauteur sur [y]. */
    fun texte(texte: String, x: Float, y: Float, alpha: Float)
}

/**
 * La cave en 3D, sans bibliothèque : vue de dessus en perspective parallèle, que l'on fait tourner du doigt.
 * Toutes les bouteilles y ont la même forme à l'écran : on en dessine une par teinte et par sens, puis on la recopie à chaque place.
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
        var voile = 0f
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
        val demiL = demiLargeur
        val demiP = demiProfondeur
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
        val haut = (hauteurRangee(0) + hauteurPile(0) + 1.4f) * COS_E + etendueZ * SIN_E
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
        // Rangées où une bouteille cherchée est derrière : celles de devant deviennent transparentes pour la laisser voir.
        val derriere = (v.orEmpty() + listOfNotNull(choisie)).filter { it.fond > 0 && it in teintes }.map { it.rangee }.toSet()
        etats.forEach { (p, e) ->
            val occupee = p in teintes
            val visee = occupee && (p == choisie || (v != null && p in v))
            e.presence = vers(e.presence, if (occupee) 1f else 0f)
            e.visee = vers(e.visee, if (visee) 1f else 0f)
            e.pale = vers(e.pale, if (v != null && !visee) 1f else 0f)
            e.voile = vers(e.voile, if (v != null && !visee && p.fond == 0 && p.rangee in derriere) 1f else 0f)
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

    /** Les planches ont toutes la taille de la plus grande rangée, comme dans une armoire. */
    private val demiLargeur: Float get() = casier.clayettes.maxOf { it.colonnes * PAS + if (decalee(it)) PAS / 2 else 0f } / 2 + BORD

    private val rangsEnProfondeur: Int get() = casier.clayettes.maxOf { it.profondeur }

    /** Distance entre une bouteille et celle de derrière : tête-bêche, les goulots se croisent. */
    private val pasProfondeur: Float get() = if (casier.culots) LONGUEUR - 1.4f else PROFONDEUR

    private val demiProfondeur: Float get() = (PROFONDEUR + (rangsEnProfondeur - 1) * pasProfondeur) / 2 + BORD

    private fun hauteurPile(r: Int) = 2f + (casier.clayettes[r].couches - 1) * PAS_COUCHE

    /** Hauteur de la planche : chaque rangée laisse voir ses bouteilles sous la planche du dessus. */
    private fun hauteurRangee(r: Int): Float {
        var h = 0f
        for (i in r + 1 until casier.rangees) h += hauteurPile(i) + when {
            rangsEnProfondeur == 1 -> 2.7f
            casier.culots -> 4.2f
            else -> 5f
        }
        return h
    }

    /** Des bouteilles y sont décalées d'une demi-place : une couche sur deux, et derrière quand c'est tête-bêche. */
    private fun decalee(c: Clayette) = c.couches > 1 || (casier.culots && c.profondeur > 1)

    /** Celles de derrière sont tête-bêche quand on voit les culots devant. */
    private fun culotVersSoi(p: Place) = casier.culots && p.fond == 0

    private fun ecranX(x: Float, z: Float): Float { val a = angle * RAD; return origineX + (x * cos(a) + z * sin(a)) * echelle }

    private fun versSoi(x: Float, z: Float): Float { val a = angle * RAD; return -x * sin(a) + z * cos(a) }

    private fun ecranY(x: Float, y: Float, z: Float): Float = origineY + (versSoi(x, z) * SIN_E - y * COS_E) * echelle

    private fun placeX(p: Place): Float {
        val c = casier.clayettes[p.rangee]
        val x = (p.colonne - (c.colonnes - 1) / 2f) * PAS
        if (!decalee(c)) return x
        val impair = (p.couche + if (casier.culots) p.fond else 0) % 2 == 1
        return x + if (impair) PAS / 4 else -PAS / 4
    }

    /** Hauteur de l'axe de la bouteille au-dessus de sa planche. */
    private fun axe(p: Place) = 1f + p.couche * PAS_COUCHE

    /** z du bout le plus éloigné de la bouteille ; l'autre est [LONGUEUR] plus près de soi. */
    private fun placeZ(p: Place) = demiProfondeur - BORD - 0.15f - LONGUEUR - p.fond * pasProfondeur

    /** Une bouteille choisie avance ; derrière, elle se soulève, sinon celles de devant la cacheraient. */
    private fun avance(p: Place, sortie: Float) = if (p.fond == 0) sortie * SORTIE else 0f

    private fun souleve(p: Place, sortie: Float) = if (p.fond == 0) 0f else sortie * 1.5f

    /** Une place vide en hauteur n'a de sens que posée sur une bouteille. */
    private fun atteignable(p: Place): Boolean {
        if (p.couche == 0) return true
        val x = placeX(p)
        return casier.places(p.rangee).any { it.fond == p.fond && it.couche == p.couche - 1 && it in teintes && abs(placeX(it) - x) < PAS * 0.75f }
    }

    /** Hauteur à l'écran du milieu de la bouteille posée à cette place, pour faire défiler jusqu'à elle. */
    fun positionY(p: Place): Float = ecranY(placeX(p), hauteurRangee(p.rangee) + axe(p), placeZ(p) + LONGUEUR / 2)

    /** De la plus éloignée à la plus proche : c'est l'ordre dans lequel on peint. */
    private fun ordreRangee(r: Int): List<Place> = casier.places(r)
        .sortedWith(compareByDescending<Place> { it.fond }.thenBy { axe(it) * SIN_E + versSoi(placeX(it), 0f) * COS_E })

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
                if (p.couche > 0) return@forEach
                if (e.vide > 0.01f) {
                    // Au-delà de 0,45, on passe au vert des places proposées.
                    val propose = ((e.vide - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    if (propose < 1f) peintre.forme(empreinte(p, x, y, z, 0x7A5C3A), q * min(e.vide, 0.45f) * 0.62f * (1 - propose))
                    if (propose > 0f) peintre.forme(empreinte(p, x, y, z, Teinte.VISEE.verre), q * propose * 0.6f)
                }
                if (e.presence > 0.01f) peintre.forme(empreinte(p, x + 0.25f, y, z + avance(p, e.sortie), 0x3A2A1C), q * e.presence * 0.28f)
            }
            places.forEach { p ->
                val e = etats[p] ?: return@forEach
                val culot = culotVersSoi(p)
                // Place libre sur une pile : le fantôme de la bouteille qu'on peut y poser.
                if (e.vide > 0.46f && p.couche > 0 && atteignable(p)) {
                    peintre.bouteille(Teinte.VISEE, culot, ecranX(placeX(p), placeZ(p)), ecranY(placeX(p), y + axe(p), placeZ(p)), q * (e.vide - 0.45f) / 0.55f * 0.45f)
                }
                if (e.presence <= 0.01f) return@forEach
                val x = placeX(p)
                val z = placeZ(p) + avance(p, e.sortie)
                val yb = y + axe(p) + souleve(p, e.sortie) + (1 - e.presence) * 1.4f
                val sx = ecranX(x, z)
                val sy = ecranY(x, yb, z)
                val a = q * e.presence * (1 - 0.8f * e.voile)
                // Fondu entre la couleur du vin, le pâle et le vert.
                if (e.visee < 1f && e.pale < 1f) peintre.bouteille(e.teinte, culot, sx, sy, a)
                if (e.pale > 0f && e.visee < 1f) peintre.bouteille(Teinte.PALE, culot, sx, sy, a * e.pale)
                if (e.visee > 0f) peintre.bouteille(Teinte.VISEE, culot, sx, sy, a * e.visee)
            }
            val bord = -demiLargeur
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
        val x = demiLargeur
        val z = demiProfondeur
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
    private fun empreinte(p: Place, x: Float, y: Float, z: Float, couleur: Int): Facette {
        val pts = ArrayList<Float>()
        fun point(dx: Float, dz: Float) { pts.add(x + dx); pts.add(y + 0.01f); pts.add(z + if (culotVersSoi(p)) LONGUEUR - dz else dz) }
        for (i in 0..6) { val a = PI.toFloat() * (1 + i / 6f); point(cos(a) * 0.8f, 0.9f + sin(a) * 0.8f) }
        point(0.8f, 4.2f); point(0.34f, 5.4f); point(0.34f, LONGUEUR); point(-0.34f, LONGUEUR); point(-0.34f, 5.4f); point(-0.8f, 4.2f)
        return facette(couleur, *pts.toFloatArray())
    }

    /** Rayon du plus petit cercle, autour du point d'origine, qui contient l'image d'une bouteille. */
    val rayonImage: Float get() = (LONGUEUR + 1.2f) * echelle

    /** La bouteille couchée, goulot (ou fond, si [culot]) vers soi, sous l'angle actuel : facettes visibles, à peindre dans l'ordre. */
    fun facettes(teinte: Teinte, culot: Boolean = false): List<Facette> {
        val a = angle * RAD
        val ca = cos(a)
        val sa = sin(a)
        fun sx(x: Float, z: Float) = (x * ca + z * sa) * echelle
        fun sy(x: Float, y: Float, z: Float) = ((-x * sa + z * ca) * SIN_E - y * COS_E) * echelle
        val liste = ArrayList<Pair<Float, Facette>>()
        fun ajouter(x: FloatArray, y: FloatArray, longueurs: FloatArray, nx: Float, ny: Float, versGoulot: Float, couleur: Int, brillance: Float) {
            val z = if (culot) FloatArray(4) { LONGUEUR - longueurs[it] } else longueurs
            val nz = if (culot) -versGoulot else versGoulot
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
        if (culot) {
            // Le fond de la bouteille : un anneau de verre épais autour du creux, sombre en haut et clair en bas.
            for ((dehors, dedans, creux) in listOf(Triple(0.82f, 0.6f, 0f), Triple(0.6f, 0.2f, 0.5f), Triple(0.2f, 0f, 0f))) for (s in 0 until TRANCHES) {
                val t0 = 2 * PI.toFloat() * s / TRANCHES
                val t1 = 2 * PI.toFloat() * (s + 1) / TRANCHES
                val tm = (t0 + t1) / 2
                val eclat = if (creux > 0f) 0.62f - 0.3f * sin(tm) else if (dedans == 0f) 0.8f else 0.92f
                ajouter(
                    floatArrayOf(dehors * cos(t0), dehors * cos(t1), dedans * cos(t1), dedans * cos(t0)),
                    floatArrayOf(dehors * sin(t0), dehors * sin(t1), dedans * sin(t1), dedans * sin(t0)),
                    FloatArray(4), 0f, 0f, -1f, eclairer(teinte.verre, eclat, 0f), 0f,
                )
            }
        }
        // Le bout du goulot.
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
            val vertes = visees.orEmpty() + listOfNotNull(choisie)
            // Une bouteille passe avant la place vide qu'elle cache, et une bouteille verte avant celles, transparentes, de devant.
            // Quand on range, ce sont les places vides qu'on veut toucher.
            val priorites: List<(Place) -> Boolean> = listOf({ it in teintes && it in vertes }, { it in teintes }, { it !in teintes })
            for (convient in if (placement) priorites.reversed() else priorites) places.forEach { p ->
                val occupee = p in teintes
                if (!convient(p) || (!occupee && p.couche > 0 && !(placement && atteignable(p)))) return@forEach
                val x = placeX(p)
                val sortie = if (p == choisie) 1f else 0f
                val z = placeZ(p) + avance(p, sortie)
                val h = if (occupee || p.couche > 0) y + axe(p) + souleve(p, sortie) else y
                // Du fond de la bouteille à son goulot.
                val zFond = if (culotVersSoi(p)) z + LONGUEUR - 0.9f else z + 0.8f
                val zGoulot = if (culotVersSoi(p)) z else z + LONGUEUR
                val ax = ecranX(x, zFond)
                val ay = ecranY(x, h, zFond)
                val bx = ecranX(x, zGoulot) - ax
                val by = ecranY(x, h, zGoulot) - ay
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
        /** Deux couches en quinconce : chaque bouteille repose entre les deux du dessous. */
        private const val PAS_COUCHE = 1.65f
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
