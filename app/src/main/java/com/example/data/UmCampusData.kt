package com.example.data

import com.example.data.model.CampusFacilityPin
import com.example.data.model.DemoStudentAccount
import com.example.data.model.EcoReward
import com.example.data.model.FacilityReview
import com.example.data.model.FacilityStatus
import com.example.data.model.FacilityType
import com.example.data.model.UmFaculty
import com.example.data.model.WaterQuestMission
import com.google.firebase.Timestamp
import java.util.Date

object UmCampusData {
    const val UM_CAMPUS_LAT = 3.1209
    const val UM_CAMPUS_LNG = 101.6538
    const val UM_MAINTENANCE_EMAIL = "hep_maintenance@um.edu.my"

    val sampleTechnicianAccounts: List<DemoStudentAccount> = listOf(
        DemoStudentAccount(
            id = "demo_tech_1",
            fullName = "Mili Admin Ahmad",
            siswaEmail = "tech.ahmad@um.edu.my",
            facultyName = "Faculty of Engineering",
            matricNumber = "TECH001",
            role = "technician"
        )
    )

    val sampleGoogleAccounts: List<DemoStudentAccount> = listOf(
        DemoStudentAccount(
            id = "demo_nadiyah",
            fullName = "Nadiyah Aqilah",
            siswaEmail = "24211204@siswa.um.edu.my",
            facultyName = "Faculty of Computer Science & Information Technology",
            matricNumber = "24211204"
        ),
        DemoStudentAccount(
            id = "demo_ahmad",
            fullName = "Ahmad Danial",
            siswaEmail = "24108832@siswa.um.edu.my",
            facultyName = "Faculty of Business and Economics",
            matricNumber = "24108832"
        ),
        DemoStudentAccount(
            id = "demo_aisyah",
            fullName = "Aisyah Humaira",
            siswaEmail = "23004195@siswa.um.edu.my",
            facultyName = "Faculty of Science",
            matricNumber = "23004195"
        )
    )

    val faculties: List<UmFaculty> = listOf(
        UmFaculty(
            id = "fsktm",
            code = "FSKTM",
            name = "Faculty of Computer Science & Information Technology",
            latitude = 3.1282,
            longitude = 101.6505
        ),
        UmFaculty(
            id = "fbe",
            code = "FBE",
            name = "Faculty of Business and Economics",
            latitude = 3.1187,
            longitude = 101.6524
        ),
        UmFaculty(
            id = "fs",
            code = "FS",
            name = "Faculty of Science",
            latitude = 3.1213,
            longitude = 101.6535
        ),
        UmFaculty(
            id = "fk",
            code = "FK",
            name = "Faculty of Engineering",
            latitude = 3.1169,
            longitude = 101.6548
        ),
        UmFaculty(
            id = "fass",
            code = "FASS",
            name = "Faculty of Arts and Social Sciences",
            latitude = 3.1214,
            longitude = 101.6562
        ),
        UmFaculty(
            id = "fol",
            code = "FOL",
            name = "Faculty of Law",
            latitude = 3.1194,
            longitude = 101.6579
        ),
        UmFaculty(
            id = "fbe_built",
            code = "FBE (Built Env)",
            name = "Faculty of Built Environment",
            latitude = 3.1230,
            longitude = 101.6520
        ),
        UmFaculty(
            id = "fll",
            code = "FLL",
            name = "Faculty of Languages and Linguistics",
            latitude = 3.1228,
            longitude = 101.6574
        )
    )

