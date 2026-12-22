package fr.fredo.vin.web

import fr.fredo.vin.core.BouteilleCave
import fr.fredo.vin.core.Cave
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

/** Où trouver la bouteille, sur les cartes ; rien si ce n'est pas noté. */
fun HTMLElement.emplacement(lieu: String) {
    if (lieu.isBlank()) return
    add("div", "emplacement") {
        add("span", "emplacement-icone") { innerHTML = Icones.LIEU }
        add("span", null, lieu)
    }
}

/** Champ « Emplacement » avec, dessous, les emplacements déjà utilisés dans la cave : un toucher suffit. */
fun HTMLElement.champEmplacement(valeur: String, change: (String) -> Unit) {
    val connus = Cave.emplacements(App.cave)
    lateinit var input: HTMLInputElement
    val puces = mutableMapOf<String, HTMLElement>()
    fun choisir(lieu: String) {
        change(lieu)
        puces.forEach { (nom, puce) ->
            val choisie = nom == lieu.trim()
            puce.className = if (choisie) "puce choisie encre" else "puce"
            puce.setAttribute("aria-pressed", "$choisie")
        }
    }
    input = champ("Emplacement", valeur, "Casier B, étagère 3…") { choisir(it) }
    if (connus.isEmpty()) return
    add("div", "puces") {
        connus.forEach { lieu ->
            puces[lieu] = bouton(lieu, "puce") { input.value = lieu; choisir(lieu) }
        }
    }
    choisir(valeur)
}

/** Sur la fiche : l'emplacement, ou de quoi le noter, sans passer par « Modifier ». */
fun ligneEmplacement(parent: HTMLElement, b: BouteilleCave) {
    parent.add("button", "ligne-emplacement") {
        setAttribute("type", "button")
        add("span", "emplacement-icone") { innerHTML = Icones.LIEU }
        add("span", "gras", b.rangement.ifBlank { "Noter l'emplacement" })
        if (b.rangement.isNotBlank()) add("span", "petit discret", "Changer")
        clic {
            var saisie = b.emplacement
            dialogue("Où est cette bouteille ?") { fermer ->
                champEmplacement(saisie) { saisie = it }
                bouton("Ranger ici", "btn plein large") { fermer(); App.ranger(b.id, saisie) }
                bouton("Annuler", "btn texte") { fermer() }
            }
        }
    }
}
