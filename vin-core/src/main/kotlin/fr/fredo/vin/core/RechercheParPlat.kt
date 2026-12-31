package fr.fredo.vin.core

import fr.fredo.vin.core.Styles.BLANC_ALSACE_SEC
import fr.fredo.vin.core.Styles.BLANC_AROMATIQUE
import fr.fredo.vin.core.Styles.BLANC_BORDEAUX
import fr.fredo.vin.core.Styles.BLANC_BOURGOGNE
import fr.fredo.vin.core.Styles.BLANC_LOIRE_CHENIN
import fr.fredo.vin.core.Styles.BLANC_MINERAL
import fr.fredo.vin.core.Styles.BLANC_RHONE
import fr.fredo.vin.core.Styles.BLANC_SUD
import fr.fredo.vin.core.Styles.EFFERVESCENT
import fr.fredo.vin.core.Styles.LIQUOREUX
import fr.fredo.vin.core.Styles.MUSCAT_DOUX
import fr.fredo.vin.core.Styles.MUTE
import fr.fredo.vin.core.Styles.MUTE_GRENAT
import fr.fredo.vin.core.Styles.MUTE_OXYDATIF
import fr.fredo.vin.core.Styles.ROSE
import fr.fredo.vin.core.Styles.ROSE_GASTRO
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_GARDE
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_MERLOT
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_SIMPLE
import fr.fredo.vin.core.Styles.ROUGE_BOURGOGNE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_ESPAGNE
import fr.fredo.vin.core.Styles.ROUGE_ITALIE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_LANGUEDOC
import fr.fredo.vin.core.Styles.ROUGE_LOIRE
import fr.fredo.vin.core.Styles.ROUGE_MEDITERRANEE
import fr.fredo.vin.core.Styles.ROUGE_NOUVEAU_MONDE
import fr.fredo.vin.core.Styles.ROUGE_PINOT_LEGER
import fr.fredo.vin.core.Styles.ROUGE_RHONE_NORD
import fr.fredo.vin.core.Styles.ROUGE_RHONE_SUD
import fr.fredo.vin.core.Styles.ROUGE_SUD_OUEST
import fr.fredo.vin.core.Styles.VIN_SOUS_VOILE

/**
 * Une famille de plats, reconnue par des mots-clés, et les familles de vins qui lui vont (la meilleure d'abord).
 * [conseil] donne le principe de l'accord, comme l'expliquerait un sommelier.
 */
data class FamillePlat(val nom: String, val motsCles: List<String>, val styles: List<Style>, val conseil: String = "")

data class StyleConseille(val style: Style, val pourquoi: String, val appellations: List<Appellation>)

data class ResultatPlat(
    val familles: List<FamillePlat>,
    /** Bouteilles de la cave qui conviennent : prêtes à boire d'abord. */
    val dansLaCave: List<BouteilleCave>,
    val styles: List<StyleConseille>,
    /** Quand rien dans la cave ne convient vraiment : les bouteilles qui s'en rapprochent le plus (3 au plus). */
    val aDefaut: List<BouteilleCave> = emptyList(),
)

/** Recherche inversée : à partir d'un plat, quels vins servir ? Tout est calculé sur le téléphone. */
object RechercheParPlat {

    private fun f(nom: String, mots: String, conseil: String, vararg styles: Style) =
        FamillePlat(nom, mots.split(",").map { Texte.normaliser(it) }.filter { it.isNotEmpty() }, styles.toList(), conseil)

