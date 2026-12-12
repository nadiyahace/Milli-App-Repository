package com.example.data

import android.util.Log
import com.example.data.ai.AiModelIds
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.LatLng
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.ToolConfig
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.retrievalConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiRepository"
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

data class GroundedMapSource(
    val title: String,
    val uri: String,
    val placeId: String?
)

data class MapsGroundingResult(
    val answerText: String,
    val sources: List<GroundedMapSource>
)

class GeminiAiRepository {

    private fun createEmailModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                if (level != null && level != ThinkingLevel.MINIMAL) {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                }
            },
            systemInstruction = content {
                text(
                    "You are an official Universiti Malaya (UM) campus facility maintenance assistant " +
                        "for the Mili Smart Campus app. Write concise, polite, formal maintenance report emails " +
                        "addressed to UM Campus Maintenance (hep_maintenance@um.edu.my). Always include a clear " +
                        "Subject line, Salutation, Facility & Location Details, Reported Issue Summary, Priority " +
                        "Action Requested, and Student Contact Sign-off."
                )
            }
        )

    private val primaryEmailModel by lazy {
        createEmailModel(modelName = AiModelIds.PRIMARY_MODEL_ID, level = ThinkingLevel.LOW)
    }

    private val fallbackEmailModel by lazy {
        createEmailModel(modelName = AiModelIds.FALLBACK_MODEL_ID, level = null)
    }

    private fun createMapsGroundedModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                if (level != null && level != ThinkingLevel.MINIMAL) {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                }
            },
            tools = listOf(Tool.googleMaps()),
            toolConfig = ToolConfig(
                retrievalConfig = retrievalConfig {
                    latLng = LatLng(
                        latitude = UmCampusData.UM_CAMPUS_LAT,
                        longitude = UmCampusData.UM_CAMPUS_LNG
                    )
                    languageCode = "en"
                }
            )
        )

    private val primaryMapsModel by lazy {
        createMapsGroundedModel(modelName = AiModelIds.PRIMARY_MODEL_ID, level = ThinkingLevel.LOW)
    }

    private val fallbackMapsModel by lazy {
        createMapsGroundedModel(modelName = AiModelIds.FALLBACK_MODEL_ID, level = null)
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

    fun streamMaintenanceEmailDraft(
        facultyName: String,
        facilityTypeLabel: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String,
        studentName: String,
        siswaEmail: String,
        matricNumber: String
    ): Flow<String> = flow {
        val tagsText = if (issueTags.isEmpty()) "General Maintenance" else issueTags.joinToString(", ")
        val prompt = """
            Draft a formal Universiti Malaya maintenance report email to ${UmCampusData.UM_MAINTENANCE_EMAIL}.
            Details:
            - Faculty: $facultyName
            - Facility Type: $facilityTypeLabel
            - Specific Location / Floor: $floorLocation
            - Issue Tags: $tagsText
            - Student Description: $description
            - Reported By: $studentName (Matric: $matricNumber, Siswa Mail: $siswaEmail)
            
            Format cleanly as a ready-to-send email starting with "Subject: ...". Keep it clear and concise (under 220 words).
        """.trimIndent()

        val finalDraft = runWithFallback(primaryEmailModel, fallbackEmailModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            accumulated.toString()
        }
        if (finalDraft.isBlank()) {
            throw IllegalStateException("Gemini returned an empty email draft.")
        }
    }

    suspend fun searchUmCampusWithMapsGrounding(query: String): MapsGroundingResult {
        val prompt = """
            You are assisting a Universiti Malaya (UM) student in Kuala Lumpur (campus coordinates 3.1209, 101.6538).
            Answer concisely about UM faculties, buildings, or nearby campus landmarks for: "$query".
            Focus strictly on Universiti Malaya Kuala Lumpur faculties and campus buildings.
        """.trimIndent()

        return runWithFallback(primaryMapsModel, fallbackMapsModel) { model ->
            val response = model.generateContent(prompt)
            val text = response.text?.trim().orEmpty()
            val chunks = response.candidates.firstOrNull()
                ?.groundingMetadata
                ?.groundingChunks
                .orEmpty()
            val sources = chunks.mapNotNull { chunk ->
                val maps = chunk.maps ?: return@mapNotNull null
                val title = maps.title?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val uri = maps.uri?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                GroundedMapSource(
                    title = title,
                    uri = uri,
                    placeId = maps.placeId
                )
            }.distinctBy { it.uri }

            if (text.isBlank()) {
                throw IllegalStateException("No campus information returned.")
            }
            MapsGroundingResult(answerText = text, sources = sources)
        }
    }
}
