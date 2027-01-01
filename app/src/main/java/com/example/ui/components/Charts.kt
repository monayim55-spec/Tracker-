package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.data.CategoryDef
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.daysInMonth
import com.example.data.todayIso
import com.example.ui.i18n.DAYS_BN
import com.example.ui.i18n.DAYS_EN
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class ChartBarPoint(
    val label: String,
    val income: Double,
    val expense: Double,
    val dateFilter: String? = null,
    val catFilter: String? = null
)

data class CategorySlice(
    val category: CategoryDef,
    val amount: Double
)

@Composable
fun ChartLegendDots(settings: AppSettings) {
    val p = KhorochTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(p.green))
            Text(tr(settings.lang, "লাভ", "Income"), style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(p.accent))
            Text(tr(settings.lang, "খরচ", "Expense"), style = MaterialTheme.typography.labelSmall, color = p.muted)
        }
    }
}

@Composable
fun GroupedBarChart(
    points: List<ChartBarPoint>,
    settings: AppSettings,
    onPointClick: ((ChartBarPoint) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    if (points.isEmpty()) {
        Box(modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            Text(tr(settings.lang, "এখনো কোনো হিসাব নেই", "No data yet"), color = p.muted)
        }
        return
    }
    val maxVal = max(1.0, points.maxOf { max(it.income, it.expense) })
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .pointerInput(points) {
                    if (onPointClick != null) {
                        detectTapGestures { offset ->
                            val idx = (offset.x / (size.width / points.size.toFloat()))
                                .toInt().coerceIn(0, points.lastIndex)
                            onPointClick(points[idx])
                        }
                    }
                }
        ) {
            val colW = size.width / points.size
            val barW = min(colW * 0.30f, 16.dp.toPx()).coerceAtLeast(3.dp.toPx())
            val gap = 3.dp.toPx()
            val usableH = size.height - 8.dp.toPx()

            // subtle dashed baseline
            drawLine(
                color = p.muted.copy(alpha = 0.2f),
                start = Offset(0f, size.height - 1.dp.toPx()),
                end = Offset(size.width, size.height - 1.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )

            points.forEachIndexed { idx, pt ->
                val centerX = colW * idx + colW / 2f
                val incH = ((pt.income / maxVal) * usableH).toFloat().coerceAtLeast(if (pt.income > 0) 6.dp.toPx() else 2.dp.toPx())
                val expH = ((pt.expense / maxVal) * usableH).toFloat().coerceAtLeast(if (pt.expense > 0) 6.dp.toPx() else 2.dp.toPx())

                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF0A9D58))),
                    topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                    size = Size(barW, incH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(p.accent, p.accent2)),
                    topLeft = Offset(centerX + gap / 2f, size.height - expH),
                    size = Size(barW, expH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = p.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LineAreaChart(
    points: List<ChartBarPoint>,
    filledArea: Boolean,
    settings: AppSettings,
    onPointClick: ((ChartBarPoint) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    if (points.isEmpty()) {
        Box(modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            Text(tr(settings.lang, "এখনো কোনো হিসাব নেই", "No data yet"), color = p.muted)
        }
        return
    }
    val maxVal = max(1.0, points.maxOf { max(it.income, it.expense) })
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
                .pointerInput(points) {
                    if (onPointClick != null) {
                        detectTapGestures { offset ->
                            val step: Float = if (points.size <= 1) size.width.toFloat() else size.width.toFloat() / (points.size - 1).toFloat()
                            val idx = (offset.x / step).roundToInt().coerceIn(0, points.lastIndex)
                            onPointClick(points[idx])
                        }
                    }
                }
        ) {
            val padH = 12.dp.toPx()
            val padT = 12.dp.toPx()
            val padB = 8.dp.toPx()
            val chartW = (size.width - padH * 2).coerceAtLeast(1f)
            val chartH = (size.height - padT - padB).coerceAtLeast(1f)
            fun xOf(i: Int) = if (points.size == 1) size.width / 2f else padH + i * chartW / (points.size - 1)
            fun yOf(v: Double) = padT + ((1.0 - v / maxVal) * chartH).toFloat()

            // Grid lines
            listOf(0f, 0.5f, 1f).forEach { f ->
                val y = padT + chartH * f
                drawLine(
                    color = p.muted.copy(alpha = 0.22f),
                    start = Offset(padH, y),
                    end = Offset(size.width - padH, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            }

            val incPath = Path()
            val expPath = Path()
            points.forEachIndexed { i, pt ->
                val x = xOf(i)
                val yi = yOf(pt.income)
                val ye = yOf(pt.expense)
                if (i == 0) {
                    incPath.moveTo(x, yi)
                    expPath.moveTo(x, ye)
                } else {
                    incPath.lineTo(x, yi)
                    expPath.lineTo(x, ye)
                }
            }

            if (filledArea && points.size > 1) {
                val baseY = padT + chartH
                val expFill = Path().apply {
                    addPath(expPath)
                    lineTo(xOf(points.lastIndex), baseY)
                    lineTo(xOf(0), baseY)
                    close()
                }
                val incFill = Path().apply {
                    addPath(incPath)
                    lineTo(xOf(points.lastIndex), baseY)
                    lineTo(xOf(0), baseY)
                    close()
                }
                drawPath(incFill, color = p.green.copy(alpha = 0.16f))
                drawPath(expFill, color = p.accent.copy(alpha = 0.20f))
            }

            drawPath(incPath, color = p.green, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(expPath, color = p.accent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            points.forEachIndexed { i, pt ->
                val x = xOf(i)
                drawCircle(color = p.green, radius = 4.dp.toPx(), center = Offset(x, yOf(pt.income)))
                drawCircle(color = p.accent, radius = 5.dp.toPx(), center = Offset(x, yOf(pt.expense)))
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(x, yOf(pt.expense)))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = p.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun DonutPieChart(
    slices: List<CategorySlice>,
    settings: AppSettings,
    isDonut: Boolean = true,
    onSliceClick: ((CategoryDef) -> Unit)? = null
) {
    val p = KhorochTheme.palette
    val total = slices.sumOf { it.amount }
    if (slices.isEmpty() || total <= 0.0) {
        Text(
            text = tr(settings.lang, "এখনো কোনো খরচ নেই", "No expenses yet"),
            style = MaterialTheme.typography.bodyMedium,
            color = p.muted,
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            textAlign = TextAlign.Center
        )
        return
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(188.dp), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(slices) {
                        if (onSliceClick != null) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val dist = sqrt(dx * dx + dy * dy)
                                val r = min(cx, cy)
                                if (dist <= r && (!isDonut || dist >= r * 0.45f)) {
                                    var angle = (atan2(dy, dx) * 180.0 / PI) + 90.0
                                    if (angle < 0) angle += 360.0
                                    var acc = 0.0
                                    for (s in slices) {
                                        acc += (s.amount / total) * 360.0
                                        if (angle <= acc) {
                                            onSliceClick(s.category)
                                            break
                                        }
                                    }
                                }
                            }
                        }
                    }
            ) {
                val strokeW = if (isDonut) 26.dp.toPx() else size.minDimension / 2f
                val d = if (isDonut) size.minDimension - strokeW else size.minDimension
                val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                val arcSize = Size(d, d)
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = ((slice.amount / total) * 360.0).toFloat()
                    if (isDonut) {
                        drawArc(
                            color = Color(slice.category.colorHex),
                            startAngle = startAngle,
                            sweepAngle = (sweep - 1.5f).coerceAtLeast(1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW)
                        )
                    } else {
                        drawArc(
                            color = Color(slice.category.colorHex),
                            startAngle = startAngle,
                            sweepAngle = sweep.coerceAtLeast(1f),
                            useCenter = true,
                            topLeft = Offset.Zero,
                            size = size
                        )
                        drawArc(
                            color = p.solid,
                            startAngle = startAngle,
                            sweepAngle = sweep.coerceAtLeast(1f),
                            useCenter = true,
                            topLeft = Offset.Zero,
                            size = size,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    startAngle += sweep
                }
            }
            if (isDonut) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = fmtMoney(total, settings),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = p.text,
                        maxLines = 1
                    )
                    Text(
                        text = tr(settings.lang, "মোট খরচ", "Total expense"),
                        style = MaterialTheme.typography.labelSmall,
                        color = p.muted
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            slices.forEachIndexed { index, slice ->
                val pct = ((slice.amount / total) * 100).roundToInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onSliceClick != null) { onSliceClick?.invoke(slice.category) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(slice.category.colorHex))
                    )
                    Text(
                        text = slice.category.name(settings.lang),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = p.text,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = fmtMoney(slice.amount, settings),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = p.text
                    )
                    Text(
                        text = "${fmtNum(pct, settings)}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = p.faint,
                        modifier = Modifier.width(38.dp),
                        textAlign = TextAlign.End
                    )
                }
                if (index < slices.lastIndex) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(p.hair))
                }
            }
        }
    }
}

