package fr.fredo.vin.core

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Une ligne de texte repérée sur la photo : centre, longueur dans le sens de lecture, hauteur et angle (radians). */
class ZoneDeTexte(val x: Double, val y: Double, val longueur: Double, val hauteur: Double, val angle: Double)

/**
 * Calculs du lecteur d'étiquettes PP-OCRv6 autour de ses deux modèles (voir web/lecture/LISEZMOI.md).
 * Mêmes réglages et même méthode que l'appli iPhone (lecteur-worker.js) : à changer ensemble.
 */
object LignesDeTexte {
    private const val SEUIL = 0.3f
    private const val SEUIL_ZONE = 0.5
    private const val MARGE = 1.5
    /** En dessous, la lecture est trop incertaine pour être gardée. */
    const val CONFIANCE = 0.5

    /** Taches de texte de la [carte] rendue par le premier modèle, entourées chacune d'un rectangle un peu élargi. */
    fun trouver(carte: FloatArray, largeur: Int, hauteur: Int): List<ZoneDeTexte> {
        val vu = BooleanArray(largeur * hauteur)
        val pile = IntArray(largeur * hauteur)
        val zones = mutableListOf<ZoneDeTexte>()
        for (depart in 0 until largeur * hauteur) {
            if (vu[depart] || carte[depart] <= SEUIL) continue
            var haut = 0
            var points = 0
            var somme = 0.0
            pile[haut++] = depart
            vu[depart] = true
            val gauche = HashMap<Int, Int>()
            val droite = HashMap<Int, Int>()
            while (haut > 0) {
                val i = pile[--haut]
                val x = i % largeur
                val y = i / largeur
                points++
                somme += carte[i]
                gauche[y] = minOf(gauche[y] ?: x, x)
                droite[y] = maxOf(droite[y] ?: x, x)
                for (dy in -1..1) for (dx in -1..1) {
                    val vx = x + dx
                    val vy = y + dy
                    if (vx !in 0 until largeur || vy !in 0 until hauteur) continue
                    val k = vy * largeur + vx
                    if (!vu[k] && carte[k] > SEUIL) { vu[k] = true; pile[haut++] = k }
                }
            }
            if (points < 12 || somme / points < SEUIL_ZONE) continue
            val bords = gauche.flatMap { (y, x) -> listOf(Point(x, y), Point(droite.getValue(y), y)) }
            val r = rectangle(enveloppe(bords))
            if (minOf(r.longueur, r.hauteur) < 3) continue
            val marge = r.longueur * r.hauteur * MARGE / (2 * (r.longueur + r.hauteur))
            zones += ZoneDeTexte(r.x, r.y, r.longueur + 2 * marge, r.hauteur + 2 * marge, r.angle)
        }
        return zones
    }

    private class Point(val x: Int, val y: Int)

    /** Contour convexe d'un nuage de points. */
    private fun enveloppe(points: List<Point>): List<Point> {
        val tries = points.sortedWith(compareBy({ it.x }, { it.y }))
        fun tourne(a: Point, b: Point, c: Point) = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)
        fun moitie(suite: List<Point>): List<Point> {
            val o = ArrayList<Point>()
            for (p in suite) {
                while (o.size > 1 && tourne(o[o.size - 2], o[o.size - 1], p) <= 0) o.removeAt(o.size - 1)
                o.add(p)
            }
            return o.dropLast(1)
        }
        return moitie(tries) + moitie(tries.reversed())
    }

    /** Plus petit rectangle, penché ou non, autour d'un contour. */
    private fun rectangle(contour: List<Point>): ZoneDeTexte {
        var aire = Double.MAX_VALUE
        var mieux = ZoneDeTexte(0.0, 0.0, 0.0, 0.0, 0.0)
        for (i in contour.indices) {
            val a = contour[i]
            val b = contour[(i + 1) % contour.size]
            val t = atan2((b.y - a.y).toDouble(), (b.x - a.x).toDouble())
            val c = cos(t)
            val s = sin(t)
            val us = contour.map { it.x * c + it.y * s }
            val vs = contour.map { it.y * c - it.x * s }
            val longueur = us.max() - us.min() + 1
            val hauteur = vs.max() - vs.min() + 1
            if (longueur * hauteur >= aire) continue
            aire = longueur * hauteur
            val u = (us.min() + us.max()) / 2
            val v = (vs.min() + vs.max()) / 2
            mieux = ZoneDeTexte(u * c - v * s, u * s + v * c, longueur, hauteur, t)
        }
        // Le sens de lecture est le côté le plus proche de l'horizontale.
        var angle = mieux.angle
        var longueur = mieux.longueur
        var hauteur = mieux.hauteur
        fun tourner(quart: Double) { angle += quart; longueur = hauteur.also { hauteur = longueur } }
        while (angle > PI / 4) tourner(-PI / 2)
        while (angle <= -PI / 4) tourner(PI / 2)
        return ZoneDeTexte(mieux.x, mieux.y, longueur, hauteur, angle)
    }

    /**
     * Texte lu par le second modèle, et sa confiance : à chaque pas, la lettre la plus probable, sans les répétitions.
     * [notes] contient, pour chaque pas, une note par lettre de [lettres] (la première est « aucune lettre »).
     */
    fun dechiffrer(notes: FloatArray, lettres: List<String>): Pair<String, Double> {
        val texte = StringBuilder()
        var somme = 0.0
        var nombre = 0
        var avant = 0
        for (pas in 0 until notes.size / lettres.size) {
            val debut = pas * lettres.size
            var k = 0
            for (j in lettres.indices) if (notes[debut + j] > notes[debut + k]) k = j
            if (k != 0 && k != avant) { texte.append(lettres[k]); somme += notes[debut + k]; nombre++ }
            avant = k
        }
        return texte.toString().trim() to if (nombre == 0) 0.0 else somme / nombre
    }

    /** Lettres connues du second modèle, dans l'ordre de ses notes, d'après le fichier caracteres.txt. */
    fun lettres(fichier: String): List<String> = listOf("") + fichier.replace("\r", "").removeSuffix("\n").split("\n") + " "
}
