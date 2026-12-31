package fr.fredo.vin.web

import fr.fredo.vin.core.AVerifier
import fr.fredo.vin.core.RechercheInternet
import fr.fredo.vin.core.Appellation
import fr.fredo.vin.core.BaseAppellations
import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import fr.fredo.vin.core.ConseilGarde
import fr.fredo.vin.core.CoteChalonnaise
import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.DegustationsRvf
import fr.fredo.vin.core.GrandsCrusAlsace
import fr.fredo.vin.core.Domaines
import fr.fredo.vin.core.Garde
import fr.fredo.vin.core.PrixPrimeurs
import fr.fredo.vin.core.StatutGarde
import fr.fredo.vin.core.gout
import fr.fredo.vin.core.robeAttendue
import fr.fredo.vin.core.aVerifier
import fr.fredo.vin.core.cepagesReconnus
import fr.fredo.vin.core.degreOuBase
import fr.fredo.vin.core.nomApresRelecture
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import kotlin.js.Date

/** Fiche d'une bouteille en cours d'affichage ou d'édition (équivalent des « remember » de la fiche Android). */
class EtatFiche(val bouteille: BouteilleCave, val nouvelle: Boolean, val jpeg: Blob? = null, var autresNoms: List<String> = emptyList(),
                var aVerifier: AVerifier = AVerifier()) {
    var producteur = bouteille.producteur
    var appellation: Appellation? = bouteille.appellation
    var millesime = bouteille.millesime?.toString().orEmpty()
    var quantite = bouteille.quantite
    var note = bouteille.note
    var cepagesPerso = bouteille.cepagesPerso
    var vinification = bouteille.vinification
    var recompenses = bouteille.recompenses
    var degre = bouteille.degre
    var contenance = bouteille.contenance
    var secondVin = bouteille.secondVin
    var noteSur100 = bouteille.noteSur100?.toString().orEmpty()
    var boireDes = bouteille.boireDes?.toString().orEmpty()
    var boireAvant = bouteille.boireAvant?.toString().orEmpty()
    var emplacement = bouteille.emplacement
    var notesDomaine = bouteille.notesDomaine
    var couleurPerso = bouteille.couleurPerso
    var texteLu = bouteille.texteLu
    /** Fiche verrouillée par défaut ; une nouvelle bouteille s'ouvre directement en édition. */
    var edition = nouvelle
    /** Photo qui remplacera l'actuelle à l'enregistrement. */
    var photoChoisie: Blob? = null
    var info: String? = null
    var lectureEnCours = false
    var texteVisible = false

    val couleurVin: Couleur? get() = couleurPerso ?: appellation?.couleur
    val annee: Int? get() = millesime.toIntOrNull()?.takeIf { it in 1900..App.annee }

    /** La bouteille telle qu'elle est saisie à l'écran (sert à l'enregistrement et au calcul de garde). */
    fun aEnregistrer() = bouteille.copy(
        producteur = producteur.trim(), appellationId = appellation?.id,
        millesime = annee, quantite = quantite, note = note.trim(),
        cepagesPerso = cepagesPerso.trim(), vinification = vinification.trim(),
        recompenses = recompenses.trim(), degre = degre.trim(), contenance = contenance.trim(),
        notesDomaine = notesDomaine.trim(), couleurPerso = couleurPerso, texteLu = texteLu,
        secondVin = secondVin,
        noteSur100 = noteSur100.toIntOrNull()?.coerceIn(0, 100),
        boireDes = boireDes.toIntOrNull()?.takeIf { it in 1900..2200 },
        boireAvant = boireAvant.toIntOrNull()?.takeIf { it in 1900..2200 },
        emplacement = emplacement.trim(),
    )

    private val auDepart = aEnregistrer()

    /** Saisie en cours : photo scannée ou choisie, ou un champ différent de ce qu'il était à l'ouverture. */
    val saisieNonEnregistree: Boolean
        get() = edition && ((nouvelle && jpeg != null) || photoChoisie != null || aEnregistrer() != auDepart)

    fun enregistrer() {
        if (!App.caveLue()) return
        val b = aEnregistrer()
        val d = if (nouvelle) Cave.doublon(App.cave, b) else null
        if (d == null) { enregistrerPuisProposer(b); return }
        dialogue("Déjà dans ta cave",
            "« ${d.titre} » ${listOfNotNull(d.appellation?.libelle, d.millesime?.toString()).joinToString(" · ")} " +
                "est déjà en cave (${d.quantite} ${pluriel(d.quantite, "bouteille")}). Tu l'as peut-être déjà scannée.") { fermer ->
            bouton("Ajouter ${maxOf(1, quantite)} à la quantité", "btn plein large") {
                fermer()
                App.mettreAJour(App.cave.map { if (it.id == d.id) Cave.ajouterADoublon(it, quantite, emplacement) else it })
                App.aller(Ecran.Fiche(EtatFiche(App.cave.first { it.id == d.id }, nouvelle = false)))
            }
            bouton("C'est un autre vin : créer une fiche", "btn large") { fermer(); enregistrerPuisProposer(b) }
            bouton("Annuler l'ajout", "btn texte") { fermer(); App.allerALaCave() }
        }
    }

    /** Infos du domaine modifiées : on propose de les recopier sur les autres vins du même domaine. */
    private fun enregistrerPuisProposer(b: BouteilleCave) {
        val modifiees = nouvelle || b.notesDomaine != bouteille.notesDomaine.trim()
        val cibles = if (modifiees) Domaines.aRecopier(App.cave, b) else emptyList()
        if (cibles.isEmpty()) { sauver(b); return }
        val choisis = cibles.map { it.id }.toMutableSet()
        dialogue("Infos du domaine", "Recopier ce que tu as noté sur le domaine dans ses autres vins ?") { fermer ->
            lateinit var recopier: HTMLElement
            fun libelleBouton() { recopier.textContent = if (choisis.size > 1) "Recopier sur ${choisis.size} vins" else "Recopier" }
            cibles.forEach { c ->
                add("label", "case-vin") {
                    val coche = add("input") as HTMLInputElement
                    coche.type = "checkbox"; coche.checked = true
                    coche.addEventListener("change", {
                        if (coche.checked) choisis += c.id else choisis -= c.id
                        libelleBouton(); (recopier as org.w3c.dom.HTMLButtonElement).disabled = choisis.isEmpty()
                    })
                    add("span") {
                        add("span", null, libelleVin(c))
                        if (c.notesDomaine.isNotBlank()) add("span", "petit discret bloc", "Remplace ce qui y est noté")
                    }
                }
            }
            recopier = bouton("", "btn plein large") { fermer(); sauver(b, choisis.toSet()) }
            libelleBouton()
            bouton("Seulement ce vin", "btn texte") { fermer(); sauver(b) }
        }
    }

    private fun sauver(modifiee: BouteilleCave, recopierDomaineSur: Set<String> = emptySet()) {
        portee.launch {
            var b = modifiee
            val photo = photoChoisie ?: jpeg.takeIf { nouvelle }
            if (photo != null) {
                // Nom unique à chaque enregistrement, comme sur Android.
                val nom = "${b.id}_${Date.now().toLong()}.jpg"
                Stockage.enregistrerPhoto(nom, photo)
                Stockage.supprimerPhoto(bouteille.photo)
                Photos.oublier(bouteille.photo)
                b = b.copy(photo = nom)
            }
            val existe = App.cave.any { it.id == b.id }
            val avecCeVin = if (existe) App.cave.map { if (it.id == b.id) b else it } else App.cave + b
            App.mettreAJour(Domaines.recopier(avecCeVin, b, recopierDomaineSur))
            // Bouteille modifiée : retour à sa fiche, verrouillée. Nouvelle bouteille : retour à la cave.
            if (existe) App.aller(Ecran.Fiche(EtatFiche(App.cave.first { it.id == b.id }, nouvelle = false))) else App.allerALaCave()
        }
    }
}

