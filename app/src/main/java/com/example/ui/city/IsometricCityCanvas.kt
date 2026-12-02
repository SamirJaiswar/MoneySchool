package com.example.ui.city

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameState
import com.example.ui.theme.*
import kotlin.math.hypot

@Composable
fun IsometricCityCanvas(
    gameState: GameState,
    selectedBuilding: BuildingType?,
    onBuildingSelected: (BuildingType) -> Unit,
    modifier: Modifier = Modifier
) {
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var zoomScale by remember { mutableFloatStateOf(1.05f) }

    val infiniteTransition = rememberInfiniteTransition(label = "city_ambient")
    val ambientPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val carProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "car_movement"
    )

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070D1B),
                        Color(0xFF0F1A34),
                        Color(0xFF132244)
                    )
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        panX += pan.x
                        panY += pan.y
                        zoomScale = (zoomScale * zoom).coerceIn(0.65f, 2.2f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        // Calculate nearest building based on isometric projected positions
                        val tileW = 160f * zoomScale
                        val tileH = 90f * zoomScale
                        val originX = size.width / 2f + panX
                        val originY = size.height * 0.22f + panY

                        var closestBuilding: BuildingType? = null
                        var minDistance = Float.MAX_VALUE

                        BuildingType.values().forEach { building ->
                            val gx = building.gridX
                            val gy = building.gridY
                            val bHeight = 85f * building.heightRatio * zoomScale

                            val bx = (gx - gy) * (tileW / 2f) + originX
                            val by = (gx + gy) * (tileH / 2f) + originY - (bHeight * 0.5f)

                            val dist = hypot(tapOffset.x - bx, tapOffset.y - by)
                            // Touch target radius
                            if (dist < 90f * zoomScale && dist < minDistance) {
                                minDistance = dist
                                closestBuilding = building
                            }
                        }

                        closestBuilding?.let { onBuildingSelected(it) }
                    }
                }
        ) {
            val canvasW = size.width
            val canvasH = size.height
            val tileW = 160f * zoomScale
            val tileH = 90f * zoomScale
            val originX = canvasW / 2f + panX
            val originY = canvasH * 0.22f + panY

            // 1. Draw Ground Grid & Roads (5x5 isometric grid)
            for (gx in 0..4) {
                for (gy in 0..4) {
                    val cx = (gx - gy) * (tileW / 2f) + originX
                    val cy = (gx + gy) * (tileH / 2f) + originY

                    drawIsometricTile(
                        centerX = cx,
                        centerY = cy,
                        tileW = tileW,
                        tileH = tileH,
                        isRoad = (gx == 2 || gy == 2)
                    )
                }
            }

            // 2. Draw Moving Ambient Cars along roads
            drawMovingCars(
                originX = originX,
                originY = originY,
                tileW = tileW,
                tileH = tileH,
                progress = carProgress
            )

            // 3. Sort buildings by isometric depth (gx + gy ascending)
            val sortedBuildings = BuildingType.values().sortedBy { it.gridX + it.gridY }

            // 4. Draw 2.5D Isometric Buildings
            sortedBuildings.forEach { building ->
                val isSelected = (building == selectedBuilding)
                val gx = building.gridX
                val gy = building.gridY
                val bx = (gx - gy) * (tileW / 2f) + originX
                val by = (gx + gy) * (tileH / 2f) + originY
                val bWidth = 64f * zoomScale
                val bDepth = 64f * zoomScale
                val bHeight = 85f * building.heightRatio * zoomScale

                drawIsometricBuilding(
                    centerX = bx,
                    centerY = by,
                    width = bWidth,
                    depth = bDepth,
                    height = bHeight,
                    tileH = tileH,
                    building = building,
                    isSelected = isSelected,
                    pulse = ambientPulse,
                    textMeasurer = textMeasurer,
                    gameState = gameState
                )
            }
        }

        // Mini Floating Controls Overlay (Zoom & Recenter)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.2f) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = NavyCard.copy(alpha = 0.85f),
                    contentColor = TextLight
                )
            ) {
                Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In")
            }

            FilledTonalIconButton(
                onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.65f) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = NavyCard.copy(alpha = 0.85f),
                    contentColor = TextLight
                )
            ) {
                Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out")
            }

            FilledTonalIconButton(
                onClick = {
                    panX = 0f
                    panY = 0f
                    zoomScale = 1.05f
                },
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = NavyCard.copy(alpha = 0.85f),
                    contentColor = EmeraldLight
                )
            ) {
                Icon(Icons.Default.CenterFocusStrong, contentDescription = "Recenter City")
            }
        }
    }
}

/**
 * Draws an isometric ground tile (diamond shape).
 */
