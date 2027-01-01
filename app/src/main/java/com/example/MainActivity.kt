package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.todayIso
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.LiquidBackground
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.greetingHeader
import com.example.ui.i18n.tr
import com.example.ui.screens.AddEditTransactionSheet
import com.example.ui.screens.AddMenuSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ConfirmActionDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NotificationsSheet
import com.example.ui.screens.OnboardingOverlay
import com.example.ui.screens.PinLockOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.TrashSheet
import com.example.ui.theme.KhorochTheme
import com.example.ui.theme.KhorochTrackerTheme
import com.example.ui.viewmodel.KhorochUiState
import com.example.ui.viewmodel.KhorochViewModel
import com.example.ui.viewmodel.SheetPrefill
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: KhorochViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()
            KhorochTrackerTheme(settings = state.settings) {
                KhorochApp(state = state, vm = vm)
            }
        }
    }
}

@Composable
private fun KhorochApp(
    state: KhorochUiState,
    vm: KhorochViewModel
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddMenu by remember { mutableStateOf(false) }
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<TransactionItem?>(null) }
    var sheetPrefill by remember { mutableStateOf<SheetPrefill?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var showTrash by remember { mutableStateOf(false) }
    var confirmDemo by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDeleteTx by remember { mutableStateOf<TransactionItem?>(null) }
    var pendingJsonPayload by remember { mutableStateOf<String?>(null) }

    val alerts = remember(state.transactions, s) { vm.buildAlerts(state) }

    // Toast / Snackbar collector with Undo support
    LaunchedEffect(vm) {
        vm.toast.collectLatest { msg ->
            val res = snackbarHostState.showSnackbar(
                message = msg.text,
                actionLabel = if (msg.undoIds != null) tr(lang, "ফিরিয়ে আনুন", "Undo") else null,
                duration = if (msg.undoIds != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed && msg.undoIds != null) {
                vm.restoreFromTrash(msg.undoIds)
            }
        }
    }

    // SAF Launchers (Zero permissions!)
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.buildCsvContent().toByteArray(Charsets.UTF_8))
                }
                vm.emitToast(tr(lang, "CSV ডাউনলোড হয়েছে ✓", "CSV exported ✓"))
            } catch (_: Exception) {
                vm.emitToast(tr(lang, "CSV সেভ ব্যর্থ হয়েছে", "CSV export failed"))
            }
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = pendingJsonPayload
        pendingJsonPayload = null
        if (uri != null && payload != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
                vm.emitToast(tr(lang, "ব্যাকআপ ডাউনলোড হয়েছে ✓", "JSON backup saved ✓"))
            } catch (_: Exception) {
                vm.emitToast(tr(lang, "ব্যাকআপ সেভ ব্যর্থ হয়েছে", "Backup save failed"))
            }
        }
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!raw.isNullOrBlank()) {
                    vm.restoreBackupJson(raw)
                }
            } catch (_: Exception) {
                vm.emitToast(tr(lang, "ফাইলটি পড়া যায়নি", "Could not read file"))
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val out = context.contentResolver.openOutputStream(uri)
            if (out != null) vm.exportPdfToStream(out)
        }
    }

    val triggerExportCsv = { csvLauncher.launch("khoroch-${state.reportMonth}.csv") }
    val triggerExportJson = {
        vm.exportBackupJson { json ->
            pendingJsonPayload = json
            jsonExportLauncher.launch("khoroch-backup-${todayIso()}.json")
        }
    }
    val triggerImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
    val triggerExportPdf = { pdfLauncher.launch("khoroch-report-${state.reportMonth}.pdf") }
    val triggerShareReport = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, vm.buildShareSummary())
        }
        context.startActivity(Intent.createChooser(intent, tr(lang, "রিপোর্ট শেয়ার করুন", "Share Report")))
    }

    val openNewTx: (SheetPrefill) -> Unit = { prefill ->
        editingTx = null
        sheetPrefill = prefill
        showAddEditSheet = true
    }
    val openEditTxById: (String) -> Unit = { id ->
        editingTx = state.transactions.firstOrNull { it.id == id }
        sheetPrefill = null
        if (editingTx != null) showAddEditSheet = true
    }

    // Back handler on secondary tabs returns to Dashboard
    BackHandler(enabled = state.activeTab != AppTab.DASHBOARD) {
        vm.selectTab(AppTab.DASHBOARD)
    }

    LiquidBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 760.dp

            Row(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // DESKTOP / TABLET SIDEBAR
                if (isWide) {
                    SidebarRail(
                        state = state,
                        onSelectTab = { vm.selectTab(it) },
                        onAddClick = { showAddMenu = true },
                        modifier = Modifier
                            .width(228.dp)
                            .fillMaxHeight()
                            .navigationBarsPadding()
                            .padding(start = 16.dp, top = 14.dp, bottom = 16.dp)
                    )
                }

                // MAIN CONTENT COLUMN
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    TopHeaderBar(
                        state = state,
                        alertCount = alerts.size,
                        showToolsShortcut = !isWide,
                        onToggleLang = { vm.toggleLanguage() },
                        onToggleMode = { vm.toggleDarkLight(p.isDark) },
                        onOpenNotifications = { showNotifications = true },
                        onOpenTools = { vm.selectTab(AppTab.TOOLS) }
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier.widthIn(max = 880.dp).fillMaxSize()
                        val bottomPad = PaddingValues(bottom = if (isWide) 28.dp else 112.dp)

                        AnimatedContent(
                            targetState = state.activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_switch",
                            modifier = contentModifier
                        ) { tab ->
                            when (tab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    alerts = alerts,
                                    onOpenAdd = openNewTx,
                                    onEditTx = openEditTxById,
                                    onToggleHideBalance = { vm.updateSettings { it.copy(hideBalance = !it.hideBalance) } },
                                    onOpenAccount = { vm.openHistoryForAccount(it) },
                                    onOpenDate = { vm.openHistoryForDate(it) },
                                    onSeeAllHistory = { vm.selectTab(AppTab.HISTORY) },
                                    onOpenTools = { vm.selectTab(AppTab.TOOLS) },
                                    onOpenSettings = { vm.selectTab(AppTab.SETTINGS) },
                                    bottomPadding = bottomPad
                                )
                                AppTab.HISTORY -> HistoryScreen(
                                    state = state,
                                    vm = vm,
                                    onEditTx = openEditTxById,
                                    onOpenAdd = { openNewTx(SheetPrefill(type = TxType.EXPENSE)) },
                                    onOpenTrash = { showTrash = true },
                                    bottomPadding = bottomPad
                                )
                                AppTab.REPORTS -> AnalyticsScreen(
                                    state = state,
                                    vm = vm,
                                    onEditTx = openEditTxById,
                                    onExportPdf = triggerExportPdf,
                                    onExportCsv = triggerExportCsv,
                                    onShareReport = triggerShareReport,
                                    bottomPadding = bottomPad
                                )
                                AppTab.TOOLS -> ToolsScreen(
                                    state = state,
                                    vm = vm,
                                    bottomPadding = bottomPad
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    vm = vm,
                                    onExportCsv = triggerExportCsv,
                                    onExportJson = triggerExportJson,
                                    onImportJson = triggerImportJson,
                                    onOpenTrash = { showTrash = true },
                                    onConfirmDemo = { confirmDemo = true },
                                    onConfirmClear = { confirmClear = true },
                                    onOpenTransfer = { openNewTx(SheetPrefill(type = TxType.TRANSFER)) },
                                    bottomPadding = bottomPad
                                )
                            }
                        }
                    }
                }
            }

            // MOBILE FLOATING GLASS BOTTOM NAVIGATION BAR
            if (!isWide) {
                FloatingBottomNavBar(
                    activeTab = state.activeTab,
                    lang = lang,
                    onSelectTab = { vm.selectTab(it) },
                    onAddClick = { showAddMenu = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            // SNACKBAR HOST
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (isWide) 18.dp else 90.dp, start = 16.dp, end = 16.dp)
            )
        }

        // SHEETS & DIALOGS
        if (showAddMenu) {
            AddMenuSheet(
                lang = lang,
                onDismiss = { showAddMenu = false },
                onPick = { type ->
                    showAddMenu = false
                    openNewTx(SheetPrefill(type = type))
                }
            )
        }

        if (showAddEditSheet) {
            AddEditTransactionSheet(
                state = state,
                editingTx = editingTx,
                prefill = sheetPrefill,
                onDismiss = { showAddEditSheet = false },
                onSave = { tx ->
                    vm.saveTransaction(tx)
                    showAddEditSheet = false
                },
                onDelete = { tx ->
                    showAddEditSheet = false
                    confirmDeleteTx = tx
                },
                onDuplicate = { tx ->
                    vm.duplicateTransaction(tx)
                    showAddEditSheet = false
                },
                onAddCustomCategory = { type, name -> vm.addCustomCategory(type, name) }
            )
        }

        if (showNotifications) {
            NotificationsSheet(
                lang = lang,
                alerts = alerts,
                onDismiss = { showNotifications = false }
            )
        }

        if (showTrash) {
            TrashSheet(
                state = state,
                onRestore = { vm.restoreFromTrash(listOf(it)) },
                onDeleteForever = { vm.deleteTrashForever(it) },
                onDismiss = { showTrash = false }
            )
        }

        confirmDeleteTx?.let { tx ->
            ConfirmActionDialog(
                title = tr(lang, "এই হিসাব মুছবেন?", "Delete this entry?"),
                text = tr(lang, "এটি ট্র্যাশ থেকে পরে ফিরিয়ে আনা যাবে।", "You can restore it later from Trash."),
                confirmLabel = tr(lang, "মুছুন", "Delete"),
                cancelLabel = tr(lang, "বাতিল", "Cancel"),
                isDanger = true,
                onConfirm = {
                    vm.deleteTransactions(listOf(tx))
                    confirmDeleteTx = null
                },
                onDismiss = { confirmDeleteTx = null }
            )
        }

        if (confirmDemo) {
            ConfirmActionDialog(
                title = tr(lang, "ডেমো ডাটা লোড করবেন?", "Load demo data?"),
                text = tr(lang, "নমুনা খরচ ও আয়ের হিসাব যোগ হবে। পরে সেটিংস থেকে সব মুছতে পারবেন।", "Sample transactions will be added so you can explore the charts."),
                confirmLabel = tr(lang, "লোড করুন", "Load"),
                cancelLabel = tr(lang, "বাতিল", "Cancel"),
                onConfirm = {
                    vm.loadDemoData()
                    confirmDemo = false
                },
                onDismiss = { confirmDemo = false }
            )
        }

        if (confirmClear) {
            ConfirmActionDialog(
                title = tr(lang, "সব হিসাব মুছবেন?", "Clear all entries?"),
                text = tr(lang, "সব খরচ ও আয়ের হিসাব ট্র্যাশে চলে যাবে। আগে JSON ব্যাকআপ নিয়ে রাখা ভালো।", "All entries will be moved to Trash. Consider downloading a JSON backup first."),
                confirmLabel = tr(lang, "হ্যাঁ, মুছুন", "Yes, Clear"),
                cancelLabel = tr(lang, "বাতিল", "Cancel"),
                isDanger = true,
                onConfirm = {
                    vm.clearAllData(resetSettings = false)
                    confirmClear = false
                },
                onDismiss = { confirmClear = false }
            )
        }

        // FIRST-LAUNCH ONBOARDING & PIN LOCK
        if (state.loaded && !s.onboarded) {
            OnboardingOverlay(
                initialName = s.name,
                lang = lang,
                onStart = { enteredName ->
                    vm.updateSettings {
                        it.copy(
                            onboarded = true,
                            name = enteredName.ifBlank { it.name }
                        )
                    }
                }
            )
        } else if (state.loaded && s.pinHash.isNotEmpty() && !state.pinUnlocked) {
            PinLockOverlay(
                lang = lang,
                expectedHash = s.pinHash,
                onUnlock = { vm.unlockPin() }
            )
        }
    }
}

