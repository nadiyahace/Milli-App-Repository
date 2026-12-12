package com.example.data.ai

import android.util.Log
import com.example.data.DemoReportData
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "PredictiveInsights"

sealed interface InsightsUiState {
    data object Idle : InsightsUiState
    data object Loading : InsightsUiState
    data class Success(val dispensersRunOut: List<InsightItem>, val frequentProblems: List<InsightItem>, val sampleData: Boolean) : InsightsUiState
    data class Empty(val message: String) : InsightsUiState
    data class Error(val message: String) : InsightsUiState
}

data class InsightItem(val facilityId: String, val facilityName: String, val reason: String)

data class FacilityMetrics(
    val key: String,
    val facilityId: String,
    val facilityName: String,
    val facultyName: String,
    val type: String,
    val reportCount: Int,
    val daysSinceLastEmpty: Long?,
    val recurringTags: List<String>
)

object PredictiveInsights {

    fun buildMetrics(reports: List<TechnicianReport>, facilities: List<CampusFacilityPin>): List<FacilityMetrics> {
        val byKey = linkedMapOf<String, MutableList<TechnicianReport>>()
        for (r in reports) {
            val key = "${r.facultyName}|${r.facilityType}|${r.floorLocation}".lowercase()
            byKey.getOrPut(key) { mutableListOf() }.add(r)
        }
        val metrics = mutableListOf<FacilityMetrics>()
        for ((key, rs) in byKey) {
            val match = facilities.firstOrNull {
                it.facultyName.equals(rs.first().facultyName, true) &&
                    it.type.name.equals(rs.first().facilityType, true) &&
                    it.floorWing.trim().equals(rs.first().floorLocation.trim(), true)
            }
            val fid = match?.id ?: key
            val fname = match?.name ?: rs.first().floorLocation
            val emptyReports = rs.filter { r -> r.issueTags.any { it.contains("empty", true) } || r.description.contains("empty", true) }
            val lastEmpty = emptyReports.maxByOrNull { it.createdAt?.seconds ?: 0L }
            val daysSince = lastEmpty?.createdAt?.let { ts ->
                TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - ts.toDate().time).coerceAtLeast(0)
            }
            val tagCounts = rs.flatMap { it.issueTags }.groupingBy { it }.eachCount()
            val recurring = tagCounts.filter { it.value >= 2 }.keys.toList().ifEmpty { tagCounts.keys.take(3).toList() }
            metrics.add(
                FacilityMetrics(
                    key = key,
                    facilityId = fid,
                    facilityName = fname,
                    facultyName = rs.first().facultyName,
                    type = rs.first().facilityType,
                    reportCount = rs.size,
                    daysSinceLastEmpty = daysSince,
                    recurringTags = recurring
                )
            )
        }
        return metrics
    }

    private fun deterministicRank(metrics: List<FacilityMetrics>): Pair<List<InsightItem>, List<InsightItem>> {
        val dispensers = metrics.filter { it.type.equals("DISPENSER", true) }
            .sortedWith(compareByDescending<FacilityMetrics> { it.reportCount }.thenBy { it.daysSinceLastEmpty ?: Long.MAX_VALUE })
            .take(3)
            .map { InsightItem(it.facilityId, it.facilityName, "Reported ${it.reportCount} time(s); last empty ${it.daysSinceLastEmpty ?: -1} days ago.") }
        val frequent = metrics
            .sortedByDescending { it.reportCount }
            .take(3)
            .map { InsightItem(it.facilityId, it.facilityName, "Frequent issues: ${it.recurringTags.joinToString()}.") }
        return dispensers to frequent
    }

    private fun createModel(modelName: String, level: ThinkingLevel?): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                if (level != null && level != ThinkingLevel.MINIMAL) {
                    thinkingConfig = thinkingConfig { thinkingLevel = level }
                }
                temperature = 0.3f
            },
            systemInstruction = content {
                text(
                    "You are a campus facilities data analyst. Given metrics per facility, " +
                        "rank which water dispensers may run out soon and which facilities have frequent problems. " +
                        "Return ONLY JSON: {\"dispensersRunOut\":[{\"facilityId\":\"...\",\"reason\":\"...\"}],\"frequentProblems\":[{\"facilityId\":\"...\",\"reason\":\"...\"}]}. " +
                        "Use only provided facilityIds. Short reasons (<=15 words)."
                )
            }
        )

    private val primaryModel by lazy { createModel(AiModelIds.PRIMARY_MODEL_ID, ThinkingLevel.LOW) }
    private val fallbackModel by lazy { createModel(AiModelIds.FALLBACK_MODEL_ID, null) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val m = e.message.orEmpty().lowercase()
            return "429" in m || "503" in m || "504" in m || "unavailable" in m || "overloaded" in m
        }
        return false
    }

    private fun buildPrompt(metrics: List<FacilityMetrics>): String {
        val sb = StringBuilder()
        sb.appendLine("Facility metrics (JSON):")
        metrics.forEach { m ->
            sb.appendLine("{\"id\":\"${m.facilityId}\",\"name\":\"${m.facilityName}\",\"type\":\"${m.type}\",\"reports\":${m.reportCount},\"daysSinceLastEmpty\":${m.daysSinceLastEmpty ?: -1},\"recurringTags\":${m.recurringTags}}")
        }
        sb.appendLine("Rank dispensers that may run out soon and facilities with frequent problems.")
        return sb.toString()
    }

    suspend fun analyze(reports: List<TechnicianReport>, facilities: List<CampusFacilityPin>): Triple<List<InsightItem>, List<InsightItem>, Boolean> {
        val useSample = reports.size < 3
        val sourceReports = if (useSample) DemoReportData.sampleReports else reports
        val metrics = buildMetrics(sourceReports, facilities)
        if (metrics.isEmpty()) return Triple(emptyList(), emptyList(), useSample)

        val (detDisp, detFreq) = deterministicRank(metrics)

        var disp: List<InsightItem>? = null
        var freq: List<InsightItem>? = null
        try {
            val prompt = buildPrompt(metrics)
            for (model in listOf(primaryModel, fallbackModel)) {
                try {
                    val text = withTimeout(AiModelIds.PRIMARY_TIMEOUT_MS) {
                        model.generateContent(prompt).text?.trim().orEmpty()
                    }
                    val cleaned = text.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                    val obj = JSONObject(cleaned)
                    val dArr = obj.optJSONArray("dispensersRunOut") ?: JSONArray()
                    val fArr = obj.optJSONArray("frequentProblems") ?: JSONArray()
                    val nameById = metrics.associate { it.facilityId to it.facilityName }
                    val dList = mutableListOf<InsightItem>()
                    for (i in 0 until dArr.length()) {
                        val o = dArr.optJSONObject(i) ?: continue
                        val id = o.optString("facilityId")
                        if (id.isBlank() || id !in nameById) continue
                        dList.add(InsightItem(id, nameById[id]!!, o.optString("reason").ifBlank { "May run out soon." }))
                    }
                    val fList = mutableListOf<InsightItem>()
                    for (i in 0 until fArr.length()) {
                        val o = fArr.optJSONObject(i) ?: continue
                        val id = o.optString("facilityId")
                        if (id.isBlank() || id !in nameById) continue
                        fList.add(InsightItem(id, nameById[id]!!, o.optString("reason").ifBlank { "Frequent problems." }))
                    }
                    if (dList.isNotEmpty() || fList.isNotEmpty()) {
                        disp = dList.ifEmpty { detDisp }
                        freq = fList.ifEmpty { detFreq }
                        break
                    }
                } catch (e: Exception) {
                    if (!isTransient(e)) break
                    Log.w(TAG, "AI transient error", e)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "AI failed", e)
        }
        return Triple(disp ?: detDisp, freq ?: detFreq, useSample)
    }
}