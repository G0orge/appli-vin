package fr.fredo.vin.core

/** La Revue du vin de France n° 706 : rieslings des Grands crus d'Alsace et Châteauneuf-du-Pape. Voir [DegustationsRvf]. */
internal object DegustationsRvf706 {
    // cru | domaine | cuvée | millésimes goûtés | garde (« année: conseil » ne vaut que pour ce millésime ; séparés par « ; »)
    const val RIESLINGS = """
Altenberg de Bergbieten|Domaine Loew||2024,2023|
Altenberg de Bergbieten|Frédéric Mochel||2022,2020|Déjà bon, mais rien ne presse.
Altenberg de Bergbieten|Frédéric Mochel|Cuvée Henriette|2024,2023|
Altenberg de Bergbieten|Cave du Roi Dagobert||2020|
Altenberg de Bergheim|Gustave Lorentz||2022|Apte à vieillir.
Altenberg de Bergheim|Cave de Ribeauvillé||2022|
Altenberg de Wolxheim|Cave du Roi Dagobert||2022|
Altenberg de Wolxheim|André Regin||2023|
Brand|Domaine Zind Humbrecht||2024|
Brand|Josmeyer||2022|
Brand|Domaine Kirrenbourg||2021|2021: À boire dès maintenant.
Brand|Trimbach||2022|2022: Mérite de la patience.
Brand|Armand Hurst||2022,2021|2022: De belles années devant lui.
Brand|Cave de Turckheim||2024|
Bruderthal|Domaine Boehler||2024,2023|2024: Encore jeune, il devrait vite trouver son équilibre.
Eichberg|Albert Mann||2020|
Eichberg|Émile Beyer||2024|
Eichberg|Paul Ginglinger||2024|2024: Déjà harmonieux.
Eichberg|Domaine Zinck||2022|Capable de bien évoluer.
Engelberg|Mélanie Pfister||2024|
Engelberg|Cave du Roi Dagobert||2023|
Florimont|Domaine de l'Envol||2023|
Frankstein|Julien Klein||2024|
Frankstein|Charles Frey||2023,2022,2021|2021: Commence à évoluer.
Frankstein|Domaine Achillée||2021|
Froehn|Jean Becker||2020|2020: Épanoui.
Furstentum|Domaine Weinbach||2024|
Furstentum|Albert Mann||2023|
Furstentum|Bott-Geyl||2023|2023: À attendre impérativement.
Furstentum|Domaine Maurice Schoech||2024|
Geisberg|André Kientzler||2022|2022: Très bon dès aujourd'hui.
Geisberg|Trimbach||2020,2019|Le temps lui donnera son harmonie.
Geisberg|Kuentz-Bas||2022|
Goldert|Domaine Zinck||2022|2022: Assez précoce.
Hengst|Josmeyer|Samain|2019|2019: Encore très jeune.
Hengst|Domaine Zind Humbrecht||2023|
Hengst|Domaine Barmès Buecher||2024|
Hengst|Josmeyer||2021|2021: Meilleur vers 2028 à 2030.
Hengst|Wunsch et Mann||2024|
Kaefferkopf|Meyer-Fonné||2023|
Kaefferkopf|Étienne Simonis||2024|
Kaefferkopf|Domaine Maurice Schoech||2024|
Kaefferkopf|Jean-Baptiste Adam||2022,2021|
Kaefferkopf|Domaine Jean-Marc Bernhard||2023,2022|
Kaefferkopf|Camille Braun||2021|2021: Déjà prêt.
Kaefferkopf|Domaine Marcel Freyburger||2025,2024|2025: Précoce.
Kastelberg|Marc Kreydenweiss||2022,2021|
Kastelberg|Rémy Gresser||2022,2021|
Kastelberg|Domaine Wach||2021|
Kastelberg|Boeckel||2024|2024: À attendre deux ou trois ans.
Kessler|Dirler-Cadé|HW|2024,2022|
Kessler|Dirler-Cadé||2022|
Kessler|Domaines Schlumberger||2019|Fait pour durer.; 2019: Austère, il s'ouvrira vers 2029 ou 2030.
Kirchberg de Barr|Vincent Stoeffler||2024|2024: À attendre un peu, le temps qu'il se mette en place.
Kirchberg de Ribeauvillé|André Kientzler||2023|Bâti pour vieillir.
Kirchberg de Ribeauvillé|Henri Fuchs||2023|
Kirchberg de Ribeauvillé|Jean Sipp||2021,2020|2021: Déjà prêt.
Kirchberg de Ribeauvillé|Cave de Ribeauvillé||2024|2024: Encore très jeune.
Kitterlé|Dirler-Cadé||2023|
Kitterlé|Domaines Schlumberger||2019|
Kitterlé|Domaines Schlumberger|Le Clos Saint-Léger|2019|2019: À attendre encore.
Mambourg|Julien Schaal||2025|2025: Précoce.
Mandelberg|Meyer-Fonné||2024|
Mandelberg|Bott-Geyl||2023|
Mandelberg|Jean Becker||2020|
Mandelberg|Trimbach||2022|2022: À attendre, il cherche encore son équilibre.
Moenchberg|Rémy Gresser||2022|
Moenchberg|Domaine Wach||2021|2021: Encore de la réserve.
Muenchberg|Domaine Ostertag||2023|
Muenchberg|Sohler Les Vigneronnes||2023|
Ollwiller|Robert Roth||2023|2023: De belles années devant lui.
Osterberg|Agapé||2023|
Osterberg|André Kientzler||2023|2023: À attendre quelques années.
Osterberg|Sipp Mack||2023,2022|
Osterberg|Cave de Ribeauvillé||2021|
Osterberg|Domaine Mittnacht Frères||2022,2021|
Pfersigberg|Émile Beyer||2024|
Pfersigberg|Paul Ginglinger|Ortel Vieilles Vignes|2024|
Pfersigberg|Mann - Vignoble des Trois Terres|Lieu-dit Sundel|2023|
Pfersigberg|Paul Ginglinger|Hertacker|2024,2022|
Pfersigberg|Mann - Vignoble des Trois Terres||2021,1999|2021: À boire d'ici 2028 à 2030.; 1999: Encore plein de vitalité.
Pfersigberg|Jean-Luc Freudenreich||2021|
Pfersigberg|Kuentz-Bas||2023|
Pfingstberg|Valentin Zusslin||2021|
Pfingstberg|François Schmitt|Paradis|2022,2021|
Pfingstberg|Camille Braun||2023|2023: Déjà délicieux.
Praelatenberg|Les Frères Engel||2024,2023,2022|
Rangen|Domaine Zind Humbrecht|Clos Saint Urbain|2024|
Rangen|Domaine Maurice Schoech||2022|2022: A de l'avenir.
Rangen|Domaine Schoffit|Clos Saint-Théobald|2024|
Rangen|Eugène Schnebelen & ses filles||2025,2024|
Rangen|Julien Schaal||2025|2025: Facile d'accès.
Rosacker|Agapé||2025,2024|
Rosacker|Terres d'Étoiles - Domaine Christophe Mittnacht||2023|2023: À boire maintenant comme dans vingt ans.
Rosacker|Jean-Luc Mader||2024|
Rosacker|Domaine Mittnacht Frères||2023,2022|
Rosacker|Sipp Mack||2022|
Rosacker|Julien Schaal||2025|2025: Précoce.
Saering|Domaines Schlumberger||2023|
Saering|Éric Rominger||2025,2012|
Schlossberg|Domaine Weinbach|Cuvée Sainte Catherine|2024|2024: Déjà très bon, quelques années l'approfondiront.
Schlossberg|Domaine Weinbach||2024|
Schlossberg|Laurent Barth||2024|
Schlossberg|Domaine Kirrenbourg|K|2021|
Schlossberg|Domaine Kirrenbourg||2021|
Schlossberg|Albert Mann||2024|
Schlossberg|Trimbach||2022|2022: A besoin de temps.
Schlossberg|Bott-Geyl||2023|2023: À laisser quelques années en cave.
Schoenenbourg|Bott-Geyl||2023|
Schoenenbourg|Agapé||2024|
Schoenenbourg|Meyer-Fonné||2024|
Schoenenbourg|Vincent Stoeffler||2023|Tiendra bien dans une cave fraîche.
Schoenenbourg|Julien Schaal||2025|2025: À boire tout de suite.
Schoenenbourg|Dopff au Moulin||2020|
Spiegel|Domaine Eugène Meyer||2023|
Steinert|Pierre Frick||2024,2022|
Steingrubler|Domaine Barmès Buecher||2024|
Vorbourg|René Muré|Clos Saint-Landelin|2023,2022,2019|2023: Encore austère.
Vorbourg|Pierre Frick||2024|
Wiebelsberg|Rémy Gresser||2022|2022: Déjà prêt.
Wiebelsberg|Boeckel||2023,2022|
Wiebelsberg|Marc Kreydenweiss||2022|
Wiebelsberg|Domaine Wach||2021|
Wineck-Schlossberg|Domaine Zind Humbrecht||2023|
Wineck-Schlossberg|Albert Mann||2023|2023: Déjà prêt.
Wineck-Schlossberg|Domaine Jean-Marc Bernhard||2024|
Wineck-Schlossberg|Meyer-Fonné||2024|
Wineck-Schlossberg|Domaine Vincent Spannagel||2024,2023|
Wineck-Schlossberg|Vignoble Klur||2023|
Zinnkoepflé|Agathe Bursin||2025|
Zinnkoepflé|Domaine Jean-Marie Haag||2025|
Zotzenberg|Armand Gilg||2024|
Zotzenberg|Fernand Seltz et Fils||2015|
"""

