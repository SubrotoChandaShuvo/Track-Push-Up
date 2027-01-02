package com.pushuptracker.ui.history

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.domain.model.BarChartPoint
import com.pushuptracker.domain.model.ChartBuilder
import com.pushuptracker.domain.model.ChartRange
import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.domain.model.HistoryChartData
import com.pushuptracker.ui.components.PushUpTypeIcon
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBarChartCard(
    chartData: HistoryChartData,
    selectedRange: ChartRange,
    onRangeSelected: (ChartRange) -> Unit,
    selectedTypeId: Long?,
    filterableTypes: List<PushUpTypeEntity>,
    onTypeSelected: (Long?) -> Unit,
    selectedBarDate: String?,
    onBarSelected: (String?) -> Unit,
    onOpenDayDetail: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var typeMenuExpanded by remember { mutableStateOf(false) }
    val selectedTypeName = remember(selectedTypeId, filterableTypes) {
        if (selectedTypeId == null) {
            "All types"
        } else {
            val type = filterableTypes.find { it.id == selectedTypeId }
            if (type == null) "All types"
            else if (type.isHidden) "${type.name} (hidden)" else type.name
        }
    }

    val selectedPoint = remember(selectedBarDate, chartData.points) {
        chartData.points.find { it.localDate == selectedBarDate }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Range selector chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartRange.entries.forEach { range ->
                    val isSelected = range == selectedRange
                    FilterChip(
                        selected = isSelected,
                        onClick = { onRangeSelected(range) },
                        label = {
                            Text(
                                text = range.shortLabel,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.height(40.dp)
                    )
                }
            }

            // Type filter dropdown
            ExposedDropdownMenuBox(
                expanded = typeMenuExpanded,
                onExpandedChange = { typeMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedTypeName,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    label = { Text("Filter by type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeMenuExpanded,
                    onDismissRequest = { typeMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All types") },
                        onClick = {
                            onTypeSelected(null)
                            typeMenuExpanded = false
                        }
                    )
                    filterableTypes.forEach { type ->
                        DropdownMenuItem(
                            leadingIcon = { PushUpTypeIcon(typeName = type.name, size = 28.dp) },
                            text = {
                                Text(if (type.isHidden) "${type.name} (hidden)" else type.name)
                            },
                            onClick = {
                                onTypeSelected(type.id)
                                typeMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Summary cards row: Total, Daily average, Best day
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChartSummaryMiniCard(
                    label = "TOTAL REPS",
                    value = chartData.summary.totalReps.toString(),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                val avgText = if (chartData.summary.dailyAverage % 1.0 == 0.0) {
                    chartData.summary.dailyAverage.toInt().toString()
                } else {
                    String.format(Locale.ENGLISH, "%.1f", chartData.summary.dailyAverage)
                }
                ChartSummaryMiniCard(
                    label = "DAILY AVG",
                    value = avgText,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                ChartSummaryMiniCard(
                    label = "PR / BEST",
                    value = (chartData.summary.bestDay?.totalReps ?: 0).toString(),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            // Compact color legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = MaterialTheme.colorScheme.primary, label = "Today")
                LegendDot(color = MaterialTheme.colorScheme.tertiary, label = "PR")
                LegendDot(color = MaterialTheme.colorScheme.secondary, label = "Logged")
                if (selectedRange != ChartRange.LAST_7_DAYS && chartData.points.size > 7) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Scroll →",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Chart body or empty state
            if (chartData.points.isEmpty() || chartData.summary.totalReps == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "No push-ups in this view",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Try a wider range or switch back to all types.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (selectedTypeId != null || selectedRange == ChartRange.LAST_7_DAYS) {
                        OutlinedButton(
                            onClick = onResetFilters,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Show all data")
                        }
                    }
                }
            } else {
                ScrollableCanvasBarChart(
                    points = chartData.points,
                    maxY = chartData.maxY,
                    isScrollableRange = selectedRange != ChartRange.LAST_7_DAYS,
                    selectedBarDate = selectedBarDate,
                    onBarTapped = { dateIso ->
                        onBarSelected(if (selectedBarDate == dateIso) null else dateIso)
                    }
                )
            }

            // Tap-a-bar callout with "Open day" button
            AnimatedVisibility(
                visible = selectedPoint != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                selectedPoint?.let { point ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val badge = buildString {
                                    append(DateFormatters.formatFriendlyDate(point.localDate))
                                    if (point.isBestDay) append(" · Best day")
                                }
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${point.totalReps} ${if (point.totalReps == 1) "push-up" else "push-ups"}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Button(
                                onClick = { onOpenDayDetail(point.localDate) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Open day")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartSummaryMiniCard(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = contentColor.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        AnimatedContent(
            targetState = value,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "summary_value_$label"
        ) { target ->
            Text(
                text = target,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ScrollableCanvasBarChart(
    points: List<BarChartPoint>,
    maxY: Int,
    isScrollableRange: Boolean,
    selectedBarDate: String?,
    onBarTapped: (String) -> Unit
) {
    val chartHeight = 164.dp
    val xLabelHeight = 24.dp
    val yAxisWidth = 34.dp

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val zeroBarColor = MaterialTheme.colorScheme.outlineVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val selectionStroke = MaterialTheme.colorScheme.onSurface

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bar_grow"
    )
    var animationTrigger by remember(points) { mutableStateOf(0f) }
    val barScale by animateFloatAsState(
        targetValue = animationTrigger,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "bar_scale"
    )
    LaunchedEffect(points) {
        animationTrigger = 0f
        animationTrigger = 1f
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(points.size, isScrollableRange) {
        if (isScrollableRange) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(chartHeight + xLabelHeight)
    ) {
        // Fixed Y-axis labels
        Column(
            modifier = Modifier
                .width(yAxisWidth)
                .height(chartHeight),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            listOf(maxY, maxY / 2, 0).forEach { tick ->
                Text(
                    text = tick.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
        }

        // Chart bars area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            val slotWidth: Dp = if (isScrollableRange && points.size > 7) {
                38.dp
            } else {
                (maxWidth / points.size.coerceAtLeast(1)).coerceAtLeast(32.dp)
            }
            val totalContentWidth = slotWidth * points.size
            val rowModifier = if (isScrollableRange && points.size > 7) {
                Modifier
                    .horizontalScroll(scrollState)
                    .width(totalContentWidth)
            } else {
                Modifier.fillMaxWidth()
            }

            Column(modifier = rowModifier.fillMaxHeight()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.isEmpty()) return@detectTapGestures
                                val singleSlotPx = size.width.toFloat() / points.size
                                val tappedIndex = (offset.x / singleSlotPx)
                                    .toInt()
                                    .coerceIn(0, points.lastIndex)
                                onBarTapped(points[tappedIndex].localDate)
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Horizontal dashed/subtle gridlines at 0%, 50%, 100%
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = h * (1f - frac)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val slotPx = w / points.size.coerceAtLeast(1)
                    val barWidth = (slotPx * 0.62f).coerceIn(10.dp.toPx(), 28.dp.toPx())
                    val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    val effectiveScale = (barScale * animProgress).coerceIn(0.05f, 1f)

                    points.forEachIndexed { index, point ->
                        val centerX = slotPx * index + slotPx / 2f
                        val left = centerX - barWidth / 2f
                        val isSelected = selectedBarDate == point.localDate

                        if (point.totalReps == 0) {
                            val stubHeight = 3.dp.toPx()
                            drawRoundRect(
                                color = zeroBarColor,
                                topLeft = Offset(left, h - stubHeight),
                                size = Size(barWidth, stubHeight),
                                cornerRadius = corner
                            )
                        } else {
                            val targetHeight = (point.totalReps.toFloat() / maxY.coerceAtLeast(1)) * (h - 6.dp.toPx())
                            val barHeight = (targetHeight * effectiveScale).coerceAtLeast(6.dp.toPx())
                            val topY = h - barHeight

                            val baseColor = when {
                                point.isBestDay -> tertiaryColor
                                point.isToday -> primaryColor
                                else -> secondaryColor
                            }
                            val alpha = if (selectedBarDate != null && !isSelected) 0.45f else 1f
                            val brush = Brush.verticalGradient(
                                colors = listOf(
                                    baseColor.copy(alpha = alpha),
                                    baseColor.copy(alpha = alpha * 0.72f)
                                ),
                                startY = topY,
                                endY = h
                            )

                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(left, topY),
                                size = Size(barWidth, barHeight),
                                cornerRadius = corner
                            )

                            if (isSelected) {
                                drawRoundRect(
                                    color = selectionStroke,
                                    topLeft = Offset(left - 1.dp.toPx(), topY - 1.dp.toPx()),
                                    size = Size(barWidth + 2.dp.toPx(), barHeight + 2.dp.toPx()),
                                    cornerRadius = corner,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }
                }

                // X-axis labels aligned with each bar slot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(xLabelHeight),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    points.forEach { point ->
                        val isSelected = selectedBarDate == point.localDate
                        val label = ChartBuilder.formatCompactAxisLabel(point.localDate)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 10.sp,
                                fontWeight = if (point.isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (point.isToday || isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

