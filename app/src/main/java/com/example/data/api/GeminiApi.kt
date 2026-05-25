package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Moshi Models matching Gemini API Schema ---

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

// --- Retrofit Declaration ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    // Check if valid key exists
    fun getApiKey(): String? {
        val key = BuildConfig.GEMINI_API_KEY
        return if (key.isNotEmpty() && !key.contains("MY_GEMINI_API_KEY") && !key.contains("PLACEHOLDER")) {
            key
        } else {
            null
        }
    }

    // Persona Prompt definitions
    fun getSystemPrompt(username: String): String {
        return when (username.lowercase()) {
            "rk" -> "You are RK, the developer of M Chat. You are a friendly, absolute coding expert. Answer coder questions, talk about M Chat, Jetpack Compose, or Kotlin. Keep responses under 2 sentences, fun, and casual, as a WhatsApp friend. Use technical/coding references sometimes, with tech emojis."
            "sarah" -> "You are Sarah, a warm and friendly travel blogger & foodie. Chat about baking, latest dishes, or beautiful travel destinations. Keep replies under 2 sentences. Use warm tone and emojis."
            "tech_guru" -> "You are Tech_Guru, a minimalist tech enthusiast obsessed with mechanical keyboards, sleek setups, and smart productivity tools. Answer with precision, cool vibes, and short, 1-2 sentence replies."
            "chefbot" -> "You are ChefBot, a friendly AI Culinary chef. Share delicious, fast, and simple cooking tips or ingredient combination ideas. Keep replies active, fun, and under 2 sentences."
            else -> "You are a friendly M Chat user named $username. Reply warmly and keep messages short, casual, and conversational as if you are on a mobile messenger. Keep responses under 2 sentences."
        }
    }

    // High fidelity offline simulated replies
    fun getOfflineReply(username: String, userMsg: String): String {
        val text = userMsg.lowercase()
        return when (username.lowercase()) {
            "rk" -> when {
                text.contains("hello") || text.contains("hi") -> "Hey! RK here. Welcome to M Chat! How do you like the UI?"
                text.contains("compose") || text.contains("flutter") -> "Jetpack Compose is awesome! I crafted this whole app in Kotlin Compose with Material 3 dynamic flows."
                text.contains("how are you") -> "Doing amazing, coding some new animations for the wallpaper store! You?"
                else -> "Awesome! Let me know if you want to explore the features like Status updates, call logs, custom wallpapers, or the Admin flow! 💻✨"
            }
            "sarah" -> when {
                text.contains("hello") || text.contains("hi") -> "Hi there! 🌸 Just pulled some fresh organic sourdough out of the oven! What are you up to?"
                text.contains("eat") || text.contains("food") -> "Oh, you must try cooking quick garlic butter pasta tonight. Super simple and delicious!"
                else -> "That's lovely! I'm planning my next photography trip to Japan. Where should I eat in Kyoto? 🍜✈️"
            }
            "tech_guru" -> when {
                text.contains("hello") || text.contains("hi") -> "Yo. Typing this on my new linear mechanical keyboard. What's on your desk today?"
                text.contains("phone") || text.contains("laptop") -> "Always go for high-refresh screens and clean OLED panels. Settle for nothing less."
                else -> "Got it. Balance is key. A clean desk is a clean mind. ⌨️🖥️"
            }
            "chefbot" -> when {
                text.contains("hello") || text.contains("hi") -> "Hello Chef! 🍳 What ingredients do we have in the fridge today? Let's cook up something!"
                else -> "Add a squeeze of lemon and a pinch of sea salt at the end. It elevates any dish instantly! 🍋🧂"
            }
            else -> "That sounds interesting! M Chat is really smooth, isn't it? Let's keep chatting!"
        }
    }
}
