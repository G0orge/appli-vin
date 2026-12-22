"""
Prépare vin-core/donnees/vins-connus.tsv à partir de la base X-Wines (licence CC0) :
https://github.com/rogerioxavier/X-Wines — fichier XWines_Full_100K_wines.csv (Google Drive du projet).

Dans cette liste, « RegionName » est la région du domaine, pas toujours l'appellation du vin : « Southern Rhône » pour
un Vacqueyras, « Bourgogne » pour un Gevrey-Chambertin. L'appellation est alors lue dans le nom du vin (appellation_du_vin).
Quand le nom ne la donne pas non plus, une appellation courante de la région est supposée, et marquée d'un « ~ ».

Usage : python3 -I outils/vins_connus.py XWines_Full_100K_wines.csv vin-core/src/main/kotlin/fr/fredo/vin/core/BaseAppellations.kt sortie.tsv

Format de sortie (une ligne par vin, champs séparés par des tabulations) :
  domaine  cuvée  couleur(R/B/O/E/L)  appellation (« ~ » devant : supposée)  cépages  degré
La cuvée est vide pour le « grand vin » (nom = juste l'appellation, « Pauillac (Grand Cru Classé) »).
"""
import ast, csv, re, sys, unicodedata

def norm(s):
    s = unicodedata.normalize('NFD', re.sub('[‘’]', "'", s)).encode('ascii', 'ignore').decode().upper().replace('Œ', 'OE')
    mots = re.sub(r'[^A-Z0-9]+', ' ', s).split()
    return ' '.join({'ST': 'SAINT', 'STE': 'SAINTE', '1ER': 'PREMIER'}.get(m, m) for m in mots)

COULEUR = {'Red': 'R', 'White': 'B', 'Rosé': 'O', 'Sparkling': 'E', 'Dessert': 'L', 'Dessert/Port': 'L'}
CEPAGES = {
    'Syrah/Shiraz': 'Syrah', 'Carignan/Cariñena': 'Carignan', 'Mourvedre': 'Mourvèdre', 'Monastrell': 'Mourvèdre',
    'Grenache': 'Grenache', 'Garnacha': 'Grenache', 'Cabernet Sauvignon': 'Cabernet sauvignon', 'Cabernet Franc': 'Cabernet franc',
    'Pinot Noir': 'Pinot noir', 'Pinot Meunier': 'Meunier', 'Pinot Blanc': 'Pinot blanc', 'Pinot Gris': 'Pinot gris',
    'Sauvignon Blanc': 'Sauvignon blanc', 'Sauvignon Gris': 'Sauvignon gris', 'Chenin Blanc': 'Chenin blanc',
    'Grenache Blanc': 'Grenache blanc', 'Petit Verdot': 'Petit verdot', 'Petit Manseng': 'Petit manseng',
    'Gros Manseng': 'Gros manseng', 'Melon de Bourgogne': 'Melon de Bourgogne', 'Muscat Blanc': 'Muscat blanc',
    'Malbec': 'Malbec', 'Cot': 'Malbec', 'Sémillon': 'Sémillon', 'Semillon': 'Sémillon', 'Rolle/Vermentino': 'Vermentino',
}
def cepage(g):
    return CEPAGES.get(g) or g.split('/')[0]

# Mots qui ne distinguent pas une cuvée (couleur, classement, type).
GENERIQUES = set('''ROUGE BLANC BLANCS ROSE RED WHITE BRUT EXTRA NATURE SEC DEMI DOUX GRAND GRANDS CRU CRUS CLASSE
PREMIER VIN VINS CHATEAU DOMAINE DE DU DES LA LE LES D L ET AOC AOP IGP CHAMPAGNE CREMANT VILLAGES SUPERIEUR
CUVEE AND THE OF A EN'''.split())

# ------------------------------------------------------------------ Appellation du vin

