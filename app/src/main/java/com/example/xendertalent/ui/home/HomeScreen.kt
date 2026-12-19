package com.example.xendertalent.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.xendertalent.R
import com.example.xendertalent.domain.model.Account
import com.example.xendertalent.domain.model.AccountType
import com.example.xendertalent.domain.model.Customer
import com.example.xendertalent.ui.common.ErrorState
import com.example.xendertalent.ui.common.LoadingState
import com.example.xendertalent.ui.common.balanceLabelRes
import com.example.xendertalent.ui.common.formattedBalance
import com.example.xendertalent.ui.common.labelRes
import com.example.xendertalent.ui.theme.MyApplicationTheme
import java.math.BigDecimal

@Composable
fun HomeRoute(
    onAccountClick: (Account) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onRefresh = viewModel::refresh,
        onAccountClick = onAccountClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAccountClick: (Account) -> Unit,
    modifier: Modifier = Modifier,
) {
    val customer = uiState.customer
    when {
        customer == null && uiState.isLoading ->
            LoadingState(stringResource(R.string.home_loading), modifier)

        customer == null && uiState.error != null ->
            ErrorState(error = uiState.error, onRetry = onRetry, modifier = modifier)

        customer != null -> PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize(),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item { CustomerHeader(customer) }
                if (uiState.error != null) {
                    item {
                        Text(
                            text = stringResource(R.string.home_refresh_failed),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                item {
                    Text(
                        text = stringResource(R.string.home_accounts_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .semantics { heading() },
                    )
                }
                items(uiState.accounts, key = { it.id }) { account ->
                    AccountCard(account = account, onClick = { onAccountClick(account) })
                }
            }
        }
    }
}

@Composable
private fun CustomerHeader(customer: Customer) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.home_welcome), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = customer.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Text("@${customer.username}", style = MaterialTheme.typography.bodyMedium)
            Text(customer.email, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AccountCard(account: Account, onClick: () -> Unit) {
    val typeLabel = stringResource(account.type.labelRes)
    val balanceLabel = stringResource(account.type.balanceLabelRes)
    val balance = account.formattedBalance()
    val summary = stringResource(
        R.string.cd_account_summary, typeLabel, account.lastFourDigits, balanceLabel, balance,
    )
    val openLabel = stringResource(R.string.cd_open_account)

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = summary
                onClick(label = openLabel) { onClick(); true }
            },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = account.type.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(typeLabel, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = account.maskedNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = balanceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(balance, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

val AccountType.icon: ImageVector
    get() = when (this) {
        AccountType.CURRENT -> Icons.Outlined.AccountBalance
        AccountType.SAVINGS -> Icons.Outlined.Savings
        AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
    }

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MyApplicationTheme {
        HomeScreen(
            uiState = HomeUiState(
                isLoading = false,
                customer = Customer(1, "Smith", "jame", "abc@yopmail.com", "", "", "", ""),
                accounts = listOf(
                    Account("1", AccountType.CURRENT, "4827", BigDecimal("4334.00")),
                    Account("2", AccountType.SAVINGS, "3065", BigDecimal("84838.00")),
                ),
            ),
            onRetry = {},
            onRefresh = {},
            onAccountClick = {},
        )
    }
}
