package fr.fredo.vin.core

/** Accords et service par grande famille de goût. */
object Styles {
    private fun a(plat: String, pourquoi: String) = Accord(plat, pourquoi)

    val ROUGE_BORDEAUX_GARDE = Style(
        "Rouge charpenté de Bordeaux (Cabernet dominant)",
        listOf(
            a("Carré ou gigot d'agneau rôti", "Les tanins du cabernet s'assouplissent au contact de la chair rosée."),
            a("Côte de bœuf grillée", "La structure du vin tient tête au gras et au grillé."),
            a("Entrecôte à la bordelaise", "Accord régional : sauce au vin rouge et à l'échalote."),
            a("Fromages à pâte dure (Comté vieux, Ossau-Iraty)", "Le fruité mûr répond au goût de noisette."),
            a("Filet de bœuf en croûte (Wellington)", "Une viande tendre et une sauce corsée pour un grand vin mûr."),
            a("Pigeon rôti, jus corsé", "Chair rouge et goûteuse : le cabernet évolué y trouve ses notes de cèdre et de cuir."),
            a("Lamproie à la bordelaise", "Accord régional historique : un plat au vin rouge pour un vin de même terroir."),
            a("Cèpes à la bordelaise (vin âgé)", "Les arômes de sous-bois d'un vin de 15 ans répondent aux cèpes."),
        ),
        listOf("Poisson", "Fromages de chèvre frais", "Desserts sucrés"),
        "16-18", "Carafer 1 à 2 h s'il est jeune, simplement décanter s'il est âgé.",
    )
    val ROUGE_BORDEAUX_MERLOT = Style(
        "Rouge souple et rond (Merlot dominant)",
        listOf(
            a("Magret de canard", "La rondeur du merlot épouse la chair tendre et un peu grasse."),
            a("Filet mignon de porc aux champignons", "Les notes de sous-bois se répondent."),
            a("Pintade ou chapon rôti", "Tanins fins qui n'écrasent pas une volaille de caractère."),
            a("Brie ou Saint-Nectaire", "Pâte souple et vin rond, sans heurt."),
            a("Canard aux cerises ou aux figues", "Le fruit mûr du merlot fait écho à la touche sucrée de la sauce."),
            a("Rôti de veau aux girolles", "Tanins souples qui respectent une viande blanche de caractère."),
            a("Lapin aux pruneaux", "La rondeur du vin accompagne le fondant du pruneau."),
            a("Tourte ou pâté en croûte", "Un rouge rond pour une pâte et une farce riches."),
        ),
        listOf("Poissons délicats", "Plats très épicés"),
        "16-17", "Carafer 1 h s'il est jeune.",
    )
    val ROUGE_BORDEAUX_SIMPLE = Style(
        "Rouge de Bordeaux friand",
        listOf(
            a("Grillades et brochettes", "Vin de convivialité, fruité et franc."),
            a("Hachis parmentier", "Le fruit accompagne un plat familial sans le dominer."),
            a("Charcuterie (jambon de Bayonne, saucisson)", "Tanins légers et fraîcheur."),
            a("Burger maison", "Simple et efficace."),
            a("Steak-frites", "Le classique de bistrot : un rouge franc, sans chichi."),
            a("Saucisse-purée ou petit salé", "Le fruit rafraîchit un plat simple et un peu gras."),
            a("Lasagnes", "Assez de fruit pour la tomate, assez de tanin pour la viande."),
            a("Pâté de campagne", "Fraîcheur et fruit face au gras de la terrine."),
        ),
        listOf("Desserts", "Poissons fins"),
        "15-16", "Pas besoin de carafer.",
    )
    val ROUGE_BOURGOGNE_GARDE = Style(
        "Pinot noir de Bourgogne, fin et profond",
        listOf(
            a("Bœuf bourguignon", "Accord régional : le plat est cuisiné au pinot noir."),
            a("Coq au vin", "Même logique, avec une chair plus fine."),
            a("Volaille de Bresse rôtie", "La finesse du pinot sublime une volaille de qualité."),
            a("Époisses ou Langres (vin âgé)", "Accord bourguignon classique pour les vins évolués."),
            a("Gibier à plume (perdreau, faisan)", "Les arômes de sous-bois des vins mûrs."),
            a("Œufs en meurette", "Accord bourguignon : œufs pochés dans une sauce au pinot noir."),
            a("Jambon persillé", "Spécialité de Bourgogne ; le pinot jeune en souligne la fraîcheur."),
            a("Filet de bœuf aux morilles", "Les champignons et le pinot mûr partagent leurs notes de sous-bois."),
            a("Lièvre à la royale (vin très âgé)", "Seul un grand pinot évolué a la profondeur pour ce plat."),
        ),
        listOf("Plats très épicés", "Sauces sucrées"),
        "15-17", "Ne pas carafer ; ouvrir 30 min avant.",
    )
    val ROUGE_PINOT_LEGER = Style(
        "Pinot noir ou gamay léger et fruité",
        listOf(
            a("Charcuterie et terrines", "Fraîcheur et fruit rouge croquant."),
            a("Poulet rôti", "Tanins légers, accord sans faute."),
            a("Saumon ou thon grillé", "Un des rares rouges qui va bien avec ces poissons."),
            a("Quiche lorraine", "Le fruit léger répond au lard."),
            a("Andouillette à la moutarde", "Un beaujolais frais coupe le gras et la moutarde."),
            a("Saucisson de Lyon, cervelas", "Accord lyonnais : fruit rouge et charcuterie."),
            a("Quenelles sauce Nantua", "Un rouge léger qui ne couvre pas la sauce."),
            a("Tarte aux légumes ou pizza", "Fruit croquant, tanins discrets, se boit un peu frais."),
        ),
        listOf("Viandes en sauce très riches", "Desserts au chocolat"),
        "13-15", "À servir légèrement frais, sans carafer.",
    )
    val ROUGE_RHONE_NORD = Style(
        "Syrah du Rhône nord, poivrée",
        listOf(
            a("Gibier à poil (chevreuil, sanglier)", "Le poivre et la profondeur de la syrah aiment la venaison."),
            a("Côte de bœuf au poivre", "Écho des épices."),
            a("Agneau aux herbes", "Notes de garrigue et de viande grillée."),
            a("Daube provençale", "Plat mijoté riche pour un vin structuré."),
            a("Magret au poivre vert", "La syrah partage les notes poivrées de la sauce."),
            a("Rognons de veau à la moutarde", "La fraîcheur de la syrah répond au goût franc des abats."),
            a("Caillettes ardéchoises", "Accord local, généreux et rustique."),
            a("Saint-Marcellin ou Picodon affiné", "Fromages de la région du vin."),
        ),
        listOf("Poissons", "Fromages frais"),
        "16-18", "Carafer 1 h s'il est jeune.",
    )
    val ROUGE_RHONE_SUD = Style(
        "Rouge généreux du Rhône sud (grenache)",
        listOf(
            a("Daube provençale", "Plat mijoté du Sud pour un vin solaire."),
            a("Gigot d'agneau aux herbes de Provence", "Garrigue et fruit mûr."),
            a("Tajine d'agneau aux pruneaux", "Le fruit cuit du grenache aime le sucré-salé."),
            a("Cassoulet", "Assez de puissance pour un plat copieux."),
            a("Côte de bœuf à la plancha", "Un vin solaire et charnu pour une viande grillée."),
            a("Sanglier en civet", "La puissance du grenache tient face à une sauce au vin riche."),
            a("Ratatouille et légumes confits", "Les arômes de garrigue se marient aux herbes de Provence."),
            a("Pieds-paquets", "Plat provençal mijoté, qui veut un rouge généreux."),
        ),
        listOf("Poissons délicats", "Plats crus et légers"),
        "16-18", "Carafer 1 h pour les grandes cuvées jeunes.",
    )
    val ROUGE_SUD_OUEST = Style(
        "Rouge tannique du Sud-Ouest",
        listOf(
            a("Cassoulet", "Accord régional : les tanins coupent le gras."),
            a("Confit de canard", "Le classique du Sud-Ouest."),
            a("Magret grillé", "La puissance du vin répond à la viande rouge."),
            a("Garbure", "Soupe paysanne riche et vin rustique."),
            a("Poule au pot ou potée", "Un rouge tannique pour les plats de bouillon et de lard."),
            a("Foie gras poêlé (madiran, cahors)", "Les tanins coupent le gras, chaud plutôt que froid."),
            a("Côte de bœuf de Bazas ou blonde d'Aquitaine", "Viande persillée et vin charpenté."),
            a("Ossau-Iraty", "Fromage basque ; le tannat assagi l'accompagne bien."),
        ),
        listOf("Poissons", "Desserts"),
        "16-18", "Carafer 2 h s'il est jeune.",
    )
    val ROUGE_LOIRE = Style(
        "Cabernet franc de Loire",
        listOf(
            a("Rillettes et rillons", "Accord régional : fraîcheur du vin contre le gras."),
            a("Veau rôti", "Viande délicate et vin frais."),
            a("Andouillette", "Classique tourangeau."),
            a("Fromage de chèvre affiné (Sainte-Maure)", "Vin vif qui ne craint pas le chèvre."),
            a("Poulet ou pintade rôtis", "Le cabernet franc léger respecte une volaille simple."),
            a("Filet mignon de porc", "Fruit rouge et note de poivron vert face à une viande tendre."),
            a("Matelote d'anguille au vin rouge", "Accord ligérien, poisson cuisiné au vin rouge."),
            a("Tomates farcies", "Fraîcheur et légère acidité pour la tomate."),
        ),
        listOf("Sauces très sucrées", "Desserts"),
        "14-16", "Carafer 30 min les vins jeunes et sérieux.",
    )
    val ROUGE_LANGUEDOC = Style(
        "Rouge du Languedoc-Roussillon, ensoleillé",
        listOf(
            a("Grillades au sarment", "Fruit mûr et notes de garrigue."),
            a("Agneau de lait rôti", "Accord régional."),
            a("Pâtes à la sauce tomate et olives", "Vin méridional, plat méridional."),
            a("Brochettes épicées", "Assez de fruit pour les épices douces."),
            a("Cassoulet de Castelnaudary", "Accord régional : un rouge corsé du Minervois ou des Corbières."),
            a("Brandade de morue (rouge léger)", "Spécialité de Nîmes ; on peut aussi la servir avec un blanc."),
            a("Taureau en gardiane", "Plat camarguais mijoté au vin rouge."),
            a("Pélardon et fromages de brebis", "Fromages du pays, pour des rouges souples."),
        ),
        listOf("Poissons délicats"),
        "15-17", "Carafer 1 h les cuvées concentrées.",
    )
    val ROUGE_ITALIE_GARDE = Style(
        "Grand rouge italien (nebbiolo, sangiovese)",
        listOf(
            a("Risotto aux truffes ou aux cèpes", "Accord piémontais : arômes de sous-bois."),
            a("Osso buco", "L'acidité du vin coupe la sauce."),
            a("Pâtes au ragù", "Classique italien."),
            a("Parmesan affiné", "Les tanins aiment les fromages durs."),
            a("Pâtes à la truffe blanche (nebbiolo)", "Barolo et truffe d'Alba : l'accord du Piémont."),
            a("Bistecca à la florentine (sangiovese)", "La vivacité du chianti coupe le gras de la viande grillée."),
            a("Lasagnes alla bolognese", "Acidité du vin et sauce tomate se répondent."),
            a("Vitello tonnato (rouge léger)", "Un sangiovese frais pour ce plat de veau froid."),
        ),
        listOf("Poissons", "Desserts"),
        "16-18", "Carafer 2 h s'il est jeune.",
    )
    val ROUGE_ESPAGNE = Style(
        "Rouge espagnol (tempranillo)",
        listOf(
            a("Agneau rôti", "Classique de la Rioja."),
            a("Chorizo et jambon serrano", "Notes boisées et épices."),
            a("Paëlla à la viande", "Assez de structure pour le plat."),
            a("Manchego", "Accord régional."),
            a("Côtelettes d'agneau au sarment", "Le tempranillo élevé en fût aime le grillé."),
            a("Cochon de lait rôti", "Accord castillan : viande fondante, vin souple et vanillé."),
            a("Tapas de viande (albóndigas, chorizo)", "Un rouge fruité pour une table de partage."),
            a("Pintxos et poivrons grillés", "Les notes fumées et le fruit mûr se rencontrent."),
        ),
        listOf("Poissons fins"),
        "16-17", "Carafer 1 h les Reserva et Gran Reserva.",
    )
    val ROUGE_NOUVEAU_MONDE = Style(
        "Rouge du Nouveau Monde, fruité et puissant",
        listOf(
            a("Barbecue et travers de porc", "Fruit généreux pour les sauces fumées."),
            a("Burger", "Simple et efficace."),
            a("Chili con carne", "Assez de fruit pour les épices."),
            a("Côte de bœuf", "Puissance contre puissance."),
            a("Empanadas et asado (malbec)", "L'accord argentin par excellence."),
            a("Pulled pork et sauce barbecue", "Le fruit généreux répond au sucré-fumé."),
            a("Tajine de bœuf aux épices", "Un vin puissant ne se laisse pas écraser par les épices."),
            a("Cheddar affiné", "Fromage intense pour un vin intense."),
        ),
        listOf("Poissons délicats"),
        "16-17", "Carafer 30 min.",
    )

