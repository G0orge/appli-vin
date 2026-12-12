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
import fr.fredo.vin.core.Styles.MUTE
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
import fr.fredo.vin.core.Styles.ROUGE_NOUVEAU_MONDE
import fr.fredo.vin.core.Styles.ROUGE_PINOT_LEGER
import fr.fredo.vin.core.Styles.ROUGE_RHONE_NORD
import fr.fredo.vin.core.Styles.ROUGE_RHONE_SUD
import fr.fredo.vin.core.Styles.ROUGE_SUD_OUEST

/** Une famille de plats, reconnue par des mots-clés, et les familles de vins qui lui vont (la meilleure d'abord). */
data class FamillePlat(val nom: String, val motsCles: List<String>, val styles: List<Style>)

data class StyleConseille(val style: Style, val pourquoi: String, val appellations: List<Appellation>)

data class ResultatPlat(
    val familles: List<FamillePlat>,
    /** Bouteilles de la cave qui conviennent : prêtes à boire d'abord. */
    val dansLaCave: List<BouteilleCave>,
    val styles: List<StyleConseille>,
)

/** Recherche inversée : à partir d'un plat, quels vins servir ? Tout est calculé sur le téléphone. */
object RechercheParPlat {

    private fun f(nom: String, mots: String, vararg styles: Style) =
        FamillePlat(nom, mots.split(",").map { Texte.normaliser(it) }.filter { it.isNotEmpty() }, styles.toList())

