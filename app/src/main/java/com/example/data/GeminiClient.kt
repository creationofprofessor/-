package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// --- GEMINI API SCHEMAS ---

data class Part(
    @Json(name = "text") val text: String? = null
)

data class Content(
    @Json(name = "parts") val parts: List<Part>
)

data class ResponseFormatText(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "schema") val schema: Map<String, Any>? = null
)

data class ResponseFormat(
    @Json(name = "text") val text: ResponseFormatText? = null
)

data class GenerationConfig(
    @Json(name = "responseFormat") val responseFormat: ResponseFormat? = null,
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "topK") val topK: Int? = null
)

data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

data class Candidate(
    @Json(name = "content") val content: Content
)

data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

// --- RETROFIT SERVICE ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitGeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateCaption(
        prompt: String,
        tone: String,
        includeHashtags: Boolean,
        apiKeyOverride: String = ""
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        // Fallback to BuildConfig if no override provided by user
        val key = apiKeyOverride.ifEmpty { com.example.BuildConfig.GEMINI_API_KEY }
        if (key.isEmpty() || key == "MY_GEMINI_API_KEY") {
            return@withContext "You have not set a valid GEMINI_API_KEY in your secrets panel. Please enter your API key or configure it in secrets to utilize Gemini captions." to "#social #ai"
        }

        val systemPrompt = """
            You are a world-class senior social media manager.
            Generate a highly compelling social media post caption based on the provided topic or instructions.
            Tone: $tone
            Include call-to-action (CTA): Yes, naturally aligned with the tone.
            Include 5 relevant hashtags: ${if (includeHashtags) "Yes" else "No"}
            Your output MUST be in a raw JSON-like or strict structured format containing two clear sections: 
            CAPTION: [the text caption]
            HASHTAGS: [space-separated popular hashtags]
            Make sure to write clean, engagement-optimized, punchy text. No headers or markdown wrapper around the entire response.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = "Topic: $prompt")))
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt))),
            generationConfig = GenerationConfig(temperature = 0.7f)
        )

        try {
            val response = service.generateContent(key, request)
            val fullText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            if (fullText.isEmpty()) {
                return@withContext "API returned an empty response. Let's try writing a post manually!" to "#social"
            }

            // Parse response content manually or using regex
            var caption = fullText
            var hashtags = ""

            val captionIndex = fullText.indexOf("CAPTION:")
            val hashtagIndex = fullText.indexOf("HASHTAGS:")

            if (captionIndex != -1 && hashtagIndex != -1) {
                caption = if (captionIndex < hashtagIndex) {
                    fullText.substring(captionIndex + 8, hashtagIndex).trim()
                } else {
                    fullText.substring(captionIndex + 8).trim()
                }
                hashtags = if (hashtagIndex < captionIndex) {
                    fullText.substring(hashtagIndex + 9, captionIndex).trim()
                } else {
                    fullText.substring(hashtagIndex + 9).trim()
                }
            } else if (hashtagIndex != -1) {
                caption = fullText.substring(0, hashtagIndex).trim()
                hashtags = fullText.substring(hashtagIndex + 9).trim()
            } else {
                // Try extract hashtags if any are present at the end of text
                val hashWords = fullText.split("\\s+".toRegex()).filter { it.startsWith("#") }
                if (hashWords.isNotEmpty()) {
                    hashtags = hashWords.joinToString(" ")
                    caption = fullText.replace(hashtags, "").trim()
                }
            }

            if (caption.startsWith("\"") && caption.endsWith("\"")) {
                caption = caption.substring(1, caption.length - 1)
            }

            caption.trim() to hashtags.ifEmpty { "#socialflow #automation #growth" }
        } catch (e: Exception) {
            "Failed to contact Gemini API: ${e.localizedMessage}. Please verify your key or network connection." to "#error"
        }
    }
}
