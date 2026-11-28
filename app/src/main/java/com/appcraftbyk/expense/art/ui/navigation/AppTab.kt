package com.appcraftbyk.expense.art.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.appcraftbyk.expense.art.R

/** Bottom navigation tabs, in display order. */
enum class AppTab(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    Home(R.string.tab_home, R.drawable.ic_stitch_dashboard),
    Expenses(R.string.tab_expenses, R.drawable.ic_stitch_pie_chart),
    DebtGoals(R.string.tab_debt_goals, R.drawable.ic_stitch_general_savings),
    Reminders(R.string.tab_reminders, R.drawable.ic_stitch_payment_reminder)
}
