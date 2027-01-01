package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountDef
import com.example.data.AppSettings
import com.example.data.AppTab
import com.example.data.BuiltInData
import com.example.data.CategoryDef
import com.example.data.ChartKind
import com.example.data.HistSort
import com.example.data.KhorochRepository
import com.example.data.ReportPeriod
import com.example.data.SmartItem
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.addDaysIso
import com.example.data.advanceDateIso
import com.example.data.currentTimeHHmm
import com.example.data.hashPin
import com.example.data.monthEndIso
import com.example.data.monthKeyOf
import com.example.data.monthStartIso
import com.example.data.newUid
import com.example.data.todayIso
import com.example.data.weekRangeIso
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.tr
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class AlertItem(
    val title: String,
    val body: String,
    val isBad: Boolean = false
)

@Immutable
data class SheetPrefill(
    val type: TxType = TxType.EXPENSE,
    val amount: Double? = null,
    val category: String? = null,
    val note: String? = null
)

@Immutable
data class KhorochUiState(
    val settings: AppSettings = AppSettings(),
    val transactions: List<TransactionItem> = emptyList(),
    val trash: List<TransactionItem> = emptyList(),
    val smartItems: List<SmartItem> = emptyList(),
    val customCategories: List<CategoryDef> = emptyList(),
    val customWallets: List<AccountDef> = emptyList(),
    val activeTab: AppTab = AppTab.DASHBOARD,
    val histFilter: String = "all", // all, expense, income, transfer
    val histAccount: String = "all",
    val histCategory: String = "all",
    val histSort: HistSort = HistSort.DATE_DESC,
    val histFrom: String = "",
    val histTo: String = "",
    val histQuery: String = "",
    val reportPeriod: ReportPeriod = ReportPeriod.THIS_MONTH,
    val chartKind: ChartKind = ChartKind.BAR,
    val customReportFrom: String = monthStartIso(0),
    val customReportTo: String = todayIso(),
    val reportMonth: String = todayIso().substring(0, 7),
    val activeTool: String = "calc",
    val pinUnlocked: Boolean = false,
    val loaded: Boolean = false
) {
    val allCategories: List<CategoryDef>
        get() = BuiltInData.EXPENSE_CATEGORIES + BuiltInData.INCOME_CATEGORIES + customCategories

    val expenseCategories: List<CategoryDef>
        get() = BuiltInData.EXPENSE_CATEGORIES + customCategories.filter { it.type == TxType.EXPENSE }

    val incomeCategories: List<CategoryDef>
        get() = BuiltInData.INCOME_CATEGORIES + customCategories.filter { it.type == TxType.INCOME }

    val allAccounts: List<AccountDef>
        get() = BuiltInData.ACCOUNTS + customWallets

    fun categoryOf(type: TxType, id: String): CategoryDef {
        val list = if (type == TxType.INCOME) incomeCategories else expenseCategories
        return list.firstOrNull { it.id == id } ?: list.last()
    }

    fun accountOf(id: String): AccountDef = allAccounts.firstOrNull { it.id == id } ?: allAccounts.first()
}

data class ToastMessage(
    val text: String,
    val undoIds: List<TransactionItem>? = null
)

class KhorochViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = KhorochRepository.from(application)

    private val _uiControl = MutableStateFlow(KhorochUiState())
    private val _toast = MutableSharedFlow<ToastMessage>(extraBufferCapacity = 4)
    val toast = _toast.asSharedFlow()

    val state: StateFlow<KhorochUiState> = combine(
        repo.settings,
        repo.transactions,
        repo.trash,
        repo.smartItems,
        combine(repo.customCategories, repo.customWallets, _uiControl) { c, w, ctrl -> Triple(c, w, ctrl) }
    ) { settings, txs, trash, smart, (cats, wallets, ctrl) ->
        ctrl.copy(
            settings = settings,
            transactions = txs,
            trash = trash,
            smartItems = smart,
            customCategories = cats,
            customWallets = wallets,
            loaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhorochUiState()
    )

    init {
        viewModelScope.launch {
            val count = repo.processDueRecurring()
            if (count > 0) {
                val lang = state.value.settings.lang
                _toast.tryEmit(
                    ToastMessage(
                        "${fmtNum(count, state.value.settings)} " + tr(
                            lang,
                            "টি পুনরাবৃত্তি হিসাব অটো যোগ হয়েছে",
                            "recurring entries added automatically"
                        )
                    )
                )
            }
        }
    }

    fun emitToast(msg: String) {
        _toast.tryEmit(ToastMessage(msg))
    }

    fun selectTab(tab: AppTab) {
        _uiControl.update { it.copy(activeTab = tab) }
    }

    fun openHistoryForAccount(accountId: String) {
        _uiControl.update {
            it.copy(
                activeTab = AppTab.HISTORY,
                histAccount = accountId,
                histFilter = "all",
                histCategory = "all",
                histFrom = "",
                histTo = "",
                histQuery = ""
            )
        }
    }

    fun openHistoryForDate(dateIso: String) {
        _uiControl.update {
            it.copy(
                activeTab = AppTab.HISTORY,
                histAccount = "all",
                histFilter = "all",
                histCategory = "all",
                histFrom = dateIso,
                histTo = dateIso,
                histQuery = ""
            )
        }
    }

    fun openHistoryForCategory(catId: String) {
        _uiControl.update {
            it.copy(
                activeTab = AppTab.HISTORY,
                histAccount = "all",
                histFilter = "expense",
                histCategory = catId,
                histFrom = "",
                histTo = "",
                histQuery = ""
            )
        }
    }

    fun setHistFilter(f: String) = _uiControl.update { it.copy(histFilter = f) }
    fun setHistAccount(a: String) = _uiControl.update { it.copy(histAccount = a) }
    fun setHistCategory(c: String) = _uiControl.update { it.copy(histCategory = c) }
    fun setHistSort(s: HistSort) = _uiControl.update { it.copy(histSort = s) }
    fun setHistQuery(q: String) = _uiControl.update { it.copy(histQuery = q) }
    fun setHistDateRange(from: String, to: String) = _uiControl.update { it.copy(histFrom = from, histTo = to) }
    fun setReportPeriod(p: ReportPeriod) = _uiControl.update { it.copy(reportPeriod = p) }
    fun setChartKind(k: ChartKind) = _uiControl.update { it.copy(chartKind = k) }
    fun setCustomReportRange(from: String, to: String) = _uiControl.update { it.copy(customReportFrom = from, customReportTo = to, reportPeriod = ReportPeriod.CUSTOM) }
    fun setReportMonth(ym: String) = _uiControl.update { it.copy(reportMonth = ym) }
    fun setActiveTool(id: String) = _uiControl.update { it.copy(activeTool = id) }
    fun unlockPin() = _uiControl.update { it.copy(pinUnlocked = true) }
    fun lockPin() = _uiControl.update { it.copy(pinUnlocked = false) }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val next = transform(state.value.settings)
            repo.saveSettings(next)
        }
    }

    fun toggleLanguage() {
        updateSettings { it.copy(lang = if (it.lang == "bn") "en" else "bn") }
    }

    fun toggleDarkLight(currentlyDark: Boolean) {
        updateSettings { it.copy(mode = if (currentlyDark) "light" else "dark") }
    }

    fun saveTransaction(tx: TransactionItem) {
        viewModelScope.launch {
            repo.saveTransaction(tx)
            val s = state.value.settings
            emitToast(tr(s.lang, "সেভ হয়েছে ✓", "Saved ✓"))
            if (tx.type == TxType.EXPENSE && s.budget > 0.0) {
                val ym = todayIso().substring(0, 7)
                val projected = state.value.transactions
                    .filter { it.id != tx.id && monthKeyOf(it.date) == ym && it.type == TxType.EXPENSE }
                    .sumOf { it.amount } + tx.amount
                if (projected > s.budget) {
                    emitToast(tr(s.lang, "সতর্কতা: মাসিক বাজেট ছাড়িয়েছে", "Warning: monthly budget exceeded"))
                } else if (projected >= s.budget * 0.9) {
                    emitToast(tr(s.lang, "সতর্কতা: বাজেট প্রায় শেষ", "Warning: budget almost used"))
                }
            }
        }
    }

    fun duplicateTransaction(tx: TransactionItem) {
        saveTransaction(
            tx.copy(
                id = newUid(),
                date = todayIso(),
                time = currentTimeHHmm(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    fun deleteTransactions(items: List<TransactionItem>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            repo.moveToTrash(items)
            _toast.tryEmit(
                ToastMessage(
                    text = tr(state.value.settings.lang, "মুছে ফেলা হয়েছে", "Deleted"),
                    undoIds = items
                )
            )
        }
    }

    fun restoreFromTrash(items: List<TransactionItem>) {
        viewModelScope.launch {
            repo.restoreFromTrash(items)
            emitToast(tr(state.value.settings.lang, "ফিরিয়ে আনা হয়েছে ✓", "Restored ✓"))
        }
    }

    fun deleteTrashForever(id: String) {
        viewModelScope.launch { repo.deleteTrashForever(id) }
    }

    fun addCustomCategory(type: TxType, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val colors = listOf(0xFF0A84FF, 0xFFBF5AF2, 0xFFF97316, 0xFF0A9D58, 0xFFFF375F, 0xFF14B8A6, 0xFFEAB308)
        val cat = CategoryDef(
            id = "custom_${newUid()}",
            type = type,
            bn = trimmed,
            en = trimmed,
            colorHex = colors.random(),
            iconKey = "tag",
            isCustom = true
        )
        viewModelScope.launch {
            repo.addCustomCategory(cat)
            emitToast(tr(state.value.settings.lang, "নতুন খাত যোগ হয়েছে ✓", "Category added ✓"))
        }
    }

    fun addCustomWallet(name: String, openingBalance: Double) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val colors = listOf(0xFF0A84FF, 0xFFE2136E, 0xFFF6921E, 0xFF0A9D58, 0xFF8C3494, 0xFF14B8A6)
        val w = AccountDef(
            id = "wallet_${newUid()}",
            bn = trimmed,
            en = trimmed,
            short = trimmed.take(1).uppercase(),
            colorHex = colors.random(),
            keys = listOf(trimmed.lowercase()),
            isCustom = true
        )
        viewModelScope.launch {
            repo.addCustomWallet(w)
            val newOpening = state.value.settings.opening.toMutableMap().apply { put(w.id, openingBalance) }
            repo.saveSettings(state.value.settings.copy(opening = newOpening))
            emitToast(tr(state.value.settings.lang, "নতুন ওয়ালেট তৈরি হয়েছে ✓", "Wallet created ✓"))
        }
    }

    fun saveSmartItem(item: SmartItem) {
        viewModelScope.launch {
            repo.saveSmartItem(item)
            emitToast(tr(state.value.settings.lang, "যোগ হয়েছে ✓", "Added ✓"))
        }
    }

    fun deleteSmartItem(id: String) {
        viewModelScope.launch { repo.deleteSmartItem(id) }
    }

    fun applySmartItemNow(item: SmartItem) {
        viewModelScope.launch {
            repo.saveTransaction(
                TransactionItem(
                    id = newUid(),
                    type = TxType.fromRaw(item.type),
                    amount = item.amount,
                    category = item.category,
                    account = item.account,
                    note = item.name,
                    tags = listOf(item.kind),
                    date = todayIso(),
                    time = currentTimeHHmm()
                )
            )
            repo.saveSmartItem(item.copy(nextDate = advanceDateIso(item.nextDate, item.frequency)))
            emitToast(tr(state.value.settings.lang, "হিসাব যোগ হয়েছে ✓", "Entry added ✓"))
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            repo.loadDemoData()
            emitToast(tr(state.value.settings.lang, "ডেমো ডাটা লোড হয়েছে ✓", "Demo data loaded ✓"))
        }
    }

    fun clearAllData(resetSettings: Boolean = false) {
        viewModelScope.launch {
            if (!resetSettings) {
                repo.moveToTrash(state.value.transactions)
            } else {
                repo.clearAllUserData(resetSettings = true)
            }
            emitToast(tr(state.value.settings.lang, "সব ডাটা মোছা হয়েছে", "All data cleared"))
        }
    }

    fun setPin(pin: String) {
        updateSettings { it.copy(pinHash = hashPin(pin)) }
        _uiControl.update { it.copy(pinUnlocked = true) }
        emitToast(tr(state.value.settings.lang, "PIN বসানো হয়েছে ✓", "PIN enabled ✓"))
    }

    fun removePin() {
        updateSettings { it.copy(pinHash = "") }
        emitToast(tr(state.value.settings.lang, "PIN সরানো হয়েছে", "PIN removed"))
    }

    fun buildCsvContent(): String {
        val st = state.value
        val list = st.transactions.filter { it.date.startsWith(st.reportMonth) }.ifEmpty { st.transactions }
        return repo.buildCsv(list, st.allCategories, st.allAccounts, st.settings.lang)
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repo.buildBackupJson()
            onReady(json)
        }
    }

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            try {
                val count = repo.restoreFromBackupJson(rawJson)
                emitToast(
                    tr(
                        state.value.settings.lang,
                        "${fmtNum(count, state.value.settings)} টি হিসাব ফিরিয়ে আনা হয়েছে ✓",
                        "Restored $count entries ✓"
                    )
                )
            } catch (_: Exception) {
                emitToast(tr(state.value.settings.lang, "ফাইলটি পড়া যায়নি", "Could not read backup file"))
            }
        }
    }

    fun exportPdfToStream(outputStream: OutputStream) {
        val st = state.value
        val (from, to, label) = reportRangeFor(st)
        val filtered = st.transactions.filter { it.date in from..to }.ifEmpty { st.transactions }
        viewModelScope.launch {
            try {
                repo.writePdfReport(
                    outputStream = outputStream,
                    title = tr(st.settings.lang, "মাসিক রিপোর্ট", "Report"),
                    periodLabel = label,
                    transactions = filtered,
                    categories = st.allCategories,
                    accounts = st.allAccounts,
                    currency = st.settings.currency,
                    lang = st.settings.lang
                )
                emitToast(tr(st.settings.lang, "PDF ডাউনলোড হয়েছে ✓", "PDF saved ✓"))
            } catch (_: Exception) {
                emitToast(tr(st.settings.lang, "PDF তৈরি ব্যর্থ হয়েছে", "Failed to create PDF"))
            } finally {
                try { outputStream.close() } catch (_: Exception) {}
            }
        }
    }

    fun buildShareSummary(): String {
        val st = state.value
        val (from, to, label) = reportRangeFor(st)
        val filtered = st.transactions.filter { it.date in from..to }
        val inc = filtered.filter { it.type == TxType.INCOME }.sumOf { it.amount }
        val exp = filtered.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
        val lang = st.settings.lang
        return buildString {
            appendLine("Khoroch Tracker — $label")
            appendLine("${tr(lang, "আয়", "Income")}: ${fmtMoney(inc, st.settings, forceReveal = true)}")
            appendLine("${tr(lang, "খরচ", "Expense")}: ${fmtMoney(exp, st.settings, forceReveal = true)}")
            appendLine("${tr(lang, "সঞ্চয়", "Balance")}: ${fmtMoney(inc - exp, st.settings, forceReveal = true)}")
        }
    }

    fun buildAlerts(st: KhorochUiState): List<AlertItem> {
        val s = st.settings
        val lang = s.lang
        val alerts = mutableListOf<AlertItem>()
        val today = todayIso()
        val ym = today.substring(0, 7)
        val monthTxs = st.transactions.filter { monthKeyOf(it.date) == ym }
        val mExp = monthTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
        val mInc = monthTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
        val tExp = st.transactions.filter { it.date == today && it.type == TxType.EXPENSE }.sumOf { it.amount }

        if (s.notifBudget && s.budget > 0 && mExp >= s.budget * 0.8) {
            alerts += AlertItem(
                title = if (mExp > s.budget) tr(lang, "মাসিক বাজেট ছাড়িয়েছে", "Monthly budget exceeded")
                else tr(lang, "বাজেট প্রায় শেষ", "Budget almost used"),
                body = "${fmtMoney(mExp, s)} / ${fmtMoney(s.budget, s)} · ${fmtNum(((mExp / s.budget) * 100).roundToInt(), s)}%",
                isBad = mExp > s.budget
            )
        }
        if (s.notifBudget && s.dailyBudget > 0 && tExp >= s.dailyBudget * 0.8) {
            alerts += AlertItem(
                title = tr(lang, "আজকের বাজেট সতর্কতা", "Daily budget warning"),
                body = "${fmtMoney(tExp, s)} / ${fmtMoney(s.dailyBudget, s)}",
                isBad = tExp > s.dailyBudget
            )
        }
        if (s.notifDaily && st.transactions.none { it.date == today }) {
            alerts += AlertItem(
                title = tr(lang, "আজকের হিসাব বাকি", "No entry today yet"),
                body = tr(lang, "আজকের খরচ বা আয় যোগ করে স্ট্রিক ধরে রাখুন।", "Add today's expense or income to keep your streak.")
            )
        }
        if (s.notifUnusual && mExp > 0) {
            val dayOfMonth = max(1, Calendar.getInstance().get(Calendar.DAY_OF_MONTH))
            val avg = mExp / dayOfMonth
            val big = monthTxs.filter { it.type == TxType.EXPENSE && it.amount > max(1000.0, avg * 3.0) }
                .maxByOrNull { it.amount }
            if (big != null) {
                val catName = st.categoryOf(TxType.EXPENSE, big.category).name(lang)
                alerts += AlertItem(
                    title = tr(lang, "অস্বাভাবিক বড় খরচ", "Unusual spending"),
                    body = "${big.note.ifBlank { catName }} · ${fmtMoney(big.amount, s)} · ${formatDateLabel(big.date, s)}"
                )
            }
        }
        if (s.notifGoal && s.goal > 0) {
            val save = st.transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount } -
                st.transactions.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
            val pct = ((save / s.goal) * 100).roundToInt().coerceIn(0, 100)
            alerts += AlertItem(
                title = tr(lang, "সঞ্চয়ের লক্ষ্য", "Savings goal"),
                body = "${fmtMoney(max(0.0, save), s)} / ${fmtMoney(s.goal, s)} · ${fmtNum(pct, s)}%"
            )
        }
        if (s.notifWeekly) {
            val (wf, wt) = weekRangeIso(s.weekStart, 0)
            val wTxs = st.transactions.filter { it.date in wf..wt }
            alerts += AlertItem(
                title = tr(lang, "সাপ্তাহিক সারাংশ", "Weekly summary"),
                body = "${tr(lang, "আয়", "Income")} ${fmtMoney(wTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }, s)} · " +
                    "${tr(lang, "খরচ", "Expense")} ${fmtMoney(wTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }, s)}"
            )
        }
        if (s.notifMonthly) {
            alerts += AlertItem(
                title = tr(lang, "মাসিক রিপোর্ট প্রস্তুত", "Monthly report ready"),
                body = "${tr(lang, "আয়", "Income")} ${fmtMoney(mInc, s)} · ${tr(lang, "খরচ", "Expense")} ${fmtMoney(mExp, s)}"
            )
        }
        return alerts
    }
}

