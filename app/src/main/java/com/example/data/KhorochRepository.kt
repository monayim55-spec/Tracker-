package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

class KhorochRepository(private val dao: KhorochDao) {

    val transactions: Flow<List<TransactionItem>> =
        dao.observeTransactions().map { list -> list.map { it.toDomain() } }

    val trash: Flow<List<TransactionItem>> =
        dao.observeTrash().map { list -> list.map { it.toDomain() } }

    val smartItems: Flow<List<SmartItem>> =
        dao.observeSmartItems().map { list -> list.map { it.toDomain() } }

    val customCategories: Flow<List<CategoryDef>> =
        dao.observeCustomCategories().map { list ->
            list.map {
                CategoryDef(
                    id = it.id,
                    type = TxType.fromRaw(it.type),
                    bn = it.name,
                    en = it.name,
                    colorHex = it.colorHex,
                    iconKey = it.iconKey,
                    isCustom = true
                )
            }
        }

    val customWallets: Flow<List<AccountDef>> =
        dao.observeCustomWallets().map { list ->
            list.map {
                AccountDef(
                    id = it.id,
                    bn = it.name,
                    en = it.name,
                    short = it.shortLabel,
                    colorHex = it.colorHex,
                    keys = listOf(it.name.lowercase(Locale.ROOT)),
                    isCustom = true
                )
            }
        }

    val settings: Flow<AppSettings> =
        dao.observeSettings().map { entity ->
            entity?.let { parseSettingsJson(it.payloadJson) } ?: AppSettings()
        }

    suspend fun saveTransaction(tx: TransactionItem) {
        dao.upsertTransaction(tx.toEntity())
    }

    suspend fun moveToTrash(items: List<TransactionItem>) {
        if (items.isEmpty()) return
        val now = System.currentTimeMillis()
        dao.upsertTrash(items.map { it.toTrashEntity(now) })
        dao.deleteTransactionsByIds(items.map { it.id })
    }

    suspend fun restoreFromTrash(items: List<TransactionItem>) {
        if (items.isEmpty()) return
        dao.upsertTransactions(items.map { it.toEntity() })
        dao.deleteTrashByIds(items.map { it.id })
    }

    suspend fun deleteTrashForever(id: String) {
        dao.deleteTrashById(id)
    }

    suspend fun saveSmartItem(item: SmartItem) {
        dao.upsertSmartItem(item.toEntity())
    }

    suspend fun deleteSmartItem(id: String) {
        dao.deleteSmartItem(id)
    }

    suspend fun addCustomCategory(cat: CategoryDef) {
        dao.upsertCustomCategory(
            CustomCategoryEntity(
                id = cat.id,
                type = cat.type.raw,
                name = cat.en,
                colorHex = cat.colorHex,
                iconKey = cat.iconKey
            )
        )
    }

    suspend fun addCustomWallet(wallet: AccountDef) {
        dao.upsertCustomWallet(
            CustomWalletEntity(
                id = wallet.id,
                name = wallet.en,
                shortLabel = wallet.short,
                colorHex = wallet.colorHex
            )
        )
    }

    suspend fun saveSettings(settings: AppSettings) {
        dao.upsertSettings(SettingsEntity(id = 1, payloadJson = serializeSettingsJson(settings)))
    }

