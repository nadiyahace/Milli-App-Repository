package com.example.data

import android.util.Log

import com.example.data.model.CampusFacilityPin
import com.example.data.model.EcoReward
import com.example.data.model.FacilityReview
import com.example.data.model.FacultyLeaderboardEntry
import com.example.data.model.ReportStatus
import com.example.data.model.TechnicianReport
import com.example.data.model.UserProfile
import com.example.data.model.UserReviewHistory
import com.example.data.model.WaterQuestMission
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class MiliRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
    private val isLocalSession: Boolean = false
) {
    // Reactive in-memory store used when signed in via UM Siswa Mail / preview Google account picker
    private val localProfileFlow = MutableStateFlow<UserProfile?>(null)
    private val localFacilityReviewsFlow = MutableStateFlow<List<FacilityReview>>(emptyList())
    private val localUserReviewsFlow = MutableStateFlow<List<UserReviewHistory>>(emptyList())

    // SHARED across ALL local sessions, so student -> technician notifications work
    private companion object {
        val localUserReportsFlow = MutableStateFlow<List<TechnicianReport>>(emptyList())
        val localSharedReportsFlow = MutableStateFlow<List<TechnicianReport>>(emptyList())
        val localNotificationsFlow =
            MutableStateFlow<List<com.example.data.model.Notification>>(emptyList())
    }

    private val localLeaderboardFlow = MutableStateFlow(defaultLeaderboard())

    private fun defaultLeaderboard(): List<FacultyLeaderboardEntry> {
        val starterTotals = mapOf(
            "fsktm" to 420L,
            "fk" to 380L,
            "fs" to 345L,
            "fbe" to 310L,
            "fass" to 260L,
            "fol" to 230L,
            "fbe_built" to 215L,
            "fll" to 190L
        )
        return UmCampusData.faculties.map { faculty ->
            FacultyLeaderboardEntry(
                id = faculty.id,
                campus = "UM",
                facultyCode = faculty.code,
                facultyName = faculty.name,
                totalPoints = starterTotals[faculty.id] ?: 180L,
                reviewCount = 3L,
                reportCount = 1L
            )
        }.sortedByDescending { it.totalPoints }
    }

    private fun useFirestore(): Boolean = !isLocalSession && auth.currentUser != null

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        if (!useFirestore()) return localProfileFlow
        return flow {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile observation." }
            emitAll(
                db.collection("users").document(uid)
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(
                                UserProfile::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        } else null
                    }
            )
        }
    }

    fun observeFacilityReviews(): Flow<List<FacilityReview>> {
        if (!useFirestore()) return localFacilityReviewsFlow
        return db.collection("facility_reviews")
            .whereEqualTo("campus", "UM")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FacilityReview::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeUserReviews(userId: String): Flow<List<UserReviewHistory>> {
        if (!useFirestore()) return localUserReviewsFlow
        return flow {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user review observation." }
            emitAll(
                db.collection("users").document(uid).collection("reviews")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            UserReviewHistory::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        }
    }

    fun observeSharedReports(): Flow<List<TechnicianReport>> {
        if (!useFirestore()) return localSharedReportsFlow
        return db.collection("reports")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TechnicianReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
    }

    fun observeNotifications(userId: String, includeTechnician: Boolean = false): Flow<List<com.example.data.model.Notification>> {
        if (!useFirestore()) {
            return localNotificationsFlow.map { all ->
                dedupStudentStatusNotifications(
                    all.filter { n ->
                        n.recipientUserId == userId ||
                                (includeTechnician && n.recipientRole == "technician")
                    }
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        }
        val ownFlow = db.collection("notifications")
            .whereEqualTo("recipientUserId", userId)
            .snapshots()
            .map { snapshot ->
                dedupStudentStatusNotifications(
                    snapshot.toObjects(
                        com.example.data.model.Notification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        if (!includeTechnician) {
            return ownFlow
        }
        // Technicians also receive notifications addressed to the technician role.
        val technicianFlow = db.collection("notifications")
            .whereEqualTo("recipientRole", "technician")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    com.example.data.model.Notification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        return kotlinx.coroutines.flow.combine(ownFlow, technicianFlow) { a, b ->
            (a + b).distinctBy { if (it.id.isBlank()) "${it.type}_${it.relatedReportId}_${it.createdAt?.seconds}" else it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
    }

    fun observeUserReports(userId: String): Flow<List<TechnicianReport>> {
        if (!useFirestore()) {
            return localUserReportsFlow.map { all -> all.filter { it.userId == userId } }
        }
        return flow {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user report observation." }
            emitAll(
                db.collection("users").document(uid).collection("reports")
                    .snapshots()
                    .map { snapshot ->
                        snapshot.toObjects(
                            TechnicianReport::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                    }
            )
        }
    }

    fun observeFacultyLeaderboard(): Flow<List<FacultyLeaderboardEntry>> {
        if (!useFirestore()) return localLeaderboardFlow
        val validIds = UmCampusData.faculties.map { it.id }.toSet()
        return db.collection("faculty_leaderboard")
            .whereEqualTo("campus", "UM")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FacultyLeaderboardEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                    .filter { it.id in validIds || UmCampusData.faculties.any { f -> f.name == it.facultyName } }
                    .sortedByDescending { it.totalPoints }
            }
    }

    suspend fun ensureUserProfileAndLeaderboard(
        fullName: String,
        siswaEmail: String,
        googleEmail: String,
        facultyName: String,
        matricNumber: String,
        role: String = "student",
        allowRoleRepair: Boolean = false
    ): Result<Unit> {
        val safeName = fullName.trim().ifBlank { "UM Student" }.take(100)
        val safeGoogleEmail = googleEmail.trim().take(160)
        val safeEmail = siswaEmail.trim()
            .ifBlank { safeGoogleEmail }
            .ifBlank { "student@siswa.um.edu.my" }
            .take(160)
        val safeFaculty = facultyName.trim().ifBlank { UmCampusData.faculties.first().name }.take(120)
        val safeMatric = matricNumber.trim().ifBlank { UmCampusData.inferMatricFromEmail(safeEmail) }.take(32)

        if (!useFirestore()) {
            val current = localProfileFlow.value
            if (current == null) {
                localProfileFlow.value = UserProfile(
                    id = safeMatric,
                    userId = safeMatric,
                    fullName = safeName,
                    siswaEmail = safeEmail,
                    googleEmail = safeGoogleEmail,
                    faculty = safeFaculty,
                    matricNumber = safeMatric,
                    role = role,
                    points = 50L,
                    completedMissionIds = emptyList(),
                    claimedRewardIds = emptyList(),
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
            } else if (allowRoleRepair && current.role != role) {
                localProfileFlow.value = current.copy(role = role, updatedAt = Timestamp.now())
            }
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val existing = userRef.get().await()
            val existingRole = existing.getString("role")
            val roleMismatch = existingRole.isNullOrBlank() || existingRole != role
            if (existing.exists() && allowRoleRepair && roleMismatch) {
                // Repair a stale or missing role by recreating the owner profile.
                userRef.delete().await()
            }
            val shouldCreate = !existing.exists() || (allowRoleRepair && roleMismatch)
            if (shouldCreate) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "siswaEmail" to safeEmail,
                    "googleEmail" to safeGoogleEmail,
                    "faculty" to safeFaculty,
                    "matricNumber" to safeMatric,
                    "role" to role,
                    "points" to 50L,
                    "completedMissionIds" to emptyList<String>(),
                    "claimedRewardIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(payload).await()
            }

            try {
                val existingBoard = db.collection("faculty_leaderboard")
                    .whereEqualTo("campus", "UM")
                    .get()
                    .await()
                if (existingBoard.isEmpty) {
                    defaultLeaderboard().forEach { entry ->
                        db.collection("faculty_leaderboard").document(entry.id).set(
                            mapOf(
                                "campus" to "UM",
                                "facultyCode" to entry.facultyCode,
                                "facultyName" to entry.facultyName,
                                "totalPoints" to entry.totalPoints,
                                "reviewCount" to entry.reviewCount,
                                "reportCount" to entry.reportCount,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            } catch (e: Exception) {
                Log.w("MiliRepository", "Leaderboard check/seed skipped: ${e.message}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateStudentIdentity(
        fullName: String,
        siswaEmail: String,
        facultyName: String,
        matricNumber: String
    ): Result<Unit> {
        val emailToCheck = siswaEmail.trim().lowercase()
        if (!UmCampusData.isValidUmEmail(emailToCheck) && !emailToCheck.endsWith("@gmail.com")) {
            return Result.failure(
                IllegalArgumentException("Please use a valid UM Siswa Mail (@siswa.um.edu.my or @um.edu.my) or a Gmail account.")
            )
        }
        val cleanName = fullName.trim().ifBlank { "UM Student" }.take(100)
        val cleanEmail = siswaEmail.trim().lowercase().take(160)
        val cleanFaculty = facultyName.trim().take(120)
        val cleanMatric = matricNumber.trim().ifBlank {
            UmCampusData.inferMatricFromEmail(cleanEmail)
        }.take(32)

        if (!useFirestore()) {
            val current = localProfileFlow.value ?: UserProfile()
            localProfileFlow.value = current.copy(
                fullName = cleanName,
                siswaEmail = cleanEmail,
                faculty = cleanFaculty,
                matricNumber = cleanMatric,
                updatedAt = Timestamp.now()
            )
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "fullName" to cleanName,
                    "siswaEmail" to cleanEmail,
                    "faculty" to cleanFaculty,
                    "matricNumber" to cleanMatric,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(
        facility: CampusFacilityPin,
        rating: Int,
        comment: String,
        profile: UserProfile
    ): Result<Unit> {
        if (rating !in 1..5) {
            return Result.failure(IllegalArgumentException("Rating must be between 1 and 5 stars."))
        }
        val trimmedComment = comment.trim()
        if (trimmedComment.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a short review comment."))
        }

        val reviewId = "rev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val facultyCode = UmCampusData.faculties
            .firstOrNull { it.name == profile.faculty }?.code ?: "UM"
        val authorName = profile.fullName.trim().ifBlank { "UM Student" }.take(100)

        if (!useFirestore()) {
            val now = Timestamp.now()
            val newReview = FacilityReview(
                id = reviewId,
                userId = profile.userId,
                campus = "UM",
                facilityId = facility.id,
                authorName = authorName,
                authorFaculty = facultyCode,
                rating = rating.toLong(),
                comment = trimmedComment.take(1000),
                createdAt = now,
                updatedAt = now
            )
            localFacilityReviewsFlow.value = listOf(newReview) + localFacilityReviewsFlow.value

            val historyItem = UserReviewHistory(
                id = reviewId,
                userId = profile.userId,
                facilityId = facility.id,
                facilityName = facility.name.take(160),
                facultyName = facility.facultyName.take(120),
                facilityType = facility.type.name,
                rating = rating.toLong(),
                comment = trimmedComment.take(1000),
                createdAt = now,
                updatedAt = now
            )
            localUserReviewsFlow.value = listOf(historyItem) + localUserReviewsFlow.value

            localProfileFlow.value = profile.copy(
                points = (profile.points + 25L).coerceAtMost(100_000L),
                updatedAt = now
            )
            updateLocalLeaderboard(facility.facultyId, pointsDelta = 25L, reviewDelta = 1L, reportDelta = 0L)
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return try {
            val publicReviewPayload = mapOf(
                "userId" to uid,
                "campus" to "UM",
                "facilityId" to facility.id,
                "authorName" to authorName,
                "authorFaculty" to facultyCode,
                "rating" to rating.toLong(),
                "comment" to trimmedComment.take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("facility_reviews").document(reviewId).set(publicReviewPayload).await()

            val userHistoryPayload = mapOf(
                "userId" to uid,
                "facilityId" to facility.id,
                "facilityName" to facility.name.take(160),
                "facultyName" to facility.facultyName.take(120),
                "facilityType" to facility.type.name,
                "rating" to rating.toLong(),
                "comment" to trimmedComment.take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("reviews").document(reviewId)
                .set(userHistoryPayload).await()

            db.collection("users").document(uid).update(
                mapOf(
                    "points" to (profile.points + 25L).coerceAtMost(100_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            incrementFacultyScore(
                facultyId = facility.facultyId,
                pointsDelta = 25L,
                reviewDelta = 1L,
                reportDelta = 0L
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "facility_reviews/$reviewId")
            Result.failure(e)
        }
    }

    suspend fun submitTechnicianReport(
        facultyName: String,
        facilityType: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String,
        emailDraft: String,
        profile: UserProfile
    ): Result<Unit> {
        if (floorLocation.isBlank()) {
            return Result.failure(IllegalArgumentException("Please specify the floor or wing location."))
        }
        if (description.isBlank()) {
            return Result.failure(IllegalArgumentException("Please describe the issue."))
        }

        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val safeDraft = emailDraft.ifBlank {
            "Maintenance Report: $facultyName ($floorLocation) - $description"
        }.take(6000)
        val facultyId = UmCampusData.faculties
            .firstOrNull { it.name == facultyName }?.id ?: "fsktm"

        if (!useFirestore()) {
            val now = Timestamp.now()
            val report = TechnicianReport(
                id = reportId,
                userId = profile.userId,
                facultyName = facultyName.trim().take(120),
                facilityType = facilityType,
                floorLocation = floorLocation.trim().take(160),
                issueTags = issueTags.take(10),
                description = description.trim().take(2000),
                emailDraft = safeDraft,
                recipientEmail = UmCampusData.UM_MAINTENANCE_EMAIL,
                status = ReportStatus.submitted.name,
                createdAt = now,
                updatedAt = now
            )
            localUserReportsFlow.value = listOf(report) + localUserReportsFlow.value
            localSharedReportsFlow.value = listOf(report) + localSharedReportsFlow.value
            localNotificationsFlow.value = listOf(
                com.example.data.model.Notification(
                    id = "notif_submit_${reportId}",
                    recipientUserId = profile.userId,
                    type = "report_submitted",
                    title = "Report submitted",
                    body = "Report for ${facultyName} has been submitted.",
                    relatedReportId = reportId,
                    read = false,
                    createdAt = now
                ),
                com.example.data.model.Notification(
                    id = "notif_${reportId}",
                    recipientRole = "technician",
                    type = "new_report",
                    title = "New Campus Report",
                    body = "${facultyName}: ${description.take(80)}",
                    relatedReportId = reportId,
                    read = false,
                    createdAt = now
                )
            ) + localNotificationsFlow.value
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid/reports/$reportId"
        return try {
            val payload = mapOf(
                "userId" to uid,
                "facultyName" to facultyName.trim().take(120),
                "facilityType" to facilityType,
                "floorLocation" to floorLocation.trim().take(160),
                "issueTags" to issueTags.take(10),
                "description" to description.trim().take(2000),
                "emailDraft" to safeDraft,
                "recipientEmail" to UmCampusData.UM_MAINTENANCE_EMAIL,
                "status" to ReportStatus.submitted.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("reports").document(reportId)
                .set(payload).await()

            db.collection("reports").document(reportId).set(payload).await()

            db.collection("notifications").add(
                mapOf(
                    "recipientUserId" to uid,
                    "recipientRole" to "",
                    "type" to "report_submitted",
                    "title" to "Report submitted",
                    "body" to "Report for ${facultyName} has been submitted.",
                    "relatedReportId" to reportId,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("notifications").add(
                mapOf(
                    "recipientRole" to "technician",
                    "recipientUserId" to "",
                    "type" to "new_report",
                    "title" to "New Campus Report",
                    "body" to "${facultyName}: ${description.trim().take(80)}",
                    "relatedReportId" to reportId,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReportStatus(
        reportId: String,
        ownerUserId: String,
        newStatus: String,
        awardPoints: Boolean = true
    ): Result<Unit> {
        if (!useFirestore()) {
            val now = Timestamp.now()
            fun update(list: MutableList<TechnicianReport>) {
                val idx = list.indexOfFirst { it.id == reportId }
                if (idx >= 0) {
                    val old = list[idx]
                    list[idx] = old.copy(status = newStatus, updatedAt = now, pointsAwarded = if (newStatus == ReportStatus.done.stored) true else old.pointsAwarded)
                }
            }
            update(localUserReportsFlow.value.toMutableList()) // not mutate flow directly; handle below
            // Update flows immutably
            localUserReportsFlow.value = localUserReportsFlow.value.map { if (it.id == reportId) it.copy(status = newStatus, updatedAt = now) else it }
            localSharedReportsFlow.value = localSharedReportsFlow.value.map { if (it.id == reportId) it.copy(status = newStatus, updatedAt = now) else it }
            if (newStatus == ReportStatus.done.stored && awardPoints) {
                // award 40 points locally to owner if not already
                val report = localSharedReportsFlow.value.firstOrNull { it.id == reportId }
                if (report != null && !report.pointsAwarded) {
                    localProfileFlow.value = localProfileFlow.value?.let { p ->
                        if (p.userId == ownerUserId || p.userId.isBlank()) p.copy(points = (p.points + 40L).coerceAtMost(100_000L), updatedAt = now) else p
                    }
                    // update leaderboard by faculty? skip faculty lookup here; increment default fsktm
                    updateLocalLeaderboard("fsktm", pointsDelta = 40L, reviewDelta = 0L, reportDelta = 1L)
                }
            }
            if (newStatus == ReportStatus.done.stored || newStatus == ReportStatus.under_review.stored || newStatus == ReportStatus.under_maintenance.stored) {
                val fixedNotifId = "notif_status_${reportId}_${ownerUserId.ifBlank { "student" }}"
                val updatedNotif = com.example.data.model.Notification(
                    id = fixedNotifId,
                    recipientUserId = ownerUserId,
                    type = "status_changed",
                    title = "Report status updated",
                    body = "Your report is now ${ReportStatus.fromStored(newStatus).label}.",
                    relatedReportId = reportId,
                    read = false,
                    createdAt = now
                )
                localNotificationsFlow.value = listOf(updatedNotif) +
                    localNotificationsFlow.value.filterNot { it.id == fixedNotifId }
            }
            return Result.success(Unit)
        }

        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        // only technicians enforce via rules; client assumes technician role
        val path = "reports/$reportId"
        return try {
            val now = FieldValue.serverTimestamp()
            val reportRef = db.collection("reports").document(reportId)
            val existing = reportRef.get().await()
            val alreadyAwarded = existing.getBoolean("pointsAwarded") == true
            val ownerUid = existing.getString("userId") ?: ownerUserId

            db.collection("reports").document(reportId).update(
                mapOf("status" to newStatus, "updatedAt" to now, "pointsAwarded" to (alreadyAwarded || newStatus == ReportStatus.done.stored))
            ).await()
            db.collection("users").document(ownerUid).collection("reports").document(reportId).update(
                mapOf("status" to newStatus, "updatedAt" to now)
            ).await()

            if (newStatus == ReportStatus.done.stored && !alreadyAwarded && awardPoints) {
                val userRef = db.collection("users").document(ownerUid)
                val userSnap = userRef.get().await()
                val currentPoints = userSnap.getLong("points") ?: 0L
                userRef.update(
                    mapOf("points" to (currentPoints + 40L).coerceAtMost(100_000L), "updatedAt" to FieldValue.serverTimestamp())
                ).await()

                val facultyName = existing.getString("facultyName").orEmpty()
                val facultyId = UmCampusData.faculties.firstOrNull { it.name == facultyName }?.id ?: "fsktm"
                incrementFacultyScore(facultyId = facultyId, pointsDelta = 40L, reviewDelta = 0L, reportDelta = 1L)
            }

            val fixedNotifId = "notif_status_${reportId}_${ownerUid.ifBlank { "student" }}"
            val notifRef = db.collection("notifications").document(fixedNotifId)
            val notifSnap = notifRef.get().await()
            val statusLabel = ReportStatus.fromStored(newStatus).label
            if (notifSnap.exists()) {
                notifRef.update(
                    mapOf(
                        "body" to "Your report is now $statusLabel.",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                notifRef.set(
                    mapOf(
                        "recipientUserId" to ownerUid,
                        "recipientRole" to "",
                        "type" to "status_changed",
                        "title" to "Report status updated",
                        "body" to "Your report is now $statusLabel.",
                        "relatedReportId" to reportId,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeMission(
        mission: WaterQuestMission,
        profile: UserProfile
    ): Result<Unit> {
        if (mission.id in profile.completedMissionIds) {
            return Result.success(Unit)
        }
        val updatedMissions = (profile.completedMissionIds + mission.id).distinct().take(50)
        val facultyId = UmCampusData.faculties
            .firstOrNull { it.name == profile.faculty }?.id ?: "fsktm"

        if (!useFirestore()) {
            localProfileFlow.value = profile.copy(
                points = (profile.points + mission.points).coerceAtMost(100_000L),
                completedMissionIds = updatedMissions,
                updatedAt = Timestamp.now()
            )
            updateLocalLeaderboard(facultyId, pointsDelta = mission.points.toLong(), reviewDelta = 0L, reportDelta = 0L)
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "points" to (profile.points + mission.points).coerceAtMost(100_000L),
                    "completedMissionIds" to updatedMissions,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            incrementFacultyScore(
                facultyId = facultyId,
                pointsDelta = mission.points.toLong(),
                reviewDelta = 0L,
                reportDelta = 0L
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimReward(
        reward: EcoReward,
        profile: UserProfile
    ): Result<Unit> {
        if (reward.id in profile.claimedRewardIds) {
            return Result.failure(IllegalStateException("You have already claimed this reward."))
        }
        if (profile.points < reward.costPoints) {
            return Result.failure(
                IllegalStateException("You need ${reward.costPoints - profile.points} more WaterQuest points.")
            )
        }
        val updatedRewards = (profile.claimedRewardIds + reward.id).distinct().take(50)

        if (!useFirestore()) {
            localProfileFlow.value = profile.copy(
                points = (profile.points - reward.costPoints).coerceAtLeast(0L),
                claimedRewardIds = updatedRewards,
                updatedAt = Timestamp.now()
            )
            return Result.success(Unit)
        }

        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "points" to (profile.points - reward.costPoints).coerceAtLeast(0L),
                    "claimedRewardIds" to updatedRewards,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun updateLocalLeaderboard(
        facultyId: String,
        pointsDelta: Long,
        reviewDelta: Long,
        reportDelta: Long
    ) {
        localLeaderboardFlow.value = localLeaderboardFlow.value.map { entry ->
            if (entry.id == facultyId) {
                entry.copy(
                    totalPoints = entry.totalPoints + pointsDelta,
                    reviewCount = entry.reviewCount + reviewDelta,
                    reportCount = entry.reportCount + reportDelta
                )
            } else entry
        }.sortedByDescending { it.totalPoints }
    }

    private fun dedupStudentStatusNotifications(
        notifications: List<com.example.data.model.Notification>
    ): List<com.example.data.model.Notification> {
        val latestByReport = LinkedHashMap<String, com.example.data.model.Notification>()
        val result = mutableListOf<com.example.data.model.Notification>()
        for (n in notifications) {
            if (n.type == "status_changed" && n.relatedReportId.isNotBlank()) {
                val reportKey = n.relatedReportId
                val existingLatest = latestByReport[reportKey]
                if (existingLatest == null ||
                    (n.createdAt?.seconds ?: 0L) >= (existingLatest.createdAt?.seconds ?: 0L)
                ) {
                    latestByReport[reportKey] = n
                }
            } else {
                result.add(n)
            }
        }
        result.addAll(latestByReport.values)
        return result
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        if (!useFirestore()) {
            localNotificationsFlow.value = localNotificationsFlow.value.map { if (it.id == notificationId) it.copy(read = true) else it }
            return Result.success(Unit)
        }
        return try {
            db.collection("notifications").document(notificationId).update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "notifications/$notificationId")
            Result.failure(e)
        }
    }

    private suspend fun incrementFacultyScore(
        facultyId: String,
        pointsDelta: Long,
        reviewDelta: Long,
        reportDelta: Long
    ) {
        val docRef = db.collection("faculty_leaderboard").document(facultyId)
        val snapshot = docRef.get().await()
        if (snapshot.exists()) {
            val currentPoints = snapshot.getLong("totalPoints") ?: 0L
            val currentReviews = snapshot.getLong("reviewCount") ?: 0L
            val currentReports = snapshot.getLong("reportCount") ?: 0L
            docRef.update(
                mapOf(
                    "totalPoints" to (currentPoints + pointsDelta),
                    "reviewCount" to (currentReviews + reviewDelta),
                    "reportCount" to (currentReports + reportDelta),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}