fun ecranFiche(contenu: HTMLElement, f: EtatFiche) {
    val annee = App.annee
    contenu.classList.add("fiche")

    // ---- Photo (toucher pour agrandir)
    val apercu = contenu.add("div", "fiche-photo")
    fun montrer(url: String?) {
        apercu.vider()
        if (url == null) { apercu.style.display = "none"; return }
        apercu.style.display = ""
        apercu.add("img") { (this as HTMLImageElement).src = url; setAttribute("alt", "Photo de l'étiquette") }
        apercu.add("span", "loupe", "Toucher pour agrandir")
        apercu.clic { zoom(url) }
    }
    val blob = f.photoChoisie ?: f.jpeg
    if (blob != null) montrer(URL.createObjectURL(blob)) else portee.launch { montrer(Photos.url(f.bouteille.photo)) }

    if (f.edition) {
        edition(contenu, f)
        texteLu(contenu, f)
        return
    }
    contenu.add("div", "fiche-entete") {
        add("div") {
            add("h2", null, f.producteur.ifBlank { f.appellation?.nom ?: "Vin sans nom" })
            add("p", null, listOfNotNull(f.appellation?.libelle, f.annee?.toString()).joinToString(" · "))
            add("p", "petit", "${f.quantite} ${pluriel(f.quantite, "bouteille")} en cave")
        }
        f.noteSur100.toIntOrNull()?.let { noteSur100(it, grande = true) }
    }
    if (f.bouteille.quantite > 0) ligneEmplacement(contenu, f.bouteille)
    if (f.bouteille.quantite > 0) lienCave3D(contenu, f.bouteille)
    if (f.bouteille.quantite > 0) contenu.bouton("Sortir une bouteille de la cave", "btn plein large") { dialogueSortie(f.bouteille) }

    // Exactement le calcul de la cave (BouteilleCave.conseil), appliqué à la fiche telle qu'elle est saisie.
    val enCours = f.aEnregistrer()
    val conseil = enCours.conseil(annee)
    conseil?.let { resumeGarde(contenu, it) }
    // Qualité de l'année (sauf si une fenêtre de garde a été saisie à la main, qui l'emporte).
    if (enCours.boireDes == null || enCours.boireAvant == null) {
        enCours.infoMillesime?.let { contenu.add("p", "petit discret", it.phrase) }
    }
    val conseilsRvf = DegustationsRvf.conseils(enCours)
    conseilsRvf?.garde?.let { contenu.add("p", "petit discret", "${conseilsRvf.sujet} : $it D'après ${conseilsRvf.source}.") }
    PrixPrimeurs.phrase(enCours)?.let { contenu.add("p", "petit discret", it) }
    conseil?.let { courbeApogee(contenu, it, f.annee ?: enCours.boireDes ?: annee, annee) }

    carteDegustations(contenu, f.bouteille)

    // ---- Rubriques repliables, sur le modèle des fiches de vin des guides.
    val ap = f.appellation
    val evolue = conseil?.statut in setOf(StatutGarde.APOGEE, StatutGarde.DECLIN, StatutGarde.PASSE)
    val couleurVin = f.couleurVin
    val styleVin = enCours.style

    contenu.carte("Les détails", ouverteAuDepart = false) {
        add("h4", null, "Le vin")
        if (ap != null) {
            add("p", null, "${ap.nom} ${(couleurVin ?: ap.couleur).libelle.lowercase()} (${ap.region}). ${styleVin?.nom}. ${styleVin?.gout?.bouche.orEmpty()}")
            (GrandsCrusAlsace.presentation(enCours) ?: CoteChalonnaise.presentation(enCours))?.let { add("p", null, it) }
            conseil?.let { add("p", "petit", it.explication) }
        } else add("p", "petit", "Choisis l'appellation pour obtenir la description.")
        add("h4", null, "La vinification")
        texteOuVide(f.vinification)
        add("h4", null, "Récompenses")
        texteOuVide(f.recompenses)
        add("h4", null, "Note perso")
        texteOuVide(f.note)
    }

    contenu.carte("La fiche technique", ouverteAuDepart = true) {
        val lignes = listOf(
            "Millésime" to (f.annee?.toString() ?: "—"),
            "Pays" to (ap?.pays ?: "—"),
            "Région" to (ap?.region ?: "—"),
            "Type" to (styleVin?.nom ?: "—"),
            "Couleur" to (couleurVin?.libelle ?: "—"),
            "Appellation" to (ap?.nom ?: "—"),
            "Cépage" to f.cepagesPerso.ifBlank { ap?.composition ?: "—" },
            "Température" to (styleVin?.let { "À servir entre ${it.temperature.replace("-", " et ")} °C" } ?: "—"),
            "Carafage" to (styleVin?.carafage ?: "—"),
            "Garde" to (conseil?.let { c ->
                if (c.boireAPartirDe != null && c.boireAvant != null) "De ${c.boireAPartirDe} à ${c.boireAvant} (idéal ${c.apogee?.first}–${c.apogee?.last})"
                else "${ap?.debut}–${ap?.fin} ans après le millésime"
            } ?: "—"),
            "Degré alcoolique" to f.degre.ifBlank { "—" },
            "Contenance" to f.contenance.ifBlank { "—" },
        )
        lignes.forEachIndexed { i, (l, v) ->
            add("div", if (i % 2 == 1) "technique impaire" else "technique") {
                add("span", "technique-libelle", "• $l")
                add("span", null, v)
            }
        }
    }

    if (ap != null && styleVin != null) {
        val gout = styleVin.gout
        contenu.carte("La dégustation", ouverteAuDepart = false) {
            add("h4", null, "L'œil")
            add("p", null, robeAttendue(couleurVin ?: ap.couleur, evolue, styleVin))
            if (gout != null) {
                add("h4", null, "Le nez")
                add("p", null,
                    if (evolue && gout.evolue.any { it != "—" }) "Avec l'âge : ${gout.evolue.joinToString(", ")}. Encore un peu de ${gout.jeune.take(2).joinToString(" et ")}."
                    else "Jeune : ${gout.jeune.joinToString(", ")}." +
                        (if (gout.evolue.any { it != "—" }) " Avec l'âge viendront : ${gout.evolue.joinToString(", ")}." else ""))
                add("h4", null, "La bouche")
                add("p", null, gout.bouche)
            }
            add("p", "petit", "Description typique de l'appellation, pas propre à ce domaine.")
        }
        contenu.carte("Les accords mets et vins", ouverteAuDepart = false) {
            if (conseilsRvf != null && conseilsRvf.accords.isNotEmpty()) {
                add("h4", null, "Pour cette cuvée")
                conseilsRvf.accords.forEach { add("p", "gras", "• $it") }
                add("p", "petit", "D'après ${conseilsRvf.source}.")
                add("h4", null, "Pour ce type de vin")
            }
            styleVin.accords.forEach {
                add("p", "gras", "• ${it.plat}")
                add("p", "petit", it.pourquoi)
            }
            if (styleVin.aEviter.isNotEmpty()) add("p", "petit", "À éviter : ${styleVin.aEviter.joinToString(", ")}")
        }
    }

    val ceVin = f.bouteille.copy(producteur = f.producteur)
    val autresDuDomaine = Domaines.autresVins(App.cave, ceVin)
    val dejaNote = Domaines.infosConnues(App.cave, ceVin)
    contenu.carte("Le domaine", ouverteAuDepart = false) {
        add("p", "gras", f.producteur.ifBlank { "Domaine non renseigné" })
        if (f.notesDomaine.isBlank() && dejaNote != null) {
            // Rien de noté sur ce vin, mais le domaine est déjà décrit sur un autre de ses vins.
            add("p", null, dejaNote.notesDomaine)
            add("p", "petit discret", "Noté sur « ${libelleVin(dejaNote)} »")
        } else texteOuVide(f.notesDomaine)
        if (autresDuDomaine.isNotEmpty()) {
            add("p", "petit discret", "Autres vins du domaine dans ta cave")
            autresDuDomaine.forEach { add("p", "petit", "• ${libelleVin(it)}") }
        }
    }

    // Recherche sur Internet : la page de résultats s'ouvre dans un nouvel onglet. L'appli ne lit aucun site elle-même.
    val texteInternet = RechercheInternet.texteBouteille(f.producteur, ap?.nom, f.millesime)
    if (texteInternet.isNotBlank()) contenu.carte("Sur Internet", ouverteAuDepart = false) {
        add("p", "petit", "Avis, notes, cote et prix pour « $texteInternet ».")
        add("div", "grille-liens") {
            RechercheInternet.pourBouteille(texteInternet).forEach { lien ->
                add("a", "btn", lien.libelle) {
                    setAttribute("href", lien.url); setAttribute("target", "_blank"); setAttribute("rel", "noopener")
                }
            }
        }
    }

    // Contenant et service, en bas de chaque fiche.
    Garde.service(f.contenance)?.let { (verres, personnes) ->
        contenu.add("div", "service") {
            add("span", "rond grand", f.contenance.substringBefore(" ").substringBefore(","))
            add("div") {
                add("p", "gras", "${Garde.nomContenance(f.contenance)} · ${f.contenance}")
                add("p", "discret", "Environ $verres verres, de quoi servir $personnes ${pluriel(personnes, "personne")} à table")
            }
        }
    }

    contenu.bouton("Modifier la fiche", "btn large") { f.edition = true; App.rafraichir() }
    texteLu(contenu, f)
}

