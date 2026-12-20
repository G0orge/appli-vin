package fr.fredo.vin.core

import fr.fredo.vin.core.Couleur.*
import fr.fredo.vin.core.Styles.BLANC_ALSACE_SEC
import fr.fredo.vin.core.Styles.BLANC_AROMATIQUE
import fr.fredo.vin.core.Styles.BLANC_BOURGOGNE
import fr.fredo.vin.core.Styles.BLANC_MINERAL
import fr.fredo.vin.core.Styles.BLANC_SUD
import fr.fredo.vin.core.Styles.EFFERVESCENT as BULLES
import fr.fredo.vin.core.Styles.LIQUOREUX as DOUX
import fr.fredo.vin.core.Styles.MUTE
import fr.fredo.vin.core.Styles.ROSE as ROSE_SEC
import fr.fredo.vin.core.Styles.ROSE_GASTRO
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_GARDE
import fr.fredo.vin.core.Styles.ROUGE_BORDEAUX_MERLOT
import fr.fredo.vin.core.Styles.ROUGE_BOURGOGNE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_ESPAGNE
import fr.fredo.vin.core.Styles.ROUGE_ITALIE_GARDE
import fr.fredo.vin.core.Styles.ROUGE_LOIRE
import fr.fredo.vin.core.Styles.ROUGE_MEDITERRANEE as SOLAIRE
import fr.fredo.vin.core.Styles.ROUGE_PINOT_LEGER
import fr.fredo.vin.core.Styles.ROUGE_RHONE_NORD
import fr.fredo.vin.core.Styles.ROUGE_RHONE_SUD
import fr.fredo.vin.core.Styles.VIN_SOUS_VOILE as SOUS_VOILE

/**
 * Appellations européennes hors de France (AOP/DOC/DO/IGP des registres européens et suisses),
 * avec, en fin de liste, les dénominations de Vin de Corse.
 * Les grands noms déjà présents dans [BaseAppellations] (Barolo, Rioja, Porto…) n'y sont pas répétés.
 * Fenêtres de garde : valeurs typiques pour un bon vin de l'appellation, en années après le millésime.
 */
internal object AppellationsEurope {

    private fun ap(
        pays: String, nom: String, region: String, couleur: Couleur, cepages: String,
        debut: Int, apogeeDebut: Int, apogeeFin: Int, fin: Int, style: Style,
        vararg alias: String, sansAnnee: Boolean = false,
    ) = Appellation(
        id = Texte.normaliser("$nom ${couleur.name}").replace(' ', '-'),
        nom = nom, region = region, pays = pays, couleur = couleur,
        cepages = cepages.split(",").map { it.trim() },
        debut = debut, apogeeDebut = apogeeDebut, apogeeFin = apogeeFin, fin = fin,
        style = style, alias = alias.toList(), sansAnnee = sansAnnee,
    )

    private const val IT = "Italie"
    private const val ES = "Espagne"
    private const val PT = "Portugal"
    private const val DE = "Allemagne"
    private const val AT = "Autriche"
    private const val HU = "Hongrie"
    private const val GR = "Grèce"
    private const val CH = "Suisse"

    val toutes: List<Appellation> by lazy { italie() + espagne() + portugal() + allemagne() + autriche() + autres() + corse() }