    val familles: List<FamillePlat> = listOf(
        // ---------------------------------------------------------------- Viandes rouges
        f("Bœuf grillé ou rôti", "boeuf, bœuf, entrecote, cote de boeuf, steak, bavette, rumsteck, tournedos, filet de boeuf, roti de boeuf, onglet, hampe, faux filet, viande rouge, chateaubriand, steak frites, wellington, rosbif, roast beef, roastbeef, contre filet, pave de boeuf, tomahawk, picanha, basse cote, paleron, fondue bourguignonne, pierrade, steak bleu, entrecote bleue",
            "Plus la viande est grillée et persillée, plus le vin peut être tannique : les tanins s'assouplissent au contact des protéines et du gras.",
            ROUGE_BORDEAUX_GARDE, ROUGE_RHONE_NORD, ROUGE_SUD_OUEST, ROUGE_NOUVEAU_MONDE, ROUGE_ESPAGNE, ROUGE_BORDEAUX_SIMPLE),
        f("Viande crue (tartare, carpaccio)", "tartare, carpaccio, steak tartare",
            "La viande crue est délicate et souvent relevée (câpres, moutarde) : un rouge fruité, peu tannique, servi frais.",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROSE_GASTRO),
        f("Plats mijotés au vin rouge", "bourguignon, coq au vin, pot au feu, civet, estouffade, joue, daube, carbonade, boeuf carottes, gardiane, meurette, braise, carbonnade, goulash, stroganoff, mironton, ragout, hochepot, alouettes sans tete, oiseaux sans tete",
            "Règle d'or : servir le même type de vin que celui de la sauce, en un peu meilleur.",
            ROUGE_BOURGOGNE_GARDE, ROUGE_RHONE_NORD, ROUGE_RHONE_SUD, ROUGE_BORDEAUX_MERLOT),
        f("Agneau", "agneau, gigot, mouton, souris, mechoui, carre d agneau, epaule, navarin, cotelettes d agneau, noisette d agneau",
            "L'agneau, goûteux et un peu gras, aime les rouges de Bordeaux (Pauillac surtout) et du Sud, avec leurs notes d'herbes.",
            ROUGE_BORDEAUX_GARDE, ROUGE_RHONE_SUD, ROUGE_RHONE_NORD, ROUGE_ESPAGNE, ROUGE_LANGUEDOC, ROUGE_MEDITERRANEE),
        f("Gibier à poil", "gibier, chevreuil, sanglier, biche, cerf, lievre, marcassin, venaison",
            "Chair puissante et sauces corsées : un rouge de caractère, idéalement avec quelques années de bouteille.",
            ROUGE_RHONE_NORD, ROUGE_BOURGOGNE_GARDE, ROUGE_SUD_OUEST, ROUGE_ITALIE_GARDE, ROUGE_BORDEAUX_GARDE, MUTE_OXYDATIF),
        f("Gibier à plume", "faisan, perdreau, perdrix, pigeon, caille, becasse, colvert, palombe, canard sauvage",
            "Chair fine et goûteuse : un pinot noir ou un bordeaux évolué, aux arômes de sous-bois.",
            ROUGE_BOURGOGNE_GARDE, ROUGE_BORDEAUX_GARDE, ROUGE_BORDEAUX_MERLOT, ROUGE_RHONE_NORD),
        f("Canard", "canard, magret, confit, aiguillettes, canette, parmentier de canard, canard a l orange, canard aux cerises, pommes sarladaises, cassoulet au canard",
            "Le gras du canard demande des tanins : Sud-Ouest pour le confit, merlot pour les sauces aux fruits.",
            ROUGE_SUD_OUEST, ROUGE_BORDEAUX_MERLOT, ROUGE_RHONE_SUD, ROUGE_BOURGOGNE_GARDE, MUTE_OXYDATIF),
        f("Foie gras", "foie gras, foie gras poele, terrine de foie gras",
            "Froid : un liquoreux pas trop sucré ou un blanc aromatique. Poêlé : un rouge tannique du Sud-Ouest marche aussi.",
            LIQUOREUX, BLANC_AROMATIQUE, EFFERVESCENT, ROUGE_SUD_OUEST, MUTE_OXYDATIF, MUSCAT_DOUX),
        f("Abats", "rognons, ris de veau, foie de veau, tete de veau, langue, tripes, andouillette, boudin noir, andouille, boudin, gesier",
            "Goût franc et texture riche : un vin avec de la fraîcheur pour ne pas alourdir.",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROUGE_RHONE_NORD, BLANC_BOURGOGNE),
        // ---------------------------------------------------------------- Viandes blanches et volailles
        f("Volaille rôtie", "poulet, volaille, chapon, pintade, dinde, poularde, coquelet, poulet roti, poulet basquaise, oie, cuisse de poulet, nuggets, poulet au citron, poulet frites, poulet yassa",
            "Une volaille simple va avec presque tout ; une belle volaille fermière mérite un pinot noir ou un chardonnay de Bourgogne.",
            ROUGE_BOURGOGNE_GARDE, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE, ROUGE_BORDEAUX_MERLOT, ROUGE_LOIRE),
        f("Plats à la crème", "creme, morille, sauce blanche, blanquette, vol au vent, gratin, supreme, fricassee, sauce au roquefort, bouchee a la reine, ficelle picarde, waterzooi, boeuf a la creme, champignons a la creme",
            "Une sauce crémée appelle un blanc ample, idéalement élevé en fût : la rondeur répond à la rondeur.",
            BLANC_BOURGOGNE, BLANC_LOIRE_CHENIN, BLANC_RHONE, EFFERVESCENT),
        f("Porc", "porc, filet mignon, cotelette, cote de porc, travers, roti de porc, rouelle, saucisse, petit sale, echine, jambon braise, cochon de lait, jambonneau, jarret, palette, morteau, potjevleesch",
            "Le porc est accommodant : rouge léger, blanc d'Alsace ou rouge souple selon la sauce.",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROUGE_BORDEAUX_MERLOT, BLANC_ALSACE_SEC, ROUGE_ESPAGNE),
        f("Veau", "veau, escalope, osso buco, paupiette, roti de veau, cote de veau, saltimbocca, vitello tonnato, cordon bleu, blanquette de veau, noix de veau",
            "Viande fine : éviter les tanins trop fermes. Un rouge souple ou un blanc ample selon la sauce.",
            ROUGE_LOIRE, BLANC_BOURGOGNE, ROUGE_ITALIE_GARDE, ROUGE_PINOT_LEGER, ROUGE_BORDEAUX_MERLOT),
        f("Lapin", "lapin, lapin moutarde, lapin aux pruneaux, lapereau, civet de lapin",
            "Chair blanche et sauce de caractère : un rouge souple, ou un blanc vif à la moutarde.",
            ROUGE_LOIRE, ROUGE_BORDEAUX_MERLOT, BLANC_LOIRE_CHENIN, ROUGE_PINOT_LEGER),
        f("Charcuterie", "charcuterie, saucisson, jambon, terrine, pate, rillettes, rillons, chorizo, jambon cru, coppa, pate en croute, jambon persille",
            "Le gras et le sel aiment la fraîcheur : un rouge léger servi frais, ou un rosé.",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROUGE_BORDEAUX_SIMPLE, ROSE, ROUGE_ESPAGNE, VIN_SOUS_VOILE),
        f("Spécialités alsaciennes", "choucroute, tarte flambee, flammekueche, baeckeoffe, presskopf, knack",
            "Accord régional : le riesling sec coupe le gras, le pinot gris accompagne les plats plus riches.",
            BLANC_ALSACE_SEC, ROUGE_PINOT_LEGER, BLANC_AROMATIQUE),
        f("Spécialités lyonnaises", "quenelle, cervelas, saucisson brioche, saucisson en brioche, tablier de sapeur, gratin dauphinois, cardons, quenelles de brochet",
            "Accord régional : beaujolais et côtes-du-rhône, servis frais.",
            ROUGE_PINOT_LEGER, ROUGE_RHONE_NORD, BLANC_BOURGOGNE),
        f("Plats du Sud mijotés", "cassoulet, tajine, couscous, garbure, ratatouille, paella, aioli, pieds paquets, piperade, axoa",
            "Plats généreux et parfumés : un vin solaire, rouge du Sud ou rosé de gastronomie.",
            ROUGE_SUD_OUEST, ROUGE_RHONE_SUD, ROSE_GASTRO, ROUGE_LANGUEDOC, ROUGE_ESPAGNE),
        f("Plats montagnards", "raclette, fondue, tartiflette, croziflette, berthoud, diots, crozets, aligot, truffade, morbiflette, gratin savoyard, boite chaude, fondue savoyarde",
            "Fromage fondu et charcuterie : un blanc vif de Savoie ou un rouge léger pour la fraîcheur.",
            BLANC_MINERAL, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE, BLANC_ALSACE_SEC),
        f("Plats familiaux", "hachis parmentier, gratin, lasagne, chili, moussaka, pot au feu, potee, poule au pot, endives au jambon, quiche, croque monsieur, croque madame, welsh, hot dog, poutine, flamiche, endive, chicon, tomates farcies, courgettes farcies, legumes farcis, chou farci, puree, pomme de terre, frites, sandwich, panini, bagel, macaronis au fromage",
            "Des plats simples qui veulent des vins de plaisir, fruités et sans prétention.",
            ROUGE_BORDEAUX_SIMPLE, ROUGE_PINOT_LEGER, ROUGE_LANGUEDOC, ROUGE_RHONE_SUD),
        f("Galettes de sarrasin", "galette bretonne, galette de sarrasin, galette de ble noir, galette complete, galette saucisse, galette au jambon, crepe salee, crepe au jambon, crepe au fromage",
            "Le goût de noisette du sarrasin aime un blanc vif de Loire ou des bulles ; un rouge léger avec la saucisse.",
            BLANC_MINERAL, BLANC_LOIRE_CHENIN, EFFERVESCENT, ROUGE_LOIRE),
        // ---------------------------------------------------------------- Poissons et fruits de mer
        f("Poisson grillé ou poêlé", "poisson, bar, loup, dorade, daurade, sardine, maquereau, truite, cabillaud, colin, merlu, lieu, rouget, poisson pane, perche, fish and chips, truite au bleu, raie, limande, carrelet, eglefin, hareng, anguille, friture",
            "Un poisson simplement cuisiné veut un blanc vif et minéral ; l'iode et le citron aiment l'acidité.",
            BLANC_MINERAL, BLANC_SUD, BLANC_BORDEAUX, BLANC_ALSACE_SEC),
        f("Poisson noble en sauce", "sole, turbot, saint pierre, sandre, brochet, beurre blanc, lotte, barbue, sole meuniere, filet de sole, omble, quenelles de brochet",
            "Chair fine et sauce au beurre : un grand blanc ample, chardonnay ou chenin.",
            BLANC_BOURGOGNE, BLANC_LOIRE_CHENIN, BLANC_BORDEAUX, BLANC_RHONE, EFFERVESCENT),
        f("Saumon et thon", "saumon, thon, espadon, pave de saumon, saumon grille, thon mi cuit, tataki",
            "Poissons gras et goûteux : un blanc ample, ou un rouge léger peu tannique (pinot noir).",
            BLANC_BOURGOGNE, ROUGE_PINOT_LEGER, ROSE_GASTRO, BLANC_LOIRE_CHENIN),
        f("Poisson fumé et caviar", "saumon fume, truite fumee, haddock, caviar, oeufs de poisson, tarama, blinis, anchois",
            "Le fumé et le sel veulent des bulles ou un blanc très vif.",
            EFFERVESCENT, BLANC_MINERAL, BLANC_ALSACE_SEC),
        f("Poisson cru", "ceviche, tartare de poisson, carpaccio de poisson, poke, gravlax",
            "Acidité et fraîcheur : un blanc vif, un champagne brut ou un riesling sec.",
            BLANC_MINERAL, EFFERVESCENT, BLANC_ALSACE_SEC),
        f("Sushis et cuisine japonaise", "sushi, sashimi, maki, california, chirashi, temaki, nigiri, japonais, gyoza, yakitori, teriyaki, tempura, wasabi",
            "Riz vinaigré, poisson cru et sauce soja : un blanc vif, un champagne brut ou un riesling sec. " +
                "Avec le saumon ou une sauce teriyaki, un rosé sec ou un pinot noir léger servi frais marche aussi.",
            BLANC_MINERAL, EFFERVESCENT, BLANC_ALSACE_SEC, ROSE, ROUGE_PINOT_LEGER, BLANC_LOIRE_CHENIN),
        f("Huîtres et coquillages", "huitre, moule, coquillage, bulot, bigorneau, palourde, couteau, moules frites, moules marinieres, praire, oursin",
            "Iode et sel : un blanc très sec et minéral (muscadet, chablis, picpoul) ou un champagne brut.",
            BLANC_MINERAL, EFFERVESCENT, BLANC_SUD),
        f("Fruits de mer", "crevette, fruits de mer, plateau, gambas, encornet, calamar, poulpe, seiche, tempura, oursin, tielle, supion, chipiron",
            "Chair sucrée et iodée : un blanc vif ou des bulles.",
            BLANC_MINERAL, EFFERVESCENT, BLANC_SUD, BLANC_BORDEAUX),
        f("Crustacés et Saint-Jacques", "homard, langouste, langoustine, saint jacques, coquille saint jacques, crabe, araignee, tourteau, noix de saint jacques, ecrevisse",
            "Chair fine et sucrée : un grand blanc ample, ou un champagne blanc de blancs.",
            BLANC_BOURGOGNE, EFFERVESCENT, BLANC_BORDEAUX, BLANC_RHONE, BLANC_LOIRE_CHENIN),
        f("Soupe de poisson", "bouillabaisse, soupe de poisson, bourride, cotriade, waterzoi",
            "Ail, safran et fenouil : un blanc ou un rosé du Sud, avec du corps.",
            BLANC_SUD, ROSE_GASTRO, BLANC_RHONE),
        f("Morue et brandade", "morue, brandade, bacalhau, accras",
            "Le sel de la morue aime les blancs du Sud ou un rosé vineux.",
            BLANC_SUD, BLANC_RHONE, ROSE_GASTRO),
        // ---------------------------------------------------------------- Cuisines du monde
        f("Burgers", "burger, hamburger, cheeseburger, smash burger, bacon burger, hot dog, pulled pork, poutine",
            "Viande hachée, fromage fondu et sauce : un rouge fruité et généreux, peu boisé, servi un peu frais. " +
                "Côtes-du-rhône, languedoc, malbec ou zinfandel ; un rosé de gastronomie l'été.",
            ROUGE_RHONE_SUD, ROUGE_LANGUEDOC, ROUGE_NOUVEAU_MONDE, ROUGE_SUD_OUEST, ROUGE_BORDEAUX_SIMPLE, ROSE_GASTRO),
        f("Cuisine chinoise", "chinois, chinoise, canard laque, porc laque, aigre doux, porc au caramel, poulet aux noix de cajou, riz cantonais, dim sum, bao, raviolis vapeur, wonton, sichuan, mapo tofu, nouilles sautees",
            "Sucré-salé et laqué : un blanc aromatique ou un riesling. Le canard laqué aime aussi un pinot noir léger ; " +
                "le Sichuan pimenté veut un vin frais et peu alcoolisé.",
            BLANC_AROMATIQUE, BLANC_ALSACE_SEC, ROUGE_PINOT_LEGER, EFFERVESCENT, ROSE, MUTE_OXYDATIF),
        f("Cuisine thaïe et vietnamienne", "thai, thaie, thailandais, vietnamien, pad thai, curry vert, curry rouge, tom yum, tom kha, bo bun, pho, nems, rouleaux de printemps, banh mi, lait de coco, larb, tigre qui pleure, rouleau de printemps",
            "Citronnelle, coriandre, piment et lait de coco : un blanc aromatique, un riesling ou un chenin demi-sec. " +
                "Évitez le boisé et les tanins, que le piment rend amers.",
            BLANC_AROMATIQUE, BLANC_ALSACE_SEC, BLANC_LOIRE_CHENIN, ROSE, BLANC_MINERAL),
        f("Cuisine coréenne", "coreen, coreenne, bibimbap, bulgogi, barbecue coreen, kimchi, tteokbokki, poulet frit coreen, japchae",
            "Viande marinée, grillée et relevée : un rouge fruité et frais (pinot noir, gamay) ou un rosé de gastronomie ; " +
                "un riesling si c'est très pimenté.",
            ROUGE_PINOT_LEGER, ROSE_GASTRO, BLANC_ALSACE_SEC, ROUGE_NOUVEAU_MONDE, BLANC_AROMATIQUE),
        f("Ramen et soupes de nouilles", "ramen, udon, soba, soupe de nouilles, laksa, nouilles",
            "Bouillon riche et umami : un blanc sec avec du corps (riesling, chenin) ou un champagne ; un pinot noir léger avec le porc.",
            BLANC_ALSACE_SEC, BLANC_LOIRE_CHENIN, EFFERVESCENT, ROUGE_PINOT_LEGER),
        f("Cuisine asiatique", "asiatique, wok, fondue chinoise, sauce soja, gingembre",
            "Sucré, salé, acide, épicé à la fois : un blanc aromatique ou un riesling, jamais un rouge tannique.",
            BLANC_AROMATIQUE, BLANC_ALSACE_SEC, BLANC_MINERAL, ROSE),
        f("Cuisine indienne et currys", "curry, indien, tandoori, biryani, tikka, massala, korma, dahl, naan, butter chicken, vindaloo, samoussa",
            "Les épices apaisées par un vin aromatique, légèrement moelleux ; éviter l'alcool et les tanins forts.",
            BLANC_AROMATIQUE, BLANC_RHONE, ROSE_GASTRO, LIQUOREUX, MUTE_OXYDATIF),
        f("Cuisine créole et antillaise", "creole, antillais, antillaise, reunionnais, rougail, colombo, carry, boudin creole, boudin antillais, poulet boucane, accras, rougail saucisse",
            "Épices douces, piment et tomate : un vin fruité et frais, sans tanins, ou un blanc aromatique.",
            ROSE_GASTRO, BLANC_AROMATIQUE, ROUGE_PINOT_LEGER, ROUGE_RHONE_SUD),
        f("Cuisine orientale", "tajine, couscous, pastilla, mezze, houmous, falafel, kefta, libanais, marocain, taboule, chakchouka, shakshuka, shawarma, harira, brick a l oeuf, brick au thon, feuille de vigne",
            "Épices douces et fruits secs : un rouge solaire et fruité, ou un rosé de gastronomie.",
            ROUGE_RHONE_SUD, ROSE_GASTRO, ROUGE_LANGUEDOC, BLANC_AROMATIQUE, ROUGE_MEDITERRANEE, MUTE_OXYDATIF),
        f("Plats épicés", "epice, epicee, chili, mexicain, tacos, piment, fajitas, burritos, cajun, chili con carne, guacamole, enchilada, quesadilla, nachos",
            "Le piment amplifie l'alcool et les tanins : choisir un vin fruité, frais et pas trop fort.",
            ROUGE_NOUVEAU_MONDE, BLANC_AROMATIQUE, ROSE_GASTRO, ROUGE_ESPAGNE),
        f("Cuisine italienne", "pates, pizza, lasagne, spaghetti, tagliatelle, bolognaise, carbonara, raviolis, gnocchi, penne, vitello, osso buco, antipasti, pesto, arancini, polenta, cannelloni, linguine, rigatoni, macaroni, coquillette, farfalle, fettuccine, burrata, mozzarella, focaccia, calzone, bruschetta, salade caprese, parmigiana, ravioles, boulette",
            "Sauce tomate = acidité : un rouge italien ou du Sud, lui aussi vif. Sauce crème = blanc ample.",
            ROUGE_ITALIE_GARDE, ROUGE_MEDITERRANEE, ROUGE_LANGUEDOC, ROSE, ROUGE_PINOT_LEGER, BLANC_SUD),
        f("Risotto", "risotto, risotto aux champignons, risotto aux asperges, risotto aux fruits de mer",
            "La texture crémeuse du riz veut un blanc ample ; aux cèpes ou à la truffe, un rouge fin.",
            BLANC_BOURGOGNE, ROUGE_ITALIE_GARDE, BLANC_RHONE, BLANC_SUD),
        f("Cuisine espagnole", "tapas, paella, pintxos, pata negra, jamon, patatas bravas, gaspacho, chorizo, tortilla, empanada, croquetas",
            "Accord de pays : tempranillo pour la charcuterie, rosé ou blanc frais pour la paëlla.",
            ROUGE_ESPAGNE, ROSE_GASTRO, BLANC_SUD, VIN_SOUS_VOILE),
        f("Barbecue et grillades", "barbecue, bbq, grillade, brochette, merguez, chipolata, ribs, plancha, kebab",
            "Le fumé et la caramélisation aiment les rouges fruités et généreux, ou un rosé bien frais.",
            ROUGE_NOUVEAU_MONDE, ROUGE_LANGUEDOC, ROUGE_BORDEAUX_SIMPLE, ROSE, ROUGE_ESPAGNE, ROUGE_MEDITERRANEE),
        // ---------------------------------------------------------------- Légumes, œufs, entrées
        f("Salades et cuisine d'été", "salade, crudites, tomate, quiche, tarte salee, tapenade, pissaladiere, salade nicoise, melon, gaspacho, tarte aux poireaux, tarte a l oignon, tarte aux oignons, tarte a la tomate, tarte a la moutarde, tarte au fromage, tarte au maroilles, tarte aux legumes, feta, concombre, carottes rapees",
            "Fraîcheur, vinaigrette et légumes crus : un rosé ou un blanc vif, servis bien frais.",
            ROSE, BLANC_SUD, ROUGE_PINOT_LEGER, BLANC_MINERAL),
        f("Légumes et cuisine végétarienne", "legumes, vegetarien, vegan, tofu, legumes grilles, tian, ratatouille, poivron, aubergine, courgette, lentilles, pois chiches, soja, tempeh, seitan, epinard, poireau, courge, potiron, potimarron, butternut, chou fleur, brocoli, haricot, avocat, quinoa, betterave, carotte, petits pois, fenouil, patate douce, blette, caponata",
            "Sans viande, les tanins paraissent plus durs : un rouge souple, un rosé ou un blanc du Sud.",
            BLANC_SUD, ROSE, ROUGE_PINOT_LEGER, ROUGE_RHONE_SUD),
        f("Asperges et artichauts", "asperge, artichaut",
            "Légumes difficiles qui rendent les vins métalliques : un sauvignon, un muscat sec ou un riesling.",
            BLANC_MINERAL, BLANC_AROMATIQUE, BLANC_ALSACE_SEC),
        f("Œufs", "oeuf, omelette, oeufs brouilles, oeuf cocotte, oeufs en meurette, souffle, oeuf mimosa, frittata, oeuf a la coque",
            "Le jaune d'œuf tapisse la bouche : un blanc frais, ou le vin de la sauce pour les œufs en meurette.",
            BLANC_BOURGOGNE, BLANC_MINERAL, ROUGE_BOURGOGNE_GARDE, EFFERVESCENT),
        f("Escargots et grenouilles", "escargot, cuisses de grenouille, grenouilles",
            "Beurre, ail et persil : un blanc de Bourgogne vif (aligoté, chablis).",
            BLANC_BOURGOGNE, BLANC_MINERAL),
        f("Champignons et truffe", "champignon, cepe, girolle, truffe, morilles, trompette, pleurote",
            "Sous-bois contre sous-bois : un rouge évolué, pinot noir ou nebbiolo.",
            ROUGE_BOURGOGNE_GARDE, ROUGE_ITALIE_GARDE, ROUGE_BORDEAUX_MERLOT, BLANC_BOURGOGNE),
        f("Soupes et potages", "soupe, potage, veloute, bouillon, soupe a l oignon, minestrone",
            "On boit peu avec la soupe : un blanc sec léger, ou le vin du plat suivant.",
            BLANC_MINERAL, BLANC_ALSACE_SEC, ROUGE_PINOT_LEGER),
        // ---------------------------------------------------------------- Fromages
        f("Fromages à pâte dure", "comte, parmesan, emmental, gruyere, cantal, mimolette, ossau iraty, manchego, beaufort, abondance, tomme, salers, laguiole, morbier, tete de moine",
            "Avec le fromage, le blanc l'emporte plus souvent qu'on ne le croit : un vieux comté adore le vin jaune et le chardonnay.",
            BLANC_BOURGOGNE, ROUGE_BORDEAUX_GARDE, EFFERVESCENT, ROUGE_ESPAGNE, LIQUOREUX, VIN_SOUS_VOILE),
        f("Fromages de chèvre", "chevre, crottin, sainte maure, valencay, selles sur cher, picodon, pelardon, rocamadour, banon",
            "Le chèvre est acide et frais : un sauvignon de Loire, l'accord le plus sûr de la table.",
            BLANC_MINERAL, BLANC_LOIRE_CHENIN, ROUGE_LOIRE, BLANC_SUD),
        f("Fromages bleus", "roquefort, bleu, fourme, stilton, gorgonzola, bleu d auvergne",
            "Le sel et la force du bleu demandent du sucre : un sauternes ou un porto, accord d'opposition.",
            LIQUOREUX, MUTE, MUTE_OXYDATIF, MUTE_GRENAT, MUSCAT_DOUX),
        f("Fromages à croûte lavée", "munster, epoisses, maroilles, langres, livarot, pont l eveque, mont d or, vacherin, reblochon",
            "Fromages puissants qui écrasent les rouges : un blanc aromatique, un vieux bourgogne pour les régionaux.",
            BLANC_AROMATIQUE, ROUGE_BOURGOGNE_GARDE, BLANC_ALSACE_SEC, BLANC_BOURGOGNE),
        f("Fromages à pâte molle", "brie, camembert, saint nectaire, coulommiers, chaource, saint marcellin, fromage, neufchatel, brillat savarin",
            "Croûte fleurie : un rouge souple peu tannique, ou un champagne pour le brie et le chaource.",
            ROUGE_BORDEAUX_MERLOT, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE, EFFERVESCENT),
        f("Plateau de fromages", "plateau de fromages, fromages varies",
            "Un plateau varié s'accorde mieux avec un blanc sec et ample qu'avec un grand rouge.",
            BLANC_BOURGOGNE, ROUGE_PINOT_LEGER, BLANC_RHONE),
        // ---------------------------------------------------------------- Desserts
        f("Desserts aux fruits", "dessert, tarte, fruits, pomme, abricot, poire, tatin, crumble, clafoutis, peche, mirabelle, coing, salade de fruits, poire au vin",
            "Le vin doit être au moins aussi sucré que le dessert, sinon il paraît aigre.",
            LIQUOREUX, EFFERVESCENT, BLANC_AROMATIQUE, BLANC_LOIRE_CHENIN, MUSCAT_DOUX, MUTE_OXYDATIF),
        f("Fruits rouges", "fraise, framboise, fruits rouges, cerise, charlotte, fraisier, soupe de fruits rouges",
            "Un champagne rosé ou un vin doux naturel rouge, pour le fruit et la fraîcheur.",
            EFFERVESCENT, MUTE, MUTE_GRENAT),
        f("Desserts aux agrumes", "tarte au citron, citron, orange, agrumes, crepe suzette, pamplemousse, crepes suzette",
            "L'acidité du dessert veut un liquoreux qui a lui-même de la vivacité (Jurançon, Loire, Sauternes jeune).",
            LIQUOREUX, BLANC_LOIRE_CHENIN, EFFERVESCENT, MUSCAT_DOUX),
        f("Desserts crémeux et pâtisseries", "creme brulee, creme caramel, flan, ile flottante, tiramisu, millefeuille, eclair, paris brest, gateau, galette des rois, macaron, buche, pain perdu, brioche, riz au lait, panna cotta, profiterole, cheesecake, gaufre, crepe, beignet, churros, cannele, kouign amann, baba au rhum, far breton, madeleine, saint honore, baklava, glace, sorbet, omelette norvegienne",
            "Vanille, caramel et beurre : un liquoreux ou un vin muté tuilé.",
            LIQUOREUX, MUTE, MUTE_OXYDATIF, EFFERVESCENT, MUSCAT_DOUX),
        f("Chocolat", "chocolat, fondant, brownie, mousse au chocolat, moelleux au chocolat, foret noire",
            "Le chocolat noir écrase presque tous les vins ; seuls les vins mutés (Banyuls, Maury, porto) lui tiennent tête.",
            MUTE, MUTE_GRENAT, MUTE_OXYDATIF),
        f("Fruits secs et noix", "noix, noisette, amande, fruits secs, figue, datte, nougat, pain d epice",
            "Les notes de fruits secs des vins oxydatifs et mutés.",
            MUTE, MUTE_OXYDATIF, LIQUOREUX),
        // ---------------------------------------------------------------- Apéritif et fêtes
        f("Apéritif", "aperitif, apero, gougere, amuse bouche, toast, chips, olives, cacahuetes, feuillete, verrines",
            "Un vin léger qui ouvre l'appétit : des bulles ou un blanc sec, jamais un vin lourd.",
            EFFERVESCENT, BLANC_MINERAL, BLANC_AROMATIQUE, ROSE, VIN_SOUS_VOILE),
        f("Repas de fête", "noel, reveillon, fete, chapon de noel, dinde aux marrons, saint sylvestre",
            "Pour un repas de fête : bulles à l'apéritif, liquoreux avec le foie gras, grand rouge mûr avec la volaille ou le gibier.",
            EFFERVESCENT, LIQUOREUX, ROUGE_BOURGOGNE_GARDE, ROUGE_BORDEAUX_GARDE),
    )

