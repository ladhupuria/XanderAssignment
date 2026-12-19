package com.example.xendertalent.domain.model

data class Customer(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val website: String,
    val companyName: String,
    val address: String,
)