private fun texteLu(contenu: HTMLElement, f: EtatFiche) {
    if (f.texteLu.isBlank()) return
    contenu.bouton(if (f.texteVisible) "Masquer le texte lu" else "Voir le texte lu sur l'étiquette", "btn texte") {
        f.texteVisible = !f.texteVisible; App.rafraichir()
    }
    if (f.texteVisible) contenu.add("p", "petit texte-lu", f.texteLu)
}

/** Formulaire court, en quatre blocs : le vin, la garde, mes notes, et le reste replié. */
private fun edition(contenu: HTMLElement, f: EtatFiche) {
    contenu.add("div", "puces centrees") {
        puce("Reprendre la photo", false) { App.choisirPhoto(true) { nouvellePhoto(f, it) } }
        puce("Photothèque", false) { App.choisirPhoto(false) { nouvellePhoto(f, it) } }
        if (f.photoChoisie != null) puce("Photo d'origine", false) { f.photoChoisie = null; App.rafraichir() }
        puce(if (f.lectureEnCours) "Lecture en cours…" else "Relancer l'identification", false) {
            if (!f.lectureEnCours) choisirRelecture(f)
        }
    }
    f.info?.let { contenu.add("p", "erreur", it) }
    if (f.nouvelle && f.jpeg != null) {
        contenu.add("p", null, if (f.appellation == null) "Je n'ai pas reconnu l'appellation. Choisis-la ci-dessous, ou touche « Relancer l'identification » pour reprendre une photo."
            else "Vérifie ce que j'ai lu et corrige si besoin.")
    }
    f.aVerifier.phrase(f.couleurVin, f.degre, f.cepagesPerso, f.appellation)?.let { contenu.add("p", "bandeau-edition", it) }

    contenu.carte("Le vin") {
        champ("Domaine / château / cuvée", f.producteur) { f.producteur = it }
        if (f.autresNoms.isNotEmpty()) {
            add("p", "petit", "Autres noms lus sur l'étiquette (touche pour choisir) :")
            add("div", "puces") { f.autresNoms.forEach { nom -> puce(nom, false) { f.producteur = nom; App.rafraichir() } } }
        }
        choixAppellation(this, f.appellation) { f.appellation = it; f.couleurPerso = null; App.rafraichir() }
        add("p", "champ-libelle", "Couleur")
        add("div", "puces") {
            Couleur.entries.forEach { c ->
                puce(c.libelle, f.couleurVin == c, fondCouleurVin(c), couleurForteVin(c)) {
                    // Même appellation dans la bonne couleur si elle existe (garde et accords justes),
                    // sinon on garde l'appellation et on corrige seulement la couleur.
                    val variante = f.appellation?.let { BaseAppellations.enCouleur(it, c) }
                    if (variante != null) { f.appellation = variante; f.couleurPerso = null }
                    else f.couleurPerso = if (f.appellation?.couleur == c) null else c
                    App.rafraichir()
                }
            }
        }
        champ("Millésime", f.millesime, numerique = true, surFin = { App.rafraichir() }) { f.millesime = it.filter(Char::isDigit).take(4) }
        add("div", "quantite") {
            add("span", null, "Nombre de bouteilles")
            boutonCompteur("−", "Une bouteille de moins") { if (f.quantite > 0) f.quantite--; App.rafraichir() }
            add("b", null, "${f.quantite}")
            boutonCompteur("+", "Une bouteille de plus") { f.quantite++; App.rafraichir() }
        }
        champEmplacement(f.emplacement) { f.emplacement = it }
        add("p", "champ-libelle", "Contenant")
        add("div", "puces") {
            Garde.contenances.sortedBy { it != "75 cl" }.forEach { c ->
                puce(if (c == "75 cl") c else "$c · ${Garde.nomContenance(c)}", f.contenance == c) { f.contenance = c; App.rafraichir() }
            }
        }
    }

    contenu.carte("La garde") {
        val c = f.aEnregistrer().conseil(App.annee)
        add("p", null, if (c?.boireAPartirDe != null && c.boireAvant != null)
            "À boire de ${c.boireAPartirDe} à ${c.boireAvant}, idéalement ${c.apogee?.first}–${c.apogee?.last}."
        else "Choisis l'appellation et le millésime pour obtenir une estimation.")
        val fc = Garde.facteurContenance(f.contenance)
        if (f.contenance in Garde.contenances && fc != 1.0) add("p", "petit discret",
            if (fc > 1) "Un grand format vieillit plus lentement : la garde est allongée."
            else "Une petite bouteille évolue plus vite : la garde est raccourcie.")
        add("div", "puces") {
            puce(if (f.secondVin) "✓ Second vin du château (garde plus courte)" else "Second vin du château ?", f.secondVin) {
                f.secondVin = !f.secondVin; App.rafraichir()
            }
        }
        add("p", "petit discret", "Une autre date en tête (guide, caviste, RVF…) ? Elle remplace l'estimation. Une seule des deux années suffit.")
        add("div", "deux-champs") {
            champ("Prêt dès (année)", f.boireDes, numerique = true, surFin = { App.rafraichir() }) { f.boireDes = it.filter(Char::isDigit).take(4) }
            champ("À boire avant", f.boireAvant, numerique = true, surFin = { App.rafraichir() }) { f.boireAvant = it.filter(Char::isDigit).take(4) }
        }
    }

    contenu.carte("Mes notes") {
        champ("Ma note (sur 100)", f.noteSur100, numerique = true) { s ->
            f.noteSur100 = s.filter(Char::isDigit).take(3).let { t -> if ((t.toIntOrNull() ?: 0) > 100) "100" else t }
        }
        zoneLibelle("Note perso", f.note, "Occasion, souvenir, avec qui…") { f.note = it }
    }

    // Ouvert d'office quand le degré ou les cépages viennent de la base : c'est là qu'ils se corrigent.
    val aCorriger = f.aVerifier.phrase(null, f.degre, f.cepagesPerso) != null
    contenu.carte("Plus de détails", ouverteAuDepart = aCorriger) {
        champ("Degré (ex. 13,5 %)", f.degre) { f.degre = it }
        champ("Cépages exacts de ma bouteille", f.cepagesPerso) { f.cepagesPerso = it }
        zoneLibelle("Vinification", f.vinification, "Ex. vendanges manuelles, élevage 12 mois en fût…") { f.vinification = it }
        zoneLibelle("Récompenses", f.recompenses, "Ex. 94/100 RVF, 1 étoile Guide RVF…") { f.recompenses = it }
        var reprendre: HTMLElement? = null
        zoneLibelle("Le domaine", f.notesDomaine, "Ce que tu sais du domaine : terroir, vigneron, étoiles…") {
            f.notesDomaine = it
            // Le bouton « Reprendre » n'a de sens que tant que rien n'est saisi.
            reprendre?.style?.display = if (it.isBlank()) "" else "none"
        }
        val dejaNote = Domaines.infosConnues(App.cave, f.bouteille.copy(producteur = f.producteur))
        if (f.notesDomaine.isBlank() && dejaNote != null) {
            reprendre = bouton("Reprendre les infos notées sur « ${libelleVin(dejaNote)} »", "btn large") {
                f.notesDomaine = dejaNote.notesDomaine; App.rafraichir()
            }
        }
    }

    contenu.bouton("Annuler les modifications", "btn large") {
        if (f.nouvelle) App.allerALaCave() else App.aller(Ecran.Fiche(EtatFiche(f.bouteille, nouvelle = false)))
    }
    if (!f.nouvelle) contenu.bouton("Retirer de la cave", "btn texte danger large") {
        dialogue("Retirer ce vin ?", "La fiche et la photo seront supprimées. Pour noter une bouteille bue, utilise plutôt « − ».") { fermer ->
            bouton("Retirer", "btn plein danger") { fermer(); App.supprimer(f.bouteille) }
            bouton("Annuler", "btn texte") { fermer() }
        }
    }
}

