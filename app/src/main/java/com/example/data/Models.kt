package com.example.data

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TxType(val raw: String) {
    EXPENSE("expense"),
    INCOME("income"),
    TRANSFER("transfer");

    companion object {
        fun fromRaw(value: String?): TxType = when (value?.lowercase(Locale.ROOT)) {
            "income" -> INCOME
            "transfer" -> TRANSFER
            else -> EXPENSE
        }
    }
}

enum class AppTab {
    DASHBOARD, HISTORY, REPORTS, TOOLS, SETTINGS
}

enum class ReportPeriod {
    TODAY, YESTERDAY, LAST_7, THIS_WEEK, LAST_WEEK, THIS_MONTH, LAST_MONTH, LAST_3, LAST_6, THIS_YEAR, CUSTOM
}

enum class ChartKind {
    BAR, LINE, AREA, DONUT, PIE
}

enum class HistSort {
    DATE_DESC, DATE_ASC, AMT_DESC, AMT_ASC
}

enum class CardStyle(val raw: String) {
    GLASS("glass"),
    SOLID("solid"),
    MINIMAL("minimal");

    companion object {
        fun fromRaw(v: String?): CardStyle = entries.firstOrNull { it.raw == v } ?: GLASS
    }
}

enum class WidgetType(val raw: String) {
    BALANCE("balance"),
    TODAY("today"),
    MONTHLY("monthly"),
    INCOME("income"),
    QUICK("quick"),
    BUDGET("budget"),
    WALLET("wallet"),
    CHART("chart");

    companion object {
        fun fromRaw(v: String?): WidgetType = entries.firstOrNull { it.raw == v } ?: BALANCE
    }
}

@Immutable
data class CategoryDef(
    val id: String,
    val type: TxType,
    val bn: String,
    val en: String,
    val colorHex: Long,
    val iconKey: String,
    val isCustom: Boolean = false
) {
    fun name(lang: String): String = if (lang == "bn") bn else en
}

@Immutable
data class AccountDef(
    val id: String,
    val bn: String,
    val en: String,
    val short: String,
    val colorHex: Long,
    val keys: List<String>,
    val isCustom: Boolean = false
) {
    fun name(lang: String): String = if (lang == "bn") bn else en
}

@Immutable
data class ThemePreset(
    val id: String,
    val bn: String,
    val en: String,
    val accent: Long,
    val accent2: Long,
    val blob1: Long,
    val blob2: Long,
    val blob3: Long
) {
    fun name(lang: String): String = if (lang == "bn") bn else en
}

@Immutable
data class TransactionItem(
    val id: String = newUid(),
    val type: TxType = TxType.EXPENSE,
    val amount: Double = 0.0,
    val category: String = "bazar",
    val account: String = "cash",
    val toAccount: String? = null,
    val note: String = "",
    val personal: String = "",
    val tags: List<String> = emptyList(),
    val date: String = todayIso(),
    val time: String = "",
    val photoUri: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
)

@Immutable
data class SmartItem(
    val id: String = newUid(),
    val kind: String, // recurring, subscription, debt, savings
    val name: String,
    val amount: Double,
    val type: String = "expense", // expense, income
    val direction: String = "borrowed", // borrowed, lent
    val frequency: String = "monthly", // daily, weekly, monthly, yearly
    val nextDate: String = todayIso(),
    val account: String = "cash",
    val category: String = "other",
    val saved: Double = 0.0,
    val settled: Boolean = false,
    val active: Boolean = true
)

