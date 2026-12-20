"""
Prépare vin-core/donnees/vins-connus.tsv à partir de la base X-Wines (licence CC0) :
https://github.com/rogerioxavier/X-Wines — fichier XWines_Full_100K_wines.csv (Google Drive du projet).

Usage : python3 -I outils/vins_connus.py XWines_Full_100K_wines.csv vin-core/src/main/kotlin/fr/fredo/vin/core/BaseAppellations.kt sortie.tsv

Format de sortie (une ligne par vin, champs séparés par des tabulations) :
  domaine  cuvée  couleur(R/B/O/E/L)  appellation-ou-région  cépages  degré
La cuvée est vide pour le « grand vin » (nom = juste l'appellation, « Pauillac (Grand Cru Classé) »).
"""
import ast, csv, re, sys, unicodedata

def norm(s):
    s = unicodedata.normalize('NFD', s).encode('ascii', 'ignore').decode().upper().replace('Œ', 'OE')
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

def main(src, base, sortie):
    appellations = set()
    for m in re.finditer(r'ap\("([^"]+)"[^\n]*', open(base, encoding='utf-8').read()):
        appellations.add(norm(m.group(1)))
        for alias in re.findall(r'"([^"]+)"', m.group(0)[m.group(0).find(')') :]):
            appellations.add(norm(alias))
    lignes = set()
    for w in csv.DictReader(open(src, encoding='utf-8')):
        if w['Country'] != 'France':
            continue
        domaine = w['WineryName'].strip()
        region = w['RegionName'].strip()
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
        cuvee = ' '.join(mots).strip(" -,&'")
        motsDomaine = set(norm(domaine).split())
        distinctifs = [m for m in norm(cuvee).split() if m not in GENERIQUES and m not in motsDomaine and len(m) >= 3]
        if not distinctifs:
            cuvee = ''
        cepages = ', '.join(dict.fromkeys(cepage(g) for g in ast.literal_eval(w['Grapes'])))
        degre = w['ABV'].strip().replace('.0', '').replace('.', ',')
        ligne = (domaine, cuvee, COULEUR.get(w['Type'], ''), region, cepages, degre)
        if any('\t' in c or '\n' in c for c in ligne):
            continue
        lignes.add(ligne)
    # Un seul « grand vin » par domaine, couleur et appellation : celui dont la liste de cépages est la plus complète.
    meilleurs = {}
    for l in lignes:
        cle = (l[0], l[1], l[2], l[3])
        if cle not in meilleurs or len(l[4].split(',')) > len(meilleurs[cle][4].split(',')):
            meilleurs[cle] = l
    lignes = set(meilleurs.values())
    with open(sortie, 'w', encoding='utf-8', newline='\n') as f:
        f.write('# Vins français de la base X-Wines (CC0, https://github.com/rogerioxavier/X-Wines, données de 2022).\n')
        f.write('# domaine\tcuvée\tcouleur\tappellation\tcépages\tdegré\n')
        for l in sorted(lignes, key=lambda l: (norm(l[0]), norm(l[1]), l[2])):
            f.write('\t'.join(l) + '\n')
    print(len(lignes), 'vins')

main(*sys.argv[1:])