@Composable
private fun TopHeaderBar(
    state: KhorochUiState,
    alertCount: Int,
    showToolsShortcut: Boolean,
    onToggleLang: () -> Unit,
    onToggleMode: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenTools: () -> Unit
) {
    val p = KhorochTheme.palette
    val s = state.settings
    val lang = s.lang
    val pageTitle = when (state.activeTab) {
        AppTab.DASHBOARD -> "Khoroch Tracker"
        AppTab.HISTORY -> tr(lang, "সব হিসাব", "Transactions")
        AppTab.REPORTS -> tr(lang, "অ্যানালিটিক্স", "Analytics")
        AppTab.TOOLS -> tr(lang, "স্মার্ট টুলস", "Smart Tools")
        AppTab.SETTINGS -> tr(lang, "সেটিংস", "Settings")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = greetingHeader(s),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pageTitle,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (showToolsShortcut) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.glass)
                        .border(1.dp, p.border, CircleShape)
                        .clickable(onClick = onOpenTools)
                        .testTag("top_tools_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Build,
                        contentDescription = tr(lang, "টুলস", "Tools"),
                        tint = if (state.activeTab == AppTab.TOOLS) p.accent else p.text,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(p.glass)
                    .border(1.dp, p.border, CircleShape)
                    .clickable(onClick = onOpenNotifications),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Notifications, contentDescription = tr(lang, "নোটিফিকেশন", "Notifications"), tint = p.text, modifier = Modifier.size(20.dp))
                if (alertCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(p.red),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fmtNum(alertCount, s), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(p.glass)
                    .border(1.dp, p.border, CircleShape)
                    .clickable(onClick = onToggleLang)
                    .padding(horizontal = 12.dp)
                    .testTag("top_lang_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang == "bn") "EN" else "বাং",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.text
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(p.glass)
                    .border(1.dp, p.border, CircleShape)
                    .clickable(onClick = onToggleMode)
                    .testTag("top_theme_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (p.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = tr(lang, "থিম বদলান", "Toggle Dark/Light"),
                    tint = p.text,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomNavBar(
    activeTab: AppTab,
    lang: String,
    onSelectTab: (AppTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    val pillShape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .clip(pillShape)
            .background(Brush.linearGradient(listOf(p.glass.copy(alpha = 0.92f), p.glass2.copy(alpha = 0.88f))))
            .border(1.dp, p.border, pillShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(AppTab.DASHBOARD, Icons.Rounded.Home, tr(lang, "হোম", "Home"), activeTab == AppTab.DASHBOARD, Modifier.weight(1f)) { onSelectTab(AppTab.DASHBOARD) }
        BottomNavItem(AppTab.HISTORY, Icons.Rounded.ReceiptLong, tr(lang, "হিসাব", "History"), activeTab == AppTab.HISTORY, Modifier.weight(1f)) { onSelectTab(AppTab.HISTORY) }
        // Center gradient FAB
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(p.accent, p.accent2)))
                .clickable(onClick = onAddClick)
                .testTag("bottom_fab_add"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Add, contentDescription = tr(lang, "যোগ করুন", "Add Entry"), tint = Color.White, modifier = Modifier.size(28.dp))
        }
        BottomNavItem(AppTab.REPORTS, Icons.Rounded.BarChart, tr(lang, "রিপোর্ট", "Charts"), activeTab == AppTab.REPORTS, Modifier.weight(1f)) { onSelectTab(AppTab.REPORTS) }
        BottomNavItem(AppTab.SETTINGS, Icons.Rounded.Settings, tr(lang, "সেটিংস", "Settings"), activeTab == AppTab.SETTINGS, Modifier.weight(1f)) { onSelectTab(AppTab.SETTINGS) }
    }
}

@Composable
private fun BottomNavItem(
    tab: AppTab,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = KhorochTheme.palette
    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (selected) Brush.linearGradient(listOf(p.accent, p.accent2))
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .testTag("nav_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else p.muted,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else p.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SidebarRail(
    state: KhorochUiState,
    onSelectTab: (AppTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    val lang = state.settings.lang
    GlassCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(p.accent, p.accent2))),
                contentAlignment = Alignment.Center
            ) {
                Text("৳", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("Khoroch Tracker", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = p.text)
                Text(tr(lang, "হিসাব আপনার হাতে", "Smart Expense"), style = MaterialTheme.typography.labelSmall, color = p.muted)
            }
        }
        Spacer(Modifier.height(18.dp))
        listOf(
            Triple(AppTab.DASHBOARD, Icons.Rounded.Home, tr(lang, "ড্যাশবোর্ড", "Dashboard")),
            Triple(AppTab.HISTORY, Icons.Rounded.ReceiptLong, tr(lang, "সব হিসাব", "Transactions")),
            Triple(AppTab.REPORTS, Icons.Rounded.BarChart, tr(lang, "অ্যানালিটিক্স", "Analytics")),
            Triple(AppTab.TOOLS, Icons.Rounded.Build, tr(lang, "স্মার্ট টুলস", "Smart Tools")),
            Triple(AppTab.SETTINGS, Icons.Rounded.Settings, tr(lang, "সেটিংস", "Settings"))
        ).forEach { (tab, ic, label) ->
            val selected = state.activeTab == tab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) Brush.linearGradient(listOf(p.accent, p.accent2))
                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(ic, contentDescription = label, tint = if (selected) Color.White else p.muted, modifier = Modifier.size(20.dp))
                Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (selected) Color.White else p.muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        GradientPrimaryButton(
            text = tr(lang, "যোগ করুন", "Add Entry"),
            icon = Icons.Rounded.Add,
            onClick = onAddClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
