package com.appcraftbyk.expense.art.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.appcraftbyk.expense.art.R
import com.appcraftbyk.expense.art.data.local.TransactionType
import com.appcraftbyk.expense.art.ui.theme.ExpenseArtTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onMonthChanged: (Int) -> Unit,
    onBreakdownSelected: (TransactionType) -> Unit,
    onOpenLedger: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    LaunchedEffect(state.month) { listState.scrollToItem(0) }
    LazyColumn(
        state = listState,
        modifier = modifier.widthIn(max = 840.dp).fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.ledger_brand), color = colors.primary,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.home_title), style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.home_overview), style = MaterialTheme.typography.headlineLarge,
                    color = colors.onSurface, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant)
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerLow) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onMonthChanged(-1) }) {
                        Icon(painterResource(R.drawable.ic_expand_more), stringResource(R.string.ledger_previous_month),
                            Modifier.rotate(90f), tint = colors.primary)
                    }
                    Row(Modifier.weight(1f).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                        Icon(painterResource(R.drawable.ic_calendar_today), null, Modifier.size(18.dp), tint = colors.primary)
                        Text(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(state.month)),
                            style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                    }
                    IconButton(onClick = { onMonthChanged(1) }) {
                        Icon(painterResource(R.drawable.ic_expand_more), stringResource(R.string.ledger_next_month),
                            Modifier.rotate(-90f), tint = colors.primary)
                    }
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
                item { DashboardTotals(state, onOpenLedger) }
                item { CashFlowCard(state) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.home_categories), style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TransactionType.entries.forEach { type ->
                                FilterChip(selected = state.breakdownType == type,
                                    onClick = { onBreakdownSelected(type) },
                                    label = { Text(stringResource(if (type == TransactionType.EXPENSE)
                                        R.string.entry_type_expense else R.string.entry_type_income)) })
                            }
                        }
                        Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                if (state.categories.isEmpty()) {
                                    Text(stringResource(R.string.home_categories_empty), color = colors.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                                state.categories.take(5).forEach { category ->
                                    val total = if (state.breakdownType == TransactionType.EXPENSE) state.expenseMinor else state.incomeMinor
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                            Icon(painterResource(categoryIcon(category.name)), null, Modifier.size(20.dp), tint = colors.primary)
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(category.name, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                                Text(formatLedgerAmount(category.amountMinor), color = colors.onSurfaceVariant,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"))
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { if (total > 0) (category.amountMinor.toFloat() / total).coerceIn(0f, 1f) else 0f },
                                            modifier = Modifier.fillMaxWidth(), color = colors.primary,
                                            trackColor = colors.surfaceContainerHighest
                                        )
                                    }
                                }
                                TextButton(onClick = { onOpenLedger(state.breakdownType) }) {
                                    Text(stringResource(R.string.home_view_breakdown))
                                }
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(R.string.ledger_recent_activity), style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.home_recent_subtitle), style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { onOpenLedger(TransactionType.EXPENSE) }) {
                                Text(stringResource(R.string.home_view_expenses))
                            }
                            TextButton(onClick = { onOpenLedger(TransactionType.INCOME) }) {
                                Text(stringResource(R.string.home_view_income))
                            }
                        }
                    }
                }
                if (state.recentEntries.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
                            Text(stringResource(R.string.ledger_empty), Modifier.fillMaxWidth().padding(20.dp),
                                color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                // Keep the grouped transaction rows together without the section spacing.
                item {
                    Column {
                        state.recentEntries.forEachIndexed { index, entry ->
                            LedgerEntryRow(entry, first = index == 0, last = index == state.recentEntries.lastIndex, showDate = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTotals(state: HomeUiState, onOpenLedger: (TransactionType) -> Unit) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints {
        val stacked = maxWidth < 340.dp || fontScale > 1.3f ||
            maxOf(formatLedgerAmount(state.incomeMinor).length, formatLedgerAmount(state.expenseMinor).length) > 13
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardTotal(TransactionType.INCOME, state.incomeMinor, state.incomeCount,
                    { onOpenLedger(TransactionType.INCOME) }, Modifier.fillMaxWidth())
                DashboardTotal(TransactionType.EXPENSE, state.expenseMinor, state.expenseCount,
                    { onOpenLedger(TransactionType.EXPENSE) }, Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardTotal(TransactionType.INCOME, state.incomeMinor, state.incomeCount,
                    { onOpenLedger(TransactionType.INCOME) }, Modifier.weight(1f))
                DashboardTotal(TransactionType.EXPENSE, state.expenseMinor, state.expenseCount,
                    { onOpenLedger(TransactionType.EXPENSE) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DashboardTotal(type: TransactionType, amount: Long, count: Int, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val income = type == TransactionType.INCOME
    val accent = if (income) colors.primary else colors.error
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = if (income) colors.primaryContainer else colors.errorContainer) {
                Icon(painterResource(if (income) R.drawable.ic_stitch_money_lent else R.drawable.ic_stitch_money_borrowed),
                    null, Modifier.padding(8.dp).size(20.dp), tint = accent)
            }
            Text(stringResource(if (income) R.string.entry_type_income else R.string.home_spent),
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Text(formatLedgerAmount(amount), style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurface, fontWeight = FontWeight.Bold)
            Text(pluralStringResource(R.plurals.ledger_entries, count, count),
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun CashFlowCard(state: HomeUiState) {
    val colors = MaterialTheme.colorScheme
    val balance = (if (state.balanceMinor < 0) "−" else "") + formatLedgerAmount(kotlin.math.abs(state.balanceMinor))
    Surface(shape = RoundedCornerShape(20.dp), color = colors.primaryContainer) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.home_cash_flow), style = MaterialTheme.typography.titleMedium,
                color = colors.onPrimaryContainer)
            Text(balance, style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                color = colors.onPrimaryContainer, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.home_balance_description), style = MaterialTheme.typography.bodySmall,
                color = colors.onPrimaryContainer)
            LinearProgressIndicator(progress = { state.spendingRatio.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(), color = if (state.expenseMinor > state.incomeMinor) colors.error else colors.primary,
                trackColor = colors.onPrimaryContainer.copy(alpha = 0.12f))
            Text(if (state.incomeMinor > 0) stringResource(R.string.home_income_spent, state.spendingRatio * 100)
                else stringResource(R.string.home_no_income), style = MaterialTheme.typography.bodySmall,
                color = colors.onPrimaryContainer)
        }
    }
}

@Preview(name = "Home light", widthDp = 390, heightDp = 844)
@Composable
private fun HomeLightPreview() {
    ExpenseArtTheme(darkTheme = false) {
        HomeScreen(HomeUiState(incomeMinor = 8500000, expenseMinor = 3245000, incomeCount = 2,
            expenseCount = 12, isLoading = false), {}, {}, {})
    }
}

@Preview(name = "Home dark large text", widthDp = 320, heightDp = 844, fontScale = 1.6f)
@Composable
private fun HomeDarkPreview() {
    ExpenseArtTheme(darkTheme = true) { HomeScreen(HomeUiState(isLoading = false), {}, {}, {}) }
}
