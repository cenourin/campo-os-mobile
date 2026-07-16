package com.portfolio.campoos.data.remote

import com.portfolio.campoos.data.remote.dto.LoginRequestDto
import com.portfolio.campoos.data.remote.dto.LoginResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto
}