COULEUR_FICHE = {'ROUGE': 'R', 'BLANC': 'B', 'ROSE': 'O', 'EFFERVESCENT': 'E', 'LIQUOREUX': 'L'}

def lire_fiches(base):
    """Fiches françaises de l'appli : {nom ou autre nom normalisé: {couleur: nom de la fiche}}, et région de chaque fiche."""
    fiches, regions = {}, {}
    for l in open(base, encoding='utf-8'):
        m = re.search(r'ap\("([^"]+)", "([^"]+)", ([A-Z]+), (.*)', l)
        if not m or 'pays = ' in l:
            continue
        alias = re.findall(r'"([^"]+)"', re.sub(r'^("[^"]*"|\w+),', '', m[4]))
        regions[m[1]] = m[2]
        for n in [m[1]] + alias:
            fiches.setdefault(norm(n), {}).setdefault(COULEUR_FICHE[m[3]], m[1])
    return fiches, regions

# Orthographes de X-Wines, trop ambiguës pour servir d'autre nom dans l'appli (« Château l'Ermitage »).
AUTRES_NOMS = {
    'CROZES ERMITAGE': 'Crozes-Hermitage', 'COTEAUX BOURGUIGNON': 'Coteaux Bourguignons',
    'COTED DU RHONE': 'Côtes du Rhône', 'CHATEAUNEUF DU PAPA': 'Châteauneuf-du-Pape',
    'CROS PLANT DU PAYS NANTAIS': 'Gros Plant du Pays Nantais', 'VIN DE PAYS DE L HERAULT': "Pays d'Hérault",
    'PAYS DE L HERAULT': "Pays d'Hérault", 'COTE CHALONNAISE': 'Bourgogne',
    'PASSETOUTGRAINS': 'Bourgogne Passe-Tout-Grains', 'BOURGOGNE PASSETOUTGRAINS': 'Bourgogne Passe-Tout-Grains', 'CHAUME': 'Coteaux du Layon',
}
AUTRES_NOMS_RHONE = {'ERMITAGE': 'Hermitage'}

# Autres noms de fiches qui sont surtout des cépages ou des mots courants : ignorés dans le nom d'un vin.
AMBIGUS = set('''PINEAU FLOC CERDON GENTIL CLAIRET MAURES CASSIS LANDES ESTAING URFE GRAVES BLAYE FLEURIE CADILLAC MOULIS
CASTILLON MARGAUX QUINCY MOSELLE CALVADOS YONNE GERS ORLEANS BOUTENAC BOUZY KLEVENER ROUSSETTE'''.split()) | {
    'GRIS DE GRIS', 'L ETOILE', 'VIN DE PAILLE', 'CHAUME', 'VIN DE TABLE', 'SAINT AMOUR', 'MOULIN A VENT', 'COTE DE BEAUNE'}
# … sauf si la région du domaine les confirme.
REGIONS_DES_AMBIGUS = {
    'GRAVES': 'BORDEAUX', 'BLAYE': 'BORDEAUX', 'CADILLAC': 'BORDEAUX', 'MOULIS': 'BORDEAUX MEDOC', 'CASTILLON': 'BORDEAUX',
    'MARGAUX': 'BORDEAUX MEDOC', 'FLEURIE': 'BEAUJOLAIS', 'SAINT AMOUR': 'BEAUJOLAIS', 'MOULIN A VENT': 'BEAUJOLAIS',
    'L ETOILE': 'JURA', 'VIN DE PAILLE': 'JURA ARBOIS ETOILE', 'CHAUME': 'LOIRE LAYON ANJOU', 'QUINCY': 'UPPER LOIRE LOIRE VALLEY', 'CASSIS': 'PROVENCE', 'CERDON': 'BUGEY SAVOIE', 'COTE DE BEAUNE': 'BOURGOGNE COTE DE BEAUNE',
}
CEPAGES_ALSACE = {'RIESLING', 'PINOT GRIS', 'PINOT BLANC', 'PINOT NOIR', 'GEWURZTRAMINER', 'SYLVANER', 'MUSCAT', 'SGN',
                  'VENDANGES TARDIVES', 'SELECTION DE GRAINS NOBLES'}

