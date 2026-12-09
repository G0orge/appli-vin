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
        ),
        listOf("Viandes rouges", "Poissons délicats"),
        "9-11", "Pas besoin de carafer.",
    )
    val BLANC_LOIRE_CHENIN = Style(
        "Chenin de Loire sec ou demi-sec",
        listOf(
            a("Sandre ou brochet au beurre blanc", "Accord ligérien classique."),
            a("Volaille à la crème", "Acidité qui équilibre la crème."),
            a("Rillettes", "Fraîcheur contre gras."),
            a("Fromage de chèvre", "Accord régional."),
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
        ),
        listOf("Poissons", "Plats légers"),
        "14-16", "Carafer les Vintage pour enlever le dépôt.",
    )

    val tous: List<Style> by lazy {
        listOf(
            ROUGE_BORDEAUX_GARDE, ROUGE_BORDEAUX_MERLOT, ROUGE_BORDEAUX_SIMPLE, ROUGE_BOURGOGNE_GARDE, ROUGE_PINOT_LEGER,
            ROUGE_RHONE_NORD, ROUGE_RHONE_SUD, ROUGE_SUD_OUEST, ROUGE_LOIRE, ROUGE_LANGUEDOC, ROUGE_ITALIE_GARDE,
            ROUGE_ESPAGNE, ROUGE_NOUVEAU_MONDE, BLANC_BOURGOGNE, BLANC_MINERAL, BLANC_BORDEAUX, BLANC_RHONE,
            BLANC_ALSACE_SEC, BLANC_AROMATIQUE, BLANC_LOIRE_CHENIN, BLANC_SUD, ROSE, ROSE_GASTRO, EFFERVESCENT,
            LIQUOREUX, MUTE,
        )
    }
}
