package com.example.ui.i18n

import com.example.data.AppSettings
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.addDaysIso
import com.example.data.monthKeyOf
import com.example.data.parseIso
import com.example.data.todayIso
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val BN_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
val MONTHS_BN = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
val MONTHS_EN = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
val DAYS_BN = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
val DAYS_EN = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

fun tr(lang: String, bn: String, en: String): String = if (lang == "bn") bn else en

fun toBnDigits(s: String, enabled: Boolean): String {
    if (!enabled) return s
    return buildString(s.length) {
        for (ch in s) {
            if (ch in '0'..'9') append(BN_DIGITS[ch - '0']) else append(ch)
        }
    }
}

fun fmtNum(n: Int, settings: AppSettings): String = toBnDigits(n.toString(), settings.bnDigits)

fun fmtMoney(
    amount: Double,
    settings: AppSettings,
    showSign: Boolean = false,
    forceReveal: Boolean = false
): String {
    if (settings.hideBalance && !forceReveal) return "${settings.currency}••••"
    val neg = amount < 0
    val absVal = abs(amount)
    val pattern = if (absVal % 1.0 == 0.0) "#,##0" else "#,##0.##"
    val locale = if (settings.numberFormat == "us") Locale.US else Locale("en", "IN")
    val formatted = try {
        val raw = if (settings.numberFormat == "in") {
            formatIndian(absVal)
        } else {
            DecimalFormat(pattern, DecimalFormatSymbols(locale)).format(absVal)
        }
        raw
    } catch (_: Exception) {
        DecimalFormat(pattern, DecimalFormatSymbols(Locale.US)).format(absVal)
    }
    val digits = toBnDigits(formatted, settings.bnDigits)
    val prefix = when {
        neg -> "−"
        showSign -> "+"
        else -> ""
    }
    return "$prefix${settings.currency}$digits"
}

private fun formatIndian(value: Double): String {
    val rounded = (value * 100.0).roundToInt() / 100.0
    val whole = rounded.toLong()
    val frac = rounded - whole
    val s = whole.toString()
    val grouped = if (s.length <= 3) {
        s
    } else {
        val last3 = s.takeLast(3)
        val rest = s.dropLast(3)
        val chunks = mutableListOf<String>()
        var idx = rest.length
        while (idx > 0) {
            val start = max(0, idx - 2)
            chunks.add(0, rest.substring(start, idx))
            idx = start
        }
        chunks.joinToString(",") + "," + last3
    }
    return if (frac > 0.001) {
        val fracStr = String.format(Locale.US, "%.2f", frac).substring(1).trimEnd('0')
        if (fracStr == ".") grouped else grouped + fracStr
    } else {
        grouped
    }
}

