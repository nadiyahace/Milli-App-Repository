package com.example.ui.technician

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ai.InsightsUiState
import com.example.data.model.TechnicianReport
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliStatusMaintFg

@Composable
fun TechnicianHomeScreen(
    reports: List<TechnicianReport>,
    unreadCount: Int,
    insightsState: InsightsUiState = InsightsUiState.Idle,
    onRequestInsights: () -> Unit = {},
    onOpenNotifications: () -> Unit,
    onStatusChange: (TechnicianReport, String) -> Unit,
    bottomContentPadding: PaddingValues = PaddingValues(bottom = 100.dp)
) {
    LaunchedEffect(Unit) { onRequestInsights() }
    var selectedReport by remember { mutableStateOf<TechnicianReport?>(null) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiliBlushBg)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mili Admin Inbox",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MiliRoseAccent
                    )
                    IconButton(onClick = onOpenNotifications) {
                        Box {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MiliDeepOcean,
                                modifier = Modifier.size(28.dp)
                            )
                            if (unreadCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MiliPinkCard,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Insights${if ((insightsState as? InsightsUiState.Success)?.sampleData == true) " (Sample data)" else ""}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MiliInkDark,
                            fontWeight = FontWeight.Bold
                        )
                        when (insightsState) {
                            is InsightsUiState.Loading -> {
                                Text("Loading insights...", style = MaterialTheme.typography.bodySmall, color = MiliInkMuted)
                            }
                            is InsightsUiState.Success -> {
                                if (insightsState.dispensersRunOut.isNotEmpty()) {
                                    Text("Dispensers may run out soon:", style = MaterialTheme.typography.labelMedium, color = MiliDeepOcean)
                                    insightsState.dispensersRunOut.forEach { i ->
                                        Text("• ${i.facilityName}: ${i.reason}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                                    }
                                }
                                if (insightsState.frequentProblems.isNotEmpty()) {
                                    Text("Frequent problems:", style = MaterialTheme.typography.labelMedium, color = MiliDeepOcean)
                                    insightsState.frequentProblems.forEach { i ->
                                        Text("• ${i.facilityName}: ${i.reason}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                                    }
                                }
                            }
                            is InsightsUiState.Empty -> {
                                Text(insightsState.message, style = MaterialTheme.typography.bodySmall, color = MiliInkMuted)
                            }
                            is InsightsUiState.Error -> {
                                Text(insightsState.message, style = MaterialTheme.typography.bodySmall, color = MiliStatusMaintFg)
                            }
                            else -> Unit
                        }
                    }
                }
            }

            if (reports.isEmpty()) {
                item {
                    Text(
                        text = "No incoming reports yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MiliInkMuted
                    )
                }
            }
            items(reports, key = { it.id }) { report ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${report.facultyName} • ${report.facilityType}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MiliInkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = report.floorLocation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MiliInkMuted
                        )
                        Text(
                            text = report.emailDraft,
                            style = MaterialTheme.typography.bodySmall,
                            color = MiliInkDark,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Status: ${com.example.data.model.ReportStatus.fromStored(report.status).label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MiliDeepOcean,
                            fontWeight = FontWeight.Bold
                        )
                        val statusOptions = listOf(
                            com.example.data.model.ReportStatus.submitted.stored to "New",
                            com.example.data.model.ReportStatus.under_review.stored to "Under Review",
                            com.example.data.model.ReportStatus.under_maintenance.stored to "Under Maintenance",
                            com.example.data.model.ReportStatus.done.stored to "Done"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            statusOptions.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { (value, label) ->
                                        Button(
                                            onClick = { onStatusChange(report, value) },
                                            enabled = report.status != value,
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MiliPinkCard,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = { selectedReport = report }) {
                        Text("View Details", color = MiliDeepOcean)
                    }
                }
            }
        }
    }
    selectedReport?.let { report ->
        Dialog(onDismissRequest = { selectedReport = null }) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Report Details", style = MaterialTheme.typography.titleLarge, color = MiliRoseAccent)
                    Text(text = "Report ID: ${report.id}", style = MaterialTheme.typography.labelSmall, color = MiliInkMuted)
                    Text(text = "Student: ${report.userId}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    Text(text = "Faculty: ${report.facultyName}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    Text(text = "Facility: ${report.facilityType}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    Text(text = "Location: ${report.floorLocation}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    if (report.issueTags.isNotEmpty()) {
                        Text(text = "Tags: ${report.issueTags.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    }
                    Text(text = "Description: ${report.description}", style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    Text(text = "Status: ${com.example.data.model.ReportStatus.fromStored(report.status).label}", style = MaterialTheme.typography.labelMedium, color = MiliDeepOcean, fontWeight = FontWeight.Bold)
                    Text(text = "Email Draft:", style = MaterialTheme.typography.labelMedium, color = MiliDeepOcean)
                    Text(text = report.emailDraft, style = MaterialTheme.typography.bodySmall, color = MiliInkDark)
                    androidx.compose.material3.Button(onClick = { selectedReport = null }, colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MiliPinkCard)) {
                        Text("Close", color = Color.White)
                    }
                }
            }
        }
    }
}