    // domaine | cuvée | cépages, quand la revue les donne | garde. Tous du millésime 2024.
    const val CHATEAUNEUF_ROUGES_2024 = """
Domaine Charvin|||
Clos des Papes|||
Clos du Jas|||Fait pour durer.
Domaine Font de Courtedune|||
Le Vieux Donjon|||Gagnera en nuances avec l'âge.
Domaine du Banneret|||
Domaine du Bienheureux|||
Domaine de Panisse|Le Mas||
Domaine Les Semelles de Vent||Mourvèdre|
Domaine Élodie Jaume|||
Clos Saint Antonin||Grenache|
Domaine du Bois de Saint Jean||Grenache|
Domaine La Cabotte|||
La Ferme du Mont|||
Le Jas des Papes|||
Clos du Mont-Olivet|Tradition||Déjà ouvert, et bâti pour durer.
Clos du Calvaire|Les Terres de la Crau||
Domaine l'Abbé Dîne|La Réserve des Cieux||
Domaine Santa Duc|Les Saintes Vierges||
Clos du Caillou|La Réserve||
Bosquet des Papes|Chante le Merle||
Chapelle Saint Théodoric|Le Grand Pin|Grenache|
Château de la Font du Loup|Le Puy Rolland|Grenache|
Domaine Féraud & Fils|Raisins Bleus||
Domaine Olivier Hillaire|Les Terrasses|Grenache|
Domaine de la Janasse|Vieilles Vignes||
Domaine de Marcoux|||
Domaine Santa Duc|La Crau Ouest||Encore ferme : le temps devrait le bonifier.
Clos du Caillou|Les Quartz||
André Brunel|Les Cailloux||A de quoi vieillir longtemps.
Chapelle Saint Théodoric|La Guigasse|Grenache|
Domaine Duseigneur|Catarina|Grenache|
Chapelle Saint Théodoric|Les Sablons|Grenache|
Château de la Font du Loup|Legend|Mourvèdre, Grenache|
Château Sixtine|||
Domaine Juliette Avril|Cuvée Maxence|Grenache|
Domaine Féraud & Fils|Tradition||
Domaine Giraud|Tradition||
Domaine l'Abbé Dîne|La Centenaire||Vin de garde, déjà agréable.
Domaine Santa Duc|Habemus Papam||Déjà ouvert.
Domaine Tourbillon|Vieilles Vignes||
Famille Isabel Ferrando|Saint-Préfert||
La Bastide Saint Dominique|Secrets de Pignan||
Clos du Caillou|Les Safres||
Bosquet des Papes|Tradition||
Château de la Font du Loup|||
Château La Nerthe|Les Clavelles|Grenache|
Château Mont-Redon|||
Clos du Calvaire|Tradition||
Clos Saint Michel|Cuvée Réservée||
Domaine de Beaurenard|Tradition||
Domaine Durieu|Lieu-dit Bois Lauzon|Grenache, Syrah|
Domaine Olivier Hillaire|Tradition|Grenache, Syrah|
Domaine de la Janasse|Chaupin||Sa finesse viendra avec le temps.
Famille Isabel Ferrando|Saint-Préfert Colombis||Encore fermé : il faudra être patient.
La Bastide Saint Dominique|Les Hespérides||
Château Simian|Les Clefs du Caladas||
Domaine Bois de Boursan|Tradition||
Château Simian|La Beauclaire||
André Brunel|Cuvée Réservée||
Baron de Montfaucon|Cuvée Bimard||
Château La Nerthe|Tradition||
Clos de l'Oratoire des Papes|||
Clos Saint Michel|||
Domaine Juliette Avril|Tradition||
Domaine Durieu|Lucile Avril||
Domaine Giraud|Prémices|Grenache|Déjà très accessible.
Domaine de la Janasse|Tradition||
Domaine du Père Caboche|||
La Bastide Saint Dominique|Tradition||
Roger Sabon|Les Olivets||
Château Simian|Le Traversier||
Château Beauchene|Grande Réserve||
Château de Manissy|Terres Blanches||
Cuvée du Vatican|||Déjà très agréable.
Domaine de Saint Siffrein|||
Domaine de la Charbonnière|||
Domaine des Sénéchaux|||
Famille Isabel Ferrando|Saint-Préfert Philia||Se boit volontiers dès sa jeunesse.
M. Chapoutier|Croix de Bois||
Château de Manissy|Trinité||
Château de Vaudieu|Tradition||Ses tanins demandent du temps.
Château Gigognan|Clos du Roi||Déjà accessible.
Domaine Clef de Saint Thomas|Pierre Troupel||
"""