private fun choisirRelecture(f: EtatFiche) {
    dialogue("Relancer l'identification",
        "Le domaine, l'appellation, la couleur et le millésime seront relus. Tu pourras encore corriger avant d'enregistrer.") { fermer ->
        bouton("Nouvelle photo de l'étiquette", "btn plein large") { fermer(); App.choisirPhoto(true) { reidentifier(f, it) } }
        bouton("Depuis une photo", "btn large") { fermer(); App.choisirPhoto(false) { reidentifier(f, it) } }
        bouton("↻  Relire l'étiquette déjà scannée", "btn large") { fermer(); reidentifier(f, null) }
        bouton("Annuler", "btn texte") { fermer() }
    }
}

private fun HTMLElement.zoneLibelle(libelle: String, valeur: String, exemple: String, change: (String) -> Unit) {
    add("label", "champ") {
        add("span", "champ-libelle", libelle)
        zoneTexte(valeur, exemple, change)
    }
}

private fun nouvellePhoto(f: EtatFiche, fichier: org.w3c.files.File) {
    portee.launch {
        f.info = null
        f.photoChoisie = runCatching { Photos.jpeg(Photos.preparer(fichier)) }.getOrNull()
        if (f.photoChoisie == null) f.info = "Impossible de lire cette photo."
        App.rafraichir()
    }
}

