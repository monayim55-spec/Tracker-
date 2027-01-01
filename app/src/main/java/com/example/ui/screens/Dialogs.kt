package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TxType
import com.example.data.hashPin
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import com.example.ui.viewmodel.AlertItem
import com.example.ui.viewmodel.KhorochUiState

@Composable
fun ConfirmActionDialog(
    title: String,
    text: String,
    confirmLabel: String,
    cancelLabel: String,
    isDanger: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = KhorochTheme.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(text, color = p.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (isDanger) p.red else p.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelLabel, color = p.muted)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMenuSheet(
    lang: String,
    onDismiss: () -> Unit,
    onPick: (TxType) -> Unit
) {
    val p = KhorochTheme.palette
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.solid) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                tr(lang, "কী যোগ করবেন?", "What would you like to add?"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )
            AddMenuTile(
                title = tr(lang, "খরচ", "Expense"),
                sub = tr(lang, "আজকের খরচ লিখুন", "Record spending"),
                gradient = listOf(Color(0xFFF43F5E), Color(0xFFFB923C)),
                icon = Icons.Rounded.ShoppingCart,
                onClick = { onPick(TxType.EXPENSE) }
            )
            AddMenuTile(
                title = tr(lang, "লাভ / আয়", "Income"),
                sub = tr(lang, "বেতন, লাভ, পাওয়া টাকা", "Salary, profit, received"),
                gradient = listOf(Color(0xFF059669), Color(0xFF34D399)),
                icon = Icons.Rounded.AccountBalanceWallet,
                onClick = { onPick(TxType.INCOME) }
            )
            AddMenuTile(
                title = tr(lang, "ওয়ালেট ট্রান্সফার", "Wallet Transfer"),
                sub = tr(lang, "আয়/খরচে গণনা ছাড়া টাকা সরান", "Move funds between wallets"),
                gradient = listOf(p.accent, p.accent2),
                icon = Icons.Rounded.SwapHoriz,
                onClick = { onPick(TxType.TRANSFER) }
            )
        }
    }
}

@Composable
private fun AddMenuTile(
    title: String,
    sub: String,
    gradient: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val p = KhorochTheme.palette
    GlassCard(
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = p.text)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = p.muted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    lang: String,
    alerts: List<AlertItem>,
    onDismiss: () -> Unit
) {
    val p = KhorochTheme.palette
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.solid) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                tr(lang, "নোটিফিকেশন", "Notifications"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            if (alerts.isEmpty()) {
                Text(
                    tr(lang, "কোনো নোটিফিকেশন নেই", "You're all caught up!"),
                    color = p.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                alerts.forEach { a ->
                    val bg = if (a.isBad) p.red.copy(alpha = 0.14f) else p.amber.copy(alpha = 0.14f)
                    val border = if (a.isBad) p.red.copy(alpha = 0.35f) else p.amber.copy(alpha = 0.35f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Text(a.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.text)
                        Text(a.body, style = MaterialTheme.typography.bodySmall, color = p.muted)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashSheet(
    state: KhorochUiState,
    onRestore: (com.example.data.TransactionItem) -> Unit,
    onDeleteForever: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.solid) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp)
        ) {
            Text(
                tr(lang, "সম্প্রতি মুছে ফেলা", "Recently Deleted"),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(12.dp))
            if (state.trash.isEmpty()) {
                Text(
                    tr(lang, "মুছে ফেলা কিছু নেই", "Trash is empty"),
                    color = p.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.trash, key = { it.id }) { item ->
                        GlassCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.note.ifBlank { state.categoryOf(item.type, item.category).name(lang) },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = p.text
                                    )
                                    Text(
                                        "${formatDateLabel(item.date, s)} · ${fmtMoney(item.amount, s)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.muted
                                    )
                                }
                                IconButton(onClick = { onRestore(item) }) {
                                    Icon(Icons.Rounded.Restore, contentDescription = tr(lang, "ফিরিয়ে আনুন", "Restore"), tint = p.green)
                                }
                                IconButton(onClick = { onDeleteForever(item.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = tr(lang, "স্থায়ীভাবে মুছুন", "Delete forever"), tint = p.red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingOverlay(
    initialName: String,
    lang: String,
    onStart: (String) -> Unit
) {
    val p = KhorochTheme.palette
    var name by remember { mutableStateOf(initialName) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(p.accent, p.accent2)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(32.dp))
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Text("৳", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Khoroch Tracker",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                tr(lang, "আপনার প্রতিটি টাকার হিসাব থাকুক আপনার হাতে।", "Every taka, accounted for — in your hands."),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.94f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OnboardBullet("1", tr(lang, "খরচ ও লাভ ঝটপট যোগ করুন", "Add expenses & income in seconds"))
                OnboardBullet("2", tr(lang, "নোটে bkash / nagad লিখলেই অটো ওয়ালেট শনাক্তকরণ", "Type bkash / nagad in notes for auto wallet detection"))
                OnboardBullet("3", tr(lang, "চার্টসহ PDF, CSV ও JSON ব্যাকআপ নিন", "Export PDF charts, CSV & JSON backups offline"))
            }
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(tr(lang, "আপনার নাম (ঐচ্ছিক)", "Your name (optional)"), color = Color(0xFF5B6B82)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.92f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
                    focusedTextColor = Color(0xFF0E1626),
                    unfocusedTextColor = Color(0xFF0E1626)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White)
                    .clickable { onStart(name.trim()) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tr(lang, "শুরু করুন", "Get Started"),
                    color = p.accent,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { onStart("") }) {
                Text(tr(lang, "এড়িয়ে যান", "Skip"), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OnboardBullet(num: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier.size(26.dp).clip(CircleShape).background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = KhorochTheme.palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
fun PinLockOverlay(
    lang: String,
    expectedHash: String,
    onUnlock: () -> Unit
) {
    val p = KhorochTheme.palette
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(p.accent, p.accent2)))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.2f))
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(32.dp))
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("৳", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Text("Khoroch Tracker", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(tr(lang, "PIN দিয়ে আনলক করুন", "Unlock with your PIN"), color = Color.White.copy(alpha = 0.9f))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (i in 0 until 4) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(if (i < pin.length) Color.White else Color.Transparent)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = pin,
                onValueChange = {
                    if (it.length <= 4 && it.all(Char::isDigit)) {
                        pin = it
                        error = ""
                        if (it.length == 4) {
                            if (hashPin(it) == expectedHash) onUnlock()
                            else {
                                error = tr(lang, "ভুল PIN — আবার চেষ্টা করুন", "Wrong PIN — try again")
                                pin = ""
                            }
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.92f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.88f),
                    focusedTextColor = Color(0xFF0E1626),
                    unfocusedTextColor = Color(0xFF0E1626)
                ),
                modifier = Modifier.fillMaxWidth(0.75f)
            )
            if (error.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFFFE4E6), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            GradientPrimaryButton(
                text = tr(lang, "আনলক", "Unlock"),
                onClick = {
                    if (hashPin(pin) == expectedHash) onUnlock()
                    else {
                        error = tr(lang, "ভুল PIN — আবার চেষ্টা করুন", "Wrong PIN — try again")
                        pin = ""
                    }
                }
            )
        }
    }
}