    // Même présentation. Millésime 2025.
    const val CHATEAUNEUF_BLANCS_2025 = """
Clos des Papes|||
Domaine Riché Baban|||
Le Vieux Donjon|||
Château Sixtine|||
Clos du Mont-Olivet|||
Domaine Charvin|||
Domaine Féraud & Fils|||
Famille Isabel Ferrando|||
André Brunel|Les Cailloux||À boire tout jeune, ou à garder jusqu'à vingt ans.
Domaine Élodie Jaume|Cabrières||
Domaine l'Abbé Dîne|||
Château Simian|Le Traversier||
Domaine Bois de Boursan|||
Roger Sabon|Renaissance||
Château de la Font du Loup|||
Château Mont-Redon|||
Domaine du Banneret|||
Domaine Santa Duc|Habemus Papam||
Mas de Boislauzon|||
Domaine de Beaurenard|||
Berthet-Rayne|||
Domaine de la Janasse|||
Domaine André Mathieu|||
La Bastide Saint Dominique|||
Château Maucoil|||
Clos de l'Oratoire des Papes|||
Domaine Juliette Avril|||
Domaine Moulin Tacussel|||
Clos Saint Michel|||
"""

    // Même présentation. Millésime 2024.
    const val CHATEAUNEUF_BLANCS_2024 = """
Domaine de Beaurenard|Boisrenard||
Clos du Calvaire|Les Terres de la Crau||
Domaine Giraud|Les Gallimardes||
Domaine de Marcoux|||
Pegau|||
Famille Isabel Ferrando|Cuvée Spéciale Vieilles Clairettes||
Domaine La Manarine|||
Pegau|Cuvée A Tempo||
Domaine de la Janasse|Prestige||A tout pour bien vieillir.
Domaine La Barroche|||
La Bastide Saint Dominique|Chapelle|Clairette|
Château de Vaudieu|Les Clairettes de Gabriel|Clairette|À laisser vieillir un peu.
La Durbane||Roussanne|
La Durbane|La Bertaude||
Domaine du Grand Tinel|||
"""
}
