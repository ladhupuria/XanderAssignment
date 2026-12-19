package com.example.xendertalent.domain.model

import java.math.BigDecimal

enum class AccountType {
    CURRENT,
    SAVINGS,
    CREDIT_CARD,
}

data class Account(
    val id: String,
    val type: AccountType,
    val lastFourDigits: String,
    val balance: BigDecimal,
    val currencyCode: String = "USD",
) {
    val maskedNumber: String get() = "**** $lastFourDigits"
}