    /** Suggestions rapides affichées sous le champ de recherche. */
    data class CategoriePlat(val libelle: String, val terme: String, val emoji: String, val groupe: String = "")

    /** Grille de catégories de plats (écran « Quel vin avec mon plat ? »). */
    val categories = listOf(
        CategoriePlat("Bœuf, entrecôte", "boeuf", "🥩", "Viandes"),
        CategoriePlat("Agneau", "agneau", "🍖", "Viandes"),
        CategoriePlat("Volaille", "poulet", "🍗", "Viandes"),
        CategoriePlat("Canard", "canard", "🦆", "Viandes"),
        CategoriePlat("Gibier", "gibier", "🦌", "Viandes"),
        CategoriePlat("Porc, charcuterie", "charcuterie", "🥓", "Viandes"),
        CategoriePlat("Poisson", "poisson", "🐟", "Poissons et fruits de mer"),
        CategoriePlat("Fruits de mer", "fruits de mer", "🦞", "Poissons et fruits de mer"),
        CategoriePlat("Huîtres", "huitres", "🦪", "Poissons et fruits de mer"),
        CategoriePlat("Foie gras", "foie gras", "🥖", "Viandes"),
        CategoriePlat("Fromage doux, pâte molle", "camembert", "🧀", "Fromages"),
        CategoriePlat("Fromage bleu", "roquefort", "🧀", "Fromages"),
        CategoriePlat("Fromage à pâte dure", "comte", "🧀", "Fromages"),
        CategoriePlat("Raclette, fondue", "raclette", "🫕", "Fromages"),
        CategoriePlat("Pizza, pâtes", "pizza", "🍕", "Cuisines du monde"),
        CategoriePlat("Barbecue, grillades", "barbecue", "🔥", "Cuisines du monde"),
        CategoriePlat("Plats épicés", "epice", "🌶️", "Cuisines du monde"),
        CategoriePlat("Sushis, japonais", "sushi", "", "Poissons et fruits de mer"),
        CategoriePlat("Burger", "burger", "", "Cuisines du monde"),
        CategoriePlat("Chinois", "chinois", "🥢", "Cuisines du monde"),
        CategoriePlat("Thaï, vietnamien", "thai", "", "Cuisines du monde"),
        CategoriePlat("Coréen", "coreen", "", "Cuisines du monde"),
        CategoriePlat("Ramen, nouilles", "ramen", "", "Cuisines du monde"),
        CategoriePlat("Champignons", "champignons", "🍄", "Apéritif et légumes"),
        CategoriePlat("Apéritif", "aperitif", "🥂", "Apéritif et légumes"),
        CategoriePlat("Dessert aux fruits", "tarte aux fruits", "🍰", "Desserts"),
        CategoriePlat("Chocolat", "chocolat", "🍫", "Desserts"),
        CategoriePlat("Plats mijotés", "bourguignon", "", "Viandes"),
        CategoriePlat("Veau", "veau", "", "Viandes"),
        CategoriePlat("Lapin", "lapin", "", "Viandes"),
        CategoriePlat("Abats", "rognons", "", "Viandes"),
        CategoriePlat("Saumon, thon", "saumon", "", "Poissons et fruits de mer"),
        CategoriePlat("Crustacés, Saint-Jacques", "homard", "", "Poissons et fruits de mer"),
        CategoriePlat("Fromage de chèvre", "chevre", "", "Fromages"),
        CategoriePlat("Fromage fort", "munster", "", "Fromages"),
        CategoriePlat("Végétarien", "vegetarien", "", "Apéritif et légumes"),
        CategoriePlat("Cuisine orientale", "couscous", "", "Cuisines du monde"),
        CategoriePlat("Fruits rouges", "fraises", "", "Desserts"),
        CategoriePlat("Pâtisseries", "creme brulee", "", "Desserts"),
    )