private fun reidentifier(f: EtatFiche, fichier: org.w3c.files.File?) {
    portee.launch {
        f.lectureEnCours = true
        f.info = null
        App.rafraichir()
        try {
            val id = App.reidentifier(f.texteLu, f.photoChoisie ?: f.jpeg ?: f.bouteille.photo?.let { Stockage.photo(it) }, fichier) { f.photoChoisie = it }
            if (id == null) f.info = "Aucun texte à relire : reprends une photo de l'étiquette."
            else {
                f.producteur = id.nomApresRelecture(f.producteur, f.texteLu)
                id.appellation?.let { f.appellation = it; f.couleurPerso = null }
                // Cuvée reconnue : cépages et degré complétés s'ils n'étaient pas déjà saisis.
                if (f.cepagesPerso.isBlank()) f.cepagesPerso = id.cepagesReconnus()
                if (f.degre.isBlank()) f.degre = id.degreOuBase()
                id.millesime?.let { f.millesime = it.toString() }
                if (id.texteLu.isNotBlank()) f.texteLu = id.texteLu
                f.autresNoms = id.autresNoms
                f.aVerifier = id.aVerifier()
                if (id.appellation == null) f.info = "Appellation toujours pas reconnue : choisis-la dans la liste."
            }
        } catch (e: Throwable) {
            f.info = "Lecture impossible (${e.message})."
        } finally {
            f.lectureEnCours = false
            App.rafraichir()
        }
    }
}

