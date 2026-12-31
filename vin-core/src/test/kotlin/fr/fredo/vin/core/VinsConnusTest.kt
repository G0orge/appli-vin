package fr.fredo.vin.core

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VinsConnusTest {
    private val annee = 2026

    // Extrait du fichier vins-connus.tsv (mêmes colonnes).
    private val extrait = """
        # domaine	cuvée	couleur	appellation	cépages	degré
        Gayda	Chemin de Moscou	R	Pays d'Oc	Syrah, Grenache, Cinsault	14,5
        Gayda	Flying Solo Grenache-Syrah	R	Pays d'Oc	Grenache, Syrah	13,5
        Château Lynch-Bages		R	Pauillac	Petit verdot, Cabernet sauvignon, Cabernet franc, Merlot	13,5
        Château Lynch-Bages	Echo de Lynch-Bages	R	Pauillac	Cabernet sauvignon, Cabernet franc, Merlot	13
        Cos d'Estournel	Pagodes de Cos	R	Saint-Estèphe	Petit verdot	13
        E. Guigal	Brune & Blonde de Guigal	R	Côte-Rôtie	Syrah, Viognier	13,5
        Domaine de la Janasse	Chaupin	R	Châteauneuf-du-Pape	Grenache	15
    """.trimIndent()

    @BeforeTest fun charger() = VinsConnus.charger(extrait)
    @AfterTest fun decharger() = VinsConnus.charger("")

    @Test
    fun `la cuvee lue sur l'etiquette est reconnue avec ses cepages`() {
        val id = Reconnaissance.identifier(listOf("DOMAINE GAYDA", "CHEMIN DE MOSCOU", "2022", "PAYS D'OC", "14,5 % vol"), annee)
        assertEquals("Chemin de Moscou", id.vin?.cuvee)
        assertEquals("Syrah, Grenache, Cinsault", VinsConnus.cepagesPourFiche(id.vin!!, id.appellation))
    }

    @Test
    fun `cuvee lue avec une faute`() {
        val id = Reconnaissance.identifier(listOf("CHATEAU LYNCH-BAGES", "ECHO DE LYNCH-BAGFS", "PAUILLAC", "2018"), annee)
        assertEquals("Echo de Lynch-Bages", id.vin?.cuvee)
    }

    @Test
    fun `sans nom de cuvee c'est le grand vin du domaine dans son appellation`() {
        val id = Reconnaissance.identifier(listOf("CHÂTEAU LYNCH-BAGES", "2016", "APPELLATION PAUILLAC CONTRÔLÉE"), annee)
        assertEquals("", id.vin?.cuvee)
        assertEquals("Château Lynch-Bages", id.vin?.domaine)
        assertEquals("Petit verdot, Cabernet sauvignon, Cabernet franc, Merlot", VinsConnus.cepagesPourFiche(id.vin!!, id.appellation))
    }

    @Test
    fun `un domaine de la grande liste corrige la lecture du nom`() {
        val id = Reconnaissance.identifier(listOf("DOMAINE DE LA JANASSF", "CHAUPIN", "CHATEAUNEUF-DU-PAPE", "2019"), annee)
        assertEquals("Domaine de la Janasse", id.producteur)
        assertEquals("Chaupin", id.vin?.cuvee)
    }

    @Test
    fun `l'appellation illisible est reprise de la cuvee reconnue`() {
        val id = Reconnaissance.identifier(listOf("E. GUIGAL", "BRUNE & BLONDE", "2017"), annee)
        assertEquals("Côte-Rôtie", id.appellation?.nom)
        assertEquals(Couleur.ROUGE, id.appellation?.couleur)
    }

    @Test
    fun `la cuvee seule donne le domaine quand son nom n'est pas lu`() {
        val id = Reconnaissance.identifier(listOf("CHEMIN DE MOSCOU", "2021"), annee)
        assertEquals("Gayda – Chemin de Moscou", id.nomAvecCuvee())
        assertEquals("Pays d'Oc", id.appellation?.nom)
        // Des mots courants ou une autre appellation ne suffisent pas.
        assertNull(Reconnaissance.identifier(listOf("CHEMIN DE MOSCOU", "SANCERRE"), annee).vin)
    }

    @Test
    fun `l'appellation non ecrite est celle du domaine`() {
        // L'étiquette de face ne porte que le nom, parfois lu avec une faute.
        for (nom in listOf("SIMONE", "SIMONF")) {
            val id = Reconnaissance.identifier(listOf("Château", nom), annee)
            assertEquals("Palette", id.appellation?.nom)
            assertEquals(Couleur.BLANC, id.appellation?.couleur)
            assertTrue(id.appellationDeduite && id.couleurSupposee)
        }
        assertEquals(Couleur.ROSE, Reconnaissance.identifier(listOf("Château Simone", "Rosé"), annee).appellation?.couleur)
        // Ce qui est écrit passe avant le domaine.
        val ecrit = Reconnaissance.identifier(listOf("Château Simone", "Bandol", "Rouge"), annee)
        assertEquals("Bandol", ecrit.appellation?.nom)
        assertEquals(false, ecrit.appellationDeduite)
    }

    @Test
    fun `un domaine qui fait plusieurs appellations n'en donne aucune`() {
        VinsConnus.charger("Domaine Exemple\tA\tR\tChinon\t\t\nDomaine Exemple\tB\tR\tBourgueil\t\t\nDomaine Unique\t\tR\tChinon\t\t")
        assertNull(Reconnaissance.identifier(listOf("Domaine Exemple"), annee).appellation)
        assertNull(Reconnaissance.identifier(listOf("Maison E. Guigal"), annee).appellation)
        assertEquals("Chinon", Reconnaissance.identifier(listOf("Domaine Unique"), annee).appellation?.nom)
    }

    @Test
    fun `un chateau connu n'est pas une appellation mal lue`() {
        assertEquals("Saint-Estèphe", Reconnaissance.identifier(listOf("CHÂTEAU CALON-SÉGUR"), annee).appellation?.nom)
        assertEquals("Saint-Émilion Grand Cru", Reconnaissance.identifier(listOf("CHÂTEAU CANON"), annee).appellation?.nom)
        assertEquals("Ribera del Duero", Reconnaissance.identifier(listOf("VEGA SICILIA"), annee).appellation?.nom)
    }

    @Test
    fun `chaque domaine emblematique a une appellation de la base`() {
        val noms = BaseAppellations.toutes.map { it.nom }.toSet()
        for ((domaine, appellation) in Producteurs.appellations) {
            assertTrue(domaine in Producteurs.connus, domaine)
            assertTrue(appellation in noms, appellation)
            assertEquals(appellation, Reconnaissance.identifier(listOf(domaine), annee).appellation?.nom?.removeSuffix(" millésimé"), domaine)
        }
    }

    @Test
    fun `une faute de plus est admise si l'appellation est celle du domaine`() {
        VinsConnus.charger("Château Bois-Fleuret\t\tR\tMédoc\t\t")
        assertEquals("Château Bois-Fleuret", Reconnaissance.identifier(listOf("CHÂTEAU Bois-Fleurd", "MÉDOC"), annee).producteur)
        assertEquals("CHÂTEAU Bois-Fleurd", Reconnaissance.identifier(listOf("CHÂTEAU Bois-Fleurd", "MARGAUX"), annee).producteur)
    }

    @Test
    fun `relancer l'identification ne remplace pas un nom corrige par une lecture brute`() {
        val texte = "Buis-Flrd\nCHÂTEAU\nMÉDOC 2020"
        val id = Reconnaissance.identifier(texte.lines(), annee)
        assertEquals("Buis-Flrd", id.producteur)
        assertEquals("Château Bois-Fleuret", id.nomApresRelecture("Château Bois-Fleuret", texte))
        assertEquals("Buis-Flrd", id.nomApresRelecture("", texte))
        val reconnu = Reconnaissance.identifier(listOf("CHÂTEAU PALMER", "MARGAUX"), annee)
        assertEquals("Château Palmer", reconnu.nomApresRelecture("Mon vin", texte))
    }

    @Test
    fun `un cepage seul improbable pour un assemblage n'est pas repris`() {
        val pagodes = VinsConnus.vins.first { it.cuvee == "Pagodes de Cos" }
        assertNull(VinsConnus.cepagesPourFiche(pagodes, BaseAppellations.toutes.first { it.nom == "Saint-Estèphe" }))
    }

    @Test
    fun `domaine inconnu de la base`() {
        val id = Reconnaissance.identifier(listOf("CHATEAU INCONNU DU TOUT", "BORDEAUX", "2020"), annee)
        assertNull(id.vin)
    }

    @Test
    fun `nom de la fiche avec la cuvee, degre et cepages preremplis`() {
        val id = Reconnaissance.identifier(listOf("DOMAINE GAYDA", "CHEMIN DE MOSCOU", "2022", "PAYS D'OC"), annee)
        assertEquals("Gayda – Chemin de Moscou", id.nomAvecCuvee())
        assertEquals("env. 14,5 %", id.degreOuBase())
        assertEquals("Syrah, Grenache, Cinsault", id.cepagesReconnus())
        val lu = Reconnaissance.identifier(listOf("DOMAINE GAYDA", "CHEMIN DE MOSCOU", "PAYS D'OC", "13 % vol"), annee)
        assertEquals("13 %", lu.degreOuBase())
    }

    private fun vin(appellation: String, couleur: Couleur) = VinConnu("X", "", couleur, appellation, emptyList(), "")

    @Test
    fun `un climat ou un village n'empeche pas de trouver l'appellation`() {
        fun nom(a: String, c: Couleur) = VinsConnus.appellationDe(vin(a, c))?.nom
        assertEquals("Chablis Premier Cru", nom("Chablis 1er Cru 'Montmains'", Couleur.BLANC))
        assertEquals("Meursault", nom("Meursault 1er Cru 'Charmes'", Couleur.BLANC))
        assertEquals("Corton", nom("Corton Grand Cru", Couleur.ROUGE))
        assertEquals("Saint-Chinian", nom("Saint-Chinian Roquebrun", Couleur.ROUGE))
        assertEquals("Crémant d'Alsace", nom("Alsace", Couleur.EFFERVESCENT))
        assertEquals("Cadillac - Côtes de Bordeaux", nom("Premières Côtes de Bordeaux", Couleur.ROUGE))
        assertNull(nom("Languedoc-Roussillon", Couleur.ROUGE)) // une région, pas une appellation
        assertNull(nom("Southern Rhône", Couleur.ROUGE))
    }

    @Test
    fun `ce qui vient de la base est signale jusqu'a ce qu'on le corrige`() {
        val id = Reconnaissance.identifier(listOf("DOMAINE GAYDA", "CHEMIN DE MOSCOU", "2022", "PAYS D'OC"), annee)
        val v = id.aVerifier()
        assertTrue(id.couleurSupposee)
        assertEquals("À vérifier : la couleur n'est pas écrite sur l'étiquette, j'ai supposé rouge ; les cépages et le degré viennent de ma base, pas de l'étiquette.",
            v.phrase(Couleur.ROUGE, "env. 14,5 %", "Syrah, Grenache, Cinsault"))
        assertEquals("À vérifier : les cépages viennent de ma base, pas de l'étiquette.",
            v.phrase(Couleur.BLANC, "14 %", "Syrah, Grenache, Cinsault"))
        assertNull(v.phrase(Couleur.BLANC, "14 %", "Syrah"))
        val lu = Reconnaissance.identifier(listOf("CHÂTEAU INCONNU", "PAUILLAC", "2018", "13 % vol"), annee)
        assertNull(lu.aVerifier().phrase(Couleur.ROUGE, "13 %", ""))
    }

    @Test
    fun `sans couleur ecrite celle du vin connu ou la plus courante`() {
        fun couleur(vararg l: String) = Reconnaissance.identifier(l.toList(), annee).appellation?.couleur
        assertEquals(Couleur.BLANC, couleur("DOMAINE INCONNU", "MEURSAULT", "2020"))
        assertEquals(Couleur.ROUGE, couleur("DOMAINE INCONNU", "MEURSAULT ROUGE", "2020"))
        VinsConnus.charger("Domaine Zorglub\t\tB\tMercurey\tChardonnay\t13")
        assertEquals(Couleur.BLANC, couleur("DOMAINE ZORGLUB", "MERCUREY", "2020"))
    }

    @Test
    fun `une appellation reprise de la base est signalee, et dite supposee quand elle l'est`() {
        VinsConnus.charger("Domaine Zorglub\tLes Hauts Cailloux\tR\t~Côtes du Rhône\tSyrah, Grenache\t14\n" +
            "Domaine Zorglub\tClos Perdu\tR\tVacqueyras\tSyrah, Grenache\t14")
        fun phrase(vararg l: String): String? {
            val id = Reconnaissance.identifier(l.toList(), annee)
            return id.aVerifier().phrase(null, "", "", id.appellation)
        }
        assertEquals("À vérifier : je n'ai pas lu l'appellation, j'ai supposé Côtes du Rhône d'après la région du domaine.",
            phrase("DOMAINE ZORGLUB", "LES HAUTS CAILLOUX", "2020"))
        assertEquals("À vérifier : je n'ai pas lu l'appellation, Vacqueyras vient de ma base.", phrase("DOMAINE ZORGLUB", "CLOS PERDU", "2020"))
        assertNull(phrase("DOMAINE ZORGLUB", "CLOS PERDU", "VACQUEYRAS", "2020"))
    }

    @Test
    fun `une couleur ajoutee ne change pas la couleur habituelle`() {
        fun couleur(nom: String) = Reconnaissance.identifier(listOf("DOMAINE INCONNU", nom, "2020"), annee).appellation?.couleur
        assertEquals(Couleur.BLANC, couleur("PULIGNY-MONTRACHET"))
        assertEquals(Couleur.BLANC, couleur("CÔTES DE THAU"))
        assertEquals(Couleur.ROUGE, couleur("FIXIN"))
        assertEquals(Couleur.ROUGE, couleur("CAIRANNE"))
    }
}