# Appellations régionales : une appellation plus précise dans le nom du vin l'emporte toujours sur elles.
REGIONALES = {'Bourgogne', 'Bordeaux', 'Bordeaux Supérieur', 'Languedoc', 'Alsace', 'Beaujolais', 'Côtes du Rhône',
              'Côtes du Rhône Villages', 'Côtes de Bordeaux', 'Médoc', 'Vin de France', "Pays d'Oc", 'Touraine', 'Anjou', 'Mâcon',
              'Côtes de Provence', 'Côte de Beaune', 'Vin de Savoie', 'Vin de Corse', 'Méditerranée', 'Val de Loire'}

def noms_lus(nom, region, fiches):
    """Les noms d'appellation écrits dans le nom du vin, sans ceux contenus dans un nom plus long."""
    mots = norm(nom).split()
    rhone = 'RHONE' in region or 'HERMITAGE' in region
    trouves = []
    for i in range(len(mots)):
        for j in range(len(mots), i, -1):
            n = ' '.join(mots[i:j])
            if n in fiches and n not in CEPAGES_ALSACE or n in CEPAGES_ALSACE and region.startswith('ALSACE') and n in fiches \
                    or n in AUTRES_NOMS or rhone and n in AUTRES_NOMS_RHONE:
                if n in AMBIGUS and n not in region and not any(r in region for r in REGIONS_DES_AMBIGUS.get(n, '').split()):
                    continue
                if n == 'SAINT AUBIN' and mots[j:j + 1] == ['DE']:
                    continue  # Saint-Aubin-de-Branne, Saint-Aubin-de-Luigne
                if not any(a <= i and j <= b for a, b, _ in trouves):
                    trouves.append((i, j, n))
                break
    return [n for _, _, n in trouves]

def fiches_lues(nom, region, fiches):
    """Les appellations du nom du vin : [{couleur: fiche}]. Un climat entre guillemets ne compte qu'à défaut d'autre chose."""
    autres = AUTRES_NOMS | AUTRES_NOMS_RHONE
    for texte in (re.sub(r"'[^']{4,}('|$)", ' ', nom.replace("d'", 'd ').replace("l'", 'l ').replace("L'", 'L ').replace("D'", 'D ')), nom):
        lus = [fiches.get(norm(autres.get(n, n)), {}) for n in noms_lus(texte, norm(region), fiches)]
        if lus:
            return lus
    return []

def appellation_du_vin(nom, region, c, fiches, regions):
    """
    L'appellation lue dans le nom du vin, si elle est plus sûre que la région du domaine ; sinon None.
    Celle de la région est gardée quand le nom du vin la répète.
    """
    lues = ['Champagne' if f[c] == 'Champagne millésimé' else f[c] for f in fiches_lues(nom, region, fiches) if c in f]
    if not lues:
        return None
    r, n = norm(region), norm(nom)
    # Les crus de Chablis et d'Alsace : « Chablis Montmains 1er Cru », « Riesling Grand Cru Brand ».
    if lues[-1] == 'Chablis' and re.search(r'(PREMIER|GRAND) CRU', r + n):
        return 'Chablis Grand Cru' if 'GRAND CRU' in r + n else 'Chablis Premier Cru'
    if c == 'B' and regions[lues[-1]] == 'Alsace' and 'GRAND CRU' in r + n:
        return 'Alsace Grand Cru Riesling' if 'RIESLING' in n else 'Alsace Grand Cru'
    deLaRegion = fiches.get(r, {}).get(c)
    if deLaRegion in lues and deLaRegion not in REGIONALES:
        return None
    if f' {r} ' in f' {n} ' and all(f in REGIONALES for f in lues):
        return None  # « Languedoc La Clape »
    # L'appellation est écrite à la fin, parfois suivie de la régionale (« Moulin-à-Vent, cru du Beaujolais »).
    derniere = lues[-1]
    if derniere in REGIONALES:
        return next((f for f in reversed(lues) if f not in REGIONALES and regions[f] == regions[derniere]), derniere)
    return derniere