    /** Viandes et poissons : quand l'un d'eux est cité, un fruit ou des olives dans l'intitulé n'en font ni un dessert ni un apéritif. */
    private val platsPrincipaux = setOf(
        "Bœuf grillé ou rôti", "Agneau", "Gibier à poil", "Gibier à plume", "Canard", "Foie gras", "Abats", "Volaille rôtie",
        "Porc", "Veau", "Lapin", "Poisson grillé ou poêlé", "Poisson noble en sauce", "Saumon et thon",
        "Crustacés et Saint-Jacques", "Fruits de mer",
    )
    private val accompagnements = setOf(
        "Apéritif", "Desserts aux fruits", "Fruits rouges", "Desserts aux agrumes", "Desserts crémeux et pâtisseries", "Chocolat", "Fruits secs et noix",
    )

    // « pâté » et « pâtes » se confondent une fois les accents retirés : on remplace le premier avant de normaliser.
    private val pateDeViande = "[pP][âÂaA][tT][éÉ][sS]?".toRegex()

    private fun singulier(mot: String) = if (mot.length > 3 && (mot.endsWith('S') || mot.endsWith('X'))) mot.dropLast(1) else mot

    /** Un mot tapé répond à un mot-clé : le même, son pluriel, ou un début de mot (« champi » pour « champignon »). */
    private fun memeMot(mot: String, cle: String): Boolean = when {
        mot == cle -> true
        cle == "PATE" || cle.length < 4 -> false
        mot.startsWith(cle) -> cle.length >= 6 || mot.length - cle.length <= 2 // « poire » n'est pas « poireaux »
        else -> mot.length >= 5 && cle.startsWith(mot)
    }

