package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VersionsCaveTest {
    private val jour = 86_400_000L
    private fun version(n: Int) = VersionsCave.nom(MotifCopie.JOUR, n * jour)

    @Test
    fun `le nom d une copie se relit`() {
        MotifCopie.entries.forEach { m ->
            assertEquals(CopieCave(VersionsCave.nom(m, 1_766_300_000_000), m, 1_766_300_000_000), VersionsCave.lire(VersionsCave.nom(m, 1_766_300_000_000)))
        }
        assertNull(VersionsCave.lire("cave.json"))
        assertNull(VersionsCave.lire(VersionsCave.PRECEDENTE))
        assertNull(VersionsCave.lire("cave-version-abc.json"))
    }

    @Test
    fun `une seule copie par jour et jamais d une cave vide`() {
        val cave = "[{\"id\":\"a\"}]"
        assertTrue(VersionsCave.copieDuJourAFaire(emptyList(), 5 * jour, cave))
        assertTrue(VersionsCave.copieDuJourAFaire(listOf(version(4)), 5 * jour, cave))
        assertFalse(VersionsCave.copieDuJourAFaire(listOf(version(5)), 5 * jour, cave))
        assertFalse(VersionsCave.copieDuJourAFaire(emptyList(), 5 * jour, "[\n]"))
        assertFalse(VersionsCave.copieDuJourAFaire(emptyList(), 5 * jour, null))
        // Une copie d'avant restauration ne remplace pas celle du jour.
        assertTrue(VersionsCave.copieDuJourAFaire(listOf(VersionsCave.nom(MotifCopie.AVANT_RETOUR, 5 * jour)), 5 * jour, cave))
    }

    @Test
    fun `cave illisible on essaie d abord la plus recente et jamais un fichier illisible`() {
        val noms = listOf(version(1), VersionsCave.nom(MotifCopie.ILLISIBLE, 9 * jour), version(3), VersionsCave.PRECEDENTE,
            "cave.json", VersionsCave.nom(MotifCopie.AVANT_RETOUR, 2 * jour))
        assertEquals(listOf(VersionsCave.PRECEDENTE, version(3), VersionsCave.nom(MotifCopie.AVANT_RETOUR, 2 * jour), version(1)),
            VersionsCave.aEssayer(noms))
    }

    @Test
    fun `on n efface que les copies les plus anciennes de chaque sorte`() {
        val versions = (1..12).map(::version)
        val autres = listOf(VersionsCave.nom(MotifCopie.ILLISIBLE, 0), "cave.json", VersionsCave.PRECEDENTE)
        assertEquals(setOf(version(1), version(2)), VersionsCave.aEffacer(versions + autres).toSet())
        assertEquals(emptyList(), VersionsCave.aEffacer(autres))
    }
}