    val facilityPins: List<CampusFacilityPin> = listOf(
        // FSKTM
        CampusFacilityPin(
            id = "fsktm_disp_1",
            facultyId = "fsktm",
            facultyCode = "FSKTM",
            facultyName = "Faculty of Computer Science & Information Technology",
            name = "FSKTM Block A Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Block A, Ground Floor Foyer",
            status = FacilityStatus.WORKING,
            latitude = 3.12845,
            longitude = 101.65020,
            baseRatingSum = 14,
            baseReviewCount = 3
        ),
        CampusFacilityPin(
            id = "fsktm_rest_1",
            facultyId = "fsktm",
            facultyCode = "FSKTM",
            facultyName = "Faculty of Computer Science & Information Technology",
            name = "FSKTM Block B Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Block B, Level 1 Near Micro Lab",
            status = FacilityStatus.WORKING,
            latitude = 3.12790,
            longitude = 101.65095,
            baseRatingSum = 12,
            baseReviewCount = 3
        ),
        // FBE (Business & Economics)
        CampusFacilityPin(
            id = "fbe_disp_1",
            facultyId = "fbe",
            facultyCode = "FBE",
            facultyName = "Faculty of Business and Economics",
            name = "FBE Azman Hashim Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Level 1, Atrium Walkway",
            status = FacilityStatus.WORKING,
            latitude = 3.11895,
            longitude = 101.65210,
            baseRatingSum = 9,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fbe_rest_1",
            facultyId = "fbe",
            facultyCode = "FBE",
            facultyName = "Faculty of Business and Economics",
            name = "FBE Auditorium Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Ground Floor, Main Lecture Wing",
            status = FacilityStatus.LOW_WATER,
            latitude = 3.11840,
            longitude = 101.65280,
            baseRatingSum = 7,
            baseReviewCount = 2
        ),
        // Faculty of Science
        CampusFacilityPin(
            id = "fs_disp_1",
            facultyId = "fs",
            facultyCode = "FS",
            facultyName = "Faculty of Science",
            name = "FS Chemistry Wing Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Chemistry Block, Level 1",
            status = FacilityStatus.LOW_WATER,
            latitude = 3.12160,
            longitude = 101.65315,
            baseRatingSum = 7,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fs_rest_1",
            facultyId = "fs",
            facultyCode = "FS",
            facultyName = "Faculty of Science",
            name = "FS Dewan Kuliah 1 Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "DK1 Corridor, Ground Floor",
            status = FacilityStatus.WORKING,
            latitude = 3.12095,
            longitude = 101.65395,
            baseRatingSum = 8,
            baseReviewCount = 2
        ),
        // Faculty of Engineering
        CampusFacilityPin(
            id = "fk_disp_1",
            facultyId = "fk",
            facultyCode = "FK",
            facultyName = "Faculty of Engineering",
            name = "Engineering Tower Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Block J, Level 2 Student Lounge",
            status = FacilityStatus.WORKING,
            latitude = 3.11720,
            longitude = 101.65445,
            baseRatingSum = 10,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fk_rest_1",
            facultyId = "fk",
            facultyCode = "FK",
            facultyName = "Faculty of Engineering",
            name = "Engineering Workshop Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Block K, Ground Floor",
            status = FacilityStatus.MAINTENANCE,
            latitude = 3.11655,
            longitude = 101.65525,
            baseRatingSum = 5,
            baseReviewCount = 2
        ),
        // FASS
        CampusFacilityPin(
            id = "fass_disp_1",
            facultyId = "fass",
            facultyCode = "FASS",
            facultyName = "Faculty of Arts and Social Sciences",
            name = "FASS Cube Water Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "The Cube Study Area, Level 1",
            status = FacilityStatus.WORKING,
            latitude = 3.12170,
            longitude = 101.65585,
            baseRatingSum = 9,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fass_rest_1",
            facultyId = "fass",
            facultyCode = "FASS",
            facultyName = "Faculty of Arts and Social Sciences",
            name = "FASS Main Wing Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Block A, Level 2",
            status = FacilityStatus.WORKING,
            latitude = 3.12105,
            longitude = 101.65655,
            baseRatingSum = 8,
            baseReviewCount = 2
        ),
        // Faculty of Law
        CampusFacilityPin(
            id = "fol_disp_1",
            facultyId = "fol",
            facultyCode = "FOL",
            facultyName = "Faculty of Law",
            name = "Law Library Foyer Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Ground Floor, Moot Court Wing",
            status = FacilityStatus.WORKING,
            latitude = 3.11970,
            longitude = 101.65755,
            baseRatingSum = 10,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fol_rest_1",
            facultyId = "fol",
            facultyCode = "FOL",
            facultyName = "Faculty of Law",
            name = "Law Auditorium Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Level 1, East Corridor",
            status = FacilityStatus.WORKING,
            latitude = 3.11905,
            longitude = 101.65825,
            baseRatingSum = 9,
            baseReviewCount = 2
        ),
        // Built Environment
        CampusFacilityPin(
            id = "fbe_built_disp_1",
            facultyId = "fbe_built",
            facultyCode = "FBE (Built Env)",
            facultyName = "Faculty of Built Environment",
            name = "Mercu Alam Bina Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Level 2 Studio Lobby",
            status = FacilityStatus.WORKING,
            latitude = 3.12330,
            longitude = 101.65165,
            baseRatingSum = 9,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fbe_built_rest_1",
            facultyId = "fbe_built",
            facultyCode = "FBE (Built Env)",
            facultyName = "Faculty of Built Environment",
            name = "Alam Bina Studio Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Level 3, Architecture Wing",
            status = FacilityStatus.LOW_WATER,
            latitude = 3.12270,
            longitude = 101.65240,
            baseRatingSum = 7,
            baseReviewCount = 2
        ),
        // Languages and Linguistics
        CampusFacilityPin(
            id = "fll_disp_1",
            facultyId = "fll",
            facultyCode = "FLL",
            facultyName = "Faculty of Languages and Linguistics",
            name = "FLL Student Lounge Dispenser",
            type = FacilityType.DISPENSER,
            floorWing = "Ground Floor Courtyard",
            status = FacilityStatus.MAINTENANCE,
            latitude = 3.12315,
            longitude = 101.65710,
            baseRatingSum = 5,
            baseReviewCount = 2
        ),
        CampusFacilityPin(
            id = "fll_rest_1",
            facultyId = "fll",
            facultyCode = "FLL",
            facultyName = "Faculty of Languages and Linguistics",
            name = "FLL Tutorial Wing Restroom",
            type = FacilityType.RESTROOM,
            floorWing = "Level 1, Tutorial Block",
            status = FacilityStatus.WORKING,
            latitude = 3.12245,
            longitude = 101.65780,
            baseRatingSum = 8,
            baseReviewCount = 2
        )
    )

