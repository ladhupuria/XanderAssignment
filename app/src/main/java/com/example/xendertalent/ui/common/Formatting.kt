package com.example.xendertalent.ui.common

import androidx.annotation.StringRes
import com.example.xendertalent.R
import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.AccountType
import com.example.xendertalent.domain.model.DataError
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun Account.formattedBalance(locale: Locale = Locale.US): String =
    NumberFormat.getCurrencyInstance(locale).apply {
        currency = Currency.getInstance(currencyCode)
    }.format(balance)

@get:StringRes
val AccountType.labelRes: Int
    get() = when (this) {
        AccountType.CURRENT -> R.string.account_type_current
        AccountType.SAVINGS -> R.string.account_type_savings
        AccountType.CREDIT_CARD -> R.string.account_type_credit_card
    }

@get:StringRes
val AccountType.balanceLabelRes: Int
    get() = when (this) {
        AccountType.CREDIT_CARD -> R.string.account_outstanding_balance
        else -> R.string.account_available_balance
    }

@get:StringRes
val DataError.messageRes: Int
    get() = when (this) {
        DataError.NO_CONNECTION -> R.string.error_no_connection
        DataError.SERVER -> R.string.error_server
        DataError.NO_DATA -> R.string.error_no_data
        DataError.UNKNOWN -> R.string.error_unknown
    }