/** Champ « Appellation » avec la liste des appellations proches de ce qui est tapé. */
private fun choixAppellation(parent: HTMLElement, actuelle: Appellation?, choix: (Appellation) -> Unit) {
    val bloc = parent.add("div", "choix-appellation")
    val liste = h("div", "suggestions")
    lateinit var input: HTMLInputElement
    fun proposer(saisie: String) {
        liste.vider()
        val suggestions = if (saisie == actuelle?.libelle) BaseAppellations.rechercher(actuelle.nom) else BaseAppellations.rechercher(saisie)
        suggestions.forEach { ap ->
            liste.add("button", "suggestion", "${ap.libelle} · ${ap.region}") {
                setAttribute("type", "button")
                // mousedown/touchstart avant la perte du focus du champ
                addEventListener("pointerdown", { it.preventDefault(); choix(ap) })
            }
        }
        liste.style.display = if (suggestions.isEmpty()) "none" else ""
    }
    input = bloc.champ("Appellation", actuelle?.libelle.orEmpty(), "Tape quelques lettres : Margaux, Chablis…") { proposer(it) }
    input.addEventListener("focus", { proposer(input.value) })
    input.addEventListener("blur", { window.setTimeout({ liste.style.display = "none" }, 200) })
    liste.style.display = "none"
    bloc.appendChild(liste)
}

