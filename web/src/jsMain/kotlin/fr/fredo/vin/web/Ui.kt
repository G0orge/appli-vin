package fr.fredo.vin.web

import fr.fredo.vin.core.Couleur
import fr.fredo.vin.core.StatutGarde
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLImageElement

val portee = MainScope()

// ---------------------------------------------------------------- Couleurs (mêmes valeurs que Theme.kt d'Android)

const val ENCRE = "#1F1A1C"
const val OR = "#D4A84B"

fun fondCouleurVin(c: Couleur?): String = when (c) {
    Couleur.ROUGE -> "#F7DCE2"
    Couleur.BLANC -> "#FCF4D2"
    Couleur.ROSE -> "#FFE8F0"
    Couleur.EFFERVESCENT -> "#E2F0F5"
    Couleur.LIQUOREUX -> "#FBE5C4"
    null -> "#F4ECE8"
}

fun couleurForteVin(c: Couleur?): String = when (c) {
    Couleur.ROUGE -> "#9B1B3F"
    Couleur.BLANC -> "#E0B72E"
    Couleur.ROSE -> "#F0789E"
    Couleur.EFFERVESCENT -> "#4AA3C4"
    Couleur.LIQUOREUX -> "#E08A1E"
    null -> "#B59AA1"
}

/** Couleur d'une phase : la même dans les pastilles, la courbe de la fiche et les Statistiques. */
fun couleurStatut(s: StatutGarde): String = when (s) {
    StatutGarde.TROP_JEUNE -> "#5B7DB1"
    StatutGarde.BUVABLE -> "#4E8B4E"
    StatutGarde.APOGEE -> "#C9A44C"
    StatutGarde.DECLIN -> "#D0731E"
    StatutGarde.PASSE -> "#B3261E"
    StatutGarde.INCONNU -> "#888888"
}

/** Pastille douce : fond clair et texte foncé de la même teinte. */
private fun pastilleStatut(s: StatutGarde): Pair<String, String> = when (s) {
    StatutGarde.TROP_JEUNE -> "#E6ECF5" to "#3C5A8A"
    StatutGarde.BUVABLE -> "#E5F0E5" to "#3B6E3B"
    StatutGarde.APOGEE -> "#F6ECD3" to "#7E5E12"
    StatutGarde.DECLIN -> "#F8E5D3" to "#94500F"
    StatutGarde.PASSE -> "#F6DEDC" to "#9B2019"
    StatutGarde.INCONNU -> "#EEEAE7" to "#5C5457"
}

/** Petite bouteille au trait, teintée selon la couleur du vin (remplace les emojis quand il n'y a pas de photo). */
fun emojiVin(c: Couleur?, taille: Int = 40): String {
    val teinte = couleurForteVin(c)
    val corps = if (c == Couleur.EFFERVESCENT)
        "M9.5 2h5v3l-.5 1v4c0 2.2 4 4 4 9v23a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V19c0-5 4-6.8 4-9V6l-.5-1z"
    else "M9 2h6v10c0 2 4 4 4 9v23a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V21c0-5 4-7 4-9z"
    return "<svg viewBox=\"0 0 24 48\" width=\"${taille / 2}\" height=\"$taille\" aria-hidden=\"true\">" +
        "<path d=\"$corps\" fill=\"$teinte\" opacity=\".88\"/>" +
        "<rect x=\"5\" y=\"26\" width=\"14\" height=\"9\" rx=\"1\" fill=\"#fff\" opacity=\".85\"/></svg>"
}

// ---------------------------------------------------------------- Petits éléments

fun HTMLElement.pastille(statut: StatutGarde, attendre: Int) {
    val texte = if (statut == StatutGarde.TROP_JEUNE) "${statut.libelle} $attendre ${pluriel(attendre, "an")}" else statut.libelle
    val (fond, encre) = pastilleStatut(statut)
    add("span", "pastille", texte) { style.background = fond; style.color = encre }
}

fun HTMLElement.noteSur100(note: Int, grande: Boolean = false) {
    add("span", if (grande) "note grande" else "note") {
        add("b", null, "$note")
        add("small", null, "/100")
    }
}

/** Vignette de la photo (photo entière, centrée) ou petite bouteille dessinée s'il n'y en a pas. */
fun HTMLElement.miniature(photo: String?, icone: String = emojiVin(null), cls: String = "mini") {
    val boite = add("div", cls)
    boite.add("span", "mini-emoji").innerHTML = icone
    if (photo != null) portee.launch {
        Photos.url(photo)?.let { u ->
            boite.vider()
            boite.add("img") { (this as HTMLImageElement).src = u; setAttribute("alt", "") }
        }
    }
}

