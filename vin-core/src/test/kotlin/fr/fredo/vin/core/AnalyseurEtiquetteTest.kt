package fr.fredo.vin.core

import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnalyseurEtiquetteTest {

    private val reponseJson = """
        {"bouteille":{"producteur":"Château Exemple","cuvee":"","appellation":"Pauillac","region":"Bordeaux",
         "pays":"France","millesime":2018,"couleur":"rouge","cepages":["Cabernet Sauvignon","Merlot"],"confiance":85},
         "garde":{"statut":"TROP_JEUNE","boireAPartirDe":2028,"boireAvant":2045,"anneesAAttendre":2,
                  "explication":"Grand millésime tannique, encore sur la réserve."},
         "accords":[{"plat":"Carré d'agneau rôti","pourquoi":"Les tanins répondent à la chair rosée."}],
         "aEviter":["Poisson grillé"],
         "service":{"temperature":"17-18","carafage":"Carafer 2 heures"}}
    """.trimIndent()

    @Test
    fun `envoie l'image avec un schema JSON et lit la reponse structuree`() {
        var corpsRequete = ""
        val serveur = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        serveur.createContext("/v1/messages") { echange ->
            corpsRequete = echange.requestBody.readBytes().decodeToString()
            val message = """
                {"id":"msg_test","type":"message","role":"assistant","model":"claude-opus-5-5",
                 "content":[{"type":"text","text":${com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(reponseJson)}}],
                 "stop_reason":"end_turn","stop_sequence":null,
                 "usage":{"input_tokens":10,"output_tokens":10}}
            """.trimIndent().toByteArray()
            echange.responseHeaders.add("Content-Type", "application/json")
            echange.sendResponseHeaders(200, message.size.toLong())
            echange.responseBody.use { it.write(message) }
        }
        serveur.start()
        try {
            val client = AnthropicOkHttpClient.builder()
                .apiKey("cle-de-test")
                .baseUrl("http://127.0.0.1:${serveur.address.port}")
                .build()
            val analyse = AnalyseurEtiquette(client).analyser(byteArrayOf(1, 2, 3), anneeCourante = 2026)

            assertEquals("Pauillac", analyse.bouteille.appellation)
            assertEquals(2018, analyse.bouteille.millesime)
            assertEquals(StatutGarde.TROP_JEUNE, StatutGarde.depuis(analyse.garde.statut))
            assertEquals(2, analyse.garde.anneesAAttendre)
            assertEquals("Carré d'agneau rôti", analyse.accords.first().plat)

            assertTrue("\"output_config\"" in corpsRequete, corpsRequete)
            assertTrue("\"image\"" in corpsRequete)
            assertTrue("claude-opus-5-5" in corpsRequete)
            println(corpsRequete.substringAfter("\"output_config\"").take(1500))
        } finally {
            serveur.stop(0)
        }
    }
}
