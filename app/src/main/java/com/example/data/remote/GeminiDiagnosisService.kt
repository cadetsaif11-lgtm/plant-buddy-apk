package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val responseMimeType: String = "application/json",
    val temperature: Double = 0.2
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiResponseContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponseContent(
    val parts: List<GeminiResponsePart>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponsePart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class PlantDiagnosisResult(
    val title: String,
    val severity: String, // HEALTHY, MILD, MODERATE, SEVERE
    val confidence: String, // High, Medium, Low
    val summary: String,
    val causes: List<String>,
    val treatments: List<String>,
    val prevention: List<String>
)

interface GeminiApi {
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

sealed interface DiagnosisOutcome {
    data class Success(val result: PlantDiagnosisResult) : DiagnosisOutcome
    data object MissingApiKey : DiagnosisOutcome
    data class Failure(val message: String) : DiagnosisOutcome
}

class GeminiDiagnosisService(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val api: GeminiApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    private val diagnosisAdapter by lazy {
        moshi.adapter(PlantDiagnosisResult::class.java)
    }

    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY"
    }

    suspend fun diagnosePlant(
        plantName: String,
        symptomsDescription: String,
        photoUri: Uri?,
        capturedBitmap: Bitmap?
    ): DiagnosisOutcome = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext DiagnosisOutcome.MissingApiKey
        }

        try {
            val parts = mutableListOf<GeminiPart>()
            val imageBase64 = when {
                capturedBitmap != null -> encodeBitmapToBase64(capturedBitmap)
                photoUri != null -> encodeUriToBase64(photoUri)
                else -> null
            }

            if (imageBase64 != null) {
                parts.add(
                    GeminiPart(
                        inlineData = GeminiInlineData(
                            mimeType = "image/jpeg",
                            data = imageBase64
                        )
                    )
                )
            }

            val prompt = buildString {
                appendLine("You are an expert indoor botanist and houseplant pathologist.")
                appendLine("Analyze the provided plant photo (if attached) and symptom description.")
                appendLine("Plant: ${plantName.ifBlank { "Unknown houseplant" }}")
                appendLine("Observed symptoms: ${symptomsDescription.ifBlank { "Visual check requested from photo" }}")
                appendLine()
                appendLine("Respond STRICTLY with valid JSON matching this exact schema:")
                appendLine("""{
  "title": "Short diagnosis name (e.g. Overwatering Stress, Healthy Foliage, Spider Mites)",
  "severity": "HEALTHY | MILD | MODERATE | SEVERE",
  "confidence": "High | Medium | Low",
  "summary": "2 clear, empathetic sentences summarizing what you see.",
  "causes": ["cause 1", "cause 2"],
  "treatments": ["step 1", "step 2", "step 3"],
  "prevention": ["tip 1", "tip 2"]
}""")
            }

            parts.add(GeminiPart(text = prompt))

            val response = api.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = parts))
                )
            )

            val rawJson = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull { !it.text.isNullOrBlank() }
                ?.text
                ?.trim()
                ?.removePrefix("```json")
                ?.removePrefix("```")
                ?.removeSuffix("```")
                ?.trim()

            if (rawJson.isNullOrBlank()) {
                return@withContext DiagnosisOutcome.Failure("No diagnosis returned. Try describing the leaves more clearly.")
            }

            val parsed = diagnosisAdapter.fromJson(rawJson)
                ?: return@withContext DiagnosisOutcome.Failure("Could not read the diagnosis response. Please try again.")

            DiagnosisOutcome.Success(parsed)
        } catch (e: Exception) {
            DiagnosisOutcome.Failure(
                e.localizedMessage?.take(140) ?: "Network error while contacting Gemini."
            )
        }
    }

    private fun encodeUriToBase64(uri: Uri): String? {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            val bitmap = BitmapFactory.decodeStream(stream) ?: return null
            encodeBitmapToBase64(bitmap)
        }
    }

    private fun encodeBitmapToBase64(source: Bitmap): String {
        val maxDim = 1024
        val scale = minOf(
            maxDim.toFloat() / source.width.coerceAtLeast(1),
            maxDim.toFloat() / source.height.coerceAtLeast(1),
            1f
        )
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                source,
                (source.width * scale).toInt().coerceAtLeast(1),
                (source.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            source
        }
        val out = ByteArrayOutputStream()
        resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }
}
