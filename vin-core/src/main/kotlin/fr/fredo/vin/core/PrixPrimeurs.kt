package fr.fredo.vin.core

/**
 * Prix de sortie en primeur (TTC, pour le consommateur) publiés par La Revue du vin de France n° 703 (septembre 2026), par millésime.
 * C'est le prix d'achat en primeur, avant la livraison : pas la valeur actuelle de la bouteille.
 */
object PrixPrimeurs {
    const val SOURCE = DegustationsRvf.N703
    private const val PREMIER = 2018

    // château | cuvée | couleur | appellation | prix en euros de 2018 à 2025 ; vide : illisible sur la page (ou vin non sorti : Petit-Village 2024)
    private const val DONNEES = """
Château Angélus||R|Saint-Émilion Grand Cru|354|319|372|369|492|363,60|252|277,20
Château d'Armailhac||R|Pauillac|49|40,80|46|46|55,90|45,85|39|42,36
Château Ausone||R|Saint-Émilion Grand Cru|792|612|780|700|850|606|438|504
Château Beychevelle||R|Saint-Julien|84|74|81|83|95,40|84|81,60|87,36
Château Boyd-Cantenac||R|Margaux|44,40|41,20|43|43|45,50|43|41,20|41,20
Château Canon||R|Saint-Émilion Grand Cru|117,60|118,80|134|126|200|126|100,80|100,80
Château Carbonnieux||B|Pessac-Léognan|30,20|30,20|30|34|36|33,60|33,60|35,20
Château Carbonnieux||R|Pessac-Léognan|35,30|30,20|30|30|36|31,20|28,55|30,20
Château Angélus|Carillon d'Angélus|R|Saint-Émilion Grand Cru|96|90|92|109|126|92,40|75,60|80,40
Château Les Carmes Haut-Brion||R|Pessac-Léognan|97|168|109|111|195|106,80|84,50|100
Château Cheval Blanc||R|Saint-Émilion Grand Cru|739|504|540|558|660|540|390|468
Château Clerc Milon||R|Pauillac|85|68,40|80|80|91,80|74,65|64,45|71,16
Château Clinet||R|Pomerol|89,90|73|104|92,40|114,30|81|63|63
Château Léoville Las Cases|Clos du Marquis|R|Saint-Julien|53,75|45|52|59|85,20|53|44,05|47,40
Clos Fourtet||R|Saint-Émilion Grand Cru|114|92,40|109|109|132|97,80|72,25|77,28
Château La Conseillante||R|Pomerol|226|210|225|218|310,80|210|168|193,10
Château Cos d'Estournel||R|Saint-Estèphe|201|153|210|202|260,45|159,60|118,80|117,60
Château Cos Labory||R|Saint-Estèphe|37|27,60|29|29|37,80|37,80|33|30,24
Domaine de Chevalier||B|Pessac-Léognan|97,40||92|101|114|105,85|99,10|98,50
Domaine de Chevalier||R|Pessac-Léognan|74||65|66|79,50|63,85|44,95|49,76
Château La Dominique||R|Saint-Émilion Grand Cru|56||51|61|50,80|49,20|39,90|39,90
Château Ducru-Beaucaillou||R|Saint-Julien|195|160|160|224|260,40|172,80|126|126
Château Duhart-Milon||R|Pauillac|78||79|78|86,40|79,20|63,85|67,20
Château L'Évangile||R|Pomerol|258||258|259|345,60|216|134|134
Château Ferrière||R|Margaux|43,70||39|39|46,20|37,20|33|36
Château Figeac||R|Saint-Émilion Grand Cru|243||218|227|352,80|210|134,40|159,60
Château La Fleur de Gay||R|Pomerol|102,50||89|83|90,70|83,40|69,90|87
Château La Gaffelière||R|Saint-Émilion Grand Cru|70,55|56|67|67|79,25|62,40|49,80|54
Château Gazin||R|Pomerol|87,30|71|78|77|92,40|67,20|55,80|61,20
Château Gloria||R|Saint-Julien|40|34|41|37|43,70|31,90|28,55|31,20
Château Grand-Puy Ducasse||R|Pauillac|37|37,20|33|34|42,60|32,75|32,15|35,40
Château Grand-Puy-Lacoste||R|Pauillac|76,80|73,20|70|71|82,30|64,20|50,40|52,80
Château Haut-Batailley||R|Pauillac|62|48|54|55|60,50|50,40|45,36|48,72
Château Haut-Brion||R|Pessac-Léognan|576|396|605|588|722,40|438|336|386,40
Château Haut-Marbuzet||R|Saint-Estèphe|40|35,90|38|40|43,70|38,65|33,60|37,20
Château d'Issan||R|Margaux|48|49|59|59|70,80|52,10|43,70|48,72
Château Lafaurie-Peyraguey||L|Sauternes|48|48|48|40|82,80|82,80|82,80|82,80
Château Lafite Rothschild||R|Pauillac|678|570|684|678|834|570|403,20|470,40
Château Larrivet Haut-Brion||B|Pessac-Léognan|32,40|31,10|35|40|46,80|46,80|42|45
Château Larrivet Haut-Brion||R|Pessac-Léognan|35,30|32,80|33|37|36|34,20|30,25|32,40
Château Lascombes||R|Margaux|75,60|64|69|69|87,35|68,90|58,80|62,40
Château Léoville Barton||R|Saint-Julien|86,50|72|84|79|91|78,10|68,40|73,92
Château Léoville Las Cases||R|Saint-Julien|298,80|193|277|235|396|194|135,50|152,40
Château Lynch-Bages||R|Pauillac|126|91|126|126|147,80|100,80|84|92,40
Château Malartic-Lagravière||B|Pessac-Léognan|53,75|47|50|55|64|53,75|53,75|57,60
Château Malartic-Lagravière||R|Pessac-Léognan|49|37|40|40|47|36,50|36,10|38,70
Château Margaux||R|Margaux|594|470|605|594|729|504|386,40|470,40
Château Meyney||R|Saint-Estèphe|28,50|25|25|27|32,40|26|24,75|26,88
Château Montrose||R|Saint-Estèphe|176|134|180|160|201|168|117,60|142,80
Château Mouton Rothschild||R|Pauillac|576|398|605|594|732|458,40|357,60|423,60
Château Nénin||R|Pomerol|67,20|59|69|67|76,80|67|55,80|58,80
Château Ormes de Pez||R|Saint-Estèphe|29,40|23|26|26|29,40|23,50|22,70|23,52
Château Cos d'Estournel|Pagodes de Cos|R|Saint-Estèphe|48,70|42|44|43|53,75|43,70|37,20|37,20
Château Pape Clément||B|Pessac-Léognan|138,60|124,30|124|134|137|126|126|126
Château Pape Clément||R|Pessac-Léognan|93|80,60|87|86|87,30|81,60|73,35|73,35
Château Pavie||R|Saint-Émilion Grand Cru|394|348|335|328|420|327,60|193,20|216
Château Pavie Macquin||R|Saint-Émilion Grand Cru|73,90|66|81|81|94|67,20|50,40|57,60
Château Margaux|Pavillon Rouge|R|Margaux|201|168|210|193|210|168|126|134,40
Château Mouton Rothschild|Petit Mouton|R|Pauillac|237|195,60|252|237|254,45|186|153|169,20
Château Petit-Village||R|Pomerol|72,50|64|126|121|129,30|117,60||100,80
Château Pichon Baron||R|Pauillac|159|133|160|155|188|144,50|114,25|126
Château Pichon Longueville Comtesse de Lalande||R|Pauillac|187|148|187|187|240|156|126|138
Château Pontet-Canet||R|Pauillac|117,50|81,60|104|104|126|92,40|84|86,40
Château Potensac||R|Médoc|25|20,90|23|23|28,20|21,20|20,30|21,12
Château Rauzan-Ségla||R|Margaux|100,80|76|92|84|117,60|84|67,20|67,20
Château Saint-Pierre||R|Saint-Julien|59|47|59|47|63,80|45,35|39,90|43,20
Château Siran||R|Margaux|28,50|26|28|28|32,80|29,05|26,40|29,04
Château Smith Haut Lafitte||R|Pessac-Léognan|110|91|134|128|159,60|127,70|87,35|92,40
Château Smith Haut Lafitte||B|Pessac-Léognan|116|106|134|148|168|151,20|151,20|159,60
Château Sociando-Mallet||R|Haut-Médoc|33,60|29|32|31|38,60|30,25|26,05|28,72
Château Suduiraut||L|Sauternes|55,40|41|59|84|67,20|60,50|55,45|57,12
Château La Tour Carnet||R|Haut-Médoc|29,25|28,20|31|31|31,10|28,80|26|25,40
Château Troplong Mondot||R|Saint-Émilion Grand Cru|104|84|100|101|142,80|129,60|100,80|100,80
"""

    internal class Ligne(val cru: GrandsBordeaux.Cru, val prix: List<String>)

    internal val lignes: List<Ligne> by lazy {
        DONNEES.trim().lines().map { l ->
            val c = l.split('|')
            require(c.size == 12) { l }
            Ligne(GrandsBordeaux.Cru(c[0], c[1], when (c[2]) { "B" -> Couleur.BLANC; "L" -> Couleur.LIQUOREUX; else -> Couleur.ROUGE }, c[3]), c.drop(4))
        }
    }

    /** « 82,80 » pour ce château, cette cuvée et ce millésime ; null si la revue ne le donne pas. */
    fun prix(b: BouteilleCave): String? {
        val rang = (b.millesime ?: return null) - PREMIER
        val cru = GrandsBordeaux.trouver(lignes.map { it.cru }, b) ?: return null
        return lignes.first { it.cru == cru }.prix.getOrNull(rang)?.ifEmpty { null }
    }

    /** Ligne prête à afficher sur la fiche. */
    fun phrase(b: BouteilleCave): String? = prix(b)?.let {
        "Prix de sortie en primeur du ${b.millesime} : $it € TTC la bouteille, d'après $SOURCE. Ce n'est pas sa valeur actuelle."
    }
}
