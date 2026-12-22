package fr.fredo.vin.core

import fr.fredo.vin.core.Couleur.*
import fr.fredo.vin.core.Styles.BLANC_ALSACE_SEC
import fr.fredo.vin.core.Styles.BLANC_BORDEAUX
import fr.fredo.vin.core.Styles.BLANC_BOURGOGNE
import fr.fredo.vin.core.Styles.EFFERVESCENT as BULLES
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_GARDE
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_MERLOT
import fr.fredo.vin.core.Styles.ROUGE_BOURGOGNE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_ESPAGNE
import fr.fredo.vin.core.Styles.ROUGE_LOIRE
import fr.fredo.vin.core.Styles.ROUGE_NOUVEAU_MONDE
import fr.fredo.vin.core.Styles.ROUGE_PINOT_LEGER
import fr.fredo.vin.core.Styles.ROUGE_RHONE_SUD

/**
 * Appellations des États-Unis (AVA, American Viticultural Areas, registre public du TTB).
 * Les étiquettes américaines associent souvent le lieu et le cépage (« Napa Valley Chardonnay ») :
 * quand un même lieu donne des vins très différents, chaque cépage a sa fiche.
 * Napa Valley Cabernet Sauvignon est déjà dans [BaseAppellations].
 */
internal object AppellationsEtatsUnis {

    private fun ap(
        nom: String, region: String, couleur: Couleur, cepages: String,
        debut: Int, apogeeDebut: Int, apogeeFin: Int, fin: Int, style: Style, vararg alias: String,
    ) = Appellation(
        id = Texte.normaliser("$nom ${couleur.name}").replace(' ', '-'),
        nom = nom, region = region, pays = "États-Unis", couleur = couleur,
        cepages = cepages.split(",").map { it.trim() },
        debut = debut, apogeeDebut = apogeeDebut, apogeeFin = apogeeFin, fin = fin,
        style = style, alias = alias.toList(),
    )

    private const val CAB = "Cabernet sauvignon 75-100 %, Merlot, Cabernet franc, Petit verdot"
    private const val PINOT = "Pinot noir"
    private const val CHARDO = "Chardonnay"

    val toutes: List<Appellation> by lazy { californie() + nordOuest() + est() }

