package fr.fredo.vin.core

import fr.fredo.vin.core.Couleur.*
import fr.fredo.vin.core.Styles.BLANC_ALSACE_SEC
import fr.fredo.vin.core.Styles.BLANC_AROMATIQUE
import fr.fredo.vin.core.Styles.BLANC_BORDEAUX
import fr.fredo.vin.core.Styles.BLANC_BOURGOGNE
import fr.fredo.vin.core.Styles.BLANC_LOIRE_CHENIN
import fr.fredo.vin.core.Styles.BLANC_MINERAL
import fr.fredo.vin.core.Styles.BLANC_RHONE
import fr.fredo.vin.core.Styles.BLANC_SUD
import fr.fredo.vin.core.Styles.EFFERVESCENT as BULLES
import fr.fredo.vin.core.Styles.LIQUOREUX as DOUX
import fr.fredo.vin.core.Styles.MUTE
import fr.fredo.vin.core.Styles.ROSE as ROSE_SEC
import fr.fredo.vin.core.Styles.ROSE_GASTRO
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_GARDE
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_MERLOT
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_SIMPLE
import fr.fredo.vin.core.Styles.ROUGE_BOURGOGNE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_ESPAGNE
import fr.fredo.vin.core.Styles.ROUGE_ITALIE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_LANGUEDOC
import fr.fredo.vin.core.Styles.ROUGE_LOIRE
import fr.fredo.vin.core.Styles.ROUGE_NOUVEAU_MONDE
import fr.fredo.vin.core.Styles.ROUGE_PINOT_LEGER
import fr.fredo.vin.core.Styles.ROUGE_RHONE_NORD
import fr.fredo.vin.core.Styles.ROUGE_RHONE_SUD
import fr.fredo.vin.core.Styles.ROUGE_SUD_OUEST

/**
 * Base d'appellations embarquée dans l'appli (aucune connexion nécessaire).
 * Fenêtres de garde : valeurs typiques pour un bon vin de l'appellation, en années après le millésime.
 */
object BaseAppellations {

    private fun ap(
        nom: String, region: String, couleur: Couleur, cepages: String,
        debut: Int, apogeeDebut: Int, apogeeFin: Int, fin: Int, style: Style,
        vararg alias: String, pays: String = "France",
    ) = Appellation(
        id = Texte.normaliser("$nom ${couleur.name}").replace(' ', '-'),
        nom = nom, region = region, pays = pays, couleur = couleur,
        cepages = cepages.split(",").map { it.trim() },
        debut = debut, apogeeDebut = apogeeDebut, apogeeFin = apogeeFin, fin = fin,
        style = style, alias = alias.toList(),
    )

    // Compositions typiques (fourchettes habituelles ; chaque domaine fait son propre assemblage).
    private const val CS_MERLOT = "Cabernet sauvignon 50-75 %, Merlot 20-45 %, Cabernet franc 0-15 %, Petit verdot 0-5 %"
    private const val MERLOT_CS = "Merlot 50-70 %, Cabernet sauvignon 20-40 %, Cabernet franc 0-15 %"
    private const val MERLOT_CF = "Merlot 60-85 %, Cabernet franc 15-40 %, Cabernet sauvignon 0-10 %"
    private const val SAUV_SEM = "Sauvignon blanc 50-80 %, Sémillon 20-50 %"
    private const val SEM_SAUV = "Sémillon 75-90 %, Sauvignon blanc 10-25 %, Muscadelle 0-5 %"
    private const val PN = "Pinot noir"
    private const val CH = "Chardonnay"
    private const val GSM = "Grenache 50-80 %, Syrah 10-30 %, Mourvèdre 5-20 %"
    private const val CHAMPAGNE = "Pinot noir ~40 %, Chardonnay ~30 %, Meunier ~30 % (selon la maison)"

