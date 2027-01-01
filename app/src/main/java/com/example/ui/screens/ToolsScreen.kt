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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SmartItem
import com.example.data.TxType
import com.example.data.monthKeyOf
import com.example.data.newUid
import com.example.data.todayIso
import com.example.data.walletBalance
import com.example.ui.components.BudgetProgressRow
import com.example.ui.components.FinancialScoreRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillChip
import com.example.ui.components.SegmentedPillRow
import com.example.ui.components.SpendingCalendarGrid
import com.example.ui.i18n.amountInWords
import com.example.ui.i18n.computeFinancialScore
import com.example.ui.i18n.computeStreak
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.toBnDigits
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.KhorochViewModel
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt

private data class ToolDef(
    val id: String,
    val bn: String,
    val en: String,
    val color: Long,
    val icon: ImageVector
)

private val ALL_TOOLS = listOf(
    ToolDef("calc", "ক্যালকুলেটর", "Calculator", 0xFF0A84FF, Icons.Rounded.Calculate),
    ToolDef("split", "বিল ভাগ", "Split Bill", 0xFFBF5AF2, Icons.Rounded.Group),
    ToolDef("emi", "কিস্তি / EMI", "EMI", 0xFF0A9D58, Icons.AutoMirrored.Rounded.TrendingUp),
    ToolDef("zakat", "যাকাত", "Zakat", 0xFF0D9488, Icons.Rounded.NightlightRound),
    ToolDef("goal", "সঞ্চয় প্ল্যান", "Savings Plan", 0xFFF97316, Icons.Rounded.TrackChanges),
    ToolDef("discount", "ছাড়", "Discount", 0xFFFF375F, Icons.Rounded.LocalOffer),
    ToolDef("words", "কথায় টাকা", "In Words", 0xFF5E5CE6, Icons.Rounded.ShortText),
    ToolDef("percent", "শতাংশ", "Percent", 0xFFD97706, Icons.Rounded.Percent),
    ToolDef("recurring", "পুনরাবৃত্তি", "Recurring", 0xFF0A84FF, Icons.Rounded.Repeat),
    ToolDef("subscription", "সাবস্ক্রিপশন", "Subscriptions", 0xFFBF5AF2, Icons.Rounded.PlayCircle),
    ToolDef("debt", "ধার / পাওনা", "Debt & Loan", 0xFFF97316, Icons.Rounded.Group),
    ToolDef("savings", "সঞ্চয় ট্র্যাকার", "Savings Goals", 0xFF0A9D58, Icons.Rounded.TrackChanges),
    ToolDef("calendar", "ক্যালেন্ডার", "Calendar", 0xFF14B8A6, Icons.Rounded.CalendarMonth),
    ToolDef("score", "স্কোর ও ইনসাইট", "Score", 0xFFEAB308, Icons.Rounded.AutoAwesome)
)

