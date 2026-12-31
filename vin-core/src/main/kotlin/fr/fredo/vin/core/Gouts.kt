package fr.fredo.vin.core

/** Ce qu'on s'attend à trouver dans le verre. */
data class Gout(
    /** Arômes quand le vin est jeune. */
    val jeune: List<String>,
    /** Arômes qui apparaissent avec l'âge. */
    val evolue: List<String>,
    /** Sensation en bouche : corps, tanins, acidité. */
    val bouche: String,
)

object Gouts {
    private fun g(jeune: String, evolue: String, bouche: String) =
        Gout(jeune.split(",").map { it.trim() }, evolue.split(",").map { it.trim() }, bouche)

    private val parStyle: Map<Style, Gout> = with(Styles) {
        mapOf(
            ROUGE_BORDEAUX_GARDE to g("cassis, mûre, cèdre, poivron, vanille et pain grillé (fût)",
                "boîte à cigares, cuir, sous-bois, truffe, graphite", "Corps puissant, tanins fermes qui s'assouplissent avec l'âge, finale longue."),
            ROUGE_BORDEAUX_MERLOT to g("prune, cerise noire, mûre, réglisse, vanille",
                "truffe, cuir, fruits secs, sous-bois", "Rond et velouté, tanins souples, chair généreuse."),
            ROUGE_BORDEAUX_SIMPLE to g("fruits rouges et noirs frais, cerise, légère note boisée",
                "fruits cuits, légères notes de sous-bois", "Souple et fruité, tanins légers, à boire jeune."),
            ROUGE_BOURGOGNE_GARDE to g("cerise, framboise, griotte, rose, épices douces",
                "sous-bois, champignon, gibier, cuir, truffe", "Élégant et soyeux, tanins fins, belle acidité, finale longue."),
            ROUGE_PINOT_LEGER to g("cerise, fraise, framboise, groseille, pivoine",
                "fruits rouges confits, légères notes de sous-bois", "Léger et gouleyant, peu tannique, fraîcheur désaltérante."),
            ROUGE_RHONE_NORD to g("mûre, cassis, violette, poivre noir, olive noire",
                "lard fumé, cuir, gibier, réglisse", "Dense et épicé, tanins serrés, fraîcheur en finale."),
            ROUGE_RHONE_SUD to g("fruits rouges mûrs, kirsch, garrigue (thym, laurier), épices",
                "pruneau, figue, cuir, réglisse, truffe", "Généreux et chaleureux, tanins enrobés, assez alcooleux."),
            ROUGE_SUD_OUEST to g("mûre, cassis, prune, réglisse, épices",
                "pruneau, cuir, tabac, truffe", "Puissant et tannique, jeune il peut être austère ; la garde l'assouplit."),
            ROUGE_LOIRE to g("framboise, cassis, poivron vert, violette, graphite",
                "sous-bois, tabac, cuir léger", "Frais et digeste, tanins fins, acidité vive."),
            ROUGE_LANGUEDOC to g("fruits noirs mûrs, garrigue, réglisse, poivre",
                "fruits confits, cuir, olive noire", "Solaire et charnu, tanins présents mais mûrs."),
            ROUGE_ITALIE_GARDE to g("cerise, rose, violette, goudron, herbes séchées",
                "cuir, truffe, thé, fruits secs", "Tanins marqués et acidité vive, structure de grande garde."),
            ROUGE_ESPAGNE to g("fraise, cerise, prune, vanille et noix de coco (fût américain)",
                "cuir, tabac, fruits secs, épices douces", "Rond, boisé, tanins patinés par l'élevage."),
            ROUGE_NOUVEAU_MONDE to g("fruits noirs très mûrs, confiture, vanille, moka",
                "fruits confits, cuir", "Ample et puissant, tanins ronds, peu d'acidité."),
            BLANC_BOURGOGNE to g("pomme, poire, agrumes, fleurs blanches, beurre, noisette",
                "miel, amande grillée, brioche, champignon", "Ample et gras, belle tension minérale, finale longue."),
            BLANC_MINERAL to g("citron, pamplemousse, pomme verte, fleurs blanches, pierre à fusil",
                "miel léger, fruits secs, notes pétrolées (riesling)", "Sec, vif et tendu, acidité marquée, salinité."),
            BLANC_BORDEAUX to g("agrumes, buis, fruits exotiques, fleurs blanches",
                "cire, miel, fruits secs", "Frais et rond à la fois, parfois boisé."),
            BLANC_RHONE to g("abricot, pêche blanche, fleurs (aubépine, violette pour le viognier), amande",
                "miel, cire, fruits secs", "Gras et ample, acidité douce, finale chaleureuse."),
            BLANC_ALSACE_SEC to g("citron, pomme, fleurs blanches, minéralité (riesling), fruits jaunes (pinot gris)",
                "notes pétrolées (riesling), miel, fumé", "Sec à légèrement tendre, acidité vive, très pur."),
            BLANC_AROMATIQUE to g("litchi, rose, raisin frais, épices douces, mangue",
                "fruits confits, miel", "Très parfumé, rond, souvent légèrement doux."),
            BLANC_MACERATION to g("écorce d'orange, abricot sec, épices, thé",
                "noix, miel, fruits secs", "Sec, avec une légère prise tannique et des amers."),
            BLANC_LOIRE_CHENIN to g("pomme, coing, poire, tilleul, miel d'acacia",
                "cire, miel, fruits secs, camomille", "Acidité tranchante enrobée de rondeur ; sec à demi-sec."),
            BLANC_SUD to g("agrumes, fruits blancs, fleurs, fenouil, herbes de Provence",
                "fruits secs, miel", "Frais et souple, rondeur solaire."),
            ROSE to g("fraise, framboise, pêche, agrumes, bonbon anglais",
                "—", "Sec, léger et désaltérant, à boire dans l'année ou les deux ans."),
            ROSE_GASTRO to g("fruits rouges mûrs, épices, garrigue",
                "fruits secs, épices", "Vineux et structuré, presque un petit rouge."),
            EFFERVESCENT to g("pomme, poire, agrumes, fleurs blanches, brioche",
                "noisette, pain grillé, miel, fruits secs", "Bulles fines, vif et crayeux ; plus vineux avec l'âge."),
            LIQUOREUX to g("abricot, pêche, agrumes confits, miel, fleurs",
                "fruits confits, safran, cire, écorce d'orange", "Doux et onctueux, équilibré par une belle acidité."),
            MUTE to g("fruits noirs confits, cerise à l'eau-de-vie, chocolat",
                "fruits secs, café, cacao, noix (rancio)", "Doux et puissant, chaleureux, longue finale."),
            MUTE_OXYDATIF to g("abricot sec, orange confite, noix, miel, figue sèche",
                "café, cacao, caramel, tabac, rancio", "Doux mais tenu par l'acidité, chaleureux, très longue finale."),
            MUTE_GRENAT to g("mûre, cerise noire, cassis, cacao",
                "pruneau, cerise à l'eau-de-vie, chocolat, épices", "Doux et charnu, tanins présents, fruit généreux."),
            MUSCAT_DOUX to g("raisin frais, citron, menthe, fleurs blanches, pêche",
                "orange confite, marmelade, miel, verveine", "Doux et très parfumé, frais en finale."),
            ROUGE_MEDITERRANEE to g("cerise noire, prune, figue, mûre confite, épices, herbes sèches",
                "pruneau, cuir, réglisse, tabac", "Charnu et chaleureux, tanins mûrs, fruit généreux."),
            VIN_SOUS_VOILE to g("amande, pomme verte, levure, pain frais, notes salines",
                "noix, noisette grillée, caramel, épices (amontillado, oloroso)", "Sec et salin, très vif ; l'oloroso est plus ample et chaleureux."),
        )
    }

    fun pour(style: Style): Gout? = parStyle[style]
}

val Style.gout: Gout? get() = Gouts.pour(this)

/** Robe attendue (l'œil), selon la couleur et l'âge du vin. */
fun robeAttendue(couleur: Couleur, evolue: Boolean, style: Style? = null): String = if (style == Styles.BLANC_MACERATION) "Doré soutenu à orangé, parfois trouble." else when (couleur) {
    Couleur.ROUGE -> if (evolue) "Rouge grenat, reflets tuilés à orangés sur le bord du verre." else "Rouge rubis à pourpre, brillant, reflets violacés."
    Couleur.BLANC -> if (evolue) "Jaune doré à vieil or, brillant." else "Jaune pâle, reflets verts, limpide."
    Couleur.ROSE -> "Rose pâle à saumoné, brillant."
    Couleur.EFFERVESCENT -> if (evolue) "Jaune doré, bulles fines et persistantes." else "Jaune pâle, reflets verts, bulles fines."
    Couleur.LIQUOREUX -> if (evolue) "Or ambré à cuivré." else "Jaune or, brillant."
}
