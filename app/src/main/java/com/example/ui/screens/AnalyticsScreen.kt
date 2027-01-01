package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChartKind
import com.example.data.ReportPeriod
import com.example.data.TxType
import com.example.data.addDaysIso
import com.example.data.monthKeyOf
import com.example.data.parseIso
import com.example.data.todayIso
import com.example.data.walletBalance
import com.example.ui.components.CategorySlice
import com.example.ui.components.ChartBarPoint
import com.example.ui.components.ChartLegendDots
import com.example.ui.components.DonutPieChart
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.GroupedBarChart
import com.example.ui.components.LineAreaChart
import com.example.ui.components.PillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpendingCalendarGrid
import com.example.ui.components.TransactionRow
import com.example.ui.i18n.DAYS_BN
import com.example.ui.i18n.DAYS_EN
import com.example.ui.i18n.MONTHS_BN
import com.example.ui.i18n.MONTHS_EN
import com.example.ui.i18n.computeFinancialScore
import com.example.ui.i18n.computeStreak
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.KhorochViewModel
import com.example.ui.viewmodel.reportRangeFor
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    state: KhorochUiState,
    vm: KhorochViewModel,
    onEditTx: (String) -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onShareReport: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val context = LocalContext.current

    val (from, to, rangeLabel) = reportRangeFor(state)
    val periodTxs = remember(state.transactions, from, to) {
        state.transactions.filter { it.date in from..to }
    }
    val inc = periodTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val exp = periodTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }

    val chartPoints = remember(periodTxs, from, to, state.reportPeriod, lang) {
        when (state.reportPeriod) {
            ReportPeriod.TODAY, ReportPeriod.YESTERDAY -> {
                val slices = periodTxs.filter { it.type == TxType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { e -> e.value.sumOf { it.amount } }
                    .entries.sortedByDescending { it.value }
                    .take(6)
                slices.map { (catId, amt) ->
                    val name = state.categoryOf(TxType.EXPENSE, catId).name(lang).split(" ").first()
                    ChartBarPoint(label = name, income = 0.0, expense = amt, catFilter = catId)
                }
            }
            else -> {
                val days = (TimeUnit.MILLISECONDS.toDays(parseIso(to).time - parseIso(from).time).toInt() + 1).coerceAtLeast(1)
                val dayNames = if (lang == "bn") DAYS_BN else DAYS_EN
                if (days <= 14) {
                    (0 until days).map { offset ->
                        val d = addDaysIso(from, offset)
                        val dayTxs = periodTxs.filter { it.date == d }
                        val cal = Calendar.getInstance().apply { time = parseIso(d) }
                        val lbl = if (days <= 7) dayNames[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
                        else fmtNum(cal.get(Calendar.DAY_OF_MONTH), s)
                        ChartBarPoint(
                            label = lbl,
                            income = dayTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount },
                            expense = dayTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount },
                            dateFilter = d
                        )
                    }
                } else if (days <= 45) {
                    // group by weeks
                    val buckets = (0..4).map { w ->
                        val wTxs = periodTxs.filter { tx ->
                            val idx = TimeUnit.MILLISECONDS.toDays(parseIso(tx.date).time - parseIso(from).time).toInt()
                            idx in (w * 7) until ((w + 1) * 7)
                        }
                        ChartBarPoint(
                            label = "${tr(lang, "স", "W")}${fmtNum(w + 1, s)}",
                            income = wTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount },
                            expense = wTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
                        )
                    }
                    buckets
                } else {
                    val mNames = if (lang == "bn") MONTHS_BN else MONTHS_EN
                    val grouped = periodTxs.groupBy { monthKeyOf(it.date) }
                    val keys = grouped.keys.sorted().ifEmpty { listOf(from.substring(0, 7)) }
                    keys.map { ym ->
                        val mIdx = ((ym.split("-").getOrNull(1)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
                        val mList = grouped[ym].orEmpty()
                        ChartBarPoint(
                            label = if (lang == "bn") mNames[mIdx].take(4) else mNames[mIdx].take(3),
                            income = mList.filter { it.type == TxType.INCOME }.sumOf { it.amount },
                            expense = mList.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
                        )
                    }
                }
            }
        }
    }

    val slices = remember(periodTxs, state.customCategories) {
        periodTxs.filter { it.type == TxType.EXPENSE }
            .groupBy { it.category }
            .mapValues { e -> e.value.sumOf { it.amount } }
            .entries.sortedByDescending { it.value }
            .map { (catId, amt) -> CategorySlice(state.categoryOf(TxType.EXPENSE, catId), amt) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // PERIOD SELECTOR
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ReportPeriod.TODAY to tr(lang, "আজ", "Today"),
                    ReportPeriod.YESTERDAY to tr(lang, "গতকাল", "Yesterday"),
                    ReportPeriod.LAST_7 to tr(lang, "শেষ ৭ দিন", "Last 7 Days"),
                    ReportPeriod.THIS_WEEK to tr(lang, "এই সপ্তাহ", "This Week"),
                    ReportPeriod.THIS_MONTH to tr(lang, "এই মাস", "This Month"),
                    ReportPeriod.LAST_MONTH to tr(lang, "গত মাস", "Last Month"),
                    ReportPeriod.LAST_3 to tr(lang, "৩ মাস", "3 Months"),
                    ReportPeriod.THIS_YEAR to tr(lang, "এই বছর", "This Year"),
                    ReportPeriod.CUSTOM to tr(lang, "কাস্টম তারিখ", "Custom Range")
                ).forEach { (period, label) ->
                    PillChip(
                        label = label,
                        selected = state.reportPeriod == period,
                        onClick = { vm.setReportPeriod(period) }
                    )
                }
            }
        }

        // CUSTOM DATE RANGE PICKER
        if (state.reportPeriod == ReportPeriod.CUSTOM) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            val cal = Calendar.getInstance().apply { time = parseIso(state.customReportFrom) }
                            DatePickerDialog(context, { _, y, m, d ->
                                val iso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                vm.setCustomReportRange(iso, state.customReportTo)
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            Column {
                                Text(tr(lang, "শুরু", "From"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                                Text(state.customReportFrom, style = MaterialTheme.typography.labelLarge, color = p.text)
                            }
                        }
                    }
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            val cal = Calendar.getInstance().apply { time = parseIso(state.customReportTo) }
                            DatePickerDialog(context, { _, y, m, d ->
                                val iso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                vm.setCustomReportRange(state.customReportFrom, iso)
                            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            Column {
                                Text(tr(lang, "শেষ", "To"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                                Text(state.customReportTo, style = MaterialTheme.typography.labelLarge, color = p.text)
                            }
                        }
                    }
                }
            }
        }

        // PERIOD STATS
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = tr(lang, "মোট আয়", "Total Income"),
                    value = "+${fmtMoney(inc, s)}",
                    valueColor = p.green,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = tr(lang, "মোট খরচ", "Total Expense"),
                    value = "−${fmtMoney(exp, s)}",
                    valueColor = p.red,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = tr(lang, "ব্যালেন্স", "Balance"),
                    value = fmtMoney(inc - exp, s),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = tr(lang, "হিসাব সংখ্যা", "Entries"),
                    value = fmtNum(periodTxs.size, s),
                    sub = rangeLabel,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // CHART TYPE SWITCHER & MAIN CHART
        item {
            SectionHeader(
                title = "$rangeLabel · ${tr(lang, "আয় বনাম খরচ", "Analytics")}",
                trailing = { ChartLegendDots(s) }
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ChartKind.BAR to tr(lang, "বার", "Bar"),
                    ChartKind.LINE to tr(lang, "লাইন", "Line"),
                    ChartKind.AREA to tr(lang, "এরিয়া", "Area"),
                    ChartKind.DONUT to tr(lang, "ডোনাট", "Donut"),
                    ChartKind.PIE to tr(lang, "পাই", "Pie")
                ).forEach { (kind, lbl) ->
                    PillChip(
                        label = lbl,
                        selected = state.chartKind == kind,
                        onClick = { vm.setChartKind(kind) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            GlassCard {
                when (state.chartKind) {
                    ChartKind.BAR -> GroupedBarChart(
                        points = chartPoints,
                        settings = s,
                        onPointClick = { pt ->
                            when {
                                pt.catFilter != null -> vm.openHistoryForCategory(pt.catFilter)
                                pt.dateFilter != null -> vm.openHistoryForDate(pt.dateFilter)
                            }
                        }
                    )
                    ChartKind.LINE -> LineAreaChart(
                        points = chartPoints,
                        filledArea = false,
                        settings = s,
                        onPointClick = { pt -> pt.dateFilter?.let { vm.openHistoryForDate(it) } }
                    )
                    ChartKind.AREA -> LineAreaChart(
                        points = chartPoints,
                        filledArea = true,
                        settings = s,
                        onPointClick = { pt -> pt.dateFilter?.let { vm.openHistoryForDate(it) } }
                    )
                    ChartKind.DONUT -> DonutPieChart(
                        slices = slices,
                        settings = s,
                        isDonut = true,
                        onSliceClick = { cat -> vm.openHistoryForCategory(cat.id) }
                    )
                    ChartKind.PIE -> DonutPieChart(
                        slices = slices,
                        settings = s,
                        isDonut = false,
                        onSliceClick = { cat -> vm.openHistoryForCategory(cat.id) }
                    )
                }
            }
        }

        // CATEGORY BREAKDOWN
        item {
            SectionHeader(title = tr(lang, "খাত অনুযায়ী খরচ", "Expense by Category"))
            GlassCard {
                DonutPieChart(
                    slices = slices,
                    settings = s,
                    isDonut = true,
                    onSliceClick = { cat -> vm.openHistoryForCategory(cat.id) }
                )
            }
        }

        // BY ACCOUNT
        item {
            SectionHeader(title = tr(lang, "অ্যাকাউন্ট অনুযায়ী", "By Wallet"))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.allAccounts.forEach { acc ->
                    val accTxs = periodTxs.filter { it.account == acc.id || it.toAccount == acc.id }
                    WalletMiniCard(
                        account = acc,
                        balance = walletBalance(acc.id, state.transactions, s.opening),
                        income = accTxs.filter { it.account == acc.id && it.type == TxType.INCOME }.sumOf { it.amount },
                        expense = accTxs.filter { it.account == acc.id && it.type == TxType.EXPENSE }.sumOf { it.amount },
                        settings = s,
                        onClick = { vm.openHistoryForAccount(acc.id) }
                    )
                }
            }
        }

        // TOP EXPENSES
        item {
            SectionHeader(title = tr(lang, "সবচেয়ে বড় খরচ", "Biggest Expenses"))
            val top = periodTxs.filter { it.type == TxType.EXPENSE }.sortedByDescending { it.amount }.take(5)
            GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                if (top.isEmpty()) {
                    Text(
                        tr(lang, "এখনো কোনো খরচ নেই", "No expenses in this period"),
                        color = p.muted,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    top.forEachIndexed { idx, tx ->
                        TransactionRow(
                            tx = tx,
                            category = state.categoryOf(tx.type, tx.category),
                            account = state.accountOf(tx.account),
                            toAccount = null,
                            settings = s,
                            onClick = { onEditTx(tx.id) }
                        )
                        if (idx < top.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(p.hair))
                        }
                    }
                }
            }
        }

        // INSIGHTS
        item {
            SectionHeader(title = tr(lang, "স্পেন্ডিং ইনসাইট", "Spending Insights"))
            val (score, scLabel) = computeFinancialScore(state.transactions, s)
            val daysCount = max(1, (TimeUnit.MILLISECONDS.toDays(parseIso(to).time - parseIso(from).time).toInt() + 1))
            val savingsRate = if (inc > 0) "${fmtNum(((inc - exp) / inc * 100).roundToInt(), s)}%" else "—"
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(tr(lang, "ফিন্যান্সিয়াল স্কোর", "Financial Score"), "${fmtNum(score, s)}/100", scLabel, modifier = Modifier.weight(1f))
                StatTile(tr(lang, "হিসাবের স্ট্রিক", "Streak"), "${fmtNum(computeStreak(state.transactions), s)} ${tr(lang, "দিন", "days")}", tr(lang, "টানা হিসাব রাখা", "Consecutive"), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(tr(lang, "দৈনিক গড় খরচ", "Daily Avg"), fmtMoney(exp / daysCount, s), rangeLabel, modifier = Modifier.weight(1f))
                StatTile(tr(lang, "সঞ্চয়ের হার", "Savings Rate"), savingsRate, tr(lang, "আয়ের তুলনায়", "of income"), modifier = Modifier.weight(1f))
            }
        }

        // CALENDAR
        item {
            SectionHeader(title = tr(lang, "ফিন্যান্সিয়াল ক্যালেন্ডার", "Monthly Calendar"))
            GlassCard {
                SpendingCalendarGrid(
                    yearMonth = state.reportMonth,
                    transactions = state.transactions,
                    settings = s,
                    onDayClick = { vm.openHistoryForDate(it) }
                )
            }
        }

        // EXPORT & REPORTS
        item {
            SectionHeader(title = tr(lang, "রিপোর্ট এক্সপোর্ট", "Export Reports"))
            GlassCard {
                Text(
                    text = tr(
                        lang,
                        "চার্টসহ A4 PDF, CSV অথবা সারাংশ শেয়ার করুন।",
                        "Export a formatted A4 PDF with category chart, CSV spreadsheet, or share a text summary."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted
                )
                Spacer(Modifier.height(14.dp))
                GradientPrimaryButton(
                    text = tr(lang, "চার্টসহ PDF ডাউনলোড", "Download PDF Report"),
                    icon = Icons.Rounded.PictureAsPdf,
                    testTag = "export_pdf_button",
                    onClick = onExportPdf,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(
                        modifier = Modifier.weight(1f).testTag("export_csv_button"),
                        radiusDp = 999,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
                        onClick = onExportCsv
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.padding(3.dp))
                            Text("CSV", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.text)
                        }
                    }
                    GlassCard(
                        modifier = Modifier.weight(1f).testTag("share_report_button"),
                        radiusDp = 999,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
                        onClick = onShareReport
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.padding(3.dp))
                            Text(tr(lang, "শেয়ার", "Share"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.text)
                        }
                    }
                }
            }
        }
    }
}
