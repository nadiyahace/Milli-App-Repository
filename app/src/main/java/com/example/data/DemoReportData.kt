package com.example.data

import com.example.data.model.TechnicianReport
import com.example.data.model.ReportStatus
import com.google.firebase.Timestamp

// Clearly-marked sample reports used when no real reports exist.
object DemoReportData {
    val sampleReports: List<TechnicianReport> = listOf(
        TechnicianReport(
            id = "demo_rep_1",
            userId = "demo_student",
            facultyName = "Faculty of Computer Science & Information Technology",
            facilityType = "DISPENSER",
            floorLocation = "Block A, Ground Floor Foyer",
            issueTags = listOf("Empty Dispenser"),
            description = "Dispenser empty since morning.",
            emailDraft = "Subject: UM Campus Maintenance Report\n\nDear UM Maintenance,\n\nDispenser empty.\n\nSincerely,\nDemo Student",
            recipientEmail = "hep_maintenance@um.edu.my",
            status = ReportStatus.submitted.stored,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now()
        )
    )
}