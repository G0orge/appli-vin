package fr.fredo.vin.core

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.models.messages.Base64ImageSource
import com.anthropic.models.messages.ContentBlockParam
import com.anthropic.models.messages.ImageBlockParam
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.StopReason
import com.anthropic.models.messages.TextBlockParam
import java.time.Year
import java.util.Base64

class AnalyseImpossible(message: String) : Exception(message)

/**
 * Envoie la photo d'une étiquette à Claude et renvoie une [AnalyseVin] structurée.
 * Appel bloquant : à lancer hors du thread principal sur Android.
 */
class AnalyseurEtiquette(
    private val client: AnthropicClient,
    private val modele: String = MODELE_PAR_DEFAUT,
) {
    constructor(cleApi: String) : this(AnthropicOkHttpClient.builder().apiKey(cleApi).build())

    fun analyser(imageJpeg: ByteArray, anneeCourante: Int = Year.now().value): AnalyseVin {
        val image = ContentBlockParam.ofImage(
            ImageBlockParam.builder()
                .source(
                    Base64ImageSource.builder()
                        .mediaType(Base64ImageSource.MediaType.IMAGE_JPEG)
                        .data(Base64.getEncoder().encodeToString(imageJpeg))
                        .build()
                )
                .build()
        )
        val consigne = ContentBlockParam.ofText(
            TextBlockParam.builder()
                .text("Nous sommes en $anneeCourante. Analyse cette étiquette de vin.")
                .build()
        )

        val params = MessageCreateParams.builder()
            .model(modele)
            .maxTokens(16000L)
            .system(INSTRUCTIONS)
            .outputConfig(AnalyseVin::class.java)
            .addUserMessageOfContentBlockParams(listOf(image, consigne))
            .build()

        val reponse = client.messages().create(params)
        if (reponse.stopReason().orElse(null) == StopReason.REFUSAL) {
            throw AnalyseImpossible("L'analyse a été refusée. Essaie avec une autre photo de l'étiquette.")
        }
        return reponse.content().firstNotNullOfOrNull { it.text().orElse(null)?.text() }
            ?: throw AnalyseImpossible("Aucune réponse exploitable. Reprends la photo, étiquette bien à plat et nette.")
    }

    companion object {
        const val MODELE_PAR_DEFAUT = "claude-opus-5-5"

        val INSTRUCTIONS = """
            Tu es sommelier. On te donne la photo d'une étiquette de bouteille de vin.
            1. Lis l'étiquette et identifie la bouteille (producteur, cuvée, appellation, millésime, couleur).
               N'invente rien : laisse vide ce qui est illisible et baisse la confiance.
            2. À partir de l'appellation, du millésime, du style du producteur et de la qualité du millésime,
               estime la fenêtre de dégustation. Compare-la à l'année en cours pour donner le statut
               et le nombre d'années à attendre. Sans millésime, donne un conseil général et statut INCONNU
               si tu ne peux pas trancher.
            3. Propose des accords mets-vins concrets (plats de cuisine française et du quotidien),
               classés du meilleur au moins bon, et quelques plats à éviter.
            Réponds en français.
        """.trimIndent()
    }
}
