package com.example.ui.maps

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.FacilityReview
import com.example.data.model.FacilityType
import com.example.ui.components.DispenserBadgeArt
import com.example.ui.components.FacilityStatusBadge
import com.example.ui.components.InteractiveStarSelector
import com.example.ui.components.MiliStarRatingRow
import com.example.ui.components.RestroomBadgeArt
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliIndigo
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliTealGlow
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliStatusMaintFg
import com.example.ui.theme.MiliTealPrimary
import com.example.ui.viewmodel.MapsGroundingUiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MapsScreen(
    recommendationState: com.example.data.ai.FacilityRecommendationUiState = com.example.data.ai.FacilityRecommendationUiState.Idle,
    onRequestRecommendation: (CampusFacilityPin) -> Unit = {},
    selectedFilter: FacilityType?,
    onFilterChange: (FacilityType?) -> Unit,
    selectedPin: CampusFacilityPin?,
    onSelectPin: (CampusFacilityPin?) -> Unit,
    firestoreReviews: List<FacilityReview>,
    onSubmitReview: (CampusFacilityPin, Int, String) -> Unit,
    onReportFacility: (CampusFacilityPin) -> Unit,
    mapsGroundingState: MapsGroundingUiState,
    onAskMapsGrounding: (String) -> Unit,
    onClearMapsGrounding: () -> Unit,
    bottomInsetPadding: PaddingValues = PaddingValues(bottom = 100.dp)
) {
    val visiblePins = remember(selectedFilter) {
        if (selectedFilter == null) {
            UmCampusData.facilityPins
        } else {
            UmCampusData.facilityPins.filter { it.type == selectedFilter }
        }
    }

    LaunchedEffect(selectedPin) {
        selectedPin?.let { onRequestRecommendation(it) }
    }

    var sheetExpanded by remember { mutableStateOf(false) }
    var showReviewModal by remember { mutableStateOf(false) }
    var showGroundingDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenHeight = maxHeight

        // 1. Custom Interactive Universiti Malaya Campus Map (8 UM Faculties Only)
        UmInteractiveCampusMap(
            pins = visiblePins,
            selectedPin = selectedPin,
            onSelectPin = { pin ->
                onSelectPin(pin)
                sheetExpanded = false
            }
        )

        // 2. Top Figma-styled Banner + Filter Chips + UM Faculty Quick Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val bannerColor = when (selectedFilter) {
                FacilityType.RESTROOM -> MiliTealLight
                FacilityType.DISPENSER -> MiliIndigo
                null -> MiliTealPrimary
            }
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = bannerColor.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedFilter == FacilityType.DISPENSER) {
                        DispenserBadgeArt(modifier = Modifier.size(58.dp))
                    } else {
                        RestroomBadgeArt(modifier = Modifier.size(58.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (selectedFilter) {
                                FacilityType.RESTROOM -> "Restroom Map"
                                FacilityType.DISPENSER -> "Dispenser Map"
                                null -> "UM Campus Map"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = when (selectedFilter) {
                                FacilityType.RESTROOM -> "Pick the nearest, cleanest faculty restroom!"
                                FacilityType.DISPENSER -> "Thirsty? Guide to the closest faculty refill!"
                                null -> "Universiti Malaya Faculties • ${visiblePins.size} pins"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.93f),
                            maxLines = 2
                        )
                    }
                    IconButton(
                        onClick = { showGroundingDialog = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .testTag("maps_ai_lookup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Ask Campus AI about UM Faculties",
                            tint = Color.White
                        )
                    }
                }
            }

            // Filter Chips: All, Toilets, Water Dispensers
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val chipOptions = listOf(
                    null to "All (${UmCampusData.facilityPins.size})",
                    FacilityType.RESTROOM to "Toilets",
                    FacilityType.DISPENSER to "Water Dispensers"
                )
                chipOptions.forEach { (type, label) ->
                    val active = selectedFilter == type
                    FilterChip(
                        selected = active,
                        onClick = {
                            onFilterChange(type)
                            if (selectedPin != null && type != null && selectedPin.type != type) {
                                onSelectPin(null)
                                sheetExpanded = false
                            }
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MiliPinkCard,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White.copy(alpha = 0.94f),
                            labelColor = MiliInkDark
                        ),
                        modifier = Modifier.testTag("map_filter_${type?.name?.lowercase() ?: "all"}")
                    )
                }
            }

            // UM Faculty Pin Quick Selector Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visiblePins, key = { it.id }) { pin ->
                    val isSelected = selectedPin?.id == pin.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MiliCreamYellow else Color.White.copy(alpha = 0.94f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectPin(pin)
                                sheetExpanded = false
                            }
                            .testTag("faculty_pin_chip_${pin.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = if (pin.type == FacilityType.RESTROOM) Icons.Filled.Wc else Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = if (pin.type == FacilityType.RESTROOM) MiliDeepOcean else MiliIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${pin.facultyCode} ${if (pin.type == FacilityType.RESTROOM) "Toilet" else "Refill"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MiliInkDark
                            )
                        }
                    }
                }
            }
        }

        // 3. Custom Figma-Styled Sliding Bottom Sheet (Peek + Expanded states)
        AnimatedVisibility(
            visible = selectedPin != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomInsetPadding.calculateBottomPadding() - 12.dp)
        ) {
            selectedPin?.let { pin ->
                val pinFirestoreReviews = firestoreReviews.filter { it.facilityId == pin.id }
                val starterReviews = UmCampusData.starterReviewsByFacility[pin.id].orEmpty()
                val allReviews = remember(pinFirestoreReviews, starterReviews) {
                    (pinFirestoreReviews + starterReviews).sortedByDescending {
                        it.createdAt?.seconds ?: 0L
                    }
                }
                val totalCount = pin.baseReviewCount + pinFirestoreReviews.size
                val avgRating = if (totalCount > 0) {
                    (pin.baseRatingSum + pinFirestoreReviews.sumOf { it.rating.toInt() }).toDouble() / totalCount
                } else 0.0

                val sheetColor = if (pin.type == FacilityType.RESTROOM) MiliTealLight else MiliIndigo
                val targetHeight by animateDpAsState(
                    targetValue = if (sheetExpanded) (screenHeight * 0.68f).coerceAtLeast(380.dp) else 258.dp,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                    label = "sheetHeight"
                )

                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = sheetColor,
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(targetHeight)
                        .testTag("map_facility_bottom_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        // Drag Handle Bar + Swipe Gesture
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(pin.id) {
                                    detectVerticalDragGestures { _, dragAmount ->
                                        if (dragAmount < -18f) sheetExpanded = true
                                        else if (dragAmount > 18f) sheetExpanded = false
                                    }
                                }
                                .clickable { sheetExpanded = !sheetExpanded }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MiliCreamYellow)
                            )
                        }

                        // Facility Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.mili_pin),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pin.facultyName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pin.type.label} • ${pin.floorWing}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { sheetExpanded = !sheetExpanded }
                            ) {
                                Icon(
                                    imageVector = if (sheetExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                    contentDescription = if (sheetExpanded) "Collapse details" else "Expand details",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSelectPin(null)
                                    sheetExpanded = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close sheet",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Rating + Status + Add Review Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiliStarRatingRow(rating = avgRating, starSize = 20.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", avgRating)} ($totalCount)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                FacilityStatusBadge(status = pin.status)
                            }

                            Button(
                                onClick = { showReviewModal = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MiliCreamYellow,
                                    contentColor = MiliInkDark
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("sheet_add_review_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RateReview,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Add a Review", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { onReportFacility(pin) },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.16f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sheet_report_issue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Report to Mili Admin",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // AI Smart Recommendation (only shown for faulty/empty/dirty facilities)
                        when (recommendationState) {
                            is com.example.data.ai.FacilityRecommendationUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Finding nearby alternatives...", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                }
                            }
                            is com.example.data.ai.FacilityRecommendationUiState.Success -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Nearby alternatives", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    recommendationState.candidates.forEach { c ->
                                        Text("• ${c.name} (${c.facultyCode})", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    }
                                    Text(recommendationState.explanation, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                                }
                            }
                            is com.example.data.ai.FacilityRecommendationUiState.Empty -> {
                                Text(recommendationState.message, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                            is com.example.data.ai.FacilityRecommendationUiState.Error -> {
                                Text(recommendationState.message, style = MaterialTheme.typography.bodySmall, color = MiliStatusMaintFg)
                            }
                            else -> Unit
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reviews",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            if (!sheetExpanded) {
                                Text(
                                    text = "Swipe up for all reviews",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MiliCreamYellow
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 14.dp)
                        ) {
                            items(allReviews, key = { it.id }) { review ->
                                FacilityReviewRow(review = review)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReviewModal && selectedPin != null) {
        AddReviewModal(
            pin = selectedPin,
            onDismiss = { showReviewModal = false },
            onSubmit = { stars, comment ->
                onSubmitReview(selectedPin, stars, comment)
                showReviewModal = false
            }
        )
    }

    if (showGroundingDialog) {
        MapsGroundingAssistantDialog(
            state = mapsGroundingState,
            onQuery = onAskMapsGrounding,
            onDismiss = {
                onClearMapsGrounding()
                showGroundingDialog = false
            }
        )
    }
}

@Composable
private fun FacilityReviewRow(review: FacilityReview) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val dateStr = review.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Just now"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = MiliCreamYellow,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = MiliDeepOcean,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${review.authorName} (${review.authorFaculty})",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            MiliStarRatingRow(rating = review.rating.toDouble(), starSize = 15.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.95f)
            )
        }
    }
}