    /** Les mots du plat, et parmi eux ceux qui font partie d'une expression connue (« cordon bleu », « tarte au citron »). */
    private class Lecture(val mots: List<String>, val expressions: Set<String>, val libres: List<String>)

    private fun lire(plat: String): Lecture {
        val mots = Texte.normaliser(plat.replace(pateDeViande, "terrine")).split(' ').filter { it.isNotEmpty() }
        val simples = mots.map(::singulier)
        val pris = BooleanArray(mots.size)
        val trouvees = HashSet<String>()
        for (cle in expressionsConnues) {
            val c = cle.split(' ').map(::singulier)
            for (i in 0..simples.size - c.size) if (simples.subList(i, i + c.size) == c) {
                trouvees += cle
                for (j in i until i + c.size) pris[j] = true
            }
        }
        return Lecture(mots, trouvees, mots.filterIndexed { i, _ -> !pris[i] })
    }

    private val expressionsConnues: List<String> by lazy { familles.flatMap { it.motsCles }.filter { ' ' in it }.distinct() }

    private val motsSeuls: Set<String> by lazy { familles.flatMap { it.motsCles }.filter { ' ' !in it }.toSet() }

    /** Mots de cuisson ou de liaison, trop vagues pour choisir l'explication d'un accord. */
    private val motsVagues = setOf("ROTI", "ROTIE", "ROTIS", "GRILLE", "GRILLEE", "GRILLES", "SAUCE", "AVEC", "FOUR", "POELE", "POELEE", "VANILLE", "MAISON")

