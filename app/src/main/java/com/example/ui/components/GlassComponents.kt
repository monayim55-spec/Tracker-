package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccountDef
import com.example.data.AppSettings
import com.example.data.CategoryDef
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.ui.i18n.fmtMoney
import com.example.ui.i18n.fmtNum
import com.example.ui.i18n.formatDateLabel
import com.example.ui.i18n.formatTimeLabel
import com.example.ui.i18n.tr
import com.example.ui.theme.KhorochTheme
import kotlin.math.min

fun categoryIconFor(key: String): ImageVector = when (key) {
    "cart" -> Icons.Rounded.ShoppingCart
    "bag" -> Icons.Rounded.ShoppingBag
    "car" -> Icons.Rounded.DirectionsCar
    "book" -> Icons.Rounded.Book
    "bolt" -> Icons.Rounded.Bolt
    "play" -> Icons.Rounded.PlayCircle
    "heart" -> Icons.Rounded.Favorite
    "phone" -> Icons.Rounded.Smartphone
    "home" -> Icons.Rounded.Home
    "users" -> Icons.Rounded.Group
    "brief" -> Icons.Rounded.Work
    "wifi" -> Icons.Rounded.Wifi
    "plane" -> Icons.Rounded.Flight
    "wallet" -> Icons.Rounded.AccountBalanceWallet
    "chart" -> Icons.AutoMirrored.Rounded.TrendingUp
    "laptop" -> Icons.Rounded.Laptop
    "gift" -> Icons.Rounded.CardGiftcard
    "tag" -> Icons.Rounded.LocalOffer
    "transfer" -> Icons.Rounded.SwapHoriz
    else -> Icons.Rounded.MoreHoriz
}

@Composable
fun LiquidBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = KhorochTheme.palette
    Box(modifier = modifier.fillMaxSize().background(p.bg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val blobAlpha = if (p.isDark) 0.28f else 0.55f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.blob1.copy(alpha = blobAlpha), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.04f),
                    radius = maxOf(w, h) * 0.55f
                ),
                center = Offset(w * 0.08f, h * 0.04f),
                radius = maxOf(w, h) * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.blob2.copy(alpha = blobAlpha), Color.Transparent),
                    center = Offset(w * 0.96f, h * 0.16f),
                    radius = maxOf(w, h) * 0.50f
                ),
                center = Offset(w * 0.96f, h * 0.16f),
                radius = maxOf(w, h) * 0.50f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.blob3.copy(alpha = blobAlpha * 0.85f), Color.Transparent),
                    center = Offset(w * 0.55f, h * 0.94f),
                    radius = maxOf(w, h) * 0.52f
                ),
                center = Offset(w * 0.55f, h * 0.94f),
                radius = maxOf(w, h) * 0.52f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radiusDp: Int? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = KhorochTheme.palette
    val shape = RoundedCornerShape((radiusDp ?: p.radiusDp).dp)
    val bgBrush = when (p.cardStyle) {
        "solid" -> Brush.linearGradient(listOf(p.solid, p.solid))
        "minimal" -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
        else -> Brush.linearGradient(listOf(p.glass, p.glass2))
    }
    val borderStroke = when (p.cardStyle) {
        "minimal" -> BorderStroke(1.dp, p.hair)
        "solid" -> BorderStroke(1.dp, p.hair)
        else -> BorderStroke(1.dp, p.border)
    }
    val cardMod = modifier
        .clip(shape)
        .background(bgBrush)
        .border(borderStroke, shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(contentPadding)

    Column(modifier = cardMod, content = content)
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val p = KhorochTheme.palette
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .height(50.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    if (enabled) listOf(p.accent, p.accent2)
                    else listOf(p.faint.copy(alpha = 0.5f), p.faint.copy(alpha = 0.4f))
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val p = KhorochTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 10.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = p.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (trailing != null) {
            trailing()
        } else if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = p.accent
                )
            }
        }
    }
}