    private fun italie() = listOf(
        // ---------------- Piémont, Val d'Aoste, Ligurie
        ap(IT, "Barbera d'Asti", "Piémont", ROUGE, "Barbera", 1, 2, 6, 10, ROUGE_ITALIE_GARDE, "Barbera d Asti Superiore"),
        ap(IT, "Barbera d'Alba", "Piémont", ROUGE, "Barbera", 1, 2, 6, 10, ROUGE_ITALIE_GARDE),
        ap(IT, "Barbera del Monferrato", "Piémont", ROUGE, "Barbera", 0, 1, 4, 6, ROUGE_ITALIE_GARDE),
        ap(IT, "Nizza", "Piémont", ROUGE, "Barbera", 3, 5, 10, 15, ROUGE_ITALIE_GARDE, "Nizza DOCG"),
        ap(IT, "Dolcetto d'Alba", "Piémont", ROUGE, "Dolcetto", 0, 1, 3, 5, ROUGE_PINOT_LEGER),
        ap(IT, "Dogliani", "Piémont", ROUGE, "Dolcetto", 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap(IT, "Nebbiolo d'Alba", "Piémont", ROUGE, "Nebbiolo", 2, 4, 10, 15, ROUGE_ITALIE_GARDE),
        ap(IT, "Langhe", "Piémont", ROUGE, "Nebbiolo, Barbera, Dolcetto", 1, 2, 6, 10, ROUGE_ITALIE_GARDE, "Langhe Nebbiolo", "Langhe Rosso"),
        ap(IT, "Langhe", "Piémont", BLANC, "Chardonnay, Arneis, Nascetta", 0, 1, 3, 5, BLANC_MINERAL, "Langhe Bianco"),
        ap(IT, "Roero", "Piémont", ROUGE, "Nebbiolo", 2, 4, 10, 15, ROUGE_ITALIE_GARDE),
        ap(IT, "Roero Arneis", "Piémont", BLANC, "Arneis", 0, 1, 3, 4, BLANC_MINERAL, "Arneis"),
        ap(IT, "Gavi", "Piémont", BLANC, "Cortese", 0, 1, 3, 5, BLANC_MINERAL, "Cortese di Gavi", "Gavi di Gavi"),
        ap(IT, "Gattinara", "Piémont", ROUGE, "Nebbiolo (Spanna) 90-100 %, Vespolina 0-10 %", 5, 8, 20, 30, ROUGE_ITALIE_GARDE),
        ap(IT, "Ghemme", "Piémont", ROUGE, "Nebbiolo 85-100 %, Vespolina et Uva rara 0-15 %", 5, 8, 18, 25, ROUGE_ITALIE_GARDE),
        ap(IT, "Moscato d'Asti", "Piémont", LIQUOREUX, "Muscat blanc à petits grains", 0, 0, 1, 3, DOUX),
        ap(IT, "Asti", "Piémont", EFFERVESCENT, "Muscat blanc à petits grains", 0, 0, 1, 2, DOUX, "Asti Spumante", sansAnnee = true),
        ap(IT, "Brachetto d'Acqui", "Piémont", EFFERVESCENT, "Brachetto", 0, 0, 1, 2, DOUX, "Acqui", sansAnnee = true),
        ap(IT, "Alta Langa", "Piémont", EFFERVESCENT, "Pinot noir, Chardonnay", 2, 3, 8, 12, BULLES),
        ap(IT, "Valle d'Aosta", "Val d'Aoste", ROUGE, "Petit rouge, Fumin, Pinot noir", 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Vallée d'Aoste", "Vallee d Aoste"),
        ap(IT, "Cinque Terre", "Ligurie", BLANC, "Bosco, Albarola, Vermentino", 0, 0, 2, 3, BLANC_MINERAL),
        ap(IT, "Riviera Ligure di Ponente", "Ligurie", BLANC, "Pigato, Vermentino", 0, 0, 2, 3, BLANC_SUD, "Pigato"),

        // ---------------- Lombardie
        ap(IT, "Franciacorta", "Lombardie", EFFERVESCENT, "Chardonnay, Pinot noir, Pinot blanc", 2, 3, 8, 12, BULLES, "Franciacorta Satèn"),
        ap(IT, "Valtellina Superiore", "Lombardie", ROUGE, "Nebbiolo (Chiavennasca)", 3, 5, 12, 18, ROUGE_ITALIE_GARDE, "Valtellina", "Sassella", "Grumello", "Inferno Valtellina"),
        ap(IT, "Sforzato di Valtellina", "Lombardie", ROUGE, "Nebbiolo (Chiavennasca) passerillé", 5, 7, 15, 20, ROUGE_ITALIE_GARDE, "Sfursat", "Sforzato"),
        ap(IT, "Lugana", "Lombardie", BLANC, "Turbiana (Trebbiano di Lugana)", 0, 1, 4, 7, BLANC_MINERAL),
        ap(IT, "Oltrepò Pavese", "Lombardie", ROUGE, "Pinot noir, Barbera, Croatina", 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Oltrepo Pavese", "Oltrepò Pavese Pinot Nero"),

        // ---------------- Vénétie
        ap(IT, "Valpolicella Ripasso", "Vénétie", ROUGE, "Corvina 45-95 %, Rondinella 5-30 %", 2, 3, 8, 12, ROUGE_ITALIE_GARDE, "Ripasso", "Ripasso della Valpolicella"),
        ap(IT, "Recioto della Valpolicella", "Vénétie", LIQUOREUX, "Corvina, Rondinella (raisins passerillés)", 3, 5, 15, 25, MUTE, "Recioto"),
        ap(IT, "Soave", "Vénétie", BLANC, "Garganega 70-100 %, Trebbiano di Soave 0-30 %", 0, 1, 4, 7, BLANC_MINERAL, "Soave Classico", "Soave Superiore"),
        ap(IT, "Recioto di Soave", "Vénétie", LIQUOREUX, "Garganega (raisins passerillés)", 3, 5, 12, 20, DOUX),
        ap(IT, "Bardolino", "Vénétie", ROUGE, "Corvina, Rondinella, Molinara", 0, 0, 2, 3, ROUGE_PINOT_LEGER, "Bardolino Classico"),
        ap(IT, "Bardolino", "Vénétie", ROSE, "Corvina, Rondinella", 0, 0, 1, 2, ROSE_SEC, "Bardolino Chiaretto", "Chiaretto"),
        ap(IT, "Custoza", "Vénétie", BLANC, "Garganega, Trebbiano, Trebbianello", 0, 0, 2, 3, BLANC_MINERAL, "Bianco di Custoza"),
        ap(IT, "Conegliano Valdobbiadene Prosecco Superiore", "Vénétie", EFFERVESCENT, "Glera", 0, 0, 1, 3, BULLES, "Valdobbiadene", "Conegliano Valdobbiadene", "Prosecco Superiore", "Cartizze"),
        ap(IT, "Delle Venezie", "Vénétie", BLANC, "Pinot grigio", 0, 0, 1, 2, BLANC_MINERAL, "Pinot Grigio delle Venezie", "Pinot Grigio"),

        // ---------------- Trentin-Haut-Adige, Frioul
        ap(IT, "Trentodoc", "Trentin", EFFERVESCENT, "Chardonnay, Pinot noir", 2, 3, 8, 12, BULLES, "Trento DOC"),
        ap(IT, "Alto Adige", "Haut-Adige", BLANC, "Pinot grigio, Gewurztraminer, Sauvignon, Pinot blanc", 0, 1, 4, 7, BLANC_ALSACE_SEC, "Südtirol", "Sudtirol", "Haut-Adige"),
        ap(IT, "Alto Adige", "Haut-Adige", ROUGE, "Lagrein, Schiava, Pinot noir", 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Südtirol", "Sudtirol", "Haut-Adige"),
        ap(IT, "Teroldego Rotaliano", "Trentin", ROUGE, "Teroldego", 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Teroldego"),
        ap(IT, "Collio", "Frioul", BLANC, "Friulano, Ribolla gialla, Sauvignon, Pinot grigio", 1, 2, 5, 8, BLANC_MINERAL, "Collio Goriziano"),
        ap(IT, "Friuli Colli Orientali", "Frioul", BLANC, "Friulano, Ribolla gialla, Sauvignon", 1, 2, 5, 8, BLANC_MINERAL, "Colli Orientali del Friuli"),
        ap(IT, "Friuli Colli Orientali", "Frioul", ROUGE, "Refosco, Schioppettino, Merlot", 2, 3, 7, 10, ROUGE_ITALIE_GARDE, "Colli Orientali del Friuli"),
        ap(IT, "Friuli", "Frioul", BLANC, "Pinot grigio, Friulano, Sauvignon", 0, 0, 2, 3, BLANC_MINERAL, "Friuli Grave", "Friuli Venezia Giulia"),

        // ---------------- Émilie-Romagne
        ap(IT, "Lambrusco", "Émilie-Romagne", ROUGE, "Lambrusco (rouge pétillant)", 0, 0, 1, 2, ROUGE_PINOT_LEGER, "Lambrusco di Sorbara", "Lambrusco Grasparossa di Castelvetro", "Lambrusco Salamino di Santa Croce", "Lambrusco di Modena", sansAnnee = true),
        ap(IT, "Romagna Sangiovese", "Émilie-Romagne", ROUGE, "Sangiovese", 1, 2, 4, 6, ROUGE_ITALIE_GARDE, "Sangiovese di Romagna"),

        // ---------------- Toscane
        ap(IT, "Vino Nobile di Montepulciano", "Toscane", ROUGE, "Sangiovese (Prugnolo gentile) 70-100 %", 4, 6, 15, 20, ROUGE_ITALIE_GARDE, "Nobile di Montepulciano"),
        ap(IT, "Rosso di Montepulciano", "Toscane", ROUGE, "Sangiovese (Prugnolo gentile)", 1, 2, 4, 6, ROUGE_ITALIE_GARDE),
        ap(IT, "Rosso di Montalcino", "Toscane", ROUGE, "Sangiovese", 1, 3, 6, 10, ROUGE_ITALIE_GARDE),
        ap(IT, "Chianti Classico Riserva", "Toscane", ROUGE, "Sangiovese 80-100 %", 4, 6, 15, 20, ROUGE_ITALIE_GARDE, "Chianti Classico Gran Selezione", "Gran Selezione"),
        ap(IT, "Chianti Rufina", "Toscane", ROUGE, "Sangiovese 75-100 %", 3, 5, 12, 18, ROUGE_ITALIE_GARDE, "Rufina"),
        ap(IT, "Morellino di Scansano", "Toscane", ROUGE, "Sangiovese 85-100 %", 1, 2, 5, 8, ROUGE_ITALIE_GARDE, "Morellino"),
        ap(IT, "Bolgheri", "Toscane", ROUGE, "Cabernet sauvignon, Merlot, Cabernet franc", 4, 6, 15, 20, ROUGE_BORDEAUX_GARDE, "Bolgheri Rosso", "Bolgheri Superiore"),
        ap(IT, "Bolgheri", "Toscane", BLANC, "Vermentino, Sauvignon", 0, 1, 3, 5, BLANC_SUD, "Bolgheri Bianco"),
        ap(IT, "Bolgheri Sassicaia", "Toscane", ROUGE, "Cabernet sauvignon ~85 %, Cabernet franc ~15 %", 8, 12, 25, 35, ROUGE_BORDEAUX_GARDE, "Sassicaia"),
        ap(IT, "Toscana", "Toscane", ROUGE, "Sangiovese, Cabernet sauvignon, Merlot", 2, 4, 12, 18, ROUGE_ITALIE_GARDE, "Toscana IGT", "IGT Toscana", "Super Toscan", "Super Tuscan"),
        ap(IT, "Maremma Toscana", "Toscane", ROUGE, "Sangiovese, Cabernet, Merlot, Syrah", 1, 2, 5, 8, ROUGE_ITALIE_GARDE, "Maremma"),
        ap(IT, "Carmignano", "Toscane", ROUGE, "Sangiovese, Cabernet sauvignon et franc 10-20 %", 3, 5, 12, 18, ROUGE_ITALIE_GARDE),
        ap(IT, "Vernaccia di San Gimignano", "Toscane", BLANC, "Vernaccia", 0, 1, 4, 7, BLANC_MINERAL, "Vernaccia"),
        ap(IT, "Vin Santo del Chianti", "Toscane", LIQUOREUX, "Trebbiano, Malvasia (raisins passerillés)", 5, 8, 20, 30, DOUX, "Vin Santo", "Vin Santo del Chianti Classico"),

        // ---------------- Ombrie, Marches, Abruzzes, Latium
        ap(IT, "Montefalco Sagrantino", "Ombrie", ROUGE, "Sagrantino", 5, 8, 20, 25, ROUGE_ITALIE_GARDE, "Sagrantino di Montefalco", "Sagrantino"),
        ap(IT, "Montefalco Rosso", "Ombrie", ROUGE, "Sangiovese, Sagrantino 10-25 %", 2, 3, 8, 12, ROUGE_ITALIE_GARDE),
        ap(IT, "Orvieto", "Ombrie", BLANC, "Grechetto, Trebbiano (Procanico)", 0, 0, 2, 4, BLANC_MINERAL, "Orvieto Classico"),
        ap(IT, "Verdicchio dei Castelli di Jesi", "Marches", BLANC, "Verdicchio", 0, 1, 5, 8, BLANC_MINERAL, "Verdicchio", "Castelli di Jesi"),
        ap(IT, "Verdicchio di Matelica", "Marches", BLANC, "Verdicchio", 0, 1, 5, 8, BLANC_MINERAL),
        ap(IT, "Rosso Conero", "Marches", ROUGE, "Montepulciano 85-100 %", 2, 3, 8, 12, ROUGE_ITALIE_GARDE, "Conero"),
        ap(IT, "Rosso Piceno", "Marches", ROUGE, "Montepulciano, Sangiovese", 1, 2, 5, 7, ROUGE_ITALIE_GARDE),
        ap(IT, "Montepulciano d'Abruzzo", "Abruzzes", ROUGE, "Montepulciano", 1, 2, 6, 10, SOLAIRE),
        ap(IT, "Montepulciano d'Abruzzo Colline Teramane", "Abruzzes", ROUGE, "Montepulciano", 3, 5, 12, 18, SOLAIRE, "Colline Teramane"),
        ap(IT, "Cerasuolo d'Abruzzo", "Abruzzes", ROSE, "Montepulciano", 0, 0, 1, 3, ROSE_GASTRO),
        ap(IT, "Trebbiano d'Abruzzo", "Abruzzes", BLANC, "Trebbiano abruzzese", 0, 0, 2, 4, BLANC_SUD),
        ap(IT, "Frascati", "Latium", BLANC, "Malvasia, Trebbiano", 0, 0, 1, 3, BLANC_SUD, "Frascati Superiore"),

        // ---------------- Campanie, Basilicate, Pouilles, Calabre
        ap(IT, "Taurasi", "Campanie", ROUGE, "Aglianico", 5, 8, 20, 25, ROUGE_ITALIE_GARDE),
        ap(IT, "Fiano di Avellino", "Campanie", BLANC, "Fiano", 1, 2, 6, 10, BLANC_MINERAL, "Fiano"),
        ap(IT, "Greco di Tufo", "Campanie", BLANC, "Greco", 0, 1, 5, 8, BLANC_MINERAL),
        ap(IT, "Falanghina del Sannio", "Campanie", BLANC, "Falanghina", 0, 0, 2, 4, BLANC_SUD, "Falanghina"),
        ap(IT, "Lacryma Christi del Vesuvio", "Campanie", ROUGE, "Piedirosso, Aglianico", 0, 1, 3, 5, SOLAIRE, "Lacryma Christi", "Lacrima Christi"),
        ap(IT, "Lacryma Christi del Vesuvio", "Campanie", BLANC, "Coda di volpe, Falanghina", 0, 0, 2, 3, BLANC_SUD, "Lacryma Christi", "Lacrima Christi"),
        ap(IT, "Aglianico del Vulture", "Basilicate", ROUGE, "Aglianico", 4, 6, 15, 20, ROUGE_ITALIE_GARDE),
        ap(IT, "Primitivo di Manduria", "Pouilles", ROUGE, "Primitivo", 1, 2, 6, 10, SOLAIRE),
        ap(IT, "Gioia del Colle", "Pouilles", ROUGE, "Primitivo", 2, 3, 8, 12, SOLAIRE, "Gioia del Colle Primitivo"),
        ap(IT, "Salice Salentino", "Pouilles", ROUGE, "Negroamaro 75-100 %, Malvasia nera", 1, 2, 5, 8, SOLAIRE),
        ap(IT, "Salice Salentino", "Pouilles", ROSE, "Negroamaro", 0, 0, 1, 2, ROSE_GASTRO, "Salice Salentino Rosato"),
        ap(IT, "Castel del Monte", "Pouilles", ROUGE, "Nero di Troia, Aglianico, Montepulciano", 2, 3, 8, 12, SOLAIRE, "Castel del Monte Nero di Troia"),
        ap(IT, "Puglia", "Pouilles", ROUGE, "Primitivo, Negroamaro, Nero di Troia", 0, 1, 4, 6, SOLAIRE, "IGT Puglia", "IGP Puglia", "Salento", "IGP Salento", "IGT Salento"),
        ap(IT, "Puglia", "Pouilles", ROSE, "Negroamaro, Primitivo", 0, 0, 1, 2, ROSE_GASTRO, "IGT Puglia", "IGP Puglia", "Salento", "IGP Salento", "IGT Salento"),
        ap(IT, "Cirò", "Calabre", ROUGE, "Gaglioppo", 1, 2, 6, 10, SOLAIRE, "Ciro Rosso", "Cirò Rosso Classico"),
        ap(IT, "Cirò", "Calabre", ROSE, "Gaglioppo", 0, 0, 1, 2, ROSE_GASTRO, "Ciro Rosato"),

        // ---------------- Sicile, Sardaigne
        ap(IT, "Etna", "Sicile", ROUGE, "Nerello mascalese 80-100 %, Nerello cappuccio", 2, 4, 10, 15, ROUGE_BOURGOGNE_GARDE, "Etna Rosso"),
        ap(IT, "Etna", "Sicile", BLANC, "Carricante 60-100 %, Catarratto", 1, 2, 6, 10, BLANC_MINERAL, "Etna Bianco"),
        ap(IT, "Etna", "Sicile", ROSE, "Nerello mascalese", 0, 0, 1, 2, ROSE_SEC, "Etna Rosato"),
        ap(IT, "Cerasuolo di Vittoria", "Sicile", ROUGE, "Nero d'Avola 50-70 %, Frappato 30-50 %", 1, 2, 5, 8, SOLAIRE),
        ap(IT, "Sicilia", "Sicile", ROUGE, "Nero d'Avola, Syrah, Frappato", 0, 1, 4, 6, SOLAIRE, "Sicilia DOC", "Terre Siciliane", "IGT Terre Siciliane", "Nero d'Avola"),
        ap(IT, "Sicilia", "Sicile", BLANC, "Grillo, Catarratto, Inzolia", 0, 0, 2, 3, BLANC_SUD, "Sicilia DOC", "Terre Siciliane", "IGT Terre Siciliane", "Grillo"),
        ap(IT, "Marsala", "Sicile", LIQUOREUX, "Grillo, Catarratto, Inzolia", 3, 5, 30, 50, MUTE, "Marsala Superiore", "Marsala Vergine", sansAnnee = true),
        ap(IT, "Passito di Pantelleria", "Sicile", LIQUOREUX, "Muscat d'Alexandrie (Zibibbo)", 2, 4, 15, 25, DOUX, "Pantelleria", "Moscato di Pantelleria"),
        ap(IT, "Malvasia delle Lipari", "Sicile", LIQUOREUX, "Malvasia di Lipari", 2, 3, 10, 15, DOUX),
        ap(IT, "Cannonau di Sardegna", "Sardaigne", ROUGE, "Cannonau (grenache) 85-100 %", 1, 2, 6, 10, ROUGE_RHONE_SUD, "Cannonau"),
        ap(IT, "Carignano del Sulcis", "Sardaigne", ROUGE, "Carignan 85-100 %", 1, 2, 6, 10, SOLAIRE),
        ap(IT, "Vermentino di Gallura", "Sardaigne", BLANC, "Vermentino", 0, 1, 3, 5, BLANC_SUD),
        ap(IT, "Vermentino di Sardegna", "Sardaigne", BLANC, "Vermentino", 0, 0, 2, 3, BLANC_SUD),
    )

    private fun espagne() = listOf(
        ap(ES, "Rioja", "Rioja", BLANC, "Viura, Malvasía, Tempranillo blanco", 0, 1, 4, 8, BLANC_SUD, "Rioja Blanco"),
        ap(ES, "Rioja", "Rioja", ROSE, "Garnacha, Tempranillo", 0, 0, 1, 2, ROSE_SEC, "Rioja Rosado"),
        ap(ES, "Ribera del Duero Reserva", "Castille-et-León", ROUGE, "Tempranillo (Tinto fino)", 4, 6, 15, 20, ROUGE_ESPAGNE, "Ribera del Duero Gran Reserva"),
        ap(ES, "Toro", "Castille-et-León", ROUGE, "Tinta de Toro (tempranillo)", 3, 5, 12, 18, ROUGE_ESPAGNE),
        ap(ES, "Bierzo", "Castille-et-León", ROUGE, "Mencía", 1, 2, 6, 10, ROUGE_LOIRE),
        ap(ES, "Bierzo", "Castille-et-León", BLANC, "Godello, Doña blanca", 0, 1, 4, 6, BLANC_MINERAL),
        ap(ES, "Cigales", "Castille-et-León", ROSE, "Tempranillo, Garnacha", 0, 0, 1, 2, ROSE_GASTRO),
        ap(ES, "Castilla y León", "Castille-et-León", ROUGE, "Tempranillo, Mencía, Garnacha", 0, 1, 4, 6, ROUGE_ESPAGNE, "Vino de la Tierra de Castilla y León"),
        ap(ES, "Valdeorras", "Galice", BLANC, "Godello", 0, 1, 4, 7, BLANC_BOURGOGNE, "Godello"),
        ap(ES, "Ribeiro", "Galice", BLANC, "Treixadura, Albariño, Godello", 0, 0, 2, 4, BLANC_MINERAL),
        ap(ES, "Ribeira Sacra", "Galice", ROUGE, "Mencía", 1, 2, 5, 8, ROUGE_LOIRE),
        ap(ES, "Txakoli", "Pays basque", BLANC, "Hondarrabi zuri", 0, 0, 1, 3, BLANC_MINERAL, "Getariako Txakolina", "Bizkaiko Txakolina", "Txakolina", "Chacolí", "Chacoli"),
        ap(ES, "Navarra", "Navarre", ROUGE, "Garnacha, Tempranillo, Cabernet sauvignon", 1, 2, 5, 8, ROUGE_ESPAGNE),
        ap(ES, "Navarra", "Navarre", ROSE, "Garnacha", 0, 0, 1, 2, ROSE_SEC, "Navarra Rosado"),
        ap(ES, "Campo de Borja", "Aragon", ROUGE, "Garnacha", 0, 1, 4, 7, ROUGE_RHONE_SUD),
        ap(ES, "Calatayud", "Aragon", ROUGE, "Garnacha", 1, 2, 5, 8, ROUGE_RHONE_SUD),
        ap(ES, "Cariñena", "Aragon", ROUGE, "Garnacha, Cariñena, Tempranillo", 1, 2, 5, 8, ROUGE_RHONE_SUD, "Carinena"),
        ap(ES, "Somontano", "Aragon", ROUGE, "Cabernet sauvignon, Merlot, Tempranillo, Moristel", 1, 2, 6, 9, ROUGE_ESPAGNE),
        ap(ES, "Penedès", "Catalogne", BLANC, "Xarel·lo, Macabeo, Parellada", 0, 0, 2, 4, BLANC_MINERAL, "Penedes"),
        ap(ES, "Penedès", "Catalogne", ROUGE, "Tempranillo, Cabernet sauvignon, Merlot", 1, 2, 6, 9, ROUGE_ESPAGNE, "Penedes"),
        ap(ES, "Corpinnat", "Catalogne", EFFERVESCENT, "Xarel·lo, Macabeo, Parellada", 2, 3, 8, 12, BULLES),
        ap(ES, "Montsant", "Catalogne", ROUGE, "Garnacha, Cariñena", 2, 3, 8, 12, ROUGE_RHONE_SUD),
        ap(ES, "Terra Alta", "Catalogne", BLANC, "Garnacha blanca", 0, 1, 3, 5, BLANC_SUD),
        ap(ES, "Empordà", "Catalogne", ROUGE, "Garnacha, Cariñena, Cabernet", 1, 2, 6, 9, ROUGE_RHONE_SUD, "Emporda"),
        ap(ES, "Costers del Segre", "Catalogne", ROUGE, "Tempranillo, Cabernet sauvignon, Merlot", 1, 2, 6, 9, ROUGE_ESPAGNE),
        ap(ES, "Catalunya", "Catalogne", ROUGE, "Tempranillo, Garnacha, Cabernet", 0, 1, 3, 5, ROUGE_ESPAGNE, "DO Catalunya"),
        ap(ES, "Jumilla", "Murcie", ROUGE, "Monastrell (mourvèdre)", 1, 2, 6, 9, SOLAIRE),
        ap(ES, "Yecla", "Murcie", ROUGE, "Monastrell (mourvèdre)", 1, 2, 5, 8, SOLAIRE),
        ap(ES, "Alicante", "Valence", ROUGE, "Monastrell, Garnacha tintorera", 1, 2, 6, 9, SOLAIRE),
        ap(ES, "Valencia", "Valence", ROUGE, "Monastrell, Tempranillo, Garnacha", 0, 1, 3, 5, SOLAIRE),
        ap(ES, "Utiel-Requena", "Valence", ROUGE, "Bobal", 1, 2, 5, 8, SOLAIRE, "Utiel Requena"),
        ap(ES, "La Mancha", "Castille-La Manche", ROUGE, "Tempranillo (Cencibel)", 0, 1, 4, 6, ROUGE_ESPAGNE),
        ap(ES, "Valdepeñas", "Castille-La Manche", ROUGE, "Tempranillo (Cencibel)", 1, 2, 6, 10, ROUGE_ESPAGNE, "Valdepenas"),
        ap(ES, "Vinos de Madrid", "Madrid", ROUGE, "Garnacha, Tempranillo", 1, 2, 5, 8, ROUGE_RHONE_SUD),
        ap(ES, "Castilla", "Castille-La Manche", ROUGE, "Tempranillo, Syrah, Cabernet", 0, 1, 3, 5, ROUGE_ESPAGNE, "Vino de la Tierra de Castilla", "VT Castilla"),
        ap(ES, "Jerez", "Andalousie", BLANC, "Palomino (fino)", 0, 0, 1, 2, SOUS_VOILE, "Xérès", "Sherry", "Jerez-Xérès-Sherry", "Fino", "Jerez Fino", "Fino Sherry", sansAnnee = true),
        ap(ES, "Manzanilla", "Andalousie", BLANC, "Palomino", 0, 0, 1, 2, SOUS_VOILE, "Manzanilla de Sanlúcar", "Manzanilla Sanlucar de Barrameda", sansAnnee = true),
        ap(ES, "Jerez Amontillado", "Andalousie", BLANC, "Palomino", 0, 0, 10, 20, SOUS_VOILE, "Amontillado", sansAnnee = true),
        ap(ES, "Jerez Oloroso", "Andalousie", BLANC, "Palomino", 0, 0, 15, 30, SOUS_VOILE, "Oloroso", "Palo Cortado", sansAnnee = true),
        ap(ES, "Jerez Pedro Ximénez", "Andalousie", LIQUOREUX, "Pedro Ximénez", 0, 0, 20, 40, MUTE, "Pedro Ximénez", "Pedro Ximenez", "Cream Sherry", sansAnnee = true),
        ap(ES, "Montilla-Moriles", "Andalousie", BLANC, "Pedro Ximénez", 0, 0, 2, 5, SOUS_VOILE, "Montilla", sansAnnee = true),
        ap(ES, "Málaga", "Andalousie", LIQUOREUX, "Muscat d'Alexandrie, Pedro Ximénez", 2, 3, 15, 25, MUTE, "Malaga", sansAnnee = true),
        ap(ES, "Islas Canarias", "Canaries", ROUGE, "Listán negro", 0, 1, 4, 6, ROUGE_PINOT_LEGER, "Tenerife", "Tacoronte-Acentejo", "Valle de la Orotava"),
        ap(ES, "Lanzarote", "Canaries", BLANC, "Malvasía volcánica", 0, 1, 3, 5, BLANC_MINERAL),
        ap(ES, "Mallorca", "Baléares", ROUGE, "Manto negro, Callet, Cabernet", 0, 1, 4, 6, SOLAIRE, "Vi de la Terra Mallorca", "Binissalem", "Pla i Llevant"),
    )

    private fun portugal() = listOf(
        ap(PT, "Douro", "Douro", ROUGE, "Touriga nacional, Touriga franca, Tinta roriz", 2, 4, 10, 15, SOLAIRE, "Douro DOC"),
        ap(PT, "Douro", "Douro", BLANC, "Rabigato, Viosinho, Gouveio", 0, 1, 3, 5, BLANC_SUD, "Douro DOC"),
        ap(PT, "Porto Tawny", "Douro", LIQUOREUX, "Touriga nacional, Touriga franca, Tinta roriz", 0, 0, 20, 40, MUTE, "Tawny", "Tawny Port", "Porto Colheita", "Colheita Port", sansAnnee = true),
        ap(PT, "Porto LBV", "Douro", LIQUOREUX, "Touriga nacional, Touriga franca, Tinta roriz", 4, 5, 12, 20, MUTE, "LBV", "Late Bottled Vintage"),
        ap(PT, "Porto Ruby", "Douro", LIQUOREUX, "Touriga nacional, Touriga franca, Tinta roriz", 0, 0, 2, 4, MUTE, "Ruby Port", "Ruby Reserve", sansAnnee = true),
        ap(PT, "Porto blanc", "Douro", LIQUOREUX, "Malvasia fina, Gouveio, Viosinho", 0, 0, 2, 5, MUTE, "White Port", "Porto Branco", "Porto White", sansAnnee = true),
        ap(PT, "Vinho Verde", "Minho", BLANC, "Alvarinho, Loureiro, Arinto", 0, 0, 1, 2, BLANC_MINERAL),
        ap(PT, "Monção e Melgaço", "Minho", BLANC, "Alvarinho", 0, 1, 4, 7, BLANC_MINERAL, "Moncao e Melgaco", "Alvarinho"),
        ap(PT, "Dão", "Dão", ROUGE, "Touriga nacional, Jaen, Alfrocheiro, Tinta roriz", 2, 4, 10, 15, ROUGE_ESPAGNE, "Dao"),
        ap(PT, "Dão", "Dão", BLANC, "Encruzado, Malvasia fina", 0, 1, 5, 8, BLANC_BOURGOGNE, "Dao"),
        ap(PT, "Bairrada", "Bairrada", ROUGE, "Baga", 4, 6, 15, 20, ROUGE_ITALIE_GARDE),
        ap(PT, "Bairrada", "Bairrada", EFFERVESCENT, "Baga, Maria Gomes, Bical", 1, 2, 4, 6, BULLES, "Espumante Bairrada"),
        ap(PT, "Alentejo", "Alentejo", ROUGE, "Aragonez, Trincadeira, Alicante bouschet", 1, 2, 5, 8, SOLAIRE, "Alentejano", "Vinho Regional Alentejano"),
        ap(PT, "Alentejo", "Alentejo", BLANC, "Antão vaz, Arinto, Roupeiro", 0, 0, 2, 3, BLANC_SUD, "Alentejano", "Vinho Regional Alentejano"),
        ap(PT, "Lisboa", "Lisbonne", ROUGE, "Castelão, Touriga nacional, Syrah", 0, 1, 3, 5, SOLAIRE, "Vinho Regional Lisboa"),
        ap(PT, "Bucelas", "Lisbonne", BLANC, "Arinto", 0, 1, 4, 6, BLANC_MINERAL),
        ap(PT, "Tejo", "Tejo", ROUGE, "Castelão, Touriga nacional, Trincadeira", 0, 1, 3, 5, SOLAIRE, "Vinho Regional Tejo"),
        ap(PT, "Península de Setúbal", "Setúbal", ROUGE, "Castelão", 0, 1, 4, 6, SOLAIRE, "Peninsula de Setubal", "Palmela"),
        ap(PT, "Moscatel de Setúbal", "Setúbal", LIQUOREUX, "Muscat d'Alexandrie", 0, 1, 15, 30, MUTE, "Moscatel de Setubal", "Setúbal", sansAnnee = true),
        ap(PT, "Madère", "Madère", LIQUOREUX, "Tinta negra, Sercial, Verdelho, Boal, Malvasia", 5, 10, 40, 80, MUTE, "Madeira", "Madeira Wine", "Malmsey", "Boal", "Bual", "Sercial", sansAnnee = true),
    )

    private fun allemagne() = listOf(
        ap(DE, "Rheingau", "Rheingau", BLANC, "Riesling", 2, 4, 15, 25, BLANC_ALSACE_SEC),
        ap(DE, "Rheinhessen", "Hesse rhénane", BLANC, "Riesling, Silvaner, Müller-Thurgau", 1, 2, 6, 10, BLANC_ALSACE_SEC),
        ap(DE, "Pfalz", "Palatinat", BLANC, "Riesling", 1, 3, 10, 15, BLANC_ALSACE_SEC, "Palatinat"),
        ap(DE, "Pfalz", "Palatinat", ROUGE, "Spätburgunder (pinot noir), Dornfelder", 2, 3, 8, 12, ROUGE_PINOT_LEGER, "Palatinat"),
        ap(DE, "Nahe", "Nahe", BLANC, "Riesling", 2, 4, 12, 20, BLANC_ALSACE_SEC),
        ap(DE, "Mittelrhein", "Rhin moyen", BLANC, "Riesling", 2, 3, 10, 15, BLANC_ALSACE_SEC),
        ap(DE, "Franken", "Franconie", BLANC, "Silvaner, Müller-Thurgau", 1, 2, 6, 10, BLANC_MINERAL, "Frankenwein", "Bocksbeutel", "Franconie"),
        ap(DE, "Baden", "Bade", ROUGE, "Spätburgunder (pinot noir)", 2, 3, 8, 12, ROUGE_BOURGOGNE_GARDE),
        ap(DE, "Baden", "Bade", BLANC, "Grauburgunder, Weissburgunder, Riesling", 1, 2, 5, 8, BLANC_ALSACE_SEC),
        ap(DE, "Württemberg", "Wurtemberg", ROUGE, "Trollinger, Lemberger, Spätburgunder", 0, 1, 4, 6, ROUGE_PINOT_LEGER, "Wurttemberg"),
        ap(DE, "Ahr", "Ahr", ROUGE, "Spätburgunder (pinot noir)", 2, 3, 8, 12, ROUGE_PINOT_LEGER),
        ap(DE, "Riesling Kabinett", "Allemagne", BLANC, "Riesling", 1, 3, 10, 20, BLANC_ALSACE_SEC, "Kabinett"),
        ap(DE, "Riesling Spätlese", "Allemagne", BLANC, "Riesling", 2, 5, 15, 30, BLANC_AROMATIQUE, "Spätlese", "Spatlese"),
        ap(DE, "Riesling Auslese", "Allemagne", LIQUOREUX, "Riesling", 3, 8, 20, 40, DOUX, "Auslese"),
        ap(DE, "Beerenauslese", "Allemagne", LIQUOREUX, "Riesling, Scheurebe, Silvaner", 5, 10, 30, 50, DOUX),
        ap(DE, "Trockenbeerenauslese", "Allemagne", LIQUOREUX, "Riesling, Scheurebe, Welschriesling", 8, 12, 40, 60, DOUX),
        ap(DE, "Eiswein", "Allemagne", LIQUOREUX, "Riesling, Grüner veltliner", 3, 8, 25, 40, DOUX, "Vin de glace"),
        ap(DE, "Grosses Gewächs", "Allemagne", BLANC, "Riesling", 3, 5, 15, 25, BLANC_ALSACE_SEC, "Grosses Gewachs", "Grosse Lage"),
        ap(DE, "Sekt", "Allemagne", EFFERVESCENT, "Riesling, Pinot", 0, 0, 2, 3, BULLES, "Deutscher Sekt", "Winzersekt", "Sekt b.A."),
    )

    private fun autriche() = listOf(
        ap(AT, "Wachau", "Basse-Autriche", BLANC, "Grüner veltliner, Riesling", 2, 3, 10, 18, BLANC_MINERAL, "Smaragd", "Federspiel"),
        ap(AT, "Kamptal", "Basse-Autriche", BLANC, "Grüner veltliner, Riesling", 1, 3, 8, 15, BLANC_MINERAL),
        ap(AT, "Kremstal", "Basse-Autriche", BLANC, "Grüner veltliner, Riesling", 1, 3, 8, 15, BLANC_MINERAL),
        ap(AT, "Weinviertel", "Basse-Autriche", BLANC, "Grüner veltliner", 0, 1, 4, 7, BLANC_MINERAL),
        ap(AT, "Wiener Gemischter Satz", "Vienne", BLANC, "Grüner veltliner, Riesling, Weissburgunder (complantés)", 0, 1, 3, 5, BLANC_MINERAL, "Gemischter Satz"),
        ap(AT, "Südsteiermark", "Styrie", BLANC, "Sauvignon blanc, Morillon (chardonnay)", 0, 1, 4, 7, BLANC_MINERAL, "Sudsteiermark", "Steiermark", "Styrie"),
        ap(AT, "Burgenland", "Burgenland", ROUGE, "Zweigelt, Blaufränkisch", 1, 2, 6, 10, ROUGE_PINOT_LEGER),
        ap(AT, "Mittelburgenland", "Burgenland", ROUGE, "Blaufränkisch", 2, 4, 10, 15, ROUGE_RHONE_NORD),
        ap(AT, "Leithaberg", "Burgenland", ROUGE, "Blaufränkisch", 2, 4, 10, 15, ROUGE_RHONE_NORD),
        ap(AT, "Neusiedlersee", "Burgenland", ROUGE, "Zweigelt", 1, 2, 5, 8, ROUGE_PINOT_LEGER),
        ap(AT, "Carnuntum", "Basse-Autriche", ROUGE, "Zweigelt, Blaufränkisch", 1, 2, 6, 10, ROUGE_PINOT_LEGER),
        ap(AT, "Ruster Ausbruch", "Burgenland", LIQUOREUX, "Furmint, Welschriesling, Chardonnay (botrytisés)", 5, 8, 25, 40, DOUX, "Ausbruch"),
    )

    private fun autres() = listOf(
        // ---------------- Hongrie
        ap(HU, "Tokaji Furmint", "Tokaj", BLANC, "Furmint, Hárslevelű", 1, 2, 6, 10, BLANC_MINERAL, "Tokaji Dry", "Tokaji Száraz"),
        ap(HU, "Tokaji Szamorodni", "Tokaj", LIQUOREUX, "Furmint, Hárslevelű", 2, 4, 15, 25, DOUX, "Szamorodni"),
        ap(HU, "Egri Bikavér", "Eger", ROUGE, "Kékfrankos, Kadarka, Merlot, Cabernet", 2, 3, 8, 12, ROUGE_RHONE_NORD, "Bikavér", "Bikaver", "Bull's Blood", "Eger"),
        ap(HU, "Villány", "Villány", ROUGE, "Cabernet franc, Kékfrankos, Portugieser", 2, 4, 10, 15, ROUGE_BORDEAUX_MERLOT, "Villanyi", "Villany"),
        ap(HU, "Szekszárd", "Szekszárd", ROUGE, "Kadarka, Kékfrankos, Merlot", 1, 2, 6, 10, ROUGE_RHONE_NORD, "Szekszardi", "Szekszard"),
        ap(HU, "Badacsony", "Balaton", BLANC, "Olaszrizling, Kéknyelű, Szürkebarát", 0, 1, 4, 7, BLANC_MINERAL),

        // ---------------- Grèce
        ap(GR, "Naoussa", "Macédoine", ROUGE, "Xinomavro", 4, 6, 15, 25, ROUGE_ITALIE_GARDE, "Naousa"),
        ap(GR, "Amyndeon", "Macédoine", ROUGE, "Xinomavro", 2, 3, 8, 12, ROUGE_ITALIE_GARDE, "Amynteo", "Amyntaio"),
        ap(GR, "Rapsani", "Thessalie", ROUGE, "Xinomavro, Krassato, Stavroto", 3, 5, 12, 18, ROUGE_ITALIE_GARDE),
        ap(GR, "Némée", "Péloponnèse", ROUGE, "Agiorgitiko", 1, 3, 8, 12, SOLAIRE, "Nemea"),
        ap(GR, "Santorin", "Cyclades", BLANC, "Assyrtiko", 1, 3, 10, 15, BLANC_MINERAL, "Santorini"),
        ap(GR, "Vinsanto de Santorin", "Cyclades", LIQUOREUX, "Assyrtiko, Aidani (raisins passerillés)", 5, 10, 30, 50, DOUX, "Vinsanto", "Santorini Vinsanto"),
        ap(GR, "Mantinia", "Péloponnèse", BLANC, "Moschofilero", 0, 0, 2, 4, BLANC_AROMATIQUE, "Mantineia"),
        ap(GR, "Samos", "Égée", LIQUOREUX, "Muscat blanc à petits grains", 0, 1, 10, 20, MUTE, "Muscat de Samos", "Samos Vin Doux", sansAnnee = true),
        ap(GR, "Mavrodaphne de Patras", "Péloponnèse", LIQUOREUX, "Mavrodaphne, Korinthiaki", 3, 5, 20, 30, MUTE, "Mavrodaphne of Patras", "Mavrodafni", sansAnnee = true),
        ap(GR, "Retsina", "Attique", BLANC, "Savatiano, Roditis (résiné)", 0, 0, 1, 2, BLANC_SUD, "Retsina of Attica", sansAnnee = true),

        // ---------------- Suisse
        ap(CH, "Fendant", "Valais", BLANC, "Chasselas", 0, 0, 2, 4, BLANC_MINERAL, "Fendant du Valais"),
        ap(CH, "Dôle du Valais", "Valais", ROUGE, "Pinot noir, Gamay", 0, 1, 3, 5, ROUGE_PINOT_LEGER, "Dole du Valais"),
        ap(CH, "Petite Arvine", "Valais", BLANC, "Petite arvine", 1, 2, 6, 10, BLANC_MINERAL, "Petite Arvine du Valais"),
        ap(CH, "Valais", "Valais", ROUGE, "Pinot noir, Gamay, Cornalin, Humagne rouge, Syrah", 1, 2, 6, 10, ROUGE_PINOT_LEGER, "Valais AOC", "Cornalin", "Humagne Rouge"),
        ap(CH, "Valais", "Valais", BLANC, "Johannisberg (sylvaner), Heida, Amigne", 0, 1, 4, 6, BLANC_MINERAL, "Valais AOC", "Johannisberg", "Heida", "Amigne de Vétroz"),
        ap(CH, "Dézaley", "Vaud", BLANC, "Chasselas", 1, 3, 10, 15, BLANC_MINERAL, "Dezaley", "Dézaley Grand Cru"),
        ap(CH, "Lavaux", "Vaud", BLANC, "Chasselas", 0, 1, 4, 7, BLANC_MINERAL, "Epesses", "Saint-Saphorin", "Calamin"),
        ap(CH, "Chablais", "Vaud", BLANC, "Chasselas", 0, 1, 3, 5, BLANC_MINERAL, "Yvorne"),
        ap(CH, "Neuchâtel", "Neuchâtel", ROUGE, "Pinot noir", 1, 2, 5, 8, ROUGE_PINOT_LEGER, "Neuchatel"),
        ap(CH, "Neuchâtel", "Neuchâtel", ROSE, "Pinot noir", 0, 0, 1, 2, ROSE_SEC, "Oeil de Perdrix", "Œil-de-Perdrix"),
        ap(CH, "Neuchâtel", "Neuchâtel", BLANC, "Chasselas", 0, 0, 2, 3, BLANC_MINERAL, "Neuchatel"),
        ap(CH, "Ticino", "Tessin", ROUGE, "Merlot", 1, 2, 6, 10, ROUGE_BORDEAUX_MERLOT, "Merlot del Ticino", "Tessin"),

        // ---------------- Europe centrale et orientale, Méditerranée, nord
        ap("Slovénie", "Goriška Brda", "Primorska", BLANC, "Rebula (ribolla), Friulano, Chardonnay", 1, 2, 5, 8, BLANC_MINERAL, "Goriska Brda", "Brda"),
        ap("Croatie", "Dingač", "Dalmatie", ROUGE, "Plavac mali", 3, 5, 12, 18, SOLAIRE, "Dingac"),
        ap("Croatie", "Istrie", "Istrie", BLANC, "Malvazija istarska", 0, 1, 3, 5, BLANC_SUD, "Istra", "Malvazija Istarska"),
        ap("Roumanie", "Dealu Mare", "Munténie", ROUGE, "Fetească neagră, Cabernet, Merlot", 1, 2, 6, 10, SOLAIRE),
        ap("Roumanie", "Cotnari", "Moldavie roumaine", LIQUOREUX, "Grasă de Cotnari, Tămâioasă", 2, 4, 15, 25, DOUX),
        ap("Bulgarie", "Thracian Lowlands", "Thrace", ROUGE, "Mavrud, Cabernet, Merlot", 1, 2, 5, 8, SOLAIRE, "Thracian Valley", "Plaine de Thrace"),
        ap("Chypre", "Commandaria", "Chypre", LIQUOREUX, "Xynisteri, Mavro (raisins passerillés)", 3, 5, 25, 40, MUTE, "Commandaria", sansAnnee = true),
        ap("Luxembourg", "Crémant de Luxembourg", "Moselle luxembourgeoise", EFFERVESCENT, "Riesling, Pinot blanc, Auxerrois, Chardonnay", 0, 1, 3, 5, BULLES, sansAnnee = true),
        ap("Luxembourg", "Moselle luxembourgeoise", "Moselle luxembourgeoise", BLANC, "Riesling, Pinot gris, Auxerrois, Rivaner", 0, 1, 5, 8, BLANC_ALSACE_SEC),
        ap("Royaume-Uni", "Vin effervescent anglais", "Angleterre", EFFERVESCENT, "Chardonnay, Pinot noir, Meunier", 2, 3, 8, 12, BULLES, "English Sparkling Wine", "English Quality Sparkling Wine", "Sussex"),
        ap("Géorgie", "Kakhétie", "Kakhétie", ROUGE, "Saperavi", 2, 3, 8, 15, SOLAIRE, "Kakheti", "Saperavi"),
        ap("Géorgie", "Mukuzani", "Kakhétie", ROUGE, "Saperavi", 3, 4, 10, 15, SOLAIRE),
        ap("Géorgie", "Tsinandali", "Kakhétie", BLANC, "Rkatsiteli, Mtsvane", 0, 1, 4, 6, BLANC_SUD),
    )

    /** Les cinq dénominations de l'AOC Vin de Corse (le nom du lieu suit « Vin de Corse » sur l'étiquette). */
    private fun corse(): List<Appellation> {
        val fr = "France"
        val lieux = listOf("Calvi", "Figari", "Porto-Vecchio", "Sartène", "Coteaux du Cap Corse")
        return lieux.flatMap { lieu ->
            val alias = arrayOf("Corse $lieu", if (lieu == "Coteaux du Cap Corse") lieu else "Vin de Corse - $lieu")
            listOf(
                ap(fr, "Vin de Corse $lieu", "Corse", ROUGE, "Niellucciu, Sciaccarellu, Grenache", 1, 2, 6, 10, ROUGE_RHONE_SUD, *alias),
                ap(fr, "Vin de Corse $lieu", "Corse", ROSE, "Sciaccarellu, Niellucciu, Grenache", 0, 0, 1, 2, ROSE_SEC, *alias),
                ap(fr, "Vin de Corse $lieu", "Corse", BLANC, "Vermentinu", 0, 1, 3, 5, BLANC_SUD, *alias),
            )
        }
    }
}
