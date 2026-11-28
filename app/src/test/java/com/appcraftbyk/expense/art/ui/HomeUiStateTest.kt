package com.appcraftbyk.expense.art.ui

import com.appcraftbyk.expense.art.data.local.CategoryEntity
import com.appcraftbyk.expense.art.data.local.PaymentMethodEntity
import com.appcraftbyk.expense.art.data.local.TransactionEntity
import com.appcraftbyk.expense.art.data.local.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeUiStateTest {
    private val month = monthStart(1_700_000_000_000L)
    private val categories = listOf(
        CategoryEntity(id = 1, name = "Food & Dining", type = TransactionType.EXPENSE),
        CategoryEntity(id = 2, name = "Travel", type = TransactionType.EXPENSE),
        CategoryEntity(id = 3, name = "Salary", type = TransactionType.INCOME)
    )
    private val methods = listOf(PaymentMethodEntity(id = 1, name = "Cash"))

    @Test
    fun `monthly totals exclude records outside the half open month`() {
        val state = buildHomeState(HomeUiState(month = month), listOf(
            record(1, TransactionType.INCOME, 100_000, 3),
            record(2, TransactionType.EXPENSE, 20_050, 1),
            record(3, TransactionType.EXPENSE, 5_000, 2),
            record(4, TransactionType.INCOME, 900_000, 3, month - 1),
            record(5, TransactionType.EXPENSE, 500_000, 1, shiftMonth(month, 1))
        ), categories, methods)
        assertEquals(100_000L, state.incomeMinor)
        assertEquals(25_050L, state.expenseMinor)
        assertEquals(74_950L, state.balanceMinor)
        assertEquals(1, state.incomeCount)
        assertEquals(2, state.expenseCount)
        assertEquals(3, state.recentEntries.size)
        assertFalse(state.isLoading)
    }

    @Test
    fun `category breakdown sums and ranks only the selected transaction type`() {
        val records = listOf(
            record(1, TransactionType.EXPENSE, 20_000, 1),
            record(2, TransactionType.EXPENSE, 30_000, 2),
            record(3, TransactionType.EXPENSE, 15_000, 1),
            record(4, TransactionType.INCOME, 200_000, 3)
        )
        val expenses = buildHomeState(HomeUiState(month = month), records, categories, methods)
        assertEquals(listOf(1L, 2L), expenses.categories.map { it.id })
        assertEquals(35_000L, expenses.categories.first().amountMinor)
        val income = buildHomeState(HomeUiState(month = month, breakdownType = TransactionType.INCOME), records, categories, methods)
        assertEquals(listOf(3L), income.categories.map { it.id })
        assertEquals(expenses.expenseMinor, income.expenseMinor)
        assertEquals(expenses.incomeMinor, income.incomeMinor)
    }

    @Test
    fun `recent activity includes both types sorted by date then id and limited to five`() {
        val records = (1L..7L).map { id ->
            record(id, if (id % 2L == 0L) TransactionType.INCOME else TransactionType.EXPENSE,
                100, if (id % 2L == 0L) 3 else 1)
        } + record(8, TransactionType.EXPENSE, 100, 2, month + 1)
        val state = buildHomeState(HomeUiState(month = month), records, categories, methods)
        assertEquals(listOf(8L, 7L, 6L, 5L, 4L), state.recentEntries.map { it.transaction.id })
        assertEquals("Travel", state.recentEntries.first().category)
        assertEquals("Cash", state.recentEntries.first().paymentMethod)
    }

    @Test
    fun `empty month has zero totals and no breakdown`() {
        val state = buildHomeState(HomeUiState(month = month), emptyList(), categories, methods)
        assertEquals(0L, state.balanceMinor)
        assertEquals(0f, state.spendingRatio, 0f)
        assertTrue(state.categories.isEmpty())
        assertTrue(state.recentEntries.isEmpty())
        assertFalse(state.hasError)
    }

    @Test
    fun `overspending retains negative balance and ratio above one`() {
        val state = buildHomeState(HomeUiState(month = month), listOf(
            record(1, TransactionType.INCOME, 100, 3),
            record(2, TransactionType.EXPENSE, 250, 1)
        ), categories, methods)
        assertEquals(-150L, state.balanceMinor)
        assertEquals(2.5f, state.spendingRatio, 0f)
        val noIncome = buildHomeState(HomeUiState(month = month), listOf(
            record(2, TransactionType.EXPENSE, 250, 1)
        ), categories, methods)
        assertEquals(-250L, noIncome.balanceMinor)
        assertEquals(0f, noIncome.spendingRatio, 0f)
    }

    private fun record(id: Long, type: TransactionType, amount: Long, categoryId: Long, at: Long = month) =
        TransactionEntity(id = id, type = type, amountMinor = amount, categoryId = categoryId,
            paymentMethodId = 1, occurredAt = at)
}
