package com.expensetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expensetracker.ui.theme.LightGrayBorder
import com.expensetracker.ui.theme.MediumGray
import com.expensetracker.ui.theme.NearBlack
import com.expensetracker.ui.screens.stats.CategoryBreakdown
import com.expensetracker.ui.screens.stats.DailyTotal
import com.expensetracker.ui.theme.OffWhite
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DonutChart(
    categories: List<CategoryBreakdown>,
    modifier: Modifier = Modifier,
    currencySymbol: String = "\u20B9"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val strokeWidth = 40f
                val radius = (size.minDimension - strokeWidth) / 2
                val topLeft = Offset(
                    (size.width - radius * 2) / 2,
                    (size.height - radius * 2) / 2
                )
                val arcSize = Size(radius * 2, radius * 2)

                var startAngle = -90f
                categories.forEach { item ->
                    val sweepAngle = item.percentage * 360f
                    drawArc(
                        color = item.category.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweepAngle
                }

                if (categories.isEmpty()) {
                    drawArc(
                        color = LightGrayBorder,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }
            }

            if (categories.isNotEmpty()) {
                val totalText = currencySymbol + NumberFormat.getNumberInstance(Locale.getDefault()).apply {
                    minimumFractionDigits = 0
                    maximumFractionDigits = 0
                }.format(categories.sumOf { it.total }.toInt())
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = NearBlack,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        categories.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .padding(0.dp)
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        drawCircle(color = item.category.color)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = item.category.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NearBlack,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$currencySymbol${NumberFormat.getNumberInstance(Locale.getDefault()).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(item.total)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NearBlack,
                    modifier = Modifier.width(100.dp),
                    textAlign = TextAlign.End
                )
                Text(
                    text = "${(item.percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MediumGray,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
fun BarChart(
    dailyTotals: List<DailyTotal>,
    modifier: Modifier = Modifier,
    currencySymbol: String = "\u20B9"
) {
    val maxTotal = dailyTotals.maxOfOrNull { it.total } ?: 1.0
    val labels = listOf(1, dailyTotals.size / 2, dailyTotals.size)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            if (dailyTotals.isEmpty()) return@Canvas

            val barWidth = size.width / dailyTotals.size * 0.7f
            val gap = size.width / dailyTotals.size * 0.3f
            val chartHeight = size.height - 4.dp.toPx()

            dailyTotals.forEachIndexed { index, dailyTotal ->
                val barHeight = if (maxTotal > 0) (dailyTotal.total / maxTotal * chartHeight).toFloat() else 0f
                val x = index * (barWidth + gap) + gap / 2

                drawRect(
                    color = Color(0xFF2563EB).copy(alpha = 0.7f),
                    topLeft = Offset(x, chartHeight - barHeight),
                    size = Size(barWidth, barHeight)
                )
            }

            for (label in labels) {
                if (label <= dailyTotals.size) {
                    val x = (label - 1) * (barWidth + gap) + gap / 2 + barWidth / 2
                    drawCircle(
                        color = MediumGray,
                        radius = 2.dp.toPx(),
                        center = Offset(x, size.height - 1.dp.toPx())
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "1",
                style = MaterialTheme.typography.bodySmall,
                color = MediumGray
            )
            if (dailyTotals.size > 2) {
                Text(
                    text = "${dailyTotals.size / 2}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MediumGray
                )
            }
            Text(
                text = "${dailyTotals.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MediumGray
            )
        }
    }
}