    val starterReviewsByFacility: Map<String, List<FacilityReview>> = mapOf(
        "fsktm_disp_1" to listOf(
            sampleReview("s1", "fsktm_disp_1", "Aina S.", "FSKTM", 5, "Ice cold water and clean spout! Great between labs.", 1),
            sampleReview("s2", "fsktm_disp_1", "Haziq R.", "FSKTM", 5, "Fast refill pressure, right outside Block A foyer.", 3),
            sampleReview("s3", "fsktm_disp_1", "Mei Lin", "FSKTM", 4, "Working well, slight queue at 1pm.", 5)
        ),
        "fsktm_rest_1" to listOf(
            sampleReview("s4", "fsktm_rest_1", "Farah N.", "FSKTM", 4, "Clean floors and soap dispenser is full.", 2),
            sampleReview("s5", "fsktm_rest_1", "Daniel K.", "FSKTM", 4, "Good ventilation, locks all work properly.", 4),
            sampleReview("s6", "fsktm_rest_1", "Syafiq", "FS", 4, "Easy to find near the Micro Lab.", 7)
        ),
        "fbe_disp_1" to listOf(
            sampleReview("s7", "fbe_disp_1", "Nurul H.", "FBE", 5, "Chilled water available all afternoon!", 2),
            sampleReview("s8", "fbe_disp_1", "Jason T.", "FBE", 4, "Clean area, shaded spot near atrium.", 6)
        ),
        "fbe_rest_1" to listOf(
            sampleReview("s9", "fbe_rest_1", "Amirah", "FBE", 4, "Clean stalls, though tap pressure is a bit low.", 1),
            sampleReview("s10", "fbe_rest_1", "Wei Jie", "FBE", 3, "Noticeable drop in water pressure after noon.", 4)
        ),
        "fs_disp_1" to listOf(
            sampleReview("s11", "fs_disp_1", "Kavitha", "FS", 4, "Filter indicator is green, water flows slightly slow.", 2),
            sampleReview("s12", "fs_disp_1", "Irfan", "FS", 3, "Warm water option empty, cold still works.", 5)
        ),
        "fk_rest_1" to listOf(
            sampleReview("s13", "fk_rest_1", "Zulhilmi", "FK", 2, "One cubicle lock broken and sink leaking.", 1),
            sampleReview("s14", "fk_rest_1", "Ariff", "FK", 3, "Maintenance cone placed outside right now.", 3)
        ),
        "fll_disp_1" to listOf(
            sampleReview("s15", "fll_disp_1", "Siti Z.", "FLL", 2, "Dispenser showing service light since morning.", 1),
            sampleReview("s16", "fll_disp_1", "Rachel", "FLL", 3, "Reported to technician, waiting for filter swap.", 2)
        )
    )