@Immutable
data class AppSettings(
    val lang: String = "bn",
    val mode: String = "system", // system, light, dark
    val theme: String = "liquid",
    val accentOverride: String = "",
    val cardStyle: String = "glass",
    val radius: Int = 24,
    val fontSize: Int = 15,
    val bold: Boolean = false,
    val bnDigits: Boolean = false,
    val anim: Boolean = true,
    val hideBalance: Boolean = false,
    val currency: String = "৳",
    val name: String = "",
    val profileEmail: String = "",
    val budget: Double = 0.0,
    val dailyBudget: Double = 0.0,
    val weeklyBudget: Double = 0.0,
    val goal: Double = 0.0,
    val monthlyGoal: Double = 0.0,
    val defaultWallet: String = "cash",
    val dateFormat: String = "dmy", // dmy, iso, mdy, long
    val timeFormat: String = "12", // 12, 24
    val weekStart: Int = Calendar.MONDAY,
    val numberFormat: String = "in", // in, us
    val catBudgets: Map<String, Double> = emptyMap(),
    val opening: Map<String, Double> = emptyMap(),
    val dashQuick: Boolean = true,
    val dashChart: Boolean = true,
    val dashAccounts: Boolean = true,
    val dashInsights: Boolean = true,
    val dashRecent: Boolean = true,
    val dashCalendar: Boolean = true,
    val notifDaily: Boolean = true,
    val notifWeekly: Boolean = true,
    val notifMonthly: Boolean = true,
    val notifBudget: Boolean = true,
    val notifUnusual: Boolean = true,
    val notifGoal: Boolean = true,
    val widgetType: String = "balance",
    val widgetSize: String = "medium",
    val onboarded: Boolean = false,
    val pinHash: String = ""
)

@Immutable
data class QuickPreset(
    val bn: String,
    val en: String,
    val amount: Double,
    val category: String
)

object BuiltInData {
    val EXPENSE_CATEGORIES = listOf(
        CategoryDef("bazar", TxType.EXPENSE, "খাবার / বাজার", "Food & Groceries", 0xFFF97316, "cart"),
        CategoryDef("shopping", TxType.EXPENSE, "কেনাকাটা", "Shopping", 0xFFFF375F, "bag"),
        CategoryDef("transport", TxType.EXPENSE, "যাতায়াত", "Transport", 0xFF0A84FF, "car"),
        CategoryDef("education", TxType.EXPENSE, "শিক্ষা", "Education", 0xFF5E5CE6, "book"),
        CategoryDef("bill", TxType.EXPENSE, "বিল", "Bills", 0xFFEAB308, "bolt"),
        CategoryDef("fun", TxType.EXPENSE, "বিনোদন", "Entertainment", 0xFFFF9F0A, "play"),
        CategoryDef("health", TxType.EXPENSE, "চিকিৎসা", "Health", 0xFF10B981, "heart"),
        CategoryDef("mobile", TxType.EXPENSE, "মোবাইল / রিচার্জ", "Mobile & Recharge", 0xFFBF5AF2, "phone"),
        CategoryDef("rent", TxType.EXPENSE, "বাসা ভাড়া", "Rent", 0xFF0EA5E9, "home"),
        CategoryDef("family", TxType.EXPENSE, "পরিবার", "Family", 0xFFFF6482, "users"),
        CategoryDef("business", TxType.EXPENSE, "ব্যবসা", "Business", 0xFF0A9D58, "brief"),
        CategoryDef("internet", TxType.EXPENSE, "ইন্টারনেট", "Internet", 0xFF06B6D4, "wifi"),
        CategoryDef("travel", TxType.EXPENSE, "ভ্রমণ", "Travel", 0xFF14B8A6, "plane"),
        CategoryDef("other", TxType.EXPENSE, "অন্যান্য", "Others", 0xFF8E8E93, "dots")
    )

    val INCOME_CATEGORIES = listOf(
        CategoryDef("salary", TxType.INCOME, "বেতন", "Salary", 0xFF0A9D58, "wallet"),
        CategoryDef("profit", TxType.INCOME, "ব্যবসার লাভ", "Business Profit", 0xFF10B981, "chart"),
        CategoryDef("freelance", TxType.INCOME, "ফ্রিল্যান্সিং", "Freelancing", 0xFF0A84FF, "laptop"),
        CategoryDef("gift", TxType.INCOME, "উপহার / পাওয়া", "Gift / Received", 0xFFFF6482, "gift"),
        CategoryDef("pocket", TxType.INCOME, "পকেট মানি", "Pocket Money", 0xFFF59E0B, "wallet"),
        CategoryDef("otherin", TxType.INCOME, "অন্যান্য আয়", "Other Income", 0xFFBF5AF2, "dots")
    )

