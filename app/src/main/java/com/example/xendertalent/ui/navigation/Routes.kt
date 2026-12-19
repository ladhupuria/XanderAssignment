package com.example.xendertalent.ui.navigation

import kotlinx.serialization.Serializable

@Serializable data object LoginDestination

@Serializable data object MainDestination

@Serializable data class AccountDetailsDestination(val accountId: String)

@Serializable data object HomeTab

@Serializable data object PaymentsTab

@Serializable data object CardsTab

@Serializable data object ProfileTab