fun monthLabel(ym: String, settings: AppSettings): String {
    val parts = ym.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val m = ((parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1).coerceIn(0, 11)
    val mName = if (settings.lang == "bn") MONTHS_BN[m] else MONTHS_EN[m]
    return "$mName ${fmtNum(y, settings)}"
}

fun formatDateLabel(dateStr: String, settings: AppSettings): String {
    val today = todayIso()
    if (dateStr == today) return tr(settings.lang, "আজ", "Today")
    if (dateStr == addDaysIso(today, -1)) return tr(settings.lang, "গতকাল", "Yesterday")
    val cal = Calendar.getInstance().apply { time = parseIso(dateStr) }
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = cal.get(Calendar.MONTH)
    val year = cal.get(Calendar.YEAR)
    return when (settings.dateFormat) {
        "iso" -> toBnDigits(dateStr, settings.bnDigits)
        "mdy" -> toBnDigits(String.format(Locale.US, "%02d/%02d/%04d", month + 1, day, year), settings.bnDigits)
        "long" -> {
            val mName = if (settings.lang == "bn") MONTHS_BN[month] else MONTHS_EN[month]
            "${fmtNum(day, settings)} $mName, ${fmtNum(year, settings)}"
        }
        else -> {
            val mName = if (settings.lang == "bn") MONTHS_BN[month] else MONTHS_EN[month].take(3)
            "${fmtNum(day, settings)} $mName, ${fmtNum(year, settings)}"
        }
    }
}

fun formatTimeLabel(timeHHmm: String, settings: AppSettings): String {
    if (timeHHmm.isBlank() || !timeHHmm.contains(":")) return ""
    val parts = timeHHmm.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: return ""
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return if (settings.timeFormat == "24") {
        toBnDigits(String.format(Locale.US, "%02d:%02d", h, m), settings.bnDigits)
    } else {
        val h12 = if (h % 12 == 0) 12 else h % 12
        val suffix = if (h >= 12) tr(settings.lang, "বিকাল/রাত", "PM") else tr(settings.lang, "সকাল", "AM")
        "${toBnDigits(String.format(Locale.US, "%d:%02d", h12, m), settings.bnDigits)} $suffix"
    }
}

fun greetingHeader(settings: AppSettings): String {
    val cal = Calendar.getInstance()
    val h = cal.get(Calendar.HOUR_OF_DAY)
    val greet = when {
        h < 5 -> tr(settings.lang, "শুভ রাত্রি", "Good night")
        h < 12 -> tr(settings.lang, "শুভ সকাল", "Good morning")
        h < 17 -> tr(settings.lang, "শুভ দুপুর", "Good afternoon")
        h < 20 -> tr(settings.lang, "শুভ সন্ধ্যা", "Good evening")
        else -> tr(settings.lang, "শুভ রাত্রি", "Good night")
    }
    val namePart = if (settings.name.isNotBlank()) ", ${settings.name}" else ""
    val dow = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val dayName = if (settings.lang == "bn") DAYS_BN[dow] else DAYS_EN[dow]
    val mName = if (settings.lang == "bn") MONTHS_BN[cal.get(Calendar.MONTH)] else MONTHS_EN[cal.get(Calendar.MONTH)].take(3)
    return "$greet$namePart · $dayName, ${fmtNum(cal.get(Calendar.DAY_OF_MONTH), settings)} $mName ${fmtNum(cal.get(Calendar.YEAR), settings)}"
}

fun computeFinancialScore(txs: List<TransactionItem>, settings: AppSettings): Pair<Int, String> {
    val ym = todayIso().substring(0, 7)
    val monthTxs = txs.filter { monthKeyOf(it.date) == ym }
    if (monthTxs.isEmpty()) return 0 to tr(settings.lang, "হিসাব শুরু করুন", "Start tracking")
    val inc = monthTxs.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val exp = monthTxs.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    var score = 50.0
    if (inc > 0) score += ((inc - exp) / inc * 60.0).coerceIn(-30.0, 30.0)
    if (settings.budget > 0) score += if (exp <= settings.budget) 15.0 else -15.0
    val days = monthTxs.map { it.date }.toSet().size
    score += min(10, days)
    val finalScore = score.roundToInt().coerceIn(0, 100)
    val label = when {
        finalScore >= 80 -> tr(settings.lang, "দারুণ চলছে", "Excellent")
        finalScore >= 60 -> tr(settings.lang, "ভালো চলছে", "Good")
        finalScore >= 40 -> tr(settings.lang, "মোটামুটি", "Fair")
        else -> tr(settings.lang, "খরচ কমানো দরকার", "Needs attention")
    }
    return finalScore to label
}

fun computeStreak(txs: List<TransactionItem>): Int {
    val days = txs.map { it.date }.toSet()
    var streak = 0
    var d = todayIso()
    if (!days.contains(d)) d = addDaysIso(d, -1)
    while (days.contains(d)) {
        streak++
        d = addDaysIso(d, -1)
    }
    return streak
}

fun amountInWords(amount: Long, lang: String): String {
    if (amount <= 0L) return if (lang == "bn") "শূন্য টাকা মাত্র" else "Zero taka only"
    if (lang == "bn") {
        val ones = arrayOf(
            "", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
            "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "ঊনিশ", "বিশ",
            "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আঠাশ", "ঊনত্রিশ", "ত্রিশ",
            "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ", "চল্লিশ",
            "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ", "পঞ্চাশ",
            "একান্ন", "বাহান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট", "ষাট",
            "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি", "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর", "সত্তর",
            "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর", "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি", "আশি",
            "একাশি", "বিরাশি", "তিরাশি", "চুরাশি", "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই", "নব্বই",
            "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই", "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
        )
        val sb = StringBuilder()
        val crore = amount / 10_000_000L
        val lakh = (amount % 10_000_000L) / 100_000L
        val thou = (amount % 100_000L) / 1_000L
        val hund = (amount % 1_000L) / 100L
        val rest = (amount % 100L).toInt()
        if (crore > 0) sb.append(amountInWords(crore, "bn").removeSuffix(" টাকা মাত্র")).append(" কোটি ")
        if (lakh > 0) sb.append(ones[lakh.toInt().coerceIn(0, 99)]).append(" লাখ ")
        if (thou > 0) sb.append(ones[thou.toInt().coerceIn(0, 99)]).append(" হাজার ")
        if (hund > 0) sb.append(ones[hund.toInt().coerceIn(0, 99)]).append(" শ ")
        if (rest > 0) sb.append(ones[rest.coerceIn(0, 99)]).append(" ")
        return sb.toString().trim() + " টাকা মাত্র"
    } else {
        val ones = arrayOf("", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen")
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        fun two(x: Int): String = if (x < 20) ones[x] else tens[x / 10] + if (x % 10 > 0) " ${ones[x % 10]}" else ""
        fun three(x: Int): String = buildString {
            if (x / 100 > 0) append("${ones[x / 100]} Hundred ")
            if (x % 100 > 0) append(two(x % 100))
        }.trim()
        val crore = amount / 10_000_000L
        val lakh = (amount % 10_000_000L) / 100_000L
        val thou = (amount % 100_000L) / 1_000L
        val rest = (amount % 1_000L).toInt()
        val sb = StringBuilder()
        if (crore > 0) sb.append(three(crore.toInt().coerceIn(0, 999))).append(" Crore ")
        if (lakh > 0) sb.append(two(lakh.toInt().coerceIn(0, 99))).append(" Lakh ")
        if (thou > 0) sb.append(two(thou.toInt().coerceIn(0, 99))).append(" Thousand ")
        if (rest > 0) sb.append(three(rest))
        return sb.toString().trim() + " taka only"
    }
}
