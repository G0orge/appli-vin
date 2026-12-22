package fr.fredo.vin.web

/** Icônes sobres au trait (style « Material outlined »), dessinées en SVG. */
object Icones {
    private fun svg(chemin: String) =
        "<svg viewBox=\"0 0 24 24\" width=\"24\" height=\"24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"1.8\" " +
            "stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">$chemin</svg>"

    val VERRE = svg("<path d=\"M7 3h10c0 5.5-2 9-5 9.5C9 12 7 8.5 7 3z\"/><path d=\"M12 12.5V20\"/><path d=\"M8 21h8\"/><path d=\"M7.4 7h9.2\"/>")
    val COUVERTS = svg("<path d=\"M6 3v7a2 2 0 0 0 2 2h0a2 2 0 0 0 2-2V3\"/><path d=\"M8 12v9\"/><path d=\"M17 21V3c-2 1.5-3 4-3 7v3h3\"/>")
    val STATS = svg("<path d=\"M4 20h16\"/><path d=\"M7 16v-5\"/><path d=\"M12 16V7\"/><path d=\"M17 16v-8\"/>")
    val MENU = "<svg viewBox=\"0 0 24 24\" width=\"24\" height=\"24\" fill=\"currentColor\" aria-hidden=\"true\">" +
        "<circle cx=\"12\" cy=\"5\" r=\"1.8\"/><circle cx=\"12\" cy=\"12\" r=\"1.8\"/><circle cx=\"12\" cy=\"19\" r=\"1.8\"/></svg>"
    val MONDE = svg("<circle cx=\"12\" cy=\"12\" r=\"8.5\"/><path d=\"M3.5 12h17\"/><path d=\"M12 3.5c2.4 2.4 3.5 5.3 3.5 8.5s-1.1 6.1-3.5 8.5c-2.4-2.4-3.5-5.3-3.5-8.5s1.1-6.1 3.5-8.5z\"/>")
    val LOUPE = svg("<circle cx=\"11\" cy=\"11\" r=\"6.5\"/><path d=\"M20 20l-4.2-4.2\"/>")
    val REGLAGE = svg("<path d=\"M4 7h10\"/><path d=\"M18 7h2\"/><circle cx=\"16\" cy=\"7\" r=\"2\"/><path d=\"M4 17h4\"/><path d=\"M12 17h8\"/><circle cx=\"10\" cy=\"17\" r=\"2\"/>")
    val MAJ = svg("<path d=\"M12 4v11\"/><path d=\"M7.5 10.5L12 15l4.5-4.5\"/><path d=\"M5 20h14\"/>")
    val LIEU = svg("<path d=\"M12 21c4.5-4.6 6.5-8 6.5-11a6.5 6.5 0 0 0-13 0c0 3 2 6.4 6.5 11z\"/><circle cx=\"12\" cy=\"10\" r=\"2.3\"/>")
    val CASIER = svg("<path d=\"M4 3v18\"/><path d=\"M20 3v18\"/><path d=\"M4 10.5h16\"/><path d=\"M4 19h16\"/><circle cx=\"8.5\" cy=\"7.6\" r=\"2\"/><circle cx=\"15\" cy=\"7.6\" r=\"2\"/><circle cx=\"11.7\" cy=\"16\" r=\"2\"/>")
    val PLUS = svg("<path d=\"M12 5v14\"/><path d=\"M5 12h14\"/>")
}