    val BLANC_BOURGOGNE = Style(
        "Chardonnay de Bourgogne, ample",
        listOf(
            a("Volaille à la crème et aux morilles", "La rondeur du chardonnay épouse la crème."),
            a("Turbot ou sole au beurre blanc", "Poisson noble et vin gras."),
            a("Homard ou langoustines", "Richesse contre richesse."),
            a("Comté", "Accord de noisette et de beurre."),
            a("Poulet de Bresse à la crème", "La rondeur du chardonnay épouse la sauce."),
            a("Escargots au beurre persillé", "Accord bourguignon : la vivacité du vin coupe le beurre."),
            a("Saint-Jacques au beurre", "Un chardonnay élevé en fût pour la douceur iodée."),
            a("Gougères et Comté (Chablis ou Mâcon)", "L'apéritif bourguignon classique."),
        ),
        listOf("Viandes rouges", "Plats très épicés", "Chocolat"),
        "11-13", "Ouvrir 30 min avant ; un grand vin peut être carafé.",
    )
    val BLANC_MINERAL = Style(
        "Blanc sec vif et minéral",
        listOf(
            a("Huîtres et fruits de mer", "L'acidité et la salinité répondent à l'iode."),
            a("Poisson grillé", "Fraîcheur et légèreté."),
            a("Sushis", "Vin pur et tendu."),
            a("Fromage de chèvre", "Accord classique, surtout avec le sauvignon."),
            a("Moules marinières", "La vivacité rafraîchit l'iode et le vin blanc de cuisson."),
            a("Crottin de Chavignol (sancerre)", "Accord de terroir : chèvre et sauvignon de la même colline."),
            a("Ceviche ou tartare de poisson", "L'acidité du vin répond au citron."),
            a("Asperges vertes", "Un sauvignon tient face à ce légume difficile."),
        ),
        listOf("Viandes rouges", "Sauces lourdes"),
        "8-10", "Pas besoin de carafer.",
    )
    val BLANC_BORDEAUX = Style(
        "Blanc de Bordeaux (sauvignon-sémillon)",
        listOf(
            a("Poisson en sauce", "Vin à la fois vif et rond."),
            a("Saint-Jacques snackées", "La rondeur du sémillon répond au sucré de la noix."),
            a("Asperges", "Le sauvignon aime le végétal."),
            a("Volaille rôtie", "Pour les blancs élevés en barrique."),
            a("Bar ou dorade au four", "Le sauvignon apporte la fraîcheur, le sémillon la rondeur."),
            a("Crevettes et gambas sautées", "Notes d'agrumes et chair sucrée."),
            a("Fromage de chèvre chaud en salade", "Le sauvignon aime le chèvre."),
            a("Esturgeon ou alose", "Poissons de la Gironde, accord régional."),
        ),
        listOf("Viandes rouges"),
        "10-12", "Pas besoin de carafer.",
    )
    val BLANC_RHONE = Style(
        "Blanc ample du Rhône (marsanne, roussanne, viognier)",
        listOf(
            a("Poissons en sauce", "Vin gras et parfumé."),
            a("Volaille aux abricots", "Les arômes de fruits jaunes se répondent."),
            a("Cuisine thaï peu pimentée", "Vin aromatique et rond."),
            a("Fromages à pâte molle", "Assez de matière."),
            a("Bouillabaisse ou bourride", "Un blanc ample tient tête à l'ail et au safran."),
            a("Brandade de morue", "La richesse du vin accompagne la purée à l'huile d'olive."),
            a("Ris de veau à la crème", "Texture riche contre texture riche."),
            a("Curry doux de volaille (viognier)", "Les arômes d'abricot répondent aux épices douces."),
        ),
        listOf("Huîtres", "Viandes rouges"),
        "11-13", "Ouvrir 30 min avant.",
    )
    val BLANC_ALSACE_SEC = Style(
        "Blanc d'Alsace (riesling, pinot gris)",
        listOf(
            a("Choucroute", "Accord régional : acidité et gras."),
            a("Poisson au riesling", "Le vin de la sauce, le vin du verre."),
            a("Tarte flambée", "Classique alsacien."),
            a("Cuisine asiatique", "Fraîcheur et arômes intenses."),
            a("Baeckeoffe", "Accord alsacien : plat mijoté au riesling."),
            a("Truite aux amandes", "Le riesling sec et ciselé pour un poisson d'eau douce."),
            a("Coq au riesling", "Le vin de la sauce est le vin du verre."),
            a("Volaille aux champignons (pinot gris)", "Le pinot gris, plus ample, pour les sauces."),
        ),
        listOf("Viandes rouges"),
        "9-11", "Pas besoin de carafer.",
    )
    val BLANC_AROMATIQUE = Style(
        "Blanc très aromatique (gewurztraminer, muscat)",
        listOf(
            a("Munster", "Accord alsacien incontournable."),
            a("Cuisine indienne ou thaïe", "Les arômes exubérants tiennent tête aux épices."),
            a("Foie gras", "Pour les versions un peu moelleuses."),
            a("Apéritif", "Vin expressif à boire seul."),
            a("Tarte aux pommes ou kouglof (vendanges tardives)", "Un gewurztraminer moelleux pour les desserts peu sucrés."),
            a("Fromages forts (Maroilles, Livarot)", "La puissance aromatique ne s'éteint pas."),
            a("Canard laqué ou porc au caramel", "Sucré-salé et vin parfumé se répondent."),
            a("Asperges blanches (muscat sec)", "L'accord alsacien du printemps."),
        ),
        listOf("Viandes rouges", "Poissons délicats"),
        "9-11", "Pas besoin de carafer.",
    )
    /** Blanc macéré avec ses peaux. Aucune appellation n'en fait sa règle : seules des cuvées connues ont ce style. */
    val BLANC_MACERATION = Style(
        "Blanc de macération (vin orange)",
        listOf(
            a("Cuisine indienne ou marocaine", "Les tanins légers et les épices du vin répondent aux currys et aux tajines."),
            a("Volaille rôtie aux épices", "Assez de structure pour la peau grillée."),
            a("Fromages affinés (comté, tomme)", "La mâche du vin accompagne une pâte pressée."),
            a("Légumes rôtis, courge, champignons", "Des saveurs terriennes à la hauteur du vin."),
            a("Porc laqué ou au caramel", "Le sucré-salé adoucit les tanins."),
        ),
        listOf("Poissons délicats", "Huîtres"),
        "12-14", "Ouvrir 30 min avant.",
    )
    val BLANC_LOIRE_CHENIN = Style(
        "Chenin de Loire sec ou demi-sec",
        listOf(
            a("Sandre ou brochet au beurre blanc", "Accord ligérien classique."),
            a("Volaille à la crème", "Acidité qui équilibre la crème."),
            a("Rillettes", "Fraîcheur contre gras."),
            a("Fromage de chèvre", "Accord régional."),
            a("Poulet ou lapin au vouvray", "Plat cuisiné au chenin, servi avec le même vin."),
            a("Saumon au beurre blanc", "L'acidité du chenin coupe le beurre."),
            a("Tarte Tatin (chenin demi-sec ou moelleux)", "Pomme caramélisée et notes de coing."),
            a("Selles-sur-Cher ou Valençay", "Les chèvres de la Loire avec les vins de la Loire."),
        ),
        listOf("Viandes rouges"),
        "10-12", "Carafer les grands chenins secs jeunes.",
    )
    val BLANC_SUD = Style(
        "Blanc du Sud, ample et solaire",
        listOf(
            a("Bouillabaisse ou soupe de poisson", "Vin méditerranéen pour un plat méditerranéen."),
            a("Poisson grillé à l'huile d'olive", "Notes d'agrumes et d'herbes."),
            a("Légumes farcis", "Fraîcheur et rondeur."),
            a("Tapenade et anchoïade", "Apéritif du Sud."),
            a("Sardines grillées", "Un blanc vif et iodé, du soleil dans les deux."),
            a("Poulpe ou calamars à la plancha", "La chair iodée aime les blancs méditerranéens."),
            a("Tian de légumes", "Les herbes de Provence répondent aux arômes du vin."),
            a("Salade niçoise", "Fraîcheur pour l'anchois, l'olive et la tomate."),
        ),
        listOf("Viandes rouges"),
        "9-11", "Pas besoin de carafer.",
    )
    val ROSE = Style(
        "Rosé sec",
        listOf(
            a("Cuisine d'été et grillades", "Fraîcheur et fruit."),
            a("Salades composées", "Vin léger et désaltérant."),
            a("Pizza", "Accord convivial."),
            a("Cuisine méditerranéenne (tapenade, pissaladière)", "Le rosé de Provence chez lui."),
            a("Melon et jambon cru", "Fraîcheur et fruit pour le sucré-salé."),
            a("Brochettes de poulet ou de crevettes", "Un rosé léger pour les grillades d'été."),
            a("Taboulé et mezze", "Simple, frais, sans tanin pour les herbes et le citron."),
            a("Cuisine asiatique douce (rouleaux de printemps)", "Pas de tanin pour heurter la sauce."),
        ),
        listOf("Viandes en sauce riches", "Desserts au chocolat"),
        "8-10", "Pas besoin de carafer.",
    )
    val ROSE_GASTRO = Style(
        "Rosé de gastronomie (Tavel, Bandol)",
        listOf(
            a("Bouillabaisse", "Assez de corps pour un plat de caractère."),
            a("Cuisine épicée (tajine, couscous)", "Vin vineux et fruité."),
            a("Charcuterie", "Fruit et structure."),
            a("Agneau grillé", "Un rosé qui tient tête à une viande."),
            a("Paëlla", "Assez de corps pour le safran, les fruits de mer et le chorizo."),
            a("Rougets ou thon grillés", "Un rosé vineux pour des poissons de caractère."),
            a("Aïoli provençal", "Accord régional : l'ail et les légumes veulent un vin solide."),
            a("Cuisine indienne (tandoori, biryani)", "Fruit et fraîcheur sans tanin face aux épices."),
        ),
        listOf("Desserts"),
        "10-12", "Pas besoin de carafer.",
    )
    val EFFERVESCENT = Style(
        "Effervescent",
        listOf(
            a("Apéritif et gougères", "Classique."),
            a("Huîtres et fruits de mer", "Bulles fines et fraîcheur iodée."),
            a("Poisson en sauce légère", "Pour les cuvées vineuses ou millésimées."),
            a("Parmesan", "Accord étonnant avec les vins de réserve."),
            a("Sushis et sashimis", "Les bulles et la fraîcheur répondent au poisson cru."),
            a("Saint-Jacques crues ou snackées (blanc de blancs)", "Finesse contre finesse."),
            a("Volaille à la crème (champagne vineux)", "Un champagne de pinot noir tient un plat."),
            a("Fraises ou tarte aux fruits rouges (rosé, demi-sec)", "Pour le dessert, choisir un rosé ou un demi-sec."),
        ),
        listOf("Desserts très sucrés (pour un brut)", "Viandes rouges"),
        "7-9", "Pas besoin de carafer.",
    )
    val LIQUOREUX = Style(
        "Vin liquoreux",
        listOf(
            a("Foie gras", "Accord classique : sucre et gras."),
            a("Roquefort ou bleu", "Le sucre contre le sel : accord culte."),
            a("Tarte aux fruits (abricots, pommes)", "Le vin doit être plus sucré que le dessert."),
            a("Volaille aux épices douces", "Pour les audacieux."),
            a("Crème brûlée ou tarte au citron", "Le sucre du vin doit égaler celui du dessert ; l'acidité tient le citron."),
            a("Poulet au curry ou cuisine thaïe", "Le moelleux apaise le piquant."),
            a("Comté très vieux ou Mimolette extra-vieille", "Notes de fruits secs partagées."),
            a("Homard à la vanille", "Accord audacieux sucré-iodé."),
        ),
        listOf("Desserts au chocolat noir", "Viandes rouges"),
        "8-10", "Pas besoin de carafer.",
    )
    val MUTE = Style(
        "Vin muté (Porto, Banyuls, Maury)",
        listOf(
            a("Dessert au chocolat noir", "Un des rares vins qui tienne face au chocolat."),
            a("Fromages bleus (Stilton, Roquefort)", "Accord classique."),
            a("Fruits secs et noix", "Notes de fruits cuits."),
            a("Melon (Porto blanc ou tawny)", "Classique en entrée."),
            a("Tarte aux noix ou aux figues", "Les notes de fruits secs du tawny."),
            a("Fondant au chocolat (Banyuls, Maury)", "Chocolat et vin muté, accord roussillonnais."),
            a("Cigare ou café (vieux tawny)", "Pour la fin du repas."),
            a("Canard aux figues (Banyuls)", "Le Banyuls réduit en sauce et servi en verre."),
        ),
        listOf("Poissons", "Plats légers"),
        "14-16", "Carafer les Vintage pour enlever le dépôt.",
    )