    fun familles(plat: String): List<FamillePlat> = familles(lire(plat))

    /** Une expression reconnue l'emporte sur les mots seuls qu'elle contient (« cordon bleu » n'est pas un fromage bleu). */
    private fun familles(lu: Lecture): List<FamillePlat> {
        val trouvees = familles.filter { fam ->
            fam.motsCles.any { cle ->
                if (' ' in cle) cle in lu.expressions
                // Un mot complet (« poire ») n'est pas le début d'un autre (« poireau »).
                else lu.libres.any { memeMot(it, cle) && (it.startsWith(cle) || singulier(it) !in motsSeuls) }
            }
        }
        return if (trouvees.any { it.nom in platsPrincipaux }) trouvees.filter { it.nom !in accompagnements } else trouvees
    }

    fun chercher(plat: String, cave: List<BouteilleCave>, anneeCourante: Int): ResultatPlat {
        val lu = lire(plat)
        val trouvees = familles(lu)
        val points = LinkedHashMap<Style, Int>()
        val raison = HashMap<Style, String>()
        for (fam in trouvees) {
            fam.styles.forEachIndexed { i, st ->
                points[st] = (points[st] ?: 0) + (fam.styles.size - i) * 2
                raison.putIfAbsent(st, "Pour : ${fam.nom.lowercase()}")
            }
        }
        // Repli : chercher le plat dans les accords décrits pour chaque style.
        if (points.isEmpty()) {
            val mots = Texte.normaliser(plat).split(' ').filter { it.length >= 4 && it !in motsVagues }
            Styles.tous.forEach { st ->
                st.accords.firstOrNull { a -> mots.any { Texte.normaliser(a.plat).contains(it) } }?.let { a ->
                    points[st] = 1
                    raison[st] = "${a.plat} : ${a.pourquoi}"
                }
            }
        }
        val classement = points.entries.sortedByDescending { it.value }.map { it.key }
        // Si le plat est cité tel quel dans les accords du style, on affiche cette explication plus précise.
        val motsPlat = lu.libres.filter { it.length >= 4 && it !in motsVagues } + lu.expressions
        val styles = classement.map { st ->
            val precis = st.accords.firstOrNull { a -> motsPlat.any { Texte.normaliser(a.plat).contains(it) } }
            StyleConseille(
                st,
                precis?.let { "${it.plat} : ${it.pourquoi}" } ?: raison[st].orEmpty(),
                BaseAppellations.toutes.filter { it.style == st }.distinctBy { it.nom }.sortedBy { it.pays != "France" }.take(5),
            )
        }

        val rangStyle = classement.withIndex().associate { (i, st) -> st to i }
        val pret = setOf(StatutGarde.APOGEE, StatutGarde.BUVABLE, StatutGarde.DECLIN)
        val dansLaCave = cave
            .filter { it.quantite > 0 && stylePourPlat(it) in rangStyle }
            .sortedWith(
                compareBy<BouteilleCave> {
                    when (it.conseil(anneeCourante)?.statut) {
                        in pret -> 0
                        StatutGarde.PASSE, StatutGarde.INCONNU -> 1
                        else -> 2 // trop jeune : en dernier
                    }
                }
                    // À maturité égale, mes vins les mieux notés passent devant.
                    .thenByDescending { it.noteSur100 ?: -1 }
                    .thenBy { rangStyle[stylePourPlat(it)] }
                    .thenBy { it.conseil(anneeCourante)?.boireAvant ?: Int.MAX_VALUE },
            )
        val aDefaut = if (dansLaCave.isNotEmpty() || classement.isEmpty()) emptyList() else {
            val cibles = classement
            fun distance(b: BouteilleCave): Double {
                val st = stylePourPlat(b)!!
                return cibles.withIndex().minOf { (i, c) -> Proximite.distance(st, c) + i * 0.3 }
            }
            cave.filter { it.quantite > 0 && it.appellation != null }
                .map { it to distance(it) }
                .filter { it.second <= 4.0 }
                .sortedWith(compareBy<Pair<BouteilleCave, Double>> { it.second }
                    .thenBy { if (it.first.conseil(anneeCourante)?.statut in pret) 0 else 1 }
                    .thenByDescending { it.first.noteSur100 ?: -1 })
                .map { it.first }.take(3)
        }
        return ResultatPlat(trouvees, dansLaCave, styles, aDefaut)
    }
}