@Composable
fun MiniSparkBars(values: List<Double>, modifier: Modifier = Modifier) {
    val maxVal = max(1.0, values.maxOrNull() ?: 1.0)
    Row(
        modifier = modifier.fillMaxWidth().height(42.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEach { v ->
            val frac = (v / maxVal).toFloat().coerceIn(0.12f, 1f)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((42 * frac).dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = 0.85f))
            )
        }
    }
}

@Composable
fun SpendingCalendarGrid(
    yearMonth: String,
    transactions: List<TransactionItem>,
    settings: AppSettings,
    onDayClick: (String) -> Unit
) {
    val p = KhorochTheme.palette
    val parts = yearMonth.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val m = parts.getOrNull(1)?.toIntOrNull() ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
    val totalDays = daysInMonth(yearMonth)
    val firstCal = Calendar.getInstance().apply { set(y, m - 1, 1) }
    val firstDow0 = firstCal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
    val weekStart0 = ((settings.weekStart - 1) % 7 + 7) % 7
    val leadingEmpties = (firstDow0 - weekStart0 + 7) % 7
    val dayNames = if (settings.lang == "bn") DAYS_BN else DAYS_EN
    val today = todayIso()

    val byDay = transactions.filter { it.date.startsWith(yearMonth) }.groupBy { it.date }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            for (i in 0 until 7) {
                Text(
                    text = dayNames[(i + weekStart0) % 7],
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = p.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        val totalCells = leadingEmpties + totalDays
        val rows = (totalCells + 6) / 7
        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c
                    val dayNum = idx - leadingEmpties + 1
                    if (dayNum < 1 || dayNum > totalDays) {
                        Box(modifier = Modifier.weight(1f).height(48.dp))
                    } else {
                        val ds = String.format(java.util.Locale.US, "%s-%02d", yearMonth, dayNum)
                        val dayTxs = byDay[ds].orEmpty()
                        val exp = dayTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
                        val inc = dayTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
                        val isToday = ds == today
                        val shape = RoundedCornerShape(12.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(shape)
                                .background(if (isToday) p.accent.copy(alpha = 0.14f) else p.glass2)
                                .border(
                                    width = if (isToday) 1.5.dp else 1.dp,
                                    color = if (isToday) p.accent else p.hair,
                                    shape = shape
                                )
                                .clickable { onDayClick(ds) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = fmtNum(dayNum, settings),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isToday) p.accent else p.text,
                                maxLines = 1
                            )
                            if (exp > 0) {
                                Text(
                                    text = "−${fmtNum(exp.roundToInt(), settings)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = p.red,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
                                )
                            } else if (inc > 0) {
                                Text(
                                    text = "+${fmtNum(inc.roundToInt(), settings)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = p.green,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
