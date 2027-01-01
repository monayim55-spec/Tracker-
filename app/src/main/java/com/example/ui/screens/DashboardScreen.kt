package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountDef
import com.example.data.BuiltInData
import com.example.data.TxType
import com.example.data.addDaysIso
import com.example.data.daysInMonth
import com.example.data.monthKeyOf
import com.example.data.parseIso
import com.example.data.todayIso
import com.example.data.walletBalance
import com.example.data.weekRangeIso
import com.example.ui.components.BudgetProgressRow
import com.example.ui.components.ChartBarPoint
import com.example.ui.components.ChartLegendDots
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FinancialScoreRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GroupedBarChart
import com.example.ui.components.PillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpendingCalendarGrid
import com.example.ui.components.TransactionRow
import com.example.ui.i18n.DAYS_BN
import com.example.ui.i18n.DAYS_EN
import com.example.ui.i18n.computeFinancialScore
import com.example.ui.i18n.computeStreak
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.monthLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.AlertItem
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.SheetPrefill
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: KhorochUiState,
    alerts: List<AlertItem>,
    onOpenAdd: (SheetPrefill) -> Unit,
    onEditTx: (String) -> Unit,
    onToggleHideBalance: () -> Unit,
    onOpenAccount: (String) -> Unit,
    onOpenDate: (String) -> Unit,
    onSeeAllHistory: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSettings: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val today = todayIso()
    val yesterday = addDaysIso(today, -1)
    val ym = today.substring(0, 7)

    val monthTxs = state.transactions.filter { monthKeyOf(it.date) == ym }
    val mInc = monthTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val mExp = monthTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    val totalBal = state.allAccounts.sumOf { walletBalance(it.id, state.transactions, s.opening) }
    val allSave = state.transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount } -
        state.transactions.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }

    val tExpTxs = state.transactions.filter { it.date == today && it.type == TxType.EXPENSE }
    val tIncTxs = state.transactions.filter { it.date == today && it.type == TxType.INCOME }
    val tExp = tExpTxs.sumOf { it.amount }
    val tInc = tIncTxs.sumOf { it.amount }
    val yExp = state.transactions.filter { it.date == yesterday && it.type == TxType.EXPENSE }.sumOf { it.amount }
    val dayOfMonth = max(1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH))
    val avgDaily = mExp / dayOfMonth

    val (weekFrom, weekTo) = weekRangeIso(s.weekStart, 0)
    val weekExp = state.transactions.filter { it.date in weekFrom..weekTo && it.type == TxType.EXPENSE }.sumOf { it.amount }

    val (score, scoreLabel) = computeFinancialScore(state.transactions, s)
    val streak = computeStreak(state.transactions)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // HERO BALANCE CARD
        item {
            val heroShape = RoundedCornerShape(30.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(heroShape)
                    .background(Brush.linearGradient(listOf(p.accent, p.accent2)))
                    .padding(22.dp)
            ) {
                // Soft translucent circles inside hero
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 60.dp, y = (-70).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .align(Alignment.BottomStart)
                        .offset(x = (-45).dp, y = 55.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tr(lang, "মোট ব্যালেন্স", "Total Balance"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = monthLabel(ym, s),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        IconButton(
                            onClick = onToggleHideBalance,
                            modifier = Modifier
                                .testTag("hero_hide_balance_button")
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = if (s.hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = tr(lang, "ব্যালেন্স লুকান", "Toggle balance visibility"),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = fmtMoney(totalBal, s),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                            fontSize = 36.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("hero_balance_amount")
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${tr(lang, "এই মাসে", "This month")}: ${fmtMoney(mInc - mExp, s)}  ·  ${tr(lang, "মোট সঞ্চয়", "Total savings")}: ${fmtMoney(allSave, s)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f)
                    )

                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMiniStat(
                            label = tr(lang, "মাসিক আয়", "Monthly Income"),
                            value = fmtMoney(mInc, s),
                            dotColor = Color(0xFF4ADE80),
                            modifier = Modifier.weight(1f)
                        )
                        HeroMiniStat(
                            label = tr(lang, "মাসিক খরচ", "Monthly Expense"),
                            value = fmtMoney(mExp, s),
                            dotColor = Color(0xFFFDA4AF),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (s.budget > 0) {
                        Spacer(Modifier.height(12.dp))
                        val frac = (mExp / s.budget).coerceIn(0.0, 1.0).toFloat()
                        val over = mExp > s.budget
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    tr(lang, "মাসিক বাজেট", "Monthly Budget"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (over) "${fmtMoney(mExp - s.budget, s)} ${tr(lang, "বেশি", "over")}"
                                    else "${fmtMoney(s.budget - mExp, s)} ${tr(lang, "বাকি", "left")}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (over) Color(0xFFFFD60A) else Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }

        // QUICK ACTION BUTTONS (Add Expense, Add Income, Transfer)
        item {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = tr(lang, "খরচ যোগ", "Expense"),
                    icon = Icons.Rounded.ShoppingCart,
                    gradient = listOf(Color(0xFFF43F5E), Color(0xFFFB923C)),
                    testTag = "quick_add_expense_btn",
                    onClick = { onOpenAdd(SheetPrefill(type = TxType.EXPENSE)) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = tr(lang, "আয় যোগ", "Income"),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    gradient = listOf(Color(0xFF059669), Color(0xFF34D399)),
                    testTag = "quick_add_income_btn",
                    onClick = { onOpenAdd(SheetPrefill(type = TxType.INCOME)) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = tr(lang, "ট্রান্সফার", "Transfer"),
                    icon = Icons.Rounded.SwapHoriz,
                    gradient = listOf(p.accent, p.accent2),
                    testTag = "quick_add_transfer_btn",
                    onClick = { onOpenAdd(SheetPrefill(type = TxType.TRANSFER)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // TODAY / YESTERDAY / AVG DAILY STATS
        item {
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    title = tr(lang, "আজকের খরচ", "Today's Expense"),
                    value = fmtMoney(tExp, s),
                    sub = "${fmtNum(tExpTxs.size, s)} ${tr(lang, "টি হিসাব", "entries")}",
                    iconBg = listOf(Color(0xFFF43F5E), Color(0xFFFB923C)),
                    icon = Icons.Rounded.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = tr(lang, "আজকের আয়", "Today's Income"),
                    value = fmtMoney(tInc, s),
                    sub = "${fmtNum(tIncTxs.size, s)} ${tr(lang, "টি হিসাব", "entries")}",
                    iconBg = listOf(Color(0xFF0A9D58), Color(0xFF34D399)),
                    icon = Icons.Rounded.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val diff = tExp - yExp
                StatTile(
                    title = tr(lang, "গতকালের খরচ", "Yesterday"),
                    value = fmtMoney(yExp, s),
                    sub = if (yExp > 0) "${if (diff > 0) "▲" else "▼"} ${fmtMoney(abs(diff), s)}" else tr(lang, "গতকাল", "Yesterday"),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = tr(lang, "দৈনিক গড় খরচ", "Daily Average"),
                    value = fmtMoney(avgDaily, s),
                    sub = tr(lang, "এই মাসে", "This month"),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // QUICK ADD PRESET CHIPS
        if (s.dashQuick) {
            item {
                SectionHeader(title = tr(lang, "ঝটপট যোগ করুন", "Quick Add"))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BuiltInData.QUICK_PRESETS.forEach { preset ->
                        val title = if (lang == "bn") preset.bn else preset.en
                        PillChip(
                            label = "$title · ${fmtMoney(preset.amount, s)}",
                            selected = false,
                            onClick = {
                                onOpenAdd(
                                    SheetPrefill(
                                        type = TxType.EXPENSE,
                                        amount = preset.amount,
                                        category = preset.category,
                                        note = title
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        // LAST 7 DAYS CHART
        if (s.dashChart) {
            item {
                SectionHeader(
                    title = tr(lang, "শেষ ৭ দিন", "Last 7 Days"),
                    trailing = { ChartLegendDots(s) }
                )
                val dayNames = if (lang == "bn") DAYS_BN else DAYS_EN
                val pts = (6 downTo 0).map { offset ->
                    val d = addDaysIso(today, -offset)
                    val dayTxs = state.transactions.filter { it.date == d }
                    val dow = (Calendar.getInstance().apply { time = parseIso(d) }.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
                    ChartBarPoint(
                        label = if (offset == 0) tr(lang, "আজ", "Today") else dayNames[dow],
                        income = dayTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount },
                        expense = dayTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount },
                        dateFilter = d
                    )
                }
                GlassCard {
                    GroupedBarChart(
                        points = pts,
                        settings = s,
                        onPointClick = { pt -> pt.dateFilter?.let(onOpenDate) }
                    )
                }
            }
        }

        // ACCOUNTS / WALLETS
        if (s.dashAccounts) {
            item {
                SectionHeader(title = tr(lang, "অ্যাকাউন্ট ব্যালেন্স", "Account Balances"))
                val visibleAccounts = state.allAccounts.filter { acc ->
                    acc.id in setOf("cash", "bkash", "nagad", "bank") ||
                        state.transactions.any { it.account == acc.id || it.toAccount == acc.id } ||
                        walletBalance(acc.id, state.transactions, s.opening) != 0.0
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    visibleAccounts.forEach { acc ->
                        WalletMiniCard(
                            account = acc,
                            balance = walletBalance(acc.id, state.transactions, s.opening),
                            income = state.transactions.filter { it.account == acc.id && it.type == TxType.INCOME }.sumOf { it.amount },
                            expense = state.transactions.filter { it.account == acc.id && it.type == TxType.EXPENSE }.sumOf { it.amount },
                            settings = s,
                            onClick = { onOpenAccount(acc.id) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tr(
                        lang,
                        "নোটে “bkash” বা “nagad” লিখলেই সেই অ্যাকাউন্টে অটো হিসাব হবে। Rocket, Upay, Bank-ও চলবে।",
                        "Type “bkash”, “nagad”, “rocket”, “bank”, or “cash” in the note for automatic wallet detection."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // ALERTS
        val badAlerts = alerts.filter { it.isBad }
        if (badAlerts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(10.dp))
                badAlerts.forEach { alert ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(p.red.copy(alpha = 0.14f))
                            .border(1.dp, p.red.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(alert.title, style = MaterialTheme.typography.labelLarge, color = p.red, fontWeight = FontWeight.Bold)
                            Text(alert.body, style = MaterialTheme.typography.bodySmall, color = p.text)
                        }
                    }
                }
            }
        }

        // SMART BUDGET & SCORE
        item {
            SectionHeader(
                title = tr(lang, "আর্থিক সারাংশ", "Financial Summary"),
                actionLabel = tr(lang, "স্মার্ট টুলস", "Tools"),
                onAction = onOpenTools
            )
            GlassCard {
                Text(
                    text = tr(lang, "স্মার্ট বাজেট", "Smart Budget"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = p.text
                )
                val hasAnyBudget = s.dailyBudget > 0 || s.weeklyBudget > 0 || s.budget > 0 || s.monthlyGoal > 0 || s.catBudgets.values.any { it > 0 }
                if (!hasAnyBudget) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = tr(
                            lang,
                            "সেটিংস থেকে দৈনিক, সাপ্তাহিক, মাসিক বা খাতভিত্তিক বাজেট বসান — অগ্রগতি এখানে দেখা যাবে।",
                            "Set daily, weekly, monthly, or category budgets in Settings to track progress here."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = p.muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr(lang, "বাজেট সেট করুন →", "Set budget in Settings →"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.accent,
                        modifier = Modifier.clickable(onClick = onOpenSettings).padding(vertical = 4.dp)
                    )
                } else {
                    BudgetProgressRow(tr(lang, "আজকের বাজেট", "Daily Budget"), tExp, s.dailyBudget, s)
                    BudgetProgressRow(tr(lang, "সাপ্তাহিক বাজেট", "Weekly Budget"), weekExp, s.weeklyBudget, s)
                    BudgetProgressRow(tr(lang, "মাসিক বাজেট", "Monthly Budget"), mExp, s.budget, s)
                    s.catBudgets.forEach { (catId, lim) ->
                        if (lim > 0) {
                            val spent = monthTxs.filter { it.type == TxType.EXPENSE && it.category == catId }.sumOf { it.amount }
                            BudgetProgressRow(state.categoryOf(TxType.EXPENSE, catId).name(lang), spent, lim, s)
                        }
                    }
                    BudgetProgressRow(tr(lang, "মাসিক সঞ্চয়ের লক্ষ্য", "Monthly Savings Goal"), max(0.0, mInc - mExp), s.monthlyGoal, s, isGoal = true)
                }
            }
            Spacer(Modifier.height(12.dp))
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FinancialScoreRing(score = score, label = tr(lang, "স্কোর", "SCORE"), settings = s)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scoreLabel,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = p.text
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${tr(lang, "হিসাবের স্ট্রিক", "Tracking streak")}: ${fmtNum(streak, s)} ${tr(lang, "দিন", "days")}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = p.muted
                        )
                        val savingsRate = if (mInc > 0) "${fmtNum(((mInc - mExp) / mInc * 100).roundToInt(), s)}%" else "—"
                        Text(
                            text = "${tr(lang, "সঞ্চয়ের হার", "Savings rate")}: $savingsRate",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = p.muted
                        )
                    }
                }
            }
        }

        // INSIGHTS
        if (s.dashInsights) {
            item {
                SectionHeader(title = tr(lang, "মাসের ছবি", "Month at a Glance"))
                val topCat = monthTxs.filter { it.type == TxType.EXPENSE }
                    .groupBy { it.category }
                    .mapValues { e -> e.value.sumOf { it.amount } }
                    .maxByOrNull { it.value }
                val projected = avgDaily * daysInMonth(ym)
                val recordedDays = monthTxs.map { it.date }.toSet().size
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        title = tr(lang, "সবচেয়ে বড় খাত", "Top Category"),
                        value = topCat?.let { state.categoryOf(TxType.EXPENSE, it.key).name(lang) } ?: "—",
                        sub = topCat?.let { "${fmtMoney(it.value, s)} · ${fmtNum(((it.value / max(1.0, mExp)) * 100).roundToInt(), s)}%" } ?: "",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = tr(lang, "সম্ভাব্য মাসিক খরচ", "Projected Spend"),
                        value = fmtMoney(projected, s),
                        sub = "${fmtNum(recordedDays, s)} ${tr(lang, "দিন হিসাব রাখা", "days logged")}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // CALENDAR
        if (s.dashCalendar) {
            item {
                SectionHeader(title = tr(lang, "ফিন্যান্সিয়াল ক্যালেন্ডার", "Spending Calendar"))
                GlassCard {
                    SpendingCalendarGrid(
                        yearMonth = ym,
                        transactions = state.transactions,
                        settings = s,
                        onDayClick = onOpenDate
                    )
                }
            }
        }

        // RECENT TRANSACTIONS
        if (s.dashRecent) {
            item {
                SectionHeader(
                    title = tr(lang, "সাম্প্রতিক হিসাব", "Recent Entries"),
                    actionLabel = tr(lang, "সব দেখুন", "See all"),
                    onAction = onSeeAllHistory
                )
                val recent = state.transactions.take(6)
                GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    if (recent.isEmpty()) {
                        EmptyStateCard(
                            title = tr(lang, "এখনো কোনো হিসাব নেই", "No entries yet"),
                            subtitle = tr(
                                lang,
                                "প্রথম খরচ বা লাভ যোগ করুন — তারপর গ্রাফ, বাজেট আর মাসের রিপোর্ট নিজেই তৈরি হবে।",
                                "Add your first expense or income to unlock charts, budgets, and monthly reports."
                            ),
                            actionLabel = tr(lang, "প্রথম হিসাব যোগ করুন", "Add First Entry"),
                            onAction = { onOpenAdd(SheetPrefill(type = TxType.EXPENSE)) }
                        )
                    } else {
                        recent.forEachIndexed { idx, tx ->
                            TransactionRow(
                                tx = tx,
                                category = state.categoryOf(tx.type, tx.category),
                                account = state.accountOf(tx.account),
                                toAccount = tx.toAccount?.let { state.accountOf(it) },
                                settings = s,
                                onClick = { onEditTx(tx.id) }
                            )
                            if (idx < recent.lastIndex) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(p.hair))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: List<Color>,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(gradient))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatTile(
    title: String,
    value: String,
    sub: String = "",
    valueColor: Color? = null,
    iconBg: List<Color>? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (iconBg != null && icon != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(iconBg)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor ?: p.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (sub.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = p.faint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WalletMiniCard(
    account: AccountDef,
    balance: Double,
    income: Double,
    expense: Double,
    settings: com.example.data.AppSettings,
    onClick: () -> Unit
) {
    val p = KhorochTheme.palette
    val c = Color(account.colorHex)
    GlassCard(
        modifier = Modifier.width(154.dp),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(c, c.copy(alpha = 0.75f)))),
                contentAlignment = Alignment.Center
            ) {
                Text(account.short, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(
                text = account.name(settings.lang),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = fmtMoney(balance, settings),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = p.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "+${fmtMoney(income, settings)} · −${fmtMoney(expense, settings)}",
            style = MaterialTheme.typography.labelSmall,
            color = p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