@Composable
fun SegmentedPillRow(
    items: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    val outerShape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(p.glass2)
            .border(1.dp, p.border, outerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEach { (key, label) ->
            val selected = key == selectedKey
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selected) Brush.linearGradient(listOf(p.accent, p.accent2))
                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) Color.White else p.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    dotColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val p = KhorochTheme.palette
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(
                if (selected) Brush.linearGradient(listOf(p.accent, p.accent2))
                else Brush.linearGradient(listOf(p.glass2, p.glass2))
            )
            .border(1.dp, if (selected) Color.Transparent else p.hair, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White else dotColor)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else p.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TransactionRow(
    tx: TransactionItem,
    category: CategoryDef,
    account: AccountDef,
    toAccount: AccountDef?,
    settings: AppSettings,
    onClick: () -> Unit,
    leadingOverride: (@Composable () -> Unit)? = null
) {
    val p = KhorochTheme.palette
    val title = when {
        tx.note.isNotBlank() -> tx.note
        tx.type == TxType.TRANSFER -> tr(settings.lang, "ওয়ালেট ট্রান্সফার", "Wallet Transfer")
        else -> category.name(settings.lang)
    }
    val subtitle = if (tx.type == TxType.TRANSFER) {
        "${account.name(settings.lang)} → ${toAccount?.name(settings.lang) ?: ""}"
    } else {
        category.name(settings.lang)
    }
    val amtColor = when (tx.type) {
        TxType.INCOME -> p.green
        TxType.EXPENSE -> p.red
        TxType.TRANSFER -> p.accent
    }
    val iconColor = if (tx.type == TxType.TRANSFER) p.accent else Color(category.colorHex)
    val iconVec = if (tx.type == TxType.TRANSFER) Icons.Rounded.SwapHoriz else categoryIconFor(category.iconKey)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingOverride != null) {
            leadingOverride()
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(iconColor, iconColor.copy(alpha = 0.72f)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(iconVec, contentDescription = subtitle, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(account.colorHex))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = account.name(settings.lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
            if (tx.tags.isNotEmpty()) {
                Text(
                    text = tx.tags.joinToString(" ") { "#$it" },
                    style = MaterialTheme.typography.labelSmall,
                    color = p.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            val signed = when (tx.type) {
                TxType.INCOME -> fmtMoney(tx.amount, settings, showSign = true)
                TxType.EXPENSE -> fmtMoney(-tx.amount, settings)
                TxType.TRANSFER -> fmtMoney(tx.amount, settings)
            }
            Text(
                text = signed,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = amtColor,
                maxLines = 1
            )
            val timePart = formatTimeLabel(tx.time, settings)
            Text(
                text = formatDateLabel(tx.date, settings) + if (timePart.isNotEmpty()) " · $timePart" else "",
                style = MaterialTheme.typography.labelSmall,
                color = p.faint,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BudgetProgressRow(
    label: String,
    spent: Double,
    limit: Double,
    settings: AppSettings,
    isGoal: Boolean = false
) {
    if (limit <= 0.0) return
    val p = KhorochTheme.palette
    val frac = (spent / limit).coerceIn(0.0, 1.0).toFloat()
    val over = !isGoal && spent > limit
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${fmtMoney(spent, settings)} / ${fmtMoney(limit, settings)}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (over) p.red else p.text
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(p.accent.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (over) Brush.horizontalGradient(listOf(Color(0xFFF43F5E), Color(0xFFFB923C)))
                        else Brush.horizontalGradient(listOf(p.accent, p.accent2))
                    )
            )
        }
        Spacer(Modifier.height(4.dp))
        val pct = ((spent / limit) * 100).toInt().coerceAtLeast(0)
        val statusText = when {
            isGoal && spent >= limit -> tr(settings.lang, "লক্ষ্য পূরণ হয়েছে", "Goal reached")
            isGoal -> "${fmtMoney(limit - spent, settings)} ${tr(settings.lang, "আর বাকি", "to go")}"
            over -> "${fmtMoney(spent - limit, settings)} ${tr(settings.lang, "বাজেট ছাড়িয়েছে", "over budget")}"
            else -> "${fmtMoney(limit - spent, settings)} ${tr(settings.lang, "বাজেট বাকি", "budget left")}"
        }
        Text(
            text = "$statusText · ${fmtNum(pct, settings)}%",
            style = MaterialTheme.typography.bodySmall,
            color = if (over) p.red else p.muted
        )
    }
}

@Composable
fun FinancialScoreRing(
    score: Int,
    label: String,
    settings: AppSettings,
    sizeDp: Dp = 96.dp
) {
    val p = KhorochTheme.palette
    Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 10.dp.toPx()
            val d = min(size.width, size.height) - strokeW
            val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            val arcSize = androidx.compose.ui.geometry.Size(d, d)
            drawArc(
                color = p.muted.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.linearGradient(listOf(p.accent, p.accent2)),
                startAngle = -90f,
                sweepAngle = (score.coerceIn(0, 100) / 100f) * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = fmtNum(score, settings),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = p.text
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = p.muted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = Icons.Rounded.AccountBalanceWallet
) {
    val p = KhorochTheme.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(p.accent, p.accent2))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = p.text,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = p.muted,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