    val ACCOUNTS = listOf(
        AccountDef("cash", "ক্যাশ", "Cash", "৳", 0xFF0A9D58, listOf("cash", "ক্যাশ", "হাতে")),
        AccountDef("bkash", "বিকাশ", "bKash", "b", 0xFFE2136E, listOf("bkash", "bikash", "b-kash", "বিকাশ")),
        AccountDef("nagad", "নগদ", "Nagad", "ন", 0xFFF6921E, listOf("nagad", "nogod", "নগদ")),
        AccountDef("rocket", "রকেট", "Rocket", "R", 0xFF8C3494, listOf("rocket", "রকেট", "dbbl")),
        AccountDef("upay", "উপায়", "Upay", "U", 0xFF00A651, listOf("upay", "উপায়", "উপায়")),
        AccountDef("bank", "ব্যাংক", "Bank", "B", 0xFF0A84FF, listOf("bank", "ব্যাংক", "ব্যাংকে", "card", "atm", "visa", "mastercard")),
        AccountDef("personal", "পার্সোনাল ওয়ালেট", "Personal Wallet", "P", 0xFF5E5CE6, listOf("personal wallet", "personal", "পার্সোনাল"))
    )

    val THEMES = listOf(
        ThemePreset("liquid", "iOS Liquid", "iOS Liquid", 0xFF0A84FF, 0xFFBF5AF2, 0xFF7DD3FC, 0xFFC4B5FD, 0xFFFBCFE8),
        ThemePreset("emerald", "পান্না", "Emerald", 0xFF059669, 0xFF34D399, 0xFF6EE7B7, 0xFFA7F3D0, 0xFF99F6E4),
        ThemePreset("violet", "বেগুনি", "Violet", 0xFF7C3AED, 0xFFE879F9, 0xFFC4B5FD, 0xFFF0ABFC, 0xFFA5B4FC),
        ThemePreset("sunset", "সূর্যাস্ত", "Sunset", 0xFFF97316, 0xFFF43F5E, 0xFFFDBA74, 0xFFFDA4AF, 0xFFFDE68A),
        ThemePreset("rose", "গোলাপি", "Rose", 0xFFE11D63, 0xFFFB7185, 0xFFF9A8D4, 0xFFFDA4AF, 0xFFFBCFE8),
        ThemePreset("ocean", "সমুদ্র", "Ocean", 0xFF0D9488, 0xFF22D3EE, 0xFF5EEAD4, 0xFF67E8F9, 0xFFA5F3FC),
        ThemePreset("indigo", "ইন্ডিগো", "Indigo", 0xFF4338CA, 0xFF818CF8, 0xFFA5B4FC, 0xFF93C5FD, 0xFFC4B5FD),
        ThemePreset("gold", "সোনালি", "Golden", 0xFFD97706, 0xFFEAB308, 0xFFFCD34D, 0xFFFDE68A, 0xFFFDBA74),
        ThemePreset("crimson", "লাল", "Crimson", 0xFFDC2626, 0xFFFB923C, 0xFFFCA5A5, 0xFFFDBA74, 0xFFFECDD3),
        ThemePreset("graphite", "গ্রাফাইট", "Graphite", 0xFF334155, 0xFF64748B, 0xFFCBD5E1, 0xFFA5B4FC, 0xFFE2E8F0),
        ThemePreset("mint", "মিন্ট", "Mint Fresh", 0xFF0D9488, 0xFF84CC16, 0xFF99F6E4, 0xFFD9F99D, 0xFFA7F3D0),
        ThemePreset("royal", "রয়্যাল", "Royal Night", 0xFF312E81, 0xFFC026D3, 0xFFA5B4FC, 0xFFF0ABFC, 0xFF93C5FD)
    )

    val QUICK_PRESETS = listOf(
        QuickPreset("চা", "Tea", 20.0, "bazar"),
        QuickPreset("রিকশা", "Rickshaw", 50.0, "transport"),
        QuickPreset("লাঞ্চ", "Lunch", 150.0, "bazar"),
        QuickPreset("মোবাইল রিচার্জ", "Recharge", 100.0, "mobile"),
        QuickPreset("বাজার", "Groceries", 500.0, "bazar"),
        QuickPreset("বাস ভাড়া", "Bus Fare", 60.0, "transport")
    )

