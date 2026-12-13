package com.example.ui.report

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.FacilityType
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliIndigo
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealPrimary
import com.example.ui.viewmodel.AiDraftUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportScreen(
    prefilledPin: CampusFacilityPin?,
    draftState: AiDraftUiState,
    onGenerateDraft: (
        facultyName: String,
        facilityTypeLabel: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String
    ) -> Unit,
    onDraftTextChange: (String) -> Unit,
    onSubmitReport: (
        facultyName: String,
        facilityTypeName: String,
        floorLocation: String,
        issueTags: List<String>,
        description: String,
        emailDraft: String
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedFaculty by remember(prefilledPin) {
        mutableStateOf(
            UmCampusData.faculties.firstOrNull { it.name == prefilledPin?.facultyName }
                ?: UmCampusData.faculties.first()
        )
    }
    var facultyExpanded by remember { mutableStateOf(false) }
    var selectedType by remember(prefilledPin) {
        mutableStateOf(prefilledPin?.type ?: FacilityType.DISPENSER)
    }
    var floorLocation by remember(prefilledPin) {
        mutableStateOf(prefilledPin?.floorWing ?: "")
    }
    var selectedTags by remember { mutableStateOf<List<String>>(emptyList()) }
    var description by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val draftText = when (draftState) {
        is AiDraftUiState.Streaming -> draftState.text
        is AiDraftUiState.Success -> draftState.text
        else -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiliBlushBg)
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MiliTealPrimary,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("report_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Report to Mili Admin",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MiliRoseAccent
                    )
                    Text(
                        text = "UM Campus Maintenance (${UmCampusData.UM_MAINTENANCE_EMAIL})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MiliInkMuted
                    )
                }
            }

            // Step 1 & 2: Faculty + Facility Type + Location
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Select UM Faculty",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiliDeepOcean
                    )

                    ExposedDropdownMenuBox(
                        expanded = facultyExpanded,
                        onExpandedChange = { facultyExpanded = !facultyExpanded }
                    ) {
                        OutlinedTextField(
                            value = "${selectedFaculty.code} — ${selectedFaculty.name}",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = facultyExpanded)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MiliTealPrimary,
                                unfocusedBorderColor = MiliInkMuted.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("report_faculty_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = facultyExpanded,
                            onDismissRequest = { facultyExpanded = false }
                        ) {
                            UmCampusData.faculties.forEach { faculty ->
                                DropdownMenuItem(
                                    text = { Text("${faculty.code} — ${faculty.name}") },
                                    onClick = {
                                        selectedFaculty = faculty
                                        facultyExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "2. Facility Type & Specific Location",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiliDeepOcean
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FacilityType.entries.forEach { type ->
                            val active = selectedType == type
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) {
                                    if (type == FacilityType.RESTROOM) MiliTealPrimary else MiliIndigo
                                } else MiliTealGlow.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedType = type }
                                    .testTag("report_type_${type.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (type == FacilityType.RESTROOM) Icons.Filled.Wc else Icons.Filled.WaterDrop,
                                        contentDescription = null,
                                        tint = if (active) Color.White else MiliInkDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = type.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else MiliInkDark
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = floorLocation,
                        onValueChange = {
                            floorLocation = it
                            formError = null
                        },
                        label = { Text("Specific Location / Floor") },
                        placeholder = { Text("e.g., Block A, Level 2 near Lecture Hall") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_location_input")
                    )

                    Text(
                        text = "3. What is wrong?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MiliDeepOcean
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UmCampusData.issueQuickTags.forEach { tag ->
                            val chosen = tag in selectedTags
                            FilterChip(
                                selected = chosen,
                                onClick = {
                                    selectedTags = if (chosen) selectedTags - tag else selectedTags + tag
                                },
                                label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                                leadingIcon = if (chosen) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MiliPinkCard,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            formError = null
                        },
                        label = { Text("Describe the issue") },
                        placeholder = { Text("e.g., Cold water spout is dripping nonstop and tray is overflowing.") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_description_input")
                    )

                    if (formError != null) {
                        Text(
                            text = formError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB3263E)
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                floorLocation.isBlank() -> {
                                    formError = "Please enter the specific floor or wing location."
                                }
                                description.isBlank() && selectedTags.isEmpty() -> {
                                    formError = "Select at least one issue tag or enter a description."
                                }
                                else -> {
                                    formError = null
                                    val descToSend = description.ifBlank {
                                        selectedTags.joinToString(", ")
                                    }
                                    onGenerateDraft(
                                        selectedFaculty.name,
                                        selectedType.label,
                                        floorLocation.trim(),
                                        selectedTags,
                                        descToSend
                                    )
                                }
                            }
                        },
                        enabled = draftState !is AiDraftUiState.Loading,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MiliTealPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("report_generate_email_button")
                    ) {
                        if (draftState is AiDraftUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Drafting with AI...", style = MaterialTheme.typography.titleMedium)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Report Email", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            // AI Email Draft Card
            if (draftState !is AiDraftUiState.Idle) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Email,
                                    contentDescription = null,
                                    tint = MiliPinkCard
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Maintenance Email Draft",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MiliInkDark
                                    )
                                    Text(
                                        text = "To: ${UmCampusData.UM_MAINTENANCE_EMAIL}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MiliInkMuted
                                    )
                                }
                            }
                            if (draftState is AiDraftUiState.Streaming) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MiliTealPrimary,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        if (draftState is AiDraftUiState.Error) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFE5EA),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = draftState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFB3263E),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = draftText,
                                onValueChange = onDraftTextChange,
                                label = { Text("Editable Email Draft") },
                                minLines = 7,
                                maxLines = 14,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("report_email_draft_field")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(draftText))
                                        onShowMessage("Email draft copied to clipboard!")
                                    },
                                    enabled = draftText.isNotBlank(),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("report_copy_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy")
                                }

                                Button(
                                    onClick = {
                                        val finalDesc = description.ifBlank { selectedTags.joinToString(", ") }
                                        onSubmitReport(
                                            selectedFaculty.name,
                                            selectedType.name,
                                            floorLocation.trim(),
                                            selectedTags,
                                            finalDesc,
                                            draftText
                                        )
                                        // Open mail client if available
                                        val subject = draftText.lineSequence()
                                            .firstOrNull { it.startsWith("Subject:", ignoreCase = true) }
                                            ?.removePrefix("Subject:")
                                            ?.trim()
                                            ?: "UM Campus Maintenance Report - ${selectedFaculty.code}"
                                        val mailtoUri = Uri.parse("mailto:${Uri.encode(UmCampusData.UM_MAINTENANCE_EMAIL)}?subject=${Uri.encode(subject)}&body=${Uri.encode(draftText)}")
                                        val mailIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
                                            putExtra(Intent.EXTRA_EMAIL, arrayOf(UmCampusData.UM_MAINTENANCE_EMAIL))
                                            putExtra(Intent.EXTRA_SUBJECT, subject)
                                            putExtra(Intent.EXTRA_TEXT, draftText)
                                        }
                                        val chooser = Intent.createChooser(mailIntent, "Send Maintenance Report via...")
                                        runCatching { context.startActivity(chooser) }.onFailure {
                                            onShowMessage("Report saved! No email client found to launch.")
                                        }
                                    },
                                    enabled = draftText.isNotBlank(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MiliPinkCard,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(48.dp)
                                        .testTag("report_send_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send Report")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
