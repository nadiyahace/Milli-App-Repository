package com.example.ui.activities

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UmCampusData
import com.example.data.model.EcoReward
import com.example.data.model.FacultyLeaderboardEntry
import com.example.data.model.UserProfile
import com.example.data.model.WaterQuestMission
import com.example.ui.theme.MiliBlushBg
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliGoldStar
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliPinkPill
import com.example.ui.theme.MiliRoseAccent
import com.example.ui.theme.MiliStatusWorkingBg
import com.example.ui.theme.MiliStatusWorkingFg
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliTealPrimary

@Composable
fun ActivitiesScreen(
    userProfile: UserProfile?,
    leaderboard: List<FacultyLeaderboardEntry>,
    onCompleteMission: (WaterQuestMission) -> Unit,
    onClaimReward: (EcoReward) -> Unit,
    bottomContentPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val points = userProfile?.points ?: 0L
    val rankTitle = UmCampusData.rankTitleForPoints(points)
    val completedMissions = userProfile?.completedMissionIds.orEmpty()
    val claimedRewards = userProfile?.claimedRewardIds.orEmpty()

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
                top = 14.dp,
                bottom = bottomContentPadding.calculateBottomPadding() + 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Your Points Card matching stack_080e48d1.png
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Activities",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MiliRoseAccent
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White
                        ) {
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MiliDeepOcean,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Your Points",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MiliTealPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MiliPinkCard,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .border(3.dp, MiliCreamYellow, RoundedCornerShape(20.dp))
                    ) {
                        Text(
                            text = "$points PTS",
                            style = MaterialTheme.typography.displaySmall,
                            color = MiliCreamYellow,
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Mili's Mini-Missions Gradient Card matching stack_080e48d1.png
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(MiliPinkCard, MiliTealLight)
                            ),
                            shape = RoundedCornerShape(26.dp)
                        )
                        .border(3.dp, MiliCreamYellow, RoundedCornerShape(26.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MiliCreamYellow,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Stars,
                                        contentDescription = null,
                                        tint = MiliRoseAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Mili's Mini-Missions",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }

                        UmCampusData.dailyMissions.forEach { mission ->
                            val done = mission.id in completedMissions
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 2.dp,
                                        color = if (done) MiliStatusWorkingBg else MiliCreamYellow,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mission.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White
                                        )
                                        Text(
                                            text = mission.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (done) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MiliStatusWorkingBg
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Done",
                                                    tint = MiliStatusWorkingFg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Done",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MiliStatusWorkingFg
                                                )
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = { onCompleteMission(mission) },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MiliCreamYellow,
                                                contentColor = MiliInkDark
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("mission_btn_${mission.id}")
                                        ) {
                                            Text(
                                                text = "+${mission.points} pts",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Claim Points / Eco Rewards
            item {
                Text(
                    text = "Claim Eco-Rewards",
                    style = MaterialTheme.typography.titleLarge,
                    color = MiliTealPrimary
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(UmCampusData.ecoRewards, key = { it.id }) { reward ->
                        val claimed = reward.id in claimedRewards
                        val affordable = points >= reward.costPoints
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MiliPinkCard,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .width(185.dp)
                                .border(2.5.dp, MiliCreamYellow, RoundedCornerShape(22.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CardGiftcard,
                                        contentDescription = null,
                                        tint = MiliCreamYellow,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${reward.costPoints} PTS",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MiliCreamYellow
                                    )
                                }
                                Text(
                                    text = reward.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = reward.partner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Button(
                                    onClick = { onClaimReward(reward) },
                                    enabled = !claimed && affordable,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MiliCreamYellow,
                                        contentColor = MiliInkDark,
                                        disabledContainerColor = Color.White.copy(alpha = 0.35f),
                                        disabledContentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("claim_reward_${reward.id}")
                                ) {
                                    Text(
                                        text = when {
                                            claimed -> "Claimed"
                                            affordable -> "Claim"
                                            else -> "Need ${reward.costPoints - points}"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // UM Faculty Leaderboard
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = MiliRoseAccent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "UM Faculty Leaderboard",
                        style = MaterialTheme.typography.titleLarge,
                        color = MiliInkDark
                    )
                }
            }

            val displayBoard = if (leaderboard.isNotEmpty()) leaderboard else {
                UmCampusData.faculties.mapIndexed { idx, f ->
                    FacultyLeaderboardEntry(
                        id = f.id,
                        facultyCode = f.code,
                        facultyName = f.name,
                        totalPoints = (420 - idx * 25).toLong(),
                        reviewCount = 3,
                        reportCount = 1
                    )
                }
            }

            itemsIndexed(displayBoard, key = { _, item -> item.id.ifBlank { item.facultyCode } }) { index, entry ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when (index) {
                                0 -> MiliGoldStar
                                1 -> Color(0xFFD5DEE3)
                                2 -> MiliPinkPill
                                else -> MiliTealLight.copy(alpha = 0.45f)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MiliInkDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.facultyName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MiliInkDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${entry.reviewCount} reviews • ${entry.reportCount} reports",
                                style = MaterialTheme.typography.bodySmall,
                                color = MiliInkMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${entry.totalPoints} pts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MiliDeepOcean
                        )
                    }
                }
            }
        }
    }
}