@Composable
fun ToolsScreen(
    state: KhorochUiState,
    vm: KhorochViewModel,
    bottomPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ALL_TOOLS.forEach { tool ->
                    val selected = state.activeTool == tool.id
                    Column(
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) Color(tool.color).copy(alpha = 0.2f) else p.glass)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(tool.color) else p.border,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { vm.setActiveTool(tool.id) }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Color(tool.color), Color(tool.color).copy(alpha = 0.72f)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (lang == "bn") tool.bn else tool.en,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = p.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            when (state.activeTool) {
                "calc" -> CalculatorToolCard(s)
                "split" -> SimpleTwoInputTool(
                    title = tr(lang, "বিল ভাগ করুন", "Split Bill"),
                    label1 = tr(lang, "মোট বিল", "Total Bill"),
                    label2 = tr(lang, "কতজন", "People"),
                    hint2 = "2",
                    buttonText = tr(lang, "হিসাব করুন", "Calculate")
                ) { total, people ->
                    val n = people.coerceAtLeast(1.0)
                    listOf(tr(lang, "প্রতিজন দেবেন", "Each person pays") to fmtMoney(total / n, s))
                }
                "emi" -> EmiToolCard(s)
                "zakat" -> SimpleOneInputTool(
                    title = tr(lang, "যাকাত ক্যালকুলেটর (২.৫%)", "Zakat Calculator (2.5%)"),
                    label = tr(lang, "যাকাতযোগ্য সম্পদ", "Zakatable Wealth"),
                    buttonText = tr(lang, "হিসাব করুন", "Calculate")
                ) { wealth ->
                    tr(lang, "প্রদেয় যাকাত (২.৫%)", "Zakat (2.5%)") to fmtMoney(wealth * 0.025, s)
                }
                "goal" -> SimpleTwoInputTool(
                    title = tr(lang, "সঞ্চয় পরিকল্পনা", "Savings Plan"),
                    label1 = tr(lang, "লক্ষ্য", "Goal Amount"),
                    label2 = tr(lang, "মাসে জমাবেন", "Save per Month"),
                    hint2 = "5000",
                    buttonText = tr(lang, "হিসাব করুন", "Calculate")
                ) { goal, monthly ->
                    val m = if (monthly > 0) ceil(goal / monthly).toInt() else 0
                    listOf(tr(lang, "লক্ষ্যে পৌঁছাতে লাগবে", "Time to goal") to "${fmtNum(m, s)} ${tr(lang, "মাস", "months")}")
                }
                "discount" -> SimpleTwoInputTool(
                    title = tr(lang, "ছাড় / ডিসকাউন্ট", "Discount Calculator"),
                    label1 = tr(lang, "আসল দাম", "Original Price"),
                    label2 = tr(lang, "ছাড় %", "Discount %"),
                    hint2 = "15",
                    buttonText = tr(lang, "হিসাব করুন", "Calculate")
                ) { price, off ->
                    val save = price * off / 100.0
                    listOf(
                        tr(lang, "ছাড়ের পর দাম", "Final Price") to fmtMoney(price - save, s),
                        tr(lang, "আপনার সাশ্রয়", "You Save") to fmtMoney(save, s)
                    )
                }
                "percent" -> SimpleTwoInputTool(
                    title = tr(lang, "শতাংশ হিসাব", "Percentage Calculator"),
                    label1 = tr(lang, "পরিমাণ", "Amount"),
                    label2 = tr(lang, "শতাংশ %", "Percent %"),
                    hint2 = "10",
                    buttonText = tr(lang, "হিসাব করুন", "Calculate")
                ) { amt, pct ->
                    listOf(tr(lang, "ফলাফল", "Result") to fmtMoney(amt * pct / 100.0, s))
                }
                "words" -> SimpleOneInputTool(
                    title = tr(lang, "টাকা কথায় লিখুন", "Amount in Words"),
                    label = tr(lang, "টাকার পরিমাণ", "Amount"),
                    buttonText = tr(lang, "কথায় রূপান্তর", "Convert")
                ) { amt ->
                    tr(lang, "ফলাফল", "In Words") to amountInWords(amt.toLong(), lang)
                }
                "recurring", "subscription", "debt", "savings" -> SmartManagerCard(
                    kind = state.activeTool,
                    state = state,
                    vm = vm
                )
                "calendar" -> GlassCard {
                    Text(
                        tr(lang, "ফিন্যান্সিয়াল ক্যালেন্ডার", "Spending Calendar"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.text
                    )
                    Spacer(Modifier.height(10.dp))
                    SpendingCalendarGrid(
                        yearMonth = todayIso().substring(0, 7),
                        transactions = state.transactions,
                        settings = s,
                        onDayClick = { vm.openHistoryForDate(it) }
                    )
                }
                "score" -> {
                    val (sc, lbl) = computeFinancialScore(state.transactions, s)
                    val ym = todayIso().substring(0, 7)
                    val mTxs = state.transactions.filter { monthKeyOf(it.date) == ym }
                    val inc = mTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
                    val exp = mTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
                    val totalBal = state.allAccounts.sumOf { walletBalance(it.id, state.transactions, s.opening) }
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            FinancialScoreRing(sc, tr(lang, "স্কোর", "SCORE"), s, sizeDp = 104.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(lbl, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = p.text)
                                Text("${tr(lang, "স্ট্রিক", "Streak")}: ${fmtNum(computeStreak(state.transactions), s)} ${tr(lang, "দিন", "days")}", color = p.muted)
                                Text("${tr(lang, "সঞ্চয়ের হার", "Savings rate")}: ${if (inc > 0) "${fmtNum(((inc - exp) / inc * 100).roundToInt(), s)}%" else "—"}", color = p.muted)
                                Text("${tr(lang, "মোট ব্যালেন্স", "Total balance")}: ${fmtMoney(totalBal, s)}", color = p.text, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorToolCard(settings: com.example.data.AppSettings) {
    val p = KhorochTheme.palette
    var expr by remember { mutableStateOf("") }
    val keys = listOf(
        listOf("C", "⌫", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    GlassCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(p.glass2)
                .border(1.dp, p.hair, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = if (expr.isEmpty()) toBnDigits("0", settings.bnDigits) else toBnDigits(expr, settings.bnDigits),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = p.text,
                maxLines = 2,
                textAlign = TextAlign.End
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            keys.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { key ->
                        val isEq = key == "="
                        val isOp = key in setOf("÷", "×", "−", "+", "%")
                        Box(
                            modifier = Modifier
                                .weight(if (key == "0") 2f else 1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isEq) Brush.linearGradient(listOf(p.accent, p.accent2))
                                    else Brush.linearGradient(listOf(p.glass2, p.glass2))
                                )
                                .border(1.dp, if (isEq) Color.Transparent else p.hair, RoundedCornerShape(16.dp))
                                .clickable {
                                    when (key) {
                                        "C" -> expr = ""
                                        "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                                        "=" -> {
                                            val result = safeEvalExpression(expr)
                                            expr = if (result == null) "" else if (result % 1.0 == 0.0) result.toLong().toString()
                                            else ((result * 1e6).roundToInt() / 1e6).toString()
                                        }
                                        else -> expr += key
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isEq -> Color.White
                                    isOp -> p.accent
                                    else -> p.text
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun safeEvalExpression(raw: String): Double? {
    val src = raw.replace("×", "*").replace("÷", "/").replace("−", "-").replace("%", "/100").replace(" ", "")
    if (src.isEmpty() || !src.matches(Regex("^[0-9+\\-*/.()]+$"))) return null
    var idx = 0
    fun peek(): Char? = if (idx < src.length) src[idx] else null
    fun parseFactor(): Double {
        return when (peek()) {
            '-' -> { idx++; -parseFactor() }
            '+' -> { idx++; parseFactor() }
            else -> {
                val start = idx
                while (idx < src.length && (src[idx].isDigit() || src[idx] == '.')) idx++
                src.substring(start, idx).toDoubleOrNull() ?: Double.NaN
            }
        }
    }
    fun parseTerm(): Double {
        var v = parseFactor()
        while (peek() == '*' || peek() == '/') {
            val op = src[idx++]
            val r = parseFactor()
            v = if (op == '*') v * r else if (r == 0.0) Double.NaN else v / r
        }
        return v
    }
    fun parseExpr(): Double {
        var v = parseTerm()
        while (peek() == '+' || peek() == '-') {
            val op = src[idx++]
            val r = parseTerm()
            v = if (op == '+') v + r else v - r
        }
        return v
    }
    return try {
        val v = parseExpr()
        if (v.isFinite()) v else null
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ToolResultBox(items: List<Pair<String, String>>) {
    val p = KhorochTheme.palette
    Spacer(Modifier.height(14.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(p.accent.copy(alpha = 0.1f))
            .border(1.dp, p.accent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (k, v) ->
            Column {
                Text(k, style = MaterialTheme.typography.labelSmall, color = p.muted)
                Text(v, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = p.accent)
            }
        }
    }
}

@Composable
private fun SimpleOneInputTool(
    title: String,
    label: String,
    buttonText: String,
    compute: (Double) -> Pair<String, String>
) {
    val p = KhorochTheme.palette
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<Pair<String, String>?>(null) }
    GlassCard {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = p.text)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        GradientPrimaryButton(
            text = buttonText,
            onClick = { result = compute(input.toDoubleOrNull() ?: 0.0) },
            modifier = Modifier.fillMaxWidth()
        )
        result?.let { ToolResultBox(listOf(it)) }
    }
}

@Composable
private fun SimpleTwoInputTool(
    title: String,
    label1: String,
    label2: String,
    hint2: String,
    buttonText: String,
    compute: (Double, Double) -> List<Pair<String, String>>
) {
    val p = KhorochTheme.palette
    var v1 by remember { mutableStateOf("") }
    var v2 by remember { mutableStateOf(hint2) }
    var results by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    GlassCard {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = p.text)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = v1,
                onValueChange = { v1 = it },
                label = { Text(label1) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = v2,
                onValueChange = { v2 = it },
                label = { Text(label2) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        GradientPrimaryButton(
            text = buttonText,
            onClick = { results = compute(v1.toDoubleOrNull() ?: 0.0, v2.toDoubleOrNull() ?: 0.0) },
            modifier = Modifier.fillMaxWidth()
        )
        results?.let { ToolResultBox(it) }
    }
}

@Composable
private fun EmiToolCard(settings: com.example.data.AppSettings) {
    val p = KhorochTheme.palette
    val lang = settings.lang
    var principal by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var months by remember { mutableStateOf("12") }
    var results by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    GlassCard {
        Text(tr(lang, "কিস্তি / EMI ক্যালকুলেটর", "EMI Calculator"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = p.text)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = principal,
            onValueChange = { principal = it },
            label = { Text(tr(lang, "ঋণের পরিমাণ", "Loan Amount")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = rate,
                onValueChange = { rate = it },
                label = { Text(tr(lang, "বার্ষিক সুদ %", "Interest %/yr")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = months,
                onValueChange = { months = it },
                label = { Text(tr(lang, "মাস", "Months")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        GradientPrimaryButton(
            text = tr(lang, "হিসাব করুন", "Calculate"),
            onClick = {
                val pAmt = principal.toDoubleOrNull() ?: 0.0
                val r = (rate.toDoubleOrNull() ?: 0.0) / 1200.0
                val n = (months.toDoubleOrNull() ?: 12.0).coerceAtLeast(1.0)
                val emi = if (r > 0) pAmt * r * (1.0 + r).pow(n) / ((1.0 + r).pow(n) - 1.0) else pAmt / n
                results = listOf(
                    tr(lang, "মাসিক কিস্তি", "Monthly EMI") to fmtMoney(emi, settings),
                    tr(lang, "মোট পরিশোধ", "Total Payable") to fmtMoney(emi * n, settings)
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
        results?.let { ToolResultBox(it) }
    }
}

@Composable
private fun SmartManagerCard(
    kind: String,
    state: KhorochUiState,
    vm: KhorochViewModel
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val items = state.smartItems.filter { it.kind == kind }

    var name by remember(kind) { mutableStateOf("") }
    var amount by remember(kind) { mutableStateOf("") }
    var savedInit by remember(kind) { mutableStateOf("") }
    var typeOrDir by remember(kind) { mutableStateOf(if (kind == "debt") "borrowed" else "expense") }
    var freq by remember(kind) { mutableStateOf("monthly") }
    var depositItem by remember { mutableStateOf<SmartItem?>(null) }
    var depositAmt by remember { mutableStateOf("") }

    val title = when (kind) {
        "recurring" -> tr(lang, "পুনরাবৃত্তি হিসাব", "Recurring Entries")
        "subscription" -> tr(lang, "সাবস্ক্রিপশন ট্র্যাকার", "Subscriptions")
        "debt" -> tr(lang, "ধার / পাওনা ট্র্যাকার", "Debt & Lending")
        else -> tr(lang, "সঞ্চয় লক্ষ্য ট্র্যাকার", "Savings Goal Tracker")
    }

    GlassCard {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = p.text)
        Spacer(Modifier.height(10.dp))

        if (kind == "debt") {
            val borrowed = items.filter { it.direction == "borrowed" && !it.settled }.sumOf { it.amount }
            val lent = items.filter { it.direction == "lent" && !it.settled }.sumOf { it.amount }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(tr(lang, "ধার নিয়েছি", "Borrowed"), fmtMoney(borrowed, s), valueColor = p.red, modifier = Modifier.weight(1f))
                StatTile(tr(lang, "ধার দিয়েছি", "Lent"), fmtMoney(lent, s), valueColor = p.green, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(if (kind == "debt") tr(lang, "কার নাম", "Person") else tr(lang, "নাম", "Name")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text(tr(lang, "পরিমাণ", "Amount")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            if (kind == "savings") {
                OutlinedTextField(
                    value = savedInit,
                    onValueChange = { savedInit = it },
                    label = { Text(tr(lang, "জমা আছে", "Already Saved")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (kind == "recurring" || kind == "subscription") {
            Spacer(Modifier.height(8.dp))
            SegmentedPillRow(
                items = listOf("expense" to tr(lang, "খরচ", "Expense"), "income" to tr(lang, "আয়", "Income")),
                selectedKey = typeOrDir,
                onSelect = { typeOrDir = it }
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "daily" to tr(lang, "দৈনিক", "Daily"),
                    "weekly" to tr(lang, "সাপ্তাহিক", "Weekly"),
                    "monthly" to tr(lang, "মাসিক", "Monthly"),
                    "yearly" to tr(lang, "বার্ষিক", "Yearly")
                ).forEach { (k, l) ->
                    PillChip(label = l, selected = freq == k, onClick = { freq = k })
                }
            }
        } else if (kind == "debt") {
            Spacer(Modifier.height(8.dp))
            SegmentedPillRow(
                items = listOf("borrowed" to tr(lang, "ধার নিয়েছি", "Borrowed"), "lent" to tr(lang, "ধার দিয়েছি", "Lent")),
                selectedKey = typeOrDir,
                onSelect = { typeOrDir = it }
            )
        }
        Spacer(Modifier.height(12.dp))
        GradientPrimaryButton(
            text = "+ ${tr(lang, "যোগ করুন", "Add")}",
            onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (name.isBlank() || amt <= 0.0) {
                    vm.emitToast(tr(lang, "নাম ও পরিমাণ দিন", "Enter name and amount"))
                    return@GradientPrimaryButton
                }
                vm.saveSmartItem(
                    SmartItem(
                        id = newUid(),
                        kind = kind,
                        name = name.trim(),
                        amount = amt,
                        type = if (kind == "debt") "expense" else typeOrDir,
                        direction = if (kind == "debt") typeOrDir else "borrowed",
                        frequency = freq,
                        nextDate = todayIso(),
                        account = s.defaultWallet,
                        category = if (typeOrDir == "income") "otherin" else if (kind == "subscription") "fun" else "other",
                        saved = savedInit.toDoubleOrNull() ?: 0.0
                    )
                )
                name = ""
                amount = ""
                savedInit = ""
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        if (items.isEmpty()) {
            Text(
                tr(lang, "এখনো কিছু যোগ করা হয়নি", "Nothing added yet"),
                style = MaterialTheme.typography.bodySmall,
                color = p.muted,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        } else {
            items.forEachIndexed { idx, item ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                            val meta = when (kind) {
                                "debt" -> (if (item.direction == "borrowed") tr(lang, "ধার নিয়েছি", "Borrowed") else tr(lang, "ধার দিয়েছি", "Lent")) +
                                    if (item.settled) " · ✓ ${tr(lang, "শোধ", "Settled")}" else ""
                                "savings" -> "${fmtMoney(item.saved, s)} / ${fmtMoney(item.amount, s)}"
                                else -> "${item.frequency} · ${formatDateLabel(item.nextDate, s)}"
                            }
                            Text(meta, style = MaterialTheme.typography.labelSmall, color = p.muted)
                        }
                        Text(
                            fmtMoney(item.amount, s),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = p.text
                        )
                        IconButton(onClick = { vm.deleteSmartItem(item.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = tr(lang, "মুছুন", "Delete"), tint = p.red, modifier = Modifier.size(20.dp))
                        }
                    }
                    if (kind == "savings") {
                        BudgetProgressRow("", item.saved, item.amount, s, isGoal = true)
                        Spacer(Modifier.height(4.dp))
                        PillChip(
                            label = "+ ${tr(lang, "জমা যোগ করুন", "Add Deposit")}",
                            selected = false,
                            onClick = { depositItem = item; depositAmt = "" }
                        )
                    } else if (kind == "debt" && !item.settled) {
                        PillChip(
                            label = tr(lang, "শোধ হিসেবে চিহ্নিত করুন", "Mark Settled"),
                            selected = false,
                            onClick = { vm.saveSmartItem(item.copy(settled = true)) }
                        )
                    } else if (kind == "recurring" || kind == "subscription") {
                        PillChip(
                            label = tr(lang, "এখন যোগ করুন", "Add Now"),
                            selected = false,
                            onClick = { vm.applySmartItemNow(item) }
                        )
                    }
                }
                if (idx < items.lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(p.hair))
                }
            }
        }
    }

    depositItem?.let { target ->
        AlertDialog(
            onDismissRequest = { depositItem = null },
            title = { Text(tr(lang, "সঞ্চয়ে জমা", "Add to Savings")) },
            text = {
                OutlinedTextField(
                    value = depositAmt,
                    onValueChange = { depositAmt = it },
                    label = { Text(target.name) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = depositAmt.toDoubleOrNull() ?: 0.0
                    if (v > 0) vm.saveSmartItem(target.copy(saved = target.saved + v))
                    depositItem = null
                }) { Text(tr(lang, "সেভ করুন", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { depositItem = null }) { Text(tr(lang, "বাতিল", "Cancel")) }
            }
        )
    }
}
