package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FacilityType(val label: String) {
    RESTROOM("Toilet"),
    DISPENSER("Water Dispenser")
}

enum class FacilityStatus(val label: String) {
    WORKING("Working"),
    LOW_WATER("Low Water"),
    MAINTENANCE("Maintenance")
}

enum class ReportStatus(val label: String) {
    submitted("Submitted"),
    in_review("In Review"),
    resolved("Resolved")
}

data class UmFaculty(
    val id: String,
    val code: String,
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class CampusFacilityPin(
    val id: String,
    val facultyId: String,
    val facultyCode: String,
    val facultyName: String,
    val name: String,
    val type: FacilityType,
    val floorWing: String,
    val status: FacilityStatus,
    val latitude: Double,
    val longitude: Double,
    val baseRatingSum: Int,
    val baseReviewCount: Int
)

data class WaterQuestMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val points: Int
)

data class EcoReward(
    val id: String,
    val title: String,
    val partner: String,
    val costPoints: Int
)

data class DemoStudentAccount(
    val id: String,
    val fullName: String,
    val siswaEmail: String,
    val facultyName: String,
    val matricNumber: String
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val siswaEmail: String = "",
    val googleEmail: String = "",
    val faculty: String = "",
    val matricNumber: String = "",
    val points: Long = 0L,
    val completedMissionIds: List<String> = emptyList(),
    val claimedRewardIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FacilityReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val campus: String = "UM",
    val facilityId: String = "",
    val authorName: String = "",
    val authorFaculty: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReviewHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val facilityId: String = "",
    val facilityName: String = "",
    val facultyName: String = "",
    val facilityType: String = FacilityType.RESTROOM.name,
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TechnicianReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val facultyName: String = "",
    val facilityType: String = FacilityType.DISPENSER.name,
    val floorLocation: String = "",
    val issueTags: List<String> = emptyList(),
    val description: String = "",
    val emailDraft: String = "",
    val recipientEmail: String = "hep_maintenance@um.edu.my",
    val status: String = ReportStatus.submitted.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FacultyLeaderboardEntry(
    @DocumentId val id: String = "",
    val campus: String = "UM",
    val facultyCode: String = "",
    val facultyName: String = "",
    val totalPoints: Long = 0L,
    val reviewCount: Long = 0L,
    val reportCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
