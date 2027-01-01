package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuiltInData
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.currentTimeHHmm
import com.example.data.newUid
import com.example.data.parseIso
import com.example.data.todayIso
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.PillChip
import com.example.ui.components.SegmentedPillRow
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.formatTimeLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.SheetPrefill
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    state: KhorochUiState,
    editingTx: TransactionItem?,
    prefill: SheetPrefill?,
    onDismiss: () -> Unit,
    onSave: (TransactionItem) -> Unit,
    onDelete: (TransactionItem) -> Unit,
    onDuplicate: (TransactionItem) -> Unit,
    onAddCustomCategory: (TxType, String) -> Unit
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var txType by remember(editingTx?.id, prefill) {
        mutableStateOf(editingTx?.type ?: prefill?.type ?: TxType.EXPENSE)
    }
    var amountText by remember(editingTx?.id, prefill) {
        mutableStateOf(
            when {
                editingTx != null -> if (editingTx.amount % 1.0 == 0.0) editingTx.amount.toLong().toString() else editingTx.amount.toString()
                prefill?.amount != null -> if (prefill.amount % 1.0 == 0.0) prefill.amount.toLong().toString() else prefill.amount.toString()
                else -> ""
            }
        )
    }
    var categoryId by remember(editingTx?.id, prefill) {
        mutableStateOf(
            editingTx?.category ?: prefill?.category
                ?: if (txType == TxType.INCOME) BuiltInData.INCOME_CATEGORIES.first().id
                else BuiltInData.EXPENSE_CATEGORIES.first().id
        )
    }
    var accountId by remember(editingTx?.id, prefill) {
        mutableStateOf(editingTx?.account ?: s.defaultWallet.ifBlank { "cash" })
    }
    var toAccountId by remember(editingTx?.id, prefill) {
        mutableStateOf(editingTx?.toAccount ?: if (accountId == "bkash") "cash" else "bkash")
    }
    var note by remember(editingTx?.id, prefill) { mutableStateOf(editingTx?.note ?: prefill?.note ?: "") }
    var personal by remember(editingTx?.id) { mutableStateOf(editingTx?.personal ?: "") }
    var tagsText by remember(editingTx?.id) { mutableStateOf(editingTx?.tags?.joinToString(", ") ?: "") }
    var dateIso by remember(editingTx?.id) { mutableStateOf(editingTx?.date ?: todayIso()) }
    var timeStr by remember(editingTx?.id) { mutableStateOf(editingTx?.time ?: currentTimeHHmm()) }
    var detectedAccId by remember { mutableStateOf<String?>(null) }
    var customCatDraft by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.solid,
        contentColor = p.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when {
                    editingTx != null && txType == TxType.TRANSFER -> tr(lang, "ট্রান্সফার বদলান", "Edit Transfer")
                    editingTx != null -> tr(lang, "হিসাব বদলান", "Edit Entry")
                    txType == TxType.INCOME -> tr(lang, "লাভ / আয় যোগ করুন", "Add Income")
                    txType == TxType.TRANSFER -> tr(lang, "ওয়ালেট ট্রান্সফার", "Wallet Transfer")
                    else -> tr(lang, "খরচ যোগ করুন", "Add Expense")
                },
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // TYPE SEGMENT
            SegmentedPillRow(
                items = listOf(
                    TxType.EXPENSE.raw to tr(lang, "খরচ", "Expense"),
                    TxType.INCOME.raw to tr(lang, "লাভ", "Income"),
                    TxType.TRANSFER.raw to tr(lang, "ট্রান্সফার", "Transfer")
                ),
                selectedKey = txType.raw,
                onSelect = { raw ->
                    val next = TxType.fromRaw(raw)
                    txType = next
                    if (next == TxType.INCOME) categoryId = state.incomeCategories.first().id
                    else if (next == TxType.EXPENSE) categoryId = state.expenseCategories.first().id
                }
            )

            // BIG AMOUNT INPUT
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.currency.trim(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.accent
                )
                TextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = "" },
                    placeholder = {
                        Text(
                            "0",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.faint,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    textStyle = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.text,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum"
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth(0.7f).testTag("sheet_amount_input")
                )
            }

            // LIVE SMART DETECTION HINT
            if (detectedAccId != null) {
                val acc = state.accountOf(detectedAccId!!)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(999.dp))
                        .background(p.accent.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${tr(lang, "নোট থেকে বোঝা গেছে:", "Detected from note:")} ${acc.name(lang)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = p.accent
                    )
                }
            }

            if (errorMsg.isNotEmpty()) {
                Text(
                    errorMsg,
                    style = MaterialTheme.typography.labelMedium,
                    color = p.red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // NOTE INPUT (triggers smart payment detection!)
            OutlinedTextField(
                value = note,
                onValueChange = { text ->
                    note = text
                    val detected = BuiltInData.detectAccountId(text, state.allAccounts)
                    if (detected != null) {
                        accountId = detected
                        detectedAccId = detected
                    } else {
                        detectedAccId = null
                    }
                },
                label = { Text(tr(lang, "নোট / বিবরণ", "Description / Note")) },
                placeholder = {
                    Text(
                        when (txType) {
                            TxType.INCOME -> tr(lang, "যেমন: বেতন bank-এ এসেছে", "e.g. Salary received in bank")
                            TxType.TRANSFER -> tr(lang, "যেমন: bkash থেকে cash", "e.g. bKash to cash")
                            TxType.EXPENSE -> tr(lang, "যেমন: বাজার bkash দিয়ে", "e.g. Groceries via bKash")
                        }
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("sheet_note_input")
            )

            // CATEGORY OR TO-WALLET
            if (txType == TxType.TRANSFER) {
                Text(tr(lang, "যে ওয়ালেটে যাবে", "To Wallet"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.allAccounts.forEach { acc ->
                        PillChip(
                            label = acc.name(lang),
                            selected = toAccountId == acc.id,
                            dotColor = Color(acc.colorHex),
                            onClick = { toAccountId = acc.id }
                        )
                    }
                }
            } else {
                Text(tr(lang, "খাত", "Category"), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.muted)
                val catList = if (txType == TxType.INCOME) state.incomeCategories else state.expenseCategories
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    catList.forEach { cat ->
                        PillChip(
                            label = cat.name(lang),
                            selected = categoryId == cat.id,
                            dotColor = Color(cat.colorHex),
                            onClick = { categoryId = cat.id }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customCatDraft,
                        onValueChange = { customCatDraft = it },
                        label = { Text(tr(lang, "নতুন খাতের নাম", "Custom category")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    PillChip(
                        label = "+ ${tr(lang, "খাত", "Add")}",
                        selected = false,
                        onClick = {
                            if (customCatDraft.isNotBlank()) {
                                onAddCustomCategory(txType, customCatDraft.trim())
                                customCatDraft = ""
                            }
                        }
                    )
                }
            }

            // ACCOUNT / PAYMENT METHOD
            Text(
                if (txType == TxType.TRANSFER) tr(lang, "যে ওয়ালেট থেকে", "From Wallet") else tr(lang, "পেমেন্ট মেথড / ওয়ালেট", "Payment Method / Wallet"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = p.muted
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.allAccounts.forEach { acc ->
                    PillChip(
                        label = acc.name(lang),
                        selected = accountId == acc.id,
                        dotColor = Color(acc.colorHex),
                        onClick = { accountId = acc.id; detectedAccId = null }
                    )
                }
            }

            // DATE & TIME
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    radiusDp = 16,
                    contentPadding = PaddingValues(12.dp),
                    onClick = {
                        val cal = Calendar.getInstance().apply { time = parseIso(dateIso) }
                        DatePickerDialog(context, { _, y, m, d ->
                            dateIso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(tr(lang, "তারিখ", "Date"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                            Text(formatDateLabel(dateIso, s), style = MaterialTheme.typography.labelLarge, color = p.text)
                        }
                    }
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    radiusDp = 16,
                    contentPadding = PaddingValues(12.dp),
                    onClick = {
                        val parts = timeStr.split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull() ?: 12
                        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        TimePickerDialog(context, { _, nh, nm ->
                            timeStr = String.format(Locale.US, "%02d:%02d", nh, nm)
                        }, h, m, s.timeFormat == "24").show()
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(tr(lang, "সময়", "Time"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                            Text(formatTimeLabel(timeStr, s).ifBlank { timeStr }, style = MaterialTheme.typography.labelLarge, color = p.text)
                        }
                    }
                }
            }

            // TAGS & PERSONAL NOTE
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text(tr(lang, "ট্যাগ (কমা দিয়ে)", "Tags (comma separated)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = personal,
                onValueChange = { personal = it },
                label = { Text(tr(lang, "ব্যক্তিগত নোট", "Personal Note")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // ACTIONS
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (editingTx != null) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.red.copy(alpha = 0.14f))
                            .clickable { onDelete(editingTx) }
                            .testTag("sheet_delete_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = tr(lang, "মুছুন", "Delete"), tint = p.red)
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.glass2)
                            .border(1.dp, p.hair, RoundedCornerShape(999.dp))
                            .clickable { onDuplicate(editingTx) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = tr(lang, "কপি", "Duplicate"), tint = p.accent)
                    }
                }
                GradientPrimaryButton(
                    text = tr(lang, "সেভ করুন", "Save"),
                    testTag = "sheet_save_button",
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) {
                            errorMsg = tr(lang, "টাকার পরিমাণ দিন", "Please enter a valid amount")
                            return@GradientPrimaryButton
                        }
                        if (txType == TxType.TRANSFER && accountId == toAccountId) {
                            errorMsg = tr(lang, "দুটি আলাদা ওয়ালেট বাছুন", "Choose two different wallets")
                            return@GradientPrimaryButton
                        }
                        val tags = tagsText.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }.take(8)
                        val item = TransactionItem(
                            id = editingTx?.id ?: newUid(),
                            type = txType,
                            amount = (amt * 100.0).toLong() / 100.0,
                            category = if (txType == TxType.TRANSFER) "transfer" else categoryId,
                            account = accountId,
                            toAccount = if (txType == TxType.TRANSFER) toAccountId else null,
                            note = note.trim(),
                            personal = personal.trim(),
                            tags = tags,
                            date = dateIso,
                            time = timeStr,
                            photoUri = editingTx?.photoUri ?: "",
                            createdAt = editingTx?.createdAt ?: System.currentTimeMillis()
                        )
                        onSave(item)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
