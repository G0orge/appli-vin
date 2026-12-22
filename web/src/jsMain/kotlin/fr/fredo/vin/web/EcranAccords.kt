package fr.fredo.vin.web

import fr.fredo.vin.core.RechercheParPlat
import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

private val degrades = listOf(
    "#4E0F25" to "#7B1E3A", // bordeaux
    "#2B2627" to "#4A4244", // anthracite
    "#2F3A22" to "#55633C", // olive
    "#1B2A3D" to "#34506F", // bleu nuit
    "#5A3D12" to "#8F6A2A", // ocre
    "#35182F" to "#5E3356", // prune
)

fun ecranAccords(contenu: HTMLElement) {
    // En-tête épuré : grand titre à empattements, filet doré, recherche arrondie (comme sur Android).
    val tete = contenu.add("div", "tete-accords")
    tete.add("span", "filet")
    tete.add("h2", "serif titre-accords", "Quel vin pour ton plat ?")
    val boite = tete.add("label", "recherche haute")
    boite.add("span", "recherche-icone") { innerHTML = Icones.LOUPE }
    val input = document.createElement("input") as HTMLInputElement
    input.type = "search"
    input.placeholder = "Un plat, un ingrédient : gigot, huîtres…"
    input.value = App.plat
    boite.appendChild(input)
    val zone = contenu.add("div", "pile")
    fun remplir() { zone.vider(); resultats(zone, input) }
    input.addEventListener("input", { App.plat = input.value; remplir() })
    remplir()
}

private fun resultats(zone: HTMLElement, input: HTMLInputElement) {
    val annee = App.annee
    if (App.plat.isBlank()) {
        // Un carrousel horizontal de grandes tuiles photo par famille de plats.
        RechercheParPlat.categories.groupBy { it.groupe }.forEach { (groupe, cats) ->
            zone.add("h3", "serif groupe-plats", groupe)
            val rang = zone.add("div", "carrousel")
            cats.forEach { cat ->
                val i = RechercheParPlat.categories.indexOf(cat)
                val (a, b) = degrades[i % degrades.size]
                val conseil = RechercheParPlat.chercher(cat.terme, emptyList(), annee).styles
                    .flatMap { it.appellations }.map { it.nom }.distinct().take(2).joinToString(" · ")
                rang.add("button", "tuile") {
                    setAttribute("type", "button")
                    style.background = "linear-gradient(135deg, $a, $b)"
                    add("span", "tuile-initiale", cat.libelle.take(1))
                    // Photo du plat (dossier plats/, même nom que sur Android) ; sans photo, le fond profond reste.
                    add("img", "tuile-photo") {
                        setAttribute("src", "plats/${cat.terme.replace(' ', '_')}.jpg")
                        setAttribute("alt", ""); setAttribute("loading", "lazy")
                        addEventListener("error", { remove() })
                    }
                    add("span", "tuile-voile")
                    add("span", "filet")
                    add("span", "tuile-titre", cat.libelle)
                    if (conseil.isNotBlank()) add("span", "tuile-conseil", conseil)
                    clic {
                        App.plat = cat.terme
                        input.value = cat.terme
                        zone.vider(); resultats(zone, input)
                    }
                }
            }
        }
        return
    }
    val r = RechercheParPlat.chercher(App.plat, App.cave, annee)
    if (r.styles.isEmpty()) {
        zone.add("p", null, "Je ne connais pas ce plat. Essaie avec l'ingrédient principal : bœuf, poisson, fromage, chocolat…")
        return
    }
    // Le principe de l'accord, comme l'expliquerait un sommelier.
    r.familles.filter { it.conseil.isNotBlank() }.forEach { fam ->
        zone.add("div", "conseil") {
            add("span", "filet")
            add("h3", "serif", fam.nom)
            add("p", null, fam.conseil)
        }
    }
    zone.add("h3", "section", "Dans ta cave")
    // Pas de vin idéal : à défaut, les bouteilles de la cave les plus proches des styles conseillés.
    val proposees = r.dansLaCave.ifEmpty { r.aDefaut }
    if (r.dansLaCave.isEmpty()) zone.add("p", null,
        if (r.aDefaut.isNotEmpty()) "Aucune bouteille de ta cave n'est idéale. À défaut, voici celles qui s'en rapprochent le plus :"
        else "Aucune bouteille de ta cave ne correspond. Voici quoi acheter :")
    proposees.forEach { b ->
        val c = b.conseil(annee)
        zone.add("article", "vin-court") {
            style.borderLeftColor = couleurForteVin(b.couleur)
            miniature(b.photo, emojiVin(b.couleur))
            add("div", "vin-texte") {
                add("div", "gras", b.titre)
                add("div", "petit", listOfNotNull(b.appellation?.libelle, b.millesime?.toString()).joinToString(" · "))
                emplacement(b.rangement)
                add("div", "vin-pastilles") {
                    c?.let { pastille(it.statut, it.anneesAAttendre) }
                    b.noteSur100?.let { noteSur100(it) }
                }
            }
            add("b", "quantite-court", "× ${b.quantite}")
            ouvrable(b.titre) { App.ouvrir(b, depuis = Ecran.Accords) }
        }
    }
    zone.add("h3", "section", "Les vins conseillés")
    r.styles.take(4).forEach { sc ->
        zone.carte(sc.style.nom) {
            add("p", "petit", sc.pourquoi)
            add("p", null, "Par exemple : " + sc.appellations.joinToString(", ") { it.nom })
            add("p", "petit", "Service : ${sc.style.temperature} °C · ${sc.style.carafage}")
            val autres = sc.style.accords.map { it.plat }.filter { it !in sc.pourquoi }.take(4)
            if (autres.isNotEmpty()) add("p", "petit discret", "Ce vin va aussi avec : ${autres.joinToString(" · ")}")
        }
    }
}

fun ecranLecture(contenu: HTMLElement, e: Ecran.Lecture) {
    contenu.add("div", "centre") {
        add("img", "apercu") { setAttribute("src", e.apercu); setAttribute("alt", "") }
        add("div", "roue")
        add("p", "lecture-message", e.message)
        add("p", "petit discret", "Tout se passe sur ton téléphone, sans Internet.")
    }
}

fun ecranPhotoSuivante(contenu: HTMLElement, e: Ecran.PhotoSuivante) {
    val autreCote = e.numero == 2
    contenu.add("div", "centre") {
        add("img", "apercu") { setAttribute("src", e.apercu); setAttribute("alt", "") }
        add("p", "gras", if (autreCote) "Photo 1 lue ✓" else "Photos 1 et 2 lues ✓")
        add("p", null,
            if (autreCote) "Sur une bouteille ronde, le nom est souvent coupé. Tourne un peu la bouteille et photographie " +
                "l'autre côté de l'étiquette : je recolle les deux morceaux pour retrouver le nom complet."
            else "Dernière photo, facultative : la contre-étiquette (au dos). Elle donne souvent le domaine, " +
                "l'appellation, le degré et le millésime en clair.")
        bouton(if (autreCote) "Photo 2 : l'autre côté de l'étiquette" else "Photo 3 : la contre-étiquette", "btn plein large") {
            App.choisirPhoto(true) { App.completer(e, it) }
        }
        bouton("Choisir la photo dans la photothèque", "btn large") { App.choisirPhoto(false) { App.completer(e, it) } }
        bouton(if (autreCote) "Continuer avec une seule photo" else "Terminer sans contre-étiquette", "btn texte") { App.completer(e, null) }
    }
}
