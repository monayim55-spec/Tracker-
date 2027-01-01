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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuiltInData
import com.example.data.TxType
import com.example.data.addDaysIso
import com.example.data.monthKeyOf
import com.example.data.todayIso
import com.example.data.walletBalance
import com.example.ui.components.BudgetProgressRow
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.MiniSparkBars
import com.example.ui.components.PillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillRow
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.theme.parseHexColor
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.KhorochViewModel
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: KhorochUiState,
    vm: KhorochViewModel,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onOpenTrash: () -> Unit,
    onConfirmDemo: () -> Unit,
    onConfirmClear: () -> Unit,
    onOpenTransfer: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang

    var pinDraft by remember { mutableStateOf("") }
    var newWalletName by remember { mutableStateOf("") }
    var newWalletOpening by remember { mutableStateOf("") }
    var catBudgetId by remember { mutableStateOf(BuiltInData.EXPENSE_CATEGORIES.first().id) }
    var catBudgetVal by remember { mutableStateOf("") }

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
        // APPEARANCE
        item {
            SectionHeader(title = tr(lang, "লুক ও থিম", "Appearance & Themes"))
            GlassCard {
                Text(tr(lang, "ভাষা / Language", "Language"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                SegmentedPillRow(
                    items = listOf("bn" to "বাংলা", "en" to "English"),
                    selectedKey = s.lang,
                    onSelect = { newLang -> vm.updateSettings { it.copy(lang = newLang) } },
                    modifier = Modifier.testTag("settings_language_toggle")
                )

                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "থিম মোড", "Theme Mode"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                SegmentedPillRow(
                    items = listOf("system" to "System", "light" to "Light", "dark" to "Dark"),
                    selectedKey = s.mode,
                    onSelect = { mode -> vm.updateSettings { it.copy(mode = mode) } }
                )

                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "১২টা প্রিমিয়াম থিম", "12 Premium Themes"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BuiltInData.THEMES.forEach { preset ->
                        val selected = s.theme == preset.id
                        Column(
                            modifier = Modifier
                                .width(86.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.glass2)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) p.accent else p.hair,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { vm.updateSettings { it.copy(theme = preset.id, accentOverride = "") } }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(Color(preset.accent), Color(preset.accent2))))
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                preset.name(lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = p.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "অ্যাকসেন্ট রঙ", "Accent Override"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    BuiltInData.ACCENT_OPTIONS.forEach { hex ->
                        val selected = s.accentOverride == hex
                        val swatchColor = if (hex.isEmpty()) p.accent2 else parseHexColor(hex, p.accent)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(if (selected) 3.dp else 1.dp, if (selected) p.text else p.border, CircleShape)
                                .clickable { vm.updateSettings { it.copy(accentOverride = hex) } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (hex.isEmpty()) {
                                Text("R", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(tr(lang, "কার্ড স্টাইল", "Card Style"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                SegmentedPillRow(
                    items = listOf("glass" to "Glass", "solid" to "Solid", "minimal" to "Minimal"),
                    selectedKey = s.cardStyle,
                    onSelect = { cs -> vm.updateSettings { it.copy(cardStyle = cs) } }
                )

                Spacer(Modifier.height(12.dp))
                Text(
                    "${tr(lang, "কার্ডের কোণ (Radius)", "Corner Radius")}: ${fmtNum(s.radius, s)}px",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.text
                )
                Slider(
                    value = s.radius.toFloat(),
                    onValueChange = { r -> vm.updateSettings { it.copy(radius = r.roundToInt()) } },
                    valueRange = 12f..34f
                )

                Text(
                    "${tr(lang, "ফন্টের আকার", "Font Size")}: ${fmtNum(s.fontSize, s)}sp",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.text
                )
                Slider(
                    value = s.fontSize.toFloat(),
                    onValueChange = { fs -> vm.updateSettings { it.copy(fontSize = fs.roundToInt()) } },
                    valueRange = 13f..18f
                )

                SettingsSwitchRow(tr(lang, "বোল্ড লেখা", "Bold text"), tr(lang, "সব লেখা একটু মোটা দেখাবে", "Heavier typography"), s.bold) {
                    vm.updateSettings { st -> st.copy(bold = it) }
                }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "বাংলা সংখ্যা", "Bengali digits"), "১২৩৪৫৬৭৮৯০", s.bnDigits) {
                    vm.updateSettings { st -> st.copy(bnDigits = it) }
                }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "ব্যালেন্স লুকান", "Hide balance"), tr(lang, "সব অঙ্ক •••• দেখাবে", "Mask all amounts"), s.hideBalance) {
                    vm.updateSettings { st -> st.copy(hideBalance = it) }
                }
            }
        }

        // MONEY & BUDGET SETTINGS
        item {
            SectionHeader(title = tr(lang, "টাকা ও বাজেট সেটিংস", "Money & Budgets"))
            GlassCard {
                OutlinedTextField(
                    value = s.name,
                    onValueChange = { name -> vm.updateSettings { it.copy(name = name) } },
                    label = { Text(tr(lang, "আপনার নাম", "Your Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(tr(lang, "মুদ্রা / Currency", "Currency"), style = MaterialTheme.typography.labelLarge, color = p.text)
                Spacer(Modifier.height(6.dp))
                SegmentedPillRow(
                    items = listOf("৳" to "৳ Taka", "Tk " to "Tk", "$" to "$ USD"),
                    selectedKey = s.currency,
                    onSelect = { cur -> vm.updateSettings { it.copy(currency = cur) } }
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberSettingField(
                        label = tr(lang, "দৈনিক বাজেট", "Daily Budget"),
                        value = s.dailyBudget,
                        onValueChange = { v -> vm.updateSettings { it.copy(dailyBudget = v) } },
                        modifier = Modifier.weight(1f)
                    )
                    NumberSettingField(
                        label = tr(lang, "সাপ্তাহিক বাজেট", "Weekly Budget"),
                        value = s.weeklyBudget,
                        onValueChange = { v -> vm.updateSettings { it.copy(weeklyBudget = v) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberSettingField(
                        label = tr(lang, "মাসিক বাজেট", "Monthly Budget"),
                        value = s.budget,
                        onValueChange = { v -> vm.updateSettings { it.copy(budget = v) } },
                        modifier = Modifier.weight(1f)
                    )
                    NumberSettingField(
                        label = tr(lang, "সঞ্চয়ের লক্ষ্য", "Savings Goal"),
                        value = s.goal,
                        onValueChange = { v -> vm.updateSettings { it.copy(goal = v) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                val totalSave = state.transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount } -
                    state.transactions.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
                if (s.goal > 0) {
                    Spacer(Modifier.height(8.dp))
                    BudgetProgressRow(tr(lang, "মোট সঞ্চয়", "Total Savings"), max(0.0, totalSave), s.goal, s, isGoal = true)
                }

                Spacer(Modifier.height(12.dp))
                Text(tr(lang, "খাতভিত্তিক বাজেট", "Category Budget"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.expenseCategories.forEach { cat ->
                        PillChip(
                            label = cat.name(lang),
                            selected = catBudgetId == cat.id,
                            dotColor = Color(cat.colorHex),
                            onClick = {
                                catBudgetId = cat.id
                                catBudgetVal = s.catBudgets[cat.id]?.takeIf { it > 0 }?.toInt()?.toString() ?: ""
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = catBudgetVal,
                        onValueChange = { catBudgetVal = it },
                        label = { Text(tr(lang, "মাসিক সীমা", "Monthly Limit")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    GradientPrimaryButton(
                        text = tr(lang, "বসান", "Set"),
                        onClick = {
                            val v = catBudgetVal.toDoubleOrNull() ?: 0.0
                            val map = s.catBudgets.toMutableMap()
                            if (v > 0) map[catBudgetId] = v else map.remove(catBudgetId)
                            vm.updateSettings { it.copy(catBudgets = map) }
                            vm.emitToast(tr(lang, "খাতের বাজেট সেট হয়েছে ✓", "Category budget updated ✓"))
                        }
                    )
                }
            }
        }

        // WALLETS & OPENING BALANCES
        item {
            SectionHeader(title = tr(lang, "ওয়ালেট ও শুরুর ব্যালেন্স", "Wallets & Balances"))
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newWalletName,
                        onValueChange = { newWalletName = it },
                        label = { Text(tr(lang, "নতুন ওয়ালেট", "New Wallet")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newWalletOpening,
                        onValueChange = { newWalletOpening = it },
                        label = { Text(tr(lang, "শুরুর টাকা", "Opening")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.width(108.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientPrimaryButton(
                        text = "+ ${tr(lang, "ওয়ালেট যোগ", "Add Wallet")}",
                        onClick = {
                            if (newWalletName.isNotBlank()) {
                                vm.addCustomWallet(newWalletName, newWalletOpening.toDoubleOrNull() ?: 0.0)
                                newWalletName = ""
                                newWalletOpening = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCard(
                        radiusDp = 999,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                        onClick = onOpenTransfer
                    ) {
                        Text(tr(lang, "ট্রান্সফার", "Transfer"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.accent)
                    }
                }
                Spacer(Modifier.height(10.dp))
                state.allAccounts.forEach { acc ->
                    val bal = walletBalance(acc.id, state.transactions, s.opening)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.name(lang), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.text)
                            Text("${tr(lang, "বর্তমান", "Current")}: ${fmtMoney(bal, s)}", style = MaterialTheme.typography.labelSmall, color = p.muted)
                        }
                        NumberSettingField(
                            label = tr(lang, "শুরু", "Open"),
                            value = s.opening[acc.id] ?: 0.0,
                            onValueChange = { v ->
                                val map = s.opening.toMutableMap().apply { put(acc.id, v) }
                                vm.updateSettings { it.copy(opening = map) }
                            },
                            modifier = Modifier.width(120.dp)
                        )
                    }
                }
            }
        }

        // WIDGET PREVIEW
        item {
            SectionHeader(title = tr(lang, "হোম স্ক্রিন Widget প্রিভিউ", "Home Widget Preview"))
            val today = todayIso()
            val ym = today.substring(0, 7)
            val mTxs = state.transactions.filter { monthKeyOf(it.date) == ym }
            val tExp = state.transactions.filter { it.date == today && it.type == TxType.EXPENSE }.sumOf { it.amount }
            val mExp = mTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
            val mInc = mTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
            val totalBal = state.allAccounts.sumOf { walletBalance(it.id, state.transactions, s.opening) }
            val weekVals = (6 downTo 0).map { offset ->
                val d = addDaysIso(today, -offset)
                state.transactions.filter { it.date == d && it.type == TxType.EXPENSE }.sumOf { it.amount }
            }
            GlassCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(p.accent, p.accent2)))
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = when (s.widgetType) {
                                "today" -> tr(lang, "আজকের খরচ", "Today's Expense")
                                "monthly" -> tr(lang, "মাসিক খরচ", "Monthly Expense")
                                "income" -> tr(lang, "মাসিক আয়", "Monthly Income")
                                else -> tr(lang, "মোট ব্যালেন্স", "Total Balance")
                            }.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (s.widgetType) {
                                "today" -> fmtMoney(tExp, s)
                                "monthly" -> fmtMoney(mExp, s)
                                "income" -> fmtMoney(mInc, s)
                                else -> fmtMoney(totalBal, s)
                            },
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${tr(lang, "আজ", "Today")}: ${fmtMoney(tExp, s)} · ${tr(lang, "মাস", "Month")}: ${fmtMoney(mInc - mExp, s)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(12.dp))
                        MiniSparkBars(weekVals)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "balance" to tr(lang, "ব্যালেন্স", "Balance"),
                        "today" to tr(lang, "আজকের খরচ", "Today"),
                        "monthly" to tr(lang, "মাসিক খরচ", "Monthly"),
                        "income" to tr(lang, "আয়", "Income")
                    ).forEach { (k, l) ->
                        PillChip(l, s.widgetType == k, onClick = { vm.updateSettings { it.copy(widgetType = k) } })
                    }
                }
            }
        }

        // DASHBOARD VISIBILITY & NOTIFICATIONS
        item {
            SectionHeader(title = tr(lang, "ড্যাশবোর্ড ও নোটিফিকেশন", "Dashboard & Alerts"))
            GlassCard {
                SettingsSwitchRow(tr(lang, "ঝটপট যোগ", "Quick Add Chips"), "", s.dashQuick) { vm.updateSettings { st -> st.copy(dashQuick = it) } }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "৭ দিনের চার্ট", "7-Day Chart"), "", s.dashChart) { vm.updateSettings { st -> st.copy(dashChart = it) } }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "ওয়ালেট ব্যালেন্স", "Wallet Balances"), "", s.dashAccounts) { vm.updateSettings { st -> st.copy(dashAccounts = it) } }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "ফিন্যান্সিয়াল ক্যালেন্ডার", "Spending Calendar"), "", s.dashCalendar) { vm.updateSettings { st -> st.copy(dashCalendar = it) } }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "বাজেট সতর্কতা", "Budget Alerts"), "", s.notifBudget) { vm.updateSettings { st -> st.copy(notifBudget = it) } }
                HorizontalDivider(color = p.hair)
                SettingsSwitchRow(tr(lang, "দৈনিক রিমাইন্ডার", "Daily Reminder"), "", s.notifDaily) { vm.updateSettings { st -> st.copy(notifDaily = it) } }
            }
        }

        // SECURITY (PIN LOCK)
        item {
            SectionHeader(title = tr(lang, "নিরাপত্তা (PIN লক)", "Security (PIN Lock)"))
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pinDraft,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                        label = { Text(tr(lang, "৪ সংখ্যার PIN", "4-digit PIN")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    GradientPrimaryButton(
                        text = if (s.pinHash.isNotEmpty()) tr(lang, "বদলান", "Change") else tr(lang, "বসান", "Set"),
                        onClick = {
                            if (pinDraft.length == 4) {
                                vm.setPin(pinDraft)
                                pinDraft = ""
                            } else {
                                vm.emitToast(tr(lang, "৪ সংখ্যার PIN দিন", "Enter 4 digits"))
                            }
                        }
                    )
                }
                if (s.pinHash.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(tr(lang, "এখন লক করুন", "Lock Now"), false, onClick = { vm.lockPin() })
                        PillChip(tr(lang, "PIN সরান", "Remove PIN"), false, dotColor = p.red, onClick = { vm.removePin() })
                    }
                }
            }
        }

        // DATA & BACKUP
        item {
            SectionHeader(title = tr(lang, "ডাটা ও ব্যাকআপ", "Data & Backup"))
            GlassCard {
                SettingsActionRow(
                    title = tr(lang, "CSV এক্সপোর্ট", "Export CSV"),
                    sub = tr(lang, "স্প্রেডশিটে হিসাব ডাউনলোড করুন", "Download entries as CSV"),
                    actionLabel = "CSV",
                    onClick = onExportCsv
                )
                HorizontalDivider(color = p.hair)
                SettingsActionRow(
                    title = tr(lang, "JSON ব্যাকআপ", "Backup JSON"),
                    sub = tr(lang, "সব হিসাব ও সেটিংস সেভ রাখুন", "Save all data & settings"),
                    actionLabel = tr(lang, "ডাউনলোড", "Backup"),
                    onClick = onExportJson
                )
                HorizontalDivider(color = p.hair)
                SettingsActionRow(
                    title = tr(lang, "ব্যাকআপ রিস্টোর", "Restore JSON"),
                    sub = tr(lang, "আগের JSON ফাইল বেছে নিন", "Import a backup file"),
                    actionLabel = tr(lang, "ফাইল বাছুন", "Restore"),
                    onClick = onImportJson
                )
                HorizontalDivider(color = p.hair)
                SettingsActionRow(
                    title = tr(lang, "সম্প্রতি মুছে ফেলা", "Recently Deleted"),
                    sub = "${fmtNum(state.trash.size, s)} ${tr(lang, "টি হিসাব", "items")}",
                    actionLabel = tr(lang, "দেখুন", "View"),
                    onClick = onOpenTrash
                )
                HorizontalDivider(color = p.hair)
                SettingsActionRow(
                    title = tr(lang, "ডেমো ডাটা", "Demo Data"),
                    sub = tr(lang, "গ্রাফ দেখতে নমুনা হিসাব যোগ করুন", "Load sample transactions"),
                    actionLabel = tr(lang, "লোড", "Load"),
                    onClick = onConfirmDemo
                )
                HorizontalDivider(color = p.hair)
                SettingsActionRow(
                    title = tr(lang, "সব হিসাব মুছুন", "Clear All Data"),
                    sub = tr(lang, "ট্র্যাশ থেকে পরে ফিরিয়ে আনা যাবে", "Moves entries to trash"),
                    actionLabel = tr(lang, "মুছুন", "Clear"),
                    isDanger = true,
                    onClick = onConfirmClear
                )
            }
        }

        item {
            Text(
                text = "Khoroch Tracker v1.0\n${tr(lang, "সব হিসাব আপনার ডিভাইসেই নিরাপদে সেভ থাকে। নিয়মিত JSON ব্যাকআপ রাখুন।", "All data stays safely on this device. Download regular JSON backups.")}",
                style = MaterialTheme.typography.bodySmall,
                color = p.faint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    sub: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = KhorochTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = p.text)
            if (sub.isNotEmpty()) {
                Text(sub, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    sub: String,
    actionLabel: String,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val p = KhorochTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDanger) p.red else p.text
            )
            Text(sub, style = MaterialTheme.typography.bodySmall, color = p.muted)
        }
        PillChip(
            label = actionLabel,
            selected = false,
            dotColor = if (isDanger) p.red else null,
            onClick = onClick
        )
    }
}

@Composable
private fun NumberSettingField(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(value) { mutableStateOf(if (value == 0.0) "" else if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()) }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            text = raw
            onValueChange(raw.toDoubleOrNull() ?: 0.0)
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}