    private fun sampleReview(
        id: String,
        facilityId: String,
        authorName: String,
        authorFaculty: String,
        rating: Long,
        comment: String,
        daysAgo: Int
    ): FacilityReview {
        val millis = System.currentTimeMillis() - daysAgo * 24L * 60L * 60L * 1000L
        return FacilityReview(
            id = id,
            userId = "sample_$id",
            campus = "UM",
            facilityId = facilityId,
            authorName = authorName,
            authorFaculty = authorFaculty,
            rating = rating,
            comment = comment,
            createdAt = Timestamp(Date(millis)),
            updatedAt = Timestamp(Date(millis))
        )
    }

    val dailyMissions: List<WaterQuestMission> = listOf(
        WaterQuestMission(
            id = "mission_refill",
            title = "Refill reusable bottle at a faculty dispenser",
            subtitle = "Log a sustainable campus hydration check-in",
            points = 30
        ),
        WaterQuestMission(
            id = "mission_rate",
            title = "Rate a faculty restroom or dispenser",
            subtitle = "Help UM students find the cleanest spots",
            points = 25
        ),
        WaterQuestMission(
            id = "mission_report",
            title = "Spot & report a leaking tap or empty tank",
            subtitle = "Keep campus water & sanitation running smoothly",
            points = 40
        ),
        WaterQuestMission(
            id = "mission_explore",
            title = "Verify 2 faculty water stations today",
            subtitle = "Tap pins across two UM faculties on the map",
            points = 20
        )
    )

    val ecoRewards: List<EcoReward> = listOf(
        EcoReward(
            id = "reward_sticker",
            title = "Mili Lotus Sticker Pack",
            partner = "UM Sustainability Hub",
            costPoints = 80
        ),
        EcoReward(
            id = "reward_cafe",
            title = "RM5 Eco-Tumbler Drink Voucher",
            partner = "UM KK12 & FSKTM Cafe",
            costPoints = 150
        ),
        EcoReward(
            id = "reward_straw",
            title = "Stainless Steel Straw Kit",
            partner = "UM Zero Waste Club",
            costPoints = 220
        ),
        EcoReward(
            id = "reward_flask",
            title = "Mili Insulated Campus Flask",
            partner = "UM WaterQuest Grand Prize",
            costPoints = 400
        )
    )

    val issueQuickTags: List<String> = listOf(
        "Empty Dispenser",
        "Leaking Tap",
        "Unclean Toilet",
        "Broken Lock",
        "Low Water Pressure",
        "No Soap / Tissue"
    )

    fun isValidUmEmail(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        val emailRegex = Regex("^[a-z0-9._%+\\-]+@(siswa\\.um\\.edu\\.my|staff\\.um\\.edu\\.my|um\\.edu\\.my)$")
        return emailRegex.matches(trimmed)
    }

    fun isStaffEmail(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        return (trimmed.endsWith("@um.edu.my") && !trimmed.endsWith("@siswa.um.edu.my")) ||
            trimmed.endsWith("@staff.um.edu.my")
    }

    fun isAdminEmail(email: String): Boolean {
        val trimmed = email.trim().lowercase()
        return isStaffEmail(trimmed) || trimmed.endsWith("@gmail.com")
    }

    fun inferMatricFromEmail(email: String): String {
        val localPart = email.trim().substringBefore("@")
        val digits = localPart.filter { it.isDigit() }
        return if (digits.length >= 6) digits else localPart.uppercase().take(10).ifBlank { "UM240001" }
    }

    fun inferFacultyFromEmail(email: String): UmFaculty {
        val lower = email.lowercase()
        return when {
            "fsktm" in lower || "cs" in lower -> faculties[0]
            "fbe" in lower || "econ" in lower || "biz" in lower -> faculties[1]
            "science" in lower || ".fs" in lower -> faculties[2]
            "eng" in lower || "fk" in lower -> faculties[3]
            "arts" in lower || "fass" in lower -> faculties[4]
            "law" in lower || "fol" in lower -> faculties[5]
            "built" in lower || "arch" in lower -> faculties[6]
            "lang" in lower || "fll" in lower -> faculties[7]
            "med" in lower || "fom" in lower -> faculties[8]
            else -> faculties[0]
        }
    }

    fun rankTitleForPoints(points: Long): String = when {
        points >= 500 -> "UM Lotus Guardian"
        points >= 250 -> "Campus Eco Champion"
        points >= 100 -> "Aqua Explorer"
        else -> "Freshwater Sprout"
    }
}
