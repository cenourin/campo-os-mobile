package com.portfolio.campoos.data.remote

import com.portfolio.campoos.data.remote.dto.LoginRequestDto
import com.portfolio.campoos.data.remote.dto.LoginResponseDto
import javax.inject.Inject

interface AuthRemoteDataSource {
    suspend fun login(usuario: String, senha: String): LoginResponseDto
}

class RetrofitAuthDataSource @Inject constructor(
    private val api: AuthApi,
) : AuthRemoteDataSource {
    override suspend fun login(usuario: String, senha: String): LoginResponseDto =
        api.login(LoginRequestDto(usuario, senha))
}