/** « Domaine Gayda · Pays d'Oc rouge · 2022 », pour citer un vin de la cave. */
private fun libelleVin(b: BouteilleCave): String =
    listOfNotNull(b.titre, b.appellation?.libelle, b.millesime?.toString()).joinToString(" · ")

private fun HTMLElement.texteOuVide(valeur: String) {
    if (valeur.isNotBlank()) add("p", null, valeur) else add("p", "petit discret", "Non renseigné")
}

/** Réponse à la question principale, toujours visible : faut-il l'ouvrir ou attendre ? */
private fun resumeGarde(parent: HTMLElement, c: ConseilGarde) {
    val titre = when (c.statut) {
        StatutGarde.TROP_JEUNE -> "${c.statut.libelle} encore ${c.anneesAAttendre} ${pluriel(c.anneesAAttendre, "an")}"
        StatutGarde.INCONNU -> "Ajoute le millésime pour savoir quand l'ouvrir"
        else -> c.statut.libelle
    }
    parent.add("div", "resume-garde") {
        add("span", "resume-point") { style.background = couleurStatut(c.statut) }
        add("div") {
            add("p", "gras", titre)
            if (c.boireAPartirDe != null && c.boireAvant != null) {
                add("p", null, "À boire de ${c.boireAPartirDe} à ${c.boireAvant}, idéalement ${c.apogee?.first}–${c.apogee?.last}")
            }
        }
    }
}

/** Photo en plein écran : toucher deux fois pour agrandir, glisser pour se déplacer. */
private fun zoom(url: String) {
    val voile = h("div", "zoom")
    val cadre = voile.add("div", "zoom-cadre")
    val img = cadre.add("img") { (this as HTMLImageElement).src = url } as HTMLImageElement
    var grand = false
    cadre.addEventListener("dblclick", { ev ->
        grand = !grand
        img.classList.toggle("grand", grand)
        ev.preventDefault()
    })
    voile.add("button", "zoom-fermer", "✕ Fermer") { setAttribute("type", "button"); clic { voile.remove() } }
    voile.add("p", "zoom-aide", "Touche deux fois pour agrandir · pince pour zoomer")
    document.body!!.appendChild(voile)
}