    val MUTE_OXYDATIF = Style(
        "Vin doux naturel ambré ou tuilé (Rivesaltes, Maury, Banyuls)",
        listOf(
            a("Foie gras, chutney de mangue ou d'échalotes", "Le vin a digéré son sucre : il équilibre le gras sans l'alourdir."),
            a("Lièvre à la royale, civet", "Cacao, café et épices du vin face à la sauce la plus corsée."),
            a("Canard laqué, canard à l'orange", "Le laqué et l'écorce d'orange se retrouvent dans le vin."),
            a("Tajine de poulet au citron confit ou aux abricots", "Fruits confits et épices douces des deux côtés."),
            a("Porc aux épices, porc au caramel", "Le sucré-salé répond aux notes de caramel de l'élevage."),
            a("Curry et cuisine indienne", "Noix et épices du vin prolongent le curry."),
            a("Fourme d'Ambert et vieux comté", "Le sucre contre le sel, la noix avec la noix."),
            a("Tarte Tatin, tarte aux abricots", "Fruits cuits et caramel, comme dans le verre."),
            a("Opéra, tiramisu", "Le café et le cacao du vin prolongent le dessert."),
            a("Anchois et fruits secs à l'apéritif", "L'accord catalan, pour les plus vieux."),
        ),
        listOf("Poissons délicats", "Crudités et salades vinaigrées"),
        "12-14", "Pas besoin de carafer ; ouvrir une heure avant. Une fois ouverte, la bouteille se garde plusieurs semaines.",
    )
    val MUTE_GRENAT = Style(
        "Vin doux naturel grenat ou rimage (Maury, Banyuls, Rivesaltes)",
        listOf(
            a("Fondant au chocolat noir", "Fruit noir et tanins doux face au cacao."),
            a("Forêt-noire", "Cerise et chocolat, dans l'assiette et dans le verre."),
            a("Soupe de fruits rouges", "Le vin a le même fruit que le dessert."),
            a("Agneau de sept heures aux pruneaux", "Viande fondante et fruit confit, tanins encore présents."),
            a("Rôti de porc aux pruneaux", "Le fruit du vin prolonge celui de la sauce."),
            a("Viande grillée, confit de tomate", "Le sucré de la tomate confite fait le lien."),
            a("Cuisine du Sichuan", "Le sucre apaise le piment."),
            a("Roquefort et fromages bleus", "Le sucre contre le sel."),
        ),
        listOf("Poissons", "Plats légers"),
        "14-16", "Carafer 30 min les plus jeunes. Une fois ouverte, la bouteille se boit en une à deux semaines.",
    )
    val MUSCAT_DOUX = Style(
        "Muscat doux naturel (Rivesaltes, Frontignan, Cap Corse)",
        listOf(
            a("Tarte au citron, salade d'oranges", "Les agrumes du vin répondent à ceux du dessert."),
            a("Tarte aux abricots ou aux pêches", "Fruit frais et parfumé des deux côtés."),
            a("Melon", "L'entrée classique du Midi."),
            a("Roquefort et gorgonzola", "Le sucre contre le sel."),
            a("Foie gras", "Pour les amateurs de vins très parfumés, en petite quantité."),
            a("Tajine de poulet au citron confit", "Surtout avec un muscat de quelques années."),
            a("Homard rôti, lotte à l'armoricaine", "Accord audacieux, avec un muscat évolué et peu sucré en bouche."),
            a("Taboulé aux agrumes et à la menthe", "Menthe et agrumes se retrouvent dans le vin."),
        ),
        listOf("Viandes rouges", "Chocolat noir"),
        "8-10", "Pas besoin de carafer.",
    )