    val ACCENT_OPTIONS = listOf(
        "", "#0A84FF", "#059669", "#7C3AED", "#F97316", "#E11D63", "#0D9488", "#D97706", "#DC2626"
    )

    fun detectAccountId(note: String, allAccounts: List<AccountDef>): String? {
        val lower = note.lowercase(Locale.ROOT)
        if (lower.isBlank()) return null
        for (acc in allAccounts) {
            if (acc.id == "cash") continue
            if (acc.keys.any { key -> lower.contains(key.lowercase(Locale.ROOT)) }) {
                return acc.id
            }
        }
        val cashAcc = allAccounts.firstOrNull { it.id == "cash" }
        if (cashAcc != null && cashAcc.keys.any { lower.contains(it.lowercase(Locale.ROOT)) }) {
            return "cash"
        }
        return null
    }
}

fun newUid(): String = UUID.randomUUID().toString().replace("-", "").take(14)

fun hashPin(pin: String): String {
    var h = 0
    val s = "khoroch:$pin"
    for (ch in s) {
        h = ((h shl 5) - h + ch.code)
    }
    return "h$h"
}

fun todayIso(): String = formatIso(Date())

fun formatIso(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

fun currentTimeHHmm(): String = SimpleDateFormat("HH:mm", Locale.US).format(Date())

fun parseIso(dateStr: String): Date {
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateStr) ?: Date()
    } catch (_: Exception) {
        Date()
    }
}

fun addDaysIso(dateStr: String, days: Int): String {
    val cal = Calendar.getInstance()
    cal.time = parseIso(dateStr)
    cal.add(Calendar.DAY_OF_MONTH, days)
    return formatIso(cal.time)
}

fun advanceDateIso(dateStr: String, freq: String): String {
    val cal = Calendar.getInstance()
    cal.time = parseIso(dateStr)
    when (freq) {
        "daily" -> cal.add(Calendar.DAY_OF_MONTH, 1)
        "weekly" -> cal.add(Calendar.DAY_OF_MONTH, 7)
        "yearly" -> cal.add(Calendar.YEAR, 1)
        else -> cal.add(Calendar.MONTH, 1)
    }
    return formatIso(cal.time)
}

fun monthKeyOf(dateStr: String): String = if (dateStr.length >= 7) dateStr.substring(0, 7) else todayIso().substring(0, 7)

fun daysInMonth(ym: String): Int {
    val parts = ym.split("-")
    val cal = Calendar.getInstance()
    cal.set(Calendar.YEAR, parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR))
    cal.set(Calendar.MONTH, (parts.getOrNull(1)?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

fun weekRangeIso(weekStartDay: Int, offsetWeeks: Int = 0): Pair<String, String> {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val currentDow = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
    val targetDow = ((weekStartDay - 1) % 7 + 7) % 7
    val diff = (currentDow - targetDow + 7) % 7
    cal.add(Calendar.DAY_OF_MONTH, -diff + offsetWeeks * 7)
    val from = formatIso(cal.time)
    cal.add(Calendar.DAY_OF_MONTH, 6)
    val to = formatIso(cal.time)
    return from to to
}

fun monthStartIso(offsetMonths: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, offsetMonths)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return formatIso(cal.time)
}

fun monthEndIso(offsetMonths: Int = 0): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, offsetMonths)
    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
    return formatIso(cal.time)
}

fun walletBalance(accountId: String, txs: List<TransactionItem>, opening: Map<String, Double>): Double {
    var bal = opening[accountId] ?: 0.0
    for (tx in txs) {
        when (tx.type) {
            TxType.INCOME -> if (tx.account == accountId) bal += tx.amount
            TxType.EXPENSE -> if (tx.account == accountId) bal -= tx.amount
            TxType.TRANSFER -> {
                if (tx.account == accountId) bal -= tx.amount
                if (tx.toAccount == accountId) bal += tx.amount
            }
        }
    }
    return bal
}