/** Un vin orange n'est cité par aucune famille de plats : il va où va un blanc aromatique. */
private fun stylePourPlat(b: BouteilleCave): Style? = b.style.let { if (it == Styles.BLANC_MACERATION) BLANC_AROMATIQUE else it }

/** Ressemblance entre deux styles de vin : sorte (bulles, blanc, rosé, rouge, doux) et corps (1 léger à 5 puissant). */
internal object Proximite {
    private enum class Sorte { BULLES, BLANC, ROSE, ROUGE, DOUX }
    private data class Profil(val sorte: Sorte, val corps: Int)

    private val profils: Map<Style, Profil> = with(Styles) {
        mapOf(
            EFFERVESCENT to Profil(Sorte.BULLES, 2),
            BLANC_MINERAL to Profil(Sorte.BLANC, 1), BLANC_ALSACE_SEC to Profil(Sorte.BLANC, 2), BLANC_SUD to Profil(Sorte.BLANC, 2),
            BLANC_BORDEAUX to Profil(Sorte.BLANC, 2), BLANC_AROMATIQUE to Profil(Sorte.BLANC, 3), BLANC_LOIRE_CHENIN to Profil(Sorte.BLANC, 3),
            BLANC_BOURGOGNE to Profil(Sorte.BLANC, 3), BLANC_RHONE to Profil(Sorte.BLANC, 4),
            ROSE to Profil(Sorte.ROSE, 1), ROSE_GASTRO to Profil(Sorte.ROSE, 2),
            ROUGE_PINOT_LEGER to Profil(Sorte.ROUGE, 1), ROUGE_LOIRE to Profil(Sorte.ROUGE, 2), ROUGE_BORDEAUX_SIMPLE to Profil(Sorte.ROUGE, 2),
            ROUGE_BOURGOGNE_GARDE to Profil(Sorte.ROUGE, 3), ROUGE_LANGUEDOC to Profil(Sorte.ROUGE, 3), ROUGE_RHONE_SUD to Profil(Sorte.ROUGE, 4),
            ROUGE_RHONE_NORD to Profil(Sorte.ROUGE, 3), ROUGE_BORDEAUX_MERLOT to Profil(Sorte.ROUGE, 3), ROUGE_ESPAGNE to Profil(Sorte.ROUGE, 4),
            ROUGE_SUD_OUEST to Profil(Sorte.ROUGE, 4), ROUGE_NOUVEAU_MONDE to Profil(Sorte.ROUGE, 4), ROUGE_ITALIE_GARDE to Profil(Sorte.ROUGE, 4),
            ROUGE_BORDEAUX_GARDE to Profil(Sorte.ROUGE, 5),
            LIQUOREUX to Profil(Sorte.DOUX, 4), MUTE to Profil(Sorte.DOUX, 5),
            MUTE_OXYDATIF to Profil(Sorte.DOUX, 5), MUTE_GRENAT to Profil(Sorte.DOUX, 5), MUSCAT_DOUX to Profil(Sorte.DOUX, 4),
            ROUGE_MEDITERRANEE to Profil(Sorte.ROUGE, 4), VIN_SOUS_VOILE to Profil(Sorte.BLANC, 3),
        )
    }

    private fun ecartSorte(a: Sorte, b: Sorte): Double = when {
        a == b -> 0.0
        a == Sorte.DOUX || b == Sorte.DOUX -> 6.0
        setOf(a, b) == setOf(Sorte.BULLES, Sorte.BLANC) -> 0.5
        setOf(a, b) == setOf(Sorte.BLANC, Sorte.ROSE) || setOf(a, b) == setOf(Sorte.ROSE, Sorte.ROUGE) -> 1.0
        setOf(a, b) == setOf(Sorte.BULLES, Sorte.ROSE) -> 1.0
        else -> 2.0
    }

    fun distance(a: Style, b: Style): Double {
        if (a == b) return 0.0
        val pa = profils[a] ?: return 9.0
        val pb = profils[b] ?: return 9.0
        return ecartSorte(pa.sorte, pb.sorte) + kotlin.math.abs(pa.corps - pb.corps) * 0.75
    }
}
