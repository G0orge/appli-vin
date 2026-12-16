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

fun couleurStatut(s: StatutGarde): String = when (s) {
    StatutGarde.TROP_JEUNE -> "#5B7DB1"
    StatutGarde.BUVABLE -> "#4E8B4E"
    StatutGarde.APOGEE -> "#2E7D32"
    StatutGarde.DECLIN -> "#D08A1E"
    StatutGarde.PASSE -> "#B3261E"
    StatutGarde.INCONNU -> "#888888"
}

fun emojiVin(c: Couleur?): String = when (c) {
    Couleur.EFFERVESCENT -> "🥂"
    Couleur.LIQUOREUX -> "🍯"
    else -> "🍷"
}

/** Fond alterné des rubriques de la fiche. */
fun fondAlterne(i: Int) = if (i % 2 == 0) "#F4E6E0" else "#FBEFD3"

// ---------------------------------------------------------------- Petits éléments

fun HTMLElement.pastille(statut: StatutGarde, attendre: Int) {
    val texte = if (statut == StatutGarde.TROP_JEUNE) "${statut.libelle} $attendre ${pluriel(attendre, "an")}" else statut.libelle
    add("span", "pastille", texte) { style.background = couleurStatut(statut) }
}

fun HTMLElement.noteSur100(note: Int, grande: Boolean = false) {
    add("span", if (grande) "note grande" else "note") {
        add("b", null, "$note")
        add("small", null, "/100")
    }
}

/** Vignette de la photo (photo entière, centrée) ou emoji s'il n'y en a pas. */
fun HTMLElement.miniature(photo: String?, emoji: String = "🍷", cls: String = "mini") {
    val boite = add("div", cls)
    boite.add("span", "mini-emoji", emoji)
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
    entete.clic {
        val o = corps.style.display == "none"
        cartesOuvertes[titre] = o
        corps.style.display = if (o) "" else "none"
        signe.textContent = if (o) "−" else "+"
    }
}

/** Pastille de choix (filtres, couleurs, contenants). */
fun HTMLElement.puce(texte: String, choisie: Boolean, fond: String? = null, fondChoisi: String = ENCRE, action: () -> Unit): HTMLElement =
    add("button", if (choisie) "puce choisie" else "puce", texte) {
        setAttribute("type", "button")
        if (choisie) style.background = fondChoisi else if (fond != null) style.background = fond
        clic(action)
    }

// ---------------------------------------------------------------- Fenêtres et messages

/** Fenêtre par-dessus l'écran (jamais alert(), qui bloque tout sur iPhone). */
fun dialogue(titre: String, texte: String? = null, contenu: HTMLElement.(fermer: () -> Unit) -> Unit) {
    val voile = h("div", "voile")
    val fermer = { voile.remove() }
    val boite = voile.add("div", "dialogue")
    boite.addEventListener("click", { it.stopPropagation() })
    boite.add("h2", null, titre)
    if (texte != null) boite.add("p", null, texte)
    boite.add("div", "dialogue-boutons").contenu(fermer)
    voile.addEventListener("click", { fermer() })
    document.body!!.appendChild(voile)
}

fun annoncer(texte: String) {
    val t = h("div", "toast", texte)
    document.body!!.appendChild(t)
    window.setTimeout({ t.classList.add("visible") }, 10)
    window.setTimeout({ t.classList.remove("visible"); window.setTimeout({ t.remove() }, 400) }, 3500)
}
