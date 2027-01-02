package fr.fredo.vin.core

/** La Revue du vin de France n° 704 (p. 86 à 95) : la Côte chalonnaise. Voir [DegustationsRvf]. */
internal object DegustationsRvf704 {
    // Appellation seule sur sa ligne, puis ses vins : couleur | domaine | cuvée | millésime goûté | garde (pour ce millésime ; « + » : bien plus longue que celle de l'appellation)
    // « Champ la Dame » : la revue écrit « ce blanc », mais sa note est imprimée en rouge et le domaine le vend en rouge.
    const val DONNEES = """
Bouzeron
B|Domaine de Villaine||2024|+Une grande bouteille vers 2036.
B|La Grange aux Sources|Les Cordères|2025|
B|Domaine Paul et Marie Jacqueson|Les Cordères|2024|
B|Maison François de Nicolaÿ||2023|
Givry
R|Domaine François Lumpp|Clos Jus|2024|
R|Domaine François Lumpp|À Vigne|2024|
R|Domaine François Lumpp|Petit Marole|2024|
R|Domaine du Cellier aux Moines|Clos Pascal|2023|Encore très jeune, bâti pour la garde.
R|Domaine du Cellier aux Moines|Clos du Cellier aux Moines Les Dessus|2023|
R|Domaine François Lumpp|Crausot|2024|
R|Domaine François Lumpp|Clos du Cras Long|2024|Le plus structuré des rouges du domaine.
R|Domaine du Cellier aux Moines|Clos du Cellier aux Moines|2023|Le bois est encore présent, mais s'intégrera.
R|Domaine Desvignes|Ozymandias|2024|
R|Domaine Desvignes|Clos du Vernoy|2024|Saura vieillir avec grâce.
R|Domaine François Lumpp|Teppes des Chenèves|2024|
B|Domaine François Lumpp|Crausot|2024|
B|Domaine François Lumpp|Teppes des Chenèves|2024|
R|Domaine René Bourgeon||2023|
R|Domaine Desvignes|La Grande Berge|2024|
R|Domaine Desvignes|Clos Charlé|2024|Tanins encore serrés ; devrait bien évoluer.
B|Domaine François Lumpp|Clos des Vignes Rondes|2024|
R|Domaine Ragot|Clos Jus|2024|Joli potentiel d'évolution.
B|Domaine Ragot|Crausot|2024|
B|Domaine Ragot|Pur T|2024|Élevé en jarres.
R|Domaine Ragot|Teppe des Chenèves|2024|
R|Domaine Ragot|La Grande Berge|2024|
R|Domaine Ragot|Les Grands Prétans|2024|A besoin de temps pour s'harmoniser.
B|Domaine Desvignes|En Chenèves|2024|
B|Domaine Desvignes|Les Grandes Vignes|2024|Laissez-le prendre un peu d'âge.
B|Domaine Ragot|Teppe des Chenèves|2024|
R|Domaine Desvignes|Champ la Dame|2024|
Rully
B|Domaine Vincent Dureuil-Janthial|Le Meix Cadot Vieilles Vignes|2024|Tarde un peu à se livrer.
B|Domaine Vincent Dureuil-Janthial|Grésigny Vieilles Vignes|2024|
B|Domaine de Villaine|Les Cloux|2023|Armé pour la garde.
B|Domaine Vincent Dureuil-Janthial|Les Margotés|2024|
B|Domaine Paul et Marie Jacqueson|Grésigny|2024|
R|Domaine Paul et Marie Jacqueson|Les Cloux|2024|
R|Domaine de Villaine|Les Cloux|2023|Magnifique potentiel d'évolution.
B|Domaine de Villaine|Les Margotés|2023|
B|Domaine Vincent Dureuil-Janthial|Le Meix Cadot|2024|
B|Domaine Vincent Dureuil-Janthial|Maizières|2024|
B|Domaine Vincent Dureuil-Janthial|Vauvry|2024|Le bois, encore un peu présent, s'intégrera.
B|Domaine Vincent Dureuil-Janthial||2024|
B|Domaine Vincent Dureuil-Janthial|Chapitre|2024|
B|Domaine Emmanuel Giboulot|La Pucelle|2023|
R|Domaine Paul et Marie Jacqueson|Préaux|2024|Superbe vers 2029 ou 2030.
R|Domaine Paul et Marie Jacqueson|Clos de la Renarde|2023|Le bois est encore présent.
B|Domaine Paul et Marie Jacqueson|La Pucelle|2024|Devrait évoluer à merveille.
B|Domaine de la Folie|Clos du Chaigne|2024|
B|Domaine de la Folie|Clos Saint-Jacques|2024|
B|Domaine David Lefort|Calliopé|2024|Déjà bien en place.
R|Domaine Ninot|Marissou|2024|
B|Domaine Saint-Jacques|Marissou|2024|Encore un peu serré.
B|Domaine de Villaine|Les Saint-Jacques|2024|Doit encore digérer son bois.
B|Domaine de Villaine|Rabourcé|2023|
B|Domaine Belleville|La Pucelle|2024|
R|Domaine Vincent Dureuil-Janthial||2024|
B|Domaine Paul et Marie Jacqueson|Les Margotés|2024|
B|Domaine Paul et Marie Jacqueson||2024|
B|Domaine de la Folie|Clos de la Folie|2024|Élevé sans bois.
R|Domaine de la Folie|Cuvée Marey du Clos de Bellecroix|2024|Le bois est encore présent.
B|Domaine Ninot|Grésigny|2024|
R|Domaine Ninot|Le Meix Guillaume|2024|
B|Domaine Ninot|Chaponnière|2024|
B|Domaine Jean-Baptiste Ponsot|Raclot|2024|A encore besoin de s'harmoniser.
B|Domaine Saint-Jacques||2024|Accessible.
B|Antoine Lepetit de la Bigne|Fromange|2024|Fermenté et élevé surtout en amphores.
B|Maison François de Nicolaÿ|Les Maizières|2023|
B|Domaine Belleville|La Crée|2024|
R|Domaine de la Folie|Clos de Bellecroix|2024|Précoce, déjà bien en place.
R|Domaine Ninot|Chaponnière|2024|S'épanouira vers 2028 ou 2029.
B|Chanson Père & Fils||2024|
R|Chanson Père & Fils||2024|
B|Domaine Ninot|La Barre|2024|
R|Domaine Jean-Baptiste Ponsot|Molesme|2024|
B|Domaine Jean-Baptiste Ponsot|En Bas de Vauvry|2024|
B|Domaine Jean-Baptiste Ponsot|Molesme|2024|
R|Domaine Saint-Jacques|La Fosse|2024|Le bois domine encore un peu.
R|Domaine Belleville|Chaponnière|2024|
B|Domaine Jean-Baptiste Ponsot|Montpalais|2024|Encore sur la réserve.
B|Joseph Drouhin||2024|
B|Domaine Mia|Les Plantenays|2022|À boire sans attendre : commence à sécher.
Mercurey
R|Domaine Lorenzon|Carline Clos des Champs Martin|2023|
B|Domaine Lorenzon|Champs Martin|2023|
R|Domaine Lorenzon|Champs Martin|2023|
R|Domaine Jeannin-Naltet|Clos des Grands Voyens|2024|
B|Domaine David Lefort|Clos l'Évêque|2024|
R|Domaine David Lefort|Champs Martin|2024|Tanins encore accrocheurs ; promis à une belle évolution.
R|Domaine David Lefort|Clos l'Évêque|2024|
R|Domaine David Lefort|Clos l'Évêque Castille|2024|
B|Domaine Lorenzon|Clos des Barraults|2023|Encore austère, fait pour la garde.
R|Domaine Raquillet|Les Vasées|2024|
R|Domaine Belleville|Clos l'Évêque|2024|
R|Domaine Paul et Marie Jacqueson|Les Naugues|2024|Bon potentiel d'évolution.
R|Domaine Paul et Marie Jacqueson|Les Velley|2024|Apte à bien vieillir.
R|Domaine Jeannin-Naltet|Clos l'Évêque|2024|À attendre jusque vers 2029 ou 2030.
R|Domaine Jeannin-Naltet|Les Naugues|2024|
R|Domaine Levert-Barault|Champs Martin|2023|
R|Domaine Levert-Barault|Clos des Barraults|2023|Plaisant dès maintenant.
R|Domaine Levert-Barault|Clos des Montaigus|2023|
B|Domaine Lorenzon|Les Croichots|2023|
R|Domaine Mia|Les Vasées|2022|Demande du temps pour s'harmoniser.
R|Domaine Ninot|Les Saumonts|2024|Précoce.
R|Domaine Raquillet|Les Naugues|2024|S'ouvre à l'air : à carafer.
R|Domaine Theulot Juillot|La Cailloute|2024|Devrait très bien évoluer.
R|La Grange aux Sources|Clos des Montaigus|2025|
R|Domaine Belleville|Les Perrières|2024|Déjà bien accessible.
R|Domaine Jeannin-Naltet|Vieilles Vignes|2024|
R|Domaine Levert-Barault|La Vasée|2023|
R|Domaine Levert-Barault|La Chassière|2023|
R|Domaine Ninot|Les Velleys|2024|Encore marqué par le bois, mérite de vieillir.
R|Domaine Raquillet|Clos Paradis|2024|
B|Domaine Raquillet|Les Veleys|2024|Armé pour vieillir.
R|Domaine Theulot Juillot|Les Croichots|2024|
B|Domaine Theulot Juillot|Champs Martins|2024|
R|Domaine Tupinier-Bautista|Clos du Roy|2024|Le bois, encore présent, s'intégrera.
B|Domaine Tupinier-Bautista|Les Vellées|2024|
B|La Grange aux Sources|Les Saumonts|2025|Encore sur la retenue.
B|Domaine Jeannin-Naltet||2024|
B|Domaine Mia|Les Caudroyes|2023|
R|Domaine Mia|Clos La Marche|2022|
B|Domaine Raquillet|Vieilles Vignes|2024|
R|Domaine Raquillet|Les Combins|2024|
R|Domaine Raquillet|Vigne des Chazeaux|2024|
B|Domaine Theulot Juillot|Les Chenaults|2024|
R|Domaine Theulot Juillot|Vieilles Vignes|2024|Assez précoce.
B|La Grange aux Sources|Le Roc|2025|
R|La Grange aux Sources|Les Chavances|2025|Prometteur ; goûté avant la mise en bouteille.
B|Chanson Père & Fils|Clos l'Évêque|2024|
B|Domaine Belleville|Les Villeranges|2024|
B|Domaine Tupinier-Bautista|En Sazenay|2024|
R|Chanson Père & Fils||2024|
R|Domaine Mia|Les Caudroyes|2022|
R|Domaine Ninot|Les Crêts|2024|
Montagny
B|Domaine Lorenzon|Les Truffières|2023|
B|Domaine Lorenzon|Le Mont Laurent|2023|
B|Aline Beauné|Chazelle|2024|
B|Aline Beauné|Reconnaissance|2024|Élevé en foudres.
B|Aline Beauné|Le Cloux|2024|
B|Aline Beauné||2024|
B|Domaine Berthenet|Mont-Cuchot|2024|Encore sur la réserve.
B|Domaine du Cellier aux Moines|Les Charmelottes|2023|
B|Domaine Berthenet|Saint-Morille|2024|
B|Domaine Berthenet|Les Macles|2024|
B|Domaine du Cellier aux Moines|Les Combes|2023|
B|Domaine Stéphane Aladame|Les Burnins|2024|Encore sur la réserve.
B|Domaine Berthenet|Les Coères|2024|
B|Domaine Berthenet|Les Platières|2024|
B|Domaine Stéphane Aladame|Les Coères|2024|
B|Domaine Stéphane Aladame|Les Maroques|2024|
B|Domaine Berthenet|Tête de Cuvée|2024|
B|Domaine Berthenet|Les Bonnevaux|2023|
B|Domaine Stéphane Aladame|Les Vignes Derrière|2024|
Bourgogne Côte Chalonnaise
B|Domaine de Villaine|Les Clous Aimé|2024|
R|Domaine de Villaine|La Digoine|2024|
R|Domaine Jeannin-Naltet||2024|Encore réservé, devrait bien évoluer.
R|La Grange aux Sources|Fordeveau|2024|Encore un peu serré, devrait bien évoluer.
B|Domaine Theulot Juillot||2024|
Bourgogne
B|Domaine Vincent Dureuil-Janthial||2024|
B|Aline Beauné||2024|
R|Domaine David Lefort||2023|Encore très jeune.
R|Domaine Mia|Sans Sulfites Ajoutés|2023|Vite accessible.
R|Domaine François Lumpp|La Paulée|2024|
R|Domaine Ragot|Bois Zéro|2024|Facile d'accès.
R|La Grange aux Sources||2024|
B|Domaine Stéphane Aladame|Léonie et Solange|2024|
Bourgogne Aligoté
B|Aline Beauné||2024|
B|Domaine du Cellier aux Moines|Sous les Roches|2023|
B|Domaine Berthenet|Vieilles Vignes|2024|Déjà accessible.
B|Domaine de la Folie||2024|
B|Domaine Jeannin-Naltet||2024|
B|Domaine Ninot||2024|Encore un peu ferme.
B|Domaine Saint-Jacques||2024|Encore un peu strict.
B|La Grange aux Sources|Vigne des Champs|2025|
"""
}