# Appellation supposée quand ni la région ni le nom du vin ne la donnent, par région de X-Wines et couleur.
# Ce sont le plus souvent des vins de cépage (IGP ou Vin de France).
VDF = 'Vin de France'
SUPPOSEES = {
    'Languedoc-Roussillon': dict(R="Pays d'Oc", B="Pays d'Oc", O="Pays d'Oc", L="Pays d'Oc", E=VDF),
    'Languedoc': dict(L="Pays d'Oc", E=VDF),
    "Pays d'Oc": dict(E=VDF),
    'Hérault': dict(B="Pays d'Hérault", O="Pays d'Hérault", R="Pays d'Hérault"),
    'Saint-Drézéry': dict(R='Languedoc', B='Languedoc', O='Languedoc'),
    'Saint-Saturnin': dict(R='Languedoc', O='Languedoc'),
    'Sommières': dict(R='Languedoc'),
    'Val de Montferrand': dict(B="Pays d'Hérault"),
    'Terrasses du Larzac': dict(B="Pays d'Hérault"),
    'Pic Saint-Loup': dict(B='Languedoc'),
    'La Clape': dict(O='Languedoc'),
    'Minervois La Livinière': dict(O='Minervois'),
    'Muscat de Frontignan': dict(B="Pays d'Oc"),
    'Rivesaltes': dict(R='Côtes Catalanes', B='Côtes Catalanes', O='Côtes Catalanes'),
    'Maury': dict(O='Côtes du Roussillon', B='Côtes Catalanes'),
    'Côtes Catalanes': dict(L='Muscat de Rivesaltes'),
    'Southern Rhône': dict(R='Côtes du Rhône', B='Côtes du Rhône', O='Côtes du Rhône', E=VDF, L=VDF),
    'Rhone Valley': dict(R='Comtés Rhodaniens', B='Comtés Rhodaniens', O='Comtés Rhodaniens', E=VDF, L=VDF),
    'Northern Rhône': dict(R='Collines Rhodaniennes', B='Collines Rhodaniennes', O='Collines Rhodaniennes'),
    'Côtes-du-Rhône': dict(E=VDF, L=VDF), 'Ardèche': dict(E=VDF, L=VDF), 'Condrieu': dict(R='Collines Rhodaniennes'),
    'Côte-Rôtie': dict(B='Collines Rhodaniennes'), 'Saint-Joseph': dict(E=VDF, O='Collines Rhodaniennes'),
    'Châteauneuf-du-Pape': dict(O='Côtes du Rhône'), 'Gigondas': dict(O='Côtes du Rhône', B='Côtes du Rhône', E=VDF),
    'Tavel': dict(R='Côtes du Rhône', B='Côtes du Rhône'), 'Rasteau': dict(B='Côtes du Rhône', O='Côtes du Rhône'),
    'Beaumes-de-Venise': dict(B='Côtes du Rhône'), 'Costières-de-Nîmes': dict(L=VDF),
    'Coteaux des Baronnies': dict(O='Méditerranée', B='Méditerranée'),
    'Gard': dict(R='Pays du Gard', B='Pays du Gard', O='Pays du Gard'), 'Cevennes': dict(B='Cévennes', R='Cévennes'),
    'Provence': dict(R='Côtes de Provence', B='Côtes de Provence', O='Côtes de Provence', E=VDF, L=VDF),
    'Côtes de Provence': dict(E=VDF), 'Var': dict(E=VDF), 'Méditerranée': dict(E=VDF), 'Bandol': dict(L=VDF),
    'Sable de Camargue': dict(E=VDF),
    'Corsica': dict(R='Vin de Corse', B='Vin de Corse', O='Vin de Corse', L='Muscat du Cap Corse'), 'Ile de Beaute': dict(L='Muscat du Cap Corse'),
    'Loire Valley': dict(R='Val de Loire', B='Val de Loire', O='Val de Loire', E=VDF, L=VDF),
    'Lower Loire': dict(E=VDF), 'Middle Loire': dict(R='Anjou', B='Anjou', O='Val de Loire', L='Coteaux du Layon', E=VDF),
    'Upper Loire': dict(R='Val de Loire', B='Val de Loire', O='Val de Loire', E=VDF),
    'Pays Nantais': dict(R='Val de Loire', B='Val de Loire', O='Val de Loire', E=VDF),
    'Muscadet-Sevre et Maine': dict(E=VDF, R='Val de Loire', O='Val de Loire'), 'Coteaux du Vendômois': dict(E=VDF),
    'Pouilly-Fumé': dict(O='Val de Loire', R='Val de Loire'), 'Savennières': dict(E='Crémant de Loire'), 'Chinon': dict(E='Touraine'),
    'Anjou': dict(L='Coteaux du Layon'), 'Saumur': dict(L='Coteaux de Saumur'), 'Touraine': dict(L='Vouvray'),
    'Vouvray': dict(R='Touraine'),
    'Côte de Beaune': dict(R='Bourgogne', B='Bourgogne', E='Crémant de Bourgogne', L=VDF, O='Bourgogne'),
    'Côte de Nuits': dict(R='Bourgogne', B='Bourgogne', E='Crémant de Bourgogne', O='Bourgogne'),
    'Côte Chalonnaise': dict(R='Bourgogne', B='Bourgogne', E='Crémant de Bourgogne', O='Bourgogne'),
    'Mâconnais': dict(R='Mâcon', B='Mâcon', O='Mâcon', E='Crémant de Bourgogne'),
    'Montagny': dict(R='Bourgogne'), 'Chablis': dict(R='Bourgogne', E='Crémant de Bourgogne', O='Bourgogne'),
    'Beaune': dict(E=VDF, O=VDF), 'Mercurey': dict(O='Bourgogne'), 'Bourgogne': dict(L=VDF),
    'Pommard': dict(B='Bourgogne'), 'Volnay': dict(B='Bourgogne'), 'Vosne-Romanée': dict(B='Bourgogne'),
    'Gevrey-Chambertin': dict(B='Bourgogne'), 'Nuits-Saint-Georges': dict(E='Crémant de Bourgogne'),
    'Saone-et-Loire': dict(B='Bourgogne', R='Saône-et-Loire'), 'Beaujolais': dict(E=VDF, L=VDF),
    'Champagne': dict(R='Coteaux Champenois', B='Coteaux Champenois'),
    'Alsace': dict(O="Pinot Noir d'Alsace"), "Crémant d'Alsace": dict(R="Pinot Noir d'Alsace", B='Alsace'),
    'Jura': dict(R='Côtes du Jura', B='Côtes du Jura', L='Macvin du Jura', E='Crémant du Jura'),
    'Savoie': dict(E='Crémant de Savoie'), 'Bugey': dict(E='Bugey Cerdon', O=VDF), 'Isere': dict(E=VDF, R='Isère', B='Isère'),
    'Franche-Comte': dict(R='Franche-Comté', B='Franche-Comté'), 'Vins des Allobroges': dict(B='Vin des Allobroges'),
    'Libournais': dict(R='Bordeaux', B='Bordeaux', O='Bordeaux', E=VDF), 'Bordeaux': dict(L=VDF), 'Bordeaux Moelleux': dict(L=VDF),
    'Médoc': dict(B='Bordeaux', O='Bordeaux'), 'Haut-Médoc': dict(B='Bordeaux'), 'Margaux': dict(B='Bordeaux', O='Bordeaux'),
    'Pauillac': dict(B='Bordeaux'), 'Saint-Estèphe': dict(B='Bordeaux'), 'Saint-Émilion': dict(B='Bordeaux', L=VDF),
    'Saint-Émilion Grand Cru': dict(B='Bordeaux'), 'Lussac-Saint-Émilion': dict(B='Bordeaux', O='Bordeaux'),
    'Pessac-Léognan': dict(O='Bordeaux'), 'Sauternes': dict(R='Bordeaux', B='Bordeaux'), 'Entre-deux-Mers': dict(R='Bordeaux'),
    'Premières Côtes de Bordeaux': dict(O='Bordeaux'),
    'South West France': dict(R='Comté Tolosan', B='Comté Tolosan', O='Comté Tolosan', L='Côtes de Gascogne', E=VDF),
    'Comté Tolosan': dict(E=VDF, L=VDF), 'Gascogne': dict(R='Côtes de Gascogne', B='Côtes de Gascogne', O='Côtes de Gascogne', L='Côtes de Gascogne'),
    'Guyenne': dict(R='Bergerac', B='Bergerac', O='Bergerac', L='Côtes de Bergerac'), 'Bergerac': dict(L='Côtes de Bergerac'),
    'Côtes de Duras': dict(L=VDF), 'Perigord': dict(O='Périgord', R='Périgord', B='Périgord'),
    'Cahors': dict(B='Côtes du Lot', O='Côtes du Lot'), 'Madiran': dict(B='Pacherenc du Vic-Bilh'), 'Tursan': dict(L=VDF),
    'Pyrenées': dict(B='Irouléguy', R='Irouléguy', L=VDF), 'Jurançon': dict(B='Jurançon sec'),
    'Puy-de-Dome': dict(B='Puy-de-Dôme', R='Puy-de-Dôme', O="Côtes d'Auvergne"), 'Limoux': dict(E='Crémant de Limoux'),
    'Saumur-Champigny': dict(B='Saumur'), 'Aloxe-Corton': dict(B='Bourgogne'), 'Pouilly-Fuissé': dict(R='Bourgogne'),
    "Montagny 1er Cru 'Les Resses'": dict(R='Bourgogne'), 'Côtes de Thongue': dict(E=VDF),
    'Coteaux de Narbonne': dict(B="Pays d'Oc"), 'Vallee du Paradis': dict(O="Pays d'Oc"),
    'Vin de Pays': dict(R=VDF, B=VDF, O=VDF, L=VDF),
}

