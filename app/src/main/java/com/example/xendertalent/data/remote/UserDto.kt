package com.example.xendertalent.data.remote

import com.example.xendertalent.domain.model.Customer
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val website: String = "",
    val address: AddressDto? = null,
    val company: CompanyDto? = null,
)

@Serializable
data class AddressDto(
    val street: String = "",
    val suite: String = "",
    val city: String = "",
    val zipcode: String = "",
)

@Serializable
data class CompanyDto(
    val name: String = "",
)

fun UserDto.toDomain(): Customer = Customer(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    website = website,
    companyName = company?.name.orEmpty(),
    address = address?.let { a ->
        listOf(a.suite, a.street, a.city, a.zipcode).filter { it.isNotBlank() }.joinToString(", ")
    }.orEmpty(),
)
