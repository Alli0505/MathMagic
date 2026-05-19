package com.mathmagic.data.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.models.messages.CacheControlEphemeral
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.TextBlockParam
import com.mathmagic.BuildConfig
import com.mathmagic.domain.ai.AiTutorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClaudeService @Inject constructor() : AiTutorService {

    private val client: AnthropicClient? by lazy {
        val key = BuildConfig.ANTHROPIC_API_KEY
        if (key.isBlank()) null
        else AnthropicOkHttpClient.builder().apiKey(key).build()
    }

    private val hintSystem = """
        You are MathMagic, a cheerful math tutor for kids aged 6–9.
        Use simple words, short sentences, and 1–2 emojis.
        Be encouraging. Give a helpful hint — never say the answer directly.
        Keep your response to 2 sentences maximum.
    """.trimIndent()

    private val coachSystem = """
        You are MathMagic, an enthusiastic math coach for kids aged 6–9.
        Use simple words, be very encouraging, use fun emojis, and give one specific tip.
        Keep your response to 3 sentences maximum.
    """.trimIndent()

    override suspend fun getHint(questionText: String, correctAnswer: String): String? =
        withContext(Dispatchers.IO) {
            val c = client ?: return@withContext null
            try {
                val params = MessageCreateParams.builder()
                    .model("claude-haiku-4-5")
                    .maxTokens(120L)
                    .systemOfTextBlockParams(
                        listOf(
                            TextBlockParam.builder()
                                .text(hintSystem)
                                .cacheControl(CacheControlEphemeral.builder().build())
                                .build()
                        )
                    )
                    .addUserMessage(
                        "The question was: \"$questionText\" and the answer is $correctAnswer. " +
                            "Give a fun hint to help the child understand WHY, without saying the answer."
                    )
                    .build()
                c.messages().create(params)
                    .content()
                    .mapNotNull { it.text().orElse(null) }
                    .firstOrNull()
                    ?.text()
            } catch (_: Exception) {
                null
            }
        }

    override suspend fun getCoachFeedback(
        modeLabel: String,
        difficulty: String,
        score: Int,
        total: Int,
        points: Int,
        weakTopics: List<String>,
    ): String? = withContext(Dispatchers.IO) {
        val c = client ?: return@withContext null
        try {
            val pct = score * 100 / total
            val weakStr = if (weakTopics.isEmpty()) ""
            else " They struggle most with: ${weakTopics.joinToString(", ")}."
            val params = MessageCreateParams.builder()
                .model("claude-opus-4-7")
                .maxTokens(200L)
                .systemOfTextBlockParams(
                    listOf(
                        TextBlockParam.builder()
                            .text(coachSystem)
                            .cacheControl(CacheControlEphemeral.builder().build())
                            .build()
                    )
                )
                .addUserMessage(
                    "A child just finished a $modeLabel game ($difficulty difficulty): " +
                        "$score/$total correct ($pct%) and earned $points points.$weakStr " +
                        "Give personalized encouragement and one specific tip!"
                )
                .build()
            c.messages().create(params)
                .content()
                .mapNotNull { it.text().orElse(null) }
                .firstOrNull()
                ?.text()
        } catch (_: Exception) {
            null
        }
    }
}
