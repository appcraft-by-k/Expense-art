package com.appcraftbyk.expense.art.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.appcraftbyk.expense.art.R
import com.appcraftbyk.expense.art.data.local.TransactionEntity
import com.appcraftbyk.expense.art.data.local.TransactionType
import com.appcraftbyk.expense.art.ui.theme.ExpenseArtTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ExpensesScreen(
    state: ExpensesUiState,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onMonthChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ExpensesLedger(state, onTypeSelected, onCategorySelected, onMonthChanged, modifier)
}

@Composable
private fun ExpensesLedger(
    state: ExpensesUiState,
    onTypeSelected: (TransactionType) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onMonthChanged: (Int) -> Unit,
    modifier: Modifier
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(state.month, state.type, state.selectedCategoryId) {
        listState.scrollToItem(0)
    }
    LazyColumn(
        state = listState,
        modifier = modifier.widthIn(max = 840.dp).fillMaxWidth().background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp)
    ) {
        item {
            Column(Modifier.padding(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.ledger_brand), color = colors.primary,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.ledger_title), color = colors.onSurface,
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }
        item {
            LedgerTypeSwitch(state.type, onTypeSelected)
            Spacer(Modifier.height(16.dp))
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerLow) {
                Row(Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onMonthChanged(-1) }) {
                        Icon(painterResource(R.drawable.ic_expand_more),
                            stringResource(R.string.ledger_previous_month), Modifier.rotate(90f), tint = colors.primary)
                    }
                    Row(Modifier.weight(1f).padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_calendar_today), null, Modifier.size(18.dp), tint = colors.primary)
                        Text(formatLedgerDate(state.month, "MMMM yyyy"), color = colors.onSurface,
                            textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
                    }
                    IconButton(onClick = { onMonthChanged(1) }) {
                        Icon(painterResource(R.drawable.ic_expand_more),
                            stringResource(R.string.ledger_next_month), Modifier.rotate(-90f), tint = colors.primary)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (!state.isLoading && !state.hasError) {
            item {
                MonthlyOverview(state)
                Spacer(Modifier.height(20.dp))
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                item {
                    LedgerFilter(stringResource(R.string.ledger_all), state.selectedCategoryId == null,
                        onClick = { onCategorySelected(null) })
                }
                items(state.categories, key = { it.id }) { category ->
                    LedgerFilter(category.name, state.selectedCategoryId == category.id,
                        onClick = { onCategorySelected(category.id) })
                }
            }
        }
        when {
            state.isLoading -> item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.hasError -> item {
                Text(stringResource(R.string.ledger_load_error), color = colors.error)
            }
            else -> {
                item {
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.ledger_recent_activity), Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge, color = colors.onSurface,
                            fontWeight = FontWeight.SemiBold)
                        Surface(shape = CircleShape, color = colors.surfaceContainer) {
                            Text(state.days.sumOf { it.entries.size }.toString(), Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge, color = colors.primary)
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.ledger_selection_total), Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Text(signedAmount(state.totalMinor, state.type), color = colors.onSurface,
                            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"))
                    }
                }
                if (state.days.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
                            Text(stringResource(R.string.ledger_empty), Modifier.fillMaxWidth().padding(24.dp),
                                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                }
                state.days.forEach { day ->
                    item(key = "day_${day.date}") {
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(ledgerDayLabel(day.date), Modifier.weight(1f),
                                color = colors.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                            Text(signedAmount(day.totalMinor, state.type),
                                style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                        }
                    }
                    itemsIndexed(day.entries, key = { _, entry -> "entry_${entry.transaction.id}" }) { index, entry ->
                        LedgerEntryRow(entry, first = index == 0, last = index == day.entries.lastIndex)
                    }
                    item(key = "space_${day.date}") { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LedgerTypeSwitch(type: TransactionType, onSelected: (TransactionType) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clip(CircleShape).background(colors.surfaceContainerLowest)
        .padding(4.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TransactionType.entries.forEach { option ->
            val selected = type == option
            Box(Modifier.weight(1f).clip(CircleShape)
                .background(if (selected) colors.primary else Color.Transparent)
                .selectable(selected = selected, role = Role.Tab, onClick = { onSelected(option) })
                .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center) {
                Text(stringResource(if (option == TransactionType.EXPENSE) R.string.entry_type_expense else R.string.entry_type_income),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun LedgerFilter(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) },
        shape = CircleShape, border = null, colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surfaceContainer, labelColor = colors.onSurfaceVariant,
            selectedContainerColor = colors.primary, selectedLabelColor = colors.onPrimary))
}

@Composable
private fun MonthlyOverview(state: ExpensesUiState) {
    val stackedForText = LocalDensity.current.fontScale > 1.3f ||
        maxOf(formatLedgerAmount(state.expenseTotalMinor).length, formatLedgerAmount(state.incomeTotalMinor).length) > 13
    BoxWithConstraints {
        if (maxWidth < 300.dp || stackedForText) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MonthlySummary(TransactionType.EXPENSE, state.expenseTotalMinor, state.expenseCount, state.type == TransactionType.EXPENSE, Modifier.fillMaxWidth())
                MonthlySummary(TransactionType.INCOME, state.incomeTotalMinor, state.incomeCount, state.type == TransactionType.INCOME, Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MonthlySummary(TransactionType.EXPENSE, state.expenseTotalMinor, state.expenseCount, state.type == TransactionType.EXPENSE, Modifier.weight(1f))
                MonthlySummary(TransactionType.INCOME, state.incomeTotalMinor, state.incomeCount, state.type == TransactionType.INCOME, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MonthlySummary(type: TransactionType, amount: Long, count: Int, highlighted: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val expense = type == TransactionType.EXPENSE
    val foreground = if (highlighted) colors.onPrimary else colors.onSurface
    val supporting = if (highlighted) colors.onPrimary else colors.onSurfaceVariant
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = if (highlighted) colors.primary else colors.surfaceContainerLowest) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = CircleShape, color = if (highlighted) colors.onPrimary.copy(alpha = 0.16f) else colors.primaryContainer) {
                Icon(painterResource(if (expense) R.drawable.ic_stitch_money_borrowed else R.drawable.ic_stitch_money_lent),
                    null, Modifier.padding(8.dp).size(18.dp), tint = if (highlighted) foreground else colors.onPrimaryContainer)
            }
            Text(stringResource(if (expense) R.string.ledger_total_expenses else R.string.ledger_total_income),
                style = MaterialTheme.typography.bodySmall, color = supporting)
            Text(formatLedgerAmount(amount), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold, color = foreground)
            Text(pluralStringResource(R.plurals.ledger_entries, count, count),
                style = MaterialTheme.typography.bodySmall, color = supporting)
        }
    }
}

@Composable
internal fun LedgerEntryRow(entry: LedgerEntry, first: Boolean, last: Boolean, showDate: Boolean = false) {
    val record = entry.transaction
    val colors = MaterialTheme.colorScheme
    val accent = if (record.type == TransactionType.EXPENSE) colors.error else colors.primary
    val stackedForText = LocalDensity.current.fontScale > 1.3f ||
        signedAmount(record.amountMinor, record.type).length > 14
    Surface(shape = RoundedCornerShape(topStart = if (first) 20.dp else 0.dp,
        topEnd = if (first) 20.dp else 0.dp, bottomStart = if (last) 20.dp else 0.dp,
        bottomEnd = if (last) 20.dp else 0.dp), color = colors.surfaceContainerLowest) {
        Column {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top) {
                Surface(shape = RoundedCornerShape(12.dp), color = colors.primaryContainer) {
                    Icon(painterResource(categoryIcon(entry.category)), null,
                        modifier = Modifier.padding(10.dp).size(20.dp), tint = colors.onPrimaryContainer)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BoxWithConstraints {
                        val stackAmount = stackedForText || maxWidth < 220.dp
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top) {
                                Text(entry.category, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                                if (!stackAmount) {
                                    Text(signedAmount(record.amountMinor, record.type), textAlign = TextAlign.End,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold, color = accent)
                                }
                            }
                            if (stackAmount) {
                                Text(signedAmount(record.amountMinor, record.type), color = accent,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"))
                            }
                        }
                    }
                    record.note?.takeIf { it.isNotBlank() }?.let { note ->
                        Text(note, style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, color = colors.onSurfaceVariant)
                    }
                    Text(listOfNotNull(entry.paymentMethod,
                        formatLedgerDate(record.occurredAt, if (showDate) "d MMM · hh:mm a" else "hh:mm a")).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
            if (!last) HorizontalDivider(Modifier.padding(start = 68.dp, end = 16.dp), color = colors.outlineVariant.copy(alpha = 0.4f))
        }
    }
}

@Composable
private fun ledgerDayLabel(date: Long): String {
    val today = dayStart(System.currentTimeMillis())
    val yesterday = Calendar.getInstance().apply {
        timeInMillis = today
        add(Calendar.DAY_OF_MONTH, -1)
    }.timeInMillis
    return when (date) {
        today -> stringResource(R.string.ledger_today, formatLedgerDate(date, "d MMM"))
        yesterday -> stringResource(R.string.ledger_yesterday, formatLedgerDate(date, "d MMM"))
        else -> formatLedgerDate(date, "d MMM yyyy")
    }
}

private fun signedAmount(amount: Long, type: TransactionType) =
    (if (type == TransactionType.EXPENSE) "−" else "+") + formatLedgerAmount(amount)

internal fun formatLedgerAmount(amount: Long): String {
    val digits = (amount / 100).toString()
    val grouped = if (digits.length <= 3) digits else {
        val prefix = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        "$prefix,${digits.takeLast(3)}"
    }
    return "₹$grouped.${(amount % 100).toString().padStart(2, '0')}"
}

private fun formatLedgerDate(timestamp: Long, pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timestamp))

@Preview(name = "Dark ledger", widthDp = 390, heightDp = 844)
@Preview(name = "Large text", widthDp = 320, heightDp = 844, fontScale = 1.6f)
@Composable
private fun ExpensesDarkPreview() {
    ExpenseArtTheme(darkTheme = true) { LedgerPreviewContent() }
}

@Preview(name = "Light tablet", widthDp = 800, heightDp = 1000)
@Composable
private fun ExpensesLightPreview() {
    ExpenseArtTheme(darkTheme = false) { LedgerPreviewContent() }
}

@Composable
private fun LedgerPreviewContent() {
    val now = System.currentTimeMillis()
    ExpensesScreen(
        state = ExpensesUiState(
            totalMinor = 145_050, expenseTotalMinor = 145_050, incomeTotalMinor = 8_500_000,
            expenseCount = 1, incomeCount = 2, isLoading = false,
            days = listOf(LedgerDay(dayStart(now), listOf(LedgerEntry(
                TransactionEntity(id = 1, type = TransactionType.EXPENSE, amountMinor = 145_050,
                    categoryId = 1, note = "Dinner with team", occurredAt = now),
                category = "Food & Dining", paymentMethod = "UPI"
            ))))
        ),
        onTypeSelected = {}, onCategorySelected = {}, onMonthChanged = {}
    )
}
