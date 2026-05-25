package com.nabethse.integrador.features.login.data.repository

import com.nabethse.integrador.features.login.domain.model.User
import com.nabethse.integrador.features.login.domain.repository.LoginRepository
import kotlinx.coroutines.delay

class LoginRepositoryImpl : LoginRepository {
    override suspend fun login(username: String, password: String): Result<User> {
        // Simulando una llamada a API o base de datos
        delay(1500)
        return if (username == "admin" && password == "1234") {
            Result.success(User(username, "fake-jwt-token-from-go-backend"))
        } else {
            Result.failure(Exception("Credenciales incorrectas"))
        }
    }
}
