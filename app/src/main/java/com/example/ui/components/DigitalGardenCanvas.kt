package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.GardenItemEntity
import com.example.data.model.GardenSpecies
import com.example.data.model.GardenTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun DigitalGardenCanvas(
    items: List<GardenItemEntity>,
    tier: GardenTier,
    modifier: Modifier = Modifier,
    height: Dp = 270.dp,
    interactive: Boolean = true,
    onPlantSelected: ((GardenItemEntity) -> Unit)? = null
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    val sortedItems = remember(items) { items.sortedBy { it.plotY } }
    val growthScale by animateFloatAsState(
        targetValue = if (items.isNotEmpty()) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "gardenGrowth"
    )
    val swayPhase = 0f

    var selectedPlant by remember { mutableStateOf<GardenItemEntity?>(null) }
    val widthPerPlot = 290.dp
    val totalPlots = maxOf(1, tier.plotColumns)
    val canvasWidth = widthPerPlot * totalPlots

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .then(
                    if (interactive && totalPlots > 1) {
                        Modifier.horizontalScroll(rememberScrollState())
                    } else Modifier
                )
        ) {
            val effectiveModifier = if (interactive && totalPlots > 1) {
                Modifier.width(canvasWidth).height(height)
            } else {
                Modifier.fillMaxWidth().height(height)
            }

            Canvas(
                modifier = effectiveModifier.pointerInput(items, interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { tapOffset ->
                        val hit = items.minByOrNull { item ->
                            val ix = item.plotX * size.width
                            val iy = item.plotY * size.height
                            hypot(ix - tapOffset.x, iy - tapOffset.y)
                        }
                        if (hit != null) {
                            val dist = hypot(
                                hit.plotX * size.width - tapOffset.x,
                                hit.plotY * size.height - tapOffset.y
                            )
                            if (dist < 64f) {
                                selectedPlant = hit
                                onPlantSelected?.invoke(hit)
                            } else {
                                selectedPlant = null
                            }
                        }
                    }
                }
            ) {
                val w = size.width
                val h = size.height

                // Warm sanctuary sky & courtyard gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.14f),
                            tertiaryColor.copy(alpha = 0.10f),
                            surfaceVariant.copy(alpha = 0.55f)
                        )
                    )
                )

                // Sun / crescent glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tertiaryColor.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.18f),
                        radius = h * 0.32f
                    ),
                    radius = h * 0.32f,
                    center = Offset(w * 0.85f, h * 0.18f)
                )

                // Archway silhouettes unlocked at ARCHWAY_PAVILION+
                if (tier.ordinal >= GardenTier.ARCHWAY_PAVILION.ordinal) {
                    val archCount = totalPlots
                    for (i in 0 until archCount) {
                        val cx = w * (i + 0.5f) / archCount
                        drawMihrabArch(
                            centerX = cx,
                            baseY = h * 0.48f,
                            width = 76f,
                            height = 96f,
                            color = tertiaryColor.copy(alpha = 0.24f)
                        )
                    }
                }

                // Hanging golden lanterns at ILLUMINATED_OASIS
                if (tier.ordinal >= GardenTier.ILLUMINATED_OASIS.ordinal) {
                    val lanternCount = totalPlots + 1
                    for (i in 1 until lanternCount) {
                        val lx = w * i / lanternCount.toFloat()
                        drawLine(
                            color = tertiaryColor.copy(alpha = 0.55f),
                            start = Offset(lx, 0f),
                            end = Offset(lx, h * 0.14f),
                            strokeWidth = 2f
                        )
                        drawCircle(
                            color = Color(0xFFFFD86B).copy(alpha = 0.78f + swayPhase * 0.1f),
                            radius = 9f,
                            center = Offset(lx, h * 0.16f)
                        )
                    }
                }

                // Rolling terraced garden turf
                val groundTop = h * 0.42f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF4B8B5E).copy(alpha = 0.36f),
                            Color(0xFF285D3B).copy(alpha = 0.55f)
                        ),
                        startY = groundTop,
                        endY = h
                    ),
                    topLeft = Offset(0f, groundTop),
                    size = Size(w, h - groundTop),
                    cornerRadius = CornerRadius(24f, 24f)
                )

                // Stone courtyard walkway
                drawRoundRect(
                    color = tertiaryColor.copy(alpha = 0.18f),
                    topLeft = Offset(w * 0.04f, h * 0.57f),
                    size = Size(w * 0.92f, h * 0.10f),
                    cornerRadius = CornerRadius(18f, 18f)
                )

                // Octagonal fountain unlocked at FOUNTAIN_TERRACE+
                if (tier.ordinal >= GardenTier.FOUNTAIN_TERRACE.ordinal) {
                    val fx = w * 0.5f
                    val fy = h * 0.62f
                    drawOctagonalFountain(
                        center = Offset(fx, fy),
                        outerRadius = 32f,
                        stoneColor = onSurface.copy(alpha = 0.22f),
                        waterColor = Color(0xFF4CA8B8),
                        pulse = swayPhase
                    )
                }

                // Draw planted trees & flowers sorted back-to-front by plotY
                sortedItems.forEach { item ->
                    val px = item.plotX * w
                    val py = item.plotY * h
                    val isSelected = selectedPlant?.id == item.id
                    val species = runCatching { GardenSpecies.valueOf(item.species) }
                        .getOrDefault(GardenSpecies.OLIVE_TREE)
                    drawBotanicalItem(
                        species = species,
                        base = Offset(px, py),
                        sway = (1f - growthScale) * 14f,
                        highlighted = isSelected,
                        accent = tertiaryColor
                    )
                }
            }
        }

        if (selectedPlant != null) {
            val p = selectedPlant!!
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "${p.species.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }} • Grown from ${p.label}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

private fun DrawScope.drawMihrabArch(
    centerX: Float,
    baseY: Float,
    width: Float,
    height: Float,
    color: Color
) {
    val half = width / 2f
    val path = Path().apply {
        moveTo(centerX - half, baseY)
        lineTo(centerX - half, baseY - height * 0.55f)
        quadraticTo(centerX - half * 0.5f, baseY - height * 0.85f, centerX, baseY - height)
        quadraticTo(centerX + half * 0.5f, baseY - height * 0.85f, centerX + half, baseY - height * 0.55f)
        lineTo(centerX + half, baseY)
        close()
    }
    drawPath(path, color = color, style = Stroke(width = 3f))
}

private fun DrawScope.drawOctagonalFountain(
    center: Offset,
    outerRadius: Float,
    stoneColor: Color,
    waterColor: Color,
    pulse: Float
) {
    val path = Path()
    for (i in 0 until 8) {
        val angle = (i * 45.0) * PI / 180.0
        val x = center.x + outerRadius * cos(angle).toFloat()
        val y = center.y + outerRadius * 0.65f * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = stoneColor)
    drawOval(
        color = waterColor.copy(alpha = 0.72f),
        topLeft = Offset(center.x - outerRadius * 0.65f, center.y - outerRadius * 0.42f),
        size = Size(outerRadius * 1.3f, outerRadius * 0.84f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = 4f + pulse * 1.5f,
        center = center
    )
}

private fun DrawScope.drawBotanicalItem(
    species: GardenSpecies,
    base: Offset,
    sway: Float,
    highlighted: Boolean,
    accent: Color
) {
    if (highlighted) {
        drawCircle(
            color = accent.copy(alpha = 0.42f),
            radius = if (species.isTree) 30f else 18f,
            center = base.copy(y = base.y - if (species.isTree) 22f else 8f)
        )
    }
    when (species) {
        GardenSpecies.OLIVE_TREE -> {
            drawLine(
                color = Color(0xFF6B4C35),
                start = base,
                end = Offset(base.x + sway * 0.4f, base.y - 26f),
                strokeWidth = 6f
            )
            drawCircle(Color(0xFF3E6B48), radius = 16f, center = Offset(base.x - 7f + sway, base.y - 32f))
            drawCircle(Color(0xFF558B5B), radius = 18f, center = Offset(base.x + 6f + sway, base.y - 35f))
            drawCircle(Color(0xFF70A373), radius = 13f, center = Offset(base.x + sway, base.y - 44f))
        }
        GardenSpecies.DATE_PALM -> {
            drawLine(
                color = Color(0xFF7A5638),
                start = base,
                end = Offset(base.x + sway * 0.5f, base.y - 36f),
                strokeWidth = 5.5f
            )
            val top = Offset(base.x + sway * 0.5f, base.y - 36f)
            for (angleDeg in listOf(-150f, -110f, -70f, -30f, 10f)) {
                val rad = angleDeg * PI / 180.0
                val tip = Offset(
                    top.x + (22f * cos(rad)).toFloat(),
                    top.y + (16f * sin(rad)).toFloat()
                )
                drawLine(Color(0xFF2D7A4D), start = top, end = tip, strokeWidth = 4f)
            }
            drawCircle(Color(0xFFC98B2B), radius = 3.5f, center = Offset(top.x - 3f, top.y + 4f))
            drawCircle(Color(0xFFC98B2B), radius = 3.5f, center = Offset(top.x + 3f, top.y + 4f))
        }
        GardenSpecies.CYPRESS -> {
            drawLine(
                color = Color(0xFF5C402B),
                start = base,
                end = Offset(base.x, base.y - 14f),
                strokeWidth = 5f
            )
            val path = Path().apply {
                moveTo(base.x - 11f, base.y - 12f)
                quadraticTo(base.x - 9f + sway * 0.5f, base.y - 34f, base.x + sway, base.y - 54f)
                quadraticTo(base.x + 9f + sway * 0.5f, base.y - 34f, base.x + 11f, base.y - 12f)
                close()
            }
            drawPath(path, color = Color(0xFF1F5438))
        }
        GardenSpecies.FIG_TREE -> {
            drawLine(
                color = Color(0xFF6D4F3A),
                start = base,
                end = Offset(base.x, base.y - 22f),
                strokeWidth = 7f
            )
            drawOval(
                color = Color(0xFF397249),
                topLeft = Offset(base.x - 20f + sway, base.y - 44f),
                size = Size(40f, 26f)
            )
            drawCircle(Color(0xFF8A4E6F), radius = 3f, center = Offset(base.x - 8f + sway, base.y - 30f))
            drawCircle(Color(0xFF8A4E6F), radius = 3f, center = Offset(base.x + 9f + sway, base.y - 27f))
        }
        GardenSpecies.JASMINE -> {
            drawCircle(Color(0xFF3E7C4D), radius = 9f, center = Offset(base.x, base.y - 6f))
            drawCircle(Color(0xFFFFFBF0), radius = 4f, center = Offset(base.x - 4f + sway * 0.3f, base.y - 10f))
            drawCircle(Color(0xFFFFFBF0), radius = 4f, center = Offset(base.x + 4f + sway * 0.3f, base.y - 8f))
            drawCircle(Color(0xFFE7B84A), radius = 1.8f, center = Offset(base.x - 4f + sway * 0.3f, base.y - 10f))
        }
        GardenSpecies.ROSE_BUSH -> {
            drawCircle(Color(0xFF2F693F), radius = 10f, center = Offset(base.x, base.y - 6f))
            drawCircle(Color(0xFFD14D6A), radius = 4.2f, center = Offset(base.x - 4f + sway * 0.3f, base.y - 10f))
            drawCircle(Color(0xFFE86A85), radius = 4.2f, center = Offset(base.x + 4f + sway * 0.3f, base.y - 9f))
            drawCircle(Color(0xFFD14D6A), radius = 3.6f, center = Offset(base.x + sway * 0.3f, base.y - 14f))
        }
        GardenSpecies.POMEGRANATE_BLOOM -> {
            drawCircle(Color(0xFF377246), radius = 10f, center = Offset(base.x, base.y - 7f))
            drawCircle(Color(0xFFD95830), radius = 4.5f, center = Offset(base.x + sway * 0.3f, base.y - 12f))
            drawCircle(Color(0xFFE87443), radius = 3.5f, center = Offset(base.x + 5f + sway * 0.3f, base.y - 8f))
        }
        GardenSpecies.WILDFLOWER -> {
            drawCircle(Color(0xFF458252), radius = 8f, center = Offset(base.x, base.y - 5f))
            drawCircle(Color(0xFF9C7AD6), radius = 3.5f, center = Offset(base.x - 3f + sway * 0.3f, base.y - 10f))
            drawCircle(Color(0xFFF2C94C), radius = 3.2f, center = Offset(base.x + 4f + sway * 0.3f, base.y - 9f))
        }
    }
}
