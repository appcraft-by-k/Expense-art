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
import com.appcraftbyk.expense.art.data.local.TransactionEntity
import com.appcraftbyk.expense.art.data.local.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class LedgerEntry(
    val transaction: TransactionEntity,
    val category: String,
    val paymentMethod: String?
)

data class LedgerDay(val date: Long, val entries: List<LedgerEntry>) {
    val totalMinor: Long get() = entries.sumOf { it.transaction.amountMinor }
}

data class ExpensesUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val month: Long = monthStart(System.currentTimeMillis()),
    val selectedCategoryId: Long? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val days: List<LedgerDay> = emptyList(),
    val totalMinor: Long = 0,
    val expenseTotalMinor: Long = 0,
    val incomeTotalMinor: Long = 0,
    val expenseCount: Int = 0,
    val incomeCount: Int = 0,
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class ExpensesViewModel(
    private val transactions: TransactionRepository,
    categories: CategoryRepository,
    paymentMethods: PaymentMethodRepository,
    now: () -> Long = System::currentTimeMillis
) : ViewModel() {
    private val selection = MutableStateFlow(ExpensesUiState(month = monthStart(now())))

    val uiState = combine(
        selection, transactions.observeAll(), categories.observeAll(), paymentMethods.observeAll()
    ) { selected, records, categoryList, methods ->
        val categoryNames = categoryList.associate { it.id to it.name }
        val methodNames = methods.associate { it.id to it.name }
        val until = shiftMonth(selected.month, 1)
        val monthRecords = records.filter { it.occurredAt >= selected.month && it.occurredAt < until }
        val expenses = monthRecords.filter { it.type == TransactionType.EXPENSE }
        val income = monthRecords.filter { it.type == TransactionType.INCOME }
        val entries = monthRecords.asSequence()
            .filter { it.type == selected.type }
            .filter { selected.selectedCategoryId == null || it.categoryId == selected.selectedCategoryId }
            .sortedWith(compareByDescending<TransactionEntity> { it.occurredAt }.thenByDescending { it.id })
            .map { LedgerEntry(it, categoryNames[it.categoryId].orEmpty(), methodNames[it.paymentMethodId]) }
            .toList()
        selected.copy(
            categories = categoryList.filter { it.type == selected.type },
            days = entries.groupBy { dayStart(it.transaction.occurredAt) }
                .map { (date, rows) -> LedgerDay(date, rows) },
            totalMinor = entries.sumOf { it.transaction.amountMinor },
            expenseTotalMinor = expenses.sumOf { it.amountMinor },
            incomeTotalMinor = income.sumOf { it.amountMinor },
            expenseCount = expenses.size,
            incomeCount = income.size,
            isLoading = false
        )
    }.catch { error ->
        if (error is CancellationException) throw error
        emit(selection.value.copy(isLoading = false, hasError = true))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), selection.value)

    fun selectType(type: TransactionType) {
        selection.update { it.copy(type = type, selectedCategoryId = null) }
    }

    fun selectCategory(id: Long?) {
        selection.update { it.copy(selectedCategoryId = id) }
    }

    fun changeMonth(offset: Int) {
        selection.update { it.copy(month = shiftMonth(it.month, offset)) }
    }

    fun selectPeriod(month: Long, type: TransactionType) {
        selection.update { it.copy(month = monthStart(month), type = type, selectedCategoryId = null) }
    }

    fun showSavedEntry(id: Long) {
        viewModelScope.launch {
            try {
                val entry = transactions.findById(id) ?: return@launch
                selection.update {
                    it.copy(type = entry.type, month = monthStart(entry.occurredAt), selectedCategoryId = null)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // The live Room stream still displays the saved record in the current period.
            }
        }
    }

    companion object {
        fun factory(application: ExpenseArtApplication) = viewModelFactory {
            initializer {
                ExpensesViewModel(
                    application.transactionRepository,
                    application.categoryRepository,
                    application.paymentMethodRepository
                )
            }
        }
    }
}

internal fun dayStart(timestamp: Long): Long = Calendar.getInstance().apply {
    timeInMillis = timestamp
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

internal fun monthStart(timestamp: Long): Long = Calendar.getInstance().apply {
    timeInMillis = dayStart(timestamp)
    set(Calendar.DAY_OF_MONTH, 1)
}.timeInMillis

internal fun shiftMonth(month: Long, offset: Int): Long = Calendar.getInstance().apply {
    timeInMillis = month
    add(Calendar.MONTH, offset)
}.timeInMillis
