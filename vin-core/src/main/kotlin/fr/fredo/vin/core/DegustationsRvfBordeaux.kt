package fr.fredo.vin.core

/**
 * Grands bordeaux dégustés par La Revue du vin de France : millésime 2023 (n° 703), 2018 et 2019 (n° 653). Voir [DegustationsRvf].
 * Chaque avis reste attaché à son millésime. Quand la revue ne dit rien de la garde du vin, on reprend ce qu'elle dit du millésime.
 */
internal object DegustationsRvfBordeaux {
    // château | cuvée (vide pour le grand vin) | part des cépages et garde, dites avec nos mots
    const val SAINT_EMILION_2023 = """
Château Ausone||Étonnamment accessible dès sa jeunesse.
Château Cheval Blanc||46 % de cabernet franc. Déjà irrésistible.
Château Canon||29 % de cabernet franc. Fait pour une grande garde.
Château Figeac||Au moins trente ans de garde.
Clos Fourtet||Grand vin de garde.
Château Beauséjour Duffau-Lagarrosse||Étonnamment accessible dès sa jeunesse.
Château Bélair-Monange||Au moins vingt-cinq ans de garde.
Château Guadet||
Château Larcis Ducasse||86 % de merlot, 14 % de cabernet franc. Au moins trente ans de garde.
Château Trotte Vieille||53 % de cabernet franc.
Château Beau-Séjour Bécot||
Château Jean Faure||À aérer pour qu'il s'ouvre.
Château La Gaffelière||42 % de cabernet franc.
Château Pavie Macquin||Belle garde ; le bois est encore un peu présent.
Château La Clotte||Déjà prêt à boire, et capable de se garder.
Château Rocheyron||
Château Troplong Mondot||
Château Villemaurine||
Château La Mondotte||
Château Canon-la-Gaffelière||Prêt à boire ; peut vieillir quinze ou vingt ans.
Château Coutet|Les Demoiselles|Le bois est encore présent.
Château Fonroque||Traverse une phase fermée : mieux vaut l'attendre.
Château Grand Corbin-Despagne||
Château Laroque||
Château Rochebelle||Déjà accessible.
Château Sansonnet||
Château Valandraud||
Château Le Prieuré||À aérer pour qu'il s'ouvre.
Château Mangot||
Château Moulin Saint-Georges||85 % de merlot, 15 % de cabernet franc.
Château Berliquet||Au moins quinze ans de garde.
Château Corbin||
Château Fleur de Lisse||
Château Fonplégade||
Château Franc Mayne||
Château Saint-Georges Côte Pavie||
Château Soutard||Déjà séduisant ; évoluera bien pendant quinze ans.
Château Valandraud|Virginie de Valandraud|
Château Bellefont-Belcier||10 % de cabernet sauvignon.
Château Bellevue||Traverse une phase fermée ; le bois doit se fondre.
Château Côte de Baleau||
Château Dassault||
Château de Ferrand||
Château La Cure|Bouchet|
Château La Serre||
Château Le Châtelet||Encore fermé, marqué par le bois.
Clos Saint-Martin||Encore marqué par le bois.
Clos de l'Oratoire||
Château Larmande||
Château Petit Faurie de Soutard||Encore marqué par le bois.
Château de Pressac||À boire jeune.
Château Grand Mayne||Environ 80 % de merlot. Encore serré par la mise en bouteille.
"""

