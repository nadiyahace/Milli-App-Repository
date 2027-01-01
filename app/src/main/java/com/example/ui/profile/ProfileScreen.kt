package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.UmCampusData
import com.example.data.model.ReportStatus
import com.example.data.model.TechnicianReport
import com.example.data.model.UserProfile
import com.example.data.model.UserReviewHistory
import com.example.ui.components.MiliStarRatingRow
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliPinkPill
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliTealPrimary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    reviews: List<UserReviewHistory>,
    reports: List<TechnicianReport>,
    sharedReports: List<TechnicianReport> = emptyList(),
    onUpdateIdentity: (fullName: String, siswaEmail: String, faculty: String, matric: String) -> Unit,
    onLogout: () -> Unit,
    bottomContentPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    var selectedHistoryTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }

    val fullName = userProfile?.fullName?.ifBlank { "UM Student" } ?: "UM Student"
    val siswaEmail = userProfile?.siswaEmail?.ifBlank { "22000001@siswa.um.edu.my" } ?: "22000001@siswa.um.edu.my"
    val faculty = userProfile?.faculty?.ifBlank { UmCampusData.faculties.first().name } ?: UmCampusData.faculties.first().name
    val matric = userProfile?.matricNumber?.ifBlank { "22000001" } ?: "22000001"
    val points = userProfile?.points ?: 0L
    val initials = fullName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "UM" }

    val needsSiswaVerification = !UmCampusData.isValidUmEmail(siswaEmail)

    val isAdmin = userProfile?.role == "technician" ||
            siswaEmail.endsWith("@staff.um.edu.my", ignoreCase = true)

    val currentTab = if (selectedHistoryTab > 1) 0 else selectedHistoryTab

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiliBlushBg)
            .then(if (isAdmin) Modifier else Modifier.statusBarsPadding())
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 14.dp,
                bottom = bottomContentPadding.calculateBottomPadding() + 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MiliTealPrimary,
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Profile",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MiliRoseAccent
                            )
                            if (!isAdmin) {
                                Text(
                                    text = UmCampusData.rankTitleForPoints(points),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MiliDeepOcean
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MiliTealLight,
                            modifier = Modifier.size(46.dp)
                        ) {
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("profile_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit Siswa Profile",
                                    tint = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = MiliPinkCard,
                            modifier = Modifier.size(46.dp)
                        ) {
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.testTag("profile_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Log Out",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (needsSiswaVerification && !isAdmin) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MiliCreamYellow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Link your UM Siswa Mail",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MiliInkDark
                                )
                                Text(
                                    text = "Add your @siswa.um.edu.my email and faculty to auto-fill Mili Admin reports.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MiliInkMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = MiliPinkCard)
                            ) {
                                Text("Verify")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Personal Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = MiliRoseAccent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MiliPinkPill.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.5.dp, MiliTealLight, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileDetailRow(label = "Name", value = fullName)
                        ProfileDetailRow(
                            label = if (isAdmin) "Staff Mail" else "Siswa Mail",
                            value = siswaEmail
                        )
                        ProfileDetailRow(label = "Faculty", value = faculty)
                        if (!isAdmin) {
                            ProfileDetailRow(
                                label = "Matric Number",
                                value = matric
                            )
                        }
                        if (!isAdmin) {
                            ProfileDetailRow(label = "WaterQuest Points", value = "$points PTS")
                        }
                    }
                }
            }

            item {
                TabRow(
                    selectedTabIndex = selectedHistoryTab,
                    containerColor = Color.White,
                    contentColor = MiliRoseAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MiliTealLight, RoundedCornerShape(16.dp))
                ) {
                    Tab(
                        selected = currentTab == 0,
                        onClick = { selectedHistoryTab = 0 },
                        text = { Text("My Reviews (${reviews.size})") },
                        icon = { Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    if (!isAdmin) {
                        Tab(
                            selected = currentTab == 1,
                            onClick = { selectedHistoryTab = 1 },
                            text = { Text("My Reports (${reports.size})") },
                            icon = { Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    } else {
                        Tab(
                            selected = currentTab == 1,
                            onClick = { selectedHistoryTab = 1 },
                            text = { Text("Campus Reports (${sharedReports.size})") },
                            icon = { Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }

            if (currentTab == 0) {
                if (reviews.isEmpty() && !isAdmin) {
                    item {
                        EmptyHistoryCard(
                            text = "No facility reviews yet. Tap any UM faculty pin on the Map to leave your first review (+25 pts)!"
                        )
                    }
                } else {
                    items(reviews, key = { it.id }) { rev ->
                        UserReviewCard(rev)
                    }
                }
            } else if (currentTab == 1 && !isAdmin) {
                if (reports.isEmpty()) {
                    item {
                        EmptyHistoryCard(
                            text = "No technician reports submitted yet. Spot a faulty dispenser or restroom to earn +40 pts!"
                        )
                    }
                } else {
                    items(reports, key = { it.id }) { rep ->
                        UserReportCard(rep)
                    }
                }
            } else {
                if (sharedReports.isEmpty()) {
                    item {
                        EmptyHistoryCard(text = "No campus reports yet.")
                    }
                } else {
                    items(sharedReports, key = { it.id }) { rep ->
                        UserReportCard(rep)
                    }
                }
            }

            val myRewards = UmCampusData.ecoRewards.filter {
                it.id in userProfile?.claimedRewardIds.orEmpty()
            }
            if (!isAdmin) {
                item {
                    Text(
                        text = "My Rewards",
                        style = MaterialTheme.typography.titleLarge,
                        color = MiliRoseAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    myRewards.forEach { reward ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MiliCreamYellow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = reward.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MiliInkDark
                                )
                                Text(
                                    text = "Claimed • Redeem at ${reward.partner}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MiliInkMuted
                                )
                            }
                        }
                    }
                    EmptyHistoryCard(
                        text = "Collect more WaterQuest points and claim your rewards in the Activities tab!"
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = MiliRoseAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_logout_full_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out of Mili", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    if (showEditDialog) {
        EditSiswaDialog(
            isAdmin = isAdmin,
            initialName = fullName,
            initialEmail = if (UmCampusData.isValidUmEmail(siswaEmail)) siswaEmail else "",
            initialFaculty = faculty,
            initialMatric = matric,
            onDismiss = { showEditDialog = false },
            onSave = { name, email, fac, mat ->
                onUpdateIdentity(name, email, fac, mat)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MiliRoseAccent
        )
    }
}

@Composable
private fun EmptyHistoryCard(text: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MiliInkMuted,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun UserReviewCard(review: UserReviewHistory) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val dateStr = review.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Just now"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.facilityName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MiliInkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MiliInkMuted
                )
            }
            MiliStarRatingRow(
                rating = review.rating.toDouble(),
                starSize = 16.dp,
                emptyTint = MiliInkMuted.copy(alpha = 0.25f)
            )
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodySmall,
                color = MiliInkDark
            )
        }
    }
}

@Composable
private fun UserReportCard(report: TechnicianReport) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val dateStr = report.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Just now"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.facultyName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MiliDeepOcean,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MiliTealGlow
                ) {
                    Text(
                        text = ReportStatus.fromStored(report.status).label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MiliDeepOcean,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "${report.facilityType} • ${report.floorLocation}",
                style = MaterialTheme.typography.labelMedium,
                color = MiliRoseAccent
            )

            // Display issue tags
            if (report.issueTags.isNotEmpty()) {
                Text(
                    text = report.issueTags.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MiliDeepOcean
                )
            }

            // Display additional description when available
            if (report.description.isNotBlank() &&
                report.description !in report.issueTags
            ) {
                Text(
                    text = report.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MiliInkDark
                )
            }

            Text(
                text = "Sent to ${report.recipientEmail} • $dateStr",
                style = MaterialTheme.typography.labelSmall,
                color = MiliInkMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditSiswaDialog(
    isAdmin: Boolean,
    initialName: String,
    initialEmail: String,
    initialFaculty: String,
    initialMatric: String,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, faculty: String, matric: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var matric by remember { mutableStateOf(initialMatric) }
    var selectedFaculty by remember {
        mutableStateOf(
            UmCampusData.faculties.firstOrNull { it.name == initialFaculty }
                ?: UmCampusData.faculties.first()
        )
    }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MiliTealPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAdmin) "UM Staff Details" else "UM Siswa Details",
                        style = MaterialTheme.typography.titleLarge,
                        color = MiliInkDark
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        error = null
                    },
                    label = {
                        Text(
                            if (isAdmin) "Staff Mail or Gmail"
                            else "Siswa Mail (@siswa.um.edu.my)"
                        )
                    },
                    placeholder = {
                        Text(
                            if (isAdmin) "carssav0404@gmail.com"
                            else "22001234@siswa.um.edu.my"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!isAdmin) {
                    OutlinedTextField(
                        value = matric,
                        onValueChange = { matric = it },
                        label = { Text("Matric Number") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedFaculty.code} — ${selectedFaculty.name}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("UM Faculty") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        UmCampusData.faculties.forEach { fac ->
                            DropdownMenuItem(
                                text = { Text("${fac.code} — ${fac.name}") },
                                onClick = {
                                    selectedFaculty = fac
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB3263E)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val emailOk = if (isAdmin) {
                                UmCampusData.isValidUmEmail(email) || email.trim().lowercase().endsWith("@gmail.com")
                            } else {
                                UmCampusData.isValidUmEmail(email)
                            }
                            if (!emailOk) {
                                error = if (isAdmin) "Must end with @siswa.um.edu.my, @um.edu.my or @gmail.com"
                                else "Must end with @siswa.um.edu.my or @um.edu.my"
                            } else {
                                onSave(
                                    name.trim().ifBlank { "UM Student" },
                                    email.trim().lowercase(),
                                    selectedFaculty.name,
                                    matric.trim().ifBlank {
                                        UmCampusData.inferMatricFromEmail(email)
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MiliTealPrimary
                        )
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