    val familles: List<FamillePlat> = listOf(
        f("Bœuf", "boeuf, bœuf, entrecote, cote de boeuf, steak, bavette, rumsteck, tournedos, filet de boeuf, roti de boeuf, onglet, viande rouge, tartare",
            ROUGE_BORDEAUX_GARDE, ROUGE_RHONE_NORD, ROUGE_SUD_OUEST, ROUGE_NOUVEAU_MONDE, ROUGE_BORDEAUX_SIMPLE),
        f("Plats mijotés au vin", "bourguignon, coq au vin, pot au feu, civet, estouffade, joue",
            ROUGE_BOURGOGNE_GARDE, ROUGE_RHONE_NORD, ROUGE_BORDEAUX_MERLOT),
        f("Agneau", "agneau, gigot, mouton, souris, mechoui, carre d agneau, epaule",
            ROUGE_BORDEAUX_GARDE, ROUGE_RHONE_SUD, ROUGE_RHONE_NORD, ROUGE_ESPAGNE, ROUGE_LANGUEDOC),
        f("Gibier", "gibier, chevreuil, sanglier, biche, cerf, lievre, faisan, perdreau, perdrix, pigeon, caille",
            ROUGE_RHONE_NORD, ROUGE_BOURGOGNE_GARDE, ROUGE_SUD_OUEST, ROUGE_ITALIE_GARDE),
        f("Canard", "canard, magret, confit, aiguillettes",
            ROUGE_SUD_OUEST, ROUGE_BORDEAUX_MERLOT, ROUGE_RHONE_SUD),
        f("Foie gras", "foie gras", LIQUOREUX, BLANC_AROMATIQUE, EFFERVESCENT),
        f("Volaille rôtie", "poulet, volaille, chapon, pintade, dinde, poularde, coquelet",
            ROUGE_BOURGOGNE_GARDE, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE, ROUGE_BORDEAUX_MERLOT),
        f("Plats à la crème", "creme, morille, sauce blanche, blanquette, vol au vent, gratin",
            BLANC_BOURGOGNE, BLANC_LOIRE_CHENIN, BLANC_RHONE),
        f("Porc", "porc, filet mignon, cotelette, cote de porc, travers, roti de porc, rouelle, andouillette, saucisse",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROUGE_BORDEAUX_MERLOT, BLANC_ALSACE_SEC),
        f("Veau", "veau, escalope, osso buco, paupiette, ris de veau",
            ROUGE_LOIRE, BLANC_BOURGOGNE, ROUGE_ITALIE_GARDE, ROUGE_PINOT_LEGER),
        f("Charcuterie", "charcuterie, saucisson, jambon, terrine, pate, rillettes, rillons, chorizo",
            ROUGE_PINOT_LEGER, ROUGE_LOIRE, ROUGE_BORDEAUX_SIMPLE, ROSE),
        f("Spécialités alsaciennes", "choucroute, tarte flambee, flammekueche, baeckeoffe",
            BLANC_ALSACE_SEC, ROUGE_PINOT_LEGER),
        f("Plats du Sud mijotés", "cassoulet, daube, tajine, couscous, garbure, ratatouille, paella",
            ROUGE_SUD_OUEST, ROUGE_RHONE_SUD, ROSE_GASTRO, ROUGE_LANGUEDOC, ROUGE_ESPAGNE),
        f("Poisson grillé ou poêlé", "poisson, bar, loup, dorade, daurade, sardine, maquereau, truite, cabillaud, colin, merlu, lieu, rouget, poisson pane",
            BLANC_MINERAL, BLANC_SUD, BLANC_BORDEAUX),
        f("Poisson noble en sauce", "sole, turbot, saint pierre, sandre, brochet, beurre blanc, lotte, barbue",
            BLANC_BOURGOGNE, BLANC_LOIRE_CHENIN, BLANC_BORDEAUX),
        f("Saumon et thon", "saumon, thon, espadon", ROUGE_PINOT_LEGER, BLANC_BOURGOGNE, ROSE),
        f("Fruits de mer", "huitre, moule, crevette, fruits de mer, coquillage, bulot, bigorneau, palourde, plateau",
            BLANC_MINERAL, EFFERVESCENT, BLANC_SUD),
        f("Crustacés et Saint-Jacques", "homard, langouste, langoustine, saint jacques, coquille saint jacques, crabe, gambas",
            BLANC_BOURGOGNE, EFFERVESCENT, BLANC_BORDEAUX, BLANC_RHONE),
        f("Soupe de poisson", "bouillabaisse, soupe de poisson, bourride", BLANC_SUD, ROSE_GASTRO),
        f("Cuisine asiatique", "sushi, sashimi, maki, thai, chinois, asiatique, vietnamien, japonais, wok, nems, curry, indien, tandoori",
            BLANC_AROMATIQUE, BLANC_ALSACE_SEC, BLANC_MINERAL),
        f("Plats épicés", "epice, epicee, chili, mexicain, tacos, piment",
            ROUGE_NOUVEAU_MONDE, BLANC_AROMATIQUE, ROSE_GASTRO),
        f("Pâtes, pizza, risotto", "pates, pizza, lasagne, spaghetti, tagliatelle, risotto, bolognaise, carbonara, raviolis",
            ROUGE_ITALIE_GARDE, ROUGE_LANGUEDOC, ROSE, ROUGE_PINOT_LEGER),
        f("Barbecue et grillades", "barbecue, bbq, grillade, brochette, merguez, chipolata, burger, hamburger, ribs",
            ROUGE_NOUVEAU_MONDE, ROUGE_LANGUEDOC, ROUGE_BORDEAUX_SIMPLE, ROSE),
        f("Salades et cuisine d'été", "salade, crudites, tomate, legumes, quiche, tarte salee, vegetarien, tapenade, pissaladiere",
            ROSE, BLANC_SUD, ROUGE_PINOT_LEGER, BLANC_MINERAL),
        f("Champignons et truffe", "champignon, cepe, girolle, truffe", ROUGE_BOURGOGNE_GARDE, ROUGE_ITALIE_GARDE, ROUGE_BORDEAUX_MERLOT),
        f("Fromages de montagne", "raclette, fondue, tartiflette, reblochon, beaufort, abondance, tomme",
            BLANC_MINERAL, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE),
        f("Fromages à pâte dure", "comte, parmesan, emmental, gruyere, cantal, mimolette, ossau iraty, manchego",
            BLANC_BOURGOGNE, ROUGE_BORDEAUX_GARDE, EFFERVESCENT, ROUGE_ESPAGNE),
        f("Fromages de chèvre", "chevre, crottin, sainte maure, valencay, selles sur cher", BLANC_MINERAL, ROUGE_LOIRE, BLANC_LOIRE_CHENIN),
        f("Fromages bleus", "roquefort, bleu, fourme, stilton, gorgonzola", LIQUOREUX, MUTE),
        f("Fromages forts", "munster, epoisses, maroilles, langres, livarot, pont l eveque", BLANC_AROMATIQUE, ROUGE_BOURGOGNE_GARDE),
        f("Fromages à pâte molle", "brie, camembert, saint nectaire, coulommiers, fromage", ROUGE_BORDEAUX_MERLOT, ROUGE_PINOT_LEGER, BLANC_BOURGOGNE),
        f("Desserts aux fruits", "dessert, tarte, fruits, pomme, abricot, poire, tatin, gateau, crumble, clafoutis, peche",
            LIQUOREUX, EFFERVESCENT),
        f("Chocolat", "chocolat, fondant, brownie, mousse au chocolat", MUTE),
        f("Apéritif", "aperitif, apero, gougere, amuse bouche, toast, chips", EFFERVESCENT, BLANC_MINERAL, BLANC_AROMATIQUE),
    )

