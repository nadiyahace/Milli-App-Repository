package com.example.ui.maps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.UmCampusData
import com.example.data.model.CampusFacilityPin
import com.example.data.model.FacilityStatus
import com.example.data.model.FacilityType
import com.example.ui.theme.MiliCreamYellow
import com.example.ui.theme.MiliDeepOcean
import com.example.ui.theme.MiliIndigo
import com.example.ui.theme.MiliInkDark
import com.example.ui.theme.MiliInkMuted
import com.example.ui.theme.MiliPinkCard
import com.example.ui.theme.MiliStatusLowFg
import com.example.ui.theme.MiliStatusMaintFg
import com.example.ui.theme.MiliStatusWorkingFg
import com.example.ui.theme.MiliTealLight
import com.example.ui.theme.MiliTealPrimary
import kotlin.math.roundToInt

private const val MIN_LAT = 3.1150
private const val MAX_LAT = 3.1306
private const val MIN_LNG = 101.6485
private const val MAX_LNG = 101.6602

@Composable
fun UmInteractiveCampusMap(
    pins: List<CampusFacilityPin>,
    selectedPin: CampusFacilityPin?,
    onSelectPin: (CampusFacilityPin?) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedPin?.id) {
        if (selectedPin != null && scale < 1f) {
            scale = 1f
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEDF3F5))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onSelectPin(null) })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(0.85f, 2.4f)
                    scale = newScale
                    val maxOffset = 460f * newScale
                    panX = (panX + pan.x).coerceIn(-maxOffset, maxOffset)
                    panY = (panY + pan.y).coerceIn(-maxOffset, maxOffset)
                }
            }
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        fun latLngToOffset(lat: Double, lng: Double): Offset {
            val normX = ((lng - MIN_LNG) / (MAX_LNG - MIN_LNG)).toFloat()
            val normY = (1.0 - (lat - MIN_LAT) / (MAX_LAT - MIN_LAT)).toFloat()
            val baseX = widthPx * (0.08f + normX * 0.84f)
            val baseY = heightPx * (0.24f + normY * 0.56f)
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f
            return Offset(
                x = centerX + (baseX - centerX) * scale + panX,
                y = centerY + (baseY - centerY) * scale + panY
            )
        }

        // Vector map layer: UM Campus greens, Tasik Varsiti lake, Lingkungan Budi roads, and Faculty blocks
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Rimba Ilmu & Northern Campus Green
            val rimbaTopLeft = latLngToOffset(3.1300, 101.6488)
            val rimbaBottomRight = latLngToOffset(3.1246, 101.6518)
            drawRoundRect(
                color = Color(0xFFD0EDD9),
                topLeft = rimbaTopLeft,
                size = Size(
                    width = (rimbaBottomRight.x - rimbaTopLeft.x).coerceAtLeast(36f),
                    height = (rimbaBottomRight.y - rimbaTopLeft.y).coerceAtLeast(36f)
                ),
                cornerRadius = CornerRadius(28f, 28f)
            )

            // UM Arena Stadium Park Zone
            val arenaTopLeft = latLngToOffset(3.1274, 101.6524)
            val arenaBottomRight = latLngToOffset(3.1248, 101.6562)
            drawRoundRect(
                color = Color(0xFFC5E8D0),
                topLeft = arenaTopLeft,
                size = Size(
                    width = (arenaBottomRight.x - arenaTopLeft.x).coerceAtLeast(48f),
                    height = (arenaBottomRight.y - arenaTopLeft.y).coerceAtLeast(30f)
                ),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Tasik Varsiti (UM Varsity Lake) near FS & Central Library
            val lakeStart = latLngToOffset(3.1205, 101.6536)
            val lakeEnd = latLngToOffset(3.1193, 101.6566)
            drawRoundRect(
                color = Color(0xFFAADFE8),
                topLeft = lakeStart,
                size = Size(
                    width = (lakeEnd.x - lakeStart.x).coerceAtLeast(56f),
                    height = (lakeEnd.y - lakeStart.y).coerceAtLeast(22f)
                ),
                cornerRadius = CornerRadius(20f, 20f)
            )

            // Campus Loop Road: Lingkungan Budi & Lingkaran Ilmu
            val loopPts = listOf(
                latLngToOffset(3.1286, 101.6505), // FSKTM
                latLngToOffset(3.1260, 101.6542), // UM Arena
                latLngToOffset(3.1232, 101.6576), // FLL
                latLngToOffset(3.1194, 101.6580), // FOL
                latLngToOffset(3.1168, 101.6550), // FK
                latLngToOffset(3.1187, 101.6523), // FBE
                latLngToOffset(3.1213, 101.6535), // FS
                latLngToOffset(3.1232, 101.6519), // Built Env
                latLngToOffset(3.1286, 101.6505)
            )
            val loopPath = Path().apply {
                moveTo(loopPts.first().x, loopPts.first().y)
                for (i in 1 until loopPts.size) {
                    lineTo(loopPts[i].x, loopPts[i].y)
                }
            }
            drawPath(
                path = loopPath,
                color = Color(0xFFD0DCE0),
                style = Stroke(width = 16f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = loopPath,
                color = Color.White,
                style = Stroke(width = 10f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Cross campus connector road (Lingkaran Ilmu -> FASS -> Central Library)
            val crossStart = latLngToOffset(3.1214, 101.6520)
            val crossEnd = latLngToOffset(3.1214, 101.6576)
            drawLine(
                color = Color(0xFFD0DCE0),
                start = crossStart,
                end = crossEnd,
                strokeWidth = 12f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = crossStart,
                end = crossEnd,
                strokeWidth = 7f * scale,
                cap = StrokeCap.Round
            )

            // Sprint / Pantai Highway border on the East
            val highwayPath = Path().apply {
                val p1 = latLngToOffset(3.1304, 101.6570)
                val p2 = latLngToOffset(3.1255, 101.6590)
                val p3 = latLngToOffset(3.1190, 101.6596)
                val p4 = latLngToOffset(3.1152, 101.6588)
                moveTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
            }
            drawPath(
                path = highwayPath,
                color = Color(0xFF7B9DC2),
                style = Stroke(width = 12f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = highwayPath,
                color = Color(0xFFFBE29D),
                style = Stroke(width = 5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Faculty building footprints under each of the 8 UM faculties
            UmCampusData.faculties.forEach { faculty ->
                val center = latLngToOffset(faculty.latitude, faculty.longitude)
                val boxW = 92f * scale
                val boxH = 54f * scale
                drawRoundRect(
                    color = Color(0xFFDCE9EE),
                    topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f * scale, 14f * scale)
                )
                drawRoundRect(
                    color = MiliTealLight.copy(alpha = 0.85f),
                    topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(14f * scale, 14f * scale),
                    style = Stroke(width = 2.5f)
                )
            }
        }

        // Styled road & campus landmark labels
        val landmarks = remember {
            listOf(
                Triple("UM Arena", 3.1261, 101.6543),
                Triple("Tasik Varsiti", 3.1199, 101.6551),
                Triple("Lingkungan Budi", 3.1160, 101.6534),
                Triple("UM Central Library", 3.1206, 101.6549)
            )
        }
        landmarks.forEach { (label, lat, lng) ->
            val pos = latLngToOffset(lat, lng)
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.offset {
                    IntOffset(
                        x = (pos.x - 44.dp.toPx()).roundToInt(),
                        y = (pos.y - 10.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MiliInkMuted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Labeled Faculty Building Blocks (only the 8 UM Faculties)
        UmCampusData.faculties.forEach { faculty ->
            val pos = latLngToOffset(faculty.latitude, faculty.longitude)
            val shortLabel = when (faculty.id) {
                "fsktm" -> "FSKTM (CS & IT)"
                "fbe" -> "Business & Econ"
                "fs" -> "Faculty of Science"
                "fk" -> "Engineering"
                "fass" -> "Arts & Social Sci"
                "fol" -> "Faculty of Law"
                "fbe_built" -> "Built Environment"
                "fll" -> "Languages & Ling."
                else -> faculty.code
            }
            Text(
                text = shortLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MiliDeepOcean,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .width(96.dp)
                    .offset {
                        IntOffset(
                            x = (pos.x - 48.dp.toPx()).roundToInt(),
                            y = (pos.y + 16.dp.toPx()).roundToInt()
                        )
                    }
            )
        }

        // Interactive Toilet & Water Dispenser Pins with Status Indicators
        pins.forEach { pin ->
            val isSelected = selectedPin?.id == pin.id
            val pos = latLngToOffset(pin.latitude, pin.longitude)
            val pinWidthPx = with(density) { 94.dp.toPx() }
            val pinHeightPx = with(density) { 58.dp.toPx() }
            val statusColor = when (pin.status) {
                FacilityStatus.WORKING -> MiliStatusWorkingFg
                FacilityStatus.LOW_WATER -> MiliStatusLowFg
                FacilityStatus.MAINTENANCE -> MiliStatusMaintFg
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .zIndex(if (isSelected) 3f else 2f)
                    .offset {
                        IntOffset(
                            x = (pos.x - pinWidthPx / 2f).roundToInt(),
                            y = (pos.y - pinHeightPx).roundToInt()
                        )
                    }
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectPin(pin) }
                    .padding(2.dp)
                    .testTag("campus_map_pin_${pin.id}")
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isSelected -> MiliCreamYellow
                        pin.type == FacilityType.RESTROOM -> MiliTealPrimary
                        else -> MiliIndigo
                    },
                    shadowElevation = if (isSelected) 8.dp else 4.dp,
                    modifier = Modifier.border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MiliPinkCard else Color.White.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(50)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (pin.type == FacilityType.RESTROOM) {
                                Icons.Filled.Wc
                            } else {
                                Icons.Filled.WaterDrop
                            },
                            contentDescription = pin.type.label,
                            tint = if (isSelected) MiliInkDark else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = pin.facultyCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) MiliInkDark else Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.mili_pin),
                    contentDescription = pin.name,
                    modifier = Modifier.size(if (isSelected) 32.dp else 24.dp)
                )
            }
        }

        // On-map Zoom Controls (+ / - / Recenter) on the middle-right
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp)
                .zIndex(4f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                IconButton(
                    onClick = { scale = (scale + 0.25f).coerceAtMost(2.4f) },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("map_zoom_in_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Zoom in map",
                        tint = MiliDeepOcean
                    )
                }
                IconButton(
                    onClick = { scale = (scale - 0.25f).coerceAtLeast(0.85f) },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("map_zoom_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Zoom out map",
                        tint = MiliDeepOcean
                    )
                }
                IconButton(
                    onClick = {
                        scale = 1f
                        panX = 0f
                        panY = 0f
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("map_recenter_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Recenter UM campus map",
                        tint = MiliPinkCard
                    )
                }
            }
        }
    }
}
