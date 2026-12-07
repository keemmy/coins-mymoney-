package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MoneyTransaction
import com.example.data.model.ThaiDateUtils
import com.example.ui.theme.Brand200
import com.example.ui.theme.Brand500
import com.example.ui.theme.Brand800
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import kotlin.math.roundToInt

private data class CategorySlice(
    val category: String,
    val total: Double,
    val percentage: Int,
    val color: Color,
)

@Composable
fun DonutChartCard(
    transactions: List<MoneyTransaction>,
    selectedChartTab: String,
    onSelectChartTab: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = transactions.filter { it.type == selectedChartTab }
    val grandTotal = filtered.sumOf { it.amount }
    val grouped = filtered.groupBy { it.category.ifBlank { "อื่นๆ" } }
        .entries
        .sortedByDescending { entry -> entry.value.sumOf { it.amount } }

    val slices = grouped.mapIndexed { idx, entry ->
        val sum = entry.value.sumOf { it.amount }
        val pct = if (grandTotal > 0.0) ((sum / grandTotal) * 100.0).roundToInt() else 0
        CategorySlice(
            category = entry.key,
            total = sum,
            percentage = pct,
            color = ChartPalette[idx % ChartPalette.size],
        )
    }

    val sweepProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "donut_sweep",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, Brand200.copy(alpha = 0.6f)),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = Brand500,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.chart_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Slate100)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ChartTabPill(
                        label = stringResource(R.string.chart_expense),
                        selected = selectedChartTab == MoneyTransaction.TYPE_EXPENSE,
                        onClick = { onSelectChartTab(MoneyTransaction.TYPE_EXPENSE) },
                        modifier = Modifier.testTag("chart_tab_expense"),
                    )
                    ChartTabPill(
                        label = stringResource(R.string.chart_income),
                        selected = selectedChartTab == MoneyTransaction.TYPE_INCOME,
                        onClick = { onSelectChartTab(MoneyTransaction.TYPE_INCOME) },
                        modifier = Modifier.testTag("chart_tab_income"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (slices.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Slate200,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 18.dp.toPx()),
                            )
                        }
                        Text(
                            text = "฿0",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate400,
                        )
                    }
                    Text(
                        text = stringResource(R.string.chart_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier.size(148.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            val strokeWidth = 22.dp.toPx()
                            val diameter = size.minDimension - strokeWidth
                            val topLeft = Offset(
                                (size.width - diameter) / 2f,
                                (size.height - diameter) / 2f,
                            )
                            val arcSize = Size(diameter, diameter)

                            var startAngle = -90f
                            slices.forEach { slice ->
                                val rawSweep = ((slice.total / grandTotal) * 360.0).toFloat()
                                val gap = if (slices.size > 1) 2.5f else 0f
                                val sweep = ((rawSweep - gap) * sweepProgress).coerceAtLeast(1f)
                                drawArc(
                                    color = slice.color,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                                )
                                startAngle += rawSweep
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedChartTab == MoneyTransaction.TYPE_INCOME) "รายรับ" else "รายจ่าย",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500,
                            )
                            Text(
                                text = "฿${ThaiDateUtils.formatCurrency(grandTotal)}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        slices.forEachIndexed { idx, slice ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(slice.color),
                                    )
                                    Text(
                                        text = slice.category,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = Slate700,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "฿${ThaiDateUtils.formatCurrency(slice.total)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = Slate800,
                                    )
                                    Text(
                                        text = "${slice.percentage}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400,
                                    )
                                }
                            }
                            if (idx < slices.lastIndex) {
                                HorizontalDivider(color = Slate50)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) CardWhite else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (selected) Brand800 else Slate500,
            )
        }
    }
}
