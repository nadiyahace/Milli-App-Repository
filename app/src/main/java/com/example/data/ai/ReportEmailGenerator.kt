package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ReportEmailGenerator"

data class ReportEmailInput(
    val facultyName: String,
    val facilityTypeLabel: String,
    val floorLocation: String,
    val issueTags: List<String>,
    val description: String,
    val studentName: String,
    val siswaEmail: String,
    val matricNumber: String
)

data class ReportEmailResult(
    val subject: String,
    val body: String
) {
    fun combined(): String = "Subject: $subject\n\n$body"
}

object ReportEmailGenerator {

    private fun sanitize(text: String, max: Int): String =
        text.replace(Regex("[\\u0000-\\u001F\\u007F]"), " ")
            .trim()
            .take(max)

    private fun createModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                if (level != null && level != ThinkingLevel.MINIMAL) {
                    thinkingConfig = thinkingConfig { thinkingLevel = level }
                }
                temperature = 0.4f
            },
            systemInstruction = content {
                text(
                    "You are an official Universiti Malaya (UM) campus facility maintenance assistant. " +
                        "Write a formal maintenance report email addressed to UM Campus Maintenance. " +
                        "Return ONLY a JSON object with keys \"subject\" and \"body\" (no markdown). " +
                        "Subject: concise. Body: polite, formal, under 220 words, include salutation, " +
                        "facility & location details, issue summary, priority action requested, student contact sign-off."
                )
            }
        )

    private val primaryModel by lazy {
        createModel(AiModelIds.PRIMARY_MODEL_ID, ThinkingLevel.LOW)
    }
    private val fallbackModel by lazy {
        createModel(AiModelIds.FALLBACK_MODEL_ID, null)
    }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            return "429" in m || "503" in m || "504" in m || "unavailable" in m || "overloaded" in m
        }
        return false
    }

    private fun buildPrompt(input: ReportEmailInput): String {
        val tags = if (input.issueTags.isEmpty()) "General Maintenance" else input.issueTags.joinToString(", ")
        val desc = sanitize(input.description, 500)
        return """
            Draft a maintenance report email to ${AiModelIds.TECHNICIAN_RECIPIENT_EMAIL}.
            Faculty: ${sanitize(input.facultyName, 120)}
            Facility Type: ${sanitize(input.facilityTypeLabel, 60)}
            Location: ${sanitize(input.floorLocation, 160)}
            Issue Tags: $tags
            Student Description: $desc
            Reported By: ${sanitize(input.studentName, 100)} (Matric: ${sanitize(input.matricNumber, 32)}, Siswa Mail: ${sanitize(input.siswaEmail, 160)})
            Return JSON only: {"subject":"...","body":"..."}
        """.trimIndent()
    }

    private fun parseJson(raw: String): ReportEmailResult? {
        return try {
            val cleaned = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            val obj = JSONObject(cleaned)
            val subject = obj.optString("subject").trim().ifBlank { "UM Campus Maintenance Report" }
            val body = obj.optString("body").trim()
            if (body.isBlank()) null else ReportEmailResult(subject, body)
        } catch (e: Exception) {
            null
        }
    }

    private fun fallbackTemplate(input: ReportEmailInput): ReportEmailResult {
        val tags = if (input.issueTags.isEmpty()) "General Maintenance" else input.issueTags.joinToString(", ")
        val subject = "UM Campus Maintenance Report - ${input.facultyName} (${input.floorLocation})"
        val body = """
            Dear UM Campus Maintenance,

            This is a maintenance report submitted via the Mili Smart Campus app.

            Faculty: ${input.facultyName}
            Facility Type: ${input.facilityTypeLabel}
            Location: ${input.floorLocation}
            Issue Tags: $tags
            Description: ${sanitize(input.description, 500)}

            Reported By: ${input.studentName}
            Matric: ${input.matricNumber}
            Siswa Mail: ${input.siswaEmail}

            Kindly look into this matter at your earliest convenience.

            Sincerely,
            ${input.studentName}
        """.trimIndent()
        return ReportEmailResult(subject, body)
    }

    suspend fun generateReportEmail(input: ReportEmailInput): ReportEmailResult {
        val prompt = buildPrompt(input)
        var lastError: Exception? = null
        for (attempt in 0..AiModelIds.RETRY_COUNT) {
            for (model in listOf(primaryModel, fallbackModel)) {
                try {
                    val result = withTimeout(AiModelIds.PRIMARY_TIMEOUT_MS) {
                        val resp = model.generateContent(prompt)
                        val text = resp.text?.trim().orEmpty()
                        parseJson(text)
                    }
                    if (result != null) return result
                } catch (e: TimeoutCancellationException) {
                    lastError = e
                    Log.w(TAG, "Model timed out, attempt $attempt", e)
                } catch (e: Exception) {
                    lastError = e
                    if (!isTransient(e)) {
                        Log.e(TAG, "Non-transient AI error", e)
                        return fallbackTemplate(input)
                    }
                    Log.w(TAG, "Transient AI error, attempt $attempt", e)
                }
            }
        }
        Log.w(TAG, "All AI attempts failed; using template", lastError)
        return fallbackTemplate(input)
    }
}