    suspend fun loadDemoData() {
        val today = todayIso()
        val now = System.currentTimeMillis()
        val entries = listOf(
            Triple(24, TxType.INCOME, 45000.0) to Triple("salary", "bank", "বেতন bank"),
            Triple(23, TxType.EXPENSE, 8500.0) to Triple("rent", "cash", "বাসা ভাড়া"),
            Triple(22, TxType.EXPENSE, 2400.0) to Triple("bazar", "bkash", "সাপ্তাহিক বাজার bkash"),
            Triple(21, TxType.EXPENSE, 1200.0) to Triple("bill", "nagad", "বিদ্যুৎ বিল nagad"),
            Triple(19, TxType.EXPENSE, 650.0) to Triple("transport", "cash", "যাতায়াত"),
            Triple(17, TxType.INCOME, 6000.0) to Triple("freelance", "bkash", "ফ্রিল্যান্সিং bkash"),
            Triple(15, TxType.EXPENSE, 1800.0) to Triple("shopping", "bkash", "কেনাকাটা bkash"),
            Triple(13, TxType.EXPENSE, 950.0) to Triple("bazar", "cash", "বাজার"),
            Triple(11, TxType.EXPENSE, 300.0) to Triple("mobile", "nagad", "মোবাইল রিচার্জ nagad"),
            Triple(9, TxType.EXPENSE, 1400.0) to Triple("health", "cash", "ওষুধ"),
            Triple(7, TxType.EXPENSE, 720.0) to Triple("bazar", "bkash", "বাজার bkash"),
            Triple(5, TxType.INCOME, 3500.0) to Triple("profit", "cash", "ব্যবসার লাভ"),
            Triple(4, TxType.EXPENSE, 480.0) to Triple("transport", "cash", "রিকশা ও বাস"),
            Triple(3, TxType.EXPENSE, 550.0) to Triple("education", "rocket", "বই কেনা rocket"),
            Triple(2, TxType.EXPENSE, 260.0) to Triple("bazar", "cash", "চা-নাস্তা"),
            Triple(1, TxType.EXPENSE, 390.0) to Triple("bazar", "nagad", "লাঞ্চ nagad"),
            Triple(0, TxType.EXPENSE, 120.0) to Triple("bazar", "cash", "চা")
        )
        val entities = entries.mapIndexed { idx, (left, right) ->
            TransactionEntity(
                id = "demo_${idx}_${now}",
                type = left.second.raw,
                amount = left.third,
                category = right.first,
                account = right.second,
                toAccount = null,
                note = "${right.third} (Demo)",
                personal = "",
                tagsCsv = "demo",
                date = addDaysIso(today, -left.first),
                time = if (idx % 2 == 0) "10:30" else "18:15",
                photoUri = "",
                createdAt = now + idx
            )
        }
        dao.upsertTransactions(entities)
    }

    suspend fun clearAllUserData(resetSettings: Boolean = false) {
        dao.clearTransactions()
        dao.clearTrash()
        dao.clearSmartItems()
        if (resetSettings) {
            dao.clearCustomCategories()
            dao.clearCustomWallets()
            saveSettings(AppSettings(onboarded = true))
        }
    }

    suspend fun processDueRecurring(): Int {
        val today = todayIso()
        val smart = dao.getSmartItemsOnce()
        val due = smart.filter {
            (it.kind == "recurring" || it.kind == "subscription") && it.active && it.nextDate <= today
        }
        if (due.isEmpty()) return 0
        val newTxs = mutableListOf<TransactionEntity>()
        val updatedSmart = mutableListOf<SmartItemEntity>()
        val now = System.currentTimeMillis()
        due.forEachIndexed { idx, item ->
            newTxs += TransactionEntity(
                id = newUid(),
                type = item.type,
                amount = item.amount,
                category = item.category,
                account = item.account,
                toAccount = null,
                note = item.name,
                personal = "",
                tagsCsv = item.kind,
                date = today,
                time = currentTimeHHmm(),
                photoUri = "",
                createdAt = now + idx
            )
            updatedSmart += item.copy(nextDate = advanceDateIso(item.nextDate, item.frequency))
        }
        dao.upsertTransactions(newTxs)
        dao.upsertSmartItems(updatedSmart)
        return due.size
    }