    val toutes: List<Appellation> = listOf(
        // ---------------- Bordeaux ----------------
        ap("Pauillac", "Bordeaux", ROUGE, CS_MERLOT, 6, 10, 25, 35, ROUGE_BORDEAUX_GARDE),
        ap("Margaux", "Bordeaux", ROUGE, CS_MERLOT, 6, 10, 20, 30, ROUGE_BORDEAUX_GARDE),
        ap("Saint-Julien", "Bordeaux", ROUGE, CS_MERLOT, 7, 10, 22, 30, ROUGE_BORDEAUX_GARDE, "St-Julien", "St Julien"),
        ap("Saint-Estèphe", "Bordeaux", ROUGE, CS_MERLOT, 7, 10, 22, 30, ROUGE_BORDEAUX_GARDE, "St-Estèphe", "St Estephe"),
        ap("Pessac-Léognan", "Bordeaux", ROUGE, CS_MERLOT, 6, 10, 20, 28, ROUGE_BORDEAUX_GARDE),
        ap("Pessac-Léognan", "Bordeaux", BLANC, SAUV_SEM, 2, 5, 12, 18, BLANC_BORDEAUX),
        ap("Graves", "Bordeaux", ROUGE, MERLOT_CS, 3, 5, 10, 15, ROUGE_BORDEAUX_MERLOT),
        ap("Graves", "Bordeaux", BLANC, SAUV_SEM, 1, 2, 6, 10, BLANC_BORDEAUX),
        ap("Haut-Médoc", "Bordeaux", ROUGE, CS_MERLOT, 4, 7, 15, 20, ROUGE_BORDEAUX_GARDE),
        ap("Médoc", "Bordeaux", ROUGE, CS_MERLOT, 3, 5, 10, 15, ROUGE_BORDEAUX_GARDE),
        ap("Listrac-Médoc", "Bordeaux", ROUGE, CS_MERLOT, 4, 7, 14, 20, ROUGE_BORDEAUX_GARDE, "Listrac"),
        ap("Moulis-en-Médoc", "Bordeaux", ROUGE, CS_MERLOT, 4, 7, 14, 20, ROUGE_BORDEAUX_GARDE, "Moulis"),
        ap("Saint-Émilion Grand Cru", "Bordeaux", ROUGE, MERLOT_CF, 5, 8, 18, 25, ROUGE_BORDEAUX_MERLOT, "St-Emilion Grand Cru", "St Emilion Grand Cru"),
        ap("Saint-Émilion", "Bordeaux", ROUGE, MERLOT_CF, 3, 5, 10, 15, ROUGE_BORDEAUX_MERLOT, "St-Emilion", "St Emilion"),
        ap("Pomerol", "Bordeaux", ROUGE, MERLOT_CF, 5, 8, 18, 25, ROUGE_BORDEAUX_MERLOT),
        ap("Lalande-de-Pomerol", "Bordeaux", ROUGE, MERLOT_CF, 3, 5, 10, 15, ROUGE_BORDEAUX_MERLOT),
        ap("Fronsac", "Bordeaux", ROUGE, MERLOT_CF, 3, 6, 12, 18, ROUGE_BORDEAUX_MERLOT),
        ap("Canon-Fronsac", "Bordeaux", ROUGE, MERLOT_CF, 4, 6, 12, 18, ROUGE_BORDEAUX_MERLOT),
        ap("Montagne-Saint-Émilion", "Bordeaux", ROUGE, MERLOT_CF, 2, 4, 8, 12, ROUGE_BORDEAUX_MERLOT, "Montagne St-Emilion"),
        ap("Lussac-Saint-Émilion", "Bordeaux", ROUGE, MERLOT_CF, 2, 4, 8, 12, ROUGE_BORDEAUX_MERLOT, "Lussac St-Emilion"),
        ap("Côtes de Bourg", "Bordeaux", ROUGE, MERLOT_CF, 2, 4, 8, 12, ROUGE_BORDEAUX_MERLOT, "Côtes-de-Bourg"),
        ap("Blaye - Côtes de Bordeaux", "Bordeaux", ROUGE, MERLOT_CF, 2, 3, 7, 10, ROUGE_BORDEAUX_SIMPLE, "Blaye", "Côtes de Blaye"),
        ap("Castillon - Côtes de Bordeaux", "Bordeaux", ROUGE, MERLOT_CF, 2, 4, 8, 12, ROUGE_BORDEAUX_MERLOT, "Castillon"),
        ap("Côtes de Bordeaux", "Bordeaux", ROUGE, MERLOT_CF, 1, 3, 6, 10, ROUGE_BORDEAUX_SIMPLE),
        ap("Bordeaux Supérieur", "Bordeaux", ROUGE, MERLOT_CS, 2, 3, 7, 10, ROUGE_BORDEAUX_SIMPLE),
        ap("Bordeaux", "Bordeaux", ROUGE, MERLOT_CS, 1, 2, 5, 8, ROUGE_BORDEAUX_SIMPLE),
        ap("Bordeaux", "Bordeaux", BLANC, SAUV_SEM, 0, 1, 3, 5, BLANC_BORDEAUX),
        ap("Bordeaux", "Bordeaux", ROSE, "Merlot 50-80 %, Cabernet franc et sauvignon 20-50 %", 0, 0, 1, 2, ROSE_SEC),
        ap("Entre-Deux-Mers", "Bordeaux", BLANC, SAUV_SEM, 0, 1, 3, 4, BLANC_MINERAL),
        ap("Sauternes", "Bordeaux", LIQUOREUX, SEM_SAUV, 5, 10, 30, 50, DOUX),
        ap("Barsac", "Bordeaux", LIQUOREUX, SEM_SAUV, 5, 10, 25, 40, DOUX),
        ap("Loupiac", "Bordeaux", LIQUOREUX, SEM_SAUV, 3, 5, 12, 20, DOUX),
        ap("Cadillac", "Bordeaux", LIQUOREUX, SEM_SAUV, 2, 4, 10, 15, DOUX),
        ap("Crémant de Bordeaux", "Bordeaux", EFFERVESCENT, "Sémillon, Cabernet franc", 0, 0, 2, 3, BULLES),

        // ---------------- Bourgogne ----------------
        ap("Chablis Grand Cru", "Bourgogne", BLANC, CH, 4, 7, 15, 20, BLANC_BOURGOGNE),
        ap("Chablis Premier Cru", "Bourgogne", BLANC, CH, 3, 5, 10, 15, BLANC_MINERAL, "Chablis 1er Cru"),
        ap("Chablis", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_MINERAL),
        ap("Petit Chablis", "Bourgogne", BLANC, CH, 0, 1, 2, 4, BLANC_MINERAL),
        ap("Meursault", "Bourgogne", BLANC, CH, 3, 5, 12, 18, BLANC_BOURGOGNE),
        ap("Puligny-Montrachet", "Bourgogne", BLANC, CH, 3, 6, 12, 18, BLANC_BOURGOGNE),
        ap("Chassagne-Montrachet", "Bourgogne", BLANC, CH, 3, 5, 12, 18, BLANC_BOURGOGNE),
        ap("Chassagne-Montrachet", "Bourgogne", ROUGE, PN, 3, 5, 10, 15, ROUGE_BOURGOGNE_GARDE),
        ap("Corton-Charlemagne", "Bourgogne", BLANC, CH, 5, 8, 18, 25, BLANC_BOURGOGNE),
        ap("Montrachet", "Bourgogne", BLANC, CH, 6, 10, 20, 30, BLANC_BOURGOGNE, "Bâtard-Montrachet", "Chevalier-Montrachet"),
        ap("Saint-Aubin", "Bourgogne", BLANC, CH, 2, 3, 7, 10, BLANC_BOURGOGNE),
        ap("Pouilly-Fuissé", "Bourgogne", BLANC, CH, 2, 3, 8, 12, BLANC_BOURGOGNE),
        ap("Saint-Véran", "Bourgogne", BLANC, CH, 1, 2, 4, 6, BLANC_MINERAL),
        ap("Mâcon", "Bourgogne", BLANC, CH, 0, 1, 3, 4, BLANC_MINERAL, "Mâcon-Villages", "Macon Villages"),
        ap("Rully", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE),
        ap("Mercurey", "Bourgogne", ROUGE, PN, 2, 4, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Givry", "Bourgogne", ROUGE, PN, 2, 3, 7, 10, ROUGE_BOURGOGNE_GARDE),
        ap("Gevrey-Chambertin", "Bourgogne", ROUGE, PN, 5, 8, 18, 25, ROUGE_BOURGOGNE_GARDE),
        ap("Chambertin", "Bourgogne", ROUGE, PN, 8, 12, 25, 35, ROUGE_BOURGOGNE_GARDE, "Chambertin-Clos de Bèze", "Charmes-Chambertin", "Mazis-Chambertin"),
        ap("Chambolle-Musigny", "Bourgogne", ROUGE, PN, 5, 7, 15, 22, ROUGE_BOURGOGNE_GARDE),
        ap("Morey-Saint-Denis", "Bourgogne", ROUGE, PN, 5, 7, 15, 22, ROUGE_BOURGOGNE_GARDE),
        ap("Vougeot", "Bourgogne", ROUGE, PN, 6, 10, 20, 28, ROUGE_BOURGOGNE_GARDE, "Clos de Vougeot", "Clos-Vougeot"),
        ap("Vosne-Romanée", "Bourgogne", ROUGE, PN, 5, 8, 18, 25, ROUGE_BOURGOGNE_GARDE, "Romanée-Saint-Vivant", "Richebourg", "La Tâche", "Échezeaux", "Grands-Échezeaux"),
        ap("Nuits-Saint-Georges", "Bourgogne", ROUGE, PN, 5, 7, 15, 22, ROUGE_BOURGOGNE_GARDE, "Nuits St Georges"),
        ap("Côte de Nuits-Villages", "Bourgogne", ROUGE, PN, 2, 4, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Marsannay", "Bourgogne", ROUGE, PN, 2, 4, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Fixin", "Bourgogne", ROUGE, PN, 3, 5, 10, 15, ROUGE_BOURGOGNE_GARDE),
        ap("Aloxe-Corton", "Bourgogne", ROUGE, PN, 4, 6, 12, 18, ROUGE_BOURGOGNE_GARDE),
        ap("Corton", "Bourgogne", ROUGE, PN, 6, 10, 18, 25, ROUGE_BOURGOGNE_GARDE),
        ap("Pernand-Vergelesses", "Bourgogne", ROUGE, PN, 3, 5, 10, 14, ROUGE_BOURGOGNE_GARDE),
        ap("Savigny-lès-Beaune", "Bourgogne", ROUGE, PN, 3, 4, 9, 12, ROUGE_BOURGOGNE_GARDE, "Savigny-les-Beaune"),
        ap("Beaune", "Bourgogne", ROUGE, PN, 3, 5, 12, 15, ROUGE_BOURGOGNE_GARDE),
        ap("Pommard", "Bourgogne", ROUGE, PN, 5, 8, 15, 22, ROUGE_BOURGOGNE_GARDE),
        ap("Volnay", "Bourgogne", ROUGE, PN, 4, 6, 14, 20, ROUGE_BOURGOGNE_GARDE),
        ap("Monthélie", "Bourgogne", ROUGE, PN, 3, 4, 9, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Santenay", "Bourgogne", ROUGE, PN, 3, 4, 9, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Maranges", "Bourgogne", ROUGE, PN, 2, 4, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap("Hautes-Côtes de Nuits", "Bourgogne", ROUGE, PN, 2, 3, 6, 8, ROUGE_PINOT_LEGER, "Bourgogne Hautes-Côtes de Nuits"),
        ap("Hautes-Côtes de Beaune", "Bourgogne", ROUGE, PN, 2, 3, 6, 8, ROUGE_PINOT_LEGER, "Bourgogne Hautes-Côtes de Beaune"),
        ap("Bourgogne", "Bourgogne", ROUGE, PN, 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Bourgogne Pinot Noir", "Coteaux Bourguignons"),
        ap("Bourgogne", "Bourgogne", BLANC, CH, 1, 1, 4, 6, BLANC_BOURGOGNE, "Bourgogne Chardonnay"),
        ap("Bourgogne Aligoté", "Bourgogne", BLANC, "Aligoté", 0, 1, 3, 4, BLANC_MINERAL, "Aligoté"),
        ap("Crémant de Bourgogne", "Bourgogne", EFFERVESCENT, "Chardonnay, Pinot noir", 0, 1, 3, 5, BULLES),

        // ---------------- Beaujolais ----------------
        ap("Moulin-à-Vent", "Beaujolais", ROUGE, "Gamay", 3, 5, 10, 15, ROUGE_PINOT_LEGER),
        ap("Morgon", "Beaujolais", ROUGE, "Gamay", 2, 4, 8, 12, ROUGE_PINOT_LEGER),
        ap("Fleurie", "Beaujolais", ROUGE, "Gamay", 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap("Juliénas", "Beaujolais", ROUGE, "Gamay", 1, 3, 6, 8, ROUGE_PINOT_LEGER),
        ap("Chénas", "Beaujolais", ROUGE, "Gamay", 2, 3, 7, 10, ROUGE_PINOT_LEGER),
        ap("Saint-Amour", "Beaujolais", ROUGE, "Gamay", 1, 2, 4, 6, ROUGE_PINOT_LEGER),
        ap("Chiroubles", "Beaujolais", ROUGE, "Gamay", 0, 1, 3, 5, ROUGE_PINOT_LEGER),
        ap("Régnié", "Beaujolais", ROUGE, "Gamay", 0, 1, 3, 5, ROUGE_PINOT_LEGER),
        ap("Brouilly", "Beaujolais", ROUGE, "Gamay", 0, 1, 3, 5, ROUGE_PINOT_LEGER),
        ap("Côte de Brouilly", "Beaujolais", ROUGE, "Gamay", 1, 2, 5, 7, ROUGE_PINOT_LEGER),
        ap("Beaujolais-Villages", "Beaujolais", ROUGE, "Gamay", 0, 1, 2, 4, ROUGE_PINOT_LEGER),
        ap("Beaujolais", "Beaujolais", ROUGE, "Gamay", 0, 0, 1, 3, ROUGE_PINOT_LEGER, "Beaujolais Nouveau"),

        // ---------------- Rhône ----------------
        ap("Hermitage", "Vallée du Rhône", ROUGE, "Syrah", 8, 12, 25, 35, ROUGE_RHONE_NORD),
        ap("Hermitage", "Vallée du Rhône", BLANC, "Marsanne 70-100 %, Roussanne 0-30 %", 4, 8, 20, 30, BLANC_RHONE),
        ap("Côte-Rôtie", "Vallée du Rhône", ROUGE, "Syrah 80-100 %, Viognier 0-20 %", 6, 10, 20, 25, ROUGE_RHONE_NORD),
        ap("Cornas", "Vallée du Rhône", ROUGE, "Syrah", 6, 10, 20, 25, ROUGE_RHONE_NORD),
        ap("Crozes-Hermitage", "Vallée du Rhône", ROUGE, "Syrah", 2, 3, 7, 10, ROUGE_RHONE_NORD),
        ap("Crozes-Hermitage", "Vallée du Rhône", BLANC, "Marsanne 70-100 %, Roussanne 0-30 %", 1, 2, 4, 6, BLANC_RHONE),
        ap("Saint-Joseph", "Vallée du Rhône", ROUGE, "Syrah", 2, 4, 9, 12, ROUGE_RHONE_NORD, "St-Joseph"),
        ap("Saint-Joseph", "Vallée du Rhône", BLANC, "Marsanne 70-100 %, Roussanne 0-30 %", 1, 2, 5, 8, BLANC_RHONE, "St-Joseph"),
        ap("Condrieu", "Vallée du Rhône", BLANC, "Viognier", 1, 1, 4, 6, BLANC_RHONE),
        ap("Châteauneuf-du-Pape", "Vallée du Rhône", ROUGE, "Grenache 60-80 %, Syrah 10-20 %, Mourvèdre 5-15 %, Cinsault et autres (13 cépages autorisés)", 5, 8, 18, 25, ROUGE_RHONE_SUD, "Chateauneuf du Pape"),
        ap("Châteauneuf-du-Pape", "Vallée du Rhône", BLANC, "Grenache blanc, Roussanne, Clairette", 1, 2, 6, 12, BLANC_RHONE, "Chateauneuf du Pape"),
        ap("Gigondas", "Vallée du Rhône", ROUGE, "Grenache 50-80 %, Syrah et Mourvèdre 15-50 %", 4, 6, 14, 20, ROUGE_RHONE_SUD),
        ap("Vacqueyras", "Vallée du Rhône", ROUGE, GSM, 3, 5, 10, 15, ROUGE_RHONE_SUD),
        ap("Rasteau", "Vallée du Rhône", ROUGE, GSM, 3, 5, 10, 14, ROUGE_RHONE_SUD),
        ap("Cairanne", "Vallée du Rhône", ROUGE, GSM, 3, 4, 9, 12, ROUGE_RHONE_SUD),
        ap("Lirac", "Vallée du Rhône", ROUGE, GSM, 2, 4, 9, 12, ROUGE_RHONE_SUD),
        ap("Tavel", "Vallée du Rhône", ROSE, "Grenache 40-60 %, Cinsault 15-30 %, Syrah, Mourvèdre", 0, 1, 3, 5, ROSE_GASTRO),
        ap("Vinsobres", "Vallée du Rhône", ROUGE, GSM, 2, 4, 8, 12, ROUGE_RHONE_SUD),
        ap("Côtes du Rhône Villages", "Vallée du Rhône", ROUGE, GSM, 1, 3, 6, 10, ROUGE_RHONE_SUD, "Côtes-du-Rhône-Villages"),
        ap("Côtes du Rhône", "Vallée du Rhône", ROUGE, GSM, 1, 2, 5, 8, ROUGE_RHONE_SUD, "Côtes-du-Rhône"),
        ap("Côtes du Rhône", "Vallée du Rhône", BLANC, "Grenache blanc, Viognier", 0, 0, 2, 3, BLANC_SUD, "Côtes-du-Rhône"),
        ap("Côtes du Rhône", "Vallée du Rhône", ROSE, "Grenache, Cinsault", 0, 0, 1, 2, ROSE_SEC, "Côtes-du-Rhône"),
        ap("Ventoux", "Vallée du Rhône", ROUGE, GSM, 1, 2, 4, 6, ROUGE_RHONE_SUD, "Côtes du Ventoux"),
        ap("Luberon", "Vallée du Rhône", ROUGE, GSM, 1, 2, 4, 6, ROUGE_RHONE_SUD),
        ap("Muscat de Beaumes-de-Venise", "Vallée du Rhône", LIQUOREUX, "Muscat", 0, 1, 4, 6, DOUX),

        // ---------------- Loire ----------------
        ap("Sancerre", "Loire", BLANC, "Sauvignon blanc", 1, 1, 4, 7, BLANC_MINERAL),
        ap("Sancerre", "Loire", ROUGE, PN, 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap("Pouilly-Fumé", "Loire", BLANC, "Sauvignon blanc", 1, 2, 5, 8, BLANC_MINERAL, "Blanc Fumé de Pouilly"),
        ap("Menetou-Salon", "Loire", BLANC, "Sauvignon blanc", 0, 1, 3, 5, BLANC_MINERAL),
        ap("Quincy", "Loire", BLANC, "Sauvignon blanc", 0, 1, 3, 4, BLANC_MINERAL),
        ap("Reuilly", "Loire", BLANC, "Sauvignon blanc", 0, 1, 3, 4, BLANC_MINERAL),
        ap("Touraine", "Loire", BLANC, "Sauvignon blanc", 0, 0, 2, 3, BLANC_MINERAL),
        ap("Muscadet", "Loire", BLANC, "Melon de Bourgogne", 0, 1, 3, 5, BLANC_MINERAL, "Muscadet Sèvre et Maine", "Muscadet Sevre-et-Maine"),
        ap("Vouvray", "Loire", BLANC, "Chenin blanc", 2, 4, 15, 30, BLANC_LOIRE_CHENIN),
        ap("Montlouis-sur-Loire", "Loire", BLANC, "Chenin blanc", 1, 3, 10, 15, BLANC_LOIRE_CHENIN, "Montlouis"),
        ap("Savennières", "Loire", BLANC, "Chenin blanc", 4, 7, 20, 30, BLANC_LOIRE_CHENIN),
        ap("Saumur", "Loire", BLANC, "Chenin blanc", 1, 2, 6, 10, BLANC_LOIRE_CHENIN),
        ap("Anjou", "Loire", BLANC, "Chenin blanc", 1, 2, 5, 8, BLANC_LOIRE_CHENIN),
        ap("Coteaux du Layon", "Loire", LIQUOREUX, "Chenin blanc", 3, 5, 20, 30, DOUX),
        ap("Quarts de Chaume", "Loire", LIQUOREUX, "Chenin blanc", 5, 10, 30, 50, DOUX),
        ap("Bonnezeaux", "Loire", LIQUOREUX, "Chenin blanc", 5, 10, 25, 40, DOUX),
        ap("Chinon", "Loire", ROUGE, "Cabernet franc", 2, 4, 10, 15, ROUGE_LOIRE),
        ap("Bourgueil", "Loire", ROUGE, "Cabernet franc", 2, 4, 10, 15, ROUGE_LOIRE),
        ap("Saint-Nicolas-de-Bourgueil", "Loire", ROUGE, "Cabernet franc", 1, 2, 6, 10, ROUGE_LOIRE),
        ap("Saumur-Champigny", "Loire", ROUGE, "Cabernet franc", 1, 3, 8, 12, ROUGE_LOIRE),
        ap("Anjou", "Loire", ROUGE, "Cabernet franc", 1, 2, 5, 8, ROUGE_LOIRE),
        ap("Rosé d'Anjou", "Loire", ROSE, "Grolleau, Cabernet", 0, 0, 1, 2, ROSE_SEC, "Cabernet d'Anjou"),
        ap("Crémant de Loire", "Loire", EFFERVESCENT, "Chenin blanc, Chardonnay", 0, 1, 3, 5, BULLES),

        // ---------------- Alsace ----------------
        ap("Alsace Grand Cru Riesling", "Alsace", BLANC, "Riesling", 3, 6, 15, 25, BLANC_ALSACE_SEC, "Alsace Grand Cru"),
        ap("Riesling d'Alsace", "Alsace", BLANC, "Riesling", 1, 3, 8, 12, BLANC_ALSACE_SEC, "Alsace Riesling", "Riesling"),
        ap("Pinot Gris d'Alsace", "Alsace", BLANC, "Pinot gris", 1, 3, 8, 12, BLANC_ALSACE_SEC, "Alsace Pinot Gris", "Pinot Gris"),
        ap("Gewurztraminer d'Alsace", "Alsace", BLANC, "Gewurztraminer", 1, 2, 6, 10, BLANC_AROMATIQUE, "Alsace Gewurztraminer", "Gewurztraminer"),
        ap("Muscat d'Alsace", "Alsace", BLANC, "Muscat", 0, 1, 3, 5, BLANC_AROMATIQUE, "Alsace Muscat"),
        ap("Sylvaner d'Alsace", "Alsace", BLANC, "Sylvaner", 0, 1, 3, 4, BLANC_MINERAL, "Sylvaner"),
        ap("Pinot Blanc d'Alsace", "Alsace", BLANC, "Pinot blanc, Auxerrois", 0, 1, 3, 4, BLANC_ALSACE_SEC, "Pinot Blanc"),
        ap("Pinot Noir d'Alsace", "Alsace", ROUGE, PN, 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Alsace Pinot Noir"),
        ap("Vendanges Tardives", "Alsace", LIQUOREUX, "Gewurztraminer, Pinot gris, Riesling", 3, 5, 15, 25, DOUX, "Sélection de Grains Nobles"),
        ap("Crémant d'Alsace", "Alsace", EFFERVESCENT, "Pinot blanc, Riesling, Chardonnay", 0, 1, 3, 4, BULLES),

        // ---------------- Champagne & bulles ----------------
        ap("Champagne millésimé", "Champagne", EFFERVESCENT, CHAMPAGNE, 5, 8, 15, 25, BULLES, "Champagne Millésime", "Vintage Champagne"),
        ap("Champagne", "Champagne", EFFERVESCENT, CHAMPAGNE, 0, 1, 4, 8, BULLES),
        ap("Clairette de Die", "Vallée du Rhône", EFFERVESCENT, "Muscat, Clairette", 0, 0, 1, 2, BULLES),
        ap("Blanquette de Limoux", "Languedoc", EFFERVESCENT, "Mauzac", 0, 0, 2, 3, BULLES, "Crémant de Limoux"),
        ap("Crémant du Jura", "Jura", EFFERVESCENT, "Chardonnay", 0, 1, 3, 4, BULLES),

        // ---------------- Jura & Savoie ----------------
        ap("Vin Jaune", "Jura", BLANC, "Savagnin", 7, 10, 40, 60, BLANC_BOURGOGNE, "Château-Chalon"),
        ap("Arbois", "Jura", BLANC, "Chardonnay, Savagnin", 1, 3, 8, 12, BLANC_BOURGOGNE),
        ap("Arbois", "Jura", ROUGE, "Poulsard, Trousseau, Pinot noir", 1, 2, 6, 10, ROUGE_PINOT_LEGER),
        ap("Côtes du Jura", "Jura", BLANC, "Chardonnay, Savagnin", 1, 3, 8, 12, BLANC_BOURGOGNE),
        ap("Vin de Savoie", "Savoie", BLANC, "Jacquère, Altesse", 0, 0, 2, 3, BLANC_MINERAL, "Apremont", "Chignin", "Savoie"),
        ap("Mondeuse", "Savoie", ROUGE, "Mondeuse", 2, 3, 7, 10, ROUGE_RHONE_NORD),

        // ---------------- Sud-Ouest ----------------
        ap("Madiran", "Sud-Ouest", ROUGE, "Tannat 60-80 %, Cabernet franc et sauvignon 20-40 %", 5, 8, 15, 20, ROUGE_SUD_OUEST),
        ap("Cahors", "Sud-Ouest", ROUGE, "Malbec (Côt) 70-100 %, Merlot et Tannat 0-30 %", 4, 6, 15, 20, ROUGE_SUD_OUEST),
        ap("Irouléguy", "Sud-Ouest", ROUGE, "Tannat, Cabernet franc", 3, 5, 10, 15, ROUGE_SUD_OUEST),
        ap("Bergerac", "Sud-Ouest", ROUGE, CS_MERLOT, 1, 2, 5, 8, ROUGE_BORDEAUX_SIMPLE),
        ap("Pécharmant", "Sud-Ouest", ROUGE, CS_MERLOT, 3, 5, 10, 15, ROUGE_BORDEAUX_MERLOT),
        ap("Buzet", "Sud-Ouest", ROUGE, CS_MERLOT, 2, 3, 6, 8, ROUGE_BORDEAUX_SIMPLE),
        ap("Fronton", "Sud-Ouest", ROUGE, "Négrette", 1, 2, 4, 6, ROUGE_PINOT_LEGER),
        ap("Gaillac", "Sud-Ouest", ROUGE, "Braucol, Duras, Syrah", 1, 2, 5, 8, ROUGE_LANGUEDOC),
        ap("Marcillac", "Sud-Ouest", ROUGE, "Mansois (Fer servadou)", 1, 2, 5, 8, ROUGE_LOIRE),
        ap("Jurançon", "Sud-Ouest", LIQUOREUX, "Petit et Gros Manseng", 3, 5, 15, 25, DOUX),
        ap("Jurançon sec", "Sud-Ouest", BLANC, "Gros Manseng", 1, 2, 5, 8, BLANC_SUD),
        ap("Pacherenc du Vic-Bilh", "Sud-Ouest", LIQUOREUX, "Petit Manseng", 3, 5, 12, 20, DOUX),
        ap("Monbazillac", "Sud-Ouest", LIQUOREUX, SEM_SAUV, 3, 5, 15, 25, DOUX),
        ap("Côtes de Gascogne", "Sud-Ouest", BLANC, "Colombard, Ugni blanc, Gros Manseng", 0, 0, 1, 2, BLANC_MINERAL),

        // ---------------- Languedoc-Roussillon ----------------
        ap("Pic Saint-Loup", "Languedoc", ROUGE, "Syrah, Grenache, Mourvèdre", 2, 4, 10, 14, ROUGE_LANGUEDOC),
        ap("Terrasses du Larzac", "Languedoc", ROUGE, GSM, 3, 5, 12, 15, ROUGE_LANGUEDOC),
        ap("Faugères", "Languedoc", ROUGE, "Syrah, Grenache, Carignan", 2, 4, 8, 12, ROUGE_LANGUEDOC),
        ap("Saint-Chinian", "Languedoc", ROUGE, "Syrah, Grenache, Carignan", 2, 3, 8, 12, ROUGE_LANGUEDOC),
        ap("Minervois", "Languedoc", ROUGE, "Syrah, Grenache, Carignan", 1, 3, 7, 10, ROUGE_LANGUEDOC),
        ap("Corbières", "Languedoc", ROUGE, "Carignan, Grenache, Syrah", 1, 3, 7, 10, ROUGE_LANGUEDOC),
        ap("Fitou", "Languedoc", ROUGE, "Carignan, Grenache", 2, 3, 8, 12, ROUGE_LANGUEDOC),
        ap("Languedoc", "Languedoc", ROUGE, GSM, 1, 2, 6, 8, ROUGE_LANGUEDOC, "Coteaux du Languedoc"),
        ap("Languedoc", "Languedoc", BLANC, "Grenache blanc, Roussanne, Vermentino", 0, 0, 2, 3, BLANC_SUD),
        ap("Picpoul de Pinet", "Languedoc", BLANC, "Picpoul", 0, 0, 2, 3, BLANC_MINERAL),
        ap("Collioure", "Roussillon", ROUGE, "Grenache, Syrah, Mourvèdre", 2, 3, 8, 12, ROUGE_LANGUEDOC),
        ap("Côtes du Roussillon", "Roussillon", ROUGE, "Grenache, Carignan, Syrah", 1, 3, 6, 10, ROUGE_LANGUEDOC, "Côtes du Roussillon Villages"),
        ap("Banyuls", "Roussillon", LIQUOREUX, "Grenache", 2, 5, 20, 40, MUTE),
        ap("Maury", "Roussillon", LIQUOREUX, "Grenache", 2, 5, 20, 40, MUTE),
        ap("Rivesaltes", "Roussillon", LIQUOREUX, "Grenache, Muscat", 2, 5, 20, 40, MUTE, "Muscat de Rivesaltes"),
        ap("Pays d'Oc", "Languedoc", ROUGE, "Cépages variés", 1, 2, 5, 7, ROUGE_NOUVEAU_MONDE, "IGP Pays d'Oc", "Vin de Pays d'Oc"),

        // ---------------- Provence & Corse ----------------
        ap("Bandol", "Provence", ROUGE, "Mourvèdre 50-95 %, Grenache 0-30 %, Cinsault 0-20 %", 5, 8, 18, 25, ROUGE_RHONE_SUD),
        ap("Bandol", "Provence", ROSE, "Mourvèdre, Grenache, Cinsault", 0, 1, 3, 5, ROSE_GASTRO),
        ap("Côtes de Provence", "Provence", ROSE, "Grenache 40-60 %, Cinsault 20-40 %, Syrah 0-20 %, Rolle 0-10 %", 0, 0, 1, 2, ROSE_SEC),
        ap("Côtes de Provence", "Provence", ROUGE, "Grenache, Syrah, Mourvèdre", 1, 2, 5, 8, ROUGE_RHONE_SUD),
        ap("Coteaux d'Aix-en-Provence", "Provence", ROSE, "Grenache, Cinsault", 0, 0, 1, 2, ROSE_SEC),
        ap("Cassis", "Provence", BLANC, "Marsanne, Clairette", 0, 1, 3, 5, BLANC_SUD),
        ap("Bellet", "Provence", BLANC, "Rolle (Vermentino)", 1, 2, 5, 8, BLANC_SUD),
        ap("Patrimonio", "Corse", ROUGE, "Nielluccio", 2, 3, 8, 12, ROUGE_RHONE_SUD),
        ap("Ajaccio", "Corse", ROUGE, "Sciaccarellu", 1, 2, 6, 10, ROUGE_PINOT_LEGER),
        ap("Vin de Corse", "Corse", ROSE, "Nielluccio, Sciaccarellu", 0, 0, 1, 2, ROSE_SEC, "Corse"),

        // ---------------- Étranger (quelques classiques) ----------------
        ap("Barolo", "Piémont", ROUGE, "Nebbiolo", 8, 10, 25, 30, ROUGE_ITALIE_GARDE, pays = "Italie"),
        ap("Barbaresco", "Piémont", ROUGE, "Nebbiolo", 5, 8, 18, 25, ROUGE_ITALIE_GARDE, pays = "Italie"),
        ap("Brunello di Montalcino", "Toscane", ROUGE, "Sangiovese", 8, 10, 20, 30, ROUGE_ITALIE_GARDE, "Brunello", pays = "Italie"),
        ap("Chianti Classico", "Toscane", ROUGE, "Sangiovese", 2, 4, 10, 15, ROUGE_ITALIE_GARDE, pays = "Italie"),
        ap("Chianti", "Toscane", ROUGE, "Sangiovese", 1, 2, 5, 8, ROUGE_ITALIE_GARDE, pays = "Italie"),
        ap("Amarone della Valpolicella", "Vénétie", ROUGE, "Corvina", 5, 8, 18, 25, ROUGE_ITALIE_GARDE, "Amarone", pays = "Italie"),
        ap("Valpolicella", "Vénétie", ROUGE, "Corvina", 0, 1, 3, 5, ROUGE_PINOT_LEGER, pays = "Italie"),
        ap("Prosecco", "Vénétie", EFFERVESCENT, "Glera", 0, 0, 1, 2, BULLES, pays = "Italie"),
        ap("Rioja Gran Reserva", "Rioja", ROUGE, "Tempranillo 70-90 %, Garnacha 10-20 %, Graciano et Mazuelo 0-10 %", 5, 8, 20, 30, ROUGE_ESPAGNE, pays = "Espagne"),
        ap("Rioja Reserva", "Rioja", ROUGE, "Tempranillo", 3, 5, 12, 18, ROUGE_ESPAGNE, pays = "Espagne"),
        ap("Rioja", "Rioja", ROUGE, "Tempranillo", 1, 2, 6, 10, ROUGE_ESPAGNE, "Rioja Crianza", pays = "Espagne"),
        ap("Ribera del Duero", "Castille", ROUGE, "Tempranillo", 3, 5, 12, 18, ROUGE_ESPAGNE, pays = "Espagne"),
        ap("Priorat", "Catalogne", ROUGE, "Grenache, Carignan", 4, 6, 15, 20, ROUGE_ESPAGNE, "Priorato", pays = "Espagne"),
        ap("Cava", "Catalogne", EFFERVESCENT, "Macabeo, Xarel·lo, Parellada", 0, 0, 2, 3, BULLES, pays = "Espagne"),
        ap("Porto", "Douro", LIQUOREUX, "Touriga nacional", 10, 15, 40, 60, MUTE, "Port", "Vintage Port", "Porto Vintage", pays = "Portugal"),
        ap("Mosel Riesling", "Moselle", BLANC, "Riesling", 2, 4, 15, 25, BLANC_ALSACE_SEC, "Mosel", pays = "Allemagne"),
        ap("Tokaji Aszú", "Tokaj", LIQUOREUX, "Furmint", 5, 10, 30, 50, DOUX, "Tokaji", "Tokay", pays = "Hongrie"),
        ap("Napa Valley Cabernet Sauvignon", "Californie", ROUGE, "Cabernet sauvignon", 4, 7, 15, 20, ROUGE_NOUVEAU_MONDE, "Napa Valley", pays = "États-Unis"),
        ap("Rías Baixas", "Galice", BLANC, "Albariño", 0, 1, 4, 7, BLANC_MINERAL, "Rias Baixas", "Albariño", "Albarino", pays = "Espagne"),
        ap("Rueda", "Castille-et-León", BLANC, "Verdejo", 0, 0, 2, 4, BLANC_MINERAL, "Verdejo", pays = "Espagne"),
        ap("Malbec de Mendoza", "Mendoza", ROUGE, "Malbec", 1, 3, 7, 10, ROUGE_NOUVEAU_MONDE, "Mendoza", pays = "Argentine"),

        // ---- Les mêmes appellations dans leur autre couleur (Mercurey blanc, Chinon rosé…).
        ap("Mercurey", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE),
        ap("Givry", "Bourgogne", BLANC, CH, 1, 2, 4, 7, BLANC_BOURGOGNE),
        ap("Rully", "Bourgogne", ROUGE, PN, 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap("Montagny", "Bourgogne", BLANC, CH, 1, 2, 4, 7, BLANC_BOURGOGNE, "Montagny Premier Cru"),
        ap("Bouzeron", "Bourgogne", BLANC, "Aligoté", 0, 1, 3, 5, BLANC_MINERAL),
        ap("Viré-Clessé", "Bourgogne", BLANC, CH, 1, 1, 4, 6, BLANC_MINERAL, "Vire Clesse"),
        ap("Mâcon", "Bourgogne", ROUGE, "Gamay, Pinot noir", 0, 1, 3, 4, ROUGE_PINOT_LEGER, "Mâcon-Villages", "Macon Villages"),
        ap("Beaune", "Bourgogne", BLANC, CH, 2, 3, 7, 10, BLANC_BOURGOGNE),
        ap("Savigny-lès-Beaune", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE, "Savigny-les-Beaune"),
        ap("Pernand-Vergelesses", "Bourgogne", BLANC, CH, 2, 3, 7, 10, BLANC_BOURGOGNE),
        ap("Santenay", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE),
        ap("Saint-Aubin", "Bourgogne", ROUGE, PN, 2, 3, 7, 10, ROUGE_PINOT_LEGER),
        ap("Monthélie", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE, "Monthelie"),
        ap("Marsannay", "Bourgogne", BLANC, CH, 1, 2, 5, 8, BLANC_BOURGOGNE),
        ap("Marsannay", "Bourgogne", ROSE, PN, 0, 1, 2, 4, ROSE_GASTRO),
        ap("Hautes-Côtes de Beaune", "Bourgogne", BLANC, CH, 1, 1, 4, 6, BLANC_BOURGOGNE, "Bourgogne Hautes-Côtes de Beaune"),
        ap("Hautes-Côtes de Nuits", "Bourgogne", BLANC, CH, 1, 1, 4, 6, BLANC_BOURGOGNE, "Bourgogne Hautes-Côtes de Nuits"),
        ap("Bourgogne", "Bourgogne", ROSE, PN, 0, 0, 1, 2, ROSE_SEC),
        ap("Beaujolais", "Beaujolais", BLANC, CH, 0, 1, 2, 4, BLANC_MINERAL),
        ap("Beaujolais", "Beaujolais", ROSE, "Gamay", 0, 0, 1, 2, ROSE_SEC),
        ap("Côtes de Bordeaux", "Bordeaux", BLANC, SAUV_SEM, 0, 1, 3, 5, BLANC_BORDEAUX),
        ap("Blaye - Côtes de Bordeaux", "Bordeaux", BLANC, SAUV_SEM, 0, 1, 3, 5, BLANC_BORDEAUX, "Blaye"),
        ap("Bordeaux Supérieur", "Bordeaux", BLANC, SAUV_SEM, 0, 1, 3, 5, BLANC_BORDEAUX),
        ap("Touraine", "Loire", ROUGE, "Gamay, Cabernet franc, Côt", 0, 1, 3, 5, ROUGE_LOIRE),
        ap("Touraine", "Loire", ROSE, "Gamay, Cabernet franc, Grolleau", 0, 0, 1, 2, ROSE_SEC),
        ap("Saumur", "Loire", ROUGE, "Cabernet franc", 1, 2, 5, 8, ROUGE_LOIRE),
        ap("Saumur", "Loire", EFFERVESCENT, "Chenin blanc, Chardonnay, Cabernet franc", 0, 1, 3, 5, BULLES, "Saumur brut"),
        ap("Vouvray", "Loire", EFFERVESCENT, "Chenin blanc", 0, 1, 4, 8, BULLES, "Vouvray pétillant", "Vouvray brut"),
        ap("Chinon", "Loire", BLANC, "Chenin blanc", 1, 2, 6, 10, BLANC_LOIRE_CHENIN),
        ap("Chinon", "Loire", ROSE, "Cabernet franc", 0, 0, 1, 2, ROSE_SEC),
        ap("Sancerre", "Loire", ROSE, PN, 0, 0, 1, 2, ROSE_SEC),
        ap("Menetou-Salon", "Loire", ROUGE, PN, 1, 2, 4, 6, ROUGE_PINOT_LEGER),
        ap("Reuilly", "Loire", ROUGE, PN, 0, 1, 3, 5, ROUGE_PINOT_LEGER),
        ap("Reuilly", "Loire", ROSE, "Pinot gris, Pinot noir", 0, 0, 1, 2, ROSE_SEC),
        ap("Côtes du Rhône Villages", "Vallée du Rhône", BLANC, "Grenache blanc, Clairette, Roussanne, Viognier", 0, 1, 3, 4, BLANC_SUD, "Côtes-du-Rhône-Villages"),
        ap("Lirac", "Vallée du Rhône", BLANC, "Grenache blanc, Clairette, Roussanne", 0, 1, 3, 5, BLANC_SUD),
        ap("Lirac", "Vallée du Rhône", ROSE, "Grenache, Cinsault", 0, 0, 1, 2, ROSE_GASTRO),
        ap("Ventoux", "Vallée du Rhône", BLANC, "Grenache blanc, Clairette", 0, 0, 2, 3, BLANC_SUD, "Côtes du Ventoux"),
        ap("Ventoux", "Vallée du Rhône", ROSE, "Grenache, Cinsault", 0, 0, 1, 2, ROSE_SEC, "Côtes du Ventoux"),
        ap("Luberon", "Vallée du Rhône", BLANC, "Grenache blanc, Vermentino, Roussanne", 0, 0, 2, 3, BLANC_SUD),
        ap("Luberon", "Vallée du Rhône", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC),
        ap("Côtes de Provence", "Provence", BLANC, "Rolle, Ugni blanc, Clairette", 0, 0, 2, 3, BLANC_SUD),
        ap("Coteaux d'Aix-en-Provence", "Provence", ROUGE, "Grenache, Syrah, Cabernet sauvignon", 1, 2, 5, 8, ROUGE_RHONE_SUD),
        ap("Coteaux d'Aix-en-Provence", "Provence", BLANC, "Rolle, Grenache blanc, Ugni blanc", 0, 0, 2, 3, BLANC_SUD),
        ap("Les Baux-de-Provence", "Provence", ROUGE, "Grenache, Syrah, Mourvèdre, Cabernet sauvignon, Counoise", 2, 4, 10, 15, ROUGE_RHONE_SUD, "Baux de Provence", "Baux-de-Provence"),
        ap("Les Baux-de-Provence", "Provence", ROSE, "Grenache, Syrah, Cinsault, Mourvèdre", 0, 0, 2, 3, ROSE_GASTRO, "Baux de Provence", "Baux-de-Provence"),
        ap("Les Baux-de-Provence", "Provence", BLANC, "Clairette, Grenache blanc, Vermentino, Roussanne", 0, 1, 3, 5, BLANC_SUD, "Baux de Provence", "Baux-de-Provence"),
        ap("Palette", "Provence", BLANC, "Clairette 55 % min., Grenache blanc, Ugni blanc, Bourboulenc", 2, 5, 15, 25, BLANC_RHONE),
        ap("Palette", "Provence", ROUGE, "Mourvèdre 50 % min., Grenache, Cinsault", 4, 8, 18, 25, ROUGE_RHONE_SUD),
        ap("Palette", "Provence", ROSE, "Mourvèdre, Grenache, Cinsault", 1, 1, 4, 6, ROSE_GASTRO),
        ap("Bandol", "Provence", BLANC, "Clairette, Ugni blanc, Bourboulenc", 0, 1, 4, 6, BLANC_SUD),
        ap("Patrimonio", "Corse", BLANC, "Vermentino", 0, 1, 3, 5, BLANC_SUD),
        ap("Vin de Corse", "Corse", ROUGE, "Nielluccio, Sciaccarellu, Grenache", 1, 2, 5, 8, ROUGE_RHONE_SUD, "Corse"),
        ap("Vin de Corse", "Corse", BLANC, "Vermentino", 0, 0, 2, 3, BLANC_SUD, "Corse"),
        ap("Corbières", "Languedoc", BLANC, "Grenache blanc, Bourboulenc, Roussanne", 0, 0, 2, 4, BLANC_SUD),
        ap("Corbières", "Languedoc", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC),
        ap("Languedoc", "Languedoc", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC, "Coteaux du Languedoc"),
        ap("Pays d'Oc", "Languedoc", BLANC, "Chardonnay, Sauvignon, Viognier", 0, 0, 1, 3, BLANC_SUD, "IGP Pays d'Oc", "Vin de Pays d'Oc"),
        ap("Pays d'Oc", "Languedoc", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC, "IGP Pays d'Oc", "Vin de Pays d'Oc"),
        // ---- IGP (anciens « vins de pays ») les plus courants. Garde moyenne : une grande cuvée peut aller bien au-delà
        // (fenêtre perso dans la fiche).
        ap("Pays d'Hérault", "Languedoc", ROUGE, "Syrah, Grenache, Cabernet, Merlot", 2, 3, 7, 10, ROUGE_LANGUEDOC,
            "IGP Pays d'Hérault", "Vin de Pays de l'Hérault", "Pays de l'Hérault", "Vin de Pays de l'Herault"),
        ap("Pays d'Hérault", "Languedoc", BLANC, "Chardonnay, Viognier, Sauvignon, Vermentino", 0, 1, 2, 4, BLANC_SUD,
            "IGP Pays d'Hérault", "Vin de Pays de l'Hérault", "Pays de l'Hérault"),
        ap("Pays d'Hérault", "Languedoc", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC,
            "IGP Pays d'Hérault", "Vin de Pays de l'Hérault", "Pays de l'Hérault"),
        ap("Saint-Guilhem-le-Désert", "Languedoc", ROUGE, "Cabernet sauvignon, Syrah, Merlot", 3, 6, 15, 25, ROUGE_LANGUEDOC,
            "IGP Saint-Guilhem-le-Désert", "Saint Guilhem le Desert"),
        ap("Saint-Guilhem-le-Désert", "Languedoc", BLANC, "Viognier, Chardonnay, Petit manseng", 1, 2, 6, 10, BLANC_SUD,
            "IGP Saint-Guilhem-le-Désert"),
        ap("Haute Vallée de l'Orb", "Languedoc", ROUGE, "Syrah, Grenache, Carignan", 2, 3, 7, 10, ROUGE_LANGUEDOC, "IGP Haute Vallée de l'Orb"),
        ap("Côtes de Thau", "Languedoc", BLANC, "Piquepoul, Sauvignon, Terret", 0, 0, 1, 3, BLANC_MINERAL, "IGP Côtes de Thau"),
        ap("Pays du Gard", "Languedoc", ROUGE, "Grenache, Syrah, Carignan", 1, 2, 4, 6, ROUGE_LANGUEDOC, "IGP Pays du Gard", "Vin de Pays du Gard"),
        ap("Pays du Gard", "Languedoc", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC, "IGP Pays du Gard", "Vin de Pays du Gard"),
        ap("Cévennes", "Languedoc", ROUGE, "Syrah, Grenache, Merlot", 1, 2, 4, 6, ROUGE_LANGUEDOC, "IGP Cévennes"),
        ap("Aude", "Languedoc", ROUGE, "Grenache, Syrah, Carignan", 1, 2, 4, 6, ROUGE_LANGUEDOC, "IGP Aude", "Vin de Pays de l'Aude"),
        ap("Côtes Catalanes", "Roussillon", ROUGE, "Grenache, Carignan, Syrah", 2, 3, 7, 10, ROUGE_LANGUEDOC, "IGP Côtes Catalanes"),
        ap("Côtes Catalanes", "Roussillon", BLANC, "Grenache blanc, Grenache gris, Macabeu", 0, 1, 3, 5, BLANC_SUD, "IGP Côtes Catalanes"),
        ap("Côtes Catalanes", "Roussillon", ROSE, "Grenache, Syrah", 0, 0, 1, 2, ROSE_SEC, "IGP Côtes Catalanes"),
        ap("Méditerranée", "Provence", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC, "IGP Méditerranée"),
        ap("Méditerranée", "Provence", ROUGE, "Syrah, Grenache, Merlot", 1, 2, 4, 6, ROUGE_LANGUEDOC, "IGP Méditerranée"),
        ap("Var", "Provence", ROSE, "Grenache, Cinsault, Syrah", 0, 0, 1, 2, ROSE_SEC, "IGP Var", "Vin de Pays du Var"),
        ap("Alpilles", "Provence", ROUGE, "Syrah, Grenache, Cabernet sauvignon", 2, 3, 7, 10, ROUGE_LANGUEDOC, "IGP Alpilles"),
        ap("Vaucluse", "Vallée du Rhône", ROUGE, "Grenache, Syrah", 1, 2, 4, 6, ROUGE_RHONE_SUD, "IGP Vaucluse", "Vin de Pays de Vaucluse"),
        ap("Collines Rhodaniennes", "Vallée du Rhône", ROUGE, "Syrah", 1, 3, 6, 10, ROUGE_RHONE_NORD, "IGP Collines Rhodaniennes"),
        ap("Collines Rhodaniennes", "Vallée du Rhône", BLANC, "Viognier", 0, 1, 2, 4, BLANC_RHONE, "IGP Collines Rhodaniennes"),
        ap("Ardèche", "Vallée du Rhône", ROUGE, "Syrah, Grenache, Gamay", 1, 2, 4, 6, ROUGE_RHONE_SUD, "IGP Ardèche", "Coteaux de l'Ardèche"),
        ap("Ardèche", "Vallée du Rhône", BLANC, "Chardonnay, Viognier", 0, 1, 2, 4, BLANC_SUD, "IGP Ardèche", "Coteaux de l'Ardèche"),
        ap("Côtes de Gascogne", "Sud-Ouest", ROUGE, "Merlot, Tannat, Cabernet", 1, 2, 3, 5, ROUGE_SUD_OUEST, "IGP Côtes de Gascogne"),
        ap("Côtes de Gascogne", "Sud-Ouest", ROSE, "Merlot, Cabernet, Tannat", 0, 0, 1, 2, ROSE_SEC, "IGP Côtes de Gascogne"),
        ap("Comté Tolosan", "Sud-Ouest", ROUGE, "Merlot, Cabernet, Négrette, Tannat", 1, 2, 4, 6, ROUGE_SUD_OUEST, "IGP Comté Tolosan"),
        ap("Périgord", "Sud-Ouest", ROUGE, "Merlot, Cabernet", 1, 2, 4, 6, ROUGE_BORDEAUX_SIMPLE, "IGP Périgord"),
        ap("Atlantique", "Bordeaux", ROUGE, "Merlot, Cabernet", 1, 2, 4, 6, ROUGE_BORDEAUX_SIMPLE, "IGP Atlantique"),
        ap("Val de Loire", "Loire", BLANC, "Sauvignon, Chardonnay, Chenin", 0, 0, 2, 3, BLANC_MINERAL, "IGP Val de Loire", "Vin de Pays du Jardin de la France"),
        ap("Val de Loire", "Loire", ROUGE, "Gamay, Cabernet franc, Pinot noir", 0, 1, 3, 5, ROUGE_LOIRE, "IGP Val de Loire"),
        ap("Île de Beauté", "Corse", ROUGE, "Niellucciu, Sciaccarellu, Grenache", 1, 2, 4, 6, ROUGE_LANGUEDOC, "IGP Île de Beauté", "Ile de Beaute"),
        ap("Île de Beauté", "Corse", ROSE, "Sciaccarellu, Niellucciu, Grenache", 0, 0, 1, 2, ROSE_SEC, "IGP Île de Beauté", "Ile de Beaute"),
        ap("Île de Beauté", "Corse", BLANC, "Vermentinu", 0, 0, 2, 3, BLANC_SUD, "IGP Île de Beauté", "Ile de Beaute"),
        ap("Vin de France", "France", ROUGE, "Cépages variés", 0, 1, 3, 6, ROUGE_LANGUEDOC, "Vin de table"),
        ap("Vin de France", "France", BLANC, "Cépages variés", 0, 0, 2, 3, BLANC_SUD, "Vin de table"),
        ap("Vin de France", "France", ROSE, "Cépages variés", 0, 0, 1, 2, ROSE_SEC, "Vin de table"),
        ap("Bergerac", "Sud-Ouest", BLANC, SAUV_SEM, 0, 1, 2, 4, BLANC_BORDEAUX),
        ap("Bergerac", "Sud-Ouest", ROSE, "Merlot, Cabernet", 0, 0, 1, 2, ROSE_SEC),
        ap("Gaillac", "Sud-Ouest", BLANC, "Mauzac, Loin de l'œil, Sauvignon", 0, 0, 2, 4, BLANC_SUD),
        ap("Côtes du Jura", "Jura", ROUGE, "Poulsard, Trousseau, Pinot noir", 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap("Vin de Savoie", "Savoie", ROUGE, "Gamay, Mondeuse, Pinot noir", 0, 1, 3, 5, ROUGE_PINOT_LEGER, "Savoie"),
    )

    private val parId = toutes.associateBy { it.id }

    /** La même appellation dans une autre couleur (ex. Bordeaux rouge → Bordeaux blanc), si elle existe. */
    fun enCouleur(ap: Appellation, couleur: Couleur): Appellation? =
        if (ap.couleur == couleur) ap else toutes.firstOrNull { it.nom == ap.nom && it.couleur == couleur }

    fun parId(id: String): Appellation? = parId[id]

    /** Pour la saisie manuelle : recherche par début de mot, sans accents. */
    fun rechercher(saisie: String, limite: Int = 20): List<Appellation> {
        val q = Texte.normaliser(saisie)
        if (q.isBlank()) return toutes.take(limite)
        return toutes.filter { ap -> (listOf(ap.nom) + ap.alias).any { Texte.normaliser(it).contains(q) } }.take(limite)
    }
}
