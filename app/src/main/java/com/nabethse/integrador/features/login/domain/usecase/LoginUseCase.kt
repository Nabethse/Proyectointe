package com.nabethse.integrador.features.login.domain.usecase

import com.nabethse.integrador.features.login.domain.model.User
import com.nabethse.integrador.features.login.domain.repository.LoginRepository

class LoginUseCase(private val repository: LoginRepository) {
    suspend operator fun invoke(username: String, password: String): Result<User> {
        if (username.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Las credenciales no pueden estar vacías"))
        }
        return repository.login(username, password)
    }
}
