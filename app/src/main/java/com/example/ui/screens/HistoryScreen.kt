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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HistSort
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.components.TransactionRow
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.KhorochViewModel
import java.util.Locale

@Composable
fun HistoryScreen(
    state: KhorochUiState,
    vm: KhorochViewModel,
    onEditTx: (String) -> Unit,
    onOpenAdd: () -> Unit,
    onOpenTrash: () -> Unit,
    bottomPadding: PaddingValues = PaddingValues(bottom = 110.dp)
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang

    var bulkMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var limit by remember { mutableIntStateOf(40) }
    var showAccountMenu by remember { mutableStateOf(false) }
    var showCatMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filtered = remember(
        state.transactions,
        state.histFilter,
        state.histAccount,
        state.histCategory,
        state.histSort,
        state.histFrom,
        state.histTo,
        state.histQuery,
        lang
    ) {
        var list = state.transactions
        if (state.histFilter != "all") list = list.filter { it.type.raw == state.histFilter }
        if (state.histAccount != "all") list = list.filter { it.account == state.histAccount || it.toAccount == state.histAccount }
        if (state.histCategory != "all") list = list.filter { it.category == state.histCategory }
        if (state.histFrom.isNotBlank()) list = list.filter { it.date >= state.histFrom }
        if (state.histTo.isNotBlank()) list = list.filter { it.date <= state.histTo }
        if (state.histQuery.isNotBlank()) {
            val q = state.histQuery.lowercase(Locale.ROOT)
            list = list.filter { tx ->
                tx.note.lowercase(Locale.ROOT).contains(q) ||
                    tx.personal.lowercase(Locale.ROOT).contains(q) ||
                    tx.tags.any { it.lowercase(Locale.ROOT).contains(q) } ||
                    state.categoryOf(tx.type, tx.category).name(lang).lowercase(Locale.ROOT).contains(q) ||
                    state.accountOf(tx.account).name(lang).lowercase(Locale.ROOT).contains(q) ||
                    tx.amount.toString().contains(q)
            }
        }
        when (state.histSort) {
            HistSort.DATE_DESC -> list.sortedWith(compareByDescending<TransactionItem> { it.date }.thenByDescending { it.createdAt })
            HistSort.DATE_ASC -> list.sortedWith(compareBy<TransactionItem> { it.date }.thenBy { it.createdAt })
            HistSort.AMT_DESC -> list.sortedByDescending { it.amount }
            HistSort.AMT_ASC -> list.sortedBy { it.amount }
        }
    }

    val totalInc = filtered.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val totalExp = filtered.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    val grouped = remember(filtered, limit) { filtered.take(limit).groupBy { it.date } }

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
        // SEARCH BOX
        item {
            val searchShape = RoundedCornerShape(999.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(p.glass)
                    .border(1.dp, p.border, searchShape)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = state.histQuery,
                    onValueChange = { vm.setHistQuery(it); limit = 40 },
                    placeholder = {
                        Text(
                            tr(lang, "নোট, খাত বা অ্যাকাউন্ট খুঁজুন…", "Search note, category or wallet…"),
                            color = p.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.faint) },
                    trailingIcon = {
                        if (state.histQuery.isNotEmpty()) {
                            IconButton(onClick = { vm.setHistQuery("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr(lang, "মুছুন", "Clear"), tint = p.muted)
                            }
                        }
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = p.text,
                        unfocusedTextColor = p.text
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("history_search_input")
                )
            }
        }

        // TYPE FILTER CHIPS
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "all" to tr(lang, "সব", "All"),
                    "expense" to tr(lang, "খরচ", "Expense"),
                    "income" to tr(lang, "লাভ", "Income"),
                    "transfer" to tr(lang, "ট্রান্সফার", "Transfer")
                ).forEach { (key, label) ->
                    PillChip(
                        label = label,
                        selected = state.histFilter == key,
                        onClick = { vm.setHistFilter(key); limit = 40 }
                    )
                }
            }
        }

        // SECONDARY FILTERS: ACCOUNT / CATEGORY / SORT / BULK / TRASH
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    val accLabel = if (state.histAccount == "all") tr(lang, "সব ওয়ালেট", "All Wallets")
                    else state.accountOf(state.histAccount).name(lang)
                    PillChip(label = accLabel, selected = state.histAccount != "all", onClick = { showAccountMenu = true })
                    DropdownMenu(expanded = showAccountMenu, onDismissRequest = { showAccountMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(tr(lang, "সব ওয়ালেট", "All Wallets")) },
                            onClick = { vm.setHistAccount("all"); showAccountMenu = false }
                        )
                        state.allAccounts.forEach { acc ->
                            DropdownMenuItem(
                                text = { Text(acc.name(lang)) },
                                onClick = { vm.setHistAccount(acc.id); showAccountMenu = false }
                            )
                        }
                    }
                }
                Box {
                    val catLabel = if (state.histCategory == "all") tr(lang, "সব খাত", "All Categories")
                    else state.allCategories.firstOrNull { it.id == state.histCategory }?.name(lang) ?: state.histCategory
                    PillChip(label = catLabel, selected = state.histCategory != "all", onClick = { showCatMenu = true })
                    DropdownMenu(expanded = showCatMenu, onDismissRequest = { showCatMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(tr(lang, "সব খাত", "All Categories")) },
                            onClick = { vm.setHistCategory("all"); showCatMenu = false }
                        )
                        state.allCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name(lang)) },
                                onClick = { vm.setHistCategory(cat.id); showCatMenu = false }
                            )
                        }
                    }
                }
                Box {
                    val sortLabel = when (state.histSort) {
                        HistSort.DATE_DESC -> tr(lang, "নতুন আগে", "Newest")
                        HistSort.DATE_ASC -> tr(lang, "পুরনো আগে", "Oldest")
                        HistSort.AMT_DESC -> tr(lang, "বড় অঙ্ক", "Highest")
                        HistSort.AMT_ASC -> tr(lang, "ছোট অঙ্ক", "Lowest")
                    }
                    PillChip(label = sortLabel, selected = state.histSort != HistSort.DATE_DESC, onClick = { showSortMenu = true })
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        listOf(
                            HistSort.DATE_DESC to tr(lang, "নতুন আগে", "Newest first"),
                            HistSort.DATE_ASC to tr(lang, "পুরনো আগে", "Oldest first"),
                            HistSort.AMT_DESC to tr(lang, "বড় অঙ্ক আগে", "Highest amount"),
                            HistSort.AMT_ASC to tr(lang, "ছোট অঙ্ক আগে", "Lowest amount")
                        ).forEach { (sort, lbl) ->
                            DropdownMenuItem(
                                text = { Text(lbl) },
                                onClick = { vm.setHistSort(sort); showSortMenu = false }
                            )
                        }
                    }
                }
                PillChip(
                    label = if (bulkMode) tr(lang, "বাছাই বন্ধ", "Done") else tr(lang, "একসাথে মুছুন", "Bulk Delete"),
                    selected = bulkMode,
                    onClick = { bulkMode = !bulkMode; selectedIds = emptySet() }
                )
                PillChip(
                    label = "${tr(lang, "মুছে ফেলা", "Trash")} (${fmtNum(state.trash.size, s)})",
                    selected = false,
                    onClick = onOpenTrash
                )
            }
        }

        // BULK ACTION BAR
        if (bulkMode) {
            item {
                GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${fmtNum(selectedIds.size, s)} ${tr(lang, "টি বাছাই করা", "selected")}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = p.text
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillChip(
                                label = tr(lang, "মুছুন", "Delete"),
                                selected = false,
                                dotColor = p.red,
                                onClick = {
                                    val toDel = state.transactions.filter { it.id in selectedIds }
                                    vm.deleteTransactions(toDel)
                                    bulkMode = false
                                    selectedIds = emptySet()
                                }
                            )
                        }
                    }
                }
            }
        }

        // SUMMARY CARD
        item {
            GlassCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "+${fmtMoney(totalInc, s)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = p.green
                        )
                        Text(tr(lang, "লাভ", "Income"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "−${fmtMoney(totalExp, s)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = p.red
                        )
                        Text(tr(lang, "খরচ", "Expense"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            fmtMoney(totalInc - totalExp, s),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = p.text
                        )
                        Text(tr(lang, "নিট", "Net"), style = MaterialTheme.typography.labelSmall, color = p.muted)
                    }
                    Text(
                        "${fmtNum(filtered.size, s)} ${tr(lang, "টি", "")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.muted
                    )
                }
                if (state.histFrom.isNotBlank() || state.histTo.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${state.histFrom} → ${state.histTo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.accent
                        )
                        Text(
                            tr(lang, "তারিখ ফিল্টার মুছুন", "Clear date"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = p.red,
                            modifier = Modifier.clickable { vm.setHistDateRange("", "") }.padding(4.dp)
                        )
                    }
                }
            }
        }

        if (grouped.isEmpty()) {
            item {
                GlassCard {
                    EmptyStateCard(
                        title = if (state.transactions.isEmpty()) tr(lang, "এখনো কোনো হিসাব নেই", "No entries yet")
                        else tr(lang, "কিছু পাওয়া যায়নি", "Nothing found"),
                        subtitle = if (state.transactions.isEmpty()) tr(lang, "প্রথম খরচ বা আয় যোগ করুন।", "Add your first transaction to see it here.")
                        else tr(lang, "খোঁজ বা ফিল্টার বদলে দেখুন।", "Try changing your search or filters."),
                        actionLabel = if (state.transactions.isEmpty()) tr(lang, "হিসাব যোগ করুন", "Add Entry") else null,
                        onAction = if (state.transactions.isEmpty()) onOpenAdd else null,
                        icon = if (state.transactions.isEmpty()) Icons.Rounded.DeleteOutline else Icons.Rounded.Search
                    )
                }
            }
        } else {
            grouped.forEach { (dateIso, items) ->
                item(key = "hdr_$dateIso") {
                    Text(
                        text = formatDateLabel(dateIso, s),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = p.muted,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    GlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        items.forEachIndexed { idx, tx ->
                            val isSelected = tx.id in selectedIds
                            TransactionRow(
                                tx = tx,
                                category = state.categoryOf(tx.type, tx.category),
                                account = state.accountOf(tx.account),
                                toAccount = tx.toAccount?.let { state.accountOf(it) },
                                settings = s,
                                onClick = {
                                    if (bulkMode) {
                                        selectedIds = if (isSelected) selectedIds - tx.id else selectedIds + tx.id
                                    } else {
                                        onEditTx(tx.id)
                                    }
                                },
                                leadingOverride = if (bulkMode) {
                                    {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) p.accent else Color.Transparent)
                                                .border(2.dp, if (isSelected) p.accent else p.faint, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                } else null
                            )
                            if (idx < items.lastIndex) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(p.hair))
                            }
                        }
                    }
                }
            }

            if (filtered.size > limit) {
                item {
                    GlassCard(
                        contentPadding = PaddingValues(vertical = 14.dp),
                        onClick = { limit += 40 }
                    ) {
                        Text(
                            text = "${tr(lang, "আরো দেখুন", "Load more")} (${fmtNum(filtered.size - limit, s)})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = p.accent,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
