package fr.fredo.vin.core

/**
 * Noms de domaines et châteaux connus, pour corriger les fautes de lecture de l'appareil photo
 * (« CHATEAU LYNCH BAGFS » -> « Château Lynch-Bages »). Les noms de la cave de l'utilisateur s'y ajoutent.
 */
object Producteurs {
    val connus: List<String> = listOf(
        // Bordeaux, Médoc (classement de 1855)
        "Château Lafite Rothschild", "Château Latour", "Château Margaux", "Château Mouton Rothschild", "Château Haut-Brion",
        "Château Rauzan-Ségla", "Château Rauzan-Gassies", "Château Léoville Las Cases", "Château Léoville Poyferré",
        "Château Léoville Barton", "Château Durfort-Vivens", "Château Gruaud Larose", "Château Lascombes",
        "Château Brane-Cantenac", "Château Pichon Baron", "Château Pichon Longueville Comtesse de Lalande",
        "Château Ducru-Beaucaillou", "Château Cos d'Estournel", "Château Montrose", "Château Kirwan",
        "Château d'Issan", "Château Lagrange", "Château Langoa Barton", "Château Giscours", "Château Malescot St-Exupéry",
        "Château Boyd-Cantenac", "Château Cantenac Brown", "Château Palmer", "Château La Lagune", "Château Desmirail",
        "Château Calon-Ségur", "Château Ferrière", "Château Marquis d'Alesme", "Château Saint-Pierre", "Château Talbot",
        "Château Branaire-Ducru", "Château Duhart-Milon", "Château Pouget", "Château La Tour Carnet",
        "Château Lafon-Rochet", "Château Beychevelle", "Château Prieuré-Lichine", "Château Marquis de Terme",
        "Château Pontet-Canet", "Château Batailley", "Château Haut-Batailley", "Château Grand-Puy-Lacoste",
        "Château Grand-Puy Ducasse", "Château Lynch-Bages", "Château Lynch-Moussas", "Château Dauzac",
        "Château d'Armailhac", "Château du Tertre", "Château Haut-Bages Libéral", "Château Pédesclaux",
        "Château Belgrave", "Château de Camensac", "Château Cos Labory", "Château Clerc Milon",
        "Château Croizet-Bages", "Château Cantemerle",
        // Médoc, crus bourgeois et autres
        "Château Sociando-Mallet", "Château Chasse-Spleen", "Château Poujeaux", "Château Phélan Ségur",
        "Château Meyney", "Château de Pez", "Château Ormes de Pez", "Château Potensac", "Château Siran",
        "Château Labégorce", "Château d'Angludet", "Château Fourcas Hosten", "Château Clarke", "Château Lanessan",
        "Château Haut-Marbuzet", "Château Les Ormes Sorbet", "Château La Tour de By", "Château Greysac",
        "Château Cissac", "Château Citran", "Château Larose-Trintaudon", "Château Gloria", "Château Sénéjac",
        // Graves, Pessac-Léognan
        "Château La Mission Haut-Brion", "Château Pape Clément", "Château Smith Haut Lafitte",
        "Château Haut-Bailly", "Château de Fieuzal", "Domaine de Chevalier", "Château Malartic-Lagravière",
        "Château Carbonnieux", "Château Olivier", "Château Latour-Martillac", "Château Bouscaut",
        "Château de France", "Château Larrivet Haut-Brion", "Château Les Carmes Haut-Brion",
        // Saint-Émilion, Pomerol, Fronsac
        "Château Cheval Blanc", "Château Ausone", "Château Angélus", "Château Pavie", "Château Figeac",
        "Château Canon", "Château Belair-Monange", "Château Troplong Mondot", "Château Valandraud",
        "Château Beauséjour", "Château Larcis Ducasse", "Château Canon-la-Gaffelière", "Château La Gaffelière",
        "Château Clos Fourtet", "Château La Mondotte", "Château Pavie Macquin", "Château Grand Mayne",
        "Château Soutard", "Château Larmande", "Château Fonplégade", "Château La Dominique",
        "Château Monbousquet", "Château Tertre Rôtebœuf", "Château Quinault l'Enclos", "Château Franc Mayne",
        "Petrus", "Château Lafleur", "Le Pin", "Vieux Château Certan", "Château L'Évangile", "Château La Conseillante",
        "Château Trotanoy", "Château L'Église-Clinet", "Château Clinet", "Château Gazin", "Château Nenin",
        "Château Le Bon Pasteur", "Château Beauregard", "Château Petit-Village", "Château La Fleur-Pétrus",
        "Château Hosanna", "Château de Sales", "Château La Rivière", "Château de La Dauphine",
        // Sauternes, Barsac
        "Château d'Yquem", "Château Climens", "Château Coutet", "Château Suduiraut", "Château Rieussec",
        "Château Guiraud", "Château La Tour Blanche", "Château Lafaurie-Peyraguey", "Château de Fargues",
        "Château Doisy-Daëne", "Château Sigalas Rabaud", "Château Rayne Vigneau", "Château Filhot",
        // Bourgogne
        "Domaine de la Romanée-Conti", "Domaine Leroy", "Domaine Armand Rousseau", "Domaine Leflaive",
        "Domaine Comte Georges de Vogüé", "Domaine Dujac", "Domaine Ponsot", "Domaine Méo-Camuzet",
        "Domaine Coche-Dury", "Domaine des Comtes Lafon", "Domaine Roulot", "Domaine Ramonet",
        "Domaine Bonneau du Martray", "Domaine William Fèvre", "Domaine Raveneau", "Domaine Vincent Dauvissat",
        "Domaine Faiveley", "Maison Joseph Drouhin", "Maison Louis Jadot", "Maison Bouchard Père et Fils",
        "Maison Louis Latour", "Maison Albert Bichot", "Maison Chanson", "Maison Joseph Faiveley",
        "Domaine Jean-Marc Boillot", "Domaine Henri Gouges", "Domaine Michel Gros", "Domaine Anne Gros",
        "Domaine Jacques Prieur", "Domaine Tollot-Beaut", "Domaine Chandon de Briailles",
        "Domaine Michel Juillot", "Domaine Faiveley Mercurey", "Domaine Jacqueson", "Domaine A. et P. de Villaine",
        "Château de Chamirey", "Château de Rully", "Domaine Bruno Lorenzon", "Domaine Jean-Marc Brocard",
        "Domaine Laroche", "La Chablisienne", "Château de la Maltroye", "Château de Meursault", "Château de Pommard",
        "Château de Santenay", "Château Fuissé", "Domaine Ferret", "Domaine Jean Grivot", "Domaine Hudelot-Noëllat",
        // Beaujolais
        "Domaine Marcel Lapierre", "Domaine Jean Foillard", "Château des Jacques", "Château Thivin",
        "Domaine Jean-Paul Thévenet", "Georges Duboeuf", "Château du Moulin-à-Vent", "Domaine Lafarge-Vial",
        // Rhône
        "Domaine Jean-Louis Chave", "Maison E. Guigal", "Domaine Jamet", "Domaine Auguste Clape",
        "Domaine Paul Jaboulet Aîné", "Maison M. Chapoutier", "Domaine Yves Cuilleron", "Domaine Georges Vernay",
        "Domaine Alain Graillot", "Domaine Rostaing", "Domaine du Vieux Télégraphe", "Château de Beaucastel",
        "Château Rayas", "Domaine du Pegau", "Clos des Papes", "Château La Nerthe", "Domaine de la Janasse",
        "Château de Fonsalette", "Domaine Santa Duc", "Domaine de la Charbonnière", "Château Mont-Redon",
        "Domaine de Marcoux", "Domaine Grand Veneur", "Château de Saint Cosme", "Domaine Les Pallières",
        "Domaine de l'Oratoire Saint-Martin", "Domaine Marcel Richaud", "Famille Perrin", "Delas Frères",
        "Les Vignerons Ardéchois", "Cave de Tain",
        // Loire
        "Domaine Huet", "Domaine Didier Dagueneau", "Domaine Vacheron", "Domaine Henri Bourgeois",
        "Domaine Alphonse Mellot", "Domaine Pascal Jolivet", "Domaine Charles Joguet", "Domaine Bernard Baudry",
        "Domaine de la Coulée de Serrant", "Domaine des Roches Neuves", "Clos Rougeard", "Domaine Filliatreau",
        "Domaine Pierre-Jacques Druet", "Domaine Yannick Amirault", "Château de Villeneuve", "Domaine de la Pépière",
        // Alsace
        "Domaine Zind-Humbrecht", "Domaine Weinbach", "Maison Trimbach", "Maison Hugel", "Domaine Marcel Deiss",
        "Domaine Ostertag", "Domaine Schlumberger", "Domaine Albert Mann", "Domaine Paul Blanck",
        // Champagne
        "Moët & Chandon", "Veuve Clicquot", "Dom Pérignon", "Krug", "Bollinger", "Louis Roederer", "Taittinger",
        "Pol Roger", "Laurent-Perrier", "Ruinart", "Billecart-Salmon", "Perrier-Jouët", "Mumm", "Lanson",
        "Piper-Heidsieck", "Charles Heidsieck", "Deutz", "Gosset", "Jacquesson", "Salon", "Philipponnat",
        "Nicolas Feuillatte", "Canard-Duchêne", "Drappier", "Henriot", "Ayala", "Pommery", "Thiénot",
        // Sud, Provence, Sud-Ouest, Jura
        "Domaine Tempier", "Château de Pibarnon", "Château Pradeaux", "Domaine de Trévallon", "Château Simone",
        "Château Sainte Roseline", "Château d'Esclans", "Château Minuty", "Domaine Ott", "Château Miraval",
        "Mas de Daumas Gassac", "Domaine de la Grange des Pères", "Domaine Gauby", "Domaine de l'Hortus",
        "Château de Cazeneuve", "Domaine d'Aupilhac", "Château Puech-Haut", "Gérard Bertrand",
        "Château Montus", "Château Bouscassé", "Domaine Cauhapé", "Château du Cèdre", "Château Lagrézette",
        "Clos Triguedina", "Château Tirecul La Gravière", "Domaine Tissot", "Domaine Jean Macle",
        "Château-Chalon", "Domaine Rolet",
        // Espagne, Italie, Portugal
        "Vega Sicilia", "Bodegas Muga", "La Rioja Alta", "Marqués de Murrieta", "Marqués de Riscal",
        "CVNE", "López de Heredia", "Bodegas Torres", "Pingus", "Rodrigo Méndez", "Pazo de Señorans",
        "Antinori", "Tenuta San Guido", "Gaja", "Giacomo Conterno", "Biondi-Santi", "Castello di Ama",
        "Quintarelli", "Allegrini", "Taylor's", "Graham's", "Fonseca", "Quinta do Noval",
    )
}
