package com.example.xendertalent.ui.placeholder

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.xendertalent.R
import com.example.xendertalent.ui.common.PlaceholderState

@Composable
fun PaymentsScreen() {
    PlaceholderState(
        icon = Icons.Outlined.Payments,
        title = stringResource(R.string.tab_payments),
        message = stringResource(R.string.payments_placeholder),
    )
}

@Composable
fun CardsScreen() {
    PlaceholderState(
        icon = Icons.Outlined.CreditCard,
        title = stringResource(R.string.tab_cards),
        message = stringResource(R.string.cards_placeholder),
    )
}
