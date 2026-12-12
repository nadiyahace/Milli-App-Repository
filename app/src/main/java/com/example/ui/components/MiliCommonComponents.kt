package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FacilityStatus
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliGoldStar
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliStatusLowBg
import com.example.ui.theme.MiliStatusLowFg
import com.example.ui.theme.MiliStatusMaintBg
import com.example.ui.theme.MiliStatusMaintFg
import com.example.ui.theme.MiliStatusWorkingBg
import com.example.ui.theme.MiliStatusWorkingFg
import com.example.ui.theme.MiliTealLight
import kotlin.math.PI
import kotlin.math.sin

enum class TechnicianTab(
    val label: String
) {
    REPORTS("Reports"),
    NOTIFICATIONS("Alerts"),
    PROFILE("Profile")
}

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    MAPS("Maps", Icons.Filled.Map, Icons.Outlined.Map),
    ACTIVITIES("Activities", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun MiliWavyBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Wavy ocean-teal backdrop respecting WindowInsets.navigationBars
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                val width = size.width
                val height = size.height
                val crestTop = 10.dp.toPx()
                val amp = 7.dp.toPx()

                val foamPath = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, crestTop)
                    val steps = 48
                    for (i in 0..steps) {
                        val x = width * (i.toFloat() / steps)
                        val y = crestTop + sin((x / width) * 4f * PI).toFloat() * amp
                        lineTo(x, y)
                    }
                    lineTo(width, height)
                    close()
                }
                drawPath(foamPath, color = MiliTealLight)

                val oceanPath = Path().apply {
                    moveTo(0f, height)
                    lineTo(0f, crestTop + 9.dp.toPx())
                    val steps = 48
                    for (i in 0..steps) {
                        val x = width * (i.toFloat() / steps)
                        val y = (crestTop + 9.dp.toPx()) +
                            sin((x / width) * 4f * PI + 0.5f).toFloat() * amp
                        lineTo(x, y)
                    }
                    lineTo(width, height)
                    close()
                }
                drawPath(oceanPath, color = MiliDeepOcean)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 20.dp, bottom = 8.dp, start = 8.dp, end = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = MainTab.entries
                tabs.forEachIndexed { index, tab ->
                    if (index == 2) {
                        // Center-mounted prominent Technician Report action button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onReportClick)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                .testTag("nav_report_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MiliPinkCard,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Build,
                                        contentDescription = "Report to Technician",
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Report",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    val selected = tab == selectedTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MiliCreamYellow else MiliTealLight.copy(alpha = 0.85f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) MiliDeepOcean else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MiliCreamYellow else Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiliTechnicianBottomBar(
    selectedTab: TechnicianTab,
    onSelectTab: (TechnicianTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MiliDeepOcean,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TechnicianTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) MiliCreamYellow else Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
fun MiliStarRatingRow(
    rating: Double,
    starSize: Dp = 18.dp,
    emptyTint: Color = Color.White.copy(alpha = 0.45f),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val rounded = rating.toInt().coerceIn(0, 5)
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rounded) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (i <= rounded) MiliGoldStar else emptyTint,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun InteractiveStarSelector(
    selectedRating: Int,
    onRatingSelected: (Int) -> Unit,
    starSize: Dp = 34.dp,
    emptyTint: Color = Color.White.copy(alpha = 0.55f),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (star in 1..5) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onRatingSelected(star) }
                    .testTag("star_select_$star"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (star <= selectedRating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "$star stars",
                    tint = if (star <= selectedRating) MiliGoldStar else emptyTint,
                    modifier = Modifier.size(starSize)
                )
            }
        }
    }
}

@Composable
fun FacilityStatusBadge(
    status: FacilityStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        FacilityStatus.WORKING -> MiliStatusWorkingBg to MiliStatusWorkingFg
        FacilityStatus.LOW_WATER -> MiliStatusLowBg to MiliStatusLowFg
        FacilityStatus.MAINTENANCE -> MiliStatusMaintBg to MiliStatusMaintFg
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RestroomBadgeArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(74.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.mili_lilypad),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(62.dp)
                .offset(y = 6.dp)
        )
        Image(
            painter = painterResource(id = R.drawable.mili_restroom),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(54.dp)
                .offset(x = (-6).dp, y = (-2).dp)
        )
        Image(
            painter = painterResource(id = R.drawable.mili_pin),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(26.dp)
                .offset(x = 20.dp, y = (-18).dp)
        )
    }
}

@Composable
fun DispenserBadgeArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(74.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.mili_lilypad),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(62.dp)
                .offset(y = 6.dp)
        )
        // Custom bottle + cup Canvas matching the Figma Dispenser Map art
        Canvas(
            modifier = Modifier
                .size(56.dp)
                .offset(x = (-4).dp, y = (-2).dp)
        ) {
            val w = size.width
            val h = size.height
            // Coral bottle on the left
            drawRoundRect(
                color = Color(0xFFE97074),
                topLeft = Offset(w * 0.06f, h * 0.24f),
                size = Size(w * 0.32f, h * 0.64f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = Color(0xFF23223A),
                topLeft = Offset(w * 0.13f, h * 0.12f),
                size = Size(w * 0.18f, h * 0.14f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0xFF23223A),
                topLeft = Offset(w * 0.06f, h * 0.24f),
                size = Size(w * 0.32f, h * 0.64f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3f)
            )

            // Teal tumbler/cup on the right
            drawRoundRect(
                color = Color(0xFF42A8B3),
                topLeft = Offset(w * 0.46f, h * 0.36f),
                size = Size(w * 0.34f, h * 0.52f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = Color(0xFF23223A),
                topLeft = Offset(w * 0.46f, h * 0.36f),
                size = Size(w * 0.34f, h * 0.52f),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 3f)
            )
            drawOval(
                color = Color(0xFFCDECEF),
                topLeft = Offset(w * 0.48f, h * 0.32f),
                size = Size(w * 0.30f, h * 0.12f)
            )
        }
        Image(
            painter = painterResource(id = R.drawable.mili_pin),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(26.dp)
                .offset(x = 20.dp, y = (-18).dp)
        )
    }
}