    val ROUGE_MEDITERRANEE = Style(
        "Rouge solaire du Sud de l'Europe (primitivo, nero d'avola, touriga, agiorgitiko)",
        listOf(
            a("Pizza et pâtes à la sauce tomate", "Fruit mûr et acidité douce face à la tomate."),
            a("Aubergines alla parmigiana", "Plat généreux du Sud de l'Italie, vin du même soleil."),
            a("Moussaka", "Accord grec : agiorgitiko ou xinomavro jeune."),
            a("Agneau grillé aux herbes, souvlaki", "Le vin chaleureux répond aux herbes sèches et au grillé."),
            a("Brochettes et grillades au feu de bois", "Tanins mûrs et fruit généreux pour la viande grillée."),
            a("Chevreau ou cochon de lait rôti", "Accord portugais et italien du Sud."),
            a("Ragoût de bœuf aux olives", "Fruits noirs et épices pour les plats mijotés du Sud."),
            a("Pecorino et fromages de brebis affinés", "Fromages salés du Sud pour des rouges charnus."),
        ),
        listOf("Poissons délicats", "Huîtres"),
        "16-18", "Carafer 1 h les cuvées concentrées.",
    )
    val VIN_SOUS_VOILE = Style(
        "Vin sec sous voile ou oxydatif (fino, amontillado, rancio sec)",
        listOf(
            a("Jambon ibérique (jamón)", "L'accord andalou : le sel du jambon et la salinité du fino."),
            a("Amandes salées et olives", "L'apéritif espagnol par excellence."),
            a("Fritures de poisson (pescaíto frito)", "Un fino glacé coupe le gras de la friture."),
            a("Gambas à la plancha", "Les notes iodées et salines se répondent."),
            a("Sushis et sashimis", "Le fino a l'umami et la sécheresse qu'il faut."),
            a("Consommé et soupes claires", "Accord classique de la cuisine anglaise et espagnole."),
            a("Comté et vieux fromages (amontillado)", "Noix et noisette dans le vin comme dans le fromage."),
            a("Champignons et morilles (amontillado)", "Notes boisées et oxydatives pour le sous-bois."),
        ),
        listOf("Desserts sucrés", "Viandes rouges en sauce"),
        "7-9 (fino, manzanilla), 12-14 (amontillado, oloroso, rancio sec)",
        "Pas besoin de carafer. Une fois ouverte, la bouteille de fino se boit en quelques jours.",
    )

    val tous: List<Style> by lazy {
        listOf(
            ROUGE_BORDEAUX_GARDE, ROUGE_BORDEAUX_MERLOT, ROUGE_BORDEAUX_SIMPLE, ROUGE_BOURGOGNE_GARDE, ROUGE_PINOT_LEGER,
            ROUGE_RHONE_NORD, ROUGE_RHONE_SUD, ROUGE_SUD_OUEST, ROUGE_LOIRE, ROUGE_LANGUEDOC, ROUGE_ITALIE_GARDE,
            ROUGE_ESPAGNE, ROUGE_NOUVEAU_MONDE, BLANC_BOURGOGNE, BLANC_MINERAL, BLANC_BORDEAUX, BLANC_RHONE,
            BLANC_ALSACE_SEC, BLANC_AROMATIQUE, BLANC_LOIRE_CHENIN, BLANC_SUD, ROSE, ROSE_GASTRO, EFFERVESCENT,
            LIQUOREUX, MUTE, MUTE_OXYDATIF, MUTE_GRENAT, MUSCAT_DOUX, ROUGE_MEDITERRANEE, VIN_SOUS_VOILE,
        )
    }
}