    const val POMEROL_2023 = """
Château La Conseillante||
Château Lafleur||
Petrus||
Le Pin||Séduit dès maintenant.
Château L'Église-Clinet||
Château Trotanoy||Peut vieillir trente ans ; ses arômes se révéleront avec le temps.
Château Hosanna||Au moins trente ans de garde.
Château L'Évangile||21 % de cabernet franc.
Château Certan de May||Au moins trente ans de garde.
Château du Domaine de l'Église||Grande garde.
Château Lafleur|Les Pensées|70 % de merlot.
Château La Fleur-Pétrus||Au moins vingt-cinq ans de garde.
Château La Violette||
Château Petit-Village||
Château Bourgneuf||Grande garde.
Clos du Clocher||
Château Gazin||Très belle garde.
Château Latour à Pomerol||Encore marqué par le bois.
Château L'Église-Clinet|La Petite Église|
Château Le Gay||Le bois se fondra avec le temps.
Château Beauregard||Déjà accessible ; aussi bon jeune que dans quinze ans.
Château Bonalgue||Au moins quinze ans de garde.
Château Feytit-Clinet||Déjà prêt ; à boire dans les quinze ans.
Château Lafleur-Gazin||
Château La Rose Figeac|Le Bouquet de La Rose Figeac|50 % de cabernet franc.
Château Petit-Village|Le Petit|
Château Rouget||Au moins vingt ans de garde.
Château Saint-Pierre||
Château de Sales||
Château de Valois|L'Éclat de Valois|
Château L'Enclos||
Château Le Bon Pasteur||Belle garde.
Château Montviel||20 % de cabernet franc. Déjà prêt à boire.
Clos René||
Château Beauregard|Le Benjamin de Beauregard|
Château Le Gay|Manoir de Gay|
Château Monregard La Croix||À boire dès maintenant.
Château Plince||
"""

    const val HAUT_MEDOC_2023 = """
Château Cantemerle||Dominante de cabernet sauvignon. Parfait vers 2031.
Château La Lagune||Déjà bien en place.
"""

    const val MARGAUX_2023 = """
Château Margaux||
Château Palmer||
Château Rauzan-Ségla||
Château Brane-Cantenac||Grand vin de garde.
Château Cantenac Brown||Beaucoup de potentiel.
Château Durfort-Vivens||
Château Ferrière||
Château Giscours||
Château Lascombes||Majorité de cabernet sauvignon.
Château d'Issan||
Château Kirwan||
Château Malescot St-Exupéry||Demandera du temps pour se fondre, mais charme déjà.
Château Dauzac||
Château Prieuré-Lichine||Accessible dès aujourd'hui.
Château du Tertre||Demande de la patience ; le bois domine encore.
Château Boyd-Cantenac||Quelques années de cave l'aideront à s'harmoniser.
Château Marquis de Terme||Encore compact : demande de la patience.
Château Pouget||Doit encore digérer son bois.
"""

    const val PAUILLAC_2023 = """
Château Lafite Rothschild||
Château Mouton Rothschild||
Château Pichon Baron||Très grande garde.
Château Pichon Longueville Comtesse de Lalande||
Château Lynch-Bages||
Château Pontet-Canet||Déjà irrésistible.
Château Batailley||Promis à une très belle évolution en cave.
Château Clerc Milon||
Château Duhart-Milon||Dominante de cabernet sauvignon.
Château Grand-Puy-Lacoste||
Château d'Armailhac||
Château Lynch-Moussas||
Château Haut-Bages Libéral||
Château Haut-Batailley||Demande quelques années de patience.
Château Pédesclaux||
Château Grand-Puy Ducasse||
"""

    const val SAINT_ESTEPHE_2023 = """
Château Montrose||Fantastique potentiel de garde.
Château Calon-Ségur||Procure déjà beaucoup de plaisir.
Château Cos d'Estournel||À mettre en cave en confiance.
Château Cos Labory||Un vin de demi-garde.
Château Lafon-Rochet||
"""

    const val SAINT_JULIEN_2023 = """
Château Léoville Las Cases||
Château Ducru-Beaucaillou||
Château Beychevelle||
Château Gruaud Larose||Peut traverser les décennies.
Château Léoville Barton||
Château Léoville Poyferré||Taillé pour la garde.
Château Saint-Pierre||
Château Talbot||
Château Branaire-Ducru||
Château Langoa Barton||Accessible dès aujourd'hui.
"""

