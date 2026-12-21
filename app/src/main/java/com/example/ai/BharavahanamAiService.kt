package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.AppSettingsEntity
import com.example.data.VehicleEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max

private const val TAG = "BharavahanamAi"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiPhotoAnalysis(
    val detectedItems: List<String>,
    val estimatedWeightKg: Int,
    val recommendedVehicleName: String,
    val reasonHinglish: String,
    val packingTip: String
)

data class AiSmartRoute(
    val pickup: String,
    val drop: String,
    val scheduleDate: String,
    val vehicleName: String,
    val shortNote: String
)

class BharavahanamAiService {

    private val chatSystemInstruction = content {
        text(
            "You are 'Bharavahanam AI Saathi', a warm, loving, trustworthy, and super simple helper " +
                "inside the Indian local goods transport app 'Bharavahanam' (tagline: Aapka Saaman, Hamari Zimmedari). " +
                "Speak in easy, polite Hinglish (simple Hindi written in English letters + simple English words) " +
                "so even a first-time smartphone user can understand immediately. " +
                "Keep answers short (3 to 5 concise sentences or crisp bullet tips), helpful, and reassuring. " +
                "Always reference Bharavahanam's 7 vehicles accurately when recommending: " +
                "Bike (Rs 49+, 20kg, parcels), Auto (Rs 99+, 100kg, small items), " +
                "Tata Ace (Rs 299+, 500kg, 1 BHK), Pickup (Rs 499+, 750kg, shop goods), " +
                "Tempo 407 (Rs 799+, 1500kg, 2 BHK), Truck 14 Ft (Rs 1299+, 3000kg, 3 BHK/Office), " +
                "Truck 19 Ft (Rs 1999+, 7000kg, heavy cargo). " +
                "Never ask for passwords or sensitive bank/OTP details."
        )
    }

    private val photoAnalysisSchema = Schema.obj(
        properties = mapOf(
            "detectedItems" to Schema.array(
                items = Schema.string(),
                description = "Short names of visible items to transport"
            ),
            "estimatedWeightKg" to Schema.integer(
                description = "Total estimated weight in kilograms"
            ),
            "recommendedVehicleName" to Schema.string(
                description = "Exact best matching vehicle name from the provided list"
            ),
            "reasonHinglish" to Schema.string(
                description = "Warm 1-2 sentence Hinglish explanation of why this vehicle fits best"
            ),
            "packingTip" to Schema.string(
                description = "One practical, friendly packing or safety tip in Hinglish"
            )
        )
    )

    private val smartRouteSchema = Schema.obj(
        properties = mapOf(
            "pickup" to Schema.string(description = "Pickup location name, empty if unclear"),
            "drop" to Schema.string(description = "Drop location name, empty if unclear"),
            "scheduleDate" to Schema.string(description = "Aaj, Kal, or empty"),
            "vehicleName" to Schema.string(description = "Best vehicle name from list"),
            "shortNote" to Schema.string(description = "Short note of items mentioned")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = chatSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val primaryPhotoModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, photoAnalysisSchema)
    }

    private val fallbackPhotoModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, photoAnalysisSchema)
    }

    private val primaryRouteModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, smartRouteSchema)
    }

    private val fallbackRouteModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, smartRouteSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        vehicles: List<VehicleEntity>,
        settings: AppSettingsEntity,
        onPartialText: (String) -> Unit
    ): String {
        val fleetContext = vehicles.joinToString("; ") {
            "${it.name}: Rs ${it.basePrice}+, ${it.capacityLabel}, ${it.bestFor}"
        }
        val contextualPrompt =
            "[Live Fleet: $fleetContext | Rate multiplier base: Rs ${settings.defaultPricePerKm}/km | Helpline: +91 ${settings.helplinePhone}]\n" +
                "Customer sawaal: $userMessage"

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun analyzePhotoForVehicle(
        bitmap: Bitmap,
        userNote: String,
        vehicles: List<VehicleEntity>
    ): AiPhotoAnalysis {
        val vehicleNames = vehicles.joinToString(", ") { "${it.name} (max ${it.maxWeightKg}kg)" }
        val promptContent = content {
            image(bitmap)
            text(
                "Look carefully at this photo of goods/furniture/boxes/parcels to be transported in India. " +
                    "Extra user note: '${userNote.ifBlank { "none" }}'. " +
                    "Available Bharavahanam vehicles: $vehicleNames. " +
                    "Identify visible items, estimate total weight in kg realistically, pick the SINGLE best vehicle name EXACTLY from the list, " +
                    "write a warm 1-2 sentence Hinglish explanation, and give one practical packing/safety tip in Hinglish."
            )
        }

        val jsonString = runWithFallback(primaryPhotoModel, fallbackPhotoModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty analysis. Please try again.")
        }

        val json = JSONObject(jsonString)
        val arr = json.optJSONArray("detectedItems")
        val items = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) add(v)
                }
            }
        }
        return AiPhotoAnalysis(
            detectedItems = items.ifEmpty { listOf("Household / Cargo items") },
            estimatedWeightKg = json.optInt("estimatedWeightKg", 100).coerceAtLeast(5),
            recommendedVehicleName = json.optString("recommendedVehicleName", "Tata Ace"),
            reasonHinglish = json.optString(
                "reasonHinglish",
                "Aapke saaman ke size aur wazan ke hisaab se yeh gaadi sabse safe rahegi."
            ),
            packingTip = json.optString(
                "packingTip",
                "Kaanch aur nazuk cheezon ko kapde ya bubble wrap mein zaroor bandhein."
            )
        )
    }

    suspend fun parseSmartBookingText(
        rawText: String,
        vehicles: List<VehicleEntity>
    ): AiSmartRoute {
        val vehicleNames = vehicles.joinToString(", ") { it.name }
        val prompt =
            "Extract booking fields from this Indian Hindi/Hinglish/English transport request: \"$rawText\". " +
                "Choose vehicleName from: $vehicleNames (default Tata Ace if unsure). " +
                "Set scheduleDate to 'Aaj', 'Kal', or '' if unspecified. Return JSON matching the schema."

        val jsonString = runWithFallback(primaryRouteModel, fallbackRouteModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        val json = JSONObject(jsonString)
        return AiSmartRoute(
            pickup = json.optString("pickup", ""),
            drop = json.optString("drop", ""),
            scheduleDate = json.optString("scheduleDate", ""),
            vehicleName = json.optString("vehicleName", "Tata Ace"),
            shortNote = json.optString("shortNote", "")
        )
    }

    suspend fun decodeScaledBitmap(context: Context, uri: Uri, maxDimPx: Int = 1024): Bitmap =
        withContext(Dispatchers.IO) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sampleSize = 1
            val largest = max(bounds.outWidth, bounds.outHeight)
            while (largest / sampleSize > maxDimPx) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: throw IllegalArgumentException("Selected photo could not be read.")
        }
}