    suspend fun buildBackupJson(): String = withContext(Dispatchers.IO) {
        val settingsEntity = dao.getSettingsOnce()
        val settingsObj = settingsEntity?.let {
            try { JSONObject(it.payloadJson) } catch (_: Exception) { JSONObject() }
        } ?: JSONObject()
        val txs = dao.getTransactionsOnce()
        val smart = dao.getSmartItemsOnce()
        val customCats = dao.getCustomCategoriesOnce()
        val customWallets = dao.getCustomWalletsOnce()

        val root = JSONObject().apply {
            put("app", "khoroch-tracker")
            put("version", 2)
            put("exportedAt", todayIso())
            put("settings", settingsObj)
            put("txs", JSONArray().apply {
                txs.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("type", t.type)
                        put("amount", t.amount)
                        put("category", t.category)
                        put("account", t.account)
                        put("toAccount", t.toAccount ?: JSONObject.NULL)
                        put("note", t.note)
                        put("personal", t.personal)
                        put("tags", JSONArray(t.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }))
                        put("date", t.date)
                        put("time", t.time)
                        put("createdAt", t.createdAt)
                    })
                }
            })
            put("smart", JSONArray().apply {
                smart.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("kind", s.kind)
                        put("name", s.name)
                        put("amount", s.amount)
                        put("type", s.type)
                        put("direction", s.direction)
                        put("frequency", s.frequency)
                        put("nextDate", s.nextDate)
                        put("account", s.account)
                        put("category", s.category)
                        put("saved", s.saved)
                        put("settled", s.settled)
                        put("active", s.active)
                    })
                }
            })
            put("customCategories", JSONArray().apply {
                customCats.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("type", c.type)
                        put("name", c.name)
                        put("colorHex", c.colorHex)
                        put("iconKey", c.iconKey)
                    })
                }
            })
            put("customWallets", JSONArray().apply {
                customWallets.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("name", w.name)
                        put("shortLabel", w.shortLabel)
                        put("colorHex", w.colorHex)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun restoreFromBackupJson(rawJson: String): Int = withContext(Dispatchers.IO) {
        val trimmed = rawJson.trim()
        val txArray: JSONArray
        var rootObj: JSONObject? = null
        if (trimmed.startsWith("[")) {
            txArray = JSONArray(trimmed)
        } else {
            val obj = JSONObject(trimmed)
            rootObj = obj
            txArray = obj.optJSONArray("txs") ?: throw IllegalArgumentException("Missing txs array")
        }

        val parsedTxs = mutableListOf<TransactionEntity>()
        for (i in 0 until txArray.length()) {
            val item = txArray.optJSONObject(i) ?: continue
            val date = item.optString("date", "")
            val amount = item.optDouble("amount", 0.0)
            if (date.isBlank() || amount <= 0.0) continue
            val tagsArr = item.optJSONArray("tags")
            val tags = buildList {
                if (tagsArr != null) {
                    for (j in 0 until tagsArr.length()) {
                        val s = tagsArr.optString(j).trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }
            val toAccRaw = if (item.isNull("toAccount")) null else item.optString("toAccount").takeIf { it.isNotBlank() }
            parsedTxs += TransactionEntity(
                id = item.optString("id").ifBlank { newUid() },
                type = TxType.fromRaw(item.optString("type")).raw,
                amount = amount,
                category = item.optString("category", "other").ifBlank { "other" },
                account = item.optString("account", "cash").ifBlank { "cash" },
                toAccount = toAccRaw,
                note = item.optString("note", ""),
                personal = item.optString("personal", ""),
                tagsCsv = tags.joinToString(","),
                date = date,
                time = item.optString("time", ""),
                photoUri = "",
                createdAt = item.optLong("createdAt", System.currentTimeMillis() + i)
            )
        }

        if (parsedTxs.isNotEmpty()) {
            dao.upsertTransactions(parsedTxs)
        }

        rootObj?.optJSONArray("customCategories")?.let { arr ->
            val cats = mutableListOf<CustomCategoryEntity>()
            for (i in 0 until arr.length()) {
                val c = arr.optJSONObject(i) ?: continue
                cats += CustomCategoryEntity(
                    id = c.optString("id").ifBlank { "custom_${newUid()}" },
                    type = TxType.fromRaw(c.optString("type")).raw,
                    name = c.optString("name", c.optString("en", "Custom")),
                    colorHex = c.optLong("colorHex", 0xFF0A84FF),
                    iconKey = c.optString("iconKey", "tag")
                )
            }
            if (cats.isNotEmpty()) dao.upsertCustomCategories(cats)
        }

        rootObj?.optJSONArray("customWallets")?.let { arr ->
            val wallets = mutableListOf<CustomWalletEntity>()
            for (i in 0 until arr.length()) {
                val w = arr.optJSONObject(i) ?: continue
                wallets += CustomWalletEntity(
                    id = w.optString("id").ifBlank { "wallet_${newUid()}" },
                    name = w.optString("name", w.optString("en", "Wallet")),
                    shortLabel = w.optString("shortLabel", "W"),
                    colorHex = w.optLong("colorHex", 0xFF0A84FF)
                )
            }
            if (wallets.isNotEmpty()) dao.upsertCustomWallets(wallets)
        }

        rootObj?.optJSONArray("smart")?.let { arr ->
            val items = mutableListOf<SmartItemEntity>()
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                items += SmartItemEntity(
                    id = s.optString("id").ifBlank { newUid() },
                    kind = s.optString("kind", "recurring"),
                    name = s.optString("name", ""),
                    amount = s.optDouble("amount", 0.0),
                    type = s.optString("type", "expense"),
                    direction = s.optString("direction", "borrowed"),
                    frequency = s.optString("frequency", "monthly"),
                    nextDate = s.optString("nextDate", todayIso()),
                    account = s.optString("account", "cash"),
                    category = s.optString("category", "other"),
                    saved = s.optDouble("saved", 0.0),
                    settled = s.optBoolean("settled", false),
                    active = s.optBoolean("active", true)
                )
            }
            if (items.isNotEmpty()) dao.upsertSmartItems(items)
        }

        rootObj?.optJSONObject("settings")?.let { sObj ->
            val current = dao.getSettingsOnce()?.let { parseSettingsJson(it.payloadJson) } ?: AppSettings()
            val imported = parseSettingsJson(sObj.toString(), fallback = current).copy(onboarded = true)
            saveSettings(imported)
        }

        parsedTxs.size
    }

    fun buildCsv(
        transactions: List<TransactionItem>,
        categories: List<CategoryDef>,
        accounts: List<AccountDef>,
        lang: String
    ): String {
        fun q(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""
        val sb = StringBuilder("\uFEFF")
        sb.appendLine("Date,Time,Type,Category,Account,To Account,Note,Personal Note,Tags,Amount")
        for (tx in transactions.sortedBy { it.date }) {
            val catName = if (tx.type == TxType.TRANSFER) {
                if (lang == "bn") "ট্রান্সফার" else "Transfer"
            } else {
                categories.firstOrNull { it.id == tx.category }?.name(lang) ?: tx.category
            }
            val accName = accounts.firstOrNull { it.id == tx.account }?.name(lang) ?: tx.account
            val toAccName = tx.toAccount?.let { id -> accounts.firstOrNull { it.id == id }?.name(lang) ?: id } ?: ""
            sb.appendLine(
                listOf(
                    tx.date,
                    tx.time,
                    tx.type.raw,
                    q(catName),
                    q(accName),
                    q(toAccName),
                    q(tx.note),
                    q(tx.personal),
                    q(tx.tags.joinToString(" ")),
                    tx.amount.toString()
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    suspend fun writePdfReport(
        outputStream: OutputStream,
        title: String,
        periodLabel: String,
        transactions: List<TransactionItem>,
        categories: List<CategoryDef>,
        accounts: List<AccountDef>,
        currency: String,
        lang: String
    ) = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = doc.startPage(pageInfo)
        var canvas: Canvas = page.canvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#0E1626")
            textSize = 20f
            isFakeBoldText = true
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#5B6B82")
            textSize = 11f
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#0E1626")
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#1E293B")
            textSize = 10f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#0A84FF")
            style = Paint.Style.FILL
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#0A9D58")
            textSize = 14f
            isFakeBoldText = true
        }
        val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#E5484D")
            textSize = 14f
            isFakeBoldText = true
        }

        val inc = transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount }
        val exp = transactions.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
        val net = inc - exp

        // Header banner
        canvas.drawRoundRect(RectF(32f, 28f, pageWidth - 32f, 88f), 14f, 14f, accentPaint)
        titlePaint.color = AndroidColor.WHITE
        canvas.drawText("Khoroch Tracker — $title", 48f, 56f, titlePaint)
        val bannerSub = Paint(subPaint).apply { color = AndroidColor.parseColor("#E0F2FE") }
        canvas.drawText("$periodLabel   •   Generated: ${todayIso()}", 48f, 75f, bannerSub)

        // Summary boxes
        var y = 108f
        val boxW = (pageWidth - 64f - 24f) / 3f
        val summaries = listOf(
            Triple("Income", "$currency${"%,.0f".format(inc)}", greenPaint),
            Triple("Expense", "$currency${"%,.0f".format(exp)}", redPaint),
            Triple("Balance", "$currency${"%,.0f".format(net)}", Paint(headingPaint).apply { textSize = 14f })
        )
        summaries.forEachIndexed { idx, (label, value, p) ->
            val left = 32f + idx * (boxW + 12f)
            canvas.drawRoundRect(RectF(left, y, left + boxW, y + 54f), 10f, 10f, boxPaint)
            canvas.drawText(label, left + 12f, y + 20f, subPaint)
            canvas.drawText(value, left + 12f, y + 41f, p)
        }
        y += 74f

        // Category breakdown bar chart
        canvas.drawText("Expense by Category", 32f, y, headingPaint)
        y += 12f
        val byCat = transactions.filter { it.type == TxType.EXPENSE }
            .groupBy { it.category }
            .mapValues { e -> e.value.sumOf { it.amount } }
            .entries.sortedByDescending { it.value }
            .take(8)
        val maxCat = max(1.0, byCat.maxOfOrNull { it.value } ?: 1.0)
        if (byCat.isEmpty()) {
            canvas.drawText("No expenses in this period.", 32f, y + 14f, subPaint)
            y += 28f
        } else {
            byCat.forEach { (catId, amt) ->
                val catName = categories.firstOrNull { it.id == catId }?.en ?: catId
                val pct = if (exp > 0) (amt / exp * 100).roundToInt() else 0
                canvas.drawText(catName.take(20), 32f, y + 12f, bodyPaint)
                val barLeft = 170f
                val barMaxW = pageWidth - 32f - barLeft - 110f
                val barW = (amt / maxCat * barMaxW).toFloat().coerceAtLeast(4f)
                canvas.drawRoundRect(RectF(barLeft, y + 3f, barLeft + barMaxW, y + 14f), 5f, 5f, boxPaint)
                canvas.drawRoundRect(RectF(barLeft, y + 3f, barLeft + barW, y + 14f), 5f, 5f, accentPaint)
                canvas.drawText("$currency${"%,.0f".format(amt)} ($pct%)", barLeft + barMaxW + 8f, y + 12f, bodyPaint)
                y += 20f
            }
        }
        y += 16f

        // Transactions table
        canvas.drawText("Transactions (${transactions.size})", 32f, y, headingPaint)
        y += 14f
        val linePaint = Paint().apply { color = AndroidColor.parseColor("#CBD5E1"); strokeWidth = 1f }
        canvas.drawLine(32f, y, pageWidth - 32f, y, linePaint)
        y += 14f

        val sortedTxs = transactions.sortedByDescending { it.date }
        for (tx in sortedTxs) {
            if (y > pageHeight - 44f) {
                doc.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = doc.startPage(pageInfo)
                canvas = page.canvas
                y = 40f
            }
            val catLabel = if (tx.type == TxType.TRANSFER) "Transfer" else categories.firstOrNull { it.id == tx.category }?.en ?: tx.category
            val accLabel = accounts.firstOrNull { it.id == tx.account }?.en ?: tx.account
            val noteLabel = (tx.note.ifBlank { catLabel }).take(28)
            canvas.drawText(tx.date, 32f, y, bodyPaint)
            canvas.drawText(noteLabel, 106f, y, bodyPaint)
            canvas.drawText(catLabel.take(16), 275f, y, subPaint)
            canvas.drawText(accLabel.take(12), 385f, y, subPaint)
            val amtPaint = Paint(bodyPaint).apply {
                color = when (tx.type) {
                    TxType.INCOME -> AndroidColor.parseColor("#0A9D58")
                    TxType.EXPENSE -> AndroidColor.parseColor("#E5484D")
                    TxType.TRANSFER -> AndroidColor.parseColor("#0A84FF")
                }
                isFakeBoldText = true
                textAlign = Paint.Align.RIGHT
            }
            val sign = when (tx.type) {
                TxType.INCOME -> "+"
                TxType.EXPENSE -> "-"
                TxType.TRANSFER -> ""
            }
            canvas.drawText("$sign$currency${"%,.0f".format(tx.amount)}", pageWidth - 32f, y, amtPaint)
            y += 16f
        }

        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }

    private fun serializeSettingsJson(s: AppSettings): String {
        val catB = JSONObject().apply { s.catBudgets.forEach { (k, v) -> put(k, v) } }
        val openB = JSONObject().apply { s.opening.forEach { (k, v) -> put(k, v) } }
        return JSONObject().apply {
            put("lang", s.lang)
            put("mode", s.mode)
            put("theme", s.theme)
            put("accentOverride", s.accentOverride)
            put("cardStyle", s.cardStyle)
            put("radius", s.radius)
            put("fontSize", s.fontSize)
            put("bold", s.bold)
            put("bnDigits", s.bnDigits)
            put("anim", s.anim)
            put("hideBalance", s.hideBalance)
            put("currency", s.currency)
            put("name", s.name)
            put("profileEmail", s.profileEmail)
            put("budget", s.budget)
            put("dailyBudget", s.dailyBudget)
            put("weeklyBudget", s.weeklyBudget)
            put("goal", s.goal)
            put("monthlyGoal", s.monthlyGoal)
            put("defaultWallet", s.defaultWallet)
            put("dateFormat", s.dateFormat)
            put("timeFormat", s.timeFormat)
            put("weekStart", s.weekStart)
            put("numberFormat", s.numberFormat)
            put("catBudgets", catB)
            put("opening", openB)
            put("dashQuick", s.dashQuick)
            put("dashChart", s.dashChart)
            put("dashAccounts", s.dashAccounts)
            put("dashInsights", s.dashInsights)
            put("dashRecent", s.dashRecent)
            put("dashCalendar", s.dashCalendar)
            put("notifDaily", s.notifDaily)
            put("notifWeekly", s.notifWeekly)
            put("notifMonthly", s.notifMonthly)
            put("notifBudget", s.notifBudget)
            put("notifUnusual", s.notifUnusual)
            put("notifGoal", s.notifGoal)
            put("widgetType", s.widgetType)
            put("widgetSize", s.widgetSize)
            put("onboarded", s.onboarded)
            put("pinHash", s.pinHash)
        }.toString()
    }

    private fun parseSettingsJson(raw: String, fallback: AppSettings = AppSettings()): AppSettings {
        return try {
            val o = JSONObject(raw)
            val catB = mutableMapOf<String, Double>()
            o.optJSONObject("catBudgets")?.let { cb ->
                cb.keys().forEach { k -> catB[k] = cb.optDouble(k, 0.0) }
            }
            val openB = mutableMapOf<String, Double>()
            o.optJSONObject("opening")?.let { ob ->
                ob.keys().forEach { k -> openB[k] = ob.optDouble(k, 0.0) }
            }
            AppSettings(
                lang = o.optString("lang", fallback.lang),
                mode = o.optString("mode", fallback.mode),
                theme = o.optString("theme", fallback.theme),
                accentOverride = o.optString("accentOverride", fallback.accentOverride),
                cardStyle = o.optString("cardStyle", fallback.cardStyle),
                radius = o.optInt("radius", fallback.radius).coerceIn(10, 36),
                fontSize = o.optInt("fontSize", fallback.fontSize).coerceIn(13, 19),
                bold = o.optBoolean("bold", fallback.bold),
                bnDigits = o.optBoolean("bnDigits", fallback.bnDigits),
                anim = o.optBoolean("anim", fallback.anim),
                hideBalance = o.optBoolean("hideBalance", fallback.hideBalance),
                currency = o.optString("currency", fallback.currency),
                name = o.optString("name", fallback.name),
                profileEmail = o.optString("profileEmail", fallback.profileEmail),
                budget = o.optDouble("budget", fallback.budget),
                dailyBudget = o.optDouble("dailyBudget", fallback.dailyBudget),
                weeklyBudget = o.optDouble("weeklyBudget", fallback.weeklyBudget),
                goal = o.optDouble("goal", fallback.goal),
                monthlyGoal = o.optDouble("monthlyGoal", fallback.monthlyGoal),
                defaultWallet = o.optString("defaultWallet", fallback.defaultWallet),
                dateFormat = o.optString("dateFormat", fallback.dateFormat),
                timeFormat = o.optString("timeFormat", fallback.timeFormat),
                weekStart = o.optInt("weekStart", fallback.weekStart),
                numberFormat = o.optString("numberFormat", fallback.numberFormat),
                catBudgets = if (catB.isEmpty()) fallback.catBudgets else catB,
                opening = if (openB.isEmpty()) fallback.opening else openB,
                dashQuick = o.optBoolean("dashQuick", fallback.dashQuick),
                dashChart = o.optBoolean("dashChart", fallback.dashChart),
                dashAccounts = o.optBoolean("dashAccounts", fallback.dashAccounts),
                dashInsights = o.optBoolean("dashInsights", fallback.dashInsights),
                dashRecent = o.optBoolean("dashRecent", fallback.dashRecent),
                dashCalendar = o.optBoolean("dashCalendar", fallback.dashCalendar),
                notifDaily = o.optBoolean("notifDaily", fallback.notifDaily),
                notifWeekly = o.optBoolean("notifWeekly", fallback.notifWeekly),
                notifMonthly = o.optBoolean("notifMonthly", fallback.notifMonthly),
                notifBudget = o.optBoolean("notifBudget", fallback.notifBudget),
                notifUnusual = o.optBoolean("notifUnusual", fallback.notifUnusual),
                notifGoal = o.optBoolean("notifGoal", fallback.notifGoal),
                widgetType = o.optString("widgetType", fallback.widgetType),
                widgetSize = o.optString("widgetSize", fallback.widgetSize),
                onboarded = o.optBoolean("onboarded", fallback.onboarded),
                pinHash = o.optString("pinHash", fallback.pinHash)
            )
        } catch (_: Exception) {
            fallback
        }
    }

    companion object {
        fun from(context: Context): KhorochRepository =
            KhorochRepository(KhorochDatabase.getInstance(context).dao())
    }
}
