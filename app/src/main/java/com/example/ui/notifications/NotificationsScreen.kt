
package com.example.ui.notifications

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Notification
import com.example.data.model.TechnicianReport
import com.example.data.model.ReportStatus
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliTealPrimary

@Composable
fun NotificationsScreen(
    notifications: List<Notification>,
    reports: List<TechnicianReport> = emptyList(),
    myReports: List<TechnicianReport> = emptyList(),
    onMarkRead: (String) -> Unit,
    onBack: (() -> Unit)? = null,
    bottomContentPadding: PaddingValues = PaddingValues(bottom = 100.dp),
    showReportNotifications: Boolean = true,
    applyStatusBarPadding: Boolean = true
) {
    onBack?.let {
        BackHandler(onBack = it)
    }

    // Combine shared reports and user's own reports.
    val allReports = (reports + myReports).distinctBy { it.id }

    // Generate report status notifications.
    val reportNotifications = if (showReportNotifications) {
        allReports.map { report ->
            Notification(
                id = "report_${report.id}",
                type = "report_status",
                title = "Report status updated",
                body = "Report for ${report.facilityType} - ${report.floorLocation} is now ${ReportStatus.fromStored(report.status).label}",
                relatedReportId = report.id,
                read = true,
                createdAt = report.updatedAt ?: report.createdAt
            )
        }
    } else {
        emptyList()
    }

    val allNotifications = (notifications + reportNotifications)
        .sortedByDescending { it.createdAt?.seconds ?: 0L }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiliBlushBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (applyStatusBarPadding) {
                        Modifier.statusBarsPadding()
                    } else {
                        Modifier
                    }
                )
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
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (onBack != null) {
                        Surface(
                            shape = CircleShape,
                            color = MiliTealPrimary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MiliRoseAccent
                    )
                }
            }

            if (allNotifications.isEmpty()) {
                item {
                    Text(
                        text = "No notifications yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MiliInkMuted
                    )
                }
            }

            items(allNotifications, key = { it.id }) { n ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = n.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MiliDeepOcean,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )

                            if (!n.read) {
                                Surface(
                                    shape = CircleShape,
                                    color = MiliPinkCard,
                                    modifier = Modifier.size(10.dp)
                                ) {}
                            }
                        }

                        Text(
                            text = n.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MiliInkMuted
                        )

                        // Find the related report from both report lists.
                        val relatedReport = allReports.firstOrNull {
                            it.id == n.relatedReportId
                        }

                        if (relatedReport != null) {

                            // Display issue tags.
                            if (relatedReport.issueTags.isNotEmpty()) {
                                Text(
                                    text = relatedReport.issueTags.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MiliDeepOcean
                                )
                            }

                            // Display report description.
                            if (relatedReport.description.isNotBlank()) {
                                Text(
                                    text = relatedReport.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MiliInkMuted
                                )
                            }

                            // Display facility and status.
                            Text(
                                text = "${relatedReport.facilityType} • ${relatedReport.floorLocation} • ${ReportStatus.fromStored(relatedReport.status).label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MiliDeepOcean
                            )
                        }

                        if (!n.read) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MiliCreamYellow,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .clickable {
                                        onMarkRead(n.id)
                                    }
                            ) {
                                Text(
                                    text = "Mark read",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MiliDeepOcean,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
