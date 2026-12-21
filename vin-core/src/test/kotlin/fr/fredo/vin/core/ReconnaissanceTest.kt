package fr.fredo.vin.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReconnaissanceTest {
    private val annee = 2026

    @Test
    fun `les identifiants de la base sont uniques`() {
        val doublons = BaseAppellations.toutes.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue(doublons.isEmpty(), "Doublons : $doublons")
    }

    @Test
    fun `les fenetres de garde sont coherentes`() {
        BaseAppellations.toutes.forEach {
            assertTrue(it.debut <= it.apogeeDebut && it.apogeeDebut <= it.apogeeFin && it.apogeeFin <= it.fin, it.libelle)
        }
    }

    @Test
    fun `etiquette de Pauillac avec mention Grand vin de Bordeaux`() {
        val id = Reconnaissance.identifier(
            listOf("GRAND VIN DE BORDEAUX", "CHÂTEAU LYNCH-BAGES", "2016", "PAUILLAC", "APPELLATION PAUILLAC CONTRÔLÉE",
                "Mis en bouteille au château"),
            annee,
        )
        assertEquals("Pauillac", id.appellation?.nom)
        assertEquals(2016, id.millesime)
        assertEquals("Château Lynch-Bages", id.producteur)
    }

    @Test
    fun `saint emilion grand cru abrege et couleur par defaut`() {
        val id = Reconnaissance.identifier(listOf("Château Figeac", "ST-ÉMILION GRAND CRU", "Millésime 2019"), annee)
        assertEquals("Saint-Émilion Grand Cru", id.appellation?.nom)
        assertEquals(2019, id.millesime)
    }

    @Test
    fun `couleur lue sur l etiquette`() {
        val id = Reconnaissance.identifier(listOf("Domaine Gramenon", "Côtes du Rhône", "blanc", "2023"), annee)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
        val rouge = Reconnaissance.identifier(listOf("Domaine X", "Côtes du Rhône", "2023"), annee)
        assertEquals(Couleur.ROUGE, rouge.appellation?.couleur)
    }

    @Test
    fun `la date de fondation n est pas le millesime`() {
        assertEquals(2020, Reconnaissance.trouverMillesime(listOf("Maison fondée en 1998", "2020"), annee))
        assertNull(Reconnaissance.trouverMillesime(listOf("Depuis 1985", "Brut"), annee))
    }

    @Test
    fun `l annee de mise en bouteille n est pas le millesime`() {
        fun millesime(vararg lignes: String) = Reconnaissance.trouverMillesime(lignes.toList(), 2026)
        assertEquals(2021, millesime("Mis en bouteille en 2023", "Fleurie", "2021"))
        assertEquals(2018, millesime("Pauillac", "Mis en bouteille en juin 2021", "2018"))
        assertEquals(2018, millesime("2018", "Mise en bouteille au domaine le 12 mars 2020"))
        assertEquals(2018, millesime("2018", "Mis en bouteille au château en", "juin 2021"))
        assertEquals(2015, millesime("Champagne 2015", "Dégorgé en octobre 2022"))
        assertEquals(2015, millesime("Champagne 2015", "Dégorgement : 10/2022"))
        // Lecture réelle d'une étiquette par le téléphone : mots coupés, lignes en double.
        assertEquals(2018, millesime("2018", "PAUILLAC", "Château Lynch-Bages", "Mis en bouteille au chậteau en juin 2021",
            "Mis en boutei lle au chậteau en juin 2021"))
        assertEquals(2018, millesime("2018", "Mis en bou teille au châ teau en jui n 2021"))
        // Seule l'année de mise est lue : mieux vaut rien qu'un faux millésime.
        assertNull(millesime("Mis en bouteille en 2023", "Fleurie"))
    }

    @Test
    fun `un millesime ecrit pres de la mention de mise est garde`() {
        fun millesime(vararg lignes: String) = Reconnaissance.trouverMillesime(lignes.toList(), 2026)
        assertEquals(2018, millesime("Mis en bouteille au château 2018"))
        assertEquals(2018, millesime("Mis en bouteille au château", "2018"))
        assertEquals(2018, millesime("Mis en bouteille", "2018"))
        assertEquals(2018, millesime("Grand vin 2018 mis en bouteille au domaine"))
    }

    @Test
    fun `champagne avec millesime devient millesime`() {
        val id = Reconnaissance.identifier(listOf("CHAMPAGNE", "Pol Roger", "Brut", "2015"), annee)
        assertEquals("Champagne millésimé", id.appellation?.nom)
    }

    @Test
    fun `l appellation la plus precise gagne`() {
        val id = Reconnaissance.identifier(listOf("Domaine Trapet", "GEVREY-CHAMBERTIN", "2018"), annee)
        assertEquals("Gevrey-Chambertin", id.appellation?.nom)
        val bs = Reconnaissance.identifier(listOf("Château Penin", "Bordeaux Supérieur", "2021"), annee)
        assertEquals("Bordeaux Supérieur", bs.appellation?.nom)
    }

    @Test
    fun `texte illisible`() {
        val id = Reconnaissance.identifier(listOf("xx", "Lorem ipsum"), annee)
        assertNull(id.appellation)
        assertNull(id.millesime)
    }

    @Test
    fun `tolere les fautes de lecture de l OCR`() {
        assertEquals("Pauillac", Reconnaissance.identifier(listOf("CHATEAU PICHON", "PAUlLLAC", "2015"), annee).appellation?.nom)
        assertEquals("Châteauneuf-du-Pape",
            Reconnaissance.identifier(listOf("CHATEAUNEUF-DU-PAPF", "2019"), annee).appellation?.nom)
        assertEquals("Gevrey-Chambertin", Reconnaissance.identifier(listOf("GEVREY CHAMBERTlN"), annee).appellation?.nom)
    }

    @Test
    fun `pas de faux positif sur les mots courts`() {
        // « MARGAUX » ne doit pas sortir d'un mot quelconque à deux lettres près.
        assertNull(Reconnaissance.identifier(listOf("MARCHAND DE VINS", "Lyon"), annee).appellation)
    }

    @Test
    fun `deux photos combinees`() {
        val face = listOf("CHÂTEAU MONTUS", "Cuvée Prestige")
        val dos = listOf("MADIRAN", "Appellation Madiran contrôlée", "Récolte 2015")
        val id = Reconnaissance.identifier(face + dos, annee)
        assertEquals("Madiran", id.appellation?.nom)
        assertEquals(2015, id.millesime)
        assertEquals("Château Montus", id.producteur)
    }

    @Test
    fun `les bribes illisibles ne deviennent pas le nom du domaine`() {
        val id = Reconnaissance.identifier(listOf("Dew.a", "SAINT-JOSEPH", "2020", "Contient des sulfites"), annee)
        assertEquals("", id.producteur)
        assertEquals("Saint-Joseph", id.appellation?.nom)
    }

    @Test
    fun `le nom vient de la contre-etiquette mis en bouteille au domaine`() {
        val id = Reconnaissance.identifier(
            listOf("Dew.a", "Cornas", "2019", "Mis en bouteille au Domaine Auguste Clape, 07130 Cornas, France"), annee,
        )
        assertEquals("Domaine Auguste Clape", id.producteur)
    }

    @Test
    fun `un nom sans mot domaine est quand meme propose`() {
        val id = Reconnaissance.identifier(listOf("Dew.a", "Les Vignerons Ardéchois", "Côtes du Rhône", "2022"), annee)
        assertEquals("Les Vignerons Ardéchois", id.producteur)
    }

    @Test
    fun `plusieurs noms proposes au choix`() {
        val id = Reconnaissance.identifier(
            listOf("Château Pichon Baron", "Les Tourelles de Longueville", "PAUILLAC", "2018"), annee,
        )
        assertEquals("Château Pichon Baron", id.producteur)
        assertTrue("Les Tourelles De Longueville" in id.autresNoms || "Les Tourelles de Longueville" in id.autresNoms, id.autresNoms.toString())
    }

    @Test
    fun `sans le mot blanc les cepages blancs donnent la couleur`() {
        val id = Reconnaissance.identifier(listOf("Château Exemple", "BORDEAUX", "2022", "Sauvignon, Sémillon"), annee)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
        val rouge = Reconnaissance.identifier(listOf("Château Exemple", "BORDEAUX", "2020", "Merlot, Cabernet Sauvignon"), annee)
        assertEquals(Couleur.ROUGE, rouge.appellation?.couleur)
    }

    @Test
    fun `correction de couleur a la main`() {
        val rouge = BaseAppellations.toutes.first { it.nom == "Bordeaux" && it.couleur == Couleur.ROUGE }
        assertEquals(Couleur.BLANC, BaseAppellations.enCouleur(rouge, Couleur.BLANC)?.couleur)
        val pauillac = BaseAppellations.toutes.first { it.nom == "Pauillac" }
        assertEquals(null, BaseAppellations.enCouleur(pauillac, Couleur.BLANC))
        val b = BouteilleCave("x", 0, null, "", pauillac.id, 2020, 1, couleurPerso = Couleur.BLANC)
        assertEquals(Couleur.BLANC, b.couleur)
    }

    @Test
    fun `mercurey blanc est reconnu`() {
        val id = Reconnaissance.identifier(listOf("Domaine Exemple", "MERCUREY", "Appellation Mercurey Contrôlée", "Blanc", "2021"), annee)
        assertEquals("Mercurey", id.appellation?.nom)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
        val chardo = Reconnaissance.identifier(listOf("Domaine Exemple", "MERCUREY", "Chardonnay", "2021"), annee)
        assertEquals(Couleur.BLANC, chardo.appellation?.couleur)
    }

    @Test
    fun `les baux de provence sont reconnus`() {
        val id = Reconnaissance.identifier(listOf("Domaine Exemple", "LES BAUX DE PROVENCE", "Appellation Baux de Provence Contrôlée", "2019"), annee)
        assertEquals("Les Baux-de-Provence", id.appellation?.nom)
        assertEquals(Couleur.ROUGE, id.appellation?.couleur)
    }

    @Test
    fun `rias baixas est reconnu`() {
        val id = Reconnaissance.identifier(listOf("Cíes", "Rodrigo Méndez", "RÍAS BAIXAS", "Denominación de Origen", "2022"), annee)
        assertEquals("Rías Baixas", id.appellation?.nom)
        assertEquals(Couleur.BLANC, id.appellation?.couleur)
    }

    @Test
    fun `un nom celebre mal lu est corrige`() {
        val id = Reconnaissance.identifier(listOf("CHATEAU LYNCH BAGFS", "PAUILLAC", "2016"), annee)
        assertEquals("Château Lynch-Bages", id.producteur)
        val accent = Reconnaissance.identifier(listOf("Chäteau Pichon Barcn", "Pauillac", "2015"), annee)
        assertEquals("Château Pichon Baron", accent.producteur)
    }

    @Test
    fun `une ligne appellation ne devient pas un chateau`() {
        val id = Reconnaissance.identifier(listOf("Domaine Exemple", "MARGAUX", "Appellation Margaux Contrôlée", "2018"), annee)
        assertEquals("Domaine Exemple", id.producteur)
    }

    @Test
    fun `les noms de ma cave servent de dictionnaire`() {
        val id = Reconnaissance.identifier(listOf("DOMAINE DES GRANDS CHEMNS", "Crozes-Hermitage", "2020"), annee,
            Producteurs.connus + "Domaine des Grands Chemins")
        assertEquals("Domaine des Grands Chemins", id.producteur)
    }

    @Test
    fun `le mot chateau seul est recolle a la ligne du dessous`() {
        val lignes = listOf(
            LigneLue("CHÂTEAU", 100, 100, 300, 140),
            LigneLue("BELLEVUE GRAVETTE", 60, 150, 360, 200),
            LigneLue("BORDEAUX", 120, 300, 280, 320),
            LigneLue("2019", 160, 340, 240, 360),
        )
        val id = Reconnaissance.identifier(Reconnaissance.recollerLignes(lignes), annee)
        assertEquals("CHÂTEAU BELLEVUE GRAVETTE", id.producteur.uppercase())
        assertTrue(id.autresNoms.none { it.equals("Château", ignoreCase = true) })
    }

    @Test
    fun `deux photos d'une etiquette ronde reconstituent le nom`() {
        val r = Reconnaissance.recollerPhotos(listOf("CHATEAU LA TOUR DE M", "PAUILLAC"), listOf("TOUR DE MONS", "MARGAUX"))
        assertTrue(r.any { it.equals("Chateau La Tour De Mons", ignoreCase = true) }, r.toString())
    }

    @Test
    fun `degre et contenant lus sur l'etiquette`() {
        val l = listOf("Alc. 13,5% vol.", "750 ml", "Contient des sulfites")
        assertEquals("13,5 %", Reconnaissance.trouverDegre(l))
        assertEquals("75 cl", Reconnaissance.trouverContenance(l))
        assertEquals("150 cl", Reconnaissance.trouverContenance(listOf("MAGNUM 1,5 L")))
        assertEquals("14 %", Reconnaissance.trouverDegre(listOf("14% vol")))
    }

    @Test
    fun vinDePaysDeLHerault() {
        val annee = 2026
        val id = Reconnaissance.identifier(listOf("Domaine de la Grange", "VIN DE PAYS DE L'HÉRAULT", "Rouge", "2021"), annee)
        assertEquals("Pays d'Hérault", id.appellation?.nom)
        assertEquals(Couleur.ROUGE, id.appellation?.couleur)
        val igp = Reconnaissance.identifier(listOf("IGP Pays d'Hérault", "blanc", "2023"), annee)
        assertEquals("Pays d'Hérault", igp.appellation?.nom)
        assertEquals(Couleur.BLANC, igp.appellation?.couleur)
        // Une appellation précise l'emporte sur la mention « Vin de France » ou « Ardèche ».
        val cdr = Reconnaissance.identifier(listOf("Côtes du Rhône", "Appellation Côtes du Rhône Contrôlée", "Produit de France", "Ardèche"), annee)
        assertEquals("Côtes du Rhône", cdr.appellation?.nom)
    }

    @Test
    fun appellationsAjouteesLe19Decembre() {
        val annee = 2026
        fun nom(vararg l: String) = Reconnaissance.identifier(l.toList(), annee).appellation
        assertEquals("Pays d'Hérault", nom("Mas de Daumas Gassac", "Indication Géographique Protégée", "PAYS D'HERAULT", "2020")?.nom)
        assertEquals("Saint-Guilhem-le-Désert", nom("Mas de Daumas Gassac", "IGP Saint Guilhem le Désert", "Cité d'Aniane", "2019")?.nom)
        assertEquals("Costières de Nîmes", nom("Château Mourgues du Grès", "COSTIERES DE NIMES", "2022")?.nom)
        assertEquals("Côtes du Roussillon Villages", nom("Domaine Gauby", "Côtes du Roussillon Villages", "2019")?.nom)
        assertEquals("Charmes-Chambertin", nom("Domaine Dujac", "CHARMES-CHAMBERTIN", "Grand Cru", "2015")?.nom)
        assertEquals("Chambolle-Musigny", nom("Domaine Roumier", "Chambolle-Musigny", "2018")?.nom)
        assertEquals("Musigny", nom("Comte de Vogüé", "MUSIGNY", "Grand Cru", "2010")?.nom)
        assertEquals("Bâtard-Montrachet", nom("Domaine Leflaive", "Bâtard-Montrachet", "Grand Cru", "2014")?.nom)
        assertEquals("Muscat de Rivesaltes", nom("Domaine Cazes", "Muscat de Rivesaltes", "2021")?.nom)
        assertEquals("Coteaux Varois en Provence", nom("Château Miraval", "Coteaux Varois en Provence", "Rosé", "2023")?.nom)
        assertEquals(Couleur.ROSE, nom("Château Miraval", "Coteaux Varois en Provence", "Rosé", "2023")?.couleur)
        assertEquals("Cadillac - Côtes de Bordeaux", nom("Château Reynon", "Cadillac Côtes de Bordeaux", "2018")?.nom)
        assertEquals("Anjou-Villages", nom("Domaine Ogereau", "Anjou Villages", "2017")?.nom)
        assertEquals("Côtes de Gascogne", nom("Domaine du Tariquet", "Côtes de Gascogne", "Blanc", "2023")?.nom)
        // Un département dans l'adresse ne prend pas le pas sur l'appellation.
        assertEquals("Minervois-La Livinière", nom("Château Sainte Eulalie", "Minervois La Livinière", "34210 Hérault", "2021")?.nom)
        assertEquals("Terrasses du Larzac", nom("Mas Jullien", "Terrasses du Larzac", "34150 Jonquières - Hérault", "2019")?.nom)
        assertEquals("Fitou", nom("Domaine Bertrand-Bergé", "Fitou", "11350 Paziols - Aude", "2018")?.nom)
    }

    @Test
    fun baseSansDoublon() {
        val ids = BaseAppellations.toutes.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "identifiants en double : " + ids.groupBy { it }.filter { it.value.size > 1 }.keys)
        val parNom = BaseAppellations.toutes.flatMap { ap -> (listOf(ap.nom) + ap.alias).map { Texte.normaliser(it) to ap.nom } }
            .groupBy({ it.first }, { it.second }).filter { it.value.toSet().size > 1 }
        assertEquals(emptyMap(), parNom, "même nom pour deux appellations différentes")
    }
}
