package com.example.ui.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.FacilityType
import com.example.data.model.UserProfile
import com.example.ui.components.DispenserBadgeArt
import com.example.ui.components.FacilityStatusBadge
import com.example.ui.components.RestroomBadgeArt
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliIndigo
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliPinkPill
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliTealPrimary
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    unreadNotifications: Int = 0,
    onOpenNotifications: () -> Unit = {},
    onOpenMapFilter: (FacilityType?) -> Unit,
    onOpenFacilityOnMap: (CampusFacilityPin) -> Unit,
    onOpenReport: () -> Unit,
    onOpenActivities: () -> Unit,
    onOpenProfile: () -> Unit,
    bottomContentPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val studentName = userProfile?.fullName?.ifBlank { "UM Student" } ?: "UM Student"
    val matric = userProfile?.matricNumber?.ifBlank { "Siswa" } ?: "Siswa"
    val facultyName = userProfile?.faculty?.ifBlank { UmCampusData.faculties.first().name }
        ?: UmCampusData.faculties.first().name
    val points = userProfile?.points ?: 0L

    val homeFacultyId = UmCampusData.faculties.firstOrNull { it.name == facultyName }?.id ?: "fsktm"
    val nearbyPins = UmCampusData.facilityPins
        .sortedByDescending { it.facultyId == homeFacultyId }
        .take(4)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiliBlushBg)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = bottomContentPadding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Greeting Row matching Home_c5d69bda.png
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(end = 8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MiliTealLight,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Profile",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hi, $studentName",
                                style = MaterialTheme.typography.titleLarge,
                                color = MiliRoseAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$matric • ${UmCampusData.faculties.firstOrNull { it.name == facultyName }?.code ?: "UM"}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MiliRoseAccent.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenActivities)
                                .testTag("home_points_pill")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "WaterQuest Points",
                                    tint = MiliRoseAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$points pts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MiliInkDark
                                )
                            }
                        }

                        IconButton(onClick = onOpenNotifications) {
                            Box {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MiliTealLight,
                                    modifier = Modifier.size(28.dp)
                                )
                                if (unreadNotifications > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MiliPinkCard,
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.TopEnd)
                                    ) {}
                                }
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MiliTealLight,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = onOpenProfile) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Account & Settings",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Signature Mili Rose-Pink Card with Restroom Map, Dispenser Map, Wavy Divider, and Report Card
            item {
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = MiliPinkCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Find Toilets / Restroom Map Card
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MiliTealLight,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { onOpenMapFilter(FacilityType.RESTROOM) }
                                    .testTag("home_find_toilets_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RestroomBadgeArt()
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Find Toilets",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Pick the nearest, cleanest faculty restroom for you!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.94f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open Restroom Map",
                                        tint = Color.White
                                    )
                                }
                            }

                            // Find Water Dispensers / Dispenser Map Card
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MiliIndigo,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { onOpenMapFilter(FacilityType.DISPENSER) }
                                    .testTag("home_find_dispensers_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DispenserBadgeArt()
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Find Dispensers",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Thirsty? Let us guide you to the closest working refill!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.92f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open Dispenser Map",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        // Wavy aqua separator matching Figma Home_c5d69bda.png
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                        ) {
                            val w = size.width
                            val mid = size.height * 0.45f
                            val wavePath = Path().apply {
                                moveTo(0f, mid)
                                val steps = 32
                                for (i in 0..steps) {
                                    val x = w * (i.toFloat() / steps)
                                    val y = mid + sin((x / w) * 2.4f * PI).toFloat() * 5.dp.toPx()
                                    lineTo(x, y)
                                }
                                lineTo(w, mid + 9.dp.toPx())
                                for (i in steps downTo 0) {
                                    val x = w * (i.toFloat() / steps)
                                    val y = mid + 9.dp.toPx() + sin((x / w) * 2.4f * PI).toFloat() * 5.dp.toPx()
                                    lineTo(x, y)
                                }
                                close()
                            }
                            drawPath(wavePath, color = MiliTealLight)
                        }

                        // Dedicated Report an Issue Card
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MiliPinkPill,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(onClick = onOpenReport)
                                .testTag("home_report_issue_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MiliCreamYellow,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PriorityHigh,
                                            contentDescription = "Alert",
                                            tint = MiliRoseAccent,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Broken dispenser or messy stall?",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = onOpenReport,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = MiliRoseAccent
                                        ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "Report it here!",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // WaterQuest Preview Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenActivities)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WaterQuest • ${UmCampusData.rankTitleForPoints(points)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MiliDeepOcean
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Complete daily hydration & review missions to climb the UM Faculty Leaderboard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MiliInkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MiliTealGlow
                        ) {
                            Text(
                                text = "$points pts",
                                style = MaterialTheme.typography.titleMedium,
                                color = MiliDeepOcean,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Nearby UM Faculty Facility Statuses
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nearby UM Faculty Status",
                        style = MaterialTheme.typography.titleLarge,
                        color = MiliInkDark
                    )
                    Text(
                        text = "View Map",
                        style = MaterialTheme.typography.labelLarge,
                        color = MiliDeepOcean,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenMapFilter(null) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            items(nearbyPins, key = { it.id }) { pin ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenFacilityOnMap(pin) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (pin.type == FacilityType.RESTROOM) MiliTealGlow else MiliIndigo.copy(alpha = 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (pin.type == FacilityType.RESTROOM) Icons.Filled.Wc else Icons.Filled.WaterDrop,
                                    contentDescription = pin.type.label,
                                    tint = if (pin.type == FacilityType.RESTROOM) MiliDeepOcean else MiliIndigo
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pin.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MiliInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${pin.facultyCode} • ${pin.floorWing}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MiliInkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FacilityStatusBadge(status = pin.status)
                    }
                }
            }
        }
    }
}
