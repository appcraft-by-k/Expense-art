package com.appcraftbyk.expense.art.ui

import androidx.annotation.DrawableRes
import com.appcraftbyk.expense.art.R
import java.util.Locale

@DrawableRes
internal fun categoryIcon(name: String): Int = when (name.trim().lowercase(Locale.ROOT)) {
    "food & dining", "food", "dining" -> R.drawable.ic_stitch_food_dining
    "groceries" -> R.drawable.ic_stitch_groceries
    "transport", "bus" -> R.drawable.ic_stitch_bus
    "utilities", "electricity" -> R.drawable.ic_stitch_electricity
    "shopping" -> R.drawable.ic_stitch_shopping
    "rent", "house rent" -> R.drawable.ic_stitch_house_rent
    "health", "healthcare" -> R.drawable.ic_stitch_healthcare
    "entertainment", "movies" -> R.drawable.ic_stitch_movies
    "education", "books" -> R.drawable.ic_stitch_education_books
    "travel", "flight" -> R.drawable.ic_stitch_flight
    "salary" -> R.drawable.ic_stitch_salary
    "freelance", "freelancing" -> R.drawable.ic_stitch_freelancing
    "business", "business income" -> R.drawable.ic_stitch_business_income
    "investments", "investment returns" -> R.drawable.ic_stitch_investment_returns
    "gift", "gifts" -> R.drawable.ic_stitch_gifts
    else -> R.drawable.ic_stitch_miscellaneous
}

@DrawableRes
internal fun paymentMethodIcon(name: String): Int = when (name.trim().lowercase(Locale.ROOT)) {
    "cash" -> R.drawable.ic_stitch_cash
    "upi", "gpay" -> R.drawable.ic_stitch_upi_qr
    "credit card", "debit card" -> R.drawable.ic_stitch_credit_card
    "net banking" -> R.drawable.ic_stitch_bank_account
    else -> R.drawable.ic_stitch_digital_wallet
}