    const val PESSAC_ROUGES_2023 = """
Château Haut-Brion||
Château Haut-Bailly||Déjà délicieux ; il évoluera aussi très bien.
Château La Mission Haut-Brion||Irrésistible dès aujourd'hui, et armé pour une très belle garde.
Château Les Carmes Haut-Brion||Charmeur jeune ; gardez-en quelques bouteilles.
Château Smith Haut Lafitte||
Domaine de Chevalier||
Château Carbonnieux||Encore sérieux, plein de promesses.
Château La Mission Haut-Brion|La Chapelle de La Mission Haut-Brion|Déjà très accessible.
Château Olivier||Déjà très accessible.
Château Latour-Martillac||
Château Malartic-Lagravière||
Château Haut-Bergey||A un bon potentiel de garde.
"""

    const val PESSAC_BLANCS_2023 = """
Château Haut-Brion||
Château La Mission Haut-Brion||65 % de sauvignon.
Château Smith Haut Lafitte||
Domaine de Chevalier||Promis au plus bel avenir.
Château Carbonnieux||Belle part de sémillon. Devrait bien évoluer.
Château Latour-Martillac||Belle part de sémillon.
Château Olivier||À boire sans se presser.
Château Bouscaut||Un an de cave de plus (vers 2027) le détendra.
Château Haut-Bergey|Cuvée Paul|
Château Larrivet Haut-Brion||Délicieux dès maintenant.
Château Malartic-Lagravière||
"""

    const val GRAVES_BLANCS_2023 = """
Clos Floridène||En pleine forme ; peut évoluer encore quelques années.
"""

    const val SAUTERNES_2023 = """
Château Guiraud||
Château Suduiraut||
Château Rieussec||
Château La Tour Blanche||Encore contenu.
Château Raymond-Lafon||Laissez-lui le temps.
Château de Rayne Vigneau||Encore réservé.
Château Haut-Bergeron||Apte à une longue garde.
"""

    const val BARSAC_2023 = """
Château Climens||
Château Coutet||
Château Doisy-Védrines||Tiendra de nombreuses décennies ; le bois est encore un peu présent.
Château Doisy-Daëne||Très jeune : patience.
"""

    // Millésimes 2019 et 2018 : dégustés en 2021. On ne reprend ni « encore fermé » ni « déjà ouvert », qui valaient pour 2021.
    const val SAINT_EMILION_2019 = """
Château Figeac||
Clos Fourtet||
Château Tertre Rôtebœuf||
Château La Mondotte||Vieillit en s'affinant.
Château La Gaffelière||Plus de 45 % de cabernet franc.
Château Fonroque||
Château Trotte Vieille||
Château Grand Corbin-Despagne||Grande garde.
Château La Clotte||
Château Valandraud||
Château Corbin||
Château Fleur de Lisse||
Château La Serre||
Château Moulin Saint-Georges||
Clos Dubreuil||
"""

    const val POMEROL_2019 = """
Vieux Château Certan||Avec un peu de cabernet sauvignon. Voué à une longue évolution.
Château La Violette||
Château L'Enclos||
Château Mazeyres||
Château Saint-Pierre||Construit pour l'avenir.
Château Vray Croix de Gay||À aérer.
Château du Domaine de l'Église||
Château Gazin||Beaucoup de réserve.
Château Certan de May||Très beau potentiel.
Château Le Gay||
Château Moulinet||
Château de Sales||
Château de Valois||
Château Vieux Maillet||Vin précoce.
Château Bonalgue||
Château Croix des Rouzes||
Château La Croix du Casse||
Château La Croix Toulifaut||
Château Le Chemin||Peut attendre sans crainte.
Château Lécuyer||
Sacré Cœur||Merlot pur.
"""

    const val HAUT_MEDOC_2019 = """
Château Belgrave||
Château Cantemerle||Évoluera bien : beau potentiel.
Château La Lagune||
Château de Camensac||
"""

    const val MARGAUX_2019 = """
Château Margaux||
Château Palmer||Énorme potentiel.
Château Brane-Cantenac||
Château Rauzan-Ségla||
Château Giscours||
Château Cantenac Brown||
Château Dauzac||
Château Kirwan||
Château Desmirail||
Château Palmer|Alter Ego|
Château Prieuré-Lichine||
Château du Tertre||
Château Boyd-Cantenac||
Château Marquis de Terme||
Château Pouget||
"""