    private fun californie() = listOf(
        // ---------------- Napa
        ap("Napa Valley Chardonnay", "Californie", BLANC, CHARDO, 1, 2, 6, 10, BLANC_BOURGOGNE),
        ap("Napa Valley Merlot", "Californie", ROUGE, "Merlot 75-100 %, Cabernet sauvignon", 2, 4, 10, 15, ROUGE_BORDEAUX_MERLOT),
        ap("Napa Valley Sauvignon Blanc", "Californie", BLANC, "Sauvignon blanc, Sémillon", 0, 1, 3, 5, BLANC_BORDEAUX, "Napa Valley Fumé Blanc"),
        ap("Oakville", "Californie", ROUGE, CAB, 5, 8, 20, 30, ROUGE_BORDEAUX_GARDE),
        ap("Rutherford", "Californie", ROUGE, CAB, 5, 8, 20, 30, ROUGE_BORDEAUX_GARDE),
        ap("Stags Leap District", "Californie", ROUGE, CAB, 4, 7, 18, 25, ROUGE_BORDEAUX_GARDE, "Stag's Leap District", "Stags Leap"),
        ap("Howell Mountain", "Californie", ROUGE, CAB, 5, 8, 20, 30, ROUGE_BORDEAUX_GARDE),
        ap("Spring Mountain District", "Californie", ROUGE, CAB, 5, 8, 18, 25, ROUGE_BORDEAUX_GARDE, "Spring Mountain"),
        ap("Mount Veeder", "Californie", ROUGE, CAB, 5, 8, 18, 25, ROUGE_BORDEAUX_GARDE),
        ap("Carneros", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE, "Los Carneros"),
        ap("Carneros", "Californie", BLANC, CHARDO, 1, 2, 6, 8, BLANC_BOURGOGNE, "Los Carneros"),

        // ---------------- Sonoma, Mendocino
        ap("Sonoma Coast", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Sonoma Coast", "Californie", BLANC, CHARDO, 1, 2, 6, 10, BLANC_BOURGOGNE),
        ap("Russian River Valley", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Russian River Valley", "Californie", BLANC, CHARDO, 1, 2, 6, 10, BLANC_BOURGOGNE),
        ap("Alexander Valley", "Californie", ROUGE, CAB, 3, 5, 12, 18, ROUGE_BORDEAUX_GARDE),
        ap("Dry Creek Valley", "Californie", ROUGE, "Zinfandel, Petite sirah", 1, 3, 8, 12, ROUGE_NOUVEAU_MONDE),
        ap("Sonoma County", "Californie", ROUGE, "Cabernet sauvignon, Zinfandel, Pinot noir", 2, 3, 8, 12, ROUGE_NOUVEAU_MONDE, "Sonoma"),
        ap("Anderson Valley", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Anderson Valley", "Californie", EFFERVESCENT, "Pinot noir, Chardonnay", 1, 2, 5, 8, BULLES),
        ap("Mendocino", "Californie", ROUGE, "Zinfandel, Cabernet sauvignon, Petite sirah", 1, 2, 5, 8, ROUGE_NOUVEAU_MONDE, "Mendocino County"),

        // ---------------- Côte centrale et intérieur
        ap("Santa Cruz Mountains", "Californie", ROUGE, CAB, 5, 8, 20, 30, ROUGE_BORDEAUX_GARDE),
        ap("Santa Lucia Highlands", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Sta. Rita Hills", "Californie", ROUGE, PINOT, 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE, "Santa Rita Hills", "Sta Rita Hills"),
        ap("Santa Barbara County", "Californie", BLANC, CHARDO, 1, 2, 5, 8, BLANC_BOURGOGNE, "Santa Maria Valley"),
        ap("Santa Barbara County", "Californie", ROUGE, "Pinot noir, Syrah", 1, 2, 6, 10, ROUGE_BOURGOGNE_GARDE, "Santa Maria Valley"),
        ap("Paso Robles", "Californie", ROUGE, "Cabernet sauvignon, Zinfandel, Syrah, Grenache", 2, 3, 8, 12, ROUGE_NOUVEAU_MONDE),
        ap("Lodi", "Californie", ROUGE, "Zinfandel (vieilles vignes)", 1, 2, 5, 8, ROUGE_NOUVEAU_MONDE, "Lodi Zinfandel"),
        ap("Sierra Foothills", "Californie", ROUGE, "Zinfandel, Barbera, Syrah", 1, 2, 5, 8, ROUGE_NOUVEAU_MONDE, "Amador County"),
        ap("Central Coast", "Californie", ROUGE, "Pinot noir, Cabernet sauvignon, Syrah", 0, 1, 4, 6, ROUGE_NOUVEAU_MONDE),
        ap("Central Coast", "Californie", BLANC, CHARDO, 0, 1, 3, 5, BLANC_BOURGOGNE),
        ap("California", "Californie", ROUGE, "Cabernet sauvignon, Merlot, Zinfandel", 0, 1, 4, 6, ROUGE_NOUVEAU_MONDE, "Californie"),
        ap("California", "Californie", BLANC, "Chardonnay, Sauvignon blanc", 0, 1, 3, 4, BLANC_BOURGOGNE, "Californie"),
        ap("California Zinfandel", "Californie", ROUGE, "Zinfandel", 1, 2, 5, 8, ROUGE_NOUVEAU_MONDE, "Zinfandel"),
        ap("California Rhône blend", "Californie", ROUGE, "Grenache, Syrah, Mourvèdre", 1, 3, 8, 12, ROUGE_RHONE_SUD, "Rhone Rangers"),
    )

    private fun nordOuest() = listOf(
        // ---------------- Oregon
        ap("Willamette Valley", "Oregon", ROUGE, PINOT, 2, 4, 10, 15, ROUGE_BOURGOGNE_GARDE),
        ap("Willamette Valley", "Oregon", BLANC, "Chardonnay, Pinot gris", 1, 2, 6, 10, BLANC_BOURGOGNE),
        ap("Dundee Hills", "Oregon", ROUGE, PINOT, 3, 5, 12, 18, ROUGE_BOURGOGNE_GARDE),
        ap("Eola-Amity Hills", "Oregon", ROUGE, PINOT, 3, 5, 12, 18, ROUGE_BOURGOGNE_GARDE, "Eola Amity Hills"),
        ap("Yamhill-Carlton", "Oregon", ROUGE, PINOT, 3, 5, 12, 18, ROUGE_BOURGOGNE_GARDE, "Yamhill Carlton"),
        ap("Ribbon Ridge", "Oregon", ROUGE, PINOT, 3, 5, 12, 18, ROUGE_BOURGOGNE_GARDE),
        ap("Oregon", "Oregon", ROUGE, PINOT, 1, 2, 6, 10, ROUGE_PINOT_LEGER),

        // ---------------- État de Washington
        ap("Columbia Valley", "Washington", ROUGE, "Cabernet sauvignon, Merlot, Syrah", 2, 4, 10, 15, ROUGE_BORDEAUX_MERLOT),
        ap("Columbia Valley", "Washington", BLANC, "Riesling, Chardonnay", 0, 1, 4, 6, BLANC_ALSACE_SEC),
        ap("Walla Walla Valley", "Washington", ROUGE, "Cabernet sauvignon, Merlot, Syrah", 3, 5, 12, 18, ROUGE_BORDEAUX_GARDE, "Walla Walla"),
        ap("Red Mountain", "Washington", ROUGE, CAB, 4, 6, 15, 20, ROUGE_BORDEAUX_GARDE),
        ap("Yakima Valley", "Washington", ROUGE, "Merlot, Cabernet sauvignon, Syrah", 2, 3, 8, 12, ROUGE_BORDEAUX_MERLOT),
        ap("Horse Heaven Hills", "Washington", ROUGE, CAB, 2, 4, 10, 15, ROUGE_BORDEAUX_GARDE),
        ap("Washington", "Washington", ROUGE, "Cabernet sauvignon, Merlot, Syrah", 1, 2, 6, 10, ROUGE_NOUVEAU_MONDE, "Washington State"),
    )

    private fun est() = listOf(
        ap("Finger Lakes", "New York", BLANC, "Riesling", 1, 2, 8, 15, BLANC_ALSACE_SEC, "Finger Lakes Riesling"),
        ap("Finger Lakes", "New York", ROUGE, "Cabernet franc, Pinot noir", 1, 2, 5, 8, ROUGE_LOIRE),
        ap("North Fork of Long Island", "New York", ROUGE, "Merlot, Cabernet franc", 2, 3, 8, 12, ROUGE_BORDEAUX_MERLOT, "Long Island", "North Fork"),
        ap("Virginia", "Virginie", ROUGE, "Cabernet franc, Petit verdot, Merlot", 1, 2, 6, 10, ROUGE_LOIRE, "Virginie", "Monticello"),
        ap("Texas Hill Country", "Texas", ROUGE, "Tempranillo, Cabernet sauvignon", 1, 2, 5, 8, ROUGE_ESPAGNE),
    )
}
