package fr.fredo.vin.core

/**
 * La Revue du vin de France n° 703 : blancs d'Alsace nés de plusieurs cépages, assemblés ou plantés ensemble (complantation).
 * Voir [DegustationsRvf]. L'appellation est celle de l'étiquette, même quand la vigne est en Grand cru sans que le vin le revendique.
 */
internal object DegustationsRvf703 {
    // domaine | cuvée | A (Alsace), V (Vin de France) ou le Grand cru | millésimes goûtés | cépages | style | accord | garde
    // Style : S sec, R quelques sucres, D demi-sec, M moelleux, O macération, vide si la revue ne le dit pas.
    // Un « + » devant le conseil de garde : vin qui vieillit mieux qu'un simple alsace. « année: conseil » : ce millésime seulement.
    const val DONNEES = """
Marcel Deiss||Altenberg de Bergheim|2019|Complantation de treize cépages|R||
Marcel Deiss|Burg|A|2023|Complantation de treize cépages|R||
Marcel Deiss|Rotenberg|A|2023|Riesling, Pinot gris, Pinot blanc, Pinot noir|D||+Le temps fondra encore ses sucres.
Domaine Maurice Schoech|Harmonie R|A|2023|Pinot gris, Riesling|||+Déjà délicieux, il saura vieillir.
Domaine Trapet|Ambre|A|2023|Pinot noir, Pinot gris, Pinot blanc|O||
Marcel Deiss|Langenberg|A|2023|Riesling, Pinot gris, Pinot blanc, Pinot noir, Muscat|||
Marcel Deiss|Schoffweg|A||Riesling, Pinot gris, Pinot blanc, Pinot noir|||+A besoin de temps.
Marc Kreydenweiss|Clos du Val d'Eléon|A|2018|Riesling, Pinot gris|||+2018: En pleine forme.
Vignoble du Rêveur|La Vie en Rose|A|2023|Gewurztraminer, Riesling|S||
Domaine Barmès Buecher|Filigrane|A|2023|Pinot blanc, Sylvaner|||
Charles Frey|Frankenstein|A|2022|Assemblage de quatre cépages|S||
Domaine Vincent Gross|Rhapsodie|A|2022|Sylvaner, Riesling, Muscat, Gewurztraminer|O||
Robert Roth|Tour du Hornstein|A|2022|Sylvaner, Pinot blanc|||
La Grange de l'Oncle Charles|Lumière d'Été|V|2024|Auxerrois, Pinot blanc, Pinot gris|||
Les Frères Engel|Terre de Gneiss|A|2024|Riesling, Pinot gris, Gewurztraminer|||
Mann - Vignoble des Trois Terres|Dualité Nuances de Pinots|A|2023|Auxerrois, Pinot gris|D||
Jean-Baptiste Adam|Le Grand K|Kaefferkopf|2022|Riesling, Gewurztraminer|M||2022: À attendre quelques années.
Domaine Barmès Buecher|Les 7 Grains|A|2024|Gewurztraminer, Auxerrois, Pinot blanc, Pinot gris, Riesling, Muscat|||
Émile Beyer|Liber|A|2021|Riesling, Gewurztraminer, Pinot gris, Pinot noir|||+2021: Déjà évolué, mais encore vigoureux.
Domaine Boehler|Molse|A|2023|Pinot gris, Sylvaner, Muscat, Auxerrois, Gewurztraminer, Riesling|||
Domaine Boehler|Thomen|A|2023|Sylvaner, Auxerrois|||
Domaine Léon Boesch|Edelzwicker Les Collines|A|2024|Riesling, Auxerrois, Gewurztraminer, Pinot gris, Muscat|||
Bott-Geyl|Points Cardinaux Grains de Pinots|A|2022|Auxerrois, Pinot blanc, Pinot gris, Pinot noir|||
Camille Braun|Buchrod|A|2021|Riesling, Muscat, Sylvaner, Gewurztraminer, Pinot gris, Pinot blanc, Pinot noir|||
Dirler-Cadé|Mémoire|A|2024|Sylvaner, Riesling, Pinot blanc, Auxerrois, Gewurztraminer|||
Domaine André Faller|Assemblage de Pinots Blanc Nature|A|2022|Auxerrois, Pinot gris, Pinot noir|||
Josmeyer|Fleur de Lotus|A|2024|Pinot blanc, Auxerrois, Gewurztraminer, Muscat, Sylvaner|S|Grandes cuisines d'Asie|
André Kientzler|À Bout de Soufre|A|2023|Sylvaner, Pinot gris, Auxerrois, Muscat|||
Julien Klein|Kentza Pinots|A|2023|Pinot blanc, Pinot gris, Auxerrois|||+2023: À attendre un peu, il devrait se détendre.
Domaine Mittnacht Frères|Umami|A|2024|Auxerrois, Riesling, Pinot gris, Gewurztraminer|||
Frédéric Mochel|Aestas|A|2023|Gewurztraminer, Pinot gris|M||
Domaine Gérard Neumeyer|Envol|A|2018|Riesling, Muscat, Pinot gris, Gewurztraminer|D||+
Domaine Ostertag|Pinot|A|2024|Pinot blanc, Pinot gris|||À boire jeune.
Mélanie Pfister|Paar|A|2024|Pinot blanc, Auxerrois|||+Capable de bien évoluer dans les prochaines années.
Éric Rominger|Les Jardins du Zin'|A|2024|Gewurztraminer, Riesling, Pinot gris, Sylvaner|||
Éric Rominger|Ozmose|A|2023|Gewurztraminer, Riesling, Pinot gris, Sylvaner|R||
Les Décadrés Pierre Bannwarth|On Passe à l'Orange ?|A|2024|Muscat, Gewurztraminer|O||
Niderwind|La Chambre|A|2023|Gewurztraminer, Riesling|S||
Mann - Vignoble des Trois Terres|Montagne des Pêches|A|2019|Gewurztraminer, Riesling|R||+
Vignoble du Rêveur|Pierres Sauvages|A|2024|Pinot blanc, Pinot gris, Pinot noir|||
Clos des Terres Brunes - Jean Ziegler|Le Blanc de Jean|A|2023|Sylvaner, Pinot blanc, Pinot gris|||+Déjà expressif, et fait pour la garde.
Émile Beyer|Mosaïque|A|2024|Riesling, Pinot gris, Sylvaner, Muscat|||+2024: A besoin de temps pour se détendre.
Binner||Kaefferkopf|2017|Gewurztraminer, Riesling, Muscat|||
Domaine Pierre-Henri Ginglinger|Ambre|A|2023|Auxerrois, Pinot gris|||
Marc Kreydenweiss|Stierkopf|A|2018|Pinot blanc, Riesling|||+2018: Encore très jeune, il peut très bien évoluer.
Domaine Christophe Lindenlaub|Le White Kiki|A|2024|Gewurztraminer, Riesling, Muscat|||
Domaine Loew|Pinot|A|2021|Pinot blanc, Auxerrois, Pinot gris|||2021: À boire sans tarder.
Robert Roth|Mont Saint-Georges|A|2022|Sylvaner, Pinot gris|||
Domaine Gilles Ruhlmann & Fils|Lerchenbuehl|A|2022|Pinot blanc, Riesling, Gewurztraminer, Sylvaner|||
François Schmitt|Bollenberg La Colline aux Cailloux|A|2023|Assemblage de sept cépages|||
Domaine Weinzaepfel|Cuvée Tout Schuss|A|2022|Pinot gris, Riesling|||
Domaine Weinzaepfel|Cuvée Lolo|A|2022|Sylvaner, Pinot gris, Gewurztraminer, Muscat|R|Apéritif, avec des bouchées relevées|
Ziegler-Mauler|Les Terres Blanches|A|2023|Auxerrois, Chasselas, Riesling, Pinot blanc, Pinot gris, Pinot noir|||
Les Décadrés Pierre Bannwarth|Le Fruit du Hasard|A|2024|Muscat, Riesling, Gewurztraminer|||
Mathilde et Florian Beck-Hartweg|Rittersberg|A|2021|Riesling, Pinot gris, Pinot noir, Auxerrois, Gewurztraminer|O||
Cave de Ribeauville|Clos du Zahnacker|A|2019||||+2019: Évolué, mais encore vigoureux.
Allimant-Laugner|Gentil|A|2024|Riesling, Muscat, Pinot gris|||+Capable de bien vieillir.
Domaine Brand & Fils|Chemin du Rimlen Macération|A|2023|Pinot gris, Gewurztraminer|O||+2023: Idéal vers 2028 ou 2029.
Domaine René Fleck|Cuvée Emma|A|2022|Riesling, Pinot gris, Gewurztraminer, Muscat|M||
Domaine Marcel Freyburger|La Trilogie|Kaefferkopf|2023|Gewurztraminer, Riesling, Pinot gris|M|Cuisine épicée|
Domaine Marcel Freyburger|Mosaïque|A|2024|Chasselas, Riesling, Pinot blanc, Gewurztraminer|||
Domaine Mittnacht Frères|Tandem Pinots Libres|A|2024|Pinot gris, Pinot noir|||+2024: Encore ferme, il mérite un peu de temps en cave.
Domaine Sick-Dreyer|La Grappe aux Oiseaux|A|2022|Pinot gris, Gewurztraminer|M||
Étienne Simonis|Chaud Lapin|A|2024|Muscat, Auxerrois, Gewurztraminer, Pinot gris, Riesling|R||
Étienne Simonis|Et Cetera|A|2023|Auxerrois, Pinot blanc, Pinot gris, Pinot noir|||
Sylvie Spielmann|Canon|A|2024|||Apéritif|À boire jeune.
Domaine Laurent Vogt|Les Perles Rares|A|2023|Riesling, Pinot gris, Gewurztraminer|||
Domaine François Weck|Cuvée de la Paix|A|2023|Riesling, Pinot gris, Gewurztraminer|M||
La Grange de l'Oncle Charles|Mille Lieux|V|2024|Complantation de treize cépages|||
Les Frères Engel|Blanc|A|2023|Riesling, Sylvaner, Chasselas, Pinot gris, Pinot blanc|||
Tack & Glou|Imagin'Air|A|2024|Muscat, Pinot noir, Riesling|S||
"""
}