    /** Suggestions rapides affichées sous le champ de recherche. */
    data class CategoriePlat(val libelle: String, val terme: String, val emoji: String)

    /** Grille de catégories de plats (écran « Quel vin avec mon plat ? »). */
    val categories = listOf(
        CategoriePlat("Bœuf, entrecôte", "boeuf", "🥩"),
        CategoriePlat("Agneau", "agneau", "🍖"),
        CategoriePlat("Volaille", "poulet", "🍗"),
        CategoriePlat("Canard", "canard", "🦆"),
        CategoriePlat("Gibier", "gibier", "🦌"),
        CategoriePlat("Porc, charcuterie", "charcuterie", "🥓"),
        CategoriePlat("Poisson", "poisson", "🐟"),
        CategoriePlat("Fruits de mer", "fruits de mer", "🦞"),
        CategoriePlat("Huîtres", "huitres", "🦪"),
        CategoriePlat("Foie gras", "foie gras", "🥖"),
        CategoriePlat("Fromage doux, pâte molle", "camembert", "🧀"),
        CategoriePlat("Fromage bleu", "roquefort", "🧀"),
        CategoriePlat("Fromage à pâte dure", "comte", "🧀"),
        CategoriePlat("Raclette, fondue", "raclette", "🫕"),
        CategoriePlat("Pizza, pâtes", "pizza", "🍕"),
        CategoriePlat("Barbecue, grillades", "barbecue", "🔥"),
        CategoriePlat("Mets épicés", "epice", "🌶️"),
        CategoriePlat("Cuisine asiatique", "asiatique", "🥢"),
        CategoriePlat("Champignons", "champignons", "🍄"),
        CategoriePlat("Apéritif", "aperitif", "🥂"),
        CategoriePlat("Dessert aux fruits", "tarte aux fruits", "🍰"),
        CategoriePlat("Chocolat", "chocolat", "🍫"),
    )

    val suggestions = listOf(
        "Bœuf", "Agneau", "Volaille", "Canard", "Poisson", "Fruits de mer", "Fromage",
        "Pizza", "Barbecue", "Asiatique", "Dessert", "Chocolat", "Apéritif",
    )

    fun familles(plat: String): List<FamillePlat> {
        val mots = Texte.normaliser(plat).split(' ').filter { it.isNotEmpty() }
        if (mots.isEmpty()) return emptyList()
        val phrase = " " + mots.joinToString(" ") + " "
        return familles.filter { fam ->
            fam.motsCles.any { cle ->
                if (' ' in cle) phrase.contains(" $cle")
                else mots.any { m -> m == cle || (cle.length >= 4 && (m.startsWith(cle) || (m.length >= 5 && cle.startsWith(m)))) }
            }
        }
    }

    fun chercher(plat: String, cave: List<BouteilleCave>, anneeCourante: Int): ResultatPlat {
        val trouvees = familles(plat)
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
            val mots = Texte.normaliser(plat).split(' ').filter { it.length >= 4 }
            Styles.tous.forEach { st ->
                st.accords.firstOrNull { a -> mots.any { Texte.normaliser(a.plat).contains(it) } }?.let { a ->
                    points[st] = 1
                    raison[st] = "${a.plat} : ${a.pourquoi}"
                }
            }
        }
        val classement = points.entries.sortedByDescending { it.value }.map { it.key }
        // Si le plat est cité tel quel dans les accords du style, on affiche cette explication plus précise.
        val motsPlat = Texte.normaliser(plat).split(' ').filter { it.length >= 4 }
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
            .filter { it.quantite > 0 && it.appellation?.style in rangStyle }
            .sortedWith(
                compareBy<BouteilleCave> {
                    when (it.conseil(anneeCourante)?.statut) {
                        in pret -> 0
                        StatutGarde.PASSE, StatutGarde.INCONNU -> 1
                        else -> 2 // trop jeune : en dernier
                    }
                }.thenBy { rangStyle[it.appellation!!.style] }
                    .thenBy { it.conseil(anneeCourante)?.boireAvant ?: Int.MAX_VALUE },
            )
        return ResultatPlat(trouvees, dansLaCave, styles)
    }
}
