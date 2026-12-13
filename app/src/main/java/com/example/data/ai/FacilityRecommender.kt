package com.example.data.ai

import android.util.Log
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.FacilityStatus
import com.example.data.model.TechnicianReport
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
import kotlinx.coroutines.withTimeout
import kotlin.math.*

private const val TAG = "FacilityRecommender"

sealed interface FacilityRecommendationUiState {
    data object Idle : FacilityRecommendationUiState
    data object Loading : FacilityRecommendationUiState
    data class Success(val candidates: List<CampusFacilityPin>, val explanation: String) : FacilityRecommendationUiState
    data class Empty(val message: String) : FacilityRecommendationUiState
    data class Error(val message: String) : FacilityRecommendationUiState
}

data class FacilityRecommendation(val candidates: List<CampusFacilityPin>, val explanation: String)

object FacilityRecommender {

    fun isOpenReport(report: TechnicianReport): Boolean =
        report.status != "done" && report.status != "resolved"

    fun hasOpenReport(facility: CampusFacilityPin, openReports: List<TechnicianReport>): Boolean {
        return openReports.any { r ->
            isOpenReport(r) &&
                r.facultyName.equals(facility.facultyName, ignoreCase = true) &&
                r.facilityType.equals(facility.type.name, ignoreCase = true) &&
                r.floorLocation.trim().equals(facility.floorWing.trim(), ignoreCase = true)
        }
    }

    fun isGoodCondition(facility: CampusFacilityPin, openReports: List<TechnicianReport>): Boolean {
        if (facility.status != FacilityStatus.WORKING) return false
        if (hasOpenReport(facility, openReports)) return false
        return true
    }

    fun isFaulty(facility: CampusFacilityPin, openReports: List<TechnicianReport>): Boolean {
        return !isGoodCondition(facility, openReports)
    }

    private fun distanceMeters(a: CampusFacilityPin, b: CampusFacilityPin): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLng = Math.toRadians(b.longitude - a.longitude)
        val x = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(a.latitude)) * cos(Math.toRadians(b.latitude)) * sin(dLng / 2).pow(2)
        return 2 * r * asin(sqrt(x))
    }

    fun candidates(
        selected: CampusFacilityPin,
        all: List<CampusFacilityPin>,
        openReports: List<TechnicianReport>,
        limit: Int = 3
    ): List<CampusFacilityPin> {
        return all.filter { it.id != selected.id && it.type == selected.type && isGoodCondition(it, openReports) }
            .sortedBy { distanceMeters(selected, it) }
            .take(limit)
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
                temperature = 0.5f
            },
            systemInstruction = content {
                text(
                    "You are a friendly campus guide for Universiti Malaya. " +
                        "Given a faulty facility and a list of nearby working alternatives, " +
                        "write ONE or TWO short friendly sentences recommending them. " +
                        "Do not invent facilities. Use only the provided names. No personal data."
                )
            }
        )

    private val primaryModel by lazy { createModel(AiModelIds.PRIMARY_MODEL_ID, ThinkingLevel.LOW) }
    private val fallbackModel by lazy { createModel(AiModelIds.FALLBACK_MODEL_ID, ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            return "429" in m || "503" in m || "504" in m || "unavailable" in m || "overloaded" in m
        }
        return false
    }

    private fun templateExplanation(selected: CampusFacilityPin, cands: List<CampusFacilityPin>): String {
        if (cands.isEmpty()) return "No nearby working alternatives are available right now."
        val first = cands.first()
        val dist = distanceMeters(selected, first).toInt()
        return "Try ${first.name} (${dist}m away) — one of the nearest working alternatives."
    }

    suspend fun recommend(
        selected: CampusFacilityPin,
        all: List<CampusFacilityPin>,
        openReports: List<TechnicianReport>
    ): FacilityRecommendation {
        val cands = candidates(selected, all, openReports)
        if (cands.isEmpty()) {
            return FacilityRecommendation(cands, "No nearby working alternatives are available right now.")
        }
        val prompt = buildString {
            appendLine("Faulty facility: ${selected.name} (${selected.type.label}) at ${selected.floorWing}.")
            appendLine("Nearby working alternatives:")
            cands.forEach { c ->
                appendLine("- ${c.name} (${c.facultyName}) ~${distanceMeters(selected, c).toInt()}m")
            }
            appendLine("Write 1-2 friendly sentences recommending the nearest ones.")
        }
        var explanation: String? = null
        try {
            for (model in listOf(primaryModel, fallbackModel)) {
                try {
                    val text = withTimeout(AiModelIds.PRIMARY_TIMEOUT_MS) {
                        model.generateContent(prompt).text?.trim().orEmpty()
                    }
                    if (text.isNotBlank()) { explanation = text; break }
                } catch (e: Exception) {
                    if (!isTransient(e)) break
                    Log.w(TAG, "AI transient error", e)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "AI failed", e)
        }
        return FacilityRecommendation(cands, explanation ?: templateExplanation(selected, cands))
    }
}