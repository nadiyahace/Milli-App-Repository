package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GeminiAiRepository
import com.example.data.MapsGroundingResult
import com.example.data.ai.FacilityRecommender
import com.example.data.ai.PredictiveInsights
import com.example.data.ai.FacilityRecommendationUiState
import com.example.data.ai.ReportEmailGenerator
import com.example.data.ai.ReportEmailInput
import com.example.data.model.Notification
import com.example.data.MiliRepository
import com.example.data.UmCampusData
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.EcoReward
import com.example.data.model.FacilityReview
import com.example.data.model.FacultyLeaderboardEntry
import com.example.data.model.TechnicianReport
import com.example.data.model.UserProfile
import com.example.data.model.UserReviewHistory
import com.example.data.model.WaterQuestMission
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiDraftUiState {
    data object Idle : AiDraftUiState
    data object Loading : AiDraftUiState
    data class Streaming(val text: String) : AiDraftUiState
    data class Success(val text: String) : AiDraftUiState
    data class Error(val message: String) : AiDraftUiState
}

sealed interface MapsGroundingUiState {
    data object Idle : MapsGroundingUiState
    data object Loading : MapsGroundingUiState
    data class Success(val result: MapsGroundingResult) : MapsGroundingUiState
    data class Error(val message: String) : MapsGroundingUiState
}