/** Carte blanche à titre, repliable avec +/− si [ouverteAuDepart] n'est pas nul. */
private val cartesOuvertes = mutableMapOf<String, Boolean>()

fun HTMLElement.carte(titre: String, ouverteAuDepart: Boolean? = null, fond: String? = null, contenu: HTMLElement.() -> Unit) {
    val c = add("section", "carte") { if (fond != null) style.background = fond }
    if (ouverteAuDepart == null) {
        c.add("h3", "carte-titre", titre)
        c.add("div", "carte-corps").contenu()
        return
    }
    val ouverte = cartesOuvertes[titre] ?: ouverteAuDepart
    val entete = c.add("div", "carte-entete")
    entete.add("h3", "carte-titre", titre)
    val signe = entete.add("span", "rond", if (ouverte) "−" else "+")
    val corps = c.add("div", "carte-corps")
    corps.contenu()
    if (!ouverte) corps.style.display = "none"
    entete.setAttribute("role", "button"); entete.setAttribute("tabindex", "0")
    entete.setAttribute("aria-expanded", "$ouverte")
    signe.setAttribute("aria-hidden", "true")
    val basculer = {
        val o = corps.style.display == "none"
        cartesOuvertes[titre] = o
        corps.style.display = if (o) "" else "none"
        signe.textContent = if (o) "−" else "+"
        entete.setAttribute("aria-expanded", "$o")
    }
    entete.clic(basculer)
    entete.surEntree(basculer)
}

/** Couleurs de vin trop claires pour un texte blanc. */
private val teintesClaires = Couleur.entries.filter { it != Couleur.ROUGE }.map(::couleurForteVin)

/** Pastille de choix (filtres, couleurs, contenants). */
fun HTMLElement.puce(texte: String, choisie: Boolean, fond: String? = null, fondChoisi: String = ENCRE, action: () -> Unit): HTMLElement =
    add("button", if (choisie) "puce choisie" else "puce", texte) {
        setAttribute("type", "button")
        setAttribute("aria-pressed", "$choisie")
        if (choisie) { style.background = fondChoisi; if (fondChoisi in teintesClaires) style.color = ENCRE } else if (fond != null) style.background = fond
        clic(action)
    }

// ---------------------------------------------------------------- Fenêtres et messages

/** Fenêtre par-dessus l'écran (jamais alert(), qui bloque tout sur iPhone). */
fun dialogue(titre: String, texte: String? = null, contenu: HTMLElement.(fermer: () -> Unit) -> Unit) {
    val voile = h("div", "voile")
    val avant = document.activeElement as? HTMLElement
    // Au clavier : Échap ferme, Tab reste dans la fenêtre.
    lateinit var clavier: (org.w3c.dom.events.Event) -> Unit
    val fermer = {
        voile.remove()
        document.removeEventListener("keydown", clavier)
        if (avant != null && document.body!!.contains(avant)) avant.focus()
    }
    val boite = voile.add("div", "dialogue") {
        setAttribute("role", "dialog"); setAttribute("aria-modal", "true"); setAttribute("aria-label", titre); setAttribute("tabindex", "-1")
    }
    clavier = { ev ->
        if (!document.body!!.contains(voile)) document.removeEventListener("keydown", clavier)
        else when (ev.asDynamic().key as String) {
            "Escape" -> fermer()
            "Tab" -> {
                val cibles = boite.querySelectorAll("button, input, textarea, a[href]")
                val premier = cibles.item(0) as? HTMLElement
                val dernier = cibles.item(cibles.length - 1) as? HTMLElement
                val arriere = ev.asDynamic().shiftKey as Boolean
                val actif = document.activeElement
                if (arriere && (actif == premier || actif == boite)) { ev.preventDefault(); dernier?.focus() }
                else if (!arriere && actif == dernier) { ev.preventDefault(); premier?.focus() }
            }
        }
    }
    document.addEventListener("keydown", clavier)
    boite.addEventListener("click", { it.stopPropagation() })
    boite.add("h2", null, titre)
    if (texte != null) boite.add("p", null, texte)
    boite.add("div", "dialogue-boutons").contenu(fermer)
    voile.addEventListener("click", { fermer() })
    document.body!!.appendChild(voile)
    boite.focus()
}

fun annoncer(texte: String) {
    val t = h("div", "toast", texte) { setAttribute("role", "status") }
    document.body!!.appendChild(t)
    window.setTimeout({ t.classList.add("visible") }, 10)
    window.setTimeout({ t.classList.remove("visible"); window.setTimeout({ t.remove() }, 400) }, 3500)
}