private fun DrawScope.drawIsometricTile(
    centerX: Float,
    centerY: Float,
    tileW: Float,
    tileH: Float,
    isRoad: Boolean
) {
    val path = Path().apply {
        moveTo(centerX, centerY - tileH / 2f)
        lineTo(centerX + tileW / 2f, centerY)
        lineTo(centerX, centerY + tileH / 2f)
        lineTo(centerX - tileW / 2f, centerY)
        close()
    }

    val tileColor = if (isRoad) {
        Color(0xFF1E283E) // Dark asphalt
    } else {
        Color(0xFF0F262C) // City landscaped park / foundation base
    }

    drawPath(path = path, color = tileColor, style = Fill)
    drawPath(
        path = path,
        color = if (isRoad) Color(0xFF2E3D5C) else Color(0xFF15373B),
        style = Stroke(width = 1.5f)
    )

    if (isRoad) {
        // Dashed center road marking
        drawLine(
            color = Color(0x66FBBF24),
            start = Offset(centerX, centerY - tileH / 4f),
            end = Offset(centerX, centerY + tileH / 4f),
            strokeWidth = 2f
        )
    }
}

/**
 * Draws animated small vehicles moving on the road grid.
 */
private fun DrawScope.drawMovingCars(
    originX: Float,
    originY: Float,
    tileW: Float,
    tileH: Float,
    progress: Float
) {
    // Car 1: Moves along gx = 2 road (from gy=0 to gy=4) - Mini Auto Rickshaw (Green & Yellow)
    val startX1 = (2f - 0f) * (tileW / 2f) + originX
    val startY1 = (2f + 0f) * (tileH / 2f) + originY
    val endX1 = (2f - 4f) * (tileW / 2f) + originX
    val endY1 = (2f + 4f) * (tileH / 2f) + originY

    val carX1 = startX1 + (endX1 - startX1) * progress
    val carY1 = startY1 + (endY1 - startY1) * progress

    // Lower green body
    drawRoundRect(
        color = Color(0xFF10B981), // Emerald/Green lower body
        topLeft = Offset(carX1 - 8f, carY1 - 6f),
        size = androidx.compose.ui.geometry.Size(16f, 12f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
    )
    // Yellow canopy top
    drawRoundRect(
        color = Color(0xFFFBBF24), // Yellow hood
        topLeft = Offset(carX1 - 6f, carY1 - 9f),
        size = androidx.compose.ui.geometry.Size(12f, 7f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )
    // Headlight glow
    drawCircle(
        color = Color(0xFFFEF08A),
        radius = 3.5f,
        center = Offset(carX1 - 8f, carY1)
    )
    drawCircle(
        color = Color(0x66FDE047),
        radius = 7f,
        center = Offset(carX1 - 8f, carY1)
    )

    // Car 2: Moves along gy = 2 road (from gx=4 to gx=0)
    val startX2 = (4f - 2f) * (tileW / 2f) + originX
    val startY2 = (4f + 2f) * (tileH / 2f) + originY
    val endX2 = (0f - 2f) * (tileW / 2f) + originX
    val endY2 = (0f + 2f) * (tileH / 2f) + originY

    val progressRev = (progress + 0.5f) % 1f
    val carX2 = startX2 + (endX2 - startX2) * progressRev
    val carY2 = startY2 + (endY2 - startY2) * progressRev

    drawRoundRect(
        color = SkyAccent,
        topLeft = Offset(carX2 - 7f, carY2 - 5f),
        size = androidx.compose.ui.geometry.Size(14f, 10f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )
}

/**
 * Draws a 2.5D Isometric Building with left wall, right wall, rooftop, windows and badge.
 */
private fun DrawScope.drawIsometricBuilding(
    centerX: Float,
    centerY: Float,
    width: Float,
    depth: Float,
    height: Float,
    tileH: Float,
    building: BuildingType,
    isSelected: Boolean,
    pulse: Float,
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    gameState: GameState
) {
    val halfW = width * 0.6f
    val halfH = tileH * 0.32f

    val topY = centerY - height
    val bottomY = centerY

    // 1. Selection aura / ground shadow
    if (isSelected) {
        val auraPath = Path().apply {
            moveTo(centerX, bottomY - halfH - 6f)
            lineTo(centerX + halfW + 10f, bottomY)
            lineTo(centerX, bottomY + halfH + 6f)
            lineTo(centerX - halfW - 10f, bottomY)
            close()
        }
        drawPath(
            path = auraPath,
            color = building.accentColor.copy(alpha = 0.35f + pulse * 0.25f),
            style = Fill
        )
    }

    // 2. Left Wall Facet
    val leftWall = Path().apply {
        moveTo(centerX - halfW, bottomY)
        lineTo(centerX, bottomY + halfH)
        lineTo(centerX, topY + halfH)
        lineTo(centerX - halfW, topY)
        close()
    }
    val leftColor = building.primaryColor.copy(
        red = (building.primaryColor.red * 0.65f).coerceIn(0f, 1f),
        green = (building.primaryColor.green * 0.65f).coerceIn(0f, 1f),
        blue = (building.primaryColor.blue * 0.65f).coerceIn(0f, 1f)
    )
    drawPath(path = leftWall, color = leftColor, style = Fill)
    drawPath(path = leftWall, color = Color(0x33000000), style = Stroke(width = 1.5f))

    // 3. Right Wall Facet
    val rightWall = Path().apply {
        moveTo(centerX, bottomY + halfH)
        lineTo(centerX + halfW, bottomY)
        lineTo(centerX + halfW, topY)
        lineTo(centerX, topY + halfH)
        close()
    }
    val rightColor = building.primaryColor.copy(
        red = (building.primaryColor.red * 0.85f).coerceIn(0f, 1f),
        green = (building.primaryColor.green * 0.85f).coerceIn(0f, 1f),
        blue = (building.primaryColor.blue * 0.85f).coerceIn(0f, 1f)
    )
    drawPath(path = rightWall, color = rightColor, style = Fill)
    drawPath(path = rightWall, color = Color(0x33000000), style = Stroke(width = 1.5f))

    // 4. Rooftop Facet
    val rooftop = Path().apply {
        moveTo(centerX, topY - halfH)
        lineTo(centerX + halfW, topY)
        lineTo(centerX, topY + halfH)
        lineTo(centerX - halfW, topY)
        close()
    }
    drawPath(path = rooftop, color = building.primaryColor, style = Fill)
    drawPath(
        path = rooftop,
        color = if (isSelected) building.accentColor else Color(0x44FFFFFF),
        style = Stroke(width = if (isSelected) 3f else 1.5f)
    )

    // 5. Rooftop helipad/garden accent
    drawCircle(
        color = building.accentColor.copy(alpha = 0.6f),
        radius = halfW * 0.28f,
        center = Offset(centerX, topY)
    )

    // 6. Glowing Windows on Right Wall
    val windowRows = 4
    val windowCols = 3
    for (r in 1..windowRows) {
        val yFrac = r.toFloat() / (windowRows + 1)
        val rowY = topY + (height * yFrac)
        for (c in 1..windowCols) {
            val xFrac = c.toFloat() / (windowCols + 1)
            val winX = centerX + (halfW * xFrac * 0.8f)
            val winY = rowY + (halfH * xFrac * 0.8f)

            drawRect(
                color = Color(0xCCFDE68A), // Warm yellow light
                topLeft = Offset(winX - 3f, winY - 3f),
                size = androidx.compose.ui.geometry.Size(6f, 6f)
            )
        }
    }

    // 7. Floating Building Badge with Icon & Dynamic Quick Status
    val badgeY = topY - halfH - 24f
    val dynamicStatus = when (building) {
        BuildingType.HOME -> "Rent ₹${gameState.expenses.rent}"
        BuildingType.CAREER_OFFICE -> "₹${gameState.career.monthlySalary / 1000}k/mo"
        BuildingType.BANK -> "FD 7.1%"
        BuildingType.STOCK_EXCHANGE -> "Nifty 📈"
        BuildingType.MARKETPLACE -> "Store"
        BuildingType.REAL_ESTATE -> "${gameState.properties.size} Owned"
        BuildingType.BUSINESS_DISTRICT -> "${gameState.businesses.size} Startups"
        BuildingType.FINANCIAL_ACADEMY -> "Lv.${gameState.player.level}"
        BuildingType.CHAI_STALL -> "Cutting Chai ☕"
    }

    val badgeText = "${building.iconSymbol} ${building.title}"
    val badgeSubtext = dynamicStatus

    val measuredTitle = textMeasurer.measure(
        text = badgeText,
        style = TextStyle(
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    )

    val measuredSub = textMeasurer.measure(
        text = badgeSubtext,
        style = TextStyle(
            color = building.accentColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold
        )
    )

    val badgeW = (measuredTitle.size.width.coerceAtLeast(measuredSub.size.width) + 24).toFloat()
    val badgeH = (measuredTitle.size.height + measuredSub.size.height + 12).toFloat()
    val badgeLeft = centerX - (badgeW / 2f)
    val badgeTop = badgeY - badgeH

    // Badge Background Pill
    drawRoundRect(
        color = NavySurface.copy(alpha = 0.92f),
        topLeft = Offset(badgeLeft, badgeTop),
        size = androidx.compose.ui.geometry.Size(badgeW, badgeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
    )

    drawRoundRect(
        color = if (isSelected) building.accentColor else NavyBorder,
        topLeft = Offset(badgeLeft, badgeTop),
        size = androidx.compose.ui.geometry.Size(badgeW, badgeH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f),
        style = Stroke(width = if (isSelected) 2.5f else 1f)
    )

    // Draw Title & Subtitle inside badge
    drawText(
        textLayoutResult = measuredTitle,
        topLeft = Offset(centerX - (measuredTitle.size.width / 2f), badgeTop + 4f)
    )
    drawText(
        textLayoutResult = measuredSub,
        topLeft = Offset(centerX - (measuredSub.size.width / 2f), badgeTop + measuredTitle.size.height + 4f)
    )
}