    const val SAINT_JULIEN_2019 = """
Château Léoville Las Cases||Taillé pour la grande garde.
Château Ducru-Beaucaillou||
Château Léoville Poyferré||
Château Beychevelle||
Château Talbot||
"""

    const val PAUILLAC_2019 = """
Château Lafite Rothschild||
Château Pontet-Canet||
Château Pichon Baron||Taillé pour la garde.
Château Pichon Longueville Comtesse de Lalande||
Château Batailley||Belle évolution annoncée.
Château Grand-Puy-Lacoste||
Château Pédesclaux||
Château Duhart-Milon||
Château Grand-Puy Ducasse||
Château Lynch-Moussas||
"""

    const val SAINT_ESTEPHE_2019 = """
Château Montrose||
Château Cos Labory||
"""

    const val PESSAC_BLANCS_2019 = """
Château Haut-Brion||56 % de sauvignon. À garder.
Château La Mission Haut-Brion||70 % de sémillon.
Château Smith Haut Lafitte||90 % de sauvignon.
Château de Fieuzal||Évolution sereine.
Château Latour-Martillac||42 % de sémillon. Gagne à vieillir.
Château Olivier||80 % de sauvignon. S'affinera jusqu'en 2031 au moins.
Château Bouscaut||Riche en sémillon. Devrait évoluer harmonieusement.
Château Couhins-Lurton||Sauvignon pur.
Château Haut-Bergey||
La Clarté de Haut-Brion||Sauvignon et sémillon presque à parts égales.
Château Carbonnieux||Deux tiers de sauvignon, un tiers de sémillon.
Château Haut-Bergey|Cuvée Paul|
Château Brown||
Château Couhins||Sauvignon pur, dont 7 % de gris.
"""

    const val SAUTERNES_2019 = """
Château Raymond-Lafon||
Château La Tour Blanche||
Château de Fargues||
Château Lafaurie-Peyraguey||
Château Rabaud-Promis||S'affinera avec le temps.
Château Sigalas Rabaud||
Château Suduiraut||Demande de la patience.
Château Guiraud||
Château Lamothe|Sélection Exceptionnelle|Demande quelques années de bouteille.
Château Rieussec||
Château Lamothe Guignard||
Château d'Arche||
"""

    const val BARSAC_2019 = """
Château Coutet||
Château Doisy-Daëne||
Château Doisy-Dubroca||
Château Climens||
Château Broustet||
"""

    const val SAINT_EMILION_2018 = """
Château Ausone||
Château Cheval Blanc||Promis à une longue vie.
Château Beauséjour Duffau-Lagarrosse||
Château Bélair-Monange||Merlot presque pur. Grande garde.
Château Figeac||Grande garde.
Château Pavie Macquin||
Château Tertre Rôtebœuf||L'avenir lui donnera raison.
Château Trotte Vieille||
Clos Fourtet||
Château Angélus||
Château Canon||Facile d'accès, même jeune.
Château Canon-la-Gaffelière||
Château Larcis Ducasse||
Château Beau-Séjour Bécot||
Château Coutet|Cuvée Demoiselle|Merlot et cabernet franc.
Château Pavie||Très longue garde.
Château Rochebelle||
Château Troplong Mondot||S'affine avec le temps.
Château Corbin Michotte||Vin de garde, à dominante de merlot.
Château Fonroque||
Château Jean Faure||
Château Soutard||Attendu à son mieux dès 2023.
Château Corbin||Belle évolution en vue.
Château Franc Mayne||
Château Grand Corbin||
Château Grand-Pontet||
Château Guadet||
Château La Dominique||
"""