# Vins connus dont ni la région ni le nom ne donnent l'appellation : (domaine, début de cuvée ou '' pour tous, couleurs, appellation).
CERTAINES = [
    ('Domaines Ott', 'Château Romassan', 'RO', 'Bandol'), ('Domaines Ott', 'By.Ott', 'O', 'Côtes de Provence'),
    ('Domaines Ott', 'Clos Mireille', 'B', 'Côtes de Provence'), ('Triennes', '', 'RBO', 'Méditerranée'),
    ('Mas de la Dame', 'Coin Caché', 'RB', 'Les Baux-de-Provence'),
    ('Château Vignelaure', 'La Source', 'R', "Coteaux d'Aix-en-Provence"), ('Château Pigoudet', '', 'O', "Coteaux d'Aix-en-Provence"),
    ('Bénédicte et Stéphane Tissot', '', 'RB', 'Arbois'), ('Désiré Petit', 'Château-Chalon', 'B', 'Château-Chalon'),
    ("Château d'Yquem", 'Y', 'B', 'Bordeaux'), ('Château Lynch-Bages', 'Blanc de Lynch', 'B', 'Bordeaux'),
    ("Cos d'Estournel", '', 'B', 'Bordeaux'), ('Chateau Palmer', 'Vin Blanc', 'B', VDF),
    ('Bollinger', 'La Côte Aux Enfants', 'R', 'Coteaux Champenois'), ('Larmandier-Bernier', 'Vertus', 'R', 'Coteaux Champenois'),
    ('La Grange des Pères', '', 'RB', "Pays d'Hérault"), ('Mas de Daumas Gassac', '', 'B', 'Saint-Guilhem-le-Désert'),
    ('M. Chapoutier', 'Domaine de Bila-Haut Occultum', 'R', 'Côtes du Roussillon Villages'),
    ('Domaine Jean-Louis Chave', 'Clos Florentin', 'R', 'Saint-Joseph'),
    ('Yves Cuilleron', '', 'RBO', 'Collines Rhodaniennes'), ('Domaine Georges Vernay', '', 'RB', 'Collines Rhodaniennes'),
    ('Michel & Stéphane Ogier', 'Viognier de Rosine', 'B', 'Collines Rhodaniennes'), ('Jean-Michel Gerin', 'La Champine', 'B', 'Collines Rhodaniennes'),
    ('La Vieille Ferme', 'Rouge', 'R', VDF), ('La Vieille Ferme', 'Blanc', 'B', VDF),
    ('Paul Jaboulet Aîné', 'Parallèle 45', 'O', 'Côtes du Rhône'), ('Domaine Gassier', '', 'RB', 'Pays du Gard'),
    ('Domaine Lafage', '', 'RBO', 'Côtes Catalanes'), ('Cazes', '', 'RB', 'Côtes Catalanes'),
    ('Mas Amiel', 'Vintage', 'L', 'Maury'), ('Mas Amiel', 'Vin Doux Naturel', 'L', 'Maury'),
    ('Domaine Tempier', '', 'RO', 'Bandol'), ('Listel', 'Brut', 'E', VDF),
    ('Bouvet-Ladubay', '', 'E', 'Saumur'), ('Vignerons Ardéchois', '', 'RBO', 'Ardèche'),
    ('Louis Latour', 'Duet', 'B', 'Ardèche'), ('Louis Latour', 'Domaine de Valmoissine', 'R', 'Var'),
]
# Dans la liste, mais ce ne sont pas des vins (eaux-de-vie, apéritif, boisson aromatisée).
PAS_DU_VIN = re.compile(r'Marc de (Provence|Bourgogne)|Eau-de-Vie|^Lillet |^Chocolate In a Bottle ')