@Composable
private fun AddReviewModal(
    pin: CampusFacilityPin,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, comment: String) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val modalColor = if (pin.type == FacilityType.RESTROOM) MiliTealLight else MiliIndigo

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = modalColor,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.mili_pin),
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = pin.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pin.facultyCode,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close modal",
                            tint = Color.White
                        )
                    }
                }

                Text(
                    text = "Add your review",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MiliCreamYellow,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MiliDeepOcean
                            )
                        }
                    }
                    InteractiveStarSelector(
                        selectedRating = selectedStars,
                        onRatingSelected = { selectedStars = it }
                    )
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = {
                        comment = it
                        errorMsg = null
                    },
                    placeholder = { Text("Tell us what you think!") },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = MiliInkDark,
                        unfocusedTextColor = MiliInkDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MiliCreamYellow
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            if (comment.isBlank()) {
                                errorMsg = "Please share a quick note about this facility."
                            } else {
                                onSubmit(selectedStars, comment.trim())
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MiliCreamYellow,
                            contentColor = MiliInkDark
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("review_submit_button")
                    ) {
                        Text("Submit", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapsGroundingAssistantDialog(
    state: MapsGroundingUiState,
    onQuery: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("Faculty of Computer Science & Information Technology Universiti Malaya") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = MiliTealPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UM Campus Google Maps AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = MiliInkDark
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Ask about any UM Faculty") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onQuery(query) },
                    enabled = state !is MapsGroundingUiState.Loading && query.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MiliTealPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state is MapsGroundingUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking Google Maps...")
                    } else {
                        Text("Look Up with Google Maps")
                    }
                }

                when (state) {
                    is MapsGroundingUiState.Success -> {
                        Text(
                            text = state.result.answerText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MiliInkDark
                        )
                        if (state.result.sources.isNotEmpty()) {
                            HorizontalDivider()
                            Text(
                                text = "Google Maps",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF5E5E5E)
                            )
                            state.result.sources.forEach { source ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MiliTealGlow.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(source.uri))
                                            context.startActivity(intent)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = source.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MiliDeepOcean,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open in Google Maps",
                                            tint = MiliDeepOcean,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is MapsGroundingUiState.Error -> {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB3263E)
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}
