package com.appcraftbyk.expense.art.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.appcraftbyk.expense.art.ExpenseArtApplication
import com.appcraftbyk.expense.art.data.CategoryRepository
import com.appcraftbyk.expense.art.data.PaymentMethodRepository
import com.appcraftbyk.expense.art.data.TransactionRepository
import com.appcraftbyk.expense.art.data.local.CategoryEntity
import com.appcraftbyk.expense.art.data.local.PaymentMethodEntity
import com.appcraftbyk.expense.art.data.local.TransactionEntity
import com.appcraftbyk.expense.art.data.local.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

internal data class DashboardCategory(val id: Long, val name: String, val amountMinor: Long)

internal data class HomeUiState(
    val month: Long = monthStart(System.currentTimeMillis()),
    val breakdownType: TransactionType = TransactionType.EXPENSE,
    val incomeMinor: Long = 0,
    val expenseMinor: Long = 0,
    val incomeCount: Int = 0,
    val expenseCount: Int = 0,
    val categories: List<DashboardCategory> = emptyList(),
    val recentEntries: List<LedgerEntry> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
) {
    val balanceMinor: Long get() = incomeMinor - expenseMinor
    val spendingRatio: Float get() = if (incomeMinor > 0) expenseMinor.toFloat() / incomeMinor else 0f
}

internal class HomeViewModel(
    transactions: TransactionRepository,
    categories: CategoryRepository,
    paymentMethods: PaymentMethodRepository,
    now: () -> Long = System::currentTimeMillis
) : ViewModel() {
    private val selection = MutableStateFlow(HomeUiState(month = monthStart(now())))

    val uiState = combine(selection, transactions.observeAll(), categories.observeAll(), paymentMethods.observeAll()) {
            selected, records, categoryList, methods ->
        buildHomeState(selected, records, categoryList, methods)
    }.catch { error ->
        if (error is CancellationException) throw error
        emit(selection.value.copy(isLoading = false, hasError = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), selection.value)

    fun changeMonth(offset: Int) {
        selection.update { it.copy(month = shiftMonth(it.month, offset)) }
    }

    fun selectBreakdown(type: TransactionType) {
        selection.update { it.copy(breakdownType = type) }
    }

    companion object {
        fun factory(application: ExpenseArtApplication) = viewModelFactory {
            initializer {
                HomeViewModel(application.transactionRepository, application.categoryRepository,
                    application.paymentMethodRepository)
            }
        }
    }
}

internal fun buildHomeState(
    selection: HomeUiState,
    records: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    methods: List<PaymentMethodEntity>
): HomeUiState {
    val until = shiftMonth(selection.month, 1)
    val monthly = records.filter { it.occurredAt >= selection.month && it.occurredAt < until }
    val income = monthly.filter { it.type == TransactionType.INCOME }
    val expenses = monthly.filter { it.type == TransactionType.EXPENSE }
    val categoryNames = categories.associate { it.id to it.name }
    val methodNames = methods.associate { it.id to it.name }
    val breakdown = monthly.filter { it.type == selection.breakdownType }
        .groupBy { it.categoryId }
        .map { (id, entries) ->
            DashboardCategory(id, categoryNames[id].orEmpty(), entries.sumOf { it.amountMinor })
        }.sortedWith(compareByDescending<DashboardCategory> { it.amountMinor }.thenBy { it.id })
    return selection.copy(
        incomeMinor = income.sumOf { it.amountMinor }, expenseMinor = expenses.sumOf { it.amountMinor },
        incomeCount = income.size, expenseCount = expenses.size, categories = breakdown,
        recentEntries = monthly.sortedWith(compareByDescending<TransactionEntity> { it.occurredAt }.thenByDescending { it.id })
            .take(5).map { LedgerEntry(it, categoryNames[it.categoryId].orEmpty(), methodNames[it.paymentMethodId]) },
        isLoading = false, hasError = false
    )
}