def region_connue(region, c, fiches):
    """La région désigne une fiche dans cette couleur (même recherche que VinsConnus.appellationsDe)."""
    if (norm(region), c) in REGIONS_AUTRE_NOM:
        return True
    for nom in dict.fromkeys([norm(region), norm(re.sub(r"'[^']*'?|\"[^\"]*\"?", ' ', region))]):
        mots = nom.split()
        if fiches.get(nom) and c not in fiches[nom]:
            return False
        while mots and norm(region) != 'LANGUEDOC ROUSSILLON':
            if c in fiches.get(' '.join(mots), {}):
                return True
            mots.pop()
    return False

# Régions traduites par VinsConnus.autresNoms dans l'appli.
REGIONS_AUTRE_NOM = {('ALSACE', 'R'), ('ALSACE', 'L'), ('ALSACE', 'E'), ('BOURGOGNE', 'E'), ('BORDEAUX', 'E'), ('JURA', 'E'),
                     ('COTES DU JURA', 'E'), ('COTES DU JURA', 'L'), ('ANJOU', 'O'), ('PREMIERES COTES DE BLAYE', 'R'),
                     ('PREMIERES COTES DE BLAYE', 'B'), ('PREMIERES COTES DE BORDEAUX', 'R'), ('MONTPEYROUX', 'R')}