    const val POMEROL_2018 = """
Château Trotanoy||Vivra au moins un demi-siècle.
Château Clinet||
Château Gombaude-Guillot||Peu sulfité.
Château Gazin||Longue garde.
Château La Fleur-Pétrus||
Château La Violette||Merlot pur.
Château Saint-Pierre||
Château Bourgneuf||Très prometteur.
Château du Domaine de l'Église||
Château Hosanna||Laissez-lui du temps.
Château Le Gay||
Château Mazeyres||Réel potentiel d'évolution.
Château Latour à Pomerol||Longue garde, souhaitable.
Château de Sales||Capable d'une longue garde.
Château de Valois|L'Éclat de Valois|Dominante de cabernet franc, vieilles vignes. Évoluera bien sur le long terme.
Clos du Clocher||30 % de cabernet franc.
Château Bonalgue||Plaisir assez rapide.
Château La Clémence||
Château La Fleur de Gay||A de l'avenir.
Château La Rose Figeac||Grande garde : soyez patient.
Château Beauregard||Le bois se fondra avec le temps.
Château Montviel||Évolue très favorablement.
Château de Valois||
Château Le Bon Pasteur||
Château Rouget||
"""

    const val HAUT_MEDOC_2018 = """
Château Belgrave||
Château de Camensac||
Château Cantemerle||
"""

    const val MARGAUX_2018 = """
Château Margaux||
Château Palmer||Soyez très patient.
Château Brane-Cantenac||
Château Rauzan-Ségla||
Château Desmirail||
Château Giscours||
Château d'Issan||
Château Malescot St-Exupéry||
Château Dauzac||
Château Margaux|Pavillon Rouge|
Château Boyd-Cantenac||
Château Kirwan||Laissez-lui du temps.
Château Lascombes||Évoluera bien.
Château Prieuré-Lichine||
Château du Tertre||
Château Marquis de Terme||Le temps domptera sa fougue.
Château Pouget||Quelques années de cave lui font du bien.
Château Marquis d'Alesme||
"""

    const val SAINT_JULIEN_2018 = """
Château Léoville Las Cases||Prêt à traverser le temps.
Château Ducru-Beaucaillou||14,3° d'alcool. Soyez très patient.
Château Beychevelle||
Château Saint-Pierre||
Château Gruaud Larose||
Château Léoville Poyferré||Taillé pour la garde : à ouvrir vers 2031.
Château Talbot||
Château Branaire-Ducru||
"""

    const val PAUILLAC_2018 = """
Château Lafite Rothschild||91 % de cabernet sauvignon, 13,2° d'alcool.
Château Pontet-Canet||À bien aérer.
Château Pichon Baron||Rien ne presse.
Château Pichon Longueville Comtesse de Lalande||
Château Batailley||
Château Lynch-Bages||
Château Grand-Puy-Lacoste||
Château Duhart-Milon||Gagne en fraîcheur en bouteille.
Château Pédesclaux||
Château Haut-Batailley||
Château Lynch-Moussas||Devrait bien évoluer.
Château Grand-Puy Ducasse||
"""

    const val SAINT_ESTEPHE_2018 = """
Château Montrose||À oublier en cave : le temps le patinera.
Château Cos d'Estournel||
Château Calon-Ségur||
Château Cos Labory||
"""

    const val PESSAC_ROUGES_2018 = """
Château Haut-Brion||Énorme potentiel : il faut l'attendre.
Château La Mission Haut-Brion||À ne pas ouvrir avant 2036.
Château Haut-Bailly||Très longue garde.
Château Les Carmes Haut-Brion||Très longue garde.
Château Branon||
Château Olivier||Belle évolution en perspective.
Domaine de Chevalier||
Château Haut-Bergey||
Château Malartic-Lagravière||
Château Brown||
Château Carbonnieux||Paré pour évoluer harmonieusement.
Château de Fieuzal||Dominante de merlot.
Château de Rouillac||
Château Larrivet Haut-Brion||
"""

    const val SAUTERNES_2018 = """
Château d'Yquem||
Château de Fargues||
Château Lafaurie-Peyraguey||
Château Raymond-Lafon||
Château Suduiraut||Vieillira admirablement.
Château Haut-Bergeron||
Château La Tour Blanche||
Château Rabaud-Promis||Vin de garde.
Château Sigalas Rabaud||
Château Les Justices||
Château Romer du Hayot||
Château Filhot||
Château Lamothe Guignard||
Château d'Arche||
"""

    const val BARSAC_2018 = """
Château Coutet||
Château Doisy-Daëne||
Château Caillou||
Château de Myrat||
"""
}