fun reportRangeFor(st: KhorochUiState): Triple<String, String, String> {
    val today = todayIso()
    val lang = st.settings.lang
    val cal = Calendar.getInstance()
    val year = cal.get(Calendar.YEAR)
    return when (st.reportPeriod) {
        ReportPeriod.TODAY -> Triple(today, today, tr(lang, "আজ", "Today"))
        ReportPeriod.YESTERDAY -> {
            val y = addDaysIso(today, -1)
            Triple(y, y, tr(lang, "গতকাল", "Yesterday"))
        }
        ReportPeriod.LAST_7 -> Triple(addDaysIso(today, -6), today, tr(lang, "শেষ ৭ দিন", "Last 7 days"))
        ReportPeriod.THIS_WEEK -> {
            val (f, t) = weekRangeIso(st.settings.weekStart, 0)
            Triple(f, t, tr(lang, "এই সপ্তাহ", "This week"))
        }
        ReportPeriod.LAST_WEEK -> {
            val (f, t) = weekRangeIso(st.settings.weekStart, -1)
            Triple(f, t, tr(lang, "গত সপ্তাহ", "Last week"))
        }
        ReportPeriod.THIS_MONTH -> Triple(monthStartIso(0), monthEndIso(0), tr(lang, "এই মাস", "This month"))
        ReportPeriod.LAST_MONTH -> Triple(monthStartIso(-1), monthEndIso(-1), tr(lang, "গত মাস", "Last month"))
        ReportPeriod.LAST_3 -> Triple(monthStartIso(-2), today, tr(lang, "শেষ ৩ মাস", "Last 3 months"))
        ReportPeriod.LAST_6 -> Triple(monthStartIso(-5), today, tr(lang, "শেষ ৬ মাস", "Last 6 months"))
        ReportPeriod.THIS_YEAR -> Triple("$year-01-01", today, tr(lang, "এই বছর", "This year"))
        ReportPeriod.CUSTOM -> {
            val f = st.customReportFrom.ifBlank { monthStartIso(0) }
            val t = st.customReportTo.ifBlank { today }
            Triple(minOf(f, t), maxOf(f, t), "$f → $t")
        }
    }
}