def rattacher(domaine, nom, region, c, fiches, regions):
    """(appellation à écrire, couleur) du vin : lue dans son nom, celle de la région, sinon supposée."""
    # Moelleux classés « blancs » (Coteaux du Layon) ou secs classés « doux » (Château-Chalon) par X-Wines.
    autre = {'B': 'L', 'L': 'B'}.get(c)
    if autre:
        for f in fiches_lues(nom, region, fiches):
            if set(f) == {autre}:
                return f[autre], autre
    lue = appellation_du_vin(nom, region, c, fiches, regions)
    if lue:
        return lue, c
    if region_connue(region, c, fiches):
        return region, c
    if region == 'Champagne' and c in 'LO':
        return region, 'E'  # champagnes doux ou rosés
    for d, debut, couleurs, a in CERTAINES:
        if d == domaine and c in couleurs and nom.startswith(debut):
            return a, c
    if autre and region not in SUPPOSEES and set(fiches.get(norm(region), {})) == {autre}:
        return region, autre
    supposee = SUPPOSEES.get(region, {}).get(c)
    return ('~' + supposee if supposee else region), c

def main(src, base, sortie):
    appellations = set()
    for m in re.finditer(r'ap\("([^"]+)"[^\n]*', open(base, encoding='utf-8').read()):
        appellations.add(norm(m.group(1)))
        for alias in re.findall(r'"([^"]+)"', m.group(0)[m.group(0).find(')') :]):
            appellations.add(norm(alias))
    fiches, regions = lire_fiches(base)
    lignes = set()
    for w in csv.DictReader(open(src, encoding='utf-8')):
        if w['Country'] != 'France':
            continue
        domaine = w['WineryName'].strip()
        region = w['RegionName'].strip().replace('’', "'")
        if PAS_DU_VIN.search(f"{domaine} {w['WineName']}"):
            continue
        appellation, couleur = rattacher(domaine, w['WineName'], region, COULEUR.get(w['Type'], ''), fiches, regions)
        mots = w['WineName'].split()
        retirer = {norm(region)} | appellations
        # On retire l'appellation au début ou à la fin du nom : « Côte-Rôtie Brune & Blonde » -> « Brune & Blonde ».
        change = True
        while change and mots:
            change = False
            for k in range(min(5, len(mots)), 0, -1):
                if norm(' '.join(mots[:k])) in retirer:
                    mots = mots[k:]; change = True; break
                if norm(' '.join(mots[-k:])) in retirer:
                    mots = mots[:-k]; change = True; break
        # Reste d'un nom incomplet : « Prestige Côtes du (Luberon) ».
        cuvee = re.sub(r"[\s-]+(Côtes?|Coteaux)[ -](du|de|des|d')$", '', ' '.join(mots)).strip(" -,&'")
        motsDomaine = set(norm(domaine).split())
        distinctifs = [m for m in norm(cuvee).split() if m not in GENERIQUES and m not in motsDomaine and len(m) >= 3]
        if not distinctifs:
            cuvee = ''
        cepages = ', '.join(dict.fromkeys(cepage(g) for g in ast.literal_eval(w['Grapes'])))
        degre = w['ABV'].strip().replace('.0', '').replace('.', ',')
        ligne = (domaine, cuvee, couleur, appellation, cepages, degre)
        if any('\t' in c or '\n' in c for c in ligne):
            continue
        lignes.add(ligne)
    # Un seul « grand vin » par domaine, couleur et appellation : celui dont la liste de cépages est la plus complète.
    meilleurs = {}
    for l in sorted(lignes):
        cle = (l[0], l[1], l[2], l[3])
        if cle not in meilleurs or len(l[4].split(',')) > len(meilleurs[cle][4].split(',')):
            meilleurs[cle] = l
    lignes = set(meilleurs.values())
    with open(sortie, 'w', encoding='utf-8', newline='\n') as f:
        f.write('# Vins français de la base X-Wines (CC0, https://github.com/rogerioxavier/X-Wines, données de 2022).\n')
        f.write('# domaine\tcuvée\tcouleur\tappellation\tcépages\tdegré\n')
        for l in sorted(lignes, key=lambda l: (norm(l[0]), norm(l[1]), l[2:])):
            f.write('\t'.join(l) + '\n')
    print(len(lignes), 'vins')

if __name__ == '__main__':
    main(*sys.argv[1:])
