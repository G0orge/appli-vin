package fr.fredo.vin.web

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.HTMLTextAreaElement

/** Petits outils pour construire les écrans directement en HTML, sans bibliothèque. */

fun h(tag: String, cls: String? = null, texte: String? = null, init: HTMLElement.() -> Unit = {}): HTMLElement {
    val e = document.createElement(tag) as HTMLElement
    if (cls != null) e.className = cls
    if (texte != null) e.textContent = texte
    e.init()
    return e
}

fun HTMLElement.add(tag: String, cls: String? = null, texte: String? = null, init: HTMLElement.() -> Unit = {}): HTMLElement =
    h(tag, cls, texte, init).also { appendChild(it) }

fun HTMLElement.clic(action: () -> Unit) {
    addEventListener("click", { ev -> ev.stopPropagation(); action() })
}

fun HTMLElement.bouton(texte: String, cls: String = "btn", action: () -> Unit): HTMLElement =
    add("button", cls, texte) { setAttribute("type", "button"); clic(action) }

/** Bouton rond « + » ou « − », avec un nom pour les lecteurs d'écran. */
fun HTMLElement.boutonCompteur(signe: String, nom: String, actif: Boolean = true, action: () -> Unit): HTMLElement =
    bouton(signe, "compteur-btn", action).apply {
        setAttribute("aria-label", nom)
        if (!actif) setAttribute("disabled", "")
    }

/** Rend une carte utilisable au clavier et par un lecteur d'écran, comme un bouton. */
fun HTMLElement.ouvrable(nom: String, action: () -> Unit) {
    clic(action)
    setAttribute("tabindex", "0"); setAttribute("role", "button"); setAttribute("aria-label", nom)
    surEntree(action)
}

fun HTMLElement.surEntree(action: () -> Unit) = addEventListener("keydown", { ev ->
    val touche = ev.asDynamic().key as String
    if (ev.target == this && (touche == "Enter" || touche == " ")) { ev.preventDefault(); action() }
})

fun HTMLElement.vider(): HTMLElement { while (firstChild != null) removeChild(firstChild!!); return this }

/** Champ de texte d'une ligne ; [surSaisie] à chaque frappe, [surFin] quand on quitte le champ. */
fun HTMLElement.champ(
    libelle: String?, valeur: String, exemple: String = "", type: String = "text",
    numerique: Boolean = false, surFin: ((String) -> Unit)? = null, surSaisie: (String) -> Unit,
): HTMLInputElement {
    val bloc = add("label", "champ")
    if (libelle != null) bloc.add("span", "champ-libelle", libelle)
    val input = document.createElement("input") as HTMLInputElement
    input.type = type
    input.value = valeur
    input.placeholder = exemple
    if (numerique) { input.setAttribute("inputmode", "numeric"); input.setAttribute("pattern", "[0-9]*") }
    input.addEventListener("input", { surSaisie(input.value) })
    if (surFin != null) input.addEventListener("change", { surFin(input.value) })
    bloc.appendChild(input)
    return input
}

fun HTMLElement.zoneTexte(valeur: String, exemple: String, surSaisie: (String) -> Unit): HTMLTextAreaElement {
    val t = document.createElement("textarea") as HTMLTextAreaElement
    t.className = "zone"
    t.value = valeur
    t.placeholder = exemple
    t.rows = 2
    t.addEventListener("input", { surSaisie(t.value) })
    appendChild(t)
    return t
}

fun pluriel(n: Int, mot: String, motPluriel: String = mot + "s") = if (n > 1) motPluriel else mot

/** Échappe le texte avant de l'insérer dans du SVG. */
fun echapper(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