class MiliViewModel(
    private val repository: MiliRepository,
    private val geminiAiRepository: GeminiAiRepository,
    private val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error in MiliViewModel", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync campus data."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = initial
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow()

    val facilityReviewsState: StateFlow<UiState<List<FacilityReview>>> =
        repository.observeFacilityReviews().toUiStateFlow()

    val userReviewsState: StateFlow<UiState<List<UserReviewHistory>>> =
        repository.observeUserReviews(currentUserId).toUiStateFlow()

    val userReportsState: StateFlow<UiState<List<TechnicianReport>>> =
        repository.observeUserReports(currentUserId).toUiStateFlow()

    val sharedReportsState: StateFlow<UiState<List<TechnicianReport>>> =
        repository.observeSharedReports().toUiStateFlow()

    val notificationsState: StateFlow<UiState<List<Notification>>> =
        userProfileState.flatMapLatest { profile ->
            val isTech = (profile as? UiState.Success)?.data?.role == "technician"
            repository.observeNotifications(currentUserId, isTech).toUiStateFlow()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<FacultyLeaderboardEntry>>> =
        repository.observeFacultyLeaderboard().toUiStateFlow()

    private val _emailDraftState = MutableStateFlow<AiDraftUiState>(AiDraftUiState.Idle)
    val emailDraftState: StateFlow<AiDraftUiState> = _emailDraftState.asStateFlow()

    private val _mapsGroundingState = MutableStateFlow<MapsGroundingUiState>(MapsGroundingUiState.Idle)
    val mapsGroundingState: StateFlow<MapsGroundingUiState> = _mapsGroundingState.asStateFlow()

    private val _recommendationState = MutableStateFlow<FacilityRecommendationUiState>(FacilityRecommendationUiState.Idle)
    val recommendationState: StateFlow<FacilityRecommendationUiState> = _recommendationState.asStateFlow()

    private val _insightsState = MutableStateFlow<PredictiveInsights.InsightsUiState>(PredictiveInsights.InsightsUiState.Idle)
    val insightsState: StateFlow<PredictiveInsights.InsightsUiState> = _insightsState.asStateFlow()
    private var insightsCache: Pair<PredictiveInsights.InsightsUiState.Success, Long>? = null
    private var lastInsightsReportsHash: Int = 0

    private val recommendationCache = mutableMapOf<String, Pair<FacilityRecommendationUiState.Success, Long>>()
    private var lastRecommendationReportsHash: Int = 0

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun initializeStudentProfile(
        fullName: String,
        siswaEmail: String,
        googleEmail: String,
        facultyName: String,
        matricNumber: String,
        role: String = "student"
    ) {
        viewModelScope.launch {
            val result = repository.ensureUserProfileAndLeaderboard(
                fullName = fullName,
                siswaEmail = siswaEmail,
                googleEmail = googleEmail,
                facultyName = facultyName,
                matricNumber = matricNumber,
                role = role
            )
            result.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to initialize profile."
            }
        }
    }

    fun updateStudentIdentity(
        fullName: String,
        siswaEmail: String,
        facultyName: String,
        matricNumber: String
    ) {
        viewModelScope.launch {
            val result = repository.updateStudentIdentity(
                fullName = fullName,
                siswaEmail = siswaEmail,
                facultyName = facultyName,
                matricNumber = matricNumber
            )
            result.onSuccess {
                _actionMessage.value = "UM Siswa Mail profile verified and saved!"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update student profile."
            }
        }
    }

    fun submitReview(facility: CampusFacilityPin, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.submitReview(facility, rating, comment, profile)
            result.onSuccess {
                _actionMessage.value = "Review posted! +25 WaterQuest points earned."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not submit review."
            }
        }
    }

    fun generateReportEmailDraft(
        facultyName: String,
        facilityTypeLabel: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val studentName = profile?.fullName?.ifBlank { "UM Student" } ?: "UM Student"
        val siswaEmail = profile?.siswaEmail?.ifBlank { "student@siswa.um.edu.my" } ?: "student@siswa.um.edu.my"
        val matric = profile?.matricNumber?.ifBlank { "22000001" } ?: "22000001"

        viewModelScope.launch {
            _emailDraftState.value = AiDraftUiState.Loading
            try {
                val result = ReportEmailGenerator.generateReportEmail(
                    ReportEmailInput(
                        facultyName = facultyName,
                        facilityTypeLabel = facilityTypeLabel,
                        floorLocation = floorLocation,
                        issueTags = issueTags,
                        description = description,
                        studentName = studentName,
                        siswaEmail = siswaEmail,
                        matricNumber = matric
                    )
                )
                _emailDraftState.value = AiDraftUiState.Success(result.combined())
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Email draft generation timed out", e)
                _emailDraftState.value = AiDraftUiState.Error("Draft generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Email draft generation failed", e)
                _emailDraftState.value = AiDraftUiState.Error(
                    e.localizedMessage ?: "Could not generate email draft."
                )
            }
        }
    }

    fun updateReportStatus(reportId: String, ownerUserId: String, newStatus: String) {
        viewModelScope.launch {
            val result = repository.updateReportStatus(reportId, ownerUserId, newStatus)
            result.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not update report status."
            }.onSuccess {
                _actionMessage.value = "Report status updated."
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun updateDraftText(editedText: String) {
        _emailDraftState.value = AiDraftUiState.Success(editedText)
    }

    fun resetEmailDraft() {
        _emailDraftState.value = AiDraftUiState.Idle
    }

    fun submitTechnicianReport(
        facultyName: String,
        facilityTypeName: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String,
        emailDraft: String,
        onComplete: () -> Unit
    ) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.submitTechnicianReport(
                facultyName = facultyName,
                facilityType = facilityTypeName,
                floorLocation = floorLocation,
                issueTags = issueTags,
                description = description,
                emailDraft = emailDraft,
                profile = profile
            )
            result.onSuccess {
                _actionMessage.value = "Report logged for UM Maintenance! +40 WaterQuest points."
                onComplete()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not submit report."
            }
        }
    }

    fun completeMission(mission: WaterQuestMission) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.completeMission(mission, profile)
            result.onSuccess {
                _actionMessage.value = "Mission completed! +${mission.points} WaterQuest points!"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not complete mission."
            }
        }
    }

    fun claimReward(reward: EcoReward) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.claimReward(reward, profile)
            result.onSuccess {
                _actionMessage.value = "Reward claimed: ${reward.title}! Show this in Profile."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Unable to claim reward."
            }
        }
    }

    fun askMapsGroundedCampusAssistant(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _mapsGroundingState.value = MapsGroundingUiState.Loading
            try {
                val result = geminiAiRepository.searchUmCampusWithMapsGrounding(query.trim())
                _mapsGroundingState.value = MapsGroundingUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Maps grounding query timed out", e)
                _mapsGroundingState.value = MapsGroundingUiState.Error("Google Maps lookup timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Maps grounding query failed", e)
                _mapsGroundingState.value = MapsGroundingUiState.Error(
                    e.localizedMessage ?: "Google Maps campus lookup failed."
                )
            }
        }
    }

    fun requestInsights() {
        val openReports = (sharedReportsState.value as? UiState.Success)?.data.orEmpty()
        val hash = openReports.hashCode()
        if (hash != lastInsightsReportsHash) {
            insightsCache = null
            lastInsightsReportsHash = hash
        }
        val now = System.currentTimeMillis()
        val cached = insightsCache
        if (cached != null && now - cached.second < 5 * 60 * 1000L) {
            _insightsState.value = cached.first
            return
        }
        _insightsState.value = PredictiveInsights.InsightsUiState.Loading
        viewModelScope.launch {
            try {
                val (disp, freq, sample) = PredictiveInsights.analyze(openReports, UmCampusData.facilityPins)
                val state = if (disp.isEmpty() && freq.isEmpty()) {
                    PredictiveInsights.InsightsUiState.Empty("No insights available yet.")
                } else {
                    PredictiveInsights.InsightsUiState.Success(disp, freq, sample)
                }
                if (state is PredictiveInsights.InsightsUiState.Success) {
                    insightsCache = state to now
                }
                _insightsState.value = state
            } catch (e: Exception) {
                Log.e(TAG, "Insights failed", e)
                _insightsState.value = PredictiveInsights.InsightsUiState.Error(
                    e.localizedMessage ?: "Could not load insights."
                )
            }
        }
    }

    fun clearMapsGrounding() {
        _mapsGroundingState.value = MapsGroundingUiState.Idle
    }

    fun requestFacilityRecommendation(pin: CampusFacilityPin) {
        val now = System.currentTimeMillis()
        val cached = recommendationCache[pin.id]
        if (cached != null && now - cached.second < 5 * 60 * 1000L) {
            _recommendationState.value = cached.first
            return
        }
        val openReports = (sharedReportsState.value as? UiState.Success)?.data.orEmpty()
        val hash = openReports.hashCode()
        if (hash != lastRecommendationReportsHash) {
            recommendationCache.clear()
            lastRecommendationReportsHash = hash
        }
        if (!FacilityRecommender.isFaulty(pin, openReports)) {
            _recommendationState.value = FacilityRecommendationUiState.Idle
            return
        }
        _recommendationState.value = FacilityRecommendationUiState.Loading
        viewModelScope.launch {
            try {
                val result = FacilityRecommender.recommend(
                    selected = pin,
                    all = UmCampusData.facilityPins,
                    openReports = openReports
                )
                val state = if (result.candidates.isEmpty()) {
                    FacilityRecommendationUiState.Empty(result.explanation)
                } else {
                    FacilityRecommendationUiState.Success(result.candidates, result.explanation)
                }
                if (state is FacilityRecommendationUiState.Success) {
                    recommendationCache[pin.id] = state to now
                }
                _recommendationState.value = state
            } catch (e: Exception) {
                Log.e(TAG, "Recommendation failed", e)
                _recommendationState.value = FacilityRecommendationUiState.Error(
                    e.localizedMessage ?: "Could not load recommendations."
                )
            }
        }
    }

    private companion object {
        const val TAG = "MiliViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
