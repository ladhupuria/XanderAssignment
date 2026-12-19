package com.example.xendertalent.data.remote

import retrofit2.http.GET

interface UsersApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
}
