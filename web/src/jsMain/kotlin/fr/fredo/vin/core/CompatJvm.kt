package fr.fredo.vin.core

// Petites fonctions de la bibliothèque Java utilisées par vin-core, réécrites pour la version web.

/** Remplace java.lang.Math : arrondi « au plus proche, moitié vers le haut », comme sur la JVM. */
internal object Math {
    fun round(x: Double): Long = kotlin.math.floor(x + 0.5).toLong()
    fun round(x: Float): Int = kotlin.math.floor(x + 0.5f).toInt()
}

/** Map.putIfAbsent de Java. */
internal fun <K, V> MutableMap<K, V>.putIfAbsent(cle: K, valeur: V): V? {
    val actuelle = get(cle)
    if (actuelle == null) put(cle, valeur)
    return actuelle